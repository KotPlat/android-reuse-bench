package io.github.kotplat.reusebench.compose.a.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import io.github.kotplat.reusebench.compose.a.reuse.AppScreen
import io.github.kotplat.reusebench.compose.common.R
import io.github.kotplat.reusebench.compose.common.ui.CardDetailsContent

@Composable
fun CardDetailsScreen(onBack: () -> Unit, viewModel: CardDetailsViewModel = hiltViewModel()) {
    AppScreen(viewModel, title = stringResource(R.string.details_title), onBack = onBack) { state ->
        state.card?.let { CardDetailsContent(it) }
    }
}
