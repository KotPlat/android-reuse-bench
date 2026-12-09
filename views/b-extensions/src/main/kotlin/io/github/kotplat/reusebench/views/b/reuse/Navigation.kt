package io.github.kotplat.reusebench.views.b.reuse

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.core.os.bundleOf

inline fun <reified T : Activity> Context.start(vararg extras: Pair<String, Any?>) {
    startActivity(Intent(this, T::class.java).putExtras(bundleOf(*extras)))
}
