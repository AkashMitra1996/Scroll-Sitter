package com.scrollsitter.app.data

import com.scrollsitter.app.detect.ShortsChange
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDate
import java.time.ZonedDateTime

/**
 * Days are keyed by local date, so midnight, reboots and time zone changes need no reset step:
 * the first write on a new date simply starts a new row.
 */
class DayRepository(
    private val dao: DayDao,
    private val settings: SettingsStore,
    private val now: () -> ZonedDateTime = ZonedDateTime::now,
) {
    private val mutex = Mutex()
    private val currentDate = MutableStateFlow(now().toLocalDate())

    val today: StateFlow<LocalDate> = currentDate
    val days: Flow<List<Day>> = dao.observeAll()

    fun refreshDate() {
        currentDate.value = now().toLocalDate()
    }

    /** Records that counting is on today, even if no Shorts are watched. */
    suspend fun ensureToday() = mutex.withLock { dao.save(loadToday()) }

    /** Returns true when Shorts must pause instead of continuing. */
    suspend fun onShortsChange(change: ShortsChange): Boolean = mutex.withLock {
        if (change == ShortsChange.NONE) return@withLock false
        val day = loadToday()
        if (day.mustPause(nowMillis())) return@withLock true
        if (change == ShortsChange.NEW_SHORT) dao.save(day.copy(shorts = day.shorts + 1))
        false
    }

    /** Returns false when today's extra time is used up. */
    suspend fun useExtraTime(): Boolean = mutex.withLock {
        val extended = loadToday().withExtraTime(nowMillis()) ?: return@withLock false
        dao.save(extended)
        true
    }

    suspend fun setDailyLimit(limit: Int) = mutex.withLock {
        settings.setDailyLimit(limit)
        dao.get(now().toLocalDate().toEpochDay())?.let { dao.save(it.copy(dailyLimit = limit)) }
        Unit
    }

    private fun nowMillis() = now().toInstant().toEpochMilli()

    private suspend fun loadToday(): Day {
        refreshDate()
        val epochDay = currentDate.value.toEpochDay()
        return dao.get(epochDay) ?: Day(epochDay, dailyLimit = settings.settings.first().dailyLimit)
    }
}
