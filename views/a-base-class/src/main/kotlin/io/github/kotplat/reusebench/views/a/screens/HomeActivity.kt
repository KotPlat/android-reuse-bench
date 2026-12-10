package io.github.kotplat.reusebench.views.a.screens

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.core.view.isVisible
import dagger.hilt.android.AndroidEntryPoint
import io.github.kotplat.reusebench.views.a.reuse.CoreActivity
import io.github.kotplat.reusebench.views.common.CardAdapter
import io.github.kotplat.reusebench.views.common.CardDetailsViewModel
import io.github.kotplat.reusebench.views.common.HomeViewModel
import io.github.kotplat.reusebench.views.common.databinding.ActivityHomeBinding

@AndroidEntryPoint
class HomeActivity : CoreActivity<ActivityHomeBinding>(ActivityHomeBinding::inflate) {

    private val viewModel: HomeViewModel by viewModels()

    private val adapter = CardAdapter { card ->
        startActivity(
            Intent(this, CardDetailsActivity::class.java)
                .putExtra(CardDetailsViewModel.EXTRA_CARD_ID, card.id),
        )
    }

    override val analyticsName = "home"
    override val loadingView: View get() = binding.loading

    override fun setupViews(savedInstanceState: Bundle?) {
        binding.cards.adapter = adapter
        binding.retryButton.setOnClickListener { viewModel.load() }
        binding.transferButton.setOnClickListener { startActivity(Intent(this, TransferActivity::class.java)) }
        binding.receiptsButton.setOnClickListener { startActivity(Intent(this, ReceiptsActivity::class.java)) }
        binding.settingsButton.setOnClickListener { startActivity(Intent(this, SettingsActivity::class.java)) }
    }

    override fun observeState() {
        viewModel.uiState.collectOnStarted { state ->
            showLoading(state.isLoading)
            adapter.submitList(state.cards)
            renderError(state.errorMessage)
        }
    }

    /** Home overrides the default: a full-screen error with a retry button. */
    override fun renderError(message: String?, onShown: () -> Unit) {
        binding.errorState.isVisible = message != null
        binding.content.isVisible = message == null
        binding.errorMessage.text = message
    }
}
