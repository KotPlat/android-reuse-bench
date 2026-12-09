package io.github.kotplat.reusebench.views.b.screens

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import dagger.hilt.android.AndroidEntryPoint
import io.github.kotplat.reusebench.views.b.reuse.collectOnViewStarted
import io.github.kotplat.reusebench.views.common.CardAdapter
import io.github.kotplat.reusebench.views.common.R
import io.github.kotplat.reusebench.views.common.TransferViewModel
import io.github.kotplat.reusebench.views.common.databinding.FragmentCardPickerBinding

@AndroidEntryPoint
class CardPickerFragment : Fragment(R.layout.fragment_card_picker) {

    private val viewModel: TransferViewModel by activityViewModels()

    private val adapter = CardAdapter { card -> viewModel.onCardSelected(card.id) }

    // The binding is a local, not a field: nothing outlives the view, so
    // there is nothing to clear in onDestroyView.
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentCardPickerBinding.bind(view)
        binding.cards.adapter = adapter
        viewModel.uiState.collectOnViewStarted(this) { state ->
            adapter.submitList(state.cards)
            adapter.selectedId = state.selectedCardId
        }
    }
}
