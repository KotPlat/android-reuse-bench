package io.github.kotplat.reusebench.views.d

import android.app.Application
import android.os.Bundle
import android.os.Looper
import android.view.ContextThemeWrapper
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import io.github.kotplat.reusebench.core.RecordingAnalytics
import io.github.kotplat.reusebench.views.common.R
import io.github.kotplat.reusebench.views.d.reuse.ShowsErrors
import io.github.kotplat.reusebench.views.d.reuse.TracksScreen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** M5 testability (SPEC.md, "M5 protocol"). T1 needs a real Bundle and T3 a real View; T2 runs on the JVM. */
@RunWith(RobolectricTestRunner::class)
// SDK 35: Robolectric needs Java 21 to emulate SDK 36, and the project builds with Java 17.
@Config(application = Application::class, sdk = [35])
class RobolectricReuseTest {

    private val analytics = RecordingAnalytics()

    @Test
    fun t1_logsScreenOpenedOnlyWhenFresh() {
        val screen = object : TracksScreen {
            override val analytics = this@RobolectricReuseTest.analytics
            override val analyticsName = "test"
        }
        screen.trackOpened(null)
        screen.trackOpened(Bundle())
        assertEquals(listOf("opened:test"), analytics.events)
    }

    @Test
    fun t3_showsTheError() {
        val (parent, anchor) = anchorInParent()
        object : ShowsErrors {
            override val errorAnchor = anchor
        }.showError("Boom")
        idle()
        assertTrue(hasText(parent, "Boom"))
    }

    private fun idle() = shadowOf(Looper.getMainLooper()).idle()

    private fun hasText(view: View, text: String): Boolean = when (view) {
        is TextView -> view.text.toString() == text
        is ViewGroup -> (0 until view.childCount).any { hasText(view.getChildAt(it), text) }
        else -> false
    }

    /** A view inside a parent with the app's theme, for Snackbar to attach to. */
    private fun anchorInParent(): Pair<FrameLayout, View> {
        val context = ContextThemeWrapper(ApplicationProvider.getApplicationContext<Application>(), R.style.Theme_Bench)
        val parent = FrameLayout(context)
        val anchor = View(context)
        parent.addView(anchor)
        return parent to anchor
    }
}
