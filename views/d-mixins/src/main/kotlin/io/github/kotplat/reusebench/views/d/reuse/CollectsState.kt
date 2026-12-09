package io.github.kotplat.reusebench.views.d.reuse

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

/** For Activities: collect while the screen is at least STARTED. */
interface CollectsState : LifecycleOwner {
    fun <T> Flow<T>.collectOnStarted(action: suspend (T) -> Unit) {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                collect { action(it) }
            }
        }
    }
}

/**
 * For Fragments: collect with the view's lifecycle, not the Fragment's.
 * Fragment already has getViewLifecycleOwner(), so it satisfies this
 * member without writing any code.
 */
interface CollectsViewState {
    fun getViewLifecycleOwner(): LifecycleOwner

    fun <T> Flow<T>.collectOnViewStarted(action: suspend (T) -> Unit) {
        val owner = getViewLifecycleOwner()
        owner.lifecycleScope.launch {
            owner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                collect { action(it) }
            }
        }
    }
}
