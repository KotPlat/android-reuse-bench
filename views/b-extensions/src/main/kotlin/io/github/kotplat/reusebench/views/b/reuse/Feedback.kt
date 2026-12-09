package io.github.kotplat.reusebench.views.b.reuse

import android.os.Bundle
import android.view.View
import com.google.android.material.snackbar.Snackbar
import io.github.kotplat.reusebench.core.Analytics

/** The app's default way to show an error. */
fun View.showError(message: String) {
    Snackbar.make(this, message, Snackbar.LENGTH_LONG).show()
}

/** Logs "screen opened" once, not again after rotation. */
fun Analytics.screenOpened(screen: String, savedInstanceState: Bundle?) {
    if (savedInstanceState == null) screenOpened(screen)
}
