package io.github.kotplat.reusebench.views.common

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.kotplat.reusebench.core.Card
import io.github.kotplat.reusebench.core.WalletRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CardDetailsUiState(
    val isLoading: Boolean = false,
    val card: Card? = null,
    val errorMessage: String? = null,
)

@HiltViewModel
class CardDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: WalletRepository,
) : ViewModel() {

    private val cardId: String = checkNotNull(savedStateHandle[EXTRA_CARD_ID])

    private val _uiState = MutableStateFlow(CardDetailsUiState())
    val uiState: StateFlow<CardDetailsUiState> = _uiState

    init { load() }

    fun load() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            runCatching { repository.card(cardId) }
                .onSuccess { card -> _uiState.update { it.copy(isLoading = false, card = card) } }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, errorMessage = e.message) } }
        }
    }

    /**
     * The screen calls this once it has shown the error, so the error is not
     * shown again after rotation. This is the "consume the event in state"
     * pattern from developer.android.com/topic/architecture/ui-layer/events.
     */
    fun errorShown() = _uiState.update { it.copy(errorMessage = null) }

    companion object {
        const val EXTRA_CARD_ID = "cardId"
    }
}
