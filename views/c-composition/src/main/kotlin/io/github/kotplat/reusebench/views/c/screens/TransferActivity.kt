package io.github.kotplat.reusebench.views.c.screens

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.commit
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import io.github.kotplat.reusebench.core.Analytics
import io.github.kotplat.reusebench.core.TransferError
import io.github.kotplat.reusebench.core.formatMoney
import io.github.kotplat.reusebench.views.c.reuse.LogScreenOpened
import io.github.kotplat.reusebench.views.c.reuse.LogScreenReady
import io.github.kotplat.reusebench.views.c.reuse.ScreenFeedback
import io.github.kotplat.reusebench.views.c.reuse.viewBinding
import io.github.kotplat.reusebench.views.common.R
import io.github.kotplat.reusebench.views.common.TransferEvent
import io.github.kotplat.reusebench.views.common.TransferViewModel
import io.github.kotplat.reusebench.views.common.databinding.ActivityTransferBinding
import javax.inject.Inject
import kotlinx.coroutines.launch

@AndroidEntryPoint
class TransferActivity : AppCompatActivity() {

    @Inject lateinit var analytics: Analytics
    private val ready by lazy { LogScreenReady(this, analytics, "transfer") }

    private val binding by viewBinding(ActivityTransferBinding::inflate)
    private val viewModel: TransferViewModel by viewModels()
    private val feedback by lazy { ScreenFeedback(binding.root, binding.loading) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        lifecycle.addObserver(LogScreenOpened(analytics, "transfer", savedInstanceState))

        binding.toolbar.setNavigationOnClickListener { finish() }
        if (savedInstanceState == null) {
            supportFragmentManager.commit { replace(R.id.pickerContainer, CardPickerFragment()) }
        }
        binding.sendButton.setOnClickListener {
            viewModel.onSend(binding.phone.text.toString(), binding.amount.text.toString())
        }

        // Two flows: one repeatOnLifecycle with a launch per flow, as the
        // flowWithLifecycle KDoc recommends for collecting several flows.
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.uiState.collect { state ->
                        feedback.showLoading(state.isLoading)
                        ready.onState(state.isLoading)
                        binding.phoneLayout.error =
                            getString(R.string.invalid_phone).takeIf { state.formError == TransferError.InvalidPhone }
                        binding.amountLayout.error =
                            getString(R.string.invalid_amount).takeIf { state.formError == TransferError.InvalidAmount }
                        state.errorMessage?.let {
                            feedback.showError(it)
                            viewModel.errorShown()
                        }
                    }
                }
                launch {
                    viewModel.events.collect { event ->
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
        }
    }
}
