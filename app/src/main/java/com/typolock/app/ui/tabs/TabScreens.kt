package com.typolock.app.ui.tabs

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.typolock.designsystem.component.AppTopBar
import com.typolock.designsystem.component.ContextPill
import com.typolock.designsystem.component.EmptyState
import com.typolock.designsystem.icons.CalendarDays
import com.typolock.designsystem.icons.Clock
import com.typolock.designsystem.icons.PenLine
import com.typolock.designsystem.icons.Search

/**
 * Remaining tab shells. Focus landed in Phase 5 (:feature:focus) and
 * Habits in Phase 7 (:feature:habits); Plan (8) and Write (9) replace
 * these next.
 */
@Composable
fun PlanTabScreen(onProfileClick: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        AppTopBar(
            title = "PLAN",
            contextPill = { ContextPill(text = "DEC 2026") },
            quickActionIcon = Clock,
            quickActionDescription = "Today",
            onQuickAction = { /* Phase 8 */ },
            onProfileClick = onProfileClick,
        )
        EmptyState(
            icon = CalendarDays,
            title = "Aaj koi block nahi",
            message = "Ek time block banao — phone khud discipline rakhega.",
        )
    }
}

@Composable
fun WriteTabScreen(onProfileClick: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        AppTopBar(
            title = "WRITE",
            contextPill = { ContextPill(text = "48 notes") },
            quickActionIcon = Search,
            quickActionDescription = "Search notes",
            onQuickAction = { /* Phase 9 */ },
            onProfileClick = onProfileClick,
        )
        EmptyState(
            icon = PenLine,
            title = "Khaali kaagaz",
            message = "Pehla shabd likho_",
        )
    }
}
