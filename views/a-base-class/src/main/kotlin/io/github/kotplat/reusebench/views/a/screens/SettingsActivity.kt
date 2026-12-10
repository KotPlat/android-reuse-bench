package io.github.kotplat.reusebench.views.a.screens

import android.os.Bundle
import dagger.hilt.android.AndroidEntryPoint
import io.github.kotplat.reusebench.views.a.reuse.CoreActivity
import io.github.kotplat.reusebench.views.common.databinding.ActivitySettingsBinding

/** No ViewModel, no loading: the screen that does not fit. */
@AndroidEntryPoint
class SettingsActivity : CoreActivity<ActivitySettingsBinding>(ActivitySettingsBinding::inflate) {

    override val analyticsName = "settings"

    override fun setupViews(savedInstanceState: Bundle?) {
        binding.toolbar.setNavigationOnClickListener { finish() }
    }
}
