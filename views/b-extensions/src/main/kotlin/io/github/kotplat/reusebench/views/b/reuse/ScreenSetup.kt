package io.github.kotplat.reusebench.views.b.reuse

import android.view.LayoutInflater
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.viewbinding.ViewBinding

/**
 * Edge-to-edge, inflate, set content, keep content out from under the system
 * bars. Call from onCreate, after super.onCreate().
 */
inline fun <VB : ViewBinding> AppCompatActivity.setContentBinding(
    inflate: (LayoutInflater) -> VB,
): VB {
    enableEdgeToEdge()
    val binding = inflate(layoutInflater)
    setContentView(binding.root)
    binding.root.applySystemBarInsets()
    return binding
}

fun View.applySystemBarInsets() {
    ViewCompat.setOnApplyWindowInsetsListener(this) { view, insets ->
        val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime())
        view.updatePadding(left = bars.left, top = bars.top, right = bars.right, bottom = bars.bottom)
        WindowInsetsCompat.CONSUMED
    }
}
