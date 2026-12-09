package io.github.kotplat.reusebench.views.c

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import io.github.kotplat.reusebench.views.c.reuse.EdgeToEdgeCallbacks

@HiltAndroidApp
class BenchApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Applies to every Activity, without any screen knowing about it.
        registerActivityLifecycleCallbacks(EdgeToEdgeCallbacks())
    }
}
