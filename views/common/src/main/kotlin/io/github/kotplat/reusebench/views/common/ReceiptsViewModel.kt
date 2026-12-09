package io.github.kotplat.reusebench.views.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.kotplat.reusebench.core.Receipt
import io.github.kotplat.reusebench.core.WalletRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReceiptsUiState(
    val isLoading: Boolean = false,
    val receipts: List<Receipt> = emptyList(),
    val errorMessage: String? = null,
)

@HiltViewModel
class ReceiptsViewModel @Inject constructor(
    private val repository: WalletRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReceiptsUiState())
    val uiState: StateFlow<ReceiptsUiState> = _uiState

    init { load() }

    fun load() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            runCatching { repository.receipts() }
                .onSuccess { receipts -> _uiState.update { it.copy(isLoading = false, receipts = receipts) } }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, errorMessage = e.message) } }
        }
    }

    /** The screen calls this once it has shown the error. */
    fun errorShown() = _uiState.update { it.copy(errorMessage = null) }
}
