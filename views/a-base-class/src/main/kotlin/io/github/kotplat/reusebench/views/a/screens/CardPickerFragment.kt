package io.github.kotplat.reusebench.views.a.screens

import android.os.Bundle
import androidx.fragment.app.activityViewModels
import dagger.hilt.android.AndroidEntryPoint
import io.github.kotplat.reusebench.views.a.reuse.CoreFragment
import io.github.kotplat.reusebench.views.common.CardAdapter
import io.github.kotplat.reusebench.views.common.TransferViewModel
import io.github.kotplat.reusebench.views.common.databinding.FragmentCardPickerBinding

@AndroidEntryPoint
class CardPickerFragment : CoreFragment<FragmentCardPickerBinding>(FragmentCardPickerBinding::inflate) {

    private val viewModel: TransferViewModel by activityViewModels()

    private val adapter = CardAdapter { card -> viewModel.onCardSelected(card.id) }

    override fun setupViews(savedInstanceState: Bundle?) {
        binding.cards.adapter = adapter
    }

    override fun observeState() {
        viewModel.uiState.collectOnStarted { state ->
            adapter.submitList(state.cards)
            adapter.selectedId = state.selectedCardId
        }
    }
}
