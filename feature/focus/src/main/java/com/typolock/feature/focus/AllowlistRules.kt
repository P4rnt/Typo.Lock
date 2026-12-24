package com.typolock.feature.focus

/**
 * Suitcase cap — pure logic, unit-tested. The repository enforces the
 * same cap on write; the picker enforces it interactively (shake + REJECT).
 */
object AllowlistRules {
    const val MAX = 5

    fun canAdd(currentCount: Int): Boolean = currentCount < MAX

    fun isValid(count: Int): Boolean = count in 0..MAX
}
