package io.github.kotplat.reusebench.compose.b.reuse

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.flow.Flow

/** Collects one-off events while the screen is at least STARTED. */
@Composable
fun <T> Flow<T>.EventsEffect(onEvent: suspend (T) -> Unit) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val currentOnEvent by rememberUpdatedState(onEvent)
    LaunchedEffect(this, lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) { collect { currentOnEvent(it) } }
    }
}

/** The app's default error: a Snackbar, then [onShown] clears it. */
@Composable
fun SnackbarHostState.ErrorEffect(message: String?, onShown: () -> Unit) {
    val currentOnShown by rememberUpdatedState(onShown)
    if (message != null) {
        LaunchedEffect(message) {
            // Show first, then clear: clearing first would cancel this effect
            // and take the Snackbar down with it.
            showSnackbar(message)
            currentOnShown()
        }
    }
}

@Composable
fun BoxScope.LoadingIndicator(isLoading: Boolean, modifier: Modifier = Modifier) {
    if (isLoading) CircularProgressIndicator(Modifier.align(Alignment.Center).then(modifier))
}
