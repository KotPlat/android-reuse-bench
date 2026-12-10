package io.github.kotplat.reusebench.views.b.screens

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import dagger.hilt.android.AndroidEntryPoint
import io.github.kotplat.reusebench.views.b.reuse.collectOnStarted
import io.github.kotplat.reusebench.views.b.reuse.setContentBinding
import io.github.kotplat.reusebench.views.b.reuse.start
import io.github.kotplat.reusebench.views.common.CardAdapter
import io.github.kotplat.reusebench.views.common.CardDetailsViewModel
import io.github.kotplat.reusebench.views.common.HomeViewModel
import io.github.kotplat.reusebench.views.common.databinding.ActivityHomeBinding

@AndroidEntryPoint
class HomeActivity : AppCompatActivity() {

    private val viewModel: HomeViewModel by viewModels()

    private val adapter = CardAdapter { card ->
        start<CardDetailsActivity>(CardDetailsViewModel.EXTRA_CARD_ID to card.id)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = setContentBinding(ActivityHomeBinding::inflate)

        binding.cards.adapter = adapter
        binding.retryButton.setOnClickListener { viewModel.load() }
        binding.transferButton.setOnClickListener { start<TransferActivity>() }
        binding.receiptsButton.setOnClickListener { start<ReceiptsActivity>() }
        binding.settingsButton.setOnClickListener { start<SettingsActivity>() }

        viewModel.uiState.collectOnStarted(this) { state ->
            binding.loading.isVisible = state.isLoading
            adapter.submitList(state.cards)
            // Home shows errors full screen instead of the default message.
            binding.errorState.isVisible = state.errorMessage != null
            binding.content.isVisible = state.errorMessage == null
            binding.errorMessage.text = state.errorMessage
        }
    }
}
