package io.github.kotplat.reusebench.compose.b.screens

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.kotplat.reusebench.compose.b.reuse.launchCatching
import io.github.kotplat.reusebench.compose.b.reuse.logReadyWhenLoaded
import io.github.kotplat.reusebench.core.Analytics
import io.github.kotplat.reusebench.core.Card
import io.github.kotplat.reusebench.core.WalletRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

data class HomeState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val cards: List<Card> = emptyList(),
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: WalletRepository,
    analytics: Analytics,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeState())
    val uiState: StateFlow<HomeState> = _uiState.asStateFlow()

    init {
        analytics.screenOpened("home")
        load()
        logReadyWhenLoaded(analytics, "home", uiState.map { it.isLoading })
    }

    fun load() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        launchCatching(onError = { e -> _uiState.update { it.copy(isLoading = false, errorMessage = e.message) } }) {
            val cards = repository.cards()
            _uiState.update { it.copy(isLoading = false, cards = cards) }
        }
    }
}
