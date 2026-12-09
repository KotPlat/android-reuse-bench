package io.github.kotplat.reusebench.views.b.screens

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import dagger.hilt.android.AndroidEntryPoint
import io.github.kotplat.reusebench.views.b.reuse.setContentBinding
import io.github.kotplat.reusebench.views.common.databinding.ActivitySettingsBinding

/** No ViewModel, no loading, no analytics: the screen that does not fit. */
@AndroidEntryPoint
class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = setContentBinding(ActivitySettingsBinding::inflate)
        binding.toolbar.setNavigationOnClickListener { finish() }
    }
}
