package com.stagirite.ledger.ui

import androidx.activity.ComponentActivity
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.CompositionLocalProvider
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
            androidx.compose.ui.semantics.SemanticsActions.OnClick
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
}
