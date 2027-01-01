package com.typolock.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.typolock.app.ui.components.BottomNavBar
import com.typolock.app.ui.navigation.AppRoute
import com.typolock.designsystem.theme.TypoLockDarkTheme
import com.typolock.designsystem.theme.TypoLockLightTheme
import com.typolock.data.widget.EXTRA_OPEN_NOTE_ID
import com.typolock.designsystem.theme.Motion
import com.typolock.platform.AppSoundPlayer
import com.typolock.platform.Haptics

/**
 * Phase 2 navigation shell host. 4 tabs + Profile detail.
 * Tab switches use fade-through (180–220ms); Profile uses the same
 * fade for now (shared-axis slide arrives with its Phase 10 content).
 * Bottom nav hides on Profile; Active Lock / editor phases hide it too.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val application = this@MainActivity.application as TypoLockApplication
            val settings by application.settingsRepository.settings
                .collectAsStateWithLifecycle(initialValue = null)
            val currentSettings = settings
            // Phase 12: keep the global haptic/sound gates in sync with Settings.
            val currentSettingsRef = settings
            LaunchedEffect(currentSettingsRef?.hapticsEnabled, currentSettingsRef?.soundEnabled) {
                currentSettingsRef?.let { current ->
                    Haptics.enabled = current.hapticsEnabled
                    AppSoundPlayer.enabled = current.soundEnabled
                }
            }
            val useDark = when (currentSettings?.themeMode) {
                com.typolock.domain.model.ThemeMode.LIGHT -> false
                com.typolock.domain.model.ThemeMode.DARK -> true
                else -> androidx.compose.foundation.isSystemInDarkTheme()
            }
            val themedContent: @Composable () -> Unit = {
                when {
                    currentSettings == null -> {
                        // Loading DataStore on first frames — stay dark, do not flash UI.
                        androidx.compose.foundation.layout.Box(
                            modifier = androidx.compose.ui.Modifier.fillMaxSize(),
                        )
                    }
                    !currentSettings.onboardingCompleted -> {
                        val onboardingViewModel: com.typolock.feature.onboarding.OnboardingViewModel =
                            androidx.lifecycle.viewmodel.compose.viewModel(
                                factory = com.typolock.feature.onboarding.OnboardingViewModel.Factory(
                                    application.settingsRepository,
                                ),
                            )
                        com.typolock.feature.onboarding.OnboardingScreen(
                            viewModel = onboardingViewModel,
                            guideVideoResId = R.raw.permission_guide,
                        )
                    }
                    else -> TypoLockNavHost(openNoteId = intent.getLongExtra(EXTRA_OPEN_NOTE_ID, -1L))
                }
            }
            if (useDark) {
                TypoLockDarkTheme(content = themedContent)
            } else {
                TypoLockLightTheme(content = themedContent)
            }
        }
    }
}

@Composable
private fun TypoLockNavHost(openNoteId: Long = -1L) {
    val navController: NavHostController = rememberNavController()

    // Phase 11: Quote widget deep link (tap = new note).
    LaunchedEffect(Unit) {
        val noteId = openNoteId
        if (noteId > 0L) {
            navController.navigate(AppRoute.NoteEditor(noteId)) {
                launchSingleTop = true
            }
        }
    }
    var selectedTab by remember { mutableStateOf<AppRoute>(AppRoute.Focus) }
    var isProfileVisible by remember { mutableStateOf(false) }

    fun selectTab(route: AppRoute) {
        if (route == selectedTab) return
        selectedTab = route
        navController.navigate(route) {
            popUpTo(AppRoute.Focus) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (!isProfileVisible) {
                BottomNavBar(selected = selectedTab, onRouteSelected = ::selectTab)
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = AppRoute.Focus,
            modifier = Modifier.fillMaxSize().padding(padding),
        ) {
            composable<AppRoute.Focus>(
                enterTransition = { fadeIn(animationSpec = tween(Motion.tabFadeMs)) },
                exitTransition = { fadeOut(animationSpec = tween(Motion.tabFadeMs)) },
                popEnterTransition = { fadeIn(animationSpec = tween(Motion.tabFadeMs)) },
                popExitTransition = { fadeOut(animationSpec = tween(Motion.tabFadeMs)) },
            ) {
                val context = androidx.compose.ui.platform.LocalContext.current
                val app = context.applicationContext as TypoLockApplication
                val focusViewModel: com.typolock.feature.focus.FocusViewModel =
                    androidx.lifecycle.viewmodel.compose.viewModel(
                        factory = com.typolock.feature.focus.FocusViewModel.Factory(
                            app.focusRepository,
                            app.settingsRepository,
                            app.sessionManager,
                            app.profileRepository,
                        ),
                    )
                com.typolock.feature.focus.FocusScreen(
                    viewModel = focusViewModel,
                    onProfileClick = {
                        isProfileVisible = true
                        navController.navigate(AppRoute.Profile)
                    },
                    onTowerClick = {
                        isProfileVisible = true
                        navController.navigate(AppRoute.Profile)
                    },
                    guideVideoResId = R.raw.permission_guide,
                )
            }
            composable<AppRoute.Habits>(
                enterTransition = { fadeIn(animationSpec = tween(Motion.tabFadeMs)) },
                exitTransition = { fadeOut(animationSpec = tween(Motion.tabFadeMs)) },
                popEnterTransition = { fadeIn(animationSpec = tween(Motion.tabFadeMs)) },
                popExitTransition = { fadeOut(animationSpec = tween(Motion.tabFadeMs)) },
            ) {
                val context = androidx.compose.ui.platform.LocalContext.current
                val app = context.applicationContext as TypoLockApplication
                val habitsViewModel: com.typolock.feature.habits.HabitsViewModel =
                    androidx.lifecycle.viewmodel.compose.viewModel(
                    factory = com.typolock.feature.habits.HabitsViewModel.Factory(
                        context.applicationContext,
                        app.habitRepository,
                    ),
                    )
                com.typolock.feature.habits.HabitsScreen(
                    viewModel = habitsViewModel,
                    onProfileClick = {
                        isProfileVisible = true
                        navController.navigate(AppRoute.Profile)
                    },
                )
            }
            composable<AppRoute.Plan>(
                enterTransition = { fadeIn(animationSpec = tween(Motion.tabFadeMs)) },
                exitTransition = { fadeOut(animationSpec = tween(Motion.tabFadeMs)) },
                popEnterTransition = { fadeIn(animationSpec = tween(Motion.tabFadeMs)) },
                popExitTransition = { fadeOut(animationSpec = tween(Motion.tabFadeMs)) },
            ) {
                val context = androidx.compose.ui.platform.LocalContext.current
                val app = context.applicationContext as TypoLockApplication
                val plannerViewModel: com.typolock.feature.planner.PlannerViewModel =
                    androidx.lifecycle.viewmodel.compose.viewModel(
                    factory = com.typolock.feature.planner.PlannerViewModel.Factory(
                        app.plannerRepository,
                    ),
                    )
                com.typolock.feature.planner.PlannerScreen(
                    viewModel = plannerViewModel,
                    onProfileClick = {
                        isProfileVisible = true
                        navController.navigate(AppRoute.Profile)
                    },
                )
            }
            composable<AppRoute.Write>(
                enterTransition = { fadeIn(animationSpec = tween(Motion.tabFadeMs)) },
                exitTransition = { fadeOut(animationSpec = tween(Motion.tabFadeMs)) },
                popEnterTransition = { fadeIn(animationSpec = tween(Motion.tabFadeMs)) },
                popExitTransition = { fadeOut(animationSpec = tween(Motion.tabFadeMs)) },
            ) {
                val context = androidx.compose.ui.platform.LocalContext.current
                val app = context.applicationContext as TypoLockApplication
                val notesViewModel: com.typolock.feature.notes.NotesViewModel =
                    androidx.lifecycle.viewmodel.compose.viewModel(
                    factory = com.typolock.feature.notes.NotesViewModel.Factory(
                        app.noteRepository,
                    ),
                    )
                com.typolock.feature.notes.NotesListScreen(
                    viewModel = notesViewModel,
                    onOpenEditor = { noteId ->
                        navController.navigate(AppRoute.NoteEditor(noteId))
                    },
                    onProfileClick = {
                        isProfileVisible = true
                        navController.navigate(AppRoute.Profile)
                    },
                )
            }
            composable<AppRoute.NoteEditor>(
                enterTransition = { fadeIn(animationSpec = tween(Motion.detailMs)) },
                exitTransition = { fadeOut(animationSpec = tween(Motion.tabFadeMs)) },
                popEnterTransition = { fadeIn(animationSpec = tween(Motion.detailMs)) },
                popExitTransition = { fadeOut(animationSpec = tween(Motion.tabFadeMs)) },
            ) { entry ->
                val args = entry.toRoute<AppRoute.NoteEditor>()
                val context = androidx.compose.ui.platform.LocalContext.current
                val app = context.applicationContext as TypoLockApplication
                val editorViewModel: com.typolock.feature.notes.EditorViewModel =
                    androidx.lifecycle.viewmodel.compose.viewModel(
                    factory = com.typolock.feature.notes.EditorViewModel.Factory(
                        app.noteRepository,
                        app.settingsRepository,
                        args.noteId,
                    ),
                    )
                com.typolock.feature.notes.TypewriterEditorScreen(
                    viewModel = editorViewModel,
                    onBack = { navController.popBackStack() },
                )
            }
            composable<AppRoute.Profile>(
                enterTransition = { fadeIn(animationSpec = tween(Motion.tabFadeMs)) },
                exitTransition = { fadeOut(animationSpec = tween(Motion.tabFadeMs)) },
                popEnterTransition = { fadeIn(animationSpec = tween(Motion.tabFadeMs)) },
                popExitTransition = { fadeOut(animationSpec = tween(Motion.tabFadeMs)) },
            ) {
                androidx.compose.runtime.DisposableEffect(Unit) {
                    isProfileVisible = true
                    onDispose { isProfileVisible = false }
                }
                val context = androidx.compose.ui.platform.LocalContext.current
                val app = context.applicationContext as TypoLockApplication
                val profileViewModel: com.typolock.feature.profile.ProfileViewModel =
                    androidx.lifecycle.viewmodel.compose.viewModel(
                    factory = com.typolock.feature.profile.ProfileViewModel.Factory(
                        context,
                        app.profileRepository,
                        app.settingsRepository,
                    ),
                    )
                com.typolock.feature.profile.ProfileScreen(
                    viewModel = profileViewModel,
                    onBack = { navController.popBackStack() },
                    onOpenSettings = {
                        isProfileVisible = true
                        navController.navigate(AppRoute.Settings)
                    },
                )
            }
            composable<AppRoute.Settings>(
                enterTransition = { fadeIn(animationSpec = tween(Motion.tabFadeMs)) },
                exitTransition = { fadeOut(animationSpec = tween(Motion.tabFadeMs)) },
                popEnterTransition = { fadeIn(animationSpec = tween(Motion.tabFadeMs)) },
                popExitTransition = { fadeOut(animationSpec = tween(Motion.tabFadeMs)) },
            ) {
                androidx.compose.runtime.DisposableEffect(Unit) {
                    isProfileVisible = true
                    onDispose { isProfileVisible = false }
                }
                val context = androidx.compose.ui.platform.LocalContext.current
                val app = context.applicationContext as TypoLockApplication
                val settingsViewModel: com.typolock.feature.profile.SettingsViewModel =
                    androidx.lifecycle.viewmodel.compose.viewModel(
                    factory = com.typolock.feature.profile.SettingsViewModel.Factory(
                        context,
                        app.settingsRepository,
                        app.profileRepository,
                    ),
                    )
                com.typolock.feature.profile.SettingsScreen(
                    viewModel = settingsViewModel,
                    onBack = { navController.popBackStack() },
                )
            }
        }
    }
}
