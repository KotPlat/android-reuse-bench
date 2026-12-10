package io.github.kotplat.reusebench.compose.b.screens

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.kotplat.reusebench.core.Analytics
import javax.inject.Inject

/** Nothing to load: it exists so "screen opened" logs once per visit, like the other screens. */
@HiltViewModel
class SettingsViewModel @Inject constructor(analytics: Analytics) : ViewModel() {
    init {
        analytics.screenOpened("settings")
        analytics.screenReady("settings") // nothing to load
    }
}
