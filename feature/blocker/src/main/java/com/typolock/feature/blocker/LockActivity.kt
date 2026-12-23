package com.typolock.feature.blocker

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.typolock.data.session.AppServices
import com.typolock.designsystem.theme.TypoLockDarkTheme
import com.typolock.platform.TypoLockAccessibilityService

/**
 * Full-screen lock host (Phase 6). Launched by the AccessibilityService
 * with FLAG_ACTIVITY_NEW_TASK | CLEAR_TOP. Strict sessions show the
 * Active Lock; non-strict show the Friction Pause. Back is intercepted:
 * the lock must not be dismissible by the back button.
 */
class LockActivity : ComponentActivity() {

    private val viewModel: LockViewModel by viewModels(
        factoryProducer = {
            LockViewModel.Factory(
                (application as AppServices).sessionManager,
                (application as AppServices).settingsRepository,
                this,
            )
        },
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Immersive: hide system bars, reappear only as transient swipe.
        WindowCompat.getInsetsController(window, window.decorView).apply {
            // WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE (= 1)
            systemBarsBehavior = 1
            hide(WindowInsetsCompat.Type.systemBars())
        }

        val blockedPackage = intent.getStringExtra(TypoLockAccessibilityService.EXTRA_PACKAGE_NAME)
        val strict = intent.getBooleanExtra(TypoLockAccessibilityService.EXTRA_STRICT, true)

        setContent {
            TypoLockDarkTheme {
                val state by viewModel.state.collectAsState()
                val session = state.session
                val summary = state.summary
                when {
                    summary != null -> SessionCompleteScreen(
                        summary = summary,
                        onWriteBrainDump = { finish() }, // Phase 9 editor
                        onBreak = { finish() },
                    )
                    session == null -> {
                        // Session already ended (e.g. timer expired while
                        // navigating here) — never trap the user.
                        androidx.compose.runtime.LaunchedEffect(Unit) { finish() }
                        Box(modifier = Modifier.fillMaxSize())
                    }
                    strict -> ActiveLockScreen(
                        session = session,
                        towerFloorCount = state.towerFloorCount,
                        parachutesLeft = state.parachutesLeft,
                        onComplete = viewModel::completeSession,
                        onParachute = {
                            viewModel.useParachute()
                            finish()
                        },
                    )
                    else -> FrictionPauseScreen(
                        session = session,
                        blockedPackageName = blockedPackage ?: session.blocklist.firstOrNull() ?: "",
                        frictionType = state.frictionType,
                        distractionCount = session.distractionCount,
                        onBackToFocus = { finish() },
                        onOpenAnyway = { pkg ->
                            viewModel.grantOpenPass(pkg)
                            finish()
                        },
                    )
                }
            }
        }

        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    // Back must not dismiss the lock. Friction Pause users
                    // have "Back to focus" on screen; Active Lock users
                    // wait or use the Parachute.
                }
            },
        )
    }

    companion object {
        /** Start a strict/non-strict lock for a blocked package. */
        fun start(context: Context, packageName: String, strict: Boolean) {
            val intent = Intent().setComponent(
                ComponentName(context.packageName, LockActivity::class.java.name),
            ).apply {
                putExtra(TypoLockAccessibilityService.EXTRA_PACKAGE_NAME, packageName)
                putExtra(TypoLockAccessibilityService.EXTRA_STRICT, strict)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
            context.startActivity(intent)
        }
    }
}
