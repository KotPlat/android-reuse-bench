package io.github.kotplat.reusebench.compose.common.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.kotplat.reusebench.core.Receipt
import io.github.kotplat.reusebench.core.formatMoney

@Composable
fun ReceiptList(receipts: List<Receipt>, modifier: Modifier = Modifier) {
    LazyColumn(modifier.fillMaxSize()) {
        items(receipts, key = { it.id }) { receipt ->
            ListItem(
                headlineContent = { Text(formatMoney(receipt.amountCents)) },
                supportingContent = { Text(receipt.toPhone) },
            )
        }
    }
}
