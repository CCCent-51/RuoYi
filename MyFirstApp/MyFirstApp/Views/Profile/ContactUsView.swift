//
//  ContactUsView.swift
//  MyFirstApp
//

import SwiftUI

struct ContactUsView: View {
    @State private var feedbackText = ""
    @State private var contactEmail = ""
    @State private var showSubmittedToast = false

    private let primaryBlue = Color(red: 0.2, green: 0.45, blue: 0.95)
    private let pageBackground = Color(red: 0.96, green: 0.97, blue: 0.99)
    private let cardRadius: CGFloat = 18

    var body: some View {
        VStack(spacing: 0) {
            ScrollView {
                VStack(spacing: 16) {
                    introCard
                    channelCard
                    feedbackCard
                }
                .padding(.horizontal, 20)
                .padding(.top, 12)
                .padding(.bottom, 24)
            }
            .scrollBounceBehavior(.basedOnSize)

            submitButton
                .padding(.horizontal, 20)
                .padding(.top, 8)
                .padding(.bottom, 20)
                .background(pageBackground)
        }
        .background(pageBackground.ignoresSafeArea())
        .navigationTitle("联系我们")
        .navigationBarTitleDisplayMode(.inline)
        .toolbar(.hidden, for: .tabBar)
        .overlay(alignment: .top) {
            if showSubmittedToast {
                submittedBanner
                    .transition(.move(edge: .top).combined(with: .opacity))
                    .padding(.top, 8)
            }
        }
        .animation(.spring(response: 0.35, dampingFraction: 0.8), value: showSubmittedToast)
    }

    // MARK: - Intro

    private var introCard: some View {
        VStack(alignment: .leading, spacing: 10) {
            HStack(spacing: 8) {
                Image(systemName: "envelope.open")
                    .font(.system(size: 16))
                    .foregroundStyle(primaryBlue)

                Text("客户信誉反馈和技术支持")
                    .font(.system(size: 15, weight: .semibold))
                    .foregroundStyle(Color(red: 0.08, green: 0.1, blue: 0.18))
            }

            Text("如有产品建议、Bug 反馈或商务合作需求，欢迎通过以下渠道联系我们，工作日 09:00–18:00 内会尽快回复。")
                .font(.system(size: 13))
                .foregroundStyle(Color(red: 0.4, green: 0.43, blue: 0.48))
                .lineSpacing(4)
        }
        .padding(18)
        .frame(maxWidth: .infinity, alignment: .leading)
        .contactCardStyle(radius: cardRadius)
    }

    // MARK: - Channels

    private var channelCard: some View {
        VStack(spacing: 0) {
            ContactChannelRow(
                icon: "message.fill",
                iconColor: Color(red: 0.13, green: 0.75, blue: 0.38),
                title: "微信客服",
                subtitle: "别过期啦官方服务号",
                trailing: "xianqi_support"
            )
            ContactRowDivider()
            ContactChannelRow(
                icon: "envelope.fill",
                iconColor: primaryBlue,
                title: "技术支持邮箱",
                subtitle: "support@xianqi.app",
                trailing: "复制"
            )
            ContactRowDivider()
            ContactChannelRow(
                icon: "phone.fill",
                iconColor: Color(red: 0.18, green: 0.68, blue: 0.42),
                title: "客服热线",
                subtitle: "400-888-6688（工作日）",
                trailing: "拨打"
            )
        }
        .contactCardStyle(radius: cardRadius)
    }

    // MARK: - Feedback

    private var feedbackCard: some View {
        VStack(alignment: .leading, spacing: 14) {
            Text("快速反馈")
                .font(.system(size: 14, weight: .semibold))
                .foregroundStyle(Color(red: 0.08, green: 0.1, blue: 0.18))

            VStack(alignment: .leading, spacing: 8) {
                Text("联系邮箱（选填）")
                    .font(.system(size: 12))
                    .foregroundStyle(.secondary)

                TextField("your@email.com", text: $contactEmail)
                    .font(.system(size: 14))
                    .keyboardType(.emailAddress)
                    .textInputAutocapitalization(.never)
                    .padding(.horizontal, 14)
                    .padding(.vertical, 12)
                    .background(
                        RoundedRectangle(cornerRadius: 12, style: .continuous)
                            .fill(Color(red: 0.96, green: 0.97, blue: 0.99))
                    )
            }

            VStack(alignment: .leading, spacing: 8) {
                Text("问题描述")
                    .font(.system(size: 12))
                    .foregroundStyle(.secondary)

                TextEditor(text: $feedbackText)
                    .font(.system(size: 14))
                    .frame(minHeight: 120)
                    .padding(10)
                    .scrollContentBackground(.hidden)
                    .background(
                        RoundedRectangle(cornerRadius: 12, style: .continuous)
                            .fill(Color(red: 0.96, green: 0.97, blue: 0.99))
                    )
                    .overlay(alignment: .topLeading) {
                        if feedbackText.isEmpty {
                            Text("请描述您遇到的问题或建议…")
                                .font(.system(size: 14))
                                .foregroundStyle(.tertiary)
                                .padding(.horizontal, 14)
                                .padding(.vertical, 18)
                                .allowsHitTesting(false)
                        }
                    }
            }
        }
        .padding(18)
        .frame(maxWidth: .infinity, alignment: .leading)
        .contactCardStyle(radius: cardRadius)
    }

    // MARK: - Submit

    private var submitButton: some View {
        Button(action: submitFeedback) {
            Text("提交反馈")
                .font(.system(size: 17, weight: .semibold))
                .foregroundStyle(.white)
                .frame(maxWidth: .infinity)
                .frame(height: 52)
                .background(
                    RoundedRectangle(cornerRadius: 26, style: .continuous)
                        .fill(primaryBlue)
                        .shadow(color: primaryBlue.opacity(0.35), radius: 10, y: 4)
                )
        }
        .disabled(feedbackText.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty)
        .opacity(feedbackText.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty ? 0.55 : 1)
    }

    private var submittedBanner: some View {
        HStack(spacing: 8) {
            Image(systemName: "checkmark.circle.fill")
                .foregroundStyle(Color(red: 0.18, green: 0.68, blue: 0.42))
            Text("反馈已提交，感谢你的支持")
                .font(.system(size: 14, weight: .medium))
        }
        .foregroundStyle(Color(red: 0.08, green: 0.1, blue: 0.18))
        .padding(.horizontal, 16)
        .padding(.vertical, 10)
        .background(
            Capsule()
                .fill(.white)
                .shadow(color: .black.opacity(0.08), radius: 8, y: 4)
        )
    }

    private func submitFeedback() {
        // TODO: 接入后端反馈 API
        showSubmittedToast = true
        feedbackText = ""
        contactEmail = ""
        DispatchQueue.main.asyncAfter(deadline: .now() + 1.5) {
            showSubmittedToast = false
        }
    }
}

// MARK: - Channel Row

private struct ContactChannelRow: View {
    let icon: String
    let iconColor: Color
    let title: String
    let subtitle: String
    let trailing: String

    var body: some View {
        HStack(spacing: 12) {
            ZStack {
                RoundedRectangle(cornerRadius: 8, style: .continuous)
                    .fill(iconColor.opacity(0.1))
                    .frame(width: 36, height: 36)

                Image(systemName: icon)
                    .font(.system(size: 15))
                    .foregroundStyle(iconColor)
            }

            VStack(alignment: .leading, spacing: 3) {
                Text(title)
                    .font(.system(size: 14, weight: .medium))
                    .foregroundStyle(Color(red: 0.08, green: 0.1, blue: 0.18))

                Text(subtitle)
                    .font(.system(size: 12))
                    .foregroundStyle(.secondary)
            }

            Spacer()

            Text(trailing)
                .font(.system(size: 12, weight: .medium))
                .foregroundStyle(Color(red: 0.2, green: 0.45, blue: 0.95))
        }
        .padding(.horizontal, 16)
        .padding(.vertical, 14)
    }
}

private struct ContactRowDivider: View {
    var body: some View {
        Divider()
            .overlay(Color(red: 0.9, green: 0.91, blue: 0.93))
            .padding(.leading, 64)
    }
}

private extension View {
    func contactCardStyle(radius: CGFloat) -> some View {
        background(
            RoundedRectangle(cornerRadius: radius, style: .continuous)
                .fill(.white)
                .overlay(
                    RoundedRectangle(cornerRadius: radius, style: .continuous)
                        .stroke(Color(red: 0.88, green: 0.9, blue: 0.93), lineWidth: 1)
                )
                .shadow(color: .black.opacity(0.03), radius: 8, y: 3)
        )
    }
}

#Preview {
    NavigationStack {
        ContactUsView()
    }
    .appPreviewEnvironments(loggedIn: true, completedOnboarding: true)
}
