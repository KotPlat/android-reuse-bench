package io.github.kotplat.reusebench.compose.a.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import io.github.kotplat.reusebench.compose.a.reuse.AppScaffold
import io.github.kotplat.reusebench.compose.common.R
import io.github.kotplat.reusebench.compose.common.ui.SettingsContent

/** No ViewModel, no loading, no analytics: the screen that does not fit. */
@Composable
fun SettingsScreen(onBack: () -> Unit) {
    AppScaffold(title = stringResource(R.string.settings_title), onBack = onBack) { padding ->
        SettingsContent(Modifier.padding(padding))
    }
}
