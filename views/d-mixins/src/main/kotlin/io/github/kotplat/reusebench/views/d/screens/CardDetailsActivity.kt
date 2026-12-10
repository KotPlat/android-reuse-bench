package io.github.kotplat.reusebench.views.d.screens

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import dagger.hilt.android.AndroidEntryPoint
import io.github.kotplat.reusebench.core.Analytics
import io.github.kotplat.reusebench.core.formatMoney
import io.github.kotplat.reusebench.views.common.CardDetailsViewModel
import io.github.kotplat.reusebench.views.common.databinding.ActivityCardDetailsBinding
import io.github.kotplat.reusebench.views.d.reuse.CollectsState
import io.github.kotplat.reusebench.views.d.reuse.EdgeToEdgeScreen
import io.github.kotplat.reusebench.views.d.reuse.HasLoading
import io.github.kotplat.reusebench.views.d.reuse.ShowsErrors
import io.github.kotplat.reusebench.views.d.reuse.TracksScreen
import javax.inject.Inject

@AndroidEntryPoint
class CardDetailsActivity :
    AppCompatActivity(), EdgeToEdgeScreen, CollectsState, HasLoading, ShowsErrors, TracksScreen {

    @Inject override lateinit var analytics: Analytics
    override val analyticsName = "card_details"

    private val binding by lazy { ActivityCardDetailsBinding.inflate(layoutInflater) }
    private val viewModel: CardDetailsViewModel by viewModels()

    override val loadingView: View get() = binding.loading
    override val errorAnchor: View get() = binding.root

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentEdgeToEdge(binding.root)
        trackOpened(savedInstanceState)

        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.retryButton.setOnClickListener { viewModel.load() }

        viewModel.uiState.collectOnStarted { state ->
            showLoading(state.isLoading)
            trackReady(state.isLoading)
            state.card?.let { card ->
                binding.bank.text = card.bank
                binding.last4.text = "•••• ${card.last4}"
                binding.balance.text = formatMoney(card.balanceCents)
            }
            binding.errorState.isVisible = state.errorMessage != null
            binding.content.isVisible = state.errorMessage == null
            state.errorMessage?.let(::showError)
        }
    }

    /** Card details overrides the default: a full-screen error with a retry button. */
    override fun showError(message: String) {
        binding.errorMessage.text = message
    }
}
