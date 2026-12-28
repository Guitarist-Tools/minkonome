@preconcurrency import ActivityKit
import Foundation

/// Manages the ActivityKit Live Activity lifecycle on the Lock Screen and Dynamic Island.
@MainActor
public final class LiveActivityController {
    private var currentActivity: Activity<PracticeActivityAttributes>?

    public init() {}

    public func start(sessionName: String, state: PracticeActivityAttributes.ContentState) {
        guard ActivityAuthorizationInfo().areActivitiesEnabled else { return }
        if currentActivity != nil {
            update(state: state)
            return
        }
        let attributes = PracticeActivityAttributes(sessionName: sessionName)
        let content = ActivityContent(state: state, staleDate: nil)
        currentActivity = try? Activity.request(
            attributes: attributes,
            content: content,
            pushType: nil
        )
    }

    public func update(state: PracticeActivityAttributes.ContentState) {
        guard let activity = currentActivity else { return }
        let content = ActivityContent(state: state, staleDate: nil)
        nonisolated(unsafe) let target = activity
        Task {
            await target.update(content)
        }
    }

    public func end(finalState: PracticeActivityAttributes.ContentState) {
        guard let activity = currentActivity else { return }
        currentActivity = nil
        let content = ActivityContent(state: finalState, staleDate: nil)
        nonisolated(unsafe) let target = activity
        Task {
            await target.end(content, dismissalPolicy: .immediate)
        }
    }
}
