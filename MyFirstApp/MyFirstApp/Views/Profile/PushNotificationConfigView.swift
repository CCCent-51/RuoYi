//
//  PushNotificationConfigView.swift
//  MyFirstApp
//

import SwiftUI

struct PushNotificationConfigView: View {
    @Environment(\.dismiss) private var dismiss
    @Environment(UserManager.self) private var userManager
    @Binding var path: NavigationPath

    @State private var urgent1Day = true
    @State private var alert3Days = true
    @State private var regular7Days = true
    @State private var wechatChannel = true
    @State private var smsChannel = false
    @State private var showSavedToast = false
    @State private var showDiamondAlert = false

    private let primaryBlue = Color(red: 0.2, green: 0.45, blue: 0.95)
    private let pageBackground = Color(red: 0.96, green: 0.97, blue: 0.99)
    private let cardRadius: CGFloat = 16
    private let isDiamondMember = false

    var body: some View {
        VStack(spacing: 0) {
            ScrollView {
                VStack(alignment: .leading, spacing: 20) {
                    techDescriptionCard
                    cycleSection
                    channelSection
                }
                .padding(.horizontal, 20)
                .padding(.top, 12)
                .padding(.bottom, 24)
            }
            .scrollBounceBehavior(.basedOnSize)

            saveButton
                .padding(.horizontal, 20)
                .padding(.top, 8)
                .padding(.bottom, 20)
                .background(pageBackground)
        }
        .background(pageBackground.ignoresSafeArea())
        .navigationTitle("到期微信推送开关")
        .navigationBarTitleDisplayMode(.inline)
        .toolbar(.hidden, for: .tabBar)
        .overlay(alignment: .top) {
            if showSavedToast {
                savedToast
                    .transition(.move(edge: .top).combined(with: .opacity))
                    .padding(.top, 8)
            }
        }
        .animation(.spring(response: 0.35, dampingFraction: 0.8), value: showSavedToast)
        .alert("钻石家庭卡专属", isPresented: $showDiamondAlert) {
            Button("升级购买") {
                path.append(ProfileRoute.upgrade)
            }
            Button("取消", role: .cancel) {}
        } message: {
            Text("短信辅助推送仅限钻石大家庭卡会员使用，升级后即可开启。")
        }
    }

    // MARK: - Tech Description

    private var techDescriptionCard: some View {
        VStack(alignment: .leading, spacing: 10) {
            Text("微信通知联动技术说明")
                .font(.system(size: 14, weight: .semibold))
                .foregroundStyle(Color(red: 0.08, green: 0.1, blue: 0.18))

            Text("本系统采用微信公众号原生模版消息体系，您可根据不同食品临期特性，自定义推送频率与终端渠道。")
                .font(.system(size: 13))
                .foregroundStyle(Color(red: 0.35, green: 0.38, blue: 0.45))
                .lineSpacing(4)
        }
        .padding(16)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(
            RoundedRectangle(cornerRadius: cardRadius, style: .continuous)
                .fill(Color(red: 0.94, green: 0.95, blue: 0.97))
                .overlay(
                    RoundedRectangle(cornerRadius: cardRadius, style: .continuous)
                        .stroke(Color(red: 0.78, green: 0.8, blue: 0.84), lineWidth: 1)
                )
        )
    }

    // MARK: - Sections

    private var cycleSection: some View {
        VStack(alignment: .leading, spacing: 10) {
            sectionHeader("推送周期设定")

            VStack(spacing: 0) {
                PushToggleRow(
                    title: "提前 1 天极度紧急推送",
                    subtitle: "已开封或保质极短的酸奶等",
                    isOn: $urgent1Day
                )
                PushRowDivider()
                PushToggleRow(
                    title: "提前 3 天临期关注推送",
                    subtitle: "零食、可乐、宠物罐头等",
                    isOn: $alert3Days
                )
                PushRowDivider()
                PushToggleRow(
                    title: "提前 7 天常规整理推送",
                    subtitle: "常温猫粮、阴凉中药盒罐等",
                    isOn: $regular7Days
                )
            }
            .pushCardStyle(radius: cardRadius)
        }
    }

    private var channelSection: some View {
        VStack(alignment: .leading, spacing: 10) {
            sectionHeader("推送终端渠道")

            VStack(spacing: 0) {
                PushToggleRow(
                    title: "微信公众号服务通知 (WeChat App)",
                    subtitle: "微信置顶高保真对话框模版卡片",
                    isOn: $wechatChannel
                )
                PushRowDivider()
                PushToggleRow(
                    title: "运营商短信辅助 (SMS)",
                    subtitle: "针对独居老人，仅限开售钻石家庭包享有",
                    isOn: smsBinding
                )
            }
            .pushCardStyle(radius: cardRadius)
        }
    }

    private var smsBinding: Binding<Bool> {
        Binding(
            get: { smsChannel },
            set: { newValue in
                if newValue && !isDiamondMember {
                    showDiamondAlert = true
                } else {
                    smsChannel = newValue
                }
            }
        )
    }

    // MARK: - Save

    private var saveButton: some View {
        Button(action: saveConfiguration) {
            Text("保存推送配置方案")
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
    }

    private var savedToast: some View {
        HStack(spacing: 8) {
            Image(systemName: "checkmark.circle.fill")
                .foregroundStyle(Color(red: 0.18, green: 0.68, blue: 0.42))
            Text("推送配置已保存")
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

    private func sectionHeader(_ title: String) -> some View {
        Text(title)
            .font(.system(size: 14, weight: .semibold))
            .foregroundStyle(Color(red: 0.08, green: 0.1, blue: 0.18))
            .padding(.leading, 4)
    }

    private func saveConfiguration() {
        // TODO: 接入后端保存推送配置 API
        userManager.updateNotificationEnabled(wechatChannel)
        showSavedToast = true
        DispatchQueue.main.asyncAfter(deadline: .now() + 1.2) {
            showSavedToast = false
            dismiss()
        }
    }
}

// MARK: - Toggle Row

private struct PushToggleRow: View {
    let title: String
    let subtitle: String
    @Binding var isOn: Bool

    var body: some View {
        HStack(alignment: .center, spacing: 12) {
            VStack(alignment: .leading, spacing: 4) {
                Text(title)
                    .font(.system(size: 14, weight: .medium))
                    .foregroundStyle(Color(red: 0.08, green: 0.1, blue: 0.18))
                    .multilineTextAlignment(.leading)

                Text(subtitle)
                    .font(.system(size: 12))
                    .foregroundStyle(Color(red: 0.5, green: 0.53, blue: 0.58))
                    .multilineTextAlignment(.leading)
            }

            Spacer(minLength: 8)

            Toggle("", isOn: $isOn)
                .labelsHidden()
                .tint(Color(red: 0.18, green: 0.68, blue: 0.42))
        }
        .padding(.horizontal, 16)
        .padding(.vertical, 14)
    }
}

private struct PushRowDivider: View {
    var body: some View {
        Divider()
            .overlay(Color(red: 0.9, green: 0.91, blue: 0.93))
            .padding(.leading, 16)
    }
}

private extension View {
    func pushCardStyle(radius: CGFloat) -> some View {
        background(
            RoundedRectangle(cornerRadius: radius, style: .continuous)
                .fill(.white)
                .overlay(
                    RoundedRectangle(cornerRadius: radius, style: .continuous)
                        .stroke(Color(red: 0.88, green: 0.9, blue: 0.93), lineWidth: 1)
                )
        )
    }
}

#Preview {
    NavigationStack {
        PushNotificationConfigView(path: .constant(NavigationPath()))
    }
    .appPreviewEnvironments(loggedIn: true, completedOnboarding: true)
}
