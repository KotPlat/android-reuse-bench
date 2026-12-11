plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

android {
    namespace = "io.github.kotplat.reusebench.views.common"
    compileSdk = 37
    defaultConfig { minSdk = 26 }
    buildFeatures {
        compose = true
        viewBinding = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    jvmToolchain(17)
    // Same for every module: real JVM default methods, no DefaultImpls.
    compilerOptions { jvmDefault.set(org.jetbrains.kotlin.gradle.dsl.JvmDefaultMode.NO_COMPATIBILITY) }
}

dependencies {
    api(project(":core"))
    api(libs.androidx.appcompat)
    api(libs.androidx.activity)
    api(libs.androidx.core.ktx)
    api(libs.androidx.core.splashscreen)
    api(libs.androidx.fragment)
    api(libs.androidx.lifecycle.runtime)
    api(libs.androidx.lifecycle.viewmodel)
    api(libs.androidx.recyclerview)
    api(libs.material)
    api(libs.kotlinx.coroutines.core)
    // M4: Compose content inside View screens.
    api(platform(libs.compose.bom))
    api(libs.compose.ui)
    api(libs.compose.material3)
    api(libs.lifecycle.runtime.compose)
    api(libs.hilt.android)
    ksp(libs.hilt.compiler)
}
