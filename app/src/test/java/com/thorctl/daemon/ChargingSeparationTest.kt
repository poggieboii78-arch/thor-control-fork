package com.thorctl.daemon

import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class ChargingSeparationTest {
    @get:Rule val temp = TemporaryFolder()
    private val usb = "/sys/class/power_supply/usb/online"
    private val level = "/sys/class/power_supply/battery/capacity"
    private val enabled = "/sys/class/qcom-battery/charging_enabled"
    private val restriction = "/sys/class/qcom-battery/restrict_chg"

    @Test fun ownsOnlyItsRestrictionAndRestoresOnHideLowOrUnplug() {
        for (reason in listOf("hidden", "low", "unplugged", "unknown")) {
            val marker = temp.newFolder().resolve("active")
            val nodes = mutableMapOf(usb to 1, level to 80, enabled to 1, restriction to 0)
            val writes = mutableListOf<String>()
            val control = ChargingSeparation(marker, { nodes[it] }, { path, value ->
                writes += value
                nodes[path] = value.toInt()
                true
            })
            control.tick(true)
            assertTrue(marker.exists())
            assertEquals(listOf("0"), writes)
            when (reason) {
                "low" -> nodes[level] = 19
                "unplugged" -> nodes[usb] = 0
                "unknown" -> nodes.remove(level)
            }
            control.tick(reason != "hidden")
            assertFalse(marker.exists())
            assertEquals(listOf("0", "1", "1"), writes)
        }
    }

    @Test fun neverTakesOverExistingChargingRestriction() {
        for (external in listOf(enabled, restriction)) {
            val marker = temp.newFolder().resolve("active")
            val nodes = mutableMapOf(usb to 1, level to 80, enabled to 1, restriction to 0)
            nodes[external] = if (external == enabled) 0 else 1
            val writes = mutableListOf<String>()
            ChargingSeparation(marker, { nodes[it] }, { _, value -> writes += value; true }).tick(true)
            assertTrue(writes.isEmpty())
            assertFalse(marker.exists())
        }
    }
}
