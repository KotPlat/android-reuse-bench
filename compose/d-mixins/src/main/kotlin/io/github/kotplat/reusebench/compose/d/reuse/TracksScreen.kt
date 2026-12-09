package io.github.kotplat.reusebench.compose.d.reuse

import io.github.kotplat.reusebench.core.Analytics

/**
 * ViewModels that log "screen opened". Call [trackOpened] from init: a
 * ViewModel outlives rotation, so it logs once per screen. Declare
 * [analyticsName] above the init block, or it is still null there.
 */
interface TracksScreen {
    val analytics: Analytics
    val analyticsName: String

    fun trackOpened() = analytics.screenOpened(analyticsName)
}
