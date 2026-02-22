package com.analyticsdebugger.cmp

import com.analyticsdebugger.cmp.model.ConsentResult

interface ConsentCallback {
    fun onConsentGiven(result: ConsentResult)
    fun onConsentRevoked()
    fun onDialogDismissed()
}
