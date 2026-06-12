//
//  ProfileView.swift
//  MyFirstApp
//

import SwiftUI

struct ProfileView: View {
    @Environment(UserManager.self) private var userManager
    @Environment(FamilyStore.self) private var familyStore
    @Environment(TabRouter.self) private var tabRouter
    @State private var path = NavigationPath()

    private let primaryBlue = Color(red: 0.2, green: 0.45, blue: 0.95)
    private let pageBackground = Color(red: 0.96, green: 0.97, blue: 0.99)
    private let cardRadius: CGFloat = 20

    private var displayName: String {
        userManager.currentUser?.nickname ?? "用户"
    }

    var body: some View {
        NavigationStack(path: $path) {
            VStack(spacing: 0) {
                headerSection
                    .padding(.horizontal, 20)
                    .padding(.top, 8)
                    .padding(.bottom, 14)
                    .background(pageBackground)

                ScrollView {
                    VStack(spacing: 16) {
                        profileCard
                        membershipCard
                        appInfoCard
                        logoutButton
                    }
                    .padding(.horizontal, 20)
                    .padding(.top, 4)
                    .padding(.bottom, 28)
                }
                .scrollBounceBehavior(.basedOnSize)
            }
            .background(pageBackground.ignoresSafeArea())
            .navigationDestination(for: ProfileRoute.self) { route in
                ProfileRouteNavigation.destination(for: route, path: $path)
            }
        }
        .onAppear(perform: applyPendingProfileRoute)
        .onChange(of: tabRouter.pendingProfileRoute) { _, _ in
            applyPendingProfileRoute()
        }
    }

    private func applyPendingProfileRoute() {
        if let route = tabRouter.consumeProfileRoute() {
            path.append(route)
        }
    }

    // MARK: - Header

    private var headerSection: some View {
        VStack(alignment: .leading, spacing: 6) {
            Text("MY ACCOUNT")
                .font(.system(size: 11, weight: .semibold))
                .foregroundStyle(primaryBlue)
                .tracking(0.8)

            Text("个人档案")
                .font(.system(size: 30, weight: .bold))
                .foregroundStyle(Color(red: 0.06, green: 0.08, blue: 0.16))
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }

    // MARK: - Profile Card

    private var profileCard: some View {
        ZStack(alignment: .topTrailing) {
            HStack(alignment: .center, spacing: 14) {
                Text(String(displayName.prefix(1)))
                    .font(.system(size: 24, weight: .bold))
                    .foregroundStyle(.white)
                    .frame(width: 58, height: 58)
                    .background(Circle().fill(primaryBlue))

                VStack(alignment: .leading, spacing: 8) {
                    Text("\(displayName)（超级管理员）")
                        .font(.system(size: 17, weight: .bold))
                        .foregroundStyle(Color(red: 0.08, green: 0.1, blue: 0.18))
                        .lineLimit(1)

                    Text("绑定微信：You***duo")
                        .font(.system(size: 13))
                        .foregroundStyle(Color(red: 0.45, green: 0.48, blue: 0.55))
                }

                Spacer(minLength: 72)
            }
            .padding(18)

            Text("普通会员")
                .font(.system(size: 11, weight: .medium))
                .foregroundStyle(Color(red: 0.45, green: 0.48, blue: 0.55))
                .padding(.horizontal, 10)
                .padding(.vertical, 5)
                .background(
                    Capsule()
                        .stroke(Color(red: 0.82, green: 0.84, blue: 0.88), lineWidth: 1)
                )
                .padding(.top, 18)
                .padding(.trailing, 18)
        }
        .profileCardStyle(radius: cardRadius)
    }

    // MARK: - Membership Card

    private var membershipCard: some View {
        VStack(spacing: 0) {
            ProfileMenuRow(
                icon: "crown",
                iconColor: Color(red: 0.95, green: 0.68, blue: 0.18),
                title: "升级购买钻石大家庭卡",
                trailing: "查看优惠 ->",
                action: { path.append(ProfileRoute.upgrade) }
            )

            ProfileRowDivider()

            ProfileMenuRow(
                icon: "bell",
                iconColor: primaryBlue,
                title: "微信扫码到期通知渠道",
                trailing: userManager.notificationEnabled ? "已绑定微信 ->" : "去绑定 ->",
                action: { path.append(ProfileRoute.pushConfig) }
            )

            ProfileRowDivider()

            ProfileMenuRow(
                icon: "person.2",
                iconColor: Color(red: 0.18, green: 0.68, blue: 0.42),
                title: "家庭成员云协作设置",
                trailing: "\(familyStore.members.count)个成员在看护 ->",
                action: { path.append(ProfileRoute.familyCollaboration) }
            )
        }
        .profileCardStyle(radius: cardRadius)
    }

    // MARK: - App Info Card

    private var appInfoCard: some View {
        VStack(spacing: 0) {
            ProfileMenuRow(
                icon: "info.circle",
                iconColor: primaryBlue,
                title: "关于 别过期啦 APP",
                trailing: "v2.4.0 稳定版 ->",
                action: { path.append(ProfileRoute.aboutApp) }
            )

            ProfileRowDivider()

            ProfileMenuRow(
                icon: "envelope",
                iconColor: Color(red: 0.55, green: 0.58, blue: 0.62),
                title: "客户信誉反馈和技术支持",
                trailing: "联系我们 ->",
                action: { path.append(ProfileRoute.contactUs) }
            )
        }
        .profileCardStyle(radius: cardRadius)
    }

    // MARK: - Logout

    private var logoutButton: some View {
        Button {
            userManager.logout()
        } label: {
            HStack(spacing: 10) {
                Image(systemName: "rectangle.portrait.and.arrow.right")
                    .font(.system(size: 16, weight: .medium))

                Text("注销退出微信安全授权")
                    .font(.system(size: 15, weight: .medium))
            }
            .foregroundStyle(Color(red: 0.88, green: 0.28, blue: 0.3))
            .frame(maxWidth: .infinity)
            .padding(.vertical, 16)
            .background(
                RoundedRectangle(cornerRadius: cardRadius, style: .continuous)
                    .fill(Color(red: 1.0, green: 0.95, blue: 0.95))
                    .overlay(
                        RoundedRectangle(cornerRadius: cardRadius, style: .continuous)
                            .stroke(Color(red: 0.98, green: 0.88, blue: 0.88), lineWidth: 1)
                    )
            )
        }
        .buttonStyle(.plain)
        .padding(.top, 4)
    }
}

// MARK: - Menu Row

private struct ProfileMenuRow: View {
    let icon: String
    let iconColor: Color
    let title: String
    let trailing: String
    var action: (() -> Void)?

    var body: some View {
        Button {
            action?()
        } label: {
            HStack(alignment: .center, spacing: 12) {
                ZStack {
                    RoundedRectangle(cornerRadius: 8, style: .continuous)
                        .fill(iconColor.opacity(0.1))
                        .frame(width: 32, height: 32)

                    Image(systemName: icon)
                        .font(.system(size: 16, weight: .medium))
                        .foregroundStyle(iconColor)
                }

                Text(title)
                    .font(.system(size: 15))
                    .foregroundStyle(Color(red: 0.08, green: 0.1, blue: 0.18))
                    .lineLimit(2)
                    .multilineTextAlignment(.leading)
                    .frame(maxWidth: .infinity, alignment: .leading)

                Text(trailing)
                    .font(.system(size: 12))
                    .foregroundStyle(Color(red: 0.55, green: 0.58, blue: 0.62))
                    .lineLimit(1)
                    .fixedSize(horizontal: true, vertical: false)
            }
            .padding(.horizontal, 16)
            .padding(.vertical, 15)
            .frame(minHeight: 56)
        }
        .buttonStyle(.plain)
    }
}

// MARK: - Divider

private struct ProfileRowDivider: View {
    var body: some View {
        Divider()
            .overlay(Color(red: 0.9, green: 0.91, blue: 0.93))
            .padding(.leading, 60)
    }
}

// MARK: - Card Style

private extension View {
    func profileCardStyle(radius: CGFloat) -> some View {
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
    ProfileView()
        .appPreviewEnvironments(loggedIn: true, completedOnboarding: true)
}
