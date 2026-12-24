package com.typolock.data.cloud

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Phase 14: cloud stays inert until SUPABASE_URL + key are configured —
 * a fresh clone / CI without secrets must behave exactly like the
 * offline MVP (client == null everywhere).
 */
class SupabaseClientProviderTest {

    @Test
    fun blankConfigIsUnconfigured() {
        assertFalse(SupabaseClientProvider.isConfigured("", ""))
        assertFalse(SupabaseClientProvider.isConfigured("https://x.supabase.co", ""))
        assertFalse(SupabaseClientProvider.isConfigured("", "sb_publishable_x"))
        assertFalse(SupabaseClientProvider.isConfigured("  ", "  "))
    }

    @Test
    fun fullConfigIsConfigured() {
        assertTrue(
            SupabaseClientProvider.isConfigured(
                "https://qvjdrusmsyozagileevx.supabase.co",
                "sb_publishable_example",
            ),
        )
    }

    @Test
    fun clientIsNullWhenUnconfigured() {
        assertNull(SupabaseClientProvider.client("", ""))
        assertNull(SupabaseClientProvider.client("https://x.supabase.co", ""))
    }
}
