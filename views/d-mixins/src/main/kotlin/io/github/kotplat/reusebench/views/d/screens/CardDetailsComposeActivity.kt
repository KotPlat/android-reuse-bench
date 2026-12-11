package io.github.kotplat.reusebench.views.d.screens

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint
import io.github.kotplat.reusebench.core.Analytics
import io.github.kotplat.reusebench.views.common.CardDetailsCompose
import io.github.kotplat.reusebench.views.common.CardDetailsViewModel
import io.github.kotplat.reusebench.views.d.reuse.CollectsState
import io.github.kotplat.reusebench.views.d.reuse.EdgeToEdgeScreen
import io.github.kotplat.reusebench.views.d.reuse.ShowsErrors
import io.github.kotplat.reusebench.views.d.reuse.TracksScreen
import javax.inject.Inject

@AndroidEntryPoint
class CardDetailsComposeActivity :
    AppCompatActivity(), EdgeToEdgeScreen, CollectsState, ShowsErrors, TracksScreen {

    @Inject override lateinit var analytics: Analytics
    override val analyticsName = "card_details"

    private val root by lazy { ComposeView(this) }
    private val viewModel: CardDetailsViewModel by viewModels()

    override val errorAnchor: View get() = root

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentEdgeToEdge(root)
        trackOpened(savedInstanceState)

        root.setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            CardDetailsCompose(state.card, state.isLoading)
        }
        viewModel.uiState.collectOnStarted { state ->
            state.errorMessage?.let {
                showError(it)
                viewModel.errorShown()
            }
        }
    }
}
