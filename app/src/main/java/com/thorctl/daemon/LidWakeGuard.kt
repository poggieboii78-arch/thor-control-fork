package com.thorctl.daemon

/** Fail open on unknown lid/display state; bound wake retries until the lid opens. */
internal class LidWakeGuard {
    private var closedTicks = 0
    private var attempts = 0

    fun shouldSleep(enabled: Boolean, interactive: Boolean, closed: Boolean?, docked: Boolean?): Boolean {
        if (closed == false) attempts = 0
        closedTicks = if (enabled && interactive && closed == true && docked == false) closedTicks + 1 else 0
        if (closedTicks < 2 || attempts >= 3) return false
        closedTicks = 0
        attempts++
        return true
    }
}
