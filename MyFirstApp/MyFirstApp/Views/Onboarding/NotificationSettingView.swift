//
//  NotificationSettingView.swift
//  MyFirstApp
//

import SwiftUI

struct NotificationSettingView: View {
    @Environment(UserManager.self) private var userManager

    private let features: [(icon: String, emoji: String?, text: String)] = [
        ("alarm.fill", "⏰", "临期智能预警，防早防过期"),
        ("ellipsis.bubble.fill", "💬", "微信服务通知消息推送"),
        ("person.3.fill", "👨‍👩‍👧‍👦", "全家成员均可共享过期守护")
    ]

    var body: some View {
        ZStack {
            Color(red: 0.96, green: 0.97, blue: 0.98)
                .ignoresSafeArea()

            VStack(spacing: 0) {
                headerBar
                    .padding(.horizontal, 24)
                    .padding(.top, 8)

                ScrollView {
                    VStack(spacing: 28) {
                        heroSection
                        featureList
                    }
                    .padding(.horizontal, 24)
                    .padding(.top, 32)
                    .padding(.bottom, 24)
                }

                bottomActions
                    .padding(.horizontal, 24)
                    .padding(.bottom, 36)
            }
        }
    }

    // MARK: - Header

    private var headerBar: some View {
        HStack {
            Text("NOTIFICATION SETTING")
                .font(.system(size: 11, weight: .medium))
                .foregroundStyle(Color.gray.opacity(0.55))
                .tracking(0.5)

            Spacer()

            Button("暂不开启") {
                enterHome()
            }
            .font(.system(size: 14))
            .foregroundStyle(Color.gray.opacity(0.55))
        }
    }

    // MARK: - Hero

    private var heroSection: some View {
        VStack(spacing: 20) {
            bellIcon

            Text("开启到期健康推送")
                .font(.system(size: 24, weight: .bold))
                .foregroundStyle(Color(red: 0.1, green: 0.15, blue: 0.3))

            Text("当物品临近保质期极值时，我们将通过服务自动向您的微信直接推送提醒信息。")
                .font(.system(size: 14))
                .foregroundStyle(Color.gray.opacity(0.65))
                .multilineTextAlignment(.center)
                .lineSpacing(5)
                .padding(.horizontal, 8)
        }
    }

    private var bellIcon: some View {
        ZStack(alignment: .bottomTrailing) {
            Circle()
                .fill(.white)
                .frame(width: 120, height: 120)
                .shadow(color: .black.opacity(0.06), radius: 12, y: 4)

            Text("🔔")
                .font(.system(size: 56))

            Circle()
                .fill(Color(red: 0.2, green: 0.75, blue: 0.4))
                .frame(width: 28, height: 28)
                .overlay {
                    Image(systemName: "checkmark")
                        .font(.system(size: 12, weight: .bold))
                        .foregroundStyle(.white)
                }
                .offset(x: 6, y: 6)
        }
        .frame(width: 120, height: 120)
    }

    // MARK: - Features

    private var featureList: some View {
        VStack(spacing: 14) {
            ForEach(features, id: \.text) { feature in
                FeatureCard(
                    emoji: feature.emoji,
                    systemIcon: feature.icon,
                    text: feature.text
                )
            }
        }
    }

    // MARK: - Bottom Actions

    private var bottomActions: some View {
        VStack(spacing: 18) {
            Button(action: enableNotification) {
                Text("立即开启到期提醒")
                    .font(.system(size: 17, weight: .semibold))
                    .foregroundStyle(.white)
                    .frame(maxWidth: .infinity)
                    .frame(height: 52)
                    .background(
                        RoundedRectangle(cornerRadius: 26, style: .continuous)
                            .fill(Color(red: 0.15, green: 0.45, blue: 0.95))
                            .shadow(color: Color(red: 0.15, green: 0.45, blue: 0.95).opacity(0.35), radius: 10, y: 4)
                    )
            }

            Button("暂时跳过，进App体验") {
                enterHome()
            }
            .font(.system(size: 15))
            .foregroundStyle(Color(red: 0.35, green: 0.4, blue: 0.48))
        }
    }

    // MARK: - Actions

    private func enableNotification() {
        // TODO: 接入微信订阅消息 / 推送授权 API
        userManager.completeOnboarding(notificationEnabled: true)
    }

    private func enterHome() {
        userManager.completeOnboarding(notificationEnabled: false)
    }
}

// MARK: - Feature Card

private struct FeatureCard: View {
    let emoji: String?
    let systemIcon: String
    let text: String

    var body: some View {
        HStack(spacing: 14) {
            ZStack {
                RoundedRectangle(cornerRadius: 10, style: .continuous)
                    .fill(Color(red: 0.96, green: 0.97, blue: 0.99))
                    .frame(width: 40, height: 40)

                if let emoji {
                    Text(emoji)
                        .font(.system(size: 20))
                } else {
                    Image(systemName: systemIcon)
                        .font(.system(size: 18))
                        .foregroundStyle(Color(red: 0.2, green: 0.45, blue: 0.85))
                }
            }

            Text(text)
                .font(.system(size: 15))
                .foregroundStyle(Color(red: 0.2, green: 0.25, blue: 0.35))

            Spacer()
        }
        .padding(.horizontal, 16)
        .padding(.vertical, 16)
        .background(
            RoundedRectangle(cornerRadius: 14, style: .continuous)
                .fill(.white)
                .shadow(color: .black.opacity(0.04), radius: 6, y: 2)
        )
    }
}

#Preview {
    NotificationSettingView()
        .appPreviewEnvironments(loggedIn: true)
}
