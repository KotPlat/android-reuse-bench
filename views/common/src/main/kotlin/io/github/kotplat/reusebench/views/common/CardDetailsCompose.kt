package io.github.kotplat.reusebench.views.common

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.kotplat.reusebench.core.Card
import io.github.kotplat.reusebench.core.formatMoney

/** M4: Card details drawn with Compose, shared by the four View versions like a layout. */
@Composable
fun CardDetailsCompose(card: Card?, isLoading: Boolean) {
    MaterialTheme {
        Box(Modifier.fillMaxSize()) {
            card?.let {
                Column(Modifier.padding(16.dp)) {
                    Text(it.bank, style = MaterialTheme.typography.titleLarge)
                    Text("•••• ${it.last4}")
                    Text(formatMoney(it.balanceCents), style = MaterialTheme.typography.headlineMedium)
                }
            }
            if (isLoading) CircularProgressIndicator(Modifier.align(Alignment.Center))
        }
    }
}
