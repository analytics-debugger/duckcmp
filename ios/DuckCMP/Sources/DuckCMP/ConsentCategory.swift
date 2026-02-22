import Foundation

public struct ConsentCategory: Codable, Identifiable {
    public let id: Int
    public let name: String
    public let description: String
    public let isRequired: Bool

    public init(id: Int, name: String, description: String, isRequired: Bool = false) {
        self.id = id
        self.name = name
        self.description = description
        self.isRequired = isRequired
    }

    public static func defaults() -> [ConsentCategory] {
        [
            ConsentCategory(
                id: 1,
                name: "Necessary",
                description: "Essential for the app to function. Cannot be disabled.",
                isRequired: true
            ),
            ConsentCategory(
                id: 2,
                name: "Analytics",
                description: "Help us understand how you use the app."
            ),
            ConsentCategory(
                id: 3,
                name: "Marketing",
                description: "Used to deliver personalized ads."
            ),
            ConsentCategory(
                id: 4,
                name: "Preferences",
                description: "Remember your settings and choices."
            )
        ]
    }
}
