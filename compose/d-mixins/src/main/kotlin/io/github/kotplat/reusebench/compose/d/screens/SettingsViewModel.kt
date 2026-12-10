package io.github.kotplat.reusebench.compose.d.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.kotplat.reusebench.compose.d.reuse.TracksScreen
import io.github.kotplat.reusebench.core.Analytics
import javax.inject.Inject
import kotlinx.coroutines.launch

/** Nothing to load: it exists because the TracksScreen mixin lives on ViewModels. */
@HiltViewModel
class SettingsViewModel @Inject constructor(
    override val analytics: Analytics,
) : ViewModel(), TracksScreen {

    override val analyticsName get() = "settings"

    init {
        trackOpened()
        viewModelScope.launch { trackReady() } // nothing to load
    }
}
