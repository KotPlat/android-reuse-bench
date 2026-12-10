package io.github.kotplat.reusebench.compose.a.screens

import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.kotplat.reusebench.compose.a.reuse.BaseViewModel
import io.github.kotplat.reusebench.compose.a.reuse.ScreenState
import io.github.kotplat.reusebench.core.Analytics
import io.github.kotplat.reusebench.core.Card
import io.github.kotplat.reusebench.core.WalletRepository
import javax.inject.Inject

data class HomeState(
    override val isLoading: Boolean = false,
    override val errorMessage: String? = null,
    val cards: List<Card> = emptyList(),
) : ScreenState

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: WalletRepository,
    analytics: Analytics,
) : BaseViewModel<HomeState, Nothing>(HomeState(), analytics, "home") {

    init { load() }

    fun load() {
        launchLoading {
            val cards = repository.cards()
            setState { copy(cards = cards) }
        }
    }

    override fun HomeState.withStatus(isLoading: Boolean, errorMessage: String?) =
        copy(isLoading = isLoading, errorMessage = errorMessage)
}
