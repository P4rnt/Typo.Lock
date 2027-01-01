package com.typolock.app.ui.splash

import android.content.Context
import android.provider.Settings
import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.typolock.designsystem.icons.CalendarDays
import com.typolock.designsystem.icons.CircleCheck
import com.typolock.designsystem.icons.NotebookPen
import com.typolock.designsystem.icons.Timer
import com.typolock.designsystem.theme.BrandMarkKeycap
import com.typolock.designsystem.theme.BrandMarkRim
import com.typolock.designsystem.theme.BrandMarkPlate
import com.typolock.designsystem.theme.BrandMarkLock
import com.typolock.designsystem.theme.BrandMarkCursor
import com.typolock.designsystem.theme.CarbonInk
import com.typolock.designsystem.theme.JetBrainsMono
import com.typolock.designsystem.theme.MutedSlate
import com.typolock.designsystem.theme.NeonOrange
import com.typolock.designsystem.theme.OffWhite
import com.typolock.designsystem.theme.SignalOrange
import com.typolock.designsystem.theme.SpaceGrotesk
import com.typolock.designsystem.theme.Spacing
import kotlinx.coroutines.delay

/** Full (~1.8s) on first launch; Quick (~0.9s) for returning users. */
enum class RevealVariant { Full, Quick }

private fun Context.isReducedMotionEnabled(): Boolean =
    Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f

/**
 * Cinematic open scene (PLAN §3): keycap press → padlock unlock → wordmark
 * stagger → typewriter tagline → four pillars → orange ring expands into
 * Focus. Tap anywhere to skip. Reduced motion collapses it to a 200ms fade.
 * Pure Compose Canvas + springs — no video file.
 */
@Composable
fun CinematicReveal(
    variant: RevealVariant,
    onFinished: () -> Unit,
) {
    val context = LocalContext.current
    val view = LocalView.current
    val reducedMotion = remember { context.isReducedMotionEnabled() }

    var finished by remember { mutableStateOf(false) }
    fun finish() {
        if (!finished) {
            finished = true
            onFinished()
        }
    }

    if (reducedMotion) {
        LaunchedEffect(Unit) {
            delay(200)
            finish()
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(CarbonInk)
                .clickable { finish() },
            contentAlignment = Alignment.Center,
        ) {
            AnimatedLogo(keyScale = 1f, shackleRotationDeg = 0f, cursorAlpha = 1f, modifier = Modifier.size(120.dp))
        }
        return
    }

    var showLogo by remember { mutableStateOf(false) }
    var showWordmark by remember { mutableStateOf(false) }
    var showTagline by remember { mutableStateOf(false) }
    var showPillars by remember { mutableStateOf(false) }
    var expanding by remember { mutableStateOf(false) }
    val keyScale = remember { Animatable(1.08f) }

    val full = variant == RevealVariant.Full
    LaunchedEffect(variant) {
        delay(if (full) 150 else 80)
        showLogo = true
        keyScale.animateTo(1f, spring(dampingRatio = 0.7f, stiffness = 300f))
        delay(if (full) 230 else 120) // key press lands
        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
        keyScale.animateTo(0.92f, tween(durationMillis = 80))
        keyScale.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = 420f))
        delay(if (full) 70 else 60)
        showWordmark = true
        if (full) {
            delay(200)
            showTagline = true
            // The tagline types at 28ms per character (~1.1s). Keep the
            // reveal alive until the complete sentence and cursor are visible.
            delay(1_200)
            showPillars = true
            delay(420)
        } else {
            delay(350)
        }
        expanding = true
    }
    LaunchedEffect(expanding) {
        if (expanding) {
            delay(400)
            finish()
        }
    }

    val shackleRotation by animateFloatAsState(
        targetValue = if (showWordmark) -14f else 0f,
        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
        label = "shackle-unlock",
    )
    val cursorAlpha by animateFloatAsState(
        targetValue = if (showWordmark) 1f else 0f,
        animationSpec = tween(durationMillis = 250),
        label = "cursor-draw",
    )
    val expandScale by animateFloatAsState(
        targetValue = if (expanding) 3.4f else 0f,
        animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
        label = "ring-expand",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CarbonInk)
            .clickable { finish() },
        contentAlignment = Alignment.Center,
    ) {
        if (showLogo) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                AnimatedLogo(
                    keyScale = keyScale.value,
                    shackleRotationDeg = shackleRotation,
                    cursorAlpha = cursorAlpha,
                    modifier = Modifier.size(120.dp),
                )
                Spacer(modifier = Modifier.height(Spacing.lg))
                WordmarkReveal(visible = showWordmark, fontSize = 28.sp)
                if (full && showTagline) {
                    Spacer(modifier = Modifier.height(Spacing.md))
                    TypewriterTagline()
                }
                if (full && showPillars) {
                    Spacer(modifier = Modifier.height(Spacing.xl))
                    PillarRow()
                }
            }
        }
        if (expanding) {
            Box(
                modifier = Modifier
                    .size(320.dp)
                    .graphicsLayerScale(expandScale)
                    .clip(CircleShape)
                    .background(NeonOrange),
            )
        }
        Text(
            text = "v1.0 · made for deep work",
            fontFamily = JetBrainsMono,
            fontSize = 10.sp,
            color = MutedSlate,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp),
        )
    }
}

private fun Modifier.graphicsLayerScale(scale: Float): Modifier =
    this.graphicsLayer { scaleX = scale; scaleY = scale }

/** Animated brand mark: tactile keycap, inset plate and lock with an orange keyhole. */
@Composable
private fun AnimatedLogo(
    keyScale: Float,
    shackleRotationDeg: Float,
    cursorAlpha: Float,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.graphicsLayerScale(keyScale),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = center
            val unit = size.minDimension
            val outerHalf = unit * 0.38f
            val outerTop = Offset(c.x - outerHalf, c.y - outerHalf)
            val outerSize = androidx.compose.ui.geometry.Size(outerHalf * 2, outerHalf * 2)
            val outerRadius = androidx.compose.ui.geometry.CornerRadius(unit * 0.14f)

            drawRoundRect(
                color = BrandMarkKeycap,
                topLeft = Offset(outerTop.x, outerTop.y + unit * 0.025f),
                size = outerSize,
                cornerRadius = outerRadius,
            )
            drawRoundRect(
                color = BrandMarkRim,
                topLeft = Offset(outerTop.x + unit * 0.035f, outerTop.y + unit * 0.035f),
                size = androidx.compose.ui.geometry.Size(outerSize.width - unit * 0.07f, outerSize.height - unit * 0.07f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(unit * 0.115f),
            )
            drawRoundRect(
                color = BrandMarkPlate,
                topLeft = Offset(outerTop.x + unit * 0.105f, outerTop.y + unit * 0.105f),
                size = androidx.compose.ui.geometry.Size(outerSize.width - unit * 0.21f, outerSize.height - unit * 0.21f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(unit * 0.085f),
            )

            val bodyW = unit * 0.34f
            val bodyH = unit * 0.245f
            val bodyTop = c.y + unit * 0.015f
            drawRoundRect(
                color = BrandMarkLock,
                topLeft = Offset(c.x - bodyW / 2, bodyTop),
                size = androidx.compose.ui.geometry.Size(bodyW, bodyH),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(unit * 0.055f),
            )
            drawArc(
                color = BrandMarkLock,
                startAngle = 180f - shackleRotationDeg,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(c.x - bodyW * 0.30f, bodyTop - bodyW * 0.43f),
                size = androidx.compose.ui.geometry.Size(bodyW * 0.60f, bodyW * 0.52f),
                style = Stroke(width = unit * 0.052f, cap = StrokeCap.Round),
            )
            drawRoundRect(
                color = BrandMarkCursor.copy(alpha = cursorAlpha),
                topLeft = Offset(c.x - unit * 0.018f, bodyTop + bodyH * 0.25f),
                size = androidx.compose.ui.geometry.Size(unit * 0.036f, bodyH * 0.50f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(unit * 0.018f),
            )
        }
    }
}

/** Wordmark letters stagger in, 40ms apart. The dot is always orange. */
@Composable
private fun WordmarkReveal(visible: Boolean, fontSize: TextUnit) {
    val density = LocalDensity.current
    Row {
        "TYPO·LOCK".forEachIndexed { index, char ->
            val alpha = remember { Animatable(0f) }
            val offsetY = remember { Animatable(with(density) { 6.dp.toPx() }) }
            LaunchedEffect(visible) {
                if (visible) {
                    delay(index * 40L)
                    alpha.animateTo(1f, tween(durationMillis = 200))
                    offsetY.animateTo(0f, tween(durationMillis = 200))
                }
            }
            Text(
                text = char.toString(),
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.W700,
                fontSize = fontSize,
                letterSpacing = fontSize * 0.04f,
                color = if (char == '·') SignalOrange else OffWhite,
                modifier = Modifier
                    .graphicsLayer { this.alpha = alpha.value }
                    .offset { IntOffset(0, offsetY.value.toInt()) },
            )
        }
    }
}

/** "Take back your brain. Type. Plan. Focus._" — typewriter, 28ms/char. */
@Composable
private fun TypewriterTagline() {
    val fullText = "Take back your brain. Type. Plan. Focus."
    var typedCount by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        while (typedCount < fullText.length) {
            delay(28)
            typedCount++
        }
    }
    val infiniteTransition = rememberInfiniteTransition(label = "cursor-blink")
    val cursorAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 530)),
        label = "cursor",
    )
    Row {
        Text(
            text = fullText.substring(0, typedCount),
            fontFamily = JetBrainsMono,
            fontSize = 14.sp,
            color = OffWhite,
        )
        Text(
            text = "_",
            fontFamily = JetBrainsMono,
            fontSize = 14.sp,
            color = SignalOrange,
            modifier = Modifier.graphicsLayer { alpha = cursorAlpha },
        )
    }
}

@Composable
private fun PillarRow() {
    val icons: List<ImageVector> = listOf(Timer, CircleCheck, CalendarDays, NotebookPen)
    Row(
        horizontalArrangement = Arrangement.spacedBy(Spacing.xl),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        icons.forEach { icon ->
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = OffWhite.copy(alpha = 0.85f),
                modifier = Modifier.size(22.dp),
            )
        }
    }
}
