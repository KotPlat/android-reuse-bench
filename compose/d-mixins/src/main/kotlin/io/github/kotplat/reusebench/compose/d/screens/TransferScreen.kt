package io.github.kotplat.reusebench.compose.d.screens

import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import io.github.kotplat.reusebench.compose.common.R
import io.github.kotplat.reusebench.compose.common.ui.BackButton
import io.github.kotplat.reusebench.compose.common.ui.CardPickerSheet
import io.github.kotplat.reusebench.compose.common.ui.TransferForm
import io.github.kotplat.reusebench.core.formatMoney

/** Composables are functions, not classes, so the screen UI has no mixins. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransferScreen(onBack: () -> Unit, viewModel: TransferViewModel = hiltViewModel()) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val status by viewModel.status.collectAsStateWithLifecycle()
    val form by viewModel.form.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var phone by rememberSaveable { mutableStateOf("") }
    var amount by rememberSaveable { mutableStateOf("") }
    var picking by rememberSaveable { mutableStateOf(false) }

    status.errorMessage?.let { message ->
        LaunchedEffect(message) {
            viewModel.errorShown()
            snackbar.showSnackbar(message)
        }
    }
    LaunchedEffect(viewModel, lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.events.collect { event ->
                when (event) {
                    is TransferEvent.Sent -> snackbar.showSnackbar(
                        context.getString(R.string.sent, formatMoney(event.amountCents), event.toPhone),
                    )
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.transfer_title)) }, navigationIcon = { BackButton(onBack) })
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            TransferForm(
                selectedCard = form.cards.find { it.id == form.selectedCardId },
                phone = phone,
                onPhoneChange = { phone = it },
                amount = amount,
                onAmountChange = { amount = it },
                formError = form.formError,
                onPickCard = { picking = true },
                onSend = { viewModel.onSend(phone, amount) },
            )
            if (status.isLoading) CircularProgressIndicator(Modifier.align(Alignment.Center))
        }
        if (picking) {
            CardPickerSheet(
                cards = form.cards,
                selectedId = form.selectedCardId,
                onSelect = { viewModel.onCardSelected(it.id); picking = false },
                onDismiss = { picking = false },
            )
        }
    }
}
