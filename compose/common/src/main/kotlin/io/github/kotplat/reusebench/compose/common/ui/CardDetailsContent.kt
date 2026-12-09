package io.github.kotplat.reusebench.compose.common.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.kotplat.reusebench.core.Card
import io.github.kotplat.reusebench.core.formatMoney

@Composable
fun CardDetailsContent(card: Card, modifier: Modifier = Modifier) {
    Column(modifier.padding(16.dp)) {
        Text(card.bank, style = MaterialTheme.typography.titleLarge)
        Text("•••• ${card.last4}", style = MaterialTheme.typography.bodyLarge)
        Text(
            formatMoney(card.balanceCents),
            style = MaterialTheme.typography.displaySmall,
            modifier = Modifier.padding(top = 16.dp),
        )
    }
}
