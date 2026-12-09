package io.github.kotplat.reusebench.views.c.reuse

import android.os.Bundle
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import io.github.kotplat.reusebench.core.Analytics

/**
 * `lifecycle.addObserver(LogScreenOpened(analytics, "transfer", savedInstanceState))`
 * Logs once per screen, not again after rotation.
 */
class LogScreenOpened(
    private val analytics: Analytics,
    private val screen: String,
    private val savedInstanceState: Bundle?,
) : DefaultLifecycleObserver {
    override fun onCreate(owner: LifecycleOwner) {
        if (savedInstanceState == null) analytics.screenOpened(screen)
    }
}
