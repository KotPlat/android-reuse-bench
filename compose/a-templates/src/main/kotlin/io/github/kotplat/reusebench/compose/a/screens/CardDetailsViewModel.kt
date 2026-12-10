package io.github.kotplat.reusebench.compose.a.screens

import androidx.lifecycle.SavedStateHandle
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.kotplat.reusebench.compose.a.reuse.BaseViewModel
import io.github.kotplat.reusebench.compose.a.reuse.ScreenState
import io.github.kotplat.reusebench.compose.common.CardDetailsRoute
import io.github.kotplat.reusebench.core.Analytics
import io.github.kotplat.reusebench.core.Card
import io.github.kotplat.reusebench.core.WalletRepository
import javax.inject.Inject

data class CardDetailsState(
    override val isLoading: Boolean = false,
    override val errorMessage: String? = null,
    val card: Card? = null,
) : ScreenState

@HiltViewModel
class CardDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: WalletRepository,
    analytics: Analytics,
) : BaseViewModel<CardDetailsState, Nothing>(CardDetailsState(), analytics, "card_details") {

    private val cardId = savedStateHandle.toRoute<CardDetailsRoute>().cardId

    init { load() }

    fun load() {
        launchLoading {
            val card = repository.card(cardId)
            setState { copy(card = card) }
        }
    }

    override fun CardDetailsState.withStatus(isLoading: Boolean, errorMessage: String?) =
        copy(isLoading = isLoading, errorMessage = errorMessage)
}
