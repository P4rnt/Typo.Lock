package com.typolock.designsystem.theme

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

/**
 * TYPO·LOCK wordmark — Space Grotesk Bold, letter-spacing +0.04em.
 * The middle dot is always Signal Orange (PLAN §1 / blueprint §05).
 */
@Composable
fun Wordmark(
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 22.sp,
    baseColor: androidx.compose.ui.graphics.Color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
    dotColor: androidx.compose.ui.graphics.Color = SignalOrange,
) {
    val text = buildAnnotatedString {
        append("TYPO")
        withStyle(SpanStyle(color = dotColor)) { append("·") }
        append("LOCK")
    }
    Text(
        text = text,
        modifier = modifier,
        color = baseColor,
        fontFamily = SpaceGrotesk,
        fontWeight = FontWeight.W700,
        fontSize = fontSize,
        letterSpacing = fontSize * 0.04f,
    )
}
