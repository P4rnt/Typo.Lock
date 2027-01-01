package com.typolock.feature.onboarding

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import com.typolock.designsystem.icons.BookOpen
import com.typolock.designsystem.icons.Briefcase
import com.typolock.designsystem.icons.EyeOff
import com.typolock.designsystem.icons.GraduationCap
import com.typolock.designsystem.icons.Moon
import com.typolock.designsystem.theme.CourierPrime
import com.typolock.designsystem.theme.Radii
import com.typolock.designsystem.theme.Spacing
import kotlinx.coroutines.delay

/** S02 page 1 — goal quiz. Typewriter headline, 2×2 multi-select cards. */
@Composable
fun GoalPage(
    selectedGoals: Set<String>,
    onGoalsChange: (Set<String>) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing.xl, vertical = Spacing.md),
    ) {
        TypewriterHeadline(text = "Take back your brain. Type. Plan. Focus.")
        Spacer(modifier = Modifier.height(Spacing.lg))
        Text(
            text = "Aapka main goal kya hai? (multiple chun sakte ho)",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(Spacing.xs))
        Text(
            text = "Roz kitna screen time? ≈ 6h 20m",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(Spacing.xl))

        val goals = listOf(
            GoalOption("study", "Study", "JEE · NEET · Exams", GraduationCap),
            GoalOption("work", "Work", "Deep work", Briefcase),
            GoalOption("less_scrolling", "Less scrolling", "Reels kam", EyeOff),
            GoalOption("better_sleep", "Better sleep", "Night lock", Moon),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                goals[0].let { GoalCard(it, selectedGoals.contains(it.id), onGoalsChange, selectedGoals) }
                goals[2].let { GoalCard(it, selectedGoals.contains(it.id), onGoalsChange, selectedGoals) }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                goals[1].let { GoalCard(it, selectedGoals.contains(it.id), onGoalsChange, selectedGoals) }
                goals[3].let { GoalCard(it, selectedGoals.contains(it.id), onGoalsChange, selectedGoals) }
            }
        }
    }
}

private data class GoalOption(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
)

@Composable
private fun GoalCard(
    option: GoalOption,
    selected: Boolean,
    onGoalsChange: (Set<String>) -> Unit,
    selectedGoals: Set<String>,
) {
    val view = LocalView.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .clickable {
                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                onGoalsChange(
                    if (selected) selectedGoals - option.id else selectedGoals + option.id,
                )
            },
        shape = RoundedCornerShape(Radii.card),
        color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
        else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            if (selected) 2.dp else 1.dp,
            if (selected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
        ),
    ) {
        Column(
            modifier = Modifier.padding(Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            Icon(
                imageVector = option.icon,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp),
            )
            Text(
                text = option.title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = option.subtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Courier Prime headline typed out letter-by-letter (35ms/char). */
@Composable
private fun TypewriterHeadline(text: String) {
    var typedCount by remember(text) { mutableStateOf(0) }
    LaunchedEffect(text) {
        while (typedCount < text.length) {
            delay(35)
            typedCount++
        }
    }
    Text(
        text = text.substring(0, typedCount) + "_",
        fontFamily = CourierPrime,
        fontSize = 21.sp,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.fillMaxWidth(),
    )
}
