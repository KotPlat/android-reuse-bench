package io.github.kotplat.reusebench.views.d.screens

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.commit
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import io.github.kotplat.reusebench.core.Analytics
import io.github.kotplat.reusebench.core.TransferError
import io.github.kotplat.reusebench.core.formatMoney
import io.github.kotplat.reusebench.views.common.R
import io.github.kotplat.reusebench.views.common.TransferEvent
import io.github.kotplat.reusebench.views.common.TransferViewModel
import io.github.kotplat.reusebench.views.common.databinding.ActivityTransferBinding
import io.github.kotplat.reusebench.views.d.reuse.CollectsState
import io.github.kotplat.reusebench.views.d.reuse.EdgeToEdgeScreen
import io.github.kotplat.reusebench.views.d.reuse.HasLoading
import io.github.kotplat.reusebench.views.d.reuse.ShowsErrors
import io.github.kotplat.reusebench.views.d.reuse.TracksScreen
import javax.inject.Inject

@AndroidEntryPoint
class TransferActivity :
    AppCompatActivity(), EdgeToEdgeScreen, CollectsState, HasLoading, ShowsErrors, TracksScreen {

    @Inject override lateinit var analytics: Analytics
    override val analyticsName = "transfer"

    private val binding by lazy { ActivityTransferBinding.inflate(layoutInflater) }
    private val viewModel: TransferViewModel by viewModels()

    override val loadingView: View get() = binding.loading
    override val errorAnchor: View get() = binding.root

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentEdgeToEdge(binding.root)
        trackOpened(savedInstanceState)

        binding.toolbar.setNavigationOnClickListener { finish() }
        if (savedInstanceState == null) {
            supportFragmentManager.commit { replace(R.id.pickerContainer, CardPickerFragment()) }
        }
        binding.sendButton.setOnClickListener {
            viewModel.onSend(binding.phone.text.toString(), binding.amount.text.toString())
        }

        viewModel.uiState.collectOnStarted { state ->
            showLoading(state.isLoading)
            trackReady(state.isLoading)
            binding.phoneLayout.error =
                getString(R.string.invalid_phone).takeIf { state.formError == TransferError.InvalidPhone }
            binding.amountLayout.error =
                getString(R.string.invalid_amount).takeIf { state.formError == TransferError.InvalidAmount }
            state.errorMessage?.let {
                showError(it)
                viewModel.errorShown()
            }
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
