package io.github.kotplat.reusebench.compose.b.reuse

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.flow.Flow

/** Collects one-off events while the screen is at least STARTED. */
@Composable
fun <T> Flow<T>.CollectEvents(onEvent: suspend (T) -> Unit) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(this, lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) { collect { onEvent(it) } }
    }
}

/** The app's default error: a Snackbar, shown once, then [onShown] clears it. */
@Composable
fun SnackbarHostState.ShowError(message: String?, onShown: () -> Unit) {
    if (message != null) {
        LaunchedEffect(message) {
            onShown()
            showSnackbar(message)
        }
    }
}

@Composable
fun BoxScope.LoadingIndicator(isLoading: Boolean) {
    if (isLoading) CircularProgressIndicator(Modifier.align(Alignment.Center))
}
