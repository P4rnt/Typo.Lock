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
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.lifecycleScope
import com.typolock.data.session.AppServices
import com.typolock.data.widget.EXTRA_OPEN_NOTE_ID
import com.typolock.data.widget.mainActivityIntent
import com.typolock.designsystem.theme.Motion
import com.typolock.designsystem.theme.TypoLockDarkTheme
import com.typolock.platform.PermissionChecker
import com.typolock.platform.TypoLockAccessibilityService
import kotlinx.coroutines.launch

/**
 * Full-screen lock host (Phase 6). Launched by the AccessibilityService
 * with FLAG_ACTIVITY_NEW_TASK | CLEAR_TOP. Strict sessions show the
 * Active Lock; non-strict show the Friction Pause. Back is intercepted:
 * the lock must not be dismissible by the back button.
 *
 * Phase 12: lock content reveals with the 350ms ease-out token, and the
 * Session Complete "brain dump" action deep-links into a fresh note.
 */
class LockActivity : ComponentActivity() {

    private var blockingAvailable by mutableStateOf(true)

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
        blockingAvailable = PermissionChecker.checkAll(this).hasBlockingPermissions
        lifecycle.addObserver(LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                blockingAvailable = PermissionChecker.checkAll(this).hasBlockingPermissions
            }
        })
        // Immersive: hide system bars, reappear only as transient swipe.
        WindowCompat.getInsetsController(window, window.decorView).apply {
            // WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE (= 1)
            systemBarsBehavior = 1
            hide(WindowInsetsCompat.Type.systemBars())
        }

        val blockedPackage = intent.getStringExtra(TypoLockAccessibilityService.EXTRA_PACKAGE_NAME)

        setContent {
            TypoLockDarkTheme {
                val state by viewModel.state.collectAsState()
                val session = state.session
                val summary = state.summary
                var revealed by remember { mutableStateOf(false) }
                var endRequested by remember { mutableStateOf(false) }
                LaunchedEffect(Unit) { revealed = true }
                AnimatedVisibility(
                    visible = revealed,
                    enter = fadeIn(
                        animationSpec = tween(
                            durationMillis = Motion.lockRevealMs,
                            easing = Motion.easeOutEasing,
                        ),
                    ),
                ) {
                    when {
                        summary != null -> SessionCompleteScreen(
                            summary = summary,
                            onWriteBrainDump = { openBrainDump() },
                            onBreak = { finish() },
                        )
                        session == null && !state.sessionLoaded -> {
                            // The initial null is only loading state. Do not
                            // finish before the persisted session is read.
                            Box(modifier = Modifier.fillMaxSize())
                        }
                        session == null -> {
                            // The stored session is gone or already ended —
                            // never trap the user after loading completes.
                            LaunchedEffect(Unit) { finish() }
                            Box(modifier = Modifier.fillMaxSize())
                        }
                        !blockingAvailable || !session.blockingEnabled -> TimerSessionScreen(
                            session = session,
                            onComplete = viewModel::completeSession,
                            onEnd = {
                                if (!endRequested) {
                                    endRequested = true
                                    lifecycleScope.launch {
                                        viewModel.endSession()
                                        finish()
                                    }
                                }
                            },
                            onExit = { finish() },
                        )
                        session.strict -> ActiveLockScreen(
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
        }

        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    // Timer-only mode is escapable; the session keeps
                    // running. Strict/Friction locks remain non-dismissible.
                    if (!blockingAvailable || viewModel.state.value.session?.blockingEnabled == false) {
                        finish()
                    }
                }
            },
        )
    }

    /** Phase 12 cross-pillar: session end → brain dump. Creates a blank
     *  note and deep-links into the editor (same path as the Quote widget). */
    private fun openBrainDump() {
        lifecycleScope.launch {
            val app = application as AppServices
            val noteId = app.noteRepository.createNote()
            val intent = mainActivityIntent(this@LockActivity).apply {
                putExtra(EXTRA_OPEN_NOTE_ID, noteId)
            }
            startActivity(intent)
            finish()
        }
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
