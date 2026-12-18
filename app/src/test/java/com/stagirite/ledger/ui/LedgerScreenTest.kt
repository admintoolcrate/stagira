package com.stagirite.ledger.ui

import androidx.activity.ComponentActivity
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.SemanticsActions
import com.stagirite.ledger.data.GoalStore
import com.stagirite.ledger.data.Settings
import com.stagirite.ledger.reminders.Reminder
import org.junit.Assert.assertEquals
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.Density
import com.stagirite.ledger.data.SortOrder
import com.stagirite.ledger.data.stats
import com.stagirite.ledger.data.scheduledDaysBetween
import com.stagirite.ledger.data.missedBetween
import com.stagirite.ledger.screenshots.Samples
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w320dp-h760dp-xhdpi")
class LedgerScreenTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val goal = Samples.walk
    private val today = Samples.today
    private val run = "Current run: ${goal.daysKept(today)} days"

    @Test fun listAnnouncesRunAndRecentKeptDaysAtDoubleTextSize() {
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, 2f)) {
                LedgerTheme(false) {
                    GoalListScreen(
                        listOf(goal), today, SnackbarHostState(), Samples.privacy, emptyList(), SortOrder.Added,
                        onSort = {}, onOpen = {}, onAdd = {}, onQuickSlip = { _, _ -> }, onQuickUrge = {},
                        onArchive = { _, _ -> }, onTitleLongPress = {}, onSettings = {}, onWeekly = {},
                        bottomBar = {},
                    )
                }
            }
        }
        // The date was previously hidden at 200% to make room for the header actions.
        // Keep it visible on a second line instead, with both actions still reachable.
        val date = today.format(java.time.format.DateTimeFormatter.ofPattern("EEE d MMM")).lowercase()
        compose.onNodeWithText(date).assertIsDisplayed()
        compose.onNodeWithContentDescription("Settings").assertIsDisplayed()
        compose.onNodeWithContentDescription("Sort").assertIsDisplayed()
        val from = today.minusDays(24)
        val kept = goal.scheduledDaysBetween(from, today) - goal.missedBetween(from, today)
        compose.onNode(hasContentDescription(run, substring = true) and
            hasContentDescription("Last 25 days: $kept kept", substring = true)).assertHasClickAction()
    }

    @Test fun accessibleReplayLeavesDetailCountsIntact() {
        compose.setContent {
            LedgerTheme(false) {
                GoalDetailScreen(goal, goal.title, today, Samples.privacy,
                    onBack = {}, onEdit = {}, onSlip = { error("Unexpected slip") },
                    onRemoveSlip = { error("Unexpected removal") }, onMoveStart = {}, onArchive = {}, onDelete = {})
            }
        }
        compose.onNodeWithContentDescription(run).assertExists()
        compose.onNodeWithText("Hold to replay today’s tally").performSemanticsAction(
            SemanticsActions.OnClick
        )
        compose.onNodeWithText("Last 365 days: ${goal.stats(today).daysKept} kept", substring = true).assertExists()
        compose.onNodeWithContentDescription(run).assertExists()
    }

    @Test fun restDayOpensReadOnlyHistoryEndingOnThatDay() {
        compose.setContent {
            LedgerTheme(true) {
                GoalDetailScreen(goal, goal.title, today, Samples.privacy,
                    onBack = {}, onEdit = {}, onSlip = { error("Unexpected slip") },
                    onRemoveSlip = { error("Unexpected removal") }, onMoveStart = {}, onArchive = {}, onDelete = {})
            }
        }
        val rest = today.minusDays(2)
        compose.onNodeWithContentDescription("${rest.format(mediumDate)}: rest day", substring = true)
            .performScrollTo().performClick()
        val from = rest.minusDays(24)
        val kept = goal.scheduledDaysBetween(from, rest) - goal.missedBetween(from, rest)
        compose.onNodeWithText("Last 25 days: $kept kept", substring = true).assertExists()
        compose.onNodeWithText("Remove").assertDoesNotExist()
    }

    @Test fun replayUsesCurrentVibrationSettingAndPreservesSavedLedger() {
        val context = compose.activity
        val store = GoalStore(context)
        store.add("Read", today.minusDays(12))
        val id = store.goals.single().id
        store.recordSlip(id, today.minusDays(7))
        store.setNote(id, today.minusDays(7), "Away")
        Reminder.setGoal(context, Settings(context), id, 480)
        val saved = GoalStore(context).goals.single()
        val enabled = mutableStateOf(true)
        val pulses = mutableListOf<HapticFeedbackType>()
        val feedback = object : HapticFeedback {
            override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
                pulses.add(hapticFeedbackType)
            }
        }
        compose.setContent {
            CompositionLocalProvider(
                LocalHapticFeedback provides feedback,
                LocalUiPrefs provides UiPrefs(haptics = enabled.value),
            ) {
                LedgerTheme(false) {
                    GoalDetailScreen(saved, saved.title, today, Samples.privacy,
                        onBack = {}, onEdit = {}, onSlip = { store.recordSlip(id, it) },
                        onRemoveSlip = { store.removeSlip(id, it) }, onMoveStart = {}, onArchive = {}, onDelete = {})
                }
            }
        }
        val replay = compose.onNodeWithText("Hold to replay today’s tally").performScrollTo()
        replay.performTouchInput { click() }
        compose.runOnIdle { assertEquals(0, pulses.size) }
        replay.performTouchInput { longClick() }
        compose.runOnIdle {
            assertEquals(listOf(HapticFeedbackType.LongPress), pulses)
            enabled.value = false
        }
        compose.waitForIdle()
        replay.performTouchInput { longClick() }
        replay.performSemanticsAction(SemanticsActions.OnClick)
        compose.runOnIdle { assertEquals(1, pulses.size) }
        compose.onNodeWithContentDescription("Current run: ${saved.daysKept(today)} days").assertExists()
        compose.onNodeWithText("Last 365 days: ${saved.stats(today).daysKept} kept", substring = true).assertExists()
        assertEquals(saved, GoalStore(context).goals.single())
        assertEquals(480, Settings(context).goalReminders[id])
    }
}
