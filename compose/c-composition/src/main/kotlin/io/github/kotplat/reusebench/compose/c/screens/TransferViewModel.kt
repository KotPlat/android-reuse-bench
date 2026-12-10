package io.github.kotplat.reusebench.compose.c.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.kotplat.reusebench.compose.c.reuse.ScreenStatus
import io.github.kotplat.reusebench.compose.c.reuse.StatusHolder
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
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TransferFormState(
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
) : ViewModel(), ScreenStatus by StatusHolder() {

    private val _form = MutableStateFlow(TransferFormState())
    val form: StateFlow<TransferFormState> = _form.asStateFlow()

    private val _events = Channel<TransferEvent>(Channel.BUFFERED)
    val events: Flow<TransferEvent> = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            track {
                val cards = repository.cards()
                _form.update { it.copy(cards = cards, selectedCardId = cards.firstOrNull()?.id) }
            }
        }
    }

    fun onCardSelected(cardId: String) = _form.update { it.copy(selectedCardId = cardId) }

    fun onSend(phone: String, amount: String) {
        val formError = validateTransfer(phone, amount)
        _form.update { it.copy(formError = formError) }
        val from = _form.value.selectedCardId ?: return
        if (formError != null) return
        val cents = checkNotNull(parseMoney(amount))
        viewModelScope.launch {
            track { repository.transfer(from, phone.trim(), cents) }
                ?.let { _events.send(TransferEvent.Sent(cents, phone.trim())) }
        }
    }
}
