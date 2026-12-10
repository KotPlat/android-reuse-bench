package io.github.kotplat.reusebench.views.d.screens

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import dagger.hilt.android.AndroidEntryPoint
import io.github.kotplat.reusebench.core.Analytics
import io.github.kotplat.reusebench.views.common.CardAdapter
import io.github.kotplat.reusebench.views.common.CardDetailsViewModel
import io.github.kotplat.reusebench.views.common.HomeViewModel
import io.github.kotplat.reusebench.views.common.databinding.ActivityHomeBinding
import io.github.kotplat.reusebench.views.d.reuse.CollectsState
import io.github.kotplat.reusebench.views.d.reuse.EdgeToEdgeScreen
import io.github.kotplat.reusebench.views.d.reuse.HasLoading
import io.github.kotplat.reusebench.views.d.reuse.ShowsErrors
import io.github.kotplat.reusebench.views.d.reuse.TracksScreen
import javax.inject.Inject

@AndroidEntryPoint
class HomeActivity : AppCompatActivity(), EdgeToEdgeScreen, CollectsState, HasLoading, ShowsErrors, TracksScreen {

    @Inject override lateinit var analytics: Analytics
    override val analyticsName = "home"

    private val binding by lazy { ActivityHomeBinding.inflate(layoutInflater) }
    private val viewModel: HomeViewModel by viewModels()

    override val loadingView: View get() = binding.loading
    override val errorAnchor: View get() = binding.root

    private val adapter = CardAdapter { card ->
        startActivity(
            Intent(this, CardDetailsActivity::class.java)
                .putExtra(CardDetailsViewModel.EXTRA_CARD_ID, card.id),
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentEdgeToEdge(binding.root)
        trackOpened(savedInstanceState)

        binding.cards.adapter = adapter
        binding.retryButton.setOnClickListener { viewModel.load() }
        binding.transferButton.setOnClickListener { startActivity(Intent(this, TransferActivity::class.java)) }
        binding.receiptsButton.setOnClickListener { startActivity(Intent(this, ReceiptsActivity::class.java)) }
        binding.settingsButton.setOnClickListener { startActivity(Intent(this, SettingsActivity::class.java)) }

        viewModel.uiState.collectOnStarted { state ->
            showLoading(state.isLoading)
            trackReady(state.isLoading)
            adapter.submitList(state.cards)
            binding.errorState.isVisible = state.errorMessage != null
            binding.content.isVisible = state.errorMessage == null
            state.errorMessage?.let(::showError)
        }
    }

    /** Home overrides the default: a full-screen error with a retry button. */
    override fun showError(message: String) {
        binding.errorMessage.text = message
    }
}
