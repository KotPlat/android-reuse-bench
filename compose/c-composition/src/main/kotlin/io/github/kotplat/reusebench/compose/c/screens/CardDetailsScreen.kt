package io.github.kotplat.reusebench.compose.c.screens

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
import io.github.kotplat.reusebench.compose.c.reuse.LoadingBox
import io.github.kotplat.reusebench.compose.c.reuse.TrackScreenOpened
import io.github.kotplat.reusebench.compose.c.reuse.TrackScreenReady
import io.github.kotplat.reusebench.compose.common.R
import io.github.kotplat.reusebench.compose.common.ui.BackButton
import io.github.kotplat.reusebench.compose.common.ui.CardDetailsContent
import io.github.kotplat.reusebench.compose.common.ui.FullScreenError

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardDetailsScreen(onBack: () -> Unit, viewModel: CardDetailsViewModel = hiltViewModel()) {
    val status by viewModel.status.collectAsStateWithLifecycle()
    val card by viewModel.card.collectAsStateWithLifecycle()

    TrackScreenOpened("card_details")
    TrackScreenReady("card_details", status.isLoading)

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.details_title)) }, navigationIcon = { BackButton(onBack) })
        },
    ) { padding ->
        LoadingBox(status.isLoading, Modifier.padding(padding)) {
            // Card details shows errors full screen instead of the default Snackbar.
            val error = status.errorMessage
            if (error != null) FullScreenError(error, onRetry = viewModel::load)
            else card?.let { CardDetailsContent(it) }
        }
    }
}
