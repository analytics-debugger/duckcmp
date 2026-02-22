import Foundation
import WebKit

public enum DuckCMP {

    private static var config: ConsentConfig?
    private static var storage: ConsentStorage?
    private static var callbacks: [WeakCallback] = []
    private static var attachedWebViews: [WeakWebView] = []

    public static func initialize(config: ConsentConfig = ConsentConfig()) {
        self.config = config
        self.storage = ConsentStorage()
    }

    public static func getConsentStatus() -> ConsentStatus {
        requireInitialized()
        return storage!.loadConsentResult()?.status ?? .unknown
    }

    public static func getConsentResult() -> ConsentResult? {
        requireInitialized()
        return storage!.loadConsentResult()
    }

    public static func hasConsent(categoryId: Int) -> Bool {
        requireInitialized()
        return storage!.hasConsent(categoryId: categoryId)
    }

    public static func shouldShowDialog() -> Bool {
        requireInitialized()
        return !storage!.hasStoredConsent()
    }

    public static func saveConsent(result: ConsentResult) {
        requireInitialized()
        storage!.saveConsentResult(result, config: config!)
        callbacks.compactMap(\.value).forEach { $0.onConsentGiven(result: result) }
        pushConsentToWebViews()
    }

    public static func reset() {
        requireInitialized()
        storage!.clear()
        callbacks.compactMap(\.value).forEach { $0.onConsentRevoked() }
        pushConsentToWebViews()
    }

    public static func addCallback(_ callback: ConsentCallback) {
        callbacks.removeAll { $0.value == nil }
        callbacks.append(WeakCallback(callback))
    }

    public static func removeCallback(_ callback: ConsentCallback) {
        callbacks.removeAll { $0.value === callback || $0.value == nil }
    }

    public static func getConfig() -> ConsentConfig {
        requireInitialized()
        return config!
    }

    // MARK: - WebView Bridge

    public static func attachToWebView(_ webView: WKWebView) {
        requireInitialized()
        let bridge = ConsentWebViewBridge(webView: webView)
        bridge.attach()
        attachedWebViews.removeAll { $0.webView == nil }
        attachedWebViews.append(WeakWebView(webView: webView, bridge: bridge))
    }

    public static func detachFromWebView(_ webView: WKWebView) {
        if let index = attachedWebViews.firstIndex(where: { $0.webView === webView }) {
            attachedWebViews[index].bridge.detach()
            attachedWebViews.remove(at: index)
        }
    }

    internal static func notifyDialogDismissed() {
        callbacks.compactMap(\.value).forEach { $0.onDialogDismissed() }
    }

    private static func pushConsentToWebViews() {
        let result = storage?.loadConsentResult()
        let json = result?.toJsonString(categories: config!.categories) ?? "{\"status\":\"UNKNOWN\",\"categories\":[]}"
        attachedWebViews.compactMap(\.bridge).forEach { $0.pushConsentState(json) }
    }

    private static func requireInitialized() {
        precondition(config != nil, "DuckCMP.initialize() must be called before use")
    }
}

// MARK: - Weak wrappers

private class WeakCallback {
    weak var value: (any ConsentCallback)?
    init(_ value: any ConsentCallback) { self.value = value }
}

private class WeakWebView {
    weak var webView: WKWebView?
    let bridge: ConsentWebViewBridge
    init(webView: WKWebView, bridge: ConsentWebViewBridge) {
        self.webView = webView
        self.bridge = bridge
    }
}
