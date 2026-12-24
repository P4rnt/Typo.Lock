package com.typolock.platform

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings

/**
 * Phase 13 QA: OEM battery-killer guidance.
 *
 * Indian-market phones (Xiaomi/HyperOS, Realme, Oppo, Vivo) aggressively
 * kill background apps, which can stop Auto-Block alarms and the session
 * foreground service. The in-app guide (Settings → Battery & autostart)
 * walks the user through the exact toggles per brand and deep-links to
 * the relevant system screens. Every brand-specific intent has a safe
 * fallback (App details), so a wrong component name can never dead-end.
 */
enum class BatteryBrand(val displayName: String) {
    XIAOMI("Xiaomi / Redmi / POCO"),
    REALME("Realme"),
    OPPO("Oppo"),
    VIVO("Vivo"),
    SAMSUNG("Samsung"),
    GENERIC("Other Android"),
}

data class BatteryBrandGuide(
    val brand: BatteryBrand,
    /** One-line "why" shown at the top of the guide card. */
    val summary: String,
    /** Numbered, plain-language steps (Hinglish, guilt-free). */
    val steps: List<String>,
    /** Brand settings component (autostart or battery screen), if known. */
    val component: Pair<String, String>? = null,
)

/** Maps Build.MANUFACTURER / BRAND strings to a guide. Pure + tested. */
fun detectBatteryBrand(manufacturer: String?, brand: String?): BatteryBrand {
    val haystack = "${manufacturer.orEmpty()} ${brand.orEmpty()}".lowercase()
    return when {
        "xiaomi" in haystack || "redmi" in haystack || "poco" in haystack -> BatteryBrand.XIAOMI
        "realme" in haystack -> BatteryBrand.REALME
        "oppo" in haystack -> BatteryBrand.OPPO
        "vivo" in haystack -> BatteryBrand.VIVO
        "samsung" in haystack -> BatteryBrand.SAMSUNG
        else -> BatteryBrand.GENERIC
    }
}

object BatteryGuides {

    val all: List<BatteryBrandGuide> = listOf(
        BatteryBrandGuide(
            brand = BatteryBrand.XIAOMI,
            summary = "HyperOS background apps ko band kar deta hai. AutoStart + " +
                "No restrictions ON karo taaki Auto-Block aur session timer chalte rahen.",
            steps = listOf(
                "Security app kholo → Autostart → TYPO·LOCK par toggle ON karo.",
                "Settings → Battery → TYPO·LOCK → \"No restrictions\" chuno.",
                "Recents screen mein TYPO·LOCK ko lock karo (padlock icon), taaki \"Clear all\" se band na ho.",
                "Agar phir bhi band ho, Security app → Battery saver mein TYPO·LOCK ko \"No restrictions\" par rehne do.",
            ),
            component = "com.miui.securitycenter" to
                "com.miui.permcenter.autostart.AutoStartManagementActivity",
        ),
        BatteryBrandGuide(
            brand = BatteryBrand.REALME,
            summary = "ColorOS battery saver background kaam rok deta hai. " +
                "Auto-launch aur unrestricted battery ON karna hota hai.",
            steps = listOf(
                "Settings → Apps → App management → TYPO·LOCK kholo.",
                "\"Auto-launch\" aur \"Allow background activity\" dono ON karo.",
                "Battery → TYPO·LOCK → \"No restrictions\" chuno.",
                "Recents mein TYPO·LOCK ko lock kar do taaki ek-tap clear se band na ho.",
            ),
            component = "com.coloros.safecenter" to
                "com.coloros.safecenter.permission.startup.StartupAppListActivity",
        ),
        BatteryBrandGuide(
            brand = BatteryBrand.OPPO,
            summary = "ColorOS mein background activity by default limited hoti hai. " +
                "Neeche wale toggles Auto-Block ko reliable banate hain.",
            steps = listOf(
                "Settings → Apps → App management → TYPO·LOCK kholo.",
                "\"Auto-launch\" ON karo aur \"Allow background activity\" ON karo.",
                "Battery → TYPO·LOCK → \"No restrictions\" chuno.",
                "Recents screen mein app ko lock karo (padlock), \"Clear all\" se bachne ke liye.",
            ),
            component = "com.coloros.safecenter" to
                "com.coloros.safecenter.permission.startup.StartupAppListActivity",
        ),
        BatteryBrandGuide(
            brand = BatteryBrand.VIVO,
            summary = "Funtouch OS background power rok deta hai. " +
                "High background power allow karne se alarms time par fire honge.",
            steps = listOf(
                "Settings → Battery → Background power consumption management kholo.",
                "TYPO·LOCK ke liye \"High\" background power allow karo.",
                "Settings → Apps → TYPO·LOCK → Autostart / background start ON karo.",
                "i Manager mein TYPO·LOCK ko \"Don't restrict\" / allow list mein rakho.",
            ),
            component = "com.vivo.permissionmanager" to
                "com.vivo.permissionmanager.activity.BgStartUpManagerActivity",
        ),
        BatteryBrandGuide(
            brand = BatteryBrand.SAMSUNG,
            summary = "One UI \"sleeping apps\" ko deep-sleep mein daal deta hai. " +
                "TYPO·LOCK ko \"Never sleeping\" mein add karo.",
            steps = listOf(
                "Settings → Battery → Background usage limits kholo.",
                "\"Never sleeping apps\" → + → TYPO·LOCK add karo.",
                "Settings → Apps → TYPO·LOCK → Battery → \"Unrestricted\" chuno.",
                "Device care ka \"Auto optimize\" TYPO·LOCK ko sleeping mein nahi daalega jab ye ON ho.",
            ),
            component = null,
        ),
        BatteryBrandGuide(
            brand = BatteryBrand.GENERIC,
            summary = "Kuch phones background apps ko band kar dete hain. " +
                "Battery ko Unrestricted karne se Auto-Block reliable rahega.",
            steps = listOf(
                "Settings → Apps → TYPO·LOCK → Battery kholo.",
                "\"Unrestricted\" battery option chuno.",
                "Agar phone autostart option deta hai, use ON karo.",
                "Phone restart ke baad bhi TYPO·LOCK khud Auto-Block dobara schedule kar dega.",
            ),
            component = null,
        ),
    )

    fun guideFor(brand: BatteryBrand): BatteryBrandGuide =
        all.first { it.brand == brand }
}

/** Deep links used by the battery guide screen. All are guarded:
 *  callers catch [ActivityNotFoundException] and fall back gracefully. */
object BatteryOptimizationIntents {

    /** System battery-optimization exemption request for this app. */
    fun ignoreBatteryOptimizations(context: Context) {
        val intent = Intent(
            Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
            Uri.parse("package:${context.packageName}"),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    /** Battery-optimization settings list (lets the user pick TYPO·LOCK). */
    fun batteryOptimizationSettings(context: Context) {
        val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    /** App details — universal fallback that always exists. */
    fun appDetails(context: Context) {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.parse("package:${context.packageName}"),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    /** Brand autostart/battery screen when known; throws if absent. */
    fun brandSettings(context: Context, guide: BatteryBrandGuide) {
        val (pkg, cls) = guide.component ?: run {
            appDetails(context)
            return
        }
        val intent = Intent(Intent.ACTION_VIEW).apply {
            component = ComponentName(pkg, cls)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            appDetails(context)
        }
    }
}
