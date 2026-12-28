import SwiftUI

/// Top navigation strip showing Today's practice time and quick action buttons.
public struct TopStatusBarView: View {
    public let todayLabel: String
    public let activeSessionLabel: String?
    public let isLimitActive: Bool
    public let onOpenPractice: () -> Void
    public let onOpenFocusMode: () -> Void
    public let onOpenSettings: () -> Void

    @Environment(\.colorScheme) private var colorScheme

    public var body: some View {
        let palette = MinkonomePalette(scheme: colorScheme)
        HStack(alignment: .center) {
            Button(action: onOpenPractice) {
                VStack(alignment: .leading, spacing: 2) {
                    Text(activeSessionLabel == nil ? "Today" : "Session")
                        .font(.system(size: 15, weight: .semibold))
                        .foregroundStyle(palette.primaryText)
                    Text(activeSessionLabel ?? todayLabel)
                        .font(.system(size: 12, weight: .medium).monospacedDigit())
                        .foregroundStyle(palette.secondaryText)
                }
                .contentShape(Rectangle())
            }
            .buttonStyle(.plain)
            .accessibilityLabel("Today's practice \(todayLabel)")

            Spacer()

            HStack(spacing: 10) {
                iconButton(
                    systemName: "play.square",
                    label: "Focus mode",
                    palette: palette,
                    showBadge: false,
                    action: onOpenFocusMode
                )
                iconButton(
                    systemName: "timer",
                    label: "Practice timer",
                    palette: palette,
                    showBadge: isLimitActive,
                    action: onOpenPractice
                )
                iconButton(
                    systemName: "gearshape",
                    label: "Settings",
                    palette: palette,
                    showBadge: false,
                    action: onOpenSettings
                )
            }
        }
        .padding(.horizontal, 20)
        .padding(.top, 8)
    }

    private func iconButton(
        systemName: String,
        label: String,
        palette: MinkonomePalette,
        showBadge: Bool,
        action: @escaping () -> Void
    ) -> some View {
        Button(action: action) {
            ZStack(alignment: .topTrailing) {
                Image(systemName: systemName)
                    .font(.system(size: 16, weight: .medium))
                    .foregroundStyle(palette.primaryText)
                    .frame(width: 40, height: 40)
                    .background(palette.elevatedSurface, in: Circle())
                    .overlay(Circle().stroke(palette.hairlineBorder, lineWidth: 1))
                    .shadow(
                        color: colorScheme == .light ? Color.black.opacity(0.06) : .clear,
                        radius: 6,
                        y: 2
                    )

                if showBadge {
                    Circle()
                        .fill(Color(red: 0.94, green: 0.64, blue: 0.22))
                        .frame(width: 8, height: 8)
                        .offset(x: -2, y: 2)
                }
            }
        }
        .buttonStyle(.plain)
        .accessibilityLabel(label)
    }
}
