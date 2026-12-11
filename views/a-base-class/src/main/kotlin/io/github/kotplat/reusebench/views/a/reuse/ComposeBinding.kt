package io.github.kotplat.reusebench.views.a.reuse

import android.view.LayoutInflater
import androidx.compose.ui.platform.ComposeView
import androidx.viewbinding.ViewBinding

/** Lets a CoreActivity screen draw with Compose: its "binding" is one ComposeView. */
class ComposeBinding(inflater: LayoutInflater) : ViewBinding {
    private val view = ComposeView(inflater.context)
    override fun getRoot(): ComposeView = view
}
