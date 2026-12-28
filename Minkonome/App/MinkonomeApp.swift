import SwiftUI

/// Minkonome iOS application entry point.
@main
public struct MinkonomeApp: App {
    @State private var store = MetronomeStore()

    public init() {}

    public var body: some Scene {
        WindowGroup {
            RootView(store: store)
        }
    }
}
