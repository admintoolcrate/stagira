package com.stagirite.ledger.intake

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.stagirite.ledger.LedgerApplication
import com.stagirite.ledger.backup.AutoBackup
import com.stagirite.ledger.data.Goal
import com.stagirite.ledger.data.GoalStore
import com.stagirite.ledger.data.GoalKind
import com.stagirite.ledger.data.ThemeMode
import com.stagirite.ledger.ui.LedgerTheme
import com.stagirite.ledger.ui.Tone
import com.stagirite.ledger.ui.mediumDate
import kotlin.concurrent.thread
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * Lets Kairos (or another app on this phone) ask Stagira to record "an urge
 * resisted", with no server in between.
 *
 * Nothing is ever written silently: the person sees the request, picks which goal
 * it belongs to, and confirms. Stagira's own app lock is respected, private goals
 * show only their cover names, and nothing about the ledger is returned to the caller
 * beyond RESULT_OK or RESULT_CANCELED.
 *
 * Contract:
 *   action  cc.toolcrate.stagira.action.RECORD_URGE
 *   extras  "source" (String, e.g. "kairos"), "at" (Long epoch millis, optional)
 * Only today or yesterday can be recorded; anything else is treated as today.
 */
class RecordUrgeActivity : ExternalGoalActivity() {
    private var requestExpired by mutableStateOf(false)
    private lateinit var requestedDay: LocalDate

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as LedgerApplication
        if (!app.ready) { setResult(Activity.RESULT_CANCELED); finish(); return }
        setResult(Activity.RESULT_CANCELED)

        requestedDay = savedInstanceState?.takeIf { it.containsKey(STATE_DAY) }
            ?.getLong(STATE_DAY)?.let(LocalDate::ofEpochDay)
            ?: dayFor(intent.getLongExtra(EXTRA_AT, -1L))
        val day = requestedDay
        requestExpired = !isRecentDay(day, LocalDate.now())
        val last = getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_LAST, null)

        setContent {
            val settings = app.settings
            val dark = when (settings.theme) {
                ThemeMode.System -> isSystemInDarkTheme()
                ThemeMode.Light -> false
                ThemeMode.Dark -> true
            }
            enableEdgeToEdge(
                statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { dark },
                navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { dark },
            )
            LedgerTheme(dark, Tone.of(settings.palette)) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    Column(
                        Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Spacer(Modifier.height(24.dp))
                        Text("Record an urge resisted?", style = MaterialTheme.typography.headlineMedium)
                        val whenText = day.format(mediumDate)
                        Text(
                            "Another app asks to note an urge you rode out on $whenText. Choose the goal it belongs to, or leave it.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (!accessAllowed) {
                            Text("Stagira is locked.", style = MaterialTheme.typography.bodyLarge)
                            OutlinedButton({ requestUnlock() },
                                Modifier.fillMaxWidth().heightIn(min = 56.dp)) { Text("Unlock") }
                        } else if (requestExpired) {
                            Text("This request is no longer for today or yesterday. Open Stagira to log an urge.", style = MaterialTheme.typography.bodyLarge)
                        } else {
                            val goals = eligibleGoals(app.store.goals, last, day)
                            if (goals.isEmpty()) {
                                Text("No active vice goal can be logged for this day.", style = MaterialTheme.typography.bodyLarge)
                            }
                            goals.forEach { g ->
                                OutlinedButton(shape = MaterialTheme.shapes.medium, 
                                    onClick = { record(app, g, day) },
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                                ) {
                                    Text(
                                        listOf(g.icon, g.title).filter { it.isNotBlank() }.joinToString(" "),
                                        style = MaterialTheme.typography.titleMedium,
                                    )
                                }
                            }
                        }
                        TextButton({ finish() }, Modifier.heightIn(min = 48.dp)) { Text("Not now") }
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        if (::requestedDay.isInitialized) requestExpired = !isRecentDay(requestedDay, LocalDate.now())
    }

    override fun onSaveInstanceState(outState: Bundle) {
        if (::requestedDay.isInitialized) outState.putLong(STATE_DAY, requestedDay.toEpochDay())
        super.onSaveInstanceState(outState)
    }

    private fun record(app: LedgerApplication, goal: Goal, day: LocalDate) {
        if (!accessAllowed) return
        val today = LocalDate.now()
        if (!isRecentDay(day, today)) {
            requestExpired = true
            return
        }
        if (!recordIfEligible(app.store, goal.id, day, today)) return
        getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_LAST, goal.id).apply()
        setResult(Activity.RESULT_OK)
        // Unlike the main ledger, this flow can finish without MainActivity ever opening.
        thread(name = "backup") { AutoBackup.runIfNeeded(applicationContext, app.store, app.settings) }
        finish()
    }

    companion object {
        const val ACTION = "cc.toolcrate.stagira.action.RECORD_URGE"
        const val EXTRA_SOURCE = "source"
        const val EXTRA_AT = "at"
        private const val PREFS = "intake"
        private const val KEY_LAST = "lastUrgeGoal"
        private const val STATE_DAY = "requestedDay"

        /** Today or yesterday only; anything else (future, older, missing) becomes today. */
        fun dayFor(atMillis: Long, today: LocalDate = LocalDate.now(), zone: ZoneId = ZoneId.systemDefault()): LocalDate {
            if (atMillis <= 0) return today
            val d = Instant.ofEpochMilli(atMillis).atZone(zone).toLocalDate()
            return if (isRecentDay(d, today)) d else today
        }

        fun isRecentDay(day: LocalDate, today: LocalDate): Boolean = day == today || day == today.minusDays(1)

        /** Legacy untyped goals still accept urges, just as on the main ledger. */
        private fun eligible(goal: Goal, day: LocalDate): Boolean =
            !goal.archived && !goal.deleted && goal.kind != GoalKind.Virtue && !day.isBefore(goal.since)

        /** Only active goals that can record this day; keep the last valid choice first. */
        fun eligibleGoals(goals: List<Goal>, lastId: String?, day: LocalDate): List<Goal> =
            goals.filter { eligible(it, day) }.sortedWith(compareBy({ it.id != lastId }, { it.kind != GoalKind.Vice }))

        /** Revalidate at the tap, not just when the request was opened (sync can edit the goal). */
        fun recordIfEligible(store: GoalStore, id: String, day: LocalDate, today: LocalDate = LocalDate.now()): Boolean {
            if (!isRecentDay(day, today)) return false
            val goal = store.find(id)?.takeIf { eligible(it, day) } ?: return false
            store.resistUrge(id, day)
            return store.find(id)?.urgesOn(day) == goal.urgesOn(day) + 1
        }
    }
}
