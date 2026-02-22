import Foundation

public protocol ConsentCallback: AnyObject {
    func onConsentGiven(result: ConsentResult)
    func onConsentRevoked()
    func onDialogDismissed()
}
