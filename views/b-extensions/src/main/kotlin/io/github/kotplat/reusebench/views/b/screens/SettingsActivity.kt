package io.github.kotplat.reusebench.views.b.screens

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import dagger.hilt.android.AndroidEntryPoint
import io.github.kotplat.reusebench.core.Analytics
import io.github.kotplat.reusebench.views.b.reuse.logReadyWhenLoaded
import io.github.kotplat.reusebench.views.b.reuse.screenOpened
import io.github.kotplat.reusebench.views.b.reuse.setContentBinding
import io.github.kotplat.reusebench.views.common.databinding.ActivitySettingsBinding
import javax.inject.Inject

/** No ViewModel, no loading: the screen that does not fit. */
@AndroidEntryPoint
class SettingsActivity : AppCompatActivity() {

    @Inject lateinit var analytics: Analytics

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = setContentBinding(ActivitySettingsBinding::inflate)
        analytics.screenOpened("settings", savedInstanceState)
        logReadyWhenLoaded(analytics, "settings", isLoading = false)
        binding.toolbar.setNavigationOnClickListener { finish() }
    }
}
