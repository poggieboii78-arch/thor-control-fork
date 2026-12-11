package com.thorctl.daemon

import java.io.File

/** A boot-local journal ensures charging can be restored if the daemon stops unexpectedly. */
internal class ChargingSeparation {
    private val marker = File(FanController.STATE_DIR, "charging-separation.active")
    private val node = "/sys/class/qcom-battery/charging_enabled"

    @Synchronized
    fun tick(requested: Boolean) {
        val usbOnline = Sys.readInt("/sys/class/power_supply/usb/online") == 1
        val level = Sys.readInt("/sys/class/power_supply/battery/capacity")
        val want = requested && usbOnline && level != null && level >= 20
        if (!want) {
            restore()
            return
        }
        if (marker.exists()) return
        // Do not take ownership of a restriction imposed by another charging controller.
        if (Sys.readInt(node) != 1 || Sys.readInt("/sys/class/qcom-battery/restrict_chg") != 0) return
        try {
            marker.parentFile?.mkdirs()
            marker.writeText("1\n")
            if (!Sys.write(node, "0")) restore()
        } catch (e: Exception) {
            logw("charging separation could not be activated", e)
            restore()
        }
    }

    @Synchronized
    fun restore() {
        if (!marker.exists()) return
        // This kernel clamps the first enable request to the previous restriction.
        val first = Sys.write(node, "1")
        val second = Sys.write(node, "1")
        if (first && second && Sys.readInt(node) == 1) marker.delete()
        else logw("charging separation restoration failed; recovery marker retained")
    }
}
