package com.typolock.app

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.typolock.app.ui.splash.CinematicReveal
import com.typolock.app.ui.splash.RevealVariant
import com.typolock.designsystem.theme.TypoLockDarkTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Phase 2 launcher entry: Android 12+ SplashScreen API keeps the brand
 * icon on screen until the first Compose frame, then the cinematic
 * reveal (PLAN §3) plays over it. Full reveal on first launch, quick
 * reveal after that. Tap anywhere skips into MainActivity.
 */
class SplashActivity : ComponentActivity() {
    private var openedMain = false
    private var fallbackJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        var firstFrameReady by mutableStateOf(false)
        splashScreen.setKeepOnScreenCondition { !firstFrameReady }

        super.onCreate(savedInstanceState)
        try {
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
                        onFinished = ::openMain,
                    )
                }
            }
            // A broken animation must never leave the user stuck on a blank
            // splash screen. The normal animation finishes well before this.
            fallbackJob = lifecycleScope.launch {
                delay(4_000)
                openMain()
            }
        } catch (error: Throwable) {
            Log.e(TAG, "Splash could not be rendered; opening the app directly", error)
            openMain()
        }
    }

    private fun openMain() {
        if (openedMain || isFinishing || isDestroyed) return
        openedMain = true
        fallbackJob?.cancel()
        LaunchPreferences.markLaunched(this)
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    override fun onDestroy() {
        fallbackJob?.cancel()
        super.onDestroy()
    }

    private companion object {
        const val TAG = "TypoLockSplash"
    }
}
