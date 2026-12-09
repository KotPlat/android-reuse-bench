package io.github.kotplat.reusebench.views.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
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
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TransferUiState(
    val isLoading: Boolean = false,
    val cards: List<Card> = emptyList(),
    val selectedCardId: String? = null,
    val formError: TransferError? = null,
    val errorMessage: String? = null,
)

/** Happens once. Must not show again after rotation. */
sealed interface TransferEvent {
    data class Sent(val amountCents: Long, val toPhone: String) : TransferEvent
}

@HiltViewModel
class TransferViewModel @Inject constructor(
    private val repository: WalletRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TransferUiState())
    val uiState: StateFlow<TransferUiState> = _uiState

    private val _events = Channel<TransferEvent>(Channel.BUFFERED)
    val events: Flow<TransferEvent> = _events.receiveAsFlow()

    init {
        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            runCatching { repository.cards() }
                .onSuccess { cards ->
                    _uiState.update {
                        it.copy(isLoading = false, cards = cards, selectedCardId = cards.firstOrNull()?.id)
                    }
                }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, errorMessage = e.message) } }
        }
    }

    /**
     * The screen calls this once it has shown the error, so the error is not
     * shown again after rotation. This is the "consume the event in state"
     * pattern from developer.android.com/topic/architecture/ui-layer/events.
     */
    fun errorShown() = _uiState.update { it.copy(errorMessage = null) }

    fun onCardSelected(cardId: String) = _uiState.update { it.copy(selectedCardId = cardId) }

    fun onSend(phone: String, amount: String) {
        val formError = validateTransfer(phone, amount)
        _uiState.update { it.copy(formError = formError) }
        val from = _uiState.value.selectedCardId ?: return
        if (formError != null) return
        val cents = checkNotNull(parseMoney(amount))
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            runCatching { repository.transfer(from, phone.trim(), cents) }
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false) }
                    _events.send(TransferEvent.Sent(cents, phone.trim()))
                }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, errorMessage = e.message) } }
        }
    }
}
