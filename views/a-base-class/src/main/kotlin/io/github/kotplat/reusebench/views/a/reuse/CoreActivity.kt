package io.github.kotplat.reusebench.views.a.reuse

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.viewbinding.ViewBinding
import com.google.android.material.snackbar.Snackbar
import io.github.kotplat.reusebench.core.Analytics
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

/**
 * Template for every screen. [onCreate] fixes the order of the steps, and
 * screens fill in the steps they need.
 *
 * [onCreate] would be `final`, but Hilt needs to override it
 * (see findings/001-hilt-rejects-final-oncreate.md). Screens must not
 * override it: use the hooks instead.
 */
abstract class CoreActivity<VB : ViewBinding>(
    private val inflate: (LayoutInflater) -> VB,
) : AppCompatActivity() {

    @Inject lateinit var analytics: Analytics

    protected lateinit var binding: VB
        private set

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = inflate(layoutInflater)
        setContentView(binding.root)
        applySystemBarInsets(binding.root)
        if (savedInstanceState == null) analyticsName?.let(analytics::screenOpened)
        setupViews(savedInstanceState)
        observeState()
        if (loadingView == null) markReady() // no loading: ready once set up
    }

    /** Required: click listeners, adapters, toolbar. */
    protected abstract fun setupViews(savedInstanceState: Bundle?)

    /** Hook: collect ViewModel state. Screens without a ViewModel skip it. */
    protected open fun observeState() = Unit

    /** Hook: screens that log "screen opened" give their name. */
    protected open val analyticsName: String? = null

    /** Hook: screens with a loading spinner return it. */
    protected open val loadingView: View? = null

    protected open fun showLoading(isLoading: Boolean) {
        loadingView?.isVisible = isLoading
        if (!isLoading) markReady()
    }

    /** Logs "screen ready" once per screen, not again after rotation. */
    private fun markReady() {
        if (savedStateRegistry.getSavedStateProvider(READY_KEY) != null) return
        val loggedBefore = savedStateRegistry.consumeRestoredStateForKey(READY_KEY) != null
        savedStateRegistry.registerSavedStateProvider(READY_KEY) { Bundle() }
        if (!loggedBefore) analyticsName?.let(analytics::screenReady)
    }

    /**
     * Hook: shows the screen's error, or clears it when [message] is null.
     * The default shows a Snackbar once and calls [onShown] so the
     * ViewModel can forget the error. Override to show errors differently.
     */
    protected open fun renderError(message: String?, onShown: () -> Unit = {}) {
        if (message == null) return
        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()
        onShown()
    }

    protected fun <T> Flow<T>.collectOnStarted(action: suspend (T) -> Unit) {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                collect { action(it) }
            }
        }
    }

    private companion object {
        const val READY_KEY = "screenReady"
    }
}
