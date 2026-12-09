package io.github.kotplat.reusebench.views.a.screens

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import dagger.hilt.android.AndroidEntryPoint
import io.github.kotplat.reusebench.core.formatMoney
import io.github.kotplat.reusebench.views.a.reuse.CoreActivity
import io.github.kotplat.reusebench.views.common.CardDetailsViewModel
import io.github.kotplat.reusebench.views.common.databinding.ActivityCardDetailsBinding

@AndroidEntryPoint
class CardDetailsActivity : CoreActivity<ActivityCardDetailsBinding>(ActivityCardDetailsBinding::inflate) {

    private val viewModel: CardDetailsViewModel by viewModels()

    override val analyticsName = "card_details"
    override val loadingView: View get() = binding.loading

    override fun setupViews(savedInstanceState: Bundle?) {
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    override fun observeState() {
        viewModel.uiState.collectOnStarted { state ->
            showLoading(state.isLoading)
            state.card?.let { card ->
                binding.bank.text = card.bank
                binding.last4.text = "•••• ${card.last4}"
                binding.balance.text = formatMoney(card.balanceCents)
            }
            renderError(state.errorMessage, viewModel::errorShown)
        }
    }
}
