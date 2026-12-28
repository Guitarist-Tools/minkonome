import SwiftUI

/// Minkonome iOS application entry point.
@main
public struct MinkonomeApp: App {
    @State private var store = MetronomeStore()

    public init() {}

    public var body: some Scene {
        WindowGroup {
            RootView(store: store)
                .task {
                    #if DEBUG
                    applyDebugLaunchArguments()
                    #endif
                }
        }
    }

    #if DEBUG
    @MainActor
    private func applyDebugLaunchArguments() {
        let args = ProcessInfo.processInfo.arguments
        guard let flagIndex = args.firstIndex(of: "--screen"), flagIndex + 1 < args.count else {
            return
        }
        let target = args[flagIndex + 1]
        store.isFocusModePresented = false
        store.activeSheet = nil
        store.isPresetsExpanded = false
        store.appearance = target == "light" ? .light : .dark

        switch target {
        case "rhythm": store.activeSheet = .rhythm
        case "practice": store.activeSheet = .practice
        case "accents": store.activeSheet = .accents
        case "settings": store.activeSheet = .settings
        case "about": store.activeSheet = .about
        case "presets": store.isPresetsExpanded = true
        case "focus":
            store.isFocusModePresented = true
            store.start()
        default:
            break
        }
    }
    #endif
}
