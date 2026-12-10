package io.github.kotplat.reusebench.compose.a.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import io.github.kotplat.reusebench.compose.a.reuse.AppScreen
import io.github.kotplat.reusebench.compose.common.R
import io.github.kotplat.reusebench.compose.common.ui.CardDetailsContent
import io.github.kotplat.reusebench.compose.common.ui.FullScreenError

@Composable
fun CardDetailsScreen(onBack: () -> Unit, viewModel: CardDetailsViewModel = hiltViewModel()) {
    AppScreen(
        viewModel = viewModel,
        title = stringResource(R.string.details_title),
        onBack = onBack,
        // Card details shows errors full screen instead of the default Snackbar.
        errorContent = { FullScreenError(it, onRetry = viewModel::load) },
    ) { state ->
        state.card?.let { CardDetailsContent(it) }
    }
}
