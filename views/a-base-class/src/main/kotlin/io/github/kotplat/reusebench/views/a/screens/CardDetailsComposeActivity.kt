package io.github.kotplat.reusebench.views.a.screens

import android.os.Bundle
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint
import io.github.kotplat.reusebench.views.a.reuse.ComposeBinding
import io.github.kotplat.reusebench.views.a.reuse.CoreActivity
import io.github.kotplat.reusebench.views.common.CardDetailsCompose
import io.github.kotplat.reusebench.views.common.CardDetailsViewModel

@AndroidEntryPoint
class CardDetailsComposeActivity : CoreActivity<ComposeBinding>(::ComposeBinding) {

    private val viewModel: CardDetailsViewModel by viewModels()

    override val analyticsName = "card_details"

    override fun setupViews(savedInstanceState: Bundle?) {
        binding.root.setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            CardDetailsCompose(state.card, state.isLoading)
        }
    }

    override fun observeState() {
        viewModel.uiState.collectOnStarted { state -> renderError(state.errorMessage, viewModel::errorShown) }
    }
}
