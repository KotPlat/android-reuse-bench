package io.github.kotplat.reusebench.views.b.reuse

import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

/** Collect only while [owner] is at least STARTED. */
fun <T> Flow<T>.collectOnStarted(owner: LifecycleOwner, action: suspend (T) -> Unit) {
    owner.lifecycleScope.launch {
        owner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            collect { action(it) }
        }
    }
}

/** Fragments must collect with the view's lifecycle, not the Fragment's. */
fun <T> Flow<T>.collectOnViewStarted(fragment: Fragment, action: suspend (T) -> Unit) =
    collectOnStarted(fragment.viewLifecycleOwner, action)
