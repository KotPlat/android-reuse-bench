package io.github.kotplat.reusebench.compose.common.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.kotplat.reusebench.compose.common.R

@Composable
fun HomeActions(
    onTransfer: () -> Unit,
    onSettings: () -> Unit,
    modifier: Modifier = Modifier,
    onReceipts: (() -> Unit)? = null,
) {
    Row(modifier.navigationBarsPadding().padding(16.dp)) {
        Button(onClick = onTransfer, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.transfer_title)) }
        onReceipts?.let { TextButton(onClick = it) { Text(stringResource(R.string.receipts_title)) } }
        TextButton(onClick = onSettings) { Text(stringResource(R.string.settings)) }
    }
}
