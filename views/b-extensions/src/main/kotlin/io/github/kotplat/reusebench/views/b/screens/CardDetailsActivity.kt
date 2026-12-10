package io.github.kotplat.reusebench.views.b.screens

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import dagger.hilt.android.AndroidEntryPoint
import io.github.kotplat.reusebench.core.Analytics
import io.github.kotplat.reusebench.core.formatMoney
import io.github.kotplat.reusebench.views.b.reuse.collectOnStarted
import io.github.kotplat.reusebench.views.b.reuse.logReadyWhenLoaded
import io.github.kotplat.reusebench.views.b.reuse.screenOpened
import io.github.kotplat.reusebench.views.b.reuse.setContentBinding
import io.github.kotplat.reusebench.views.common.CardDetailsViewModel
import io.github.kotplat.reusebench.views.common.databinding.ActivityCardDetailsBinding
import javax.inject.Inject

@AndroidEntryPoint
class CardDetailsActivity : AppCompatActivity() {

    @Inject lateinit var analytics: Analytics

    private val viewModel: CardDetailsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = setContentBinding(ActivityCardDetailsBinding::inflate)
        analytics.screenOpened("card_details", savedInstanceState)

        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.retryButton.setOnClickListener { viewModel.load() }

        viewModel.uiState.collectOnStarted(this) { state ->
            binding.loading.isVisible = state.isLoading
            logReadyWhenLoaded(analytics, "card_details", state.isLoading)
            state.card?.let { card ->
                binding.bank.text = card.bank
                binding.last4.text = "•••• ${card.last4}"
                binding.balance.text = formatMoney(card.balanceCents)
            }
            // Card details shows errors full screen instead of the default message.
            binding.errorState.isVisible = state.errorMessage != null
            binding.content.isVisible = state.errorMessage == null
            binding.errorMessage.text = state.errorMessage
        }
    }
}
