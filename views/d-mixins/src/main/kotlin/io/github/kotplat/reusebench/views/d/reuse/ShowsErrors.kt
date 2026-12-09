package io.github.kotplat.reusebench.views.d.reuse

import android.view.View
import com.google.android.material.snackbar.Snackbar

/** The app's default way to show an error. Screens may override [showError]. */
interface ShowsErrors {
    val errorAnchor: View

    fun showError(message: String) {
        Snackbar.make(errorAnchor, message, Snackbar.LENGTH_LONG).show()
    }
}
