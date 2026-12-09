package io.github.kotplat.reusebench.compose.c.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.kotplat.reusebench.compose.c.reuse.ScreenStatus
import io.github.kotplat.reusebench.compose.c.reuse.StatusHolder
import io.github.kotplat.reusebench.core.Card
import io.github.kotplat.reusebench.core.WalletRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: WalletRepository,
) : ViewModel(), ScreenStatus by StatusHolder() {

    private val _cards = MutableStateFlow<List<Card>>(emptyList())
    val cards: StateFlow<List<Card>> = _cards.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch { track { repository.cards() }?.let { _cards.value = it } }
    }
}
