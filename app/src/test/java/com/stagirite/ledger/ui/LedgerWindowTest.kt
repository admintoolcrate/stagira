package com.stagirite.ledger.ui

import com.stagirite.ledger.data.*
import java.time.DayOfWeek
import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class LedgerWindowTest {
    private val today = LocalDate.of(2028, 2, 29)

    @Test fun rollingHistoryMatchesScheduledTotalsAndElapsedRun() {
        for (age in listOf(0L, 4L, 24L, 25L, 364L, 365L, 1600L)) {
            val since = today.minusDays(age)
            val goal = Goal("g", "Walk", since, kind = GoalKind.Virtue,
                schedule = setOf(DayOfWeek.MONDAY, DayOfWeek.TUESDAY),
                slips = listOf(400L, 25L, 24L, 2L, 1L).filter { it <= age }.map { today.minusDays(it) })
            for (length in listOf(25, 365)) {
                val window = LedgerWindow(goal, today, today, length)
                val from = maxOf(since, today.minusDays(length - 1L))
                assertEquals(goal.daysKept(today), window.run)
                assertEquals(goal.scheduledDaysBetween(from, today) - goal.missedBetween(from, today), window.kept.toLong())
                assertEquals(goal.slips.count { it >= from }, window.slips)
                if (age >= 2) assertEquals(DayState.Slip, window.dates[length - 3])
            }
        }
    }

    @Test fun dayDetailEndsOnSelectedDateAndKeepsEarlierRuns() {
        val goal = Goal("g", "Walk", today.minusDays(6), slips = listOf(today))
        val earlier = LedgerWindow(goal, today.minusDays(1), today, 25)
        assertEquals(6, earlier.kept)
        assertTrue(earlier.crossesToday)
        val now = LedgerWindow(goal, today, today, 365)
        assertFalse(now.crossesToday)
        assertEquals(0L, now.run)
        assertEquals(goal.stats(today).daysKept, now.kept.toLong())
        assertEquals(DayState.Slip, now.dates.last())
    }
}
