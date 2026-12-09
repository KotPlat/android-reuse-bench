package io.github.kotplat.reusebench.views.c.reuse

import android.view.View
import androidx.core.view.isVisible
import com.google.android.material.snackbar.Snackbar

/**
 * Loading and errors for one screen. The default error is a Snackbar on
 * [root]; a screen that wants something else passes its own [onError].
 */
class ScreenFeedback(
    private val root: View,
    private val loading: View? = null,
    private val onError: (String) -> Unit = { Snackbar.make(root, it, Snackbar.LENGTH_LONG).show() },
) {
    fun showLoading(isLoading: Boolean) {
        loading?.isVisible = isLoading
    }

    fun showError(message: String) = onError(message)
}
