package io.github.kotplat.reusebench.views.d.screens

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import dagger.hilt.android.AndroidEntryPoint
import io.github.kotplat.reusebench.core.Analytics
import io.github.kotplat.reusebench.core.formatMoney
import io.github.kotplat.reusebench.views.common.ReceiptsViewModel
import io.github.kotplat.reusebench.views.common.databinding.ActivityReceiptsBinding
import io.github.kotplat.reusebench.views.d.reuse.CollectsState
import io.github.kotplat.reusebench.views.d.reuse.EdgeToEdgeScreen
import io.github.kotplat.reusebench.views.d.reuse.HasLoading
import io.github.kotplat.reusebench.views.d.reuse.ShowsErrors
import io.github.kotplat.reusebench.views.d.reuse.TracksScreen
import javax.inject.Inject

@AndroidEntryPoint
class ReceiptsActivity : AppCompatActivity(), EdgeToEdgeScreen, CollectsState, HasLoading, ShowsErrors, TracksScreen {

    @Inject override lateinit var analytics: Analytics
    override val analyticsName = "receipts"

    private val binding by lazy { ActivityReceiptsBinding.inflate(layoutInflater) }
    private val viewModel: ReceiptsViewModel by viewModels()

    override val loadingView: View get() = binding.loading
    override val errorAnchor: View get() = binding.root

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentEdgeToEdge(binding.root)
        trackOpened(savedInstanceState)

        binding.toolbar.setNavigationOnClickListener { finish() }

        viewModel.uiState.collectOnStarted { state ->
            showLoading(state.isLoading)
            trackReady(state.isLoading)
            binding.receipts.text = state.receipts.joinToString("\n") { "${formatMoney(it.amountCents)} → ${it.toPhone}" }
            state.errorMessage?.let {
                showError(it)
                viewModel.errorShown()
            }
        }
    }
}
