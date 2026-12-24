package com.typolock.platform

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Phase 13: OEM battery-guide brand detection + guide completeness. */
class BatteryGuideTest {

    @Test
    fun detectsXiaomiFamily() {
        assertEquals(BatteryBrand.XIAOMI, detectBatteryBrand("Xiaomi", "Xiaomi"))
        assertEquals(BatteryBrand.XIAOMI, detectBatteryBrand("Xiaomi", "Redmi Note 13"))
        assertEquals(BatteryBrand.XIAOMI, detectBatteryBrand(null, "POCO X6"))
    }

    @Test
    fun detectsColorOSAndFuntouchBrands() {
        assertEquals(BatteryBrand.REALME, detectBatteryBrand("realme", "RMX3521"))
        assertEquals(BatteryBrand.OPPO, detectBatteryBrand("OPPO", "CPH2603"))
        assertEquals(BatteryBrand.VIVO, detectBatteryBrand("vivo", "V2312"))
    }

    @Test
    fun detectsSamsung() {
        assertEquals(BatteryBrand.SAMSUNG, detectBatteryBrand("samsung", "SM-S918B"))
    }

    @Test
    fun unknownFallsBackToGeneric() {
        assertEquals(BatteryBrand.GENERIC, detectBatteryBrand("Google", "Pixel 8"))
        assertEquals(BatteryBrand.GENERIC, detectBatteryBrand("OnePlus", "12R"))
        assertEquals(BatteryBrand.GENERIC, detectBatteryBrand(null, null))
        assertEquals(BatteryBrand.GENERIC, detectBatteryBrand("", ""))
    }

    @Test
    fun detectionIsCaseInsensitive() {
        assertEquals(BatteryBrand.XIAOMI, detectBatteryBrand("XIAOMI", "REDMI"))
        assertEquals(BatteryBrand.VIVO, detectBatteryBrand("ViVo", "ViVo"))
    }

    @Test
    fun everyBrandHasAGuideWithSteps() {
        for (brand in BatteryBrand.entries) {
            val guide = BatteryGuides.guideFor(brand)
            assertEquals(brand, guide.brand)
            assertTrue("Guide for $brand needs steps", guide.steps.size >= 3)
            assertTrue("Guide for $brand needs a summary", guide.summary.isNotBlank())
        }
        assertEquals(BatteryBrand.entries.size, BatteryGuides.all.size)
    }

    @Test
    fun brandSettingsComponentsAreWellFormed() {
        for (guide in BatteryGuides.all) {
            guide.component?.let { (pkg, cls) ->
                assertTrue("Bad package for ${guide.brand}: $pkg", pkg.contains('.'))
                assertTrue("Bad class for ${guide.brand}: $cls", cls.contains('.'))
            }
        }
    }
}
