package io.github.kotplat.reusebench.views.b.screens

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import dagger.hilt.android.AndroidEntryPoint
import io.github.kotplat.reusebench.views.b.reuse.start

/** Launcher. Shows the system splash, then goes to Home. Has no UI of its own. */
@AndroidEntryPoint
class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        start<HomeActivity>()
        finish()
    }
}
