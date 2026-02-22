import Foundation

public struct ConsentResult: Codable {
    public let status: ConsentStatus
    public let categoryConsents: [Int: Bool]
    public let timestamp: TimeInterval

    public init(status: ConsentStatus, categoryConsents: [Int: Bool], timestamp: TimeInterval = Date().timeIntervalSince1970 * 1000) {
        self.status = status
        self.categoryConsents = categoryConsents
        self.timestamp = timestamp
    }

    public func hasConsent(categoryId: Int) -> Bool {
        categoryConsents[categoryId] ?? false
    }

    public func toPurposeConsentsBinaryString(categories: [ConsentCategory]) -> String {
        guard let maxId = categories.map(\.id).max() else { return "" }
        return (1...maxId).map { id in
            let category = categories.first { $0.id == id }
            guard let category = category else { return "0" }
            if category.isRequired { return "1" }
            return categoryConsents[id] == true ? "1" : "0"
        }.joined()
    }

    public func toJsonString(categories: [ConsentCategory]) -> String {
        var dict: [String: Any] = [
            "status": status.rawValue,
            "timestamp": timestamp
        ]

        let cats: [[String: Any]] = categories.map { category in
            [
                "id": category.id,
                "name": category.name,
                "consent": category.isRequired ? true : hasConsent(categoryId: category.id),
                "required": category.isRequired
            ]
        }
        dict["categories"] = cats

        guard let data = try? JSONSerialization.data(withJSONObject: dict),
              let str = String(data: data, encoding: .utf8) else {
            return "{}"
        }
        return str
    }

    public static func fromJsonString(_ json: String) -> ConsentResult? {
        guard let data = json.data(using: .utf8),
              let dict = try? JSONSerialization.jsonObject(with: data) as? [String: Any],
              let statusStr = dict["status"] as? String,
              let status = ConsentStatus(rawValue: statusStr),
              let timestamp = dict["timestamp"] as? TimeInterval,
              let cats = dict["categories"] as? [[String: Any]] else {
            return nil
        }

        var consents: [Int: Bool] = [:]
        for cat in cats {
            if let id = cat["id"] as? Int, let consent = cat["consent"] as? Bool {
                consents[id] = consent
            }
        }

        return ConsentResult(status: status, categoryConsents: consents, timestamp: timestamp)
    }

    public static func acceptAll(categories: [ConsentCategory]) -> ConsentResult {
        let consents = Dictionary(uniqueKeysWithValues: categories.map { ($0.id, true) })
        return ConsentResult(status: .accepted, categoryConsents: consents)
    }

    public static func rejectAll(categories: [ConsentCategory]) -> ConsentResult {
        let consents = Dictionary(uniqueKeysWithValues: categories.map { ($0.id, $0.isRequired) })
        return ConsentResult(status: .rejected, categoryConsents: consents)
    }

    public static func partial(categories: [ConsentCategory], consents: [Int: Bool]) -> ConsentResult {
        var merged: [Int: Bool] = [:]
        for category in categories {
            merged[category.id] = category.isRequired ? true : (consents[category.id] ?? false)
        }

        let allTrue = merged.values.allSatisfy { $0 }
        let allFalseExceptRequired = merged.allSatisfy { id, value in
            let cat = categories.first { $0.id == id }
            return cat?.isRequired == true ? value : !value
        }

        let status: ConsentStatus
        if allTrue {
            status = .accepted
        } else if allFalseExceptRequired {
            status = .rejected
        } else {
            status = .partial
        }

        return ConsentResult(status: status, categoryConsents: merged)
    }
}
