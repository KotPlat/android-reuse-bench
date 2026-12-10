package io.github.kotplat.reusebench.views.c.reuse

import android.os.Bundle
import androidx.savedstate.SavedStateRegistryOwner
import io.github.kotplat.reusebench.core.Analytics

/**
 * `private val ready by lazy { LogScreenReady(this, analytics, "home") }`,
 * then `ready.onState(state.isLoading)` with every state. Logs once, after
 * the first state that is not loading, and not again after rotation.
 */
class LogScreenReady(
    private val owner: SavedStateRegistryOwner,
    private val analytics: Analytics,
    private val screen: String,
) {
    fun onState(isLoading: Boolean) {
        if (isLoading) return
        val registry = owner.savedStateRegistry
        if (registry.getSavedStateProvider(KEY) != null) return
        val loggedBefore = registry.consumeRestoredStateForKey(KEY) != null
        registry.registerSavedStateProvider(KEY) { Bundle() }
        if (!loggedBefore) analytics.screenReady(screen)
    }

    private companion object {
        const val KEY = "screenReady"
    }
}
