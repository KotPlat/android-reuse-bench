package io.github.kotplat.reusebench.compose.common.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.kotplat.reusebench.compose.common.R

@Composable
fun SettingsContent(modifier: Modifier = Modifier) {
    Text(
        stringResource(R.string.settings_body),
        style = MaterialTheme.typography.bodyLarge,
        modifier = modifier.padding(16.dp),
    )
}
