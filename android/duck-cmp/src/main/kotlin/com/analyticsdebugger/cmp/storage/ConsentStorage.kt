package com.analyticsdebugger.cmp.storage

import android.content.Context
import android.content.SharedPreferences
import com.analyticsdebugger.cmp.model.ConsentConfig
import com.analyticsdebugger.cmp.model.ConsentResult

class ConsentStorage(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("duckcmp", Context.MODE_PRIVATE)

    fun saveConsentResult(result: ConsentResult, config: ConsentConfig) {
        val editor = prefs.edit()
        editor.putString(StorageKeys.CONSENT_RESULT_JSON, result.toJson(config.categories))
        editor.putLong(StorageKeys.CONSENT_TIMESTAMP, result.timestamp)
        editor.putString(StorageKeys.CONSENT_STATUS, result.status.name)

        // Write per-category booleans for easy lookup
        for (category in config.categories) {
            val consent = if (category.isRequired) true else result.hasConsent(category.id)
            editor.putBoolean(StorageKeys.categoryKey(category.id), consent)
        }

        editor.apply()
    }

    fun loadConsentResult(): ConsentResult? {
        val json = prefs.getString(StorageKeys.CONSENT_RESULT_JSON, null) ?: return null
        return try {
            ConsentResult.fromJson(json)
        } catch (e: Exception) {
            null
        }
    }

    fun hasConsent(categoryId: Int): Boolean =
        prefs.getBoolean(StorageKeys.categoryKey(categoryId), false)

    fun hasStoredConsent(): Boolean =
        prefs.contains(StorageKeys.CONSENT_RESULT_JSON)

    fun clear() {
        prefs.edit().clear().apply()
    }
}
