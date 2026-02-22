import XCTest
@testable import DuckCMP

final class DuckCMPTests: XCTestCase {

    override func setUp() {
        super.setUp()
        DuckCMP.initialize()
        DuckCMP.reset()
    }

    func testDefaultCategories() {
        let categories = ConsentCategory.defaults()
        XCTAssertEqual(categories.count, 4)
        XCTAssertTrue(categories[0].isRequired)
        XCTAssertEqual(categories[0].name, "Necessary")
    }

    func testAcceptAll() {
        let categories = ConsentCategory.defaults()
        let result = ConsentResult.acceptAll(categories: categories)
        XCTAssertEqual(result.status, .accepted)
        XCTAssertTrue(result.hasConsent(categoryId: 1))
        XCTAssertTrue(result.hasConsent(categoryId: 2))
        XCTAssertTrue(result.hasConsent(categoryId: 3))
        XCTAssertTrue(result.hasConsent(categoryId: 4))
    }

    func testRejectAll() {
        let categories = ConsentCategory.defaults()
        let result = ConsentResult.rejectAll(categories: categories)
        XCTAssertEqual(result.status, .rejected)
        XCTAssertTrue(result.hasConsent(categoryId: 1))  // Required stays true
        XCTAssertFalse(result.hasConsent(categoryId: 2))
        XCTAssertFalse(result.hasConsent(categoryId: 3))
        XCTAssertFalse(result.hasConsent(categoryId: 4))
    }

    func testPartialConsent() {
        let categories = ConsentCategory.defaults()
        let result = ConsentResult.partial(
            categories: categories,
            consents: [1: true, 2: true, 3: false, 4: false]
        )
        XCTAssertEqual(result.status, .partial)
        XCTAssertTrue(result.hasConsent(categoryId: 2))
        XCTAssertFalse(result.hasConsent(categoryId: 3))
    }

    func testSaveAndLoad() {
        let categories = ConsentCategory.defaults()
        let result = ConsentResult.acceptAll(categories: categories)
        DuckCMP.saveConsent(result: result)

        XCTAssertEqual(DuckCMP.getConsentStatus(), .accepted)
        XCTAssertNotNil(DuckCMP.getConsentResult())
        XCTAssertFalse(DuckCMP.shouldShowDialog())
    }

    func testReset() {
        let categories = ConsentCategory.defaults()
        DuckCMP.saveConsent(result: ConsentResult.acceptAll(categories: categories))
        DuckCMP.reset()

        XCTAssertEqual(DuckCMP.getConsentStatus(), .unknown)
        XCTAssertTrue(DuckCMP.shouldShowDialog())
    }

    func testJsonRoundTrip() {
        let categories = ConsentCategory.defaults()
        let original = ConsentResult.partial(
            categories: categories,
            consents: [1: true, 2: true, 3: false, 4: true]
        )
        let json = original.toJsonString(categories: categories)
        let decoded = ConsentResult.fromJsonString(json)

        XCTAssertNotNil(decoded)
        XCTAssertEqual(decoded?.status, .partial)
        XCTAssertTrue(decoded?.hasConsent(categoryId: 2) ?? false)
        XCTAssertFalse(decoded?.hasConsent(categoryId: 3) ?? true)
    }

    func testPurposeConsentsBinaryString() {
        let categories = ConsentCategory.defaults()
        let result = ConsentResult.partial(
            categories: categories,
            consents: [1: true, 2: true, 3: false, 4: true]
        )
        let binary = result.toPurposeConsentsBinaryString(categories: categories)
        XCTAssertEqual(binary, "1101")
    }
}
