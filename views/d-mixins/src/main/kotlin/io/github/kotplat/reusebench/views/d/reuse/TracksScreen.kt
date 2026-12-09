package io.github.kotplat.reusebench.views.d.reuse

import android.os.Bundle
import io.github.kotplat.reusebench.core.Analytics

/** Screens that log "screen opened". Call [trackOpened] from onCreate. */
interface TracksScreen {
    val analytics: Analytics
    val analyticsName: String

    fun trackOpened(savedInstanceState: Bundle?) {
        if (savedInstanceState == null) analytics.screenOpened(analyticsName)
    }
}
