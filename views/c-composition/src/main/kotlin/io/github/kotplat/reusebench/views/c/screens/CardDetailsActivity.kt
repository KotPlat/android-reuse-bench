package io.github.kotplat.reusebench.views.c.screens

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import dagger.hilt.android.AndroidEntryPoint
import io.github.kotplat.reusebench.core.Analytics
import io.github.kotplat.reusebench.core.formatMoney
import io.github.kotplat.reusebench.views.c.reuse.LogScreenOpened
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

    private val binding by viewBinding(ActivityCardDetailsBinding::inflate)
    private val viewModel: CardDetailsViewModel by viewModels()
    private val feedback by lazy { ScreenFeedback(binding.root, binding.loading) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        lifecycle.addObserver(LogScreenOpened(analytics, "card_details", savedInstanceState))

        binding.toolbar.setNavigationOnClickListener { finish() }

        viewModel.uiState
            .flowWithLifecycle(lifecycle)
            .onEach { state ->
                feedback.showLoading(state.isLoading)
                state.card?.let { card ->
                    binding.bank.text = card.bank
                    binding.last4.text = "•••• ${card.last4}"
                    binding.balance.text = formatMoney(card.balanceCents)
                }
                state.errorMessage?.let {
                    feedback.showError(it)
                    viewModel.errorShown()
                }
            }
            .launchIn(lifecycleScope)
    }
}
