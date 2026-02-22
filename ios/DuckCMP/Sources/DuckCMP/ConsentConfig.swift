import Foundation

public struct ConsentConfig {
    public let categories: [ConsentCategory]
    public let dialogTitle: String
    public let dialogMessage: String
    public let acceptAllLabel: String
    public let rejectAllLabel: String
    public let saveChoicesLabel: String
    public let manageLabel: String
    public let showCategoryToggles: Bool
    public let requireConsent: Bool
    public let buttons: [ConsentButton]
    public let layout: ConsentLayout
    public let theme: ConsentTheme

    public init(
        categories: [ConsentCategory] = ConsentCategory.defaults(),
        dialogTitle: String = "Privacy Settings",
        dialogMessage: String = "We use cookies and similar technologies to help personalize content, tailor and measure ads, and provide a better experience. By accepting, you agree to our use of these technologies.",
        acceptAllLabel: String = "Accept All",
        rejectAllLabel: String = "Reject All",
        saveChoicesLabel: String = "Save Choices",
        manageLabel: String = "Manage Preferences",
        showCategoryToggles: Bool = true,
        requireConsent: Bool = false,
        buttons: [ConsentButton] = [.acceptAll, .rejectAll, .saveChoices, .manage],
        layout: ConsentLayout = .popup,
        theme: ConsentTheme = ConsentTheme()
    ) {
        self.categories = categories
        self.dialogTitle = dialogTitle
        self.dialogMessage = dialogMessage
        self.acceptAllLabel = acceptAllLabel
        self.rejectAllLabel = rejectAllLabel
        self.saveChoicesLabel = saveChoicesLabel
        self.manageLabel = manageLabel
        self.showCategoryToggles = showCategoryToggles
        self.requireConsent = requireConsent
        self.buttons = buttons
        self.layout = layout
        self.theme = theme
    }
}
