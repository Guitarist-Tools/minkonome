import SwiftUI

/// Dedicated About screen pushed from Settings linking to GitHub, Guitarist Tools, and Privacy Policy.
public struct AboutView: View {
    @Environment(\.colorScheme) private var colorScheme

    public init() {}

    private var appVersion: String {
        let version = Bundle.main.infoDictionary?["CFBundleShortVersionString"] as? String ?? "1.0.0"
        let build = Bundle.main.infoDictionary?["CFBundleVersion"] as? String ?? "1"
        return "Version \(version) (\(build))"
    }

    public var body: some View {
        let palette = MinkonomePalette(scheme: colorScheme)
        ScrollView {
            VStack(spacing: 22) {
                heroHeader(palette: palette)
                missionCard(palette: palette)
                linksCard(palette: palette)
            }
            .padding(.horizontal, 20)
            .padding(.top, 16)
            .padding(.bottom, 32)
        }
        .background(palette.sheetBackground.ignoresSafeArea())
        .navigationTitle("About")
        .navigationBarTitleDisplayMode(.inline)
    }

    private func heroHeader(palette: MinkonomePalette) -> some View {
        VStack(spacing: 10) {
            Image("AboutIcon")
                .resizable()
                .scaledToFit()
                .frame(width: 84, height: 84)
                .clipShape(RoundedRectangle(cornerRadius: 20, style: .continuous))
                .overlay(
                    RoundedRectangle(cornerRadius: 20, style: .continuous)
                        .stroke(Color(red: 0.61, green: 0.65, blue: 1.0).opacity(0.28), lineWidth: 1)
                )
                .shadow(color: .black.opacity(0.35), radius: 12, y: 6)

            Text("Minkonome")
                .font(.system(size: 24, weight: .bold))
                .foregroundStyle(palette.primaryText)

            Text("\(appVersion) · Guitarist Tools")
                .font(.system(size: 13, weight: .medium))
                .foregroundStyle(palette.secondaryText)
        }
        .frame(maxWidth: .infinity)
        .padding(.top, 6)
    }

    private func missionCard(palette: MinkonomePalette) -> some View {
        VStack(alignment: .leading, spacing: 8) {
            Text("100% Free & Open Source")
                .font(.system(size: 16, weight: .semibold))
                .foregroundStyle(palette.primaryText)
            Text(
                "Built for musicians who want one rock-solid pulse without distractions. Every feature is completely free forever - no subscriptions, no paywalls, no ads, and zero data tracking."
            )
            .font(.system(size: 14, weight: .regular))
            .foregroundStyle(palette.secondaryText)
            .fixedSize(horizontal: false, vertical: true)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(16)
        .background(palette.cardBackground, in: RoundedRectangle(cornerRadius: 18, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 18, style: .continuous)
                .stroke(palette.hairlineBorder, lineWidth: 1)
        )
    }

    private func linksCard(palette: MinkonomePalette) -> some View {
        VStack(spacing: 0) {
            externalLinkRow(
                title: "GitHub Repository",
                subtitle: "github.com/Guitarist-Tools/minkonome",
                systemImage: "chevron.left.forwardslash.chevron.right",
                urlString: "https://github.com/Guitarist-Tools/minkonome",
                palette: palette
            )
            Divider().overlay(palette.hairlineBorder)
            externalLinkRow(
                title: "Guitarist Tools",
                subtitle: "guitarist.tools",
                systemImage: "guitars",
                urlString: "https://guitarist.tools",
                palette: palette
            )
            Divider().overlay(palette.hairlineBorder)
            externalLinkRow(
                title: "Privacy Policy",
                subtitle: "Zero data collection",
                systemImage: "hand.raised",
                urlString: "https://github.com/Guitarist-Tools/minkonome/blob/main/PRIVACY.md",
                palette: palette
            )
            Divider().overlay(palette.hairlineBorder)
            externalLinkRow(
                title: "Report an Issue",
                subtitle: "Feedback and feature requests",
                systemImage: "ladybug",
                urlString: "https://github.com/Guitarist-Tools/minkonome/issues",
                palette: palette
            )
        }
        .padding(.horizontal, 16)
        .background(palette.cardBackground, in: RoundedRectangle(cornerRadius: 18, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 18, style: .continuous)
                .stroke(palette.hairlineBorder, lineWidth: 1)
        )
    }

    @ViewBuilder
    private func externalLinkRow(
        title: String,
        subtitle: String,
        systemImage: String,
        urlString: String,
        palette: MinkonomePalette
    ) -> some View {
        if let url = URL(string: urlString) {
            Link(destination: url) {
                HStack(spacing: 12) {
                    Image(systemName: systemImage)
                        .font(.system(size: 15, weight: .medium))
                        .foregroundStyle(Color(red: 0.61, green: 0.65, blue: 1.0))
                        .frame(width: 28)

                    VStack(alignment: .leading, spacing: 2) {
                        Text(title)
                            .font(.system(size: 15, weight: .medium))
                            .foregroundStyle(palette.primaryText)
                        Text(subtitle)
                            .font(.system(size: 12, weight: .regular))
                            .foregroundStyle(palette.secondaryText)
                    }

                    Spacer()

                    Image(systemName: "arrow.up.right")
                        .font(.system(size: 12, weight: .semibold))
                        .foregroundStyle(palette.tertiaryText)
                }
                .padding(.vertical, 13)
                .contentShape(Rectangle())
            }
            .buttonStyle(.plain)
        }
    }
}
