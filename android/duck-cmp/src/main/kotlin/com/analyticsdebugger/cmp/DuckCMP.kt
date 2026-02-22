package com.analyticsdebugger.cmp

import android.app.Activity
import android.content.Context
import android.webkit.WebView
import com.analyticsdebugger.cmp.model.ConsentConfig
import com.analyticsdebugger.cmp.model.ConsentResult
import com.analyticsdebugger.cmp.model.ConsentStatus
import com.analyticsdebugger.cmp.storage.ConsentStorage
import com.analyticsdebugger.cmp.ui.ConsentDialogActivity
import com.analyticsdebugger.cmp.webview.ConsentWebViewBridge

object DuckCMP {

    private var config: ConsentConfig? = null
    private var storage: ConsentStorage? = null
    private val callbacks = mutableListOf<ConsentCallback>()
    private val attachedWebViews = mutableMapOf<WebView, ConsentWebViewBridge>()

    fun initialize(context: Context, config: ConsentConfig = ConsentConfig()) {
        this.config = config
        this.storage = ConsentStorage(context.applicationContext)
    }

    fun showConsentDialog(activity: Activity) {
        requireInitialized()
        ConsentDialogActivity.launch(activity)
    }

    fun getConsentStatus(): ConsentStatus {
        requireInitialized()
        val result = storage!!.loadConsentResult() ?: return ConsentStatus.UNKNOWN
        return result.status
    }

    fun getConsentResult(): ConsentResult? {
        requireInitialized()
        return storage!!.loadConsentResult()
    }

    fun hasConsent(categoryId: Int): Boolean {
        requireInitialized()
        return storage!!.hasConsent(categoryId)
    }

    fun shouldShowDialog(): Boolean {
        requireInitialized()
        return !storage!!.hasStoredConsent()
    }

    fun saveConsent(result: ConsentResult) {
        requireInitialized()
        storage!!.saveConsentResult(result, config!!)
        callbacks.forEach { it.onConsentGiven(result) }
        pushConsentToWebViews()
    }

    fun reset() {
        requireInitialized()
        storage!!.clear()
        callbacks.forEach { it.onConsentRevoked() }
        pushConsentToWebViews()
    }

    fun addCallback(callback: ConsentCallback) {
        callbacks.add(callback)
    }

    fun removeCallback(callback: ConsentCallback) {
        callbacks.remove(callback)
    }

    fun getConfig(): ConsentConfig {
        requireInitialized()
        return config!!
    }

    fun updateConfig(config: ConsentConfig) {
        requireInitialized()
        this.config = config
    }

    // --- WebView Bridge ---

    fun attachToWebView(webView: WebView) {
        requireInitialized()
        val bridge = ConsentWebViewBridge(webView, this)
        attachedWebViews[webView] = bridge
        bridge.attach()
    }

    fun detachFromWebView(webView: WebView) {
        attachedWebViews.remove(webView)?.detach()
    }

    internal fun notifyDialogDismissed() {
        callbacks.forEach { it.onDialogDismissed() }
    }

    private fun pushConsentToWebViews() {
        val result = storage?.loadConsentResult()
        val json = result?.toJson(config!!.categories) ?: "{\"status\":\"UNKNOWN\",\"categories\":[]}"
        attachedWebViews.values.forEach { it.pushConsentState(json) }
    }

    private fun requireInitialized() {
        requireNotNull(config) { "DuckCMP.initialize() must be called before use" }
    }
}
