package io.github.kotplat.reusebench.views.a.screens

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import dagger.hilt.android.AndroidEntryPoint
import io.github.kotplat.reusebench.core.formatMoney
import io.github.kotplat.reusebench.views.a.reuse.CoreActivity
import io.github.kotplat.reusebench.views.common.ReceiptsViewModel
import io.github.kotplat.reusebench.views.common.databinding.ActivityReceiptsBinding

@AndroidEntryPoint
class ReceiptsActivity : CoreActivity<ActivityReceiptsBinding>(ActivityReceiptsBinding::inflate) {

    private val viewModel: ReceiptsViewModel by viewModels()

    override val analyticsName = "receipts"
    override val loadingView: View get() = binding.loading

    override fun setupViews(savedInstanceState: Bundle?) {
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    override fun observeState() {
        viewModel.uiState.collectOnStarted { state ->
            showLoading(state.isLoading)
            binding.receipts.text = state.receipts.joinToString("\n") { "${formatMoney(it.amountCents)} → ${it.toPhone}" }
            renderError(state.errorMessage, viewModel::errorShown)
        }
    }
}
