package com.stagirite.ledger.intake

import com.stagirite.ledger.data.Goal
import com.stagirite.ledger.data.GoalKind
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneOffset

class RecordUrgeTest {
    private val today = LocalDate.of(2026, 11, 19)
    private fun at(d: LocalDate) = d.atTime(12, 0).toInstant(ZoneOffset.UTC).toEpochMilli()

    @Test fun `today and yesterday are kept`() {
        assertEquals(today, RecordUrgeActivity.dayFor(at(today), today, ZoneOffset.UTC))
        assertEquals(today.minusDays(1), RecordUrgeActivity.dayFor(at(today.minusDays(1)), today, ZoneOffset.UTC))
    }

    @Test fun `older, future or missing times become today`() {
        assertEquals(today, RecordUrgeActivity.dayFor(at(today.minusDays(5)), today, ZoneOffset.UTC))
        assertEquals(today, RecordUrgeActivity.dayFor(at(today.plusDays(1)), today, ZoneOffset.UTC))
        assertEquals(today, RecordUrgeActivity.dayFor(-1, today, ZoneOffset.UTC))
    }

    @Test fun `only active vices and legacy untyped goals eligible on the requested day`() {
        val since = LocalDate.of(2026, 1, 1)
        val virtue = Goal("a", "Read", since, kind = GoalKind.Virtue)
        val vice = Goal("b", "No alcohol", since, kind = GoalKind.Vice)
        val plain = Goal("c", "Walk", since)
        val recent = vice.copy(id = "d", since = today)
        val archived = vice.copy(id = "e", archived = true)
        val deleted = vice.copy(id = "f", deleted = true)
        val goals = listOf(virtue, vice, plain, recent, archived, deleted)
        assertEquals(listOf("b", "c"), RecordUrgeActivity.eligibleGoals(goals, "a", today.minusDays(1)).map { it.id })
        assertEquals(listOf("c", "b"), RecordUrgeActivity.eligibleGoals(goals, "c", today.minusDays(1)).map { it.id })
        assertEquals(listOf("d", "b", "c"), RecordUrgeActivity.eligibleGoals(goals, "d", today).map { it.id })
    }
}
