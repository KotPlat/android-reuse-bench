package io.github.kotplat.reusebench.views.d.reuse

import android.view.View
import androidx.core.view.isVisible

interface HasLoading {
    val loadingView: View

    fun showLoading(isLoading: Boolean) {
        loadingView.isVisible = isLoading
    }
}
