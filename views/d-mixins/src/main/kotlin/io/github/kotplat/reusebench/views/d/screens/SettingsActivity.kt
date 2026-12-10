package io.github.kotplat.reusebench.views.d.screens

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import dagger.hilt.android.AndroidEntryPoint
import io.github.kotplat.reusebench.core.Analytics
import io.github.kotplat.reusebench.views.common.databinding.ActivitySettingsBinding
import io.github.kotplat.reusebench.views.d.reuse.EdgeToEdgeScreen
import io.github.kotplat.reusebench.views.d.reuse.TracksScreen
import javax.inject.Inject

/** No ViewModel, no loading: the screen that does not fit. */
@AndroidEntryPoint
class SettingsActivity : AppCompatActivity(), EdgeToEdgeScreen, TracksScreen {

    @Inject override lateinit var analytics: Analytics
    override val analyticsName = "settings"

    private val binding by lazy { ActivitySettingsBinding.inflate(layoutInflater) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentEdgeToEdge(binding.root)
        trackOpened(savedInstanceState)
        trackReady(isLoading = false)
        binding.toolbar.setNavigationOnClickListener { finish() }
    }
}
