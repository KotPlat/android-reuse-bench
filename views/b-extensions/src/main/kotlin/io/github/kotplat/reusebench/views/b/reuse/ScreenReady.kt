package io.github.kotplat.reusebench.views.b.reuse

import android.os.Bundle
import androidx.activity.ComponentActivity
import io.github.kotplat.reusebench.core.Analytics

private const val READY_KEY = "screenReady"

/**
 * Call with every state. Logs "screen ready" once, after the first state
 * that is not loading, and not again after rotation.
 */
fun ComponentActivity.logReadyWhenLoaded(analytics: Analytics, screen: String, isLoading: Boolean) {
    if (isLoading) return
    if (savedStateRegistry.getSavedStateProvider(READY_KEY) != null) return
    val loggedBefore = savedStateRegistry.consumeRestoredStateForKey(READY_KEY) != null
    savedStateRegistry.registerSavedStateProvider(READY_KEY) { Bundle() }
    if (!loggedBefore) analytics.screenReady(screen)
}
