package io.github.kotplat.reusebench.compose.common.ui

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.runtime.Composable
import io.github.kotplat.reusebench.core.Card

/** The Compose stand-in for the View track's CardPickerFragment. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardPickerSheet(
    cards: List<Card>,
    selectedId: String?,
    onSelect: (Card) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        CardList(cards, onCardClick = onSelect, selectedId = selectedId)
    }
}
