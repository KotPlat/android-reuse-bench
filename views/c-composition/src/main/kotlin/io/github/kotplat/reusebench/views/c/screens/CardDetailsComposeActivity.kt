package io.github.kotplat.reusebench.views.c.screens

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import dagger.hilt.android.AndroidEntryPoint
import io.github.kotplat.reusebench.core.Analytics
import io.github.kotplat.reusebench.views.c.reuse.LogScreenOpened
import io.github.kotplat.reusebench.views.c.reuse.ScreenFeedback
import io.github.kotplat.reusebench.views.common.CardDetailsCompose
import io.github.kotplat.reusebench.views.common.CardDetailsViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

@AndroidEntryPoint
class CardDetailsComposeActivity : AppCompatActivity() {

    @Inject lateinit var analytics: Analytics

    private val viewModel: CardDetailsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = ComposeView(this)
        setContentView(root)
        lifecycle.addObserver(LogScreenOpened(analytics, "card_details", savedInstanceState))
        val feedback = ScreenFeedback(root)

        root.setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            CardDetailsCompose(state.card, state.isLoading)
        }
        viewModel.uiState
            .flowWithLifecycle(lifecycle)
            .onEach { state ->
                state.errorMessage?.let {
                    feedback.showError(it)
                    viewModel.errorShown()
                }
            }
            .launchIn(lifecycleScope)
    }
}
