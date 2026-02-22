import Foundation

public enum ConsentStatus: String, Codable {
    case unknown = "UNKNOWN"
    case accepted = "ACCEPTED"
    case rejected = "REJECTED"
    case partial = "PARTIAL"
}
