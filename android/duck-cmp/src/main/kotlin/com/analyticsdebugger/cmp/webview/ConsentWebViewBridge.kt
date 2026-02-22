package com.analyticsdebugger.cmp.webview

import android.annotation.SuppressLint
import android.app.Activity
import android.content.ContextWrapper
import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface
import android.webkit.WebView
import com.analyticsdebugger.cmp.DuckCMP
import com.analyticsdebugger.cmp.model.ConsentResult
import org.json.JSONObject

class ConsentWebViewBridge(
    private val webView: WebView,
    private val sdk: DuckCMP
) {
    private val mainHandler = Handler(Looper.getMainLooper())

    @SuppressLint("SetJavaScriptEnabled")
    fun attach() {
        webView.settings.javaScriptEnabled = true
        webView.addJavascriptInterface(JsInterface(), "__duckcmp_native")
        injectPolyfill()
    }

    fun detach() {
        webView.removeJavascriptInterface("__duckcmp_native")
    }

    fun pushConsentState(json: String) {
        val escaped = json.replace("\\", "\\\\").replace("'", "\\'")
        mainHandler.post {
            webView.evaluateJavascript(
                """
                (function() {
                    if (window.__duckcmp) {
                        window.__duckcmp._state = JSON.parse('$escaped');
                        if (typeof window.__duckcmp.onConsentChanged === 'function') {
                            window.__duckcmp.onConsentChanged(window.__duckcmp._state);
                        }
                    }
                })();
                """.trimIndent(),
                null
            )
        }
    }

    private fun injectPolyfill() {
        val result = sdk.getConsentResult()
        val initialState = result?.toJson(sdk.getConfig().categories)
            ?: """{"status":"UNKNOWN","categories":[]}"""
        val escaped = initialState.replace("\\", "\\\\").replace("'", "\\'")

        mainHandler.post {
            webView.evaluateJavascript(
                """
                (function() {
                    window.__duckcmp = {
                        _state: JSON.parse('$escaped'),

                        getConsent: function() {
                            return JSON.stringify(this._state);
                        },

                        getStatus: function() {
                            return this._state.status || 'UNKNOWN';
                        },

                        hasConsent: function(categoryId) {
                            var cats = this._state.categories || [];
                            for (var i = 0; i < cats.length; i++) {
                                if (cats[i].id === categoryId) return cats[i].consent === true;
                            }
                            return false;
                        },

                        setConsent: function(jsonString) {
                            window.__duckcmp_native.setConsent(jsonString);
                        },

                        showConsentDialog: function() {
                            window.__duckcmp_native.showConsentDialog();
                        },

                        onConsentChanged: null
                    };
                })();
                """.trimIndent(),
                null
            )
        }
    }

    inner class JsInterface {
        @JavascriptInterface
        fun getConsent(): String {
            val result = sdk.getConsentResult()
            return result?.toJson(sdk.getConfig().categories)
                ?: """{"status":"UNKNOWN","categories":[]}"""
        }

        @JavascriptInterface
        fun getStatus(): String {
            return sdk.getConsentStatus().name
        }

        @JavascriptInterface
        fun hasConsent(categoryId: Int): Boolean {
            return sdk.hasConsent(categoryId)
        }

        @JavascriptInterface
        fun setConsent(jsonString: String) {
            try {
                val obj = JSONObject(jsonString)
                val cats = obj.getJSONArray("categories")
                val consents = mutableMapOf<Int, Boolean>()
                for (i in 0 until cats.length()) {
                    val cat = cats.getJSONObject(i)
                    consents[cat.getInt("id")] = cat.getBoolean("consent")
                }
                val result = ConsentResult.partial(sdk.getConfig().categories, consents)
                mainHandler.post { sdk.saveConsent(result) }
            } catch (e: Exception) {
                // Invalid JSON — ignore
            }
        }

        @JavascriptInterface
        fun showConsentDialog() {
            mainHandler.post {
                findActivity(webView.context)?.let { activity ->
                    sdk.showConsentDialog(activity)
                }
            }
        }
    }

    private fun findActivity(context: android.content.Context): Activity? {
        var ctx = context
        while (ctx is ContextWrapper) {
            if (ctx is Activity) return ctx
            ctx = ctx.baseContext
        }
        return null
    }
}
