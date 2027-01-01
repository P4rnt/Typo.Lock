package com.typolock.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.typolock.app.ui.splash.CinematicReveal
import com.typolock.app.ui.splash.RevealVariant
import com.typolock.designsystem.theme.TypoLockDarkTheme

/**
 * Phase 2 launcher entry: Android 12+ SplashScreen API keeps the brand
 * icon on screen until the first Compose frame, then the cinematic
 * reveal (PLAN §3) plays over it. Full reveal on first launch, quick
 * reveal after that. Tap anywhere skips into MainActivity.
 */
class SplashActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        var firstFrameReady by mutableStateOf(false)
        splashScreen.setKeepOnScreenCondition { !firstFrameReady }

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LaunchedEffect(Unit) { firstFrameReady = true }
            TypoLockDarkTheme {
                CinematicReveal(
                    variant = if (LaunchPreferences.hasLaunchedBefore(this@SplashActivity)) {
                        RevealVariant.Quick
                    } else {
                        RevealVariant.Full
                    },
                    onFinished = {
                        runCatching { LaunchPreferences.markLaunched(this@SplashActivity) }
                        runCatching {
                            startActivity(Intent(this@SplashActivity, MainActivity::class.java))
                        }
                        finish()
                    },
                )
            }
        }
    }
}
