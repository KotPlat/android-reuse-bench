package io.github.kotplat.reusebench.compose.c.screens

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.kotplat.reusebench.compose.c.reuse.ScreenStatus
import io.github.kotplat.reusebench.compose.c.reuse.StatusHolder
import io.github.kotplat.reusebench.compose.common.CardDetailsRoute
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
) : ViewModel(), ScreenStatus by StatusHolder() {

    private val cardId = savedStateHandle.toRoute<CardDetailsRoute>().cardId

    private val _card = MutableStateFlow<Card?>(null)
    val card: StateFlow<Card?> = _card.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch { track { _card.value = repository.card(cardId) } }
    }
}
