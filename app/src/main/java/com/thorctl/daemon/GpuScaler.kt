package com.thorctl.daemon

import java.io.File

/** Releases an externally pinned GPU floor without limiting the GPU's maximum clock. */
internal class GpuScaler {
    private val floor = "/sys/class/kgsl/kgsl-3d0/min_pwrlevel"
    private val default = "/sys/class/kgsl/kgsl-3d0/default_pwrlevel"
    private val saved = File(FanController.STATE_DIR, "gpu-floor.orig")

    fun tick(enabled: Boolean, gameBoosted: Boolean) {
        if (!enabled) {
            restore()
            return
        }
        if (gameBoosted) return // Game mode intentionally owns the floor until its boost ends.
        val normal = Sys.readInt(default) ?: return
        val current = Sys.readInt(floor) ?: return
        if (current >= normal) return
        if (!saved.exists()) {
            try {
                saved.parentFile?.mkdirs()
                saved.writeText(current.toString())
            } catch (e: Exception) {
                logw("saving GPU floor failed", e)
                return
            }
        }
        if (Sys.write(floor, normal.toString())) logi("GPU floor released: $current -> $normal")
    }

    fun restore() {
        if (!saved.exists()) return
        val original = Sys.readInt(saved.path) ?: return
        if (Sys.write(floor, original.toString())) {
            saved.delete()
            logi("GPU floor restored: $original")
        }
    }

    val currentFloor: Int get() = Sys.readInt(floor) ?: -1
}
