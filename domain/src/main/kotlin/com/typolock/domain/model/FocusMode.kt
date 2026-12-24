package com.typolock.domain.model

/** A focus mode (Study / Work / Sleep / Custom). Mirrors the Room entity. */
data class FocusMode(
    val id: String,
    val name: String,
    val iconKey: String,
    val defaultDurationMin: Int,
    val strictDefault: Boolean = false,
    val frictionType: String = "breathing",
    val isBuiltIn: Boolean = true,
    val createdAt: Long,
)

/** An installed app as the blocklist / suitcase sees it. */
data class AppEntry(
    val packageName: String,
    val label: String,
)
