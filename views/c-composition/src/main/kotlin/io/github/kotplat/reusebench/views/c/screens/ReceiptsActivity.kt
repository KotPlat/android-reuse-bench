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
import io.github.kotplat.reusebench.views.c.reuse.LogScreenReady
import io.github.kotplat.reusebench.views.c.reuse.ScreenFeedback
import io.github.kotplat.reusebench.views.c.reuse.viewBinding
import io.github.kotplat.reusebench.views.common.ReceiptsViewModel
import io.github.kotplat.reusebench.views.common.databinding.ActivityReceiptsBinding
import javax.inject.Inject
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

@AndroidEntryPoint
class ReceiptsActivity : AppCompatActivity() {

    @Inject lateinit var analytics: Analytics
    private val ready by lazy { LogScreenReady(this, analytics, "receipts") }

    private val binding by viewBinding(ActivityReceiptsBinding::inflate)
    private val viewModel: ReceiptsViewModel by viewModels()
    private val feedback by lazy { ScreenFeedback(binding.root, binding.loading) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        lifecycle.addObserver(LogScreenOpened(analytics, "receipts", savedInstanceState))

        binding.toolbar.setNavigationOnClickListener { finish() }

        viewModel.uiState
            .flowWithLifecycle(lifecycle)
            .onEach { state ->
                feedback.showLoading(state.isLoading)
                ready.onState(state.isLoading)
                binding.receipts.text = state.receipts.joinToString("\n") { "${formatMoney(it.amountCents)} → ${it.toPhone}" }
                state.errorMessage?.let {
                    feedback.showError(it)
                    viewModel.errorShown()
                }
            }
            .launchIn(lifecycleScope)
    }
}
