package com.stagirite.ledger.screenshots

import androidx.activity.ComponentActivity
import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.stagirite.ledger.data.SortOrder
import com.stagirite.ledger.ui.GoalListScreen
import com.stagirite.ledger.ui.LedgerTheme
import com.stagirite.ledger.ui.Tone
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h640dp-xxhdpi")
class QuickLogAccessTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun quickLogOpensWithoutAHoldGesture() {
        compose.setContent {
            LedgerTheme(false, Tone.Mono) {
                GoalListScreen(
                    listOf(Samples.drink), Samples.today, SnackbarHostState(), Samples.privacy,
                    emptyList(), SortOrder.Added,
                    onSort = {}, onOpen = {}, onAdd = {}, onQuickSlip = { _, _ -> },
                    onQuickUrge = {}, onArchive = { _, _ -> }, onTitleLongPress = {},
                    onSettings = {}, onWeekly = {},
                )
            }
        }
        compose.onNodeWithText("Quick log").performClick()
        compose.onNodeWithText("Weekly review").assertExists()
    }
}
