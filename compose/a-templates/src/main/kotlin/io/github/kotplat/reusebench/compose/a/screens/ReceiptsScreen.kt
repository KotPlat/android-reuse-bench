package io.github.kotplat.reusebench.compose.a.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import io.github.kotplat.reusebench.compose.a.reuse.AppScreen
import io.github.kotplat.reusebench.compose.common.R
import io.github.kotplat.reusebench.compose.common.ui.ReceiptList

@Composable
fun ReceiptsScreen(onBack: () -> Unit, viewModel: ReceiptsViewModel = hiltViewModel()) {
    AppScreen(viewModel, title = stringResource(R.string.receipts_title), onBack = onBack) { state ->
        ReceiptList(state.receipts)
    }
}
