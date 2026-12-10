package io.github.kotplat.reusebench.views.b.screens

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.fragment.app.commit
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import io.github.kotplat.reusebench.core.Analytics
import io.github.kotplat.reusebench.core.TransferError
import io.github.kotplat.reusebench.core.formatMoney
import io.github.kotplat.reusebench.views.b.reuse.collectOnStarted
import io.github.kotplat.reusebench.views.b.reuse.logReadyWhenLoaded
import io.github.kotplat.reusebench.views.b.reuse.screenOpened
import io.github.kotplat.reusebench.views.b.reuse.setContentBinding
import io.github.kotplat.reusebench.views.b.reuse.showError
import io.github.kotplat.reusebench.views.common.R
import io.github.kotplat.reusebench.views.common.TransferEvent
import io.github.kotplat.reusebench.views.common.TransferViewModel
import io.github.kotplat.reusebench.views.common.databinding.ActivityTransferBinding
import javax.inject.Inject

@AndroidEntryPoint
class TransferActivity : AppCompatActivity() {

    @Inject lateinit var analytics: Analytics

    private val viewModel: TransferViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = setContentBinding(ActivityTransferBinding::inflate)
        analytics.screenOpened("transfer", savedInstanceState)

        binding.toolbar.setNavigationOnClickListener { finish() }
        if (savedInstanceState == null) {
            supportFragmentManager.commit { replace(R.id.pickerContainer, CardPickerFragment()) }
        }
        binding.sendButton.setOnClickListener {
            viewModel.onSend(binding.phone.text.toString(), binding.amount.text.toString())
        }

        viewModel.uiState.collectOnStarted(this) { state ->
            binding.loading.isVisible = state.isLoading
            logReadyWhenLoaded(analytics, "transfer", state.isLoading)
            binding.phoneLayout.error =
                getString(R.string.invalid_phone).takeIf { state.formError == TransferError.InvalidPhone }
            binding.amountLayout.error =
                getString(R.string.invalid_amount).takeIf { state.formError == TransferError.InvalidAmount }
            state.errorMessage?.let {
                binding.root.showError(it)
                viewModel.errorShown()
            }
        }
        viewModel.events.collectOnStarted(this) { event ->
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
