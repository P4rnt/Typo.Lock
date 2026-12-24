package com.typolock.feature.profile

import android.content.ActivityNotFoundException
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.typolock.designsystem.component.BentoCard
import com.typolock.designsystem.component.TypoChip
import com.typolock.designsystem.component.TypoPrimaryButton
import com.typolock.designsystem.component.TypoTextButton
import com.typolock.designsystem.icons.ArrowLeft
import com.typolock.designsystem.icons.Zap
import com.typolock.designsystem.theme.Spacing
import com.typolock.platform.BatteryBrand
import com.typolock.platform.BatteryGuides
import com.typolock.platform.BatteryOptimizationIntents
import com.typolock.platform.detectBatteryBrand

/**
 * Phase 13: OEM battery-killer guided screen.
 *
 * Xiaomi/HyperOS, Realme, Oppo, Vivo aur Samsung phones background apps
 * ko band kar dete hain — bina is guide ke Auto-Block alarms aur session
 * timer kabhi-kabhi ruk sakte hain. Brand auto-detect hota hai, steps
 * Hinglish mein hain, aur har button system settings tak le jaata hai
 * (koi bhi step fail ho to App details fallback hai).
 */
@Composable
fun BatteryGuideScreen(
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val detected = remember {
        detectBatteryBrand(Build.MANUFACTURER, Build.BRAND)
    }
    var selectedBrand by remember { mutableStateOf(detected) }
    val guide = BatteryGuides.guideFor(selectedBrand)

    fun safeOpen(block: () -> Unit) {
        try {
            block()
        } catch (_: ActivityNotFoundException) {
            runCatching { BatteryOptimizationIntents.appDetails(context) }
                .onFailure {
                    Toast.makeText(
                        context,
                        "Settings nahi khul paya — Settings app se TYPO·LOCK dhoondho",
                        Toast.LENGTH_LONG,
                    ).show()
                }
        } catch (_: SecurityException) {
            Toast.makeText(
                context,
                "Ye setting is phone par direct nahi khulti — App details try karo",
                Toast.LENGTH_LONG,
            ).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.sm, vertical = Spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(ArrowLeft, contentDescription = "Wapas")
            }
            Text(
                text = "BATTERY & AUTOSTART",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }

        Column(modifier = Modifier.padding(horizontal = Spacing.xl)) {
            Text(
                text = "Phone band karega, TYPO·LOCK nahi",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(Spacing.sm))
            Text(
                text = "Kuch phones background apps ko band kar dete hain. " +
                    "Auto-Block aur session timer sahi chalane ke liye neeche wale " +
                    "2 minute ke steps kar lo. Tumhara phone: ${detected.displayName}.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(Spacing.lg))
            Text(
                text = "APNA PHONE CHUNO",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(Spacing.sm))

            // Brand chips — scrollable row, 48dp targets via TypoChip.
            Row(
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = Spacing.xs),
            ) {
                BatteryBrand.entries.forEach { brand ->
                    TypoChip(
                        label = brandShortLabel(brand),
                        selected = brand == selectedBrand,
                        onClick = { selectedBrand = brand },
                    )
                }
            }

            Spacer(Modifier.height(Spacing.md))
            BentoCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Zap,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(Modifier.width(Spacing.md))
                        Text(
                            text = guide.brand.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(Modifier.height(Spacing.sm))
                    Text(
                        text = guide.summary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(Spacing.md))
                    guide.steps.forEachIndexed { index, step ->
                        Row(
                            modifier = Modifier.padding(vertical = Spacing.xs),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Text(
                                text = "${index + 1}.",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Spacer(Modifier.width(Spacing.md))
                            Text(
                                text = step,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(Spacing.lg))
            TypoPrimaryButton(
                onClick = { safeOpen { BatteryOptimizationIntents.brandSettings(context, guide) } },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Brand settings kholo")
            }
            Spacer(Modifier.height(Spacing.sm))
            TypoTextButton(
                text = "Battery optimization OFF karo",
                onClick = {
                    safeOpen { BatteryOptimizationIntents.ignoreBatteryOptimizations(context) }
                },
            )
            TypoTextButton(
                text = "App details kholo (fallback)",
                onClick = { safeOpen { BatteryOptimizationIntents.appDetails(context) } },
            )

            Spacer(Modifier.height(Spacing.md))
            BentoCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Phone restart ke baad bhi TYPO·LOCK khud Auto-Block " +
                        "dobara schedule kar dega — ye steps sirf phone ke " +
                        "\u201Cbackground band karo\u201D behaviour ko rokne ke liye hain. " +
                        "Emergency calls aur alarms TYPO·LOCK kabhi block nahi karta.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(Spacing.xl))
        }
    }
}

private fun brandShortLabel(brand: BatteryBrand): String = when (brand) {
    BatteryBrand.XIAOMI -> "Xiaomi"
    BatteryBrand.REALME -> "Realme"
    BatteryBrand.OPPO -> "Oppo"
    BatteryBrand.VIVO -> "Vivo"
    BatteryBrand.SAMSUNG -> "Samsung"
    BatteryBrand.GENERIC -> "Other"
}
