package com.typolock.app.ui.tabs

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.typolock.designsystem.component.AppTopBar
import com.typolock.designsystem.component.ContextPill
import com.typolock.designsystem.component.EmptyState
import com.typolock.designsystem.icons.PenLine
import com.typolock.designsystem.icons.Search

/**
 * Remaining tab shell. Focus landed in Phase 5 (:feature:focus),
 * Habits in Phase 7 (:feature:habits) and Plan in Phase 8
 * (:feature:planner); Write (9) replaces this next.
 */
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
