package com.thorctl.daemon

/** Missing readings must not be interpreted as a cool sensor. */
internal object FanSensorGuard {
    fun maximumMilliC(readings: List<Int?>): Float? {
        if (readings.isEmpty() || readings.any { it == null || it !in 1..200_000 }) return null
        return readings.filterNotNull().maxOrNull()?.div(1000f)
    }
}
