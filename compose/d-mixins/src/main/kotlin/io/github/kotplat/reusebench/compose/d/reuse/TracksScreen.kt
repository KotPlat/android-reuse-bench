package io.github.kotplat.reusebench.compose.d.reuse

import io.github.kotplat.reusebench.core.Analytics

/**
 * ViewModels that log "screen opened". Call [trackOpened] from init: a
 * ViewModel outlives rotation, so it logs once per screen. Implement
 * [analyticsName] as a getter (`get() = "transfer"`), so it is ready in init
 * whatever the declaration order.
 */
interface TracksScreen {
    val analytics: Analytics
    val analyticsName: String

    fun trackOpened() = analytics.screenOpened(analyticsName)
}
