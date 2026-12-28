import SwiftUI
import WidgetKit

/// Entry point registering all Minkonome Home Screen, Lock Screen, and Live Activity widgets.
@main
struct MinkonomeWidgetsBundle: WidgetBundle {
    var body: some Widget {
        QuickStartWidget()
        WeeklyPracticeWidget()
        PresetsWidget()
        PracticeLiveActivity()
    }
}
