package io.github.kotplat.reusebench.views.d.screens

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import dagger.hilt.android.AndroidEntryPoint
import io.github.kotplat.reusebench.views.common.databinding.ActivitySettingsBinding
import io.github.kotplat.reusebench.views.d.reuse.EdgeToEdgeScreen

/** No ViewModel, no loading, no analytics: the screen that does not fit. */
@AndroidEntryPoint
class SettingsActivity : AppCompatActivity(), EdgeToEdgeScreen {

    private val binding by lazy { ActivitySettingsBinding.inflate(layoutInflater) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentEdgeToEdge(binding.root)
        binding.toolbar.setNavigationOnClickListener { finish() }
    }
}
