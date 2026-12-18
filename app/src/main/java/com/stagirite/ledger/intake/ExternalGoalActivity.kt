package com.stagirite.ledger.intake

import android.os.Bundle
import android.view.WindowManager
import androidx.fragment.app.FragmentActivity
import com.stagirite.ledger.LedgerApplication

/** External goal screens share the ledger's lock and window privacy settings. */
abstract class ExternalGoalActivity : FragmentActivity() {
    protected val ledgerApp get() = application as LedgerApplication
    protected val accessAllowed: Boolean
        get() = !ledgerApp.settings.appLock || !ledgerApp.lock.locked

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (ledgerApp.ready) applyPrivacy()
    }

    override fun onStart() {
        super.onStart()
        if (!ledgerApp.ready || isFinishing) return
        applyPrivacy()
        // Check the time spent outside Stagira before exposing any goal names.
        ledgerApp.lock.onForeground()
    }

    override fun onStop() {
        if (ledgerApp.ready && !isChangingConfigurations) {
            ledgerApp.lock.onBackground()
            ledgerApp.privateTitles.lock()
        }
        super.onStop()
    }

    protected fun requestUnlock() {
        ledgerApp.lock.prompt(this, "Unlock Stagira") { ledgerApp.lock.unlock() }
    }

    private fun applyPrivacy() {
        if (ledgerApp.settings.secureWindow) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }
}
