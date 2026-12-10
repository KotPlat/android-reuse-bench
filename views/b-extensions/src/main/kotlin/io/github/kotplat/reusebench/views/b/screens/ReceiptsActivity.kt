package io.github.kotplat.reusebench.views.b.screens

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import dagger.hilt.android.AndroidEntryPoint
import io.github.kotplat.reusebench.core.Analytics
import io.github.kotplat.reusebench.core.formatMoney
import io.github.kotplat.reusebench.views.b.reuse.collectOnStarted
import io.github.kotplat.reusebench.views.b.reuse.logReadyWhenLoaded
import io.github.kotplat.reusebench.views.b.reuse.screenOpened
import io.github.kotplat.reusebench.views.b.reuse.setContentBinding
import io.github.kotplat.reusebench.views.b.reuse.showError
import io.github.kotplat.reusebench.views.common.ReceiptsViewModel
import io.github.kotplat.reusebench.views.common.databinding.ActivityReceiptsBinding
import javax.inject.Inject

@AndroidEntryPoint
class ReceiptsActivity : AppCompatActivity() {

    @Inject lateinit var analytics: Analytics

    private val viewModel: ReceiptsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = setContentBinding(ActivityReceiptsBinding::inflate)
        analytics.screenOpened("receipts", savedInstanceState)

        binding.toolbar.setNavigationOnClickListener { finish() }

        viewModel.uiState.collectOnStarted(this) { state ->
            binding.loading.isVisible = state.isLoading
            logReadyWhenLoaded(analytics, "receipts", state.isLoading)
            binding.receipts.text = state.receipts.joinToString("\n") { "${formatMoney(it.amountCents)} → ${it.toPhone}" }
            state.errorMessage?.let {
                binding.root.showError(it)
                viewModel.errorShown()
            }
        }
    }
}
