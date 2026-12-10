package io.github.kotplat.reusebench.compose.d.screens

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
import io.github.kotplat.reusebench.compose.common.R
import io.github.kotplat.reusebench.compose.common.ui.BackButton
import io.github.kotplat.reusebench.compose.common.ui.CardDetailsContent
import io.github.kotplat.reusebench.compose.common.ui.FullScreenError
import io.github.kotplat.reusebench.compose.d.reuse.ShowsStatus

object CardDetailsScreen : ShowsStatus {

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun Content(onBack: () -> Unit, viewModel: CardDetailsViewModel = hiltViewModel()) {
        val status by viewModel.status.collectAsStateWithLifecycle()
        val card by viewModel.card.collectAsStateWithLifecycle()

        Scaffold(
            topBar = {
                TopAppBar(title = { Text(stringResource(R.string.details_title)) }, navigationIcon = { BackButton(onBack) })
            },
        ) { padding ->
            Box(Modifier.padding(padding).fillMaxSize()) {
                // Card details shows errors full screen instead of the default Snackbar.
                val error = status.errorMessage
                if (error != null) FullScreenError(error, onRetry = viewModel::load)
                else card?.let { CardDetailsContent(it) }
                LoadingIndicator(status.isLoading)
            }
        }
    }
}
