package com.thorctl.daemon

import java.io.File

/** Applies the same joystick nodes as LineageOS AynParts, only while an app rule is active. */
internal class ControllerProfiles {
    private data class Knob(val path: String, val values: Set<String>)

    private val layout = Knob("/sys/class/moorechip-joystick/joystick/layout", setOf("xbox", "nintendo"))
    private val triggers = Knob("/sys/class/moorechip-joystick/joystick/triggers", setOf("both", "analog", "digital"))
    private val saved = LinkedHashMap<String, String>()
    private val origFile = File(FanController.STATE_DIR, "controller.orig")
    private var activeRule: Pair<String?, String?>? = null

    /** Restore any override left by a daemon crash, before reading new baseline values. */
    fun init() {
        if (origFile.exists()) {
            try {
                var restored = true
                origFile.forEachLine { line ->
                    val parts = line.split(' ', limit = 2)
                    if (parts.size == 2 && parts[0] in listOf(layout.path, triggers.path)) {
                        restored = Sys.write(parts[0], parts[1]) && restored
                    }
                }
                if (restored) origFile.delete()
            } catch (e: Exception) {
                logw("controller settings restore failed", e)
            }
        }
    }

    /** Called every two seconds; no writes when the foreground package and nodes are unchanged. */
    fun tick(pkg: String?, gameKey: String?, layouts: Map<String, String>, modes: Map<String, String>): Boolean {
        if (origFile.exists() && saved.isEmpty()) return false // A failed crash recovery still owns this file.
        val layoutKey = gameKey?.takeIf { it in layouts } ?: pkg?.takeIf { it in layouts }
        val triggerKey = gameKey?.takeIf { it in modes } ?: pkg?.takeIf { it in modes }
        val next = if (layoutKey == null && triggerKey == null) null else Pair(layoutKey, triggerKey)
        val changed = next != activeRule
        if (changed) {
            if (!restore()) return false
            activeRule = next
        }
        if (next != null) {
            apply(layout, layoutKey?.let { layouts[it] })
            apply(triggers, triggerKey?.let { modes[it] })
        }
        return changed
    }

    private fun apply(knob: Knob, value: String?) {
        if (value == null || value !in knob.values) return
        val current = Sys.read(knob.path) ?: return
        if (current == value) return
        if (knob.path !in saved) {
            if (current !in knob.values) return
            saved[knob.path] = current
            try {
                origFile.parentFile?.mkdirs()
                origFile.writeText(saved.entries.joinToString("\n", postfix = "\n") { "${it.key} ${it.value}" })
            } catch (e: Exception) {
                saved.remove(knob.path)
                logw("saving controller setting failed", e)
                return
            }
        }
        Sys.write(knob.path, value)
    }

    private fun restore(): Boolean {
        val restored = saved.all { (path, value) -> Sys.write(path, value) }
        if (restored) {
            saved.clear()
            origFile.delete()
        }
        return restored
    }

    fun shutdown() = restore()

    val currentLayout: String get() = Sys.read(layout.path).orEmpty()
    val currentTriggers: String get() = Sys.read(triggers.path).orEmpty()
}
