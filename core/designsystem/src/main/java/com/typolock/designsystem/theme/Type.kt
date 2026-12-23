package com.typolock.designsystem.theme

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.unit.sp
import com.typolock.designsystem.R

/**
 * 4-font system (PLAN §1 / blueprint §07), all Google Fonts, bundled as TTFs:
 *  1. Space Grotesk  — headings, uppercase labels (+0.08em tracking)
 *  2. Plus Jakarta Sans — UI / body
 *  3. JetBrains Mono — timer & numbers (tabular-nums)
 *  4. Courier Prime  — typewriter canvas only
 *
 * Variable fonts (Space Grotesk / Jakarta / JetBrains Mono) are loaded with
 * explicit weight variation settings so each weight renders truly, not
 * synthetically bolded.
 */
@OptIn(ExperimentalComposeUiApi::class)
private fun variableFont(resId: Int, weight: FontWeight) = Font(
    resId = resId,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
)

val SpaceGrotesk = FontFamily(
    variableFont(R.font.space_grotesk_variable, FontWeight.W400),
    variableFont(R.font.space_grotesk_variable, FontWeight.W500),
    variableFont(R.font.space_grotesk_variable, FontWeight.W600),
    variableFont(R.font.space_grotesk_variable, FontWeight.W700),
)

val PlusJakartaSans = FontFamily(
    variableFont(R.font.plus_jakarta_sans_variable, FontWeight.W400),
    variableFont(R.font.plus_jakarta_sans_variable, FontWeight.W500),
    variableFont(R.font.plus_jakarta_sans_variable, FontWeight.W600),
    variableFont(R.font.plus_jakarta_sans_variable, FontWeight.W700),
)

val JetBrainsMono = FontFamily(
    variableFont(R.font.jet_brains_mono_variable, FontWeight.W400),
    variableFont(R.font.jet_brains_mono_variable, FontWeight.W500),
    variableFont(R.font.jet_brains_mono_variable, FontWeight.W600),
    variableFont(R.font.jet_brains_mono_variable, FontWeight.W700),
)

val CourierPrime = FontFamily(
    Font(R.font.courier_prime_regular, FontWeight.Normal, FontStyle.Normal),
    Font(R.font.courier_prime_regular, FontWeight.Normal, FontStyle.Italic),
    Font(R.font.courier_prime_bold, FontWeight.Bold, FontStyle.Normal),
    Font(R.font.courier_prime_bold_italic, FontWeight.Bold, FontStyle.Italic),
)

val TypoLockTypography = Typography(
    // display — active timer: JetBrains Mono 700, 56/60, tabular digits
    displayLarge = TextStyle(
        fontFamily = JetBrainsMono,
        fontWeight = FontWeight.W700,
        fontSize = 56.sp,
        lineHeight = 60.sp,
        fontFeatureSettings = "tnum",
    ),
    // headline — screen title: Space Grotesk 700, 24/30
    headlineLarge = TextStyle(
        fontFamily = SpaceGrotesk,
        fontWeight = FontWeight.W700,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = 0.08.em,
    ),
    // title — card title / sheet title: Jakarta 600, 17/24
    titleLarge = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.W600,
        fontSize = 17.sp,
        lineHeight = 24.sp,
    ),
    // body — text / list items: Jakarta 400, 15/22
    bodyLarge = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.W400,
        fontSize = 15.sp,
        lineHeight = 22.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.W400,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    // label — section labels / chips: Space Grotesk 600 caps, 11/14 +0.08em
    labelLarge = TextStyle(
        fontFamily = SpaceGrotesk,
        fontWeight = FontWeight.W600,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.08.em,
    ),
    labelMedium = TextStyle(
        fontFamily = SpaceGrotesk,
        fontWeight = FontWeight.W600,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.08.em,
    ),
    // note — typewriter editor: Courier Prime 400, 17/28
    bodySmall = TextStyle(
        fontFamily = CourierPrime,
        fontWeight = FontWeight.Normal,
        fontSize = 17.sp,
        lineHeight = 28.sp,
    ),
)
