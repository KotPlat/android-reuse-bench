package io.github.kotplat.reusebench.views.c.screens

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import dagger.hilt.android.AndroidEntryPoint
import io.github.kotplat.reusebench.core.Analytics
import io.github.kotplat.reusebench.views.c.reuse.LogScreenOpened
import io.github.kotplat.reusebench.views.c.reuse.LogScreenReady
import io.github.kotplat.reusebench.views.c.reuse.viewBinding
import io.github.kotplat.reusebench.views.common.databinding.ActivitySettingsBinding
import javax.inject.Inject

/** No ViewModel, no loading: the screen that does not fit. */
@AndroidEntryPoint
class SettingsActivity : AppCompatActivity() {

    @Inject lateinit var analytics: Analytics

    private val binding by viewBinding(ActivitySettingsBinding::inflate)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        lifecycle.addObserver(LogScreenOpened(analytics, "settings", savedInstanceState))
        LogScreenReady(this, analytics, "settings").onState(isLoading = false)
        binding.toolbar.setNavigationOnClickListener { finish() }
    }
}
