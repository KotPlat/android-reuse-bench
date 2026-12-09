package io.github.kotplat.reusebench.views.d.screens

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import dagger.hilt.android.AndroidEntryPoint
import io.github.kotplat.reusebench.views.common.CardAdapter
import io.github.kotplat.reusebench.views.common.TransferViewModel
import io.github.kotplat.reusebench.views.common.databinding.FragmentCardPickerBinding
import io.github.kotplat.reusebench.views.d.reuse.CollectsViewState

@AndroidEntryPoint
class CardPickerFragment : Fragment(), CollectsViewState {

    private val viewModel: TransferViewModel by activityViewModels()

    // An interface cannot hold state, so the Fragment keeps the binding
    // itself and clears it when the view is destroyed.
    private var _binding: FragmentCardPickerBinding? = null
    private val binding get() = checkNotNull(_binding)

    private val adapter = CardAdapter { card -> viewModel.onCardSelected(card.id) }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCardPickerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.cards.adapter = adapter
        collectOnViewStarted(viewModel.uiState) { state ->
            adapter.submitList(state.cards)
            adapter.selectedId = state.selectedCardId
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
