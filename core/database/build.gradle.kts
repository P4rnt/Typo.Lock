plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.ksp)
}

android {
    namespace = "com.typolock.database"
    compileSdk = libs.versions.compileSdk.get().toInt()

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    // DAOs return Flow<...>; Room's KSP processor needs coroutines on the
    // compile classpath directly (room-ktx's transitive copy is not enough
    // for KSP type resolution — it reported [MissingType] on the database).
    implementation(libs.org.jetbrains.kotlinx.coroutines.android)
    ksp(libs.androidx.room.compiler)
}

ksp {
    // Exported schemas are committed (schemas/) so every migration is
    // verifiable — no fallbackToDestructiveMigration, ever.
    arg("room.schemaLocation", "$projectDir/schemas")
}
