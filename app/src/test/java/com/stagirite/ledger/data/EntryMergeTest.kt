package com.stagirite.ledger.data

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/** Two phones change the same goal before they sync: both changes survive. */
class EntryMergeTest {
    private val since = LocalDate.of(2026, 1, 1)
    private val day = since.plusDays(10)

    /** The goal as both phones had it after their last sync. */
    private val shared = Goal("g", "Walk", since, createdAt = 1, updatedAt = 1).edit("Walk", since, "", 2)

    private fun both(a: Goal, b: Goal): Goal {
        val ab = mergeGoals(listOf(a), listOf(b)).single()
        assertEquals("merging is order-free", ab, mergeGoals(listOf(b), listOf(a)).single())
        assertEquals("merging again changes nothing", ab, mergeGoal(ab, a))
        assertEquals("merging again changes nothing", ab, mergeGoal(ab, b))
        return ab
    }

    @Test
    fun aSlipOnOnePhoneAndAnUrgeOnTheOther() {
        val m = both(shared.recordSlip(day, 10), shared.resistUrge(day.plusDays(1), 11))
        assertEquals(listOf(day), m.slips)
        assertEquals(1, m.urgesOn(day.plusDays(1)))
    }

    @Test
    fun aRenameOnOnePhoneAndASlipOnTheOther() {
        val m = both(shared.edit("Walk daily", since, "Health", 10), shared.recordSlip(day, 11))
        assertEquals("Walk daily", m.title)
        assertEquals("Health", m.reason)
        assertEquals(listOf(day), m.slips)
    }

    @Test
    fun aSlipTakenBackLaterStaysTakenBack() {
        val logged = shared.recordSlip(day, 10)
        val takenBack = logged.removeSlip(day, 20)
        // The other phone had the slip and then logged an urge on another day.
        val other = logged.resistUrge(day.plusDays(2), 15)
        val m = both(takenBack, other)
        assertTrue(m.slips.isEmpty())
        assertEquals(1, m.urgesOn(day.plusDays(2)))
    }

    @Test
    fun theLaterNoteWins() {
        val logged = shared.recordSlip(day, 10)
        val m = both(logged.withNote(day, "Party", 20), logged.withNote(day, "Late party", 30))
        assertEquals("Late party", m.notes[day])
    }

    @Test
    fun slipsOnDifferentDaysFromBothPhones() {
        val m = both(shared.recordSlip(day, 10), shared.recordSlip(day.plusDays(5), 11))
        assertEquals(listOf(day, day.plusDays(5)), m.slips)
        assertEquals(day.plusDays(5), m.currentStart)
    }

    @Test
    fun movingTheRunsStartMergesAsTwoEntries() {
        val logged = shared.recordSlip(day, 10)
        val moved = logged.moveCurrentStart(day.minusDays(3), 20)
        val m = both(moved, logged.resistUrge(day, 15))
        assertEquals(listOf(day.minusDays(3)), m.slips)
        assertEquals(1, m.urgesOn(day))
    }

    @Test
    fun anArchiveOnOnePhoneAndAnUrgeOnTheOther() {
        val archived = shared.copy(archived = true).detailsChanged(10)
        val m = both(archived, shared.resistUrge(day, 11))
        assertTrue(m.archived)
        assertEquals(1, m.urgesOn(day))
    }

    @Test
    fun aDeletionStillBeatsOlderChanges() {
        val m = mergeGoals(listOf(shared.recordSlip(day, 10)), listOf(shared.tombstone(20))).single()
        assertTrue(m.deleted)
        val revived = mergeGoals(listOf(shared.tombstone(20)), listOf(shared.recordSlip(day, 30))).single()
        assertFalse(revived.deleted)
    }

    @Test
    fun aCopyFromAnOlderVersionCountsAsChangedWhenItWasLastSaved() {
        // An older version saves without stamps: its whole goal counts as changed at "updated".
        val older = JSONObject(LedgerCodec.encode(listOf(shared.edit("Walk far", since, "", 20))))
        older.getJSONArray("goals").getJSONObject(0).apply { remove("stamps"); remove("stampBase") }
        val fromOlder = LedgerCodec.decode(older.toString()).single()
        assertEquals(20, fromOlder.stampBase)

        // This phone logged a slip after that save, and renamed the goal before it.
        val here = shared.edit("Walk on", since, "", 15).recordSlip(day, 25)
        val m = both(here, fromOlder)
        assertEquals("Walk far", m.title)
        assertEquals(listOf(day), m.slips)

        // A slip the older copy had at that save beats a removal here made before it.
        val olderWithSlip = LedgerCodec.decode(
            JSONObject(LedgerCodec.encode(listOf(shared.recordSlip(day, 40)))).apply {
                getJSONArray("goals").getJSONObject(0).apply { remove("stamps"); remove("stampBase") }
            }.toString(),
        ).single()
        val removedHere = shared.recordSlip(day, 10).removeSlip(day, 30)
        assertEquals(listOf(day), both(removedHere, olderWithSlip).slips)
    }

    @Test
    fun stampsSurviveTheLedgerFormat() {
        val g = shared.recordSlip(day, 10).withNote(day, "x", 11).resistUrge(day, 12)
        assertEquals(listOf(g), LedgerCodec.decode(LedgerCodec.encode(listOf(g))))
    }
}
