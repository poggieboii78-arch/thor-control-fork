package com.thorctl.daemon

import java.io.File

/** Optional per-app/game clock ceilings. Active caps only lower limits; originals are restored. */
internal class ThermalLimiter {
    private val saved = File(FanController.STATE_DIR, "cooling.orig")
    private val cpuDir = File("/sys/devices/system/cpu/cpufreq")
    private val gpu = "/sys/class/kgsl/kgsl-3d0/devfreq"
    private var activeMode = ""

    init {
        // A restarted daemon must undo the previous process's ceilings before taking new ones.
        restore()
    }

    fun tick(pkg: String?, gameKey: String?, rules: Map<String, String>, gameBoosted: Boolean) {
        val mode = if (gameBoosted) "" else gameKey?.let { rules[it] } ?: pkg?.let { rules[it] } ?: ""
        val ratio = when (mode) {
            "mild", "cpu_mild", "gpu_mild" -> 0.91
            "strong", "cpu_strong", "gpu_strong" -> 0.82
            else -> {
                restore()
                return
            }
        }
        if (activeMode.isNotEmpty() && activeMode != mode) restore()
        val knobs = buildList {
            if (!mode.startsWith("gpu_")) {
                cpuDir.listFiles()?.filter { it.name.matches(Regex("policy\\d+")) }?.forEach { policy ->
                    val max = Sys.readInt("${policy.path}/cpuinfo_max_freq") ?: return@forEach
                    val target = stepAtOrBelow("${policy.path}/scaling_available_frequencies", max, ratio) ?: return@forEach
                    add("${policy.path}/scaling_max_freq" to target)
                }
            }
            if (!mode.startsWith("cpu_")) {
                val gpuMax = Sys.read("$gpu/available_frequencies")?.split(Regex("\\s+"))
                    ?.mapNotNull { it.toIntOrNull() }?.maxOrNull()
                if (gpuMax != null) {
                    val target = stepAtOrBelow("$gpu/available_frequencies", gpuMax, ratio)
                    val floor = Sys.readInt("$gpu/min_freq")
                    if (target != null && floor != null && floor <= target) add("$gpu/max_freq" to target)
                }
            }
        }
        if (knobs.isEmpty()) return

        val originals = loadSaved().toMutableMap()
        for ((path, target) in knobs) {
            val current = Sys.readInt(path) ?: continue
            if (current <= target) continue // Keep an existing stricter cap or thermal limit.
            if (path !in originals) {
                originals[path] = current
                saveOriginals(originals) // Crash recovery must exist before the sysfs write.
            }
            Sys.write(path, target.toString())
        }
        if (activeMode != mode) logi("cooling: ${if (originals.isEmpty()) "no clocks changed" else mode}")
        activeMode = mode
    }

    fun restore() {
        val originals = loadSaved()
        if (originals.isEmpty()) {
            activeMode = ""
            return
        }
        var allRestored = true
        for ((path, value) in originals) if (!Sys.write(path, value.toString())) allRestored = false
        if (allRestored) saved.delete()
        activeMode = ""
        logi("cooling: restored ${originals.size} clock ceilings")
    }

    private fun stepAtOrBelow(path: String, hardwareMax: Int, ratio: Double): Int? =
        Sys.read(path)?.split(Regex("\\s+"))?.mapNotNull { it.toIntOrNull() }
            ?.filter { it <= hardwareMax * ratio }?.maxOrNull()

    private fun loadSaved(): Map<String, Int> {
        if (!saved.exists()) return emptyMap()
        return saved.readLines().mapNotNull { line ->
            val fields = line.split(' ')
            if (fields.size != 2) null else fields[1].toIntOrNull()?.let { fields[0] to it }
        }.toMap()
    }

    private fun saveOriginals(originals: Map<String, Int>) {
        saved.parentFile?.mkdirs()
        val tmp = File(saved.path + ".tmp")
        tmp.writeText(originals.entries.joinToString("") { "${it.key} ${it.value}\n" })
        if (!tmp.renameTo(saved)) throw IllegalStateException("saving cooling ceilings failed")
    }
}
