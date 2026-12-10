package io.github.kotplat.reusebench.compose.c.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import io.github.kotplat.reusebench.compose.c.reuse.TrackScreenOpened
import io.github.kotplat.reusebench.compose.c.reuse.TrackScreenReady
import io.github.kotplat.reusebench.compose.common.R
import io.github.kotplat.reusebench.compose.common.ui.BackButton
import io.github.kotplat.reusebench.compose.common.ui.SettingsContent

/** No ViewModel, no loading: the screen that does not fit. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(onBack: () -> Unit) {
    TrackScreenOpened("settings")
    TrackScreenReady("settings", isLoading = false)
    Scaffold(
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.settings_title)) }, navigationIcon = { BackButton(onBack) })
        },
    ) { padding ->
        SettingsContent(Modifier.padding(padding))
    }
}
