import SwiftUI
import WebKit
import DuckCMP

struct ContentView: View {
    @State private var consentStatus: String = DuckCMP.getConsentStatus().rawValue
    @State private var showConsentDialog = false
    @State private var showWebView = false

    var body: some View {
        NavigationView {
            ScrollView {
                VStack(alignment: .leading, spacing: 12) {

                    Text("Consent Status: \(consentStatus)")
                        .font(.headline)
                        .padding(.bottom, 4)

                    Button("Show Consent Dialog") {
                        showConsentDialog = true
                    }
                    .buttonStyle(.borderedProminent)
                    .frame(maxWidth: .infinity)

                    Button("Reset Consent") {
                        DuckCMP.reset()
                        consentStatus = DuckCMP.getConsentStatus().rawValue
                    }
                    .buttonStyle(.bordered)
                    .frame(maxWidth: .infinity)

                    Divider()

                    // Per-category status
                    let config = DuckCMP.getConfig()
                    ForEach(config.categories) { cat in
                        let hasConsent = DuckCMP.hasConsent(categoryId: cat.id)
                        Text("\(cat.name): \(hasConsent ? "Granted" : "Denied")")
                    }

                    Divider()

                    Button(showWebView ? "Hide WebView" : "Show WebView Test") {
                        showWebView.toggle()
                    }
                    .frame(maxWidth: .infinity)

                    if showWebView {
                        WebViewContainer()
                            .frame(height: 400)
                            .cornerRadius(8)
                    }
                }
                .padding()
            }
            .navigationTitle("DuckCMP Sample")
            .fullScreenCover(isPresented: $showConsentDialog) {
                ConsentDialogView {
                    showConsentDialog = false
                    consentStatus = DuckCMP.getConsentStatus().rawValue
                }
            }
        }
    }
}

struct WebViewContainer: UIViewRepresentable {
    func makeUIView(context: Context) -> WKWebView {
        let webView = WKWebView()
        DuckCMP.attachToWebView(webView)

        let html = testConsentHTML
        webView.loadHTMLString(html, baseURL: nil)
        return webView
    }

    func updateUIView(_ uiView: WKWebView, context: Context) {}
}

private let testConsentHTML = """
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Consent Bridge Test</title>
    <style>
        body { font-family: -apple-system, sans-serif; padding: 16px; background: #f5f5f5; }
        h2 { color: #333; font-size: 18px; }
        .card { background: white; border-radius: 8px; padding: 12px; margin: 8px 0; }
        button { background: #1976D2; color: white; border: none; padding: 8px 16px; border-radius: 6px; margin: 4px; font-size: 13px; }
        #output { font-family: monospace; font-size: 11px; white-space: pre-wrap; background: #1a1a2e; color: #0f0; padding: 8px; border-radius: 6px; max-height: 150px; overflow-y: auto; }
    </style>
</head>
<body>
    <h2>__duckcmp Bridge Test</h2>
    <div class="card">
        <button onclick="readConsent()">Get Consent</button>
        <button onclick="readStatus()">Get Status</button>
        <button onclick="checkAnalytics()">Has Analytics?</button>
    </div>
    <div class="card">
        <button onclick="acceptAll()">Accept All (JS)</button>
        <button onclick="rejectAll()">Reject All (JS)</button>
    </div>
    <div class="card">
        <button onclick="openDialog()">Open Consent Dialog</button>
    </div>
    <div class="card"><div id="output">Waiting...</div></div>
    <script>
        function log(m){var e=document.getElementById('output');e.textContent+='\\n> '+m;e.scrollTop=e.scrollHeight;}
        function openDialog(){if(!window.__duckcmp){log('No bridge');return;}window.__duckcmp.showConsentDialog();log('showConsentDialog called');}
        function readConsent(){if(!window.__duckcmp){log('No bridge');return;}log('getConsent: '+window.__duckcmp.getConsent());}
        function readStatus(){if(!window.__duckcmp){log('No bridge');return;}log('status: '+window.__duckcmp.getStatus());}
        function checkAnalytics(){if(!window.__duckcmp){log('No bridge');return;}log('hasConsent(2): '+window.__duckcmp.hasConsent(2));}
        function acceptAll(){if(!window.__duckcmp){log('No bridge');return;}window.__duckcmp.setConsent(JSON.stringify({categories:[{id:1,consent:true},{id:2,consent:true},{id:3,consent:true},{id:4,consent:true}]}));log('accepted all');}
        function rejectAll(){if(!window.__duckcmp){log('No bridge');return;}window.__duckcmp.setConsent(JSON.stringify({categories:[{id:1,consent:true},{id:2,consent:false},{id:3,consent:false},{id:4,consent:false}]}));log('rejected all');}
        function wait(){if(window.__duckcmp){log('Bridge connected!');window.__duckcmp.onConsentChanged=function(s){log('changed: '+JSON.stringify(s));};readConsent();}else{setTimeout(wait,100);}}
        wait();
    </script>
</body>
</html>
"""
