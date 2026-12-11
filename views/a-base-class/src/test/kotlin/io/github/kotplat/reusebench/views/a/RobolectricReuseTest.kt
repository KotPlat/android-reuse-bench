package io.github.kotplat.reusebench.views.a

import android.app.Application
import android.os.Bundle
import android.os.Looper
import android.view.ContextThemeWrapper
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import androidx.viewbinding.ViewBinding
import io.github.kotplat.reusebench.core.RecordingAnalytics
import io.github.kotplat.reusebench.views.a.reuse.CoreActivity
import io.github.kotplat.reusebench.views.common.R
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.emptyFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** M5 testability (SPEC.md, "M5 protocol"). A's shared code lives in CoreActivity, so every test needs an Activity. */
@RunWith(RobolectricTestRunner::class)
// SDK 35: Robolectric needs Java 21 to emulate SDK 36, and the project builds with Java 17.
@Config(application = Application::class, sdk = [35])
class RobolectricReuseTest {

    class TestScreen : CoreActivity<ViewBinding>({ inflater -> FrameLayout(inflater.context).let { root -> ViewBinding { root } } }) {
        var flow: Flow<String> = emptyFlow()
        val seen = mutableListOf<String>()
        override val analyticsName: String? = "test"
        override fun setupViews(savedInstanceState: Bundle?) = Unit
        override fun observeState() = flow.collectOnStarted { seen += it }
        fun showError(message: String, onShown: () -> Unit) = renderError(message, onShown)
    }

    private val analytics = RecordingAnalytics()

    private fun build(flow: Flow<String> = emptyFlow()) = Robolectric.buildActivity(TestScreen::class.java).also {
        it.get().setTheme(R.style.Theme_Bench)
        it.get().analytics = analytics
        it.get().flow = flow
    }

    @Test
    fun t1_logsScreenOpenedOnlyWhenFresh() {
        build().create(null)
        build().create(Bundle())
        assertEquals(listOf("opened:test"), analytics.events)
    }

    @Test
    fun t2_collectsOnlyWhileStarted() {
        val flow = MutableSharedFlow<String>(extraBufferCapacity = 1)
        val screen = build(flow).create(null)
        idle()
        flow.tryEmit("created"); idle()
        screen.start(); idle()
        flow.tryEmit("started"); idle()
        screen.stop(); idle()
        flow.tryEmit("stopped"); idle()
        assertEquals(listOf("started"), screen.get().seen)
    }

    @Test
    fun t3_showsTheErrorAndReportsItShown() {
        val screen = build().setup()
        var shown = 0
        screen.get().showError("Boom") { shown++ }
        idle()
        assertTrue(hasText(screen.get().window.decorView, "Boom"))
        assertEquals(1, shown)
    }

    private fun idle() = shadowOf(Looper.getMainLooper()).idle()

    private fun hasText(view: View, text: String): Boolean = when (view) {
        is TextView -> view.text.toString() == text
        is ViewGroup -> (0 until view.childCount).any { hasText(view.getChildAt(it), text) }
        else -> false
    }
}
