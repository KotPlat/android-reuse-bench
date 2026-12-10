package io.github.kotplat.reusebench.compose.a.reuse

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import io.github.kotplat.reusebench.compose.common.ui.BackButton

/** Template for screens without a ViewModel: top bar, back button, snackbar host. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppScaffold(
    title: String,
    onBack: (() -> Unit)? = null,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    bottomBar: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text(title) }, navigationIcon = { onBack?.let { BackButton(it) } }) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = bottomBar,
        content = content,
    )
}

/**
 * Template for every screen with a ViewModel. It fixes the order: collect
 * state, collect effects, show loading, show errors (Snackbar by default),
 * then the screen's own [content]. Screens pass [errorContent] to show
 * errors differently.
 */
@Composable
fun <S : ScreenState, E> AppScreen(
    viewModel: BaseViewModel<S, E>,
    title: String,
    onBack: (() -> Unit)? = null,
    onEffect: suspend (effect: E, snackbar: SnackbarHostState) -> Unit = { _, _ -> },
    errorContent: (@Composable (message: String) -> Unit)? = null,
    bottomBar: @Composable () -> Unit = {},
    content: @Composable (S) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    val currentOnEffect by rememberUpdatedState(onEffect)

    LaunchedEffect(viewModel, lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.effects.collect { currentOnEffect(it, snackbar) }
        }
    }

    LaunchedEffect(state.isLoading) {
        if (!state.isLoading) viewModel.onNotLoading()
    }

    val error = state.errorMessage
    if (errorContent == null && error != null) {
        LaunchedEffect(error) {
            // Show first, then clear: clearing first would cancel this effect
            // and take the Snackbar down with it.
            snackbar.showSnackbar(error)
            viewModel.errorShown()
        }
    }

    AppScaffold(title, onBack, snackbar, bottomBar) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            if (errorContent != null && error != null) errorContent(error) else content(state)
            if (state.isLoading) CircularProgressIndicator(Modifier.align(Alignment.Center))
        }
    }
}
