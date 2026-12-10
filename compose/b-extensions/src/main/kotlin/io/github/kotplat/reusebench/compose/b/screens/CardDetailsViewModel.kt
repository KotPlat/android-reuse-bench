package io.github.kotplat.reusebench.compose.b.screens

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.kotplat.reusebench.compose.b.reuse.launchCatching
import io.github.kotplat.reusebench.compose.b.reuse.logReadyWhenLoaded
import io.github.kotplat.reusebench.compose.common.CardDetailsRoute
import io.github.kotplat.reusebench.core.Analytics
import io.github.kotplat.reusebench.core.Card
import io.github.kotplat.reusebench.core.WalletRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

data class CardDetailsState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val card: Card? = null,
)

@HiltViewModel
class CardDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: WalletRepository,
    analytics: Analytics,
) : ViewModel() {

    private val cardId = savedStateHandle.toRoute<CardDetailsRoute>().cardId

    private val _uiState = MutableStateFlow(CardDetailsState(isLoading = true))
    val uiState: StateFlow<CardDetailsState> = _uiState.asStateFlow()

    init {
        // A ViewModel outlives rotation, so this logs once per screen.
        analytics.screenOpened("card_details")
        load()
        logReadyWhenLoaded(analytics, "card_details", uiState.map { it.isLoading })
    }

    fun load() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        launchCatching(onError = { e -> _uiState.update { it.copy(isLoading = false, errorMessage = e.message) } }) {
            val card = repository.card(cardId)
            _uiState.update { it.copy(isLoading = false, card = card) }
        }
    }

    fun errorShown() = _uiState.update { it.copy(errorMessage = null) }
}
