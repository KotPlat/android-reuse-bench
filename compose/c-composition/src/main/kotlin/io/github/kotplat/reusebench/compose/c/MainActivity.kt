package io.github.kotplat.reusebench.compose.c

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import dagger.hilt.android.AndroidEntryPoint
import io.github.kotplat.reusebench.compose.c.reuse.LocalAnalytics
import io.github.kotplat.reusebench.compose.common.ui.BenchTheme
import io.github.kotplat.reusebench.core.Analytics
import javax.inject.Inject

/** The only Activity: splash, edge-to-edge, analytics for the UI, and the nav graph. */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var analytics: Analytics

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CompositionLocalProvider(LocalAnalytics provides analytics) {
                BenchTheme { BenchNavHost() }
            }
        }
    }
}
