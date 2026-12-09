package io.github.kotplat.reusebench.views.a.screens

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.fragment.app.commit
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import io.github.kotplat.reusebench.core.TransferError
import io.github.kotplat.reusebench.core.formatMoney
import io.github.kotplat.reusebench.views.a.reuse.CoreActivity
import io.github.kotplat.reusebench.views.common.R
import io.github.kotplat.reusebench.views.common.TransferEvent
import io.github.kotplat.reusebench.views.common.TransferViewModel
import io.github.kotplat.reusebench.views.common.databinding.ActivityTransferBinding

@AndroidEntryPoint
class TransferActivity : CoreActivity<ActivityTransferBinding>(ActivityTransferBinding::inflate) {

    private val viewModel: TransferViewModel by viewModels()

    override val analyticsName = "transfer"
    override val loadingView: View get() = binding.loading

    override fun setupViews(savedInstanceState: Bundle?) {
        binding.toolbar.setNavigationOnClickListener { finish() }
        if (savedInstanceState == null) {
            supportFragmentManager.commit { replace(R.id.pickerContainer, CardPickerFragment()) }
        }
        binding.sendButton.setOnClickListener {
            viewModel.onSend(binding.phone.text.toString(), binding.amount.text.toString())
        }
    }

    override fun observeState() {
        viewModel.uiState.collectOnStarted { state ->
            showLoading(state.isLoading)
            binding.phoneLayout.error =
                getString(R.string.invalid_phone).takeIf { state.formError == TransferError.InvalidPhone }
            binding.amountLayout.error =
                getString(R.string.invalid_amount).takeIf { state.formError == TransferError.InvalidAmount }
            renderError(state.errorMessage, viewModel::errorShown)
        }
        viewModel.events.collectOnStarted { event ->
            when (event) {
                is TransferEvent.Sent -> Snackbar.make(
                    binding.root,
                    getString(R.string.sent, formatMoney(event.amountCents), event.toPhone),
                    Snackbar.LENGTH_LONG,
                ).show()
            }
        }
    }
}
