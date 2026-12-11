package io.github.kotplat.reusebench.benchmark

import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.StartupTimingMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * M7 cold startup (SPEC.md, "M7 protocol"): time to initial display of the
 * launcher Activity. In Views that launch goes through SplashActivity to
 * HomeActivity, which Android reports as one launch.
 */
@RunWith(AndroidJUnit4::class)
class StartupBenchmark {

    @get:Rule val rule = MacrobenchmarkRule()

    @Test
    fun coldStartup() {
        val target = requireNotNull(InstrumentationRegistry.getArguments().getString("targetPackage")) {
            "Pass -Pandroid.testInstrumentationRunnerArguments.targetPackage=<app id>"
        }
        rule.measureRepeated(
            packageName = target,
            metrics = listOf(StartupTimingMetric()),
            iterations = 15,
            startupMode = StartupMode.COLD,
            // No baseline profiles in any app, so every app starts without AOT compilation.
            compilationMode = CompilationMode.None(),
        ) {
            pressHome()
            startActivityAndWait()
        }
    }
}
