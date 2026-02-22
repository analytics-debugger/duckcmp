package com.analyticsdebugger.cmp.storage

object StorageKeys {
    // Consent storage keys
    const val CONSENT_RESULT_JSON = "duckcmp_result"
    const val CONSENT_TIMESTAMP = "duckcmp_timestamp"
    const val CONSENT_STATUS = "duckcmp_status"

    // Per-category consent: "duckcmp_category_{id}" → boolean
    const val CATEGORY_PREFIX = "duckcmp_category_"

    fun categoryKey(id: Int): String = "$CATEGORY_PREFIX$id"
}
