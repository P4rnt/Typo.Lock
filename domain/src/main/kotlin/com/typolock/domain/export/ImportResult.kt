package com.typolock.domain.export

/** Outcome of a JSON import (Phase 3 exporter, UI in Phase 10). */
sealed interface ImportResult {
    data class Success(val recordCount: Int) : ImportResult
    data class Failure(val reason: String) : ImportResult
}
