package com.analyticsdebugger.cmp.model

data class ConsentConfig(
    val categories: List<ConsentCategory> = ConsentCategory.defaults(),
    val dialogTitle: String = "Privacy Settings",
    val dialogMessage: String = "We use cookies and similar technologies to help personalize content, tailor and measure ads, and provide a better experience. By accepting, you agree to our use of these technologies.",
    val acceptAllLabel: String = "Accept All",
    val rejectAllLabel: String = "Reject All",
    val saveChoicesLabel: String = "Save Choices",
    val manageLabel: String = "Manage Preferences",
    val showCategoryToggles: Boolean = true,
    val requireConsent: Boolean = false,
    val buttons: List<ConsentButton> = listOf(
        ConsentButton.ACCEPT_ALL,
        ConsentButton.REJECT_ALL,
        ConsentButton.SAVE_CHOICES,
        ConsentButton.MANAGE
    ),
    val layout: ConsentLayout = ConsentLayout.POPUP,
    val theme: ConsentTheme = ConsentTheme()
)
