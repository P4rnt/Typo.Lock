// Top-level build file. Plugins are declared here and applied in modules.
// kapt / parcelize / serialization ship inside the Kotlin plugin bundle —
// pre-declaring them with `apply false` stops Gradle from re-resolving
// them from the portal ("already on the classpath with an unknown version").
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.compose.compiler) apply false
    alias(libs.plugins.kotlin.kapt) apply false
    alias(libs.plugins.kotlin.ksp) apply false
    alias(libs.plugins.kotlin.parcelize) apply false
    alias(libs.plugins.kotlin.serialization) apply false
}
