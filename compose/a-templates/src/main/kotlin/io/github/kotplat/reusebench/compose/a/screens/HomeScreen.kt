package io.github.kotplat.reusebench.compose.a.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import io.github.kotplat.reusebench.compose.a.reuse.AppScreen
import io.github.kotplat.reusebench.compose.common.R
import io.github.kotplat.reusebench.compose.common.ui.CardList
import io.github.kotplat.reusebench.compose.common.ui.FullScreenError
import io.github.kotplat.reusebench.compose.common.ui.HomeActions
import io.github.kotplat.reusebench.core.Card

@Composable
fun HomeScreen(
    onOpenCard: (Card) -> Unit,
    onTransfer: () -> Unit,
    onSettings: () -> Unit,
    onReceipts: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    AppScreen(
        viewModel = viewModel,
        title = stringResource(R.string.home_title),
        // Home shows errors full screen instead of the default Snackbar.
        errorContent = { FullScreenError(it, onRetry = viewModel::load) },
        bottomBar = { HomeActions(onTransfer, onSettings, onReceipts = onReceipts) },
    ) { state ->
        CardList(state.cards, onCardClick = onOpenCard)
    }
}
