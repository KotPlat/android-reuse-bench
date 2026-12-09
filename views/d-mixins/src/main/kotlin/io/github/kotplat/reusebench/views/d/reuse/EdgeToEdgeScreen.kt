package io.github.kotplat.reusebench.views.d.reuse

import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding

/** Screens that draw edge-to-edge. Call [setContentEdgeToEdge] from onCreate. */
interface EdgeToEdgeScreen {
    fun ComponentActivity.setContentEdgeToEdge(root: View) {
        enableEdgeToEdge()
        setContentView(root)
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime())
            view.updatePadding(left = bars.left, top = bars.top, right = bars.right, bottom = bars.bottom)
            WindowInsetsCompat.CONSUMED
        }
    }
}
