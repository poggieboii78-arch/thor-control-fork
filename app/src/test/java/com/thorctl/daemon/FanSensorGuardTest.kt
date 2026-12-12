package com.thorctl.daemon

import org.junit.Assert.*
import org.junit.Test

class FanSensorGuardTest {
    @Test fun missingReadingsAreNotTreatedAsCold() {
        assertNull(FanSensorGuard.maximumMilliC(emptyList()))
        assertNull(FanSensorGuard.maximumMilliC(listOf(42000, null, 60000)))
        assertNull(FanSensorGuard.maximumMilliC(listOf(42000, 0)))
        assertNull(FanSensorGuard.maximumMilliC(listOf(42000, 250000)))
        assertEquals(60f, FanSensorGuard.maximumMilliC(listOf(42000, 60000))!!, 0.001f)
    }
}
