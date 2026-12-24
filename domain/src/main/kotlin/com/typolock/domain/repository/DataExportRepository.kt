package com.typolock.domain.repository

import com.typolock.domain.export.ImportResult

/**
 * Full-data JSON export / import, ahead of any cloud sync (Phase 3).
 * Import is transactional: either the whole backup lands or nothing does.
 */
interface DataExportRepository {
    suspend fun exportJson(): String

    suspend fun importJson(json: String): ImportResult
}
