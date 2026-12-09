package io.github.kotplat.reusebench.compose.common.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.kotplat.reusebench.core.Card
import io.github.kotplat.reusebench.core.formatMoney

@Composable
fun CardItem(card: Card, onClick: () -> Unit, modifier: Modifier = Modifier, selected: Boolean = false) {
    val colors = if (selected) {
        androidx.compose.material3.CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
        )
    } else {
        androidx.compose.material3.CardDefaults.outlinedCardColors()
    }
    OutlinedCard(onClick = onClick, colors = colors, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(card.bank, style = MaterialTheme.typography.titleMedium)
            Text("•••• ${card.last4}", style = MaterialTheme.typography.bodyMedium)
            Text(
                formatMoney(card.balanceCents),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}
