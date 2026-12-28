import SwiftUI

/// Root scene container managing appearance, Focus Mode full-screen cover, and deep links.
public struct RootView: View {
    @Bindable public var store: MetronomeStore

    public init(store: MetronomeStore) {
        self.store = store
    }

    public var body: some View {
        MainMetronomeView(store: store)
            .preferredColorScheme(store.appearance.preferredColorScheme)
            .fullScreenCover(isPresented: $store.isFocusModePresented) {
                FocusModeView(store: store)
                    .preferredColorScheme(store.appearance.preferredColorScheme)
            }
            .onOpenURL { url in
                store.handleDeepLink(url)
            }
    }
}
