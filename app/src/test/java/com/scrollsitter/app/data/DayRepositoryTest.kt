package com.scrollsitter.app.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.scrollsitter.app.detect.ShortsChange.NEW_SHORT
import com.scrollsitter.app.detect.ShortsChange.NONE
import com.scrollsitter.app.detect.ShortsChange.RETURNED
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

@RunWith(RobolectricTestRunner::class)
class DayRepositoryTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val database = Room.inMemoryDatabaseBuilder(context, DayDatabase::class.java).build()
    private val settings = SettingsStore(context)
    private var now = ZonedDateTime.of(2026, 3, 1, 23, 59, 0, 0, ZoneId.of("Asia/Kolkata"))
    private var repository = newRepository()

    private fun newRepository() = DayRepository(database.days(), settings) { now }
    private suspend fun shortsByDate() =
        database.days().observeAll().first().associate { LocalDate.ofEpochDay(it.epochDay) to it.shorts }

    // DataStore outlives each test.
    @Before fun resetLimit() = runBlocking { settings.setDailyLimit(DEFAULT_LIMIT) }

    @After fun close() = database.close()

    @Test fun `counting starts again after local midnight and keeps yesterday`() = runBlocking {
        repeat(3) { repository.onShortsChange(NEW_SHORT) }
        now = now.plusMinutes(2)
        repository.onShortsChange(NEW_SHORT)
        assertEquals(mapOf(LocalDate.of(2026, 3, 1) to 3, LocalDate.of(2026, 3, 2) to 1), shortsByDate())
    }

    @Test fun `the date shown moves on at midnight`() {
        now = now.plusMinutes(2)
        repository.refreshDate()
        assertEquals(LocalDate.of(2026, 3, 2), repository.today.value)
    }

    @Test fun `a restart keeps today's count`() = runBlocking {
        repository.onShortsChange(NEW_SHORT)
        repository = newRepository()
        repository.onShortsChange(NEW_SHORT)
        assertEquals(mapOf(LocalDate.of(2026, 3, 1) to 2), shortsByDate())
    }

    @Test fun `flying west across midnight carries on with the earlier date`() = runBlocking {
        repository.onShortsChange(NEW_SHORT)
        now = now.plusMinutes(2)
        repository.onShortsChange(NEW_SHORT)
        now = now.withZoneSameInstant(ZoneId.of("Europe/London"))
        repository.onShortsChange(NEW_SHORT)
        assertEquals(mapOf(LocalDate.of(2026, 3, 1) to 2, LocalDate.of(2026, 3, 2) to 1), shortsByDate())
    }

    @Test fun `pauses at the limit without counting the stopped Short`() = runBlocking {
        repository.setDailyLimit(2)
        repeat(2) { assertFalse(repository.onShortsChange(NEW_SHORT)) }
        assertFalse(repository.onShortsChange(NONE))
        assertTrue(repository.onShortsChange(NEW_SHORT))
        assertTrue(repository.onShortsChange(RETURNED))
        assertEquals(listOf(2), shortsByDate().values.toList())
    }

    @Test fun `extra time allows Shorts again, twice`() = runBlocking {
        repository.setDailyLimit(1)
        repository.onShortsChange(NEW_SHORT)
        repeat(2) {
            assertTrue(repository.useExtraTime())
            assertFalse(repository.onShortsChange(NEW_SHORT))
            now = now.minusMinutes(10)
        }
        assertFalse(repository.useExtraTime())
        assertTrue(repository.onShortsChange(NEW_SHORT))
    }

    @Test fun `a changed limit applies today`() = runBlocking {
        repository.setDailyLimit(1)
        repository.onShortsChange(NEW_SHORT)
        repository.setDailyLimit(2)
        assertFalse(repository.onShortsChange(NEW_SHORT))
        assertTrue(repository.onShortsChange(NEW_SHORT))
    }
}
