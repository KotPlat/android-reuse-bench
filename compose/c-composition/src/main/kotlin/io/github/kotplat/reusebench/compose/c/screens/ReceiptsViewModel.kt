package io.github.kotplat.reusebench.compose.c.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.kotplat.reusebench.compose.c.reuse.ScreenStatus
import io.github.kotplat.reusebench.compose.c.reuse.StatusHolder
import io.github.kotplat.reusebench.core.Receipt
import io.github.kotplat.reusebench.core.WalletRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class ReceiptsViewModel @Inject constructor(
    private val repository: WalletRepository,
) : ViewModel(), ScreenStatus by StatusHolder() {

    private val _receipts = MutableStateFlow<List<Receipt>>(emptyList())
    val receipts: StateFlow<List<Receipt>> = _receipts.asStateFlow()

    init {
        viewModelScope.launch { track { _receipts.value = repository.receipts() } }
    }
}
