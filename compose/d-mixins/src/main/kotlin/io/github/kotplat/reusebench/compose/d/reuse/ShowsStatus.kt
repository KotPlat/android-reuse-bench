package io.github.kotplat.reusebench.compose.d.reuse

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/**
 * UI mixin for screen objects: loading and the default error Snackbar.
 * Composables are functions, so a screen must be an object (or class) to
 * implement this; see findings/005.
 */
interface ShowsStatus {
    @Composable
    fun BoxScope.LoadingIndicator(isLoading: Boolean) {
        if (isLoading) CircularProgressIndicator(Modifier.align(Alignment.Center))
    }

    @Composable
    fun ErrorSnackbarEffect(message: String?, snackbar: SnackbarHostState, onShown: () -> Unit) {
        val currentOnShown by rememberUpdatedState(onShown)
        if (message != null) {
            LaunchedEffect(message) {
                // Show first, then clear: clearing first would cancel this
                // effect and take the Snackbar down with it.
                snackbar.showSnackbar(message)
                currentOnShown()
            }
        }
    }
}
