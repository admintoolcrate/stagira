package com.stagirite.ledger.intake

import android.view.WindowManager
import androidx.test.core.app.ApplicationProvider
import com.stagirite.ledger.LedgerApplication
import com.stagirite.ledger.data.LockDelay
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** A sibling app's task must not keep an old unlock or expose goal names in screenshots. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ExternalGoalActivityTest {
    private val app = ApplicationProvider.getApplicationContext<LedgerApplication>()

    @Test fun returningToPickerChecksImmediateLockAndSecureWindow() {
        app.settings.updateAppLock(true)
        app.settings.updateLockDelay(LockDelay.Immediately)
        app.lock.unlock()
        val controller = Robolectric.buildActivity(PickGoalActivity::class.java).setup()
        try {
            assertFalse(app.lock.locked)
            assertTrue(controller.get().window.attributes.flags and WindowManager.LayoutParams.FLAG_SECURE != 0)
            controller.pause().stop()
            controller.restart().start().resume()
            assertTrue(app.lock.locked)
        } finally {
            controller.pause().stop().destroy()
        }
    }

    @Test fun urgePickerHonoursRecentsPrivacyWithoutAppLock() {
        app.settings.updateAppLock(false)
        app.settings.updateHideInRecents(true)
        val controller = Robolectric.buildActivity(RecordUrgeActivity::class.java).setup()
        try {
            assertTrue(controller.get().window.attributes.flags and WindowManager.LayoutParams.FLAG_SECURE != 0)
            controller.pause().stop()
            app.settings.updateHideInRecents(false)
            controller.restart().start().resume()
            assertFalse(controller.get().window.attributes.flags and WindowManager.LayoutParams.FLAG_SECURE != 0)
        } finally {
            controller.pause().stop().destroy()
        }
    }
}
