package com.thorctl.daemon

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ChargingPolicyTest {
    @Test fun requiresEnabledOptionAndVisibleActiveGame() {
        assertTrue(ChargingPolicy.requested(true, true, true, true))
        assertFalse(ChargingPolicy.requested(false, true, true, true))
        assertFalse(ChargingPolicy.requested(true, false, true, true))
        assertFalse(ChargingPolicy.requested(true, true, false, true))
        assertFalse(ChargingPolicy.requested(true, true, true, false))
    }
}
