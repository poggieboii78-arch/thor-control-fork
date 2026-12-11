package com.thorctl.daemon

/** Only request separation for a visible, actively boosted game. */
internal object ChargingPolicy {
    fun requested(option: Boolean, enabled: Boolean, boosted: Boolean, gameVisible: Boolean): Boolean =
        option && enabled && boosted && gameVisible
}
