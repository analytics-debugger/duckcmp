import Foundation
import SwiftUI
import WebKit

public class ConsentWebViewBridge: NSObject, WKScriptMessageHandler {

    private weak var webView: WKWebView?

    init(webView: WKWebView) {
        self.webView = webView
        super.init()
    }

    func attach() {
        let controller = webView?.configuration.userContentController
        controller?.add(self, name: "__duckcmp_native")
        injectPolyfill()
    }

    func detach() {
        webView?.configuration.userContentController.removeScriptMessageHandler(forName: "__duckcmp_native")
    }

    func pushConsentState(_ json: String) {
        let escaped = json.replacingOccurrences(of: "'", with: "\\'")
        let js = """
        (function() {
            if (window.__duckcmp) {
                window.__duckcmp._state = JSON.parse('\(escaped)');
                if (typeof window.__duckcmp.onConsentChanged === 'function') {
                    window.__duckcmp.onConsentChanged(window.__duckcmp._state);
                }
            }
        })();
        """
        DispatchQueue.main.async { [weak self] in
            self?.webView?.evaluateJavaScript(js)
        }
    }

    private func injectPolyfill() {
        let config = DuckCMP.getConfig()
        let result = DuckCMP.getConsentResult()
        let initialState = result?.toJsonString(categories: config.categories)
            ?? #"{"status":"UNKNOWN","categories":[]}"#
        let escaped = initialState.replacingOccurrences(of: "'", with: "\\'")

        let js = """
        (function() {
            window.__duckcmp = {
                _state: JSON.parse('\(escaped)'),

                getConsent: function() {
                    return JSON.stringify(this._state);
                },

                getStatus: function() {
                    return this._state.status || 'UNKNOWN';
                },

                hasConsent: function(categoryId) {
                    var cats = this._state.categories || [];
                    for (var i = 0; i < cats.length; i++) {
                        if (cats[i].id === categoryId) return cats[i].consent === true;
                    }
                    return false;
                },

                setConsent: function(jsonString) {
                    window.webkit.messageHandlers.__duckcmp_native.postMessage({
                        action: 'setConsent',
                        data: jsonString
                    });
                },

                showConsentDialog: function() {
                    window.webkit.messageHandlers.__duckcmp_native.postMessage({
                        action: 'showConsentDialog'
                    });
                },

                onConsentChanged: null
            };
        })();
        """

        let script = WKUserScript(source: js, injectionTime: .atDocumentStart, forMainFrameOnly: true)
        webView?.configuration.userContentController.addUserScript(script)

        // Also evaluate immediately for already-loaded pages
        DispatchQueue.main.async { [weak self] in
            self?.webView?.evaluateJavaScript(js)
        }
    }

    // MARK: - WKScriptMessageHandler

    public func userContentController(
        _ userContentController: WKUserContentController,
        didReceive message: WKScriptMessage
    ) {
        guard message.name == "__duckcmp_native",
              let body = message.body as? [String: Any],
              let action = body["action"] as? String else { return }

        switch action {
        case "setConsent":
            guard let jsonString = body["data"] as? String,
                  let data = jsonString.data(using: .utf8),
                  let dict = try? JSONSerialization.jsonObject(with: data) as? [String: Any],
                  let cats = dict["categories"] as? [[String: Any]] else { return }

            var consents: [Int: Bool] = [:]
            for cat in cats {
                if let id = cat["id"] as? Int, let consent = cat["consent"] as? Bool {
                    consents[id] = consent
                }
            }
            let config = DuckCMP.getConfig()
            let result = ConsentResult.partial(categories: config.categories, consents: consents)
            DuckCMP.saveConsent(result: result)

        case "showConsentDialog":
            DispatchQueue.main.async {
                self.presentConsentDialog()
            }

        default:
            break
        }
    }

    private func presentConsentDialog() {
        guard let windowScene = UIApplication.shared.connectedScenes
            .compactMap({ $0 as? UIWindowScene }).first,
              let rootVC = windowScene.windows.first(where: { $0.isKeyWindow })?.rootViewController else {
            NotificationCenter.default.post(name: .consentDialogRequested, object: nil)
            return
        }

        var topVC = rootVC
        while let presented = topVC.presentedViewController {
            topVC = presented
        }

        let dialogView = ConsentDialogView {
            topVC.dismiss(animated: true)
        }
        let hostingController = UIHostingController(rootView: dialogView)
        hostingController.modalPresentationStyle = .overFullScreen
        hostingController.view.backgroundColor = .clear
        topVC.present(hostingController, animated: true)
    }
}

public extension Notification.Name {
    static let consentDialogRequested = Notification.Name("DuckCMP.showConsentDialog")
}
