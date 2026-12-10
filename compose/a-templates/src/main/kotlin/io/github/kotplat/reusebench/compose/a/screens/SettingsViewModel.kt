package io.github.kotplat.reusebench.compose.a.screens

import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.kotplat.reusebench.compose.a.reuse.BaseViewModel
import io.github.kotplat.reusebench.compose.a.reuse.ScreenState
import io.github.kotplat.reusebench.core.Analytics
import javax.inject.Inject

data class SettingsState(
    override val isLoading: Boolean = false,
    override val errorMessage: String? = null,
) : ScreenState

/** Nothing to load: it exists because the template logs analytics from its ViewModel. */
@HiltViewModel
class SettingsViewModel @Inject constructor(
    analytics: Analytics,
) : BaseViewModel<SettingsState, Nothing>(SettingsState(), analytics, "settings") {

    override fun SettingsState.withStatus(isLoading: Boolean, errorMessage: String?) =
        copy(isLoading = isLoading, errorMessage = errorMessage)
}
