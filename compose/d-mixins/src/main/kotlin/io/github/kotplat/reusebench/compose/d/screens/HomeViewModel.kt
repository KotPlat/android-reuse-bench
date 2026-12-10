package io.github.kotplat.reusebench.compose.d.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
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
class HomeViewModel @Inject constructor(
    private val repository: WalletRepository,
    override val analytics: Analytics,
) : ViewModel(), HasScreenStatus, TracksScreen {

    override val analyticsName get() = "home"
    override val statusFlow = MutableStateFlow(Status())

    private val _cards = MutableStateFlow<List<Card>>(emptyList())
    val cards: StateFlow<List<Card>> = _cards.asStateFlow()

    init {
        trackOpened()
        load()
        viewModelScope.launch { trackReady(status) }
    }

    fun load() {
        viewModelScope.launch { withStatus { _cards.value = repository.cards() } }
    }
}
