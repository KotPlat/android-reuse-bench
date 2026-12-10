package io.github.kotplat.reusebench.compose.b.screens

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.kotplat.reusebench.compose.b.reuse.launchCatching
import io.github.kotplat.reusebench.compose.b.reuse.logReadyWhenLoaded
import io.github.kotplat.reusebench.core.Analytics
import io.github.kotplat.reusebench.core.Receipt
import io.github.kotplat.reusebench.core.WalletRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

data class ReceiptsState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val receipts: List<Receipt> = emptyList(),
)

@HiltViewModel
class ReceiptsViewModel @Inject constructor(
    private val repository: WalletRepository,
    analytics: Analytics,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReceiptsState(isLoading = true))
    val uiState: StateFlow<ReceiptsState> = _uiState.asStateFlow()

    init {
        analytics.screenOpened("receipts")
        launchCatching(onError = { e -> _uiState.update { it.copy(isLoading = false, errorMessage = e.message) } }) {
            val receipts = repository.receipts()
            _uiState.update { it.copy(isLoading = false, receipts = receipts) }
        }
        logReadyWhenLoaded(analytics, "receipts", uiState.map { it.isLoading })
    }

    fun errorShown() = _uiState.update { it.copy(errorMessage = null) }
}
