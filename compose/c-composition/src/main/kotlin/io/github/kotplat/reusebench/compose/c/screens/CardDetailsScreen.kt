package io.github.kotplat.reusebench.compose.c.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.kotplat.reusebench.compose.c.reuse.ErrorSnackbarEffect
import io.github.kotplat.reusebench.compose.c.reuse.LoadingBox
import io.github.kotplat.reusebench.compose.c.reuse.TrackScreenOpened
import io.github.kotplat.reusebench.compose.common.R
import io.github.kotplat.reusebench.compose.common.ui.BackButton
import io.github.kotplat.reusebench.compose.common.ui.CardDetailsContent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardDetailsScreen(onBack: () -> Unit, viewModel: CardDetailsViewModel = hiltViewModel()) {
    val status by viewModel.status.collectAsStateWithLifecycle()
    val card by viewModel.card.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    TrackScreenOpened("card_details")
    ErrorSnackbarEffect(status.errorMessage, snackbar, onShown = viewModel::errorShown)

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.details_title)) }, navigationIcon = { BackButton(onBack) })
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        LoadingBox(status.isLoading, Modifier.padding(padding)) {
            card?.let { CardDetailsContent(it) }
        }
    }
}
