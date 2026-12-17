package com.stagirite.ledger.data

import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The cover on opening is off until the person turns it on (docs/family-look.md). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class CoverDefaultTest {
    @Test fun coverIsOffUntilChosen() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        assertFalse(Settings(context).coverAtStart)
        Settings(context).updateCoverAtStart(true)
        assertTrue(Settings(context).coverAtStart)
    }
}
