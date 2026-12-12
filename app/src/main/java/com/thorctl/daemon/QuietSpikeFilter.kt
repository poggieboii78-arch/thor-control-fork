package com.thorctl.daemon

/** Suppress isolated low-temperature spikes for Quiet's curve, never for safety checks. */
internal class QuietSpikeFilter {
    private var previous: Float? = null
    private var curveTemp = 0f

    fun reset() { previous = null }

    fun update(raw: Float, safetyFiltered: Float): Float {
        // At elevated temperatures the original curve applies without this filter.
        if (raw >= 80f || safetyFiltered >= 80f) {
            reset()
            return safetyFiltered
        }
        val last = previous
        previous = raw
        if (last == null) {
            curveTemp = safetyFiltered
            return curveTemp
        }
        val sample = minOf(raw, last)
        curveTemp += (sample - curveTemp) * (if (sample >= curveTemp) 0.35f else 0.12f)
        return curveTemp
    }
}
