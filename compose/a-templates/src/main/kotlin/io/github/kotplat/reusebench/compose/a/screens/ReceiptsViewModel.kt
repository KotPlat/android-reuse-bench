package io.github.kotplat.reusebench.compose.a.screens

import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.kotplat.reusebench.compose.a.reuse.BaseViewModel
import io.github.kotplat.reusebench.compose.a.reuse.ScreenState
import io.github.kotplat.reusebench.core.Analytics
import io.github.kotplat.reusebench.core.Receipt
import io.github.kotplat.reusebench.core.WalletRepository
import javax.inject.Inject

data class ReceiptsState(
    override val isLoading: Boolean = false,
    override val errorMessage: String? = null,
    val receipts: List<Receipt> = emptyList(),
) : ScreenState

@HiltViewModel
class ReceiptsViewModel @Inject constructor(
    private val repository: WalletRepository,
    analytics: Analytics,
) : BaseViewModel<ReceiptsState, Nothing>(ReceiptsState(), analytics, "receipts") {

    init {
        launchLoading {
            val receipts = repository.receipts()
            setState { copy(receipts = receipts) }
        }
    }

    override fun ReceiptsState.withStatus(isLoading: Boolean, errorMessage: String?) =
        copy(isLoading = isLoading, errorMessage = errorMessage)
}
