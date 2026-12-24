package com.typolock.data.cloud

import io.github.jan-tennert.supabase.SupabaseClient
import io.github.jan-tennert.supabase.auth.Auth
import io.github.jan-tennert.supabase.createSupabaseClient
import io.github.jan-tennert.supabase.postgrest.Postgrest

/**
 * Phase 14 cloud foundation.
 *
 * Builds the Supabase client lazily from the app's BuildConfig
 * (SUPABASE_URL / SUPABASE_ANON_KEY, sourced from env or the
 * git-ignored local.properties). When either value is blank the
 * provider returns null and the whole cloud layer stays inert — the
 * app remains 100% offline exactly as before.
 *
 * Backend (project `typolock`, ref qvjdrusmsyozagileevx):
 *  - `profiles` + generic `user_data` (user_id, kind, remote_id, payload)
 *    tables with owner-only RLS — schema ready for the sync slice.
 *  - Auth email sign-in lands with the sync UI in the next slice;
 *    INTERNET permission is added then too (no network calls yet).
 */
object SupabaseClientProvider {

    @Volatile
    private var cached: SupabaseClient? = null

    /** True when URL + key are configured (cloud features may run). */
    fun isConfigured(url: String, key: String): Boolean =
        url.isNotBlank() && key.isNotBlank()

    fun client(url: String, key: String): SupabaseClient? {
        if (!isConfigured(url, key)) return null
        cached?.let { return it }
        return synchronized(this) {
            cached ?: createSupabaseClient(url, key) {
                install(Auth)
                install(Postgrest)
            }.also { cached = it }
        }
    }
}
