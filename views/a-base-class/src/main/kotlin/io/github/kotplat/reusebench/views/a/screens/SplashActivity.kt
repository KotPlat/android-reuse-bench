package io.github.kotplat.reusebench.views.a.screens

import android.content.Intent
import android.os.Bundle
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import dagger.hilt.android.AndroidEntryPoint
import io.github.kotplat.reusebench.views.a.reuse.CoreActivity
import io.github.kotplat.reusebench.views.common.databinding.ActivitySettingsBinding

/** Launcher. Shows the system splash, then goes to Home. Has no UI of its own. */
@AndroidEntryPoint
class SplashActivity : CoreActivity<ActivitySettingsBinding>(ActivitySettingsBinding::inflate) {

    override fun onPreCreate() {
        installSplashScreen()
    }

    override fun setupViews(savedInstanceState: Bundle?) {
        startActivity(Intent(this, HomeActivity::class.java))
        finish()
    }
}
