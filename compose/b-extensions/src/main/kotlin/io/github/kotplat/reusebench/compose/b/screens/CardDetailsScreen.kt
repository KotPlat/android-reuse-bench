package io.github.kotplat.reusebench.compose.b.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.kotplat.reusebench.compose.b.reuse.LoadingIndicator
import io.github.kotplat.reusebench.compose.common.R
import io.github.kotplat.reusebench.compose.common.ui.BackButton
import io.github.kotplat.reusebench.compose.common.ui.CardDetailsContent
import io.github.kotplat.reusebench.compose.common.ui.FullScreenError

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardDetailsScreen(onBack: () -> Unit, viewModel: CardDetailsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.details_title)) }, navigationIcon = { BackButton(onBack) })
        },
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            // Card details shows errors full screen instead of the default Snackbar.
            val error = state.errorMessage
            if (error != null) FullScreenError(error, onRetry = viewModel::load)
            else state.card?.let { CardDetailsContent(it) }
            LoadingIndicator(state.isLoading)
        }
    }
}
