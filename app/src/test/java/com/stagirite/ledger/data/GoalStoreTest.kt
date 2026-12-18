package com.stagirite.ledger.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.stagirite.ledger.intake.RecordUrgeActivity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate

/** The ledger on the phone: what is saved survives, and a damaged save never costs the history. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class GoalStoreTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val prefs get() = context.getSharedPreferences("ledger", Context.MODE_PRIVATE)
    private val since = LocalDate.of(2024, 3, 1)

    @Before
    fun empty() {
        prefs.edit().clear().commit()
    }

    @Test
    fun whatIsSavedComesBack() {
        val store = GoalStore(context)
        store.add("No alcohol", since, reason = "Sleep")
        val id = store.goals.single().id
        store.recordSlip(id, since.plusDays(40))
        store.resistUrge(id, since.plusDays(41))
        store.setNote(id, since.plusDays(40), "Wedding")

        val again = GoalStore(context).goals.single()
        assertEquals("No alcohol", again.title)
        assertEquals(listOf(since.plusDays(40)), again.slips)
        assertEquals(mapOf(since.plusDays(40) to "Wedding"), again.notes)
        assertEquals(1, again.urgesOn(since.plusDays(41)))
    }

    @Test
    fun aDamagedSaveFallsBackToTheCopyBeforeAndIsKeptAside() {
        val store = GoalStore(context)
        store.add("Walk", since)
        store.add("Read", since)
        // The newest save is damaged; the one before it held only "Walk".
        prefs.edit().putString("ledger", "{\"goals\":[{\"id\"").commit()

        val recovered = GoalStore(context)
        assertTrue(recovered.recoveredFromDamage)
        assertEquals(listOf("Walk"), recovered.goals.map { it.title })
        val aside = prefs.all.keys.filter { it.startsWith("ledger.damaged.") }
        assertEquals(1, aside.size)
        assertEquals("{\"goals\":[{\"id\"", prefs.getString(aside.single(), null))
    }

    @Test
    fun recoveryWithoutPreviousCopyStillReportsDamage() {
        prefs.edit().putString("ledger", "not a ledger").commit()
        val recovered = GoalStore(context)
        assertTrue(recovered.recoveredFromDamage)
        assertTrue(recovered.goals.isEmpty())
        assertTrue(prefs.all.keys.any { it.startsWith("ledger.damaged.") })
    }

    @Test
    fun aHealthyLedgerDoesNotReportDamage() {
        GoalStore(context).add("Walk", since)
        assertFalse(GoalStore(context).recoveredFromDamage)
    }

    @Test
    fun recoveryRepairsPrimaryWithoutDuplicatingDamagedCopiesOnRestart() {
        val store = GoalStore(context)
        store.add("Walk", since)
        store.add("Read", since)
        val backup = prefs.getString("ledger.previous", null)
        prefs.edit().putString("ledger", "damaged").commit()

        assertTrue(GoalStore(context).recoveredFromDamage)
        assertEquals(backup, prefs.getString("ledger", null))
        val restarted = GoalStore(context)
        assertFalse(restarted.recoveredFromDamage)
        assertEquals(listOf("Walk"), restarted.goals.map { it.title })
        assertEquals(1, prefs.all.keys.count { it.startsWith("ledger.damaged.") })
        restarted.add("Write", since)
        assertEquals(listOf("Walk", "Write"), GoalStore(context).goals.map { it.title })
    }

    @Test
    fun aDeletedGoalIsKeptAsATombstoneForSyncAndCanBeRestored() {
        val store = GoalStore(context)
        store.add("Walk", since)
        val goal = store.goals.single()
        val removed = store.delete(goal.id)!!
        assertTrue(store.goals.isEmpty())
        assertTrue(store.snapshot.single().deleted)
        store.restore(removed)
        assertEquals("Walk", GoalStore(context).goals.single().title)
    }

    @Test
    fun mergingTheSameLedgerAgainChangesNothing() {
        val store = GoalStore(context)
        store.add("Walk", since)
        assertFalse(store.mergeIn(store.snapshot))
        assertFalse(store.mergeIn(LedgerCodec.decode(LedgerCodec.encode(store.snapshot))))
    }

    @Test
    fun externalUrgeResultMatchesPersistedChange() {
        val today = since.plusDays(2)
        storeExternalUrgeScenario(today)
    }

    private fun storeExternalUrgeScenario(today: LocalDate) {
        val store = GoalStore(context)
        store.add("Vice", since, kind = GoalKind.Vice)
        store.add("Virtue", since, kind = GoalKind.Virtue)
        store.add("New", today, kind = GoalKind.Vice)
        val (vice, virtue, recent) = store.goals
        var changes = 0
        store.onChange = { changes++ }
        assertFalse(RecordUrgeActivity.recordIfEligible(store, virtue.id, today, today))
        assertFalse(RecordUrgeActivity.recordIfEligible(store, recent.id, today.minusDays(1), today))
        assertFalse(RecordUrgeActivity.recordIfEligible(store, vice.id, today.minusDays(2), today))
        assertFalse(RecordUrgeActivity.recordIfEligible(store, vice.id, today.plusDays(1), today))
        assertFalse(RecordUrgeActivity.recordIfEligible(store, "missing", today, today))
        assertEquals(0, changes)
        assertTrue(RecordUrgeActivity.recordIfEligible(store, vice.id, today.minusDays(1), today))
        assertTrue(RecordUrgeActivity.recordIfEligible(store, vice.id, today.minusDays(1), today))
        assertEquals(2, changes)
        assertEquals(2, GoalStore(context).find(vice.id)!!.urgesOn(today.minusDays(1)))
        store.setArchived(vice.id, true)
        assertFalse(RecordUrgeActivity.recordIfEligible(store, vice.id, today, today))
        store.delete(recent.id)
        assertFalse(RecordUrgeActivity.recordIfEligible(store, recent.id, today, today))
        assertEquals(4, changes)
        assertEquals(0, GoalStore(context).find(virtue.id)!!.urgesOn(today))
    }

    @Test
    fun yearsOfHistoryRoundTrip() {
        val store = GoalStore(context)
        store.add("No sugar", LocalDate.of(2020, 1, 1))
        val id = store.goals.single().id
        // A slip roughly every three weeks for five years, and urges most days.
        var day = LocalDate.of(2020, 1, 20)
        while (day.isBefore(LocalDate.of(2025, 1, 1))) {
            store.recordSlip(id, day)
            day = day.plusDays(23)
        }
        repeat(600) { store.resistUrge(id, LocalDate.of(2020, 2, 1).plusDays(it * 3L)) }
        val before = store.snapshot
        assertEquals(before, GoalStore(context).snapshot)
    }
}
