package io.github.kotplat.reusebench.compose.a.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import io.github.kotplat.reusebench.compose.a.reuse.AppScreen
import io.github.kotplat.reusebench.compose.common.R
import io.github.kotplat.reusebench.compose.common.ui.CardPickerSheet
import io.github.kotplat.reusebench.compose.common.ui.TransferForm
import io.github.kotplat.reusebench.core.formatMoney

@Composable
fun TransferScreen(onBack: () -> Unit, viewModel: TransferViewModel = hiltViewModel()) {
    val context = LocalContext.current
    var phone by rememberSaveable { mutableStateOf("") }
    var amount by rememberSaveable { mutableStateOf("") }
    var picking by rememberSaveable { mutableStateOf(false) }

    AppScreen(
        viewModel = viewModel,
        title = stringResource(R.string.transfer_title),
        onBack = onBack,
        onEffect = { effect, snackbar ->
            when (effect) {
                is TransferEffect.Sent -> snackbar.showSnackbar(
                    context.getString(R.string.sent, formatMoney(effect.amountCents), effect.toPhone),
                )
            }
        },
    ) { state ->
        TransferForm(
            selectedCard = state.cards.find { it.id == state.selectedCardId },
            phone = phone,
            onPhoneChange = { phone = it },
            amount = amount,
            onAmountChange = { amount = it },
            formError = state.formError,
            onPickCard = { picking = true },
            onSend = { viewModel.onSend(phone, amount) },
        )
        if (picking) {
            CardPickerSheet(
                cards = state.cards,
                selectedId = state.selectedCardId,
                onSelect = { viewModel.onCardSelected(it.id); picking = false },
                onDismiss = { picking = false },
            )
        }
    }
}
