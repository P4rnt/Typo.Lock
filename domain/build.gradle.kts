plugins {
    alias(libs.plugins.kotlin.jvm)
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    implementation(libs.org.jetbrains.kotlinx.coroutines.core)

    testImplementation(libs.junit)
}
