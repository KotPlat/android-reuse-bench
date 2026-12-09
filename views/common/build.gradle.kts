plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

android {
    namespace = "io.github.kotplat.reusebench.views.common"
    compileSdk = 37
    defaultConfig { minSdk = 26 }
    buildFeatures { viewBinding = true }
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
    api(libs.hilt.android)
    ksp(libs.hilt.compiler)
}
