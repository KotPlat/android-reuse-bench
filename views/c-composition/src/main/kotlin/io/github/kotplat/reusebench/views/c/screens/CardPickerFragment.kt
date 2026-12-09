package io.github.kotplat.reusebench.views.c.screens

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import dagger.hilt.android.AndroidEntryPoint
import io.github.kotplat.reusebench.views.c.reuse.viewBinding
import io.github.kotplat.reusebench.views.common.CardAdapter
import io.github.kotplat.reusebench.views.common.R
import io.github.kotplat.reusebench.views.common.TransferViewModel
import io.github.kotplat.reusebench.views.common.databinding.FragmentCardPickerBinding
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

@AndroidEntryPoint
class CardPickerFragment : Fragment(R.layout.fragment_card_picker) {

    private val binding by viewBinding(FragmentCardPickerBinding::bind)
    private val viewModel: TransferViewModel by activityViewModels()

    private val adapter = CardAdapter { card -> viewModel.onCardSelected(card.id) }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.cards.adapter = adapter
        viewModel.uiState
            .flowWithLifecycle(viewLifecycleOwner.lifecycle)
            .onEach { state ->
                adapter.submitList(state.cards)
                adapter.selectedId = state.selectedCardId
            }
            .launchIn(viewLifecycleOwner.lifecycleScope)
    }
}
