import UIKit

/// Thin wrapper around UIKit haptic feedback generators gated by user settings.
@MainActor
public final class HapticsFeedback {
    private let lightImpact = UIImpactFeedbackGenerator(style: .light)
    private let mediumImpact = UIImpactFeedbackGenerator(style: .medium)
    private let selectionGenerator = UISelectionFeedbackGenerator()
    private let notificationGenerator = UINotificationFeedbackGenerator()

    public init() {}

    public func selectionChanged(enabled: Bool) {
        guard enabled else { return }
        selectionGenerator.selectionChanged()
    }

    public func lightTap(enabled: Bool) {
        guard enabled else { return }
        lightImpact.impactOccurred(intensity: 0.7)
    }

    public func mediumTap(enabled: Bool) {
        guard enabled else { return }
        mediumImpact.impactOccurred(intensity: 0.9)
    }

    public func beatPulse(level: AccentLevel, enabled: Bool) {
        guard enabled, level != .muted else { return }
        switch level {
        case .strong:
            mediumImpact.impactOccurred(intensity: 0.9)
        case .regular:
            lightImpact.impactOccurred(intensity: 0.55)
        case .soft:
            lightImpact.impactOccurred(intensity: 0.3)
        case .muted:
            break
        }
    }

    public func sessionCompleted(enabled: Bool) {
        guard enabled else { return }
        notificationGenerator.notificationOccurred(.success)
    }
}
