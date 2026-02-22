package com.analyticsdebugger.cmp.model

import org.json.JSONArray
import org.json.JSONObject

data class ConsentResult(
    val status: ConsentStatus,
    val categoryConsents: Map<Int, Boolean>,
    val timestamp: Long = System.currentTimeMillis()
) {
    fun hasConsent(categoryId: Int): Boolean =
        categoryConsents[categoryId] ?: false

    fun toPurposeConsentsBinaryString(categories: List<ConsentCategory>): String {
        val maxId = categories.maxOfOrNull { it.id } ?: return ""
        return (1..maxId).joinToString("") { id ->
            val category = categories.find { it.id == id }
            when {
                category == null -> "0"
                category.isRequired -> "1"
                categoryConsents[id] == true -> "1"
                else -> "0"
            }
        }
    }

    fun toJson(categories: List<ConsentCategory>): String {
        val json = JSONObject()
        json.put("status", status.name)
        json.put("timestamp", timestamp)

        val cats = JSONArray()
        for (category in categories) {
            val cat = JSONObject()
            cat.put("id", category.id)
            cat.put("name", category.name)
            cat.put("consent", if (category.isRequired) true else hasConsent(category.id))
            cat.put("required", category.isRequired)
            cats.put(cat)
        }
        json.put("categories", cats)

        return json.toString()
    }

    companion object {
        fun fromJson(json: String): ConsentResult {
            val obj = JSONObject(json)
            val status = ConsentStatus.valueOf(obj.getString("status"))
            val timestamp = obj.getLong("timestamp")
            val cats = obj.getJSONArray("categories")
            val consents = mutableMapOf<Int, Boolean>()
            for (i in 0 until cats.length()) {
                val cat = cats.getJSONObject(i)
                consents[cat.getInt("id")] = cat.getBoolean("consent")
            }
            return ConsentResult(status, consents, timestamp)
        }

        fun acceptAll(categories: List<ConsentCategory>): ConsentResult =
            ConsentResult(
                status = ConsentStatus.ACCEPTED,
                categoryConsents = categories.associate { it.id to true }
            )

        fun rejectAll(categories: List<ConsentCategory>): ConsentResult =
            ConsentResult(
                status = ConsentStatus.REJECTED,
                categoryConsents = categories.associate {
                    it.id to it.isRequired
                }
            )

        fun partial(categories: List<ConsentCategory>, consents: Map<Int, Boolean>): ConsentResult {
            val merged = categories.associate { cat ->
                cat.id to if (cat.isRequired) true else (consents[cat.id] ?: false)
            }
            val allTrue = merged.values.all { it }
            val allFalseExceptRequired = merged.all { (id, v) ->
                val cat = categories.find { it.id == id }
                if (cat?.isRequired == true) v else !v
            }
            val status = when {
                allTrue -> ConsentStatus.ACCEPTED
                allFalseExceptRequired -> ConsentStatus.REJECTED
                else -> ConsentStatus.PARTIAL
            }
            return ConsentResult(status, merged)
        }
    }
}
