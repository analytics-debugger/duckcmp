package com.analyticsdebugger.cmp.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import com.analyticsdebugger.cmp.DuckCMP
import com.analyticsdebugger.cmp.model.ConsentResult

class ConsentDialogActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val config = DuckCMP.getConfig()
        val currentResult = DuckCMP.getConsentResult()

        // Block back button when requireConsent is true
        if (config.requireConsent) {
            onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    // Do nothing — user must make a choice
                }
            })
        }

        setContent {
            ConsentDialog(
                config = config,
                currentResult = currentResult,
                onAcceptAll = {
                    DuckCMP.saveConsent(ConsentResult.acceptAll(config.categories))
                    finish()
                },
                onRejectAll = {
                    DuckCMP.saveConsent(ConsentResult.rejectAll(config.categories))
                    finish()
                },
                onSaveChoices = { choices ->
                    DuckCMP.saveConsent(
                        ConsentResult.partial(config.categories, choices)
                    )
                    finish()
                },
                onDismiss = {
                    if (!config.requireConsent) {
                        DuckCMP.notifyDialogDismissed()
                        finish()
                    }
                }
            )
        }
    }

    companion object {
        fun launch(activity: Activity) {
            activity.startActivity(Intent(activity, ConsentDialogActivity::class.java))
        }
    }
}
