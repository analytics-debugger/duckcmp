import Foundation

public class ConsentStorage {

    private let defaults: UserDefaults

    public init(defaults: UserDefaults = .standard) {
        self.defaults = defaults
    }

    public func saveConsentResult(_ result: ConsentResult, config: ConsentConfig) {
        let json = result.toJsonString(categories: config.categories)
        defaults.set(json, forKey: StorageKeys.consentResultJson)
        defaults.set(result.timestamp, forKey: StorageKeys.consentTimestamp)
        defaults.set(result.status.rawValue, forKey: StorageKeys.consentStatus)

        // Write per-category booleans for easy lookup
        for category in config.categories {
            let consent = category.isRequired ? true : result.hasConsent(categoryId: category.id)
            defaults.set(consent, forKey: StorageKeys.categoryKey(id: category.id))
        }
    }

    public func loadConsentResult() -> ConsentResult? {
        guard let json = defaults.string(forKey: StorageKeys.consentResultJson) else {
            return nil
        }
        return ConsentResult.fromJsonString(json)
    }

    public func hasConsent(categoryId: Int) -> Bool {
        defaults.bool(forKey: StorageKeys.categoryKey(id: categoryId))
    }

    public func hasStoredConsent() -> Bool {
        defaults.string(forKey: StorageKeys.consentResultJson) != nil
    }

    public func clear() {
        let allKeys = [StorageKeys.consentResultJson, StorageKeys.consentTimestamp, StorageKeys.consentStatus]
        for key in allKeys {
            defaults.removeObject(forKey: key)
        }
        // Clear category keys (1-100 covers any reasonable number)
        for i in 1...100 {
            defaults.removeObject(forKey: StorageKeys.categoryKey(id: i))
        }
    }
}
