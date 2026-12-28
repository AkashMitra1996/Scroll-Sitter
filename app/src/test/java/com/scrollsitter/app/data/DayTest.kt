package com.scrollsitter.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class DayTest {
    private val today = LocalDate.of(2026, 3, 1)
    private val now = 1_000_000_000L
    private fun day(daysAgo: Long, shorts: Int, limit: Int = 50) =
        Day(today.minusDays(daysAgo).toEpochDay(), shorts, limit)

    @Test fun `the whole limit can be watched before the pause`() {
        assertFalse(day(0, 49).mustPause(now))
        assertTrue(day(0, 50).mustPause(now))
    }

    @Test fun `extra time lifts the pause for five minutes`() {
        val extended = day(0, 50).withExtraTime(now)!!
        assertFalse(extended.mustPause(now))
        assertFalse(extended.mustPause(now + EXTRA_TIME_MILLIS - 1))
        assertTrue(extended.mustPause(now + EXTRA_TIME_MILLIS))
    }

    @Test fun `turning the clock back does not stretch extra time`() =
        assertTrue(day(0, 50).withExtraTime(now)!!.mustPause(now - 3_600_000))

    @Test fun `extra time is offered twice a day`() {
        val twice = day(0, 50).withExtraTime(now)!!.withExtraTime(now)!!
        assertNull(twice.withExtraTime(now))
    }

    @Test fun `streak counts days within the limit, including today`() =
        assertEquals(3, streak(listOf(day(0, 5), day(1, 50), day(2, 0)), today))

    @Test fun `going over the limit ends the streak`() {
        assertEquals(0, streak(listOf(day(0, 51), day(1, 5)), today))
        assertEquals(1, streak(listOf(day(0, 5), day(1, 51), day(2, 5)), today))
    }

    @Test fun `each day is judged by the limit it had`() =
        assertEquals(2, streak(listOf(day(0, 5, limit = 10), day(1, 40, limit = 50)), today))

    @Test fun `days when counting was off neither add to nor end a streak`() =
        assertEquals(2, streak(listOf(day(0, 5), day(4, 5)), today))

    @Test fun `streak ignores order and days in the future`() =
        assertEquals(1, streak(listOf(day(1, 60), day(0, 5), day(-1, 5)), today))

    @Test fun `the chart always has seven days ending today`() {
        val week = lastSevenDays(listOf(day(0, 3), day(6, 9), day(7, 100)), today)
        assertEquals(LocalDate.of(2026, 2, 23), week.first().first)
        assertEquals(today, week.last().first)
        assertEquals(listOf(9, null, null, null, null, null, 3), week.map { it.second?.shorts })
    }

    @Test fun `mood follows how much of the limit is used`() {
        assertEquals(Mood.COSY, mood(24, 50))
        assertEquals(Mood.CURIOUS, mood(25, 50))
        assertEquals(Mood.DROWSY, mood(40, 50))
        assertEquals(Mood.ASLEEP, mood(50, 50))
    }
}
