package io.github.kotplat.reusebench.views.c.screens

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import dagger.hilt.android.AndroidEntryPoint
import io.github.kotplat.reusebench.core.Analytics
import io.github.kotplat.reusebench.views.c.reuse.LogScreenOpened
import io.github.kotplat.reusebench.views.c.reuse.LogScreenReady
import io.github.kotplat.reusebench.views.c.reuse.ScreenFeedback
import io.github.kotplat.reusebench.views.c.reuse.viewBinding
import io.github.kotplat.reusebench.views.common.CardAdapter
import io.github.kotplat.reusebench.views.common.CardDetailsViewModel
import io.github.kotplat.reusebench.views.common.HomeViewModel
import io.github.kotplat.reusebench.views.common.databinding.ActivityHomeBinding
import javax.inject.Inject
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

@AndroidEntryPoint
class HomeActivity : AppCompatActivity() {

    @Inject lateinit var analytics: Analytics
    private val ready by lazy { LogScreenReady(this, analytics, "home") }

    private val binding by viewBinding(ActivityHomeBinding::inflate)
    private val viewModel: HomeViewModel by viewModels()

    // Home shows errors full screen instead of the default message.
    private val feedback by lazy {
        ScreenFeedback(binding.root, binding.loading, onError = { binding.errorMessage.text = it })
    }

    private val adapter = CardAdapter { card ->
        startActivity(
            Intent(this, CardDetailsActivity::class.java)
                .putExtra(CardDetailsViewModel.EXTRA_CARD_ID, card.id),
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        lifecycle.addObserver(LogScreenOpened(analytics, "home", savedInstanceState))

        binding.cards.adapter = adapter
        binding.retryButton.setOnClickListener { viewModel.load() }
        binding.transferButton.setOnClickListener { startActivity(Intent(this, TransferActivity::class.java)) }
        binding.receiptsButton.setOnClickListener { startActivity(Intent(this, ReceiptsActivity::class.java)) }
        binding.settingsButton.setOnClickListener { startActivity(Intent(this, SettingsActivity::class.java)) }

        viewModel.uiState
            .flowWithLifecycle(lifecycle)
            .onEach { state ->
                feedback.showLoading(state.isLoading)
                ready.onState(state.isLoading)
                adapter.submitList(state.cards)
                binding.errorState.isVisible = state.errorMessage != null
                binding.content.isVisible = state.errorMessage == null
                state.errorMessage?.let(feedback::showError)
            }
            .launchIn(lifecycleScope)
    }
}
