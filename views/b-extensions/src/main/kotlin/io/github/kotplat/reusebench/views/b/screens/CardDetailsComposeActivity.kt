package io.github.kotplat.reusebench.views.b.screens

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint
import io.github.kotplat.reusebench.core.Analytics
import io.github.kotplat.reusebench.views.b.reuse.applySystemBarInsets
import io.github.kotplat.reusebench.views.b.reuse.collectOnStarted
import io.github.kotplat.reusebench.views.b.reuse.screenOpened
import io.github.kotplat.reusebench.views.b.reuse.showError
import io.github.kotplat.reusebench.views.common.CardDetailsCompose
import io.github.kotplat.reusebench.views.common.CardDetailsViewModel
import javax.inject.Inject

@AndroidEntryPoint
class CardDetailsComposeActivity : AppCompatActivity() {

    @Inject lateinit var analytics: Analytics

    private val viewModel: CardDetailsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val root = ComposeView(this).apply { applySystemBarInsets() }
        setContentView(root)
        analytics.screenOpened("card_details", savedInstanceState)

        root.setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            CardDetailsCompose(state.card, state.isLoading)
        }
        viewModel.uiState.collectOnStarted(this) { state ->
            state.errorMessage?.let {
                root.showError(it)
                viewModel.errorShown()
            }
        }
    }
}
