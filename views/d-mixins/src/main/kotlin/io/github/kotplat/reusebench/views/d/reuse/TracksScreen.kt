package io.github.kotplat.reusebench.views.d.reuse

import android.os.Bundle
import androidx.savedstate.SavedStateRegistryOwner
import io.github.kotplat.reusebench.core.Analytics

/**
 * Screens that log analytics. Call [trackOpened] from onCreate and
 * [trackReady] with every state. Activities are already
 * [SavedStateRegistryOwner]s, so they implement that part for free.
 */
interface TracksScreen : SavedStateRegistryOwner {
    val analytics: Analytics
    val analyticsName: String

    fun trackOpened(savedInstanceState: Bundle?) {
        if (savedInstanceState == null) analytics.screenOpened(analyticsName)
    }

    /** Logs "screen ready" once, after the first state that is not loading, and not again after rotation. */
    fun trackReady(isLoading: Boolean) {
        if (isLoading) return
        if (savedStateRegistry.getSavedStateProvider(READY_KEY) != null) return
        val loggedBefore = savedStateRegistry.consumeRestoredStateForKey(READY_KEY) != null
        savedStateRegistry.registerSavedStateProvider(READY_KEY) { Bundle() }
        if (!loggedBefore) analytics.screenReady(analyticsName)
    }
}

private const val READY_KEY = "screenReady"
