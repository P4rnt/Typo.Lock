package com.typolock.data.planner

import com.typolock.data.widget.WidgetUpdater

import android.content.Context
import com.typolock.database.TypoLockDatabase
import com.typolock.database.entity.PlannerEvent as PlannerEventEntity
import com.typolock.domain.planner.PlannerEvent
import com.typolock.domain.repository.PlannerRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/** :data implementation of [PlannerRepository] (Phase 8). */
class PlannerRepositoryImpl(
    private val context: Context,
    private val database: TypoLockDatabase,
) : PlannerRepository {

    private val dao get() = database.plannerEventDao()

    init {
        AutoBlockScheduler.bind(context)
    }

    override fun observeInRange(start: Long, end: Long): Flow<List<PlannerEvent>> =
        dao.observeInRange(start, end).map { rows -> rows.map { it.toDomain() } }

    override suspend fun getInRange(start: Long, end: Long): List<PlannerEvent> =
        withContext(Dispatchers.IO) { dao.getInRange(start, end).map { it.toDomain() } }

    override suspend fun getAll(): List<PlannerEvent> =
        withContext(Dispatchers.IO) { dao.getAll().map { it.toDomain() } }

    override suspend fun getById(id: Long): PlannerEvent? =
        withContext(Dispatchers.IO) {
            dao.getInRange(Long.MIN_VALUE, Long.MAX_VALUE)
                .firstOrNull { it.id == id }?.toDomain()
        }

    override suspend fun save(event: PlannerEvent): PlannerEvent = withContext(Dispatchers.IO) {
        val rowId = dao.insert(event.toEntity())
        val saved = event.copy(id = if (event.id == 0L) rowId else event.id)
        if (saved.autoBlock) {
            AutoBlockScheduler.schedule(context, saved)
        } else {
            AutoBlockScheduler.cancel(context, saved.id)
        }
        WidgetUpdater.updateFocusWidget(context)
        saved
    }

    override suspend fun delete(id: Long) = withContext(Dispatchers.IO) {
        dao.deleteById(id)
        AutoBlockScheduler.cancel(context, id)
        WidgetUpdater.updateFocusWidget(context)
    }

    override suspend fun rescheduleAutoBlocks() = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val upcoming = dao.getAutoBlockDue(now, Long.MAX_VALUE)
        for (row in upcoming) {
            AutoBlockScheduler.schedule(context, row.toDomain())
        }
        // Past Auto-Block alarms must not fire on a late wakeup.
        for (row in dao.getAll()) {
            if (row.autoBlock && row.startAt <= now) {
                AutoBlockScheduler.cancel(context, row.id)
            }
        }
    }

    private fun PlannerEventEntity.toDomain() = PlannerEvent(
        id = id,
        title = title,
        startAt = startAt,
        endAt = endAt,
        colourKey = colourKey,
        reminderAt = reminderAt,
        autoBlock = autoBlock,
        modeId = modeId,
    )

    private fun PlannerEvent.toEntity() = PlannerEventEntity(
        id = id,
        title = title,
        startAt = startAt,
        endAt = endAt,
        colourKey = colourKey,
        reminderAt = reminderAt,
        autoBlock = autoBlock,
        modeId = modeId,
    )
}
