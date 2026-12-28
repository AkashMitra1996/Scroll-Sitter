package com.scrollsitter.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

const val EXTRA_TIMES_PER_DAY = 2
const val EXTRA_TIME_MILLIS = 5 * 60_000L

/** One local calendar day. A day without a row is one when counting was off. */
@Entity(tableName = "days")
data class Day(
    @PrimaryKey val epochDay: Long,
    val shorts: Int = 0,
    val dailyLimit: Int,
    val extraTimesUsed: Int = 0,
    val extraTimeEndsAt: Long = 0,
)

enum class Mood { COSY, CURIOUS, DROWSY, ASLEEP }

fun Day.mustPause(nowMillis: Long): Boolean {
    // Bounded on both sides so that turning the clock back can't stretch it.
    val extraTimeActive = nowMillis in (extraTimeEndsAt - EXTRA_TIME_MILLIS) until extraTimeEndsAt
    return shorts >= dailyLimit && !extraTimeActive
}

/** Null when today's extra time is used up. */
fun Day.withExtraTime(nowMillis: Long): Day? =
    if (extraTimesUsed >= EXTRA_TIMES_PER_DAY) null
    else copy(extraTimesUsed = extraTimesUsed + 1, extraTimeEndsAt = nowMillis + EXTRA_TIME_MILLIS)

fun streak(days: List<Day>, today: LocalDate): Int =
    days.filter { it.epochDay <= today.toEpochDay() }
        .sortedByDescending { it.epochDay }
        .takeWhile { it.shorts <= it.dailyLimit }
        .size

fun lastSevenDays(days: List<Day>, today: LocalDate): List<Pair<LocalDate, Day?>> {
    val byDate = days.associateBy { it.epochDay }
    return (6L downTo 0L).map { today.minusDays(it) }.map { it to byDate[it.toEpochDay()] }
}

fun mood(shorts: Int, limit: Int): Mood = when {
    shorts >= limit -> Mood.ASLEEP
    shorts * 5 >= limit * 4 -> Mood.DROWSY
    shorts * 2 >= limit -> Mood.CURIOUS
    else -> Mood.COSY
}
