package io.github.kotplat.reusebench.compose.a.screens

import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.kotplat.reusebench.compose.a.reuse.BaseViewModel
import io.github.kotplat.reusebench.compose.a.reuse.ScreenState
import io.github.kotplat.reusebench.core.Analytics
import io.github.kotplat.reusebench.core.Card
import io.github.kotplat.reusebench.core.TransferError
import io.github.kotplat.reusebench.core.WalletRepository
import io.github.kotplat.reusebench.core.parseMoney
import io.github.kotplat.reusebench.core.validateTransfer
import javax.inject.Inject

data class TransferState(
    override val isLoading: Boolean = false,
    override val errorMessage: String? = null,
    val cards: List<Card> = emptyList(),
    val selectedCardId: String? = null,
    val formError: TransferError? = null,
) : ScreenState

/** Happens once. Must not show again after rotation. */
sealed interface TransferEffect {
    data class Sent(val amountCents: Long, val toPhone: String) : TransferEffect
}

@HiltViewModel
class TransferViewModel @Inject constructor(
    private val repository: WalletRepository,
    analytics: Analytics,
) : BaseViewModel<TransferState, TransferEffect>(TransferState(), analytics, "transfer") {

    init {
        launchLoading {
            val cards = repository.cards()
            setState { copy(cards = cards, selectedCardId = cards.firstOrNull()?.id) }
        }
    }

    fun onCardSelected(cardId: String) = setState { copy(selectedCardId = cardId) }

    fun onSend(phone: String, amount: String) {
        val formError = validateTransfer(phone, amount)
        setState { copy(formError = formError) }
        val from = state.selectedCardId ?: return
        if (formError != null) return
        val cents = checkNotNull(parseMoney(amount))
        launchLoading {
            repository.transfer(from, phone.trim(), cents)
            sendEffect(TransferEffect.Sent(cents, phone.trim()))
        }
    }

    override fun TransferState.withStatus(isLoading: Boolean, errorMessage: String?) =
        copy(isLoading = isLoading, errorMessage = errorMessage)
}
