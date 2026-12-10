package io.github.kotplat.reusebench.compose.d.screens

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.kotplat.reusebench.compose.common.CardDetailsRoute
import io.github.kotplat.reusebench.compose.d.reuse.HasScreenStatus
import io.github.kotplat.reusebench.compose.d.reuse.Status
import io.github.kotplat.reusebench.compose.d.reuse.TracksScreen
import io.github.kotplat.reusebench.core.Analytics
import io.github.kotplat.reusebench.core.Card
import io.github.kotplat.reusebench.core.WalletRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class CardDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: WalletRepository,
    override val analytics: Analytics,
) : ViewModel(), HasScreenStatus, TracksScreen {

    override val analyticsName get() = "card_details"
    override val statusFlow = MutableStateFlow(Status())

    private val cardId = savedStateHandle.toRoute<CardDetailsRoute>().cardId

    private val _card = MutableStateFlow<Card?>(null)
    val card: StateFlow<Card?> = _card.asStateFlow()

    init {
        trackOpened()
        load()
        viewModelScope.launch { trackReady(status) }
    }

    fun load() {
        viewModelScope.launch { withStatus { _card.value = repository.card(cardId) } }
    }
}
