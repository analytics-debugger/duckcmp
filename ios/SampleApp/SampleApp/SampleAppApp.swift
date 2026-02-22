import SwiftUI
import DuckCMP

@main
struct SampleAppApp: App {

    init() {
        DuckCMP.initialize(config: ConsentConfig())
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}
