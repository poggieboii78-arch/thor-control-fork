package com.thorctl.daemon

import org.junit.Assert.*
import org.junit.Test

class LidWakeGuardTest {
    @Test fun requiresKnownClosedLidAndUndockedAwakeDevice() {
        val guard = LidWakeGuard()
        assertFalse(guard.shouldSleep(false, true, true, false))
        assertFalse(guard.shouldSleep(true, true, null, false))
        assertFalse(guard.shouldSleep(true, true, true, null))
        assertFalse(guard.shouldSleep(true, true, true, true))
        assertFalse(guard.shouldSleep(true, false, true, false))
        assertFalse(guard.shouldSleep(true, true, true, false))
        assertTrue(guard.shouldSleep(true, true, true, false))
    }

    @Test fun limitsRetriesUntilLidOpens() {
        val guard = LidWakeGuard()
        repeat(3) {
            assertFalse(guard.shouldSleep(true, true, true, false))
            assertTrue(guard.shouldSleep(true, true, true, false))
        }
        repeat(4) { assertFalse(guard.shouldSleep(true, true, true, false)) }
        assertFalse(guard.shouldSleep(true, true, false, false))
        assertFalse(guard.shouldSleep(true, true, true, false))
        assertTrue(guard.shouldSleep(true, true, true, false))
    }
}
