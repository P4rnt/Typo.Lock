package com.typolock.feature.onboarding

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import com.typolock.designsystem.component.TypoPrimaryButton
import com.typolock.designsystem.component.TypoTextButton
import androidx.compose.material3.MaterialTheme
import com.typolock.designsystem.theme.Spacing

/**
 * Onboarding shell (Phase 4, S02): 3 steps — Goal → Default session →
 * Permissions. HorizontalPager, progress dots top-left, Skip top-right.
 * Never forced: Skip / Not-now land in Focus Home (timer-only mode).
 */
@Composable
fun OnboardingScreen(
    viewModel: OnboardingViewModel,
    guideVideoResId: Int = 0,
) {
    val pagerState = rememberPagerState(pageCount = { 3 })
    var selectedGoals by remember { mutableStateOf<Set<String>>(emptySet()) }
    var defaultDurationMin by remember { mutableStateOf(45) }
    var defaultModeId by remember { mutableStateOf("study") }
    var strictDefault by remember { mutableStateOf(false) }

    val scope = androidx.compose.runtime.rememberCoroutineScope()
    fun finish() = viewModel.finish(
        goals = selectedGoals,
        defaultDurationMin = defaultDurationMin,
        defaultModeId = defaultModeId,
        strictDefault = strictDefault,
    )

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.xl, vertical = Spacing.md),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProgressDots(currentPage = pagerState.currentPage, totalPages = 3)
            TypoTextButton(text = "Skip", onClick = viewModel::finishSkipping)
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            userScrollEnabled = true,
        ) { page ->
            when (page) {
                0 -> GoalPage(
                    selectedGoals = selectedGoals,
                    onGoalsChange = { selectedGoals = it },
                )
                1 -> SessionPage(
                    durationMinutes = defaultDurationMin,
                    onDurationChange = { defaultDurationMin = it },
                    modeId = defaultModeId,
                    onModeChange = { defaultModeId = it },
                    strictDefault = strictDefault,
                    onStrictChange = { strictDefault = it },
                )
                else -> PermissionsPage(
                    onFinish = ::finish,
                    onNotNow = ::finish,
                    guideVideoResId = guideVideoResId,
                )
            }
        }

        if (pagerState.currentPage < 2) {
            Column(modifier = Modifier.padding(horizontal = Spacing.xl, vertical = Spacing.lg)) {
                TypoPrimaryButton(
                    onClick = {
                        scope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    },
                ) {
                    Text("Continue")
                }
            }
        }
    }
}

@Composable
private fun ProgressDots(currentPage: Int, totalPages: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        repeat(totalPages) { index ->
            val width by animateDpAsState(
                targetValue = if (index == currentPage) 24.dp else 8.dp,
                label = "dot-width",
            )
            Box(
                modifier = Modifier
                    .size(width = width, height = 8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(
                        if (index == currentPage) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f),
                    ),
            )
        }
    }
}
