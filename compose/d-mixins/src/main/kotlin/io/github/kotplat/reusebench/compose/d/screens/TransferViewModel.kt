package io.github.kotplat.reusebench.compose.d.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.kotplat.reusebench.compose.d.reuse.EmitsEvents
import io.github.kotplat.reusebench.compose.d.reuse.HasScreenStatus
import io.github.kotplat.reusebench.compose.d.reuse.Status
import io.github.kotplat.reusebench.compose.d.reuse.TracksScreen
import io.github.kotplat.reusebench.core.Analytics
import io.github.kotplat.reusebench.core.Card
import io.github.kotplat.reusebench.core.TransferError
import io.github.kotplat.reusebench.core.WalletRepository
import io.github.kotplat.reusebench.core.parseMoney
import io.github.kotplat.reusebench.core.validateTransfer
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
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
    override val analytics: Analytics,
) : ViewModel(), HasScreenStatus, EmitsEvents<TransferEvent>, TracksScreen {

    override val analyticsName get() = "transfer"
    override val statusFlow = MutableStateFlow(Status())
    override val eventChannel = Channel<TransferEvent>(Channel.BUFFERED)
    override val events = eventChannel.receiveAsFlow()

    private val _form = MutableStateFlow(TransferFormState())
    val form: StateFlow<TransferFormState> = _form.asStateFlow()

    init {
        trackOpened()
        viewModelScope.launch {
            withStatus {
                val cards = repository.cards()
                _form.update { it.copy(cards = cards, selectedCardId = cards.firstOrNull()?.id) }
            }
        }
        viewModelScope.launch { trackReady(status) }
    }

    fun onCardSelected(cardId: String) = _form.update { it.copy(selectedCardId = cardId) }

    fun onSend(phone: String, amount: String) {
        val formError = validateTransfer(phone, amount)
        _form.update { it.copy(formError = formError) }
        val from = _form.value.selectedCardId ?: return
        if (formError != null) return
        val cents = checkNotNull(parseMoney(amount))
        viewModelScope.launch {
            withStatus { repository.transfer(from, phone.trim(), cents) }
                ?.let { emit(TransferEvent.Sent(cents, phone.trim())) }
        }
    }
}
