package io.github.kotplat.reusebench.compose.b.screens

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.kotplat.reusebench.compose.b.reuse.launchCatching
import io.github.kotplat.reusebench.compose.b.reuse.logReadyWhenLoaded
import io.github.kotplat.reusebench.core.Analytics
import io.github.kotplat.reusebench.core.Card
import io.github.kotplat.reusebench.core.TransferError
import io.github.kotplat.reusebench.core.WalletRepository
import io.github.kotplat.reusebench.core.parseMoney
import io.github.kotplat.reusebench.core.validateTransfer
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update

data class TransferState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val cards: List<Card> = emptyList(),
    val selectedCardId: String? = null,
    val formError: TransferError? = null,
)

/** Happens once. Must not show again after rotation. */
sealed interface TransferEvent {
    data class Sent(val amountCents: Long, val toPhone: String) : TransferEvent
}

@HiltViewModel
class TransferViewModel @Inject constructor(
    private val repository: WalletRepository,
    analytics: Analytics,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TransferState(isLoading = true))
    val uiState: StateFlow<TransferState> = _uiState.asStateFlow()

    private val _events = Channel<TransferEvent>(Channel.BUFFERED)
    val events: Flow<TransferEvent> = _events.receiveAsFlow()

    private val onError: (Throwable) -> Unit = { e ->
        _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
    }

    init {
        analytics.screenOpened("transfer")
        launchCatching(onError) {
            val cards = repository.cards()
            _uiState.update { it.copy(isLoading = false, cards = cards, selectedCardId = cards.firstOrNull()?.id) }
        }
        logReadyWhenLoaded(analytics, "transfer", uiState.map { it.isLoading })
    }

    fun onCardSelected(cardId: String) = _uiState.update { it.copy(selectedCardId = cardId) }

    fun errorShown() = _uiState.update { it.copy(errorMessage = null) }

    fun onSend(phone: String, amount: String) {
        val formError = validateTransfer(phone, amount)
        _uiState.update { it.copy(formError = formError) }
        val from = _uiState.value.selectedCardId ?: return
        if (formError != null) return
        val cents = checkNotNull(parseMoney(amount))
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        launchCatching(onError) {
            repository.transfer(from, phone.trim(), cents)
            _uiState.update { it.copy(isLoading = false) }
            _events.send(TransferEvent.Sent(cents, phone.trim()))
        }
    }
}
