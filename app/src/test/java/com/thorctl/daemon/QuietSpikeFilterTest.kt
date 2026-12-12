package com.thorctl.daemon

import org.junit.Assert.*
import org.junit.Test

class QuietSpikeFilterTest {
    @Test fun ignoresAnIsolatedLowTemperatureSpikeButRespondsToSustainedHeat() {
        val filter = QuietSpikeFilter()
        assertEquals(50f, filter.update(50f, 50f), 0.001f)
        assertEquals(50f, filter.update(70f, 57f), 0.001f)
        assertTrue(filter.update(70f, 61.55f) > 50f)
    }

    @Test fun bypassesFilteringAtElevatedTemperaturesAndAfterReset() {
        val filter = QuietSpikeFilter()
        filter.update(50f, 50f)
        assertEquals(65f, filter.update(80f, 65f), 0.001f)
        assertEquals(82f, filter.update(65f, 82f), 0.001f)
        filter.reset()
        assertEquals(58f, filter.update(60f, 58f), 0.001f)
    }
}
