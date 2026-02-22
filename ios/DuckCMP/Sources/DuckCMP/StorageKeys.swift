import Foundation

public enum StorageKeys {
    // Consent storage keys
    public static let consentResultJson = "duckcmp_result"
    public static let consentTimestamp = "duckcmp_timestamp"
    public static let consentStatus = "duckcmp_status"

    // Per-category consent: "duckcmp_category_{id}" → boolean
    public static let categoryPrefix = "duckcmp_category_"

    public static func categoryKey(id: Int) -> String {
        "\(categoryPrefix)\(id)"
    }
}
