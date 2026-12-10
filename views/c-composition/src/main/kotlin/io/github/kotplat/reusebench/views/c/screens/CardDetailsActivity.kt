package io.github.kotplat.reusebench.views.c.screens

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import dagger.hilt.android.AndroidEntryPoint
import io.github.kotplat.reusebench.core.Analytics
import io.github.kotplat.reusebench.core.formatMoney
import io.github.kotplat.reusebench.views.c.reuse.LogScreenOpened
import io.github.kotplat.reusebench.views.c.reuse.LogScreenReady
import io.github.kotplat.reusebench.views.c.reuse.ScreenFeedback
import io.github.kotplat.reusebench.views.c.reuse.viewBinding
import io.github.kotplat.reusebench.views.common.CardDetailsViewModel
import io.github.kotplat.reusebench.views.common.databinding.ActivityCardDetailsBinding
import javax.inject.Inject
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

@AndroidEntryPoint
class CardDetailsActivity : AppCompatActivity() {

    @Inject lateinit var analytics: Analytics
    private val ready by lazy { LogScreenReady(this, analytics, "card_details") }

    private val binding by viewBinding(ActivityCardDetailsBinding::inflate)
    private val viewModel: CardDetailsViewModel by viewModels()
    // Card details shows errors full screen instead of the default message.
    private val feedback by lazy {
        ScreenFeedback(binding.root, binding.loading, onError = { binding.errorMessage.text = it })
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        lifecycle.addObserver(LogScreenOpened(analytics, "card_details", savedInstanceState))

        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.retryButton.setOnClickListener { viewModel.load() }

        viewModel.uiState
            .flowWithLifecycle(lifecycle)
            .onEach { state ->
                feedback.showLoading(state.isLoading)
                ready.onState(state.isLoading)
                state.card?.let { card ->
                    binding.bank.text = card.bank
                    binding.last4.text = "•••• ${card.last4}"
                    binding.balance.text = formatMoney(card.balanceCents)
                }
                binding.errorState.isVisible = state.errorMessage != null
                binding.content.isVisible = state.errorMessage == null
                state.errorMessage?.let(feedback::showError)
            }
            .launchIn(lifecycleScope)
    }
}
