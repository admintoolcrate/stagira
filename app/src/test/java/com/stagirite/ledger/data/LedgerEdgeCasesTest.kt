package com.stagirite.ledger.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek.FRIDAY
import java.time.DayOfWeek.MONDAY
import java.time.DayOfWeek.WEDNESDAY
import java.time.LocalDate

/** Edge cases: a schedule changed after slips, and export, import and sync merges. */
class LedgerEdgeCasesTest {
    // 5 January 2026 is a Monday.
    private val monday = LocalDate.of(2026, 1, 5)

    /** Every day for a week with a slip on the Tuesday, then the schedule changes to Mon/Wed/Fri. */
    private fun scheduleChangedAfterSlip(): Goal =
        Goal("g", "Exercise", monday, createdAt = 1, updatedAt = 1)
            .recordSlip(monday.plusDays(1), 2)
            .edit("Exercise", monday, "", 3, schedule = setOf(MONDAY, WEDNESDAY, FRIDAY))

    @Test
    fun aSlipOnWhatIsNowARestDayStillShowsButIsntTakenOffDaysKept() {
        val g = scheduleChangedAfterSlip()
        val tuesday = monday.plusDays(1)
        assertEquals(listOf(tuesday), g.slips)
        assertEquals(DayState.Slip, g.dayState(tuesday, monday.plusDays(6)))
        val s = g.stats(monday.plusDays(6))
        // Mon, Wed, Fri due; none of them missed.
        assertEquals(3, s.daysTracked)
        assertEquals(3, s.daysKept)
        assertEquals(1.0, s.keptRate, 0.0)
    }

    @Test
    fun keptCountsNeverGoNegativeAfterAScheduleChange() {
        val g = scheduleChangedAfterSlip()
        val sunday = monday.plusDays(6)
        val week = weekReview(listOf(g), sunday).goals.single()
        assertEquals(3, week.due)
        assertEquals(3, week.kept)
        assertEquals(1, week.slips)
        g.progress(sunday).months.forEach { assertTrue(it.kept in 0..it.tracked) }
        yearReview(listOf(g), 2026, sunday)!!.lines.forEach { assertTrue(it.daysKept >= 0) }
    }

    @Test
    fun theLedgerSurvivesARoundTripWithEveryField() {
        val g = Goal(
            id = "a", title = "No sugar “after” dinner", since = monday,
            slips = listOf(monday.plusDays(3), monday.plusDays(9)),
            reason = "Sleep better", icon = "🍬", kind = GoalKind.Vice, target = 90,
            notes = mapOf(monday.plusDays(3) to "Birthday cake"),
            urges = mapOf(monday.plusDays(1) to 2), schedule = setOf(MONDAY, FRIDAY),
            createdAt = 10, updatedAt = 20,
        )
        val archived = Goal("b", "Cover name", monday, sealed = "c2VhbGVk", archived = true, createdAt = 11, updatedAt = 21)
        val gone = Goal("c", "", monday, deleted = true, createdAt = 12, updatedAt = 22)
        val goals = listOf(g, archived, gone)
        assertEquals(goals, LedgerCodec.decode(LedgerCodec.encode(goals)))
    }

    @Test
    fun decodingTidiesWhatItReads() {
        val since = monday.toEpochDay()
        val text = """{"version":2,"goals":[{"id":"x","title":"T","since":$since,
            "slips":[${since + 5},${since - 3},${since + 5},${since + 2}],
            "schedule":[1,9,0,5],"urges":{"$since":0,"${since + 1}":3,"oops":4},"target":-5}]}"""
        val g = LedgerCodec.decode(text).single()
        assertEquals(listOf(monday.plusDays(2), monday.plusDays(5)), g.slips)
        assertEquals(setOf(MONDAY, FRIDAY), g.schedule)
        assertEquals(mapOf(monday.plusDays(1) to 3), g.urges)
        assertEquals(null, g.target)
    }

    @Test
    fun versionOneExportsStillImport() {
        val start = monday.toEpochDay()
        // Two finished runs, the second ending on day 10; the current run began then.
        val text = """{"goals":[{"id":"old","title":"T","start":${start + 10},
            "history":[[$start,${start + 4}],[${start + 4},${start + 10}]]}]}"""
        val g = LedgerCodec.decode(text).single()
        assertEquals(monday, g.since)
        assertEquals(listOf(monday.plusDays(4), monday.plusDays(10)), g.slips)
    }

    @Test
    fun importingAnOlderExportNeverUndoesNewerWork() {
        val exported = Goal("g", "Walk", monday, createdAt = 1, updatedAt = 5)
        val now = exported.recordSlip(monday.plusDays(2), 9)
        val merged = mergeGoals(listOf(now), LedgerCodec.decode(LedgerCodec.encode(listOf(exported))))
        assertEquals(listOf(now), merged)
    }

    @Test
    fun aGoalDeletedAfterTheExportStaysDeletedWhenItsImported() {
        val exported = Goal("g", "Walk", monday, createdAt = 1, updatedAt = 5)
        val deleted = exported.tombstone(9)
        assertEquals(listOf(deleted), mergeGoals(listOf(deleted), listOf(exported)))
    }

    @Test
    fun onATieADeletionWinsWhicheverSideItIsOn() {
        val kept = Goal("g", "Walk", monday, createdAt = 1, updatedAt = 5)
        val deleted = kept.tombstone(5)
        assertEquals(listOf(deleted), mergeGoals(listOf(kept), listOf(deleted)))
        assertEquals(listOf(deleted), mergeGoals(listOf(deleted), listOf(kept)))
    }

    @Test
    fun mergingIsOrderFreeAndRepeatable() {
        val a = listOf(
            Goal("1", "One", monday, createdAt = 1, updatedAt = 4),
            Goal("2", "Two", monday, createdAt = 2, updatedAt = 2),
        )
        val b = listOf(
            Goal("2", "Two, renamed", monday, createdAt = 2, updatedAt = 6),
            Goal("3", "Three", monday, createdAt = 3, updatedAt = 3),
        )
        val ab = mergeGoals(a, b)
        assertEquals(ab, mergeGoals(b, a))
        assertEquals(ab, mergeGoals(ab, b))
        assertEquals(listOf("One", "Two, renamed", "Three"), ab.map { it.title })
    }
}
