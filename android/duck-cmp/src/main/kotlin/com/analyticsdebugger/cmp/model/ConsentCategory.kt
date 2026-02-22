package com.analyticsdebugger.cmp.model

data class ConsentCategory(
    val id: Int,
    val name: String,
    val description: String,
    val isRequired: Boolean = false
) {
    companion object {
        fun defaults(): List<ConsentCategory> = listOf(
            ConsentCategory(
                id = 1,
                name = "Necessary",
                description = "Essential for the app to function. Cannot be disabled.",
                isRequired = true
            ),
            ConsentCategory(
                id = 2,
                name = "Analytics",
                description = "Help us understand how you use the app."
            ),
            ConsentCategory(
                id = 3,
                name = "Marketing",
                description = "Used to deliver personalized ads."
            ),
            ConsentCategory(
                id = 4,
                name = "Preferences",
                description = "Remember your settings and choices."
            )
        )
    }
}
