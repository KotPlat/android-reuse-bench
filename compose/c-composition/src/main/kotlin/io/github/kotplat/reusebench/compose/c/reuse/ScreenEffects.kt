package io.github.kotplat.reusebench.compose.c.reuse

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import io.github.kotplat.reusebench.core.Analytics
import kotlinx.coroutines.flow.Flow

/** Provided once in MainActivity; any screen can read it. */
val LocalAnalytics = staticCompositionLocalOf<Analytics> { error("No Analytics provided") }

/** Logs "screen opened" once; rememberSaveable keeps it from firing again after rotation. */
@Composable
fun TrackScreenOpened(screen: String) {
    val analytics = LocalAnalytics.current
    var logged by rememberSaveable(screen) { mutableStateOf(false) }
    LaunchedEffect(screen) {
        if (!logged) {
            analytics.screenOpened(screen)
            logged = true
        }
    }
}

/** Logs "screen ready" once, the first time [isLoading] is false; not again after rotation. */
@Composable
fun TrackScreenReady(screen: String, isLoading: Boolean) {
    val analytics = LocalAnalytics.current
    var logged by rememberSaveable(screen) { mutableStateOf(false) }
    LaunchedEffect(screen, isLoading) {
        if (!isLoading && !logged) {
            analytics.screenReady(screen)
            logged = true
        }
    }
}

/** The app's default error: a Snackbar, shown once, then [onShown] clears it. */
@Composable
fun ErrorSnackbarEffect(message: String?, snackbar: SnackbarHostState, onShown: () -> Unit) {
    val currentOnShown by rememberUpdatedState(onShown)
    if (message != null) {
        LaunchedEffect(message) {
            // Show first, then clear: clearing first would cancel this effect
            // and take the Snackbar down with it.
            snackbar.showSnackbar(message)
            currentOnShown()
        }
    }
}

/** Collects one-off events while the screen is at least STARTED. */
@Composable
fun <T> EventEffect(events: Flow<T>, onEvent: suspend (T) -> Unit) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val currentOnEvent by rememberUpdatedState(onEvent)
    LaunchedEffect(events, lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) { events.collect { currentOnEvent(it) } }
    }
}

@Composable
fun LoadingBox(isLoading: Boolean, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(modifier.fillMaxSize()) {
        content()
        if (isLoading) CircularProgressIndicator(Modifier.align(Alignment.Center))
    }
}
