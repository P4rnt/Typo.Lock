import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.compose.compiler)
}

// Phase 13 release versioning: -PversionName/-PversionCode (CI) or
// VERSION_NAME/VERSION_CODE env override the defaults. versionCode
// scheme: major*10000 + minor*100 + patch (e.g. 1.2.3 -> 10203).
val appVersionName: String =
    providers.gradleProperty("versionName").orNull
        ?: System.getenv("VERSION_NAME")
        ?: "1.0.0"
// Phase 14: Supabase publishable config via env or local.properties
// (SUPABASE_URL / SUPABASE_ANON_KEY). Empty = cloud disabled, app fully
// offline. Publishable keys are designed to ship in apps; RLS does the
// protection. See docs/play-store/release.md.
val supabaseLocalProps = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) file.inputStream().use(::load)
}
fun supabaseConfig(envName: String, propName: String): String =
    System.getenv(envName)?.takeIf { it.isNotBlank() }
        ?: supabaseLocalProps.getProperty(propName)
        ?: ""

val appVersionCode: Int =
    (providers.gradleProperty("versionCode").orNull
        ?: System.getenv("VERSION_CODE"))?.toIntOrNull() ?: 1

android {
    namespace = "com.typolock.app"
    compileSdk = libs.versions.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.typolock.app"
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()
        versionCode = appVersionCode
        versionName = appVersionName

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "SUPABASE_URL", "\"${supabaseConfig("SUPABASE_URL", "supabase.url")}\"")
        buildConfigField(
            "String",
            "SUPABASE_ANON_KEY",
            "\"${supabaseConfig("SUPABASE_ANON_KEY", "supabase.anon.key")}\"",
        )
    }

    // Release signing: CI env vars first (RELEASE_*), then
    // local.properties (git-ignored). No keystore is ever committed —
    // see local.properties.example and docs/play-store/release.md.
    val localProps = Properties().apply {
        val file = rootProject.file("local.properties")
        if (file.exists()) file.inputStream().use(::load)
    }
    fun signingValue(envName: String, propName: String): String? =
        System.getenv(envName)?.takeIf { it.isNotBlank() }
            ?: localProps.getProperty(propName)?.takeIf { it.isNotBlank() }

    val releaseStorePath = signingValue("RELEASE_STORE_FILE", "keystore.path")
    signingConfigs {
        create("release") {
            if (!releaseStorePath.isNullOrBlank()) {
                storeFile = rootProject.file(releaseStorePath)
                storePassword = signingValue("RELEASE_STORE_PASSWORD", "keystore.password")
                keyAlias = signingValue("RELEASE_KEY_ALIAS", "keystore.alias")
                keyPassword = signingValue("RELEASE_KEY_PASSWORD", "keystore.alias.password")
            }
        }
        // Demo signing for sideload (debug) APKs: ONE committed key so every
        // CI/local build has the same signature and installs as an update
        // over the previous build. Public by design — see signing/README.md.
        // The Play Store "release" key above stays secret and separate.
        create("demo") {
            storeFile = rootProject.file("signing/demo-debug.p12")
            storeType = "PKCS12"
            storePassword = "typolockdemo"
            keyAlias = "typolock"
            keyPassword = "typolockdemo"
        }
    }
    buildTypes {
        debug {
            // Attach the demo signature when the committed key is present
            // (the normal case). Deleting signing/demo-debug.p12 falls back
            // to AGP's per-machine debug key.
            if (rootProject.file("signing/demo-debug.p12").exists()) {
                signingConfig = signingConfigs.getByName("demo")
            }
        }
        release {
            // Phase 13: R8 + resource shrinking for store builds.
            // CI assembles an unsigned release every push to prove the
            // rules keep the app intact; signed AABs ship via release.yml.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            // Only attach the release config when a keystore is configured.
            if (!releaseStorePath.isNullOrBlank()) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    compileOptions {
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    coreLibraryDesugaring(libs.desugar.jdk.libs)

    implementation(project(":core:designsystem"))
    implementation(project(":core:common"))
    implementation(project(":core:database"))
    implementation(project(":core:platform"))
    implementation(project(":domain"))
    implementation(project(":data"))
    implementation(libs.supabase.auth)
    implementation(project(":feature:onboarding"))
    implementation(project(":feature:focus"))
    implementation(project(":feature:blocker"))
    implementation(project(":feature:habits"))
    implementation(project(":feature:planner"))
    implementation(project(":feature:notes"))
    implementation(project(":feature:profile"))

    implementation(libs.org.jetbrains.kotlinx.coroutines.android)
    implementation(libs.androidx.room.runtime)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)

    // Phase 2: type-safe navigation, lifecycle, splash screen
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.androidx.core.splashscreen)

    debugImplementation(libs.androidx.compose.ui.tooling)

    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
}
