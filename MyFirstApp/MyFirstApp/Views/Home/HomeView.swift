//
//  HomeView.swift
//  MyFirstApp
//

import SwiftUI

struct HomeView: View {
    @Environment(UserManager.self) private var userManager
    @Environment(ItemStore.self) private var itemStore
    @Environment(TabRouter.self) private var tabRouter
    @State private var viewModel = HomeViewModel()
    @State private var selectedItem: ExpiryItem?
    @State private var homePath = NavigationPath()
    @State private var showAddSheet = false

    private var displayName: String {
        let nickname = userManager.currentUser?.nickname ?? "用户"
        return nickname == "微信用户" ? "小明" : nickname
    }

    var body: some View {
        NavigationStack(path: $homePath) {
            VStack(spacing: 0) {
                headerSection
                    .padding(.horizontal, 16)
                    .padding(.top, 8)
                    .padding(.bottom, 12)
                    .background(Color(red: 0.95, green: 0.96, blue: 0.98))

                ScrollView {
                    VStack(spacing: 16) {
                        familyCard
                        summarySection
                        if let alert = viewModel.urgentAlert {
                            urgentAlertCard(alert)
                        }
                        recentSection
                    }
                    .padding(.horizontal, 16)
                    .padding(.bottom, 24)
                }
            }
            .background(Color(red: 0.95, green: 0.96, blue: 0.98).ignoresSafeArea())
            .navigationDestination(item: $selectedItem) { item in
                ItemDetailView(item: item)
            }
            .navigationDestination(for: HomeRoute.self) { route in
                switch route {
                case .notifications:
                    NotificationStreamView()
                case .familyCollaboration:
                    FamilyCollaborationView(path: $homePath)
                }
            }
            .navigationDestination(for: ProfileRoute.self) { route in
                ProfileRouteNavigation.destination(for: route, path: $homePath)
            }
        }
        .sheet(isPresented: $showAddSheet) {
            AddItemView(itemStore: itemStore)
                .environment(itemStore)
        }
        .onAppear {
            viewModel.loadDisplayData()
        }
        .onChange(of: itemStore.items.count) { _, _ in
            viewModel.loadDisplayData()
        }
        .onChange(of: showAddSheet) { _, isShowing in
            if !isShowing {
                itemStore.pendingAddPrefill = nil
            }
        }
    }

    // MARK: - Header

    private var headerSection: some View {
        HStack(alignment: .top) {
            VStack(alignment: .leading, spacing: 4) {
                Text("SUMMARY")
                    .font(.system(size: 11, weight: .semibold))
                    .foregroundStyle(Color(red: 0.2, green: 0.45, blue: 0.95))
                    .tracking(0.5)

                Text("别过期啦")
                    .font(.system(size: 28, weight: .bold))
                    .foregroundStyle(Color(red: 0.08, green: 0.1, blue: 0.18))
            }

            Spacer()

            HStack(spacing: 10) {
                HeaderIconButton(
                    icon: "bell.fill",
                    background: .white,
                    iconColor: Color(red: 0.2, green: 0.2, blue: 0.25),
                    showBadge: true,
                    action: { homePath.append(HomeRoute.notifications) }
                )

                HeaderIconButton(
                    icon: "plus",
                    background: Color(red: 0.2, green: 0.45, blue: 0.95),
                    iconColor: .white,
                    action: { showAddSheet = true }
                )

                HeaderIconButton(
                    text: String(displayName.prefix(1)),
                    background: Color(red: 0.75, green: 0.7, blue: 0.95),
                    iconColor: Color(red: 0.35, green: 0.3, blue: 0.65),
                    action: { tabRouter.openProfile() }
                )
            }
        }
    }

    // MARK: - Family Card

    private var familyCard: some View {
        ZStack(alignment: .topTrailing) {
            VStack(alignment: .leading, spacing: 0) {
                Text("\(viewModel.greeting)，\(displayName) 👋")
                    .font(.system(size: 14))
                    .foregroundStyle(.white.opacity(0.88))
                    .padding(.bottom, 14)

                familyTitleText
                    .padding(.bottom, 16)

                Rectangle()
                    .fill(.white.opacity(0.18))
                    .frame(height: 1)
                    .padding(.bottom, 16)

                HStack {
                    HStack(spacing: -10) {
                        ForEach(viewModel.familyMembers) { member in
                            MemberAvatar(member: member)
                        }

                        DashedAddButton {
                            homePath.append(HomeRoute.familyCollaboration)
                        }
                    }

                    Spacer()

                    Button {
                        homePath.append(HomeRoute.familyCollaboration)
                    } label: {
                        HStack(spacing: 4) {
                            Text("协作云看护")
                            Image(systemName: "chevron.right")
                                .font(.system(size: 11, weight: .semibold))
                        }
                        .font(.system(size: 13, weight: .medium))
                        .foregroundStyle(.white.opacity(0.92))
                    }
                    .buttonStyle(.plain)
                }
            }
            .padding(20)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(
                RoundedRectangle(cornerRadius: 22, style: .continuous)
                    .fill(familyCardGradient)
                    .shadow(
                        color: FamilyCardColors.shadow.opacity(0.42),
                        radius: 14,
                        y: 8
                    )
            )

            Text("钻石家庭版")
                .font(.system(size: 11, weight: .semibold))
                .foregroundStyle(.white.opacity(0.95))
                .padding(.horizontal, 12)
                .padding(.vertical, 6)
                .background(
                    Capsule()
                        .fill(.white.opacity(0.18))
                        .overlay(Capsule().stroke(.white.opacity(0.25), lineWidth: 1))
                )
                .padding(16)
        }
    }

    private var familyTitleText: some View {
        (
            Text("\(displayName)的家 • ")
                .foregroundStyle(.white) +
            Text("\(viewModel.guardianCount)位")
                .foregroundStyle(FamilyCardColors.highlight) +
            Text(" 监护人")
                .foregroundStyle(.white)
        )
        .font(.system(size: 20, weight: .bold))
    }

    /// 原型色：左上 #4A69FF → 右下 #7B22FF，135° 渐变
    private var familyCardGradient: LinearGradient {
        LinearGradient(
            colors: [FamilyCardColors.gradientStart, FamilyCardColors.gradientEnd],
            startPoint: .topLeading,
            endPoint: .bottomTrailing
        )
    }

    // MARK: - Summary

    private var summarySection: some View {
        VStack(spacing: 14) {
            HStack {
                HStack(spacing: 6) {
                    Text("✨")
                        .font(.system(size: 14))
                    Text("SUMMARY 今日概览")
                        .font(.system(size: 15, weight: .semibold))
                        .foregroundStyle(Color(red: 0.15, green: 0.18, blue: 0.28))
                }

                Spacer()

                Text("基准 \(viewModel.baseDateText)")
                    .font(.system(size: 12))
                    .foregroundStyle(.secondary)
            }

            HStack(spacing: 0) {
                SummaryStatCell(
                    title: "已过期",
                    count: viewModel.expiredCount,
                    background: Color(red: 1.0, green: 0.93, blue: 0.93),
                    textColor: Color(red: 0.85, green: 0.25, blue: 0.3)
                )

                Divider()
                    .frame(height: 48)
                    .opacity(0.3)

                SummaryStatCell(
                    title: "临期关注",
                    count: viewModel.warningCount,
                    background: Color(red: 1.0, green: 0.97, blue: 0.88),
                    textColor: Color(red: 0.75, green: 0.5, blue: 0.1)
                )

                Divider()
                    .frame(height: 48)
                    .opacity(0.3)

                SummaryStatCell(
                    title: "状态优秀",
                    count: viewModel.safeCount,
                    background: Color(red: 0.9, green: 0.97, blue: 0.92),
                    textColor: Color(red: 0.2, green: 0.65, blue: 0.4)
                )
            }
            .padding(.vertical, 4)
        }
        .padding(16)
        .background(
            RoundedRectangle(cornerRadius: 18, style: .continuous)
                .fill(.white)
                .shadow(color: .black.opacity(0.04), radius: 8, y: 3)
        )
    }

    // MARK: - Urgent Alert

    private func urgentAlertCard(_ alert: UrgentAlert) -> some View {
        Button {
            if let item = itemStore.items.first(where: { $0.name == alert.itemName }) {
                selectedItem = item
            }
        } label: {
            HStack(spacing: 0) {
                RoundedRectangle(cornerRadius: 2)
                    .fill(Color(red: 0.9, green: 0.25, blue: 0.3))
                    .frame(width: 4)

                HStack(alignment: .top, spacing: 12) {
                    VStack(alignment: .leading, spacing: 8) {
                        HStack(spacing: 6) {
                            Image(systemName: "exclamationmark.circle.fill")
                                .font(.system(size: 14))
                                .foregroundStyle(Color(red: 0.9, green: 0.25, blue: 0.3))

                            Text("紧急到期预警")
                                .font(.system(size: 13, weight: .semibold))
                                .foregroundStyle(Color(red: 0.9, green: 0.25, blue: 0.3))
                        }

                        Text(alert.title)
                            .font(.system(size: 15, weight: .bold))
                            .foregroundStyle(Color(red: 0.1, green: 0.12, blue: 0.2))
                            .multilineTextAlignment(.leading)

                        Text("妥善存放在 \(alert.location) • \(alert.advice)")
                            .font(.system(size: 12))
                            .foregroundStyle(.secondary)
                            .multilineTextAlignment(.leading)
                    }

                    Spacer()

                    Image(systemName: "chevron.right")
                        .font(.system(size: 13, weight: .semibold))
                        .foregroundStyle(.secondary)
                }
                .padding(.leading, 14)
                .padding(.trailing, 16)
                .padding(.vertical, 16)
            }
            .background(
                RoundedRectangle(cornerRadius: 16, style: .continuous)
                    .fill(.white)
                    .shadow(color: .black.opacity(0.04), radius: 6, y: 2)
            )
        }
        .buttonStyle(.plain)
    }

    // MARK: - Recent List

    private var recentSection: some View {
        VStack(spacing: 12) {
            HStack {
                Text("近期录入随手记")
                    .font(.system(size: 16, weight: .semibold))
                    .foregroundStyle(Color(red: 0.1, green: 0.12, blue: 0.2))

                Spacer()

                Button {} label: {
                    Text("查看全部 →")
                        .font(.system(size: 13))
                        .foregroundStyle(Color(red: 0.2, green: 0.45, blue: 0.95))
                }
            }

            VStack(spacing: 10) {
                ForEach(viewModel.recentItems.prefix(3)) { item in
                    Button {
                        selectedItem = item
                    } label: {
                        RecentItemCard(item: item)
                    }
                    .buttonStyle(.plain)
                }
            }
        }
    }
}

// MARK: - Family Card Colors

private enum FamilyCardColors {
    ///rgb(34, 67, 230) 皇家蓝
    static let gradientStart = Color(red: 0.133, green: 0.263, blue: 0.902)
    ///rgb(64, 13, 183) 深紫
    static let gradientEnd = Color(red: 0.48, green: 0.13, blue: 1.0)
    /// #F9E03B 数量高亮黄
    static let highlight = Color(red: 0.98, green: 0.88, blue: 0.23)
    static let shadow = Color(red: 0.40, green: 0.12, blue: 0.85)
}

// MARK: - Header Icon Button

private struct HeaderIconButton: View {
    let icon: String?
    let text: String?
    let background: Color
    let iconColor: Color
    var showBadge = false
    var action: (() -> Void)?

    init(icon: String, background: Color, iconColor: Color, showBadge: Bool = false, action: (() -> Void)? = nil) {
        self.icon = icon
        self.text = nil
        self.background = background
        self.iconColor = iconColor
        self.showBadge = showBadge
        self.action = action
    }

    init(text: String, background: Color, iconColor: Color, action: (() -> Void)? = nil) {
        self.icon = nil
        self.text = text
        self.background = background
        self.iconColor = iconColor
        self.action = action
    }

    var body: some View {
        Button {
            action?()
        } label: {
            ZStack {
                Circle()
                    .fill(background)
                    .frame(width: 40, height: 40)
                    .shadow(color: .black.opacity(0.06), radius: 4, y: 2)

                if let icon {
                    Image(systemName: icon)
                        .font(.system(size: 16, weight: .medium))
                        .foregroundStyle(iconColor)
                } else if let text {
                    Text(text)
                        .font(.system(size: 15, weight: .semibold))
                        .foregroundStyle(iconColor)
                }

                if showBadge {
                    Circle()
                        .fill(.red)
                        .frame(width: 8, height: 8)
                        .offset(x: 6, y: -6)
                }
            }
        }
        .buttonStyle(.plain)
    }
}

// MARK: - Member Avatar

private struct MemberAvatar: View {
    let member: FamilyMember

    var body: some View {
        Text(member.shortName)
            .font(.system(size: 14, weight: .bold))
            .foregroundStyle(.white)
            .frame(width: 38, height: 38)
            .background(Circle().fill(member.color))
            .overlay(Circle().stroke(.white.opacity(0.85), lineWidth: 2.5))
            .shadow(color: member.color.opacity(0.4), radius: 4, y: 2)
    }
}

private struct DashedAddButton: View {
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            Circle()
                .fill(.white.opacity(0.12))
                .frame(width: 38, height: 38)
                .overlay {
                    Circle()
                        .strokeBorder(style: StrokeStyle(lineWidth: 1.5, dash: [4, 3]))
                        .foregroundStyle(.white.opacity(0.65))
                }
                .overlay {
                    Image(systemName: "plus")
                        .font(.system(size: 14, weight: .semibold))
                        .foregroundStyle(.white.opacity(0.92))
                }
        }
        .buttonStyle(.plain)
    }
}

// MARK: - Summary Stat Cell

private struct SummaryStatCell: View {
    let title: String
    let count: Int
    let background: Color
    let textColor: Color

    var body: some View {
        VStack(spacing: 6) {
            Text(title)
                .font(.system(size: 12))
                .foregroundStyle(.secondary)

            HStack(alignment: .lastTextBaseline, spacing: 2) {
                Text("\(count)")
                    .font(.system(size: 26, weight: .bold))
                    .foregroundStyle(textColor)
                Text("件")
                    .font(.system(size: 13))
                    .foregroundStyle(textColor.opacity(0.8))
            }
        }
        .frame(maxWidth: .infinity)
        .padding(.vertical, 12)
        .background(
            RoundedRectangle(cornerRadius: 12, style: .continuous)
                .fill(background)
                .padding(.horizontal, 4)
        )
    }
}

// MARK: - Recent Item Card

private struct RecentItemCard: View {
    let item: ExpiryItem

    var body: some View {
        HStack(spacing: 14) {
            ZStack {
                Circle()
                    .fill(Color(red: 0.96, green: 0.97, blue: 0.99))
                    .frame(width: 48, height: 48)

                Text(item.emoji)
                    .font(.system(size: 24))
            }

            VStack(alignment: .leading, spacing: 5) {
                Text(item.name)
                    .font(.system(size: 15, weight: .semibold))
                    .foregroundStyle(Color(red: 0.1, green: 0.12, blue: 0.2))

                Text(item.subtitle)
                    .font(.system(size: 12))
                    .foregroundStyle(.secondary)
                    .lineLimit(2)
            }

            Spacer(minLength: 8)

            Text(item.badgeText)
                .font(.system(size: 11, weight: .semibold))
                .foregroundStyle(item.status.color)
                .padding(.horizontal, 10)
                .padding(.vertical, 6)
                .background(
                    Capsule()
                        .fill(item.status.badgeBackground)
                )
        }
        .padding(14)
        .background(
            RoundedRectangle(cornerRadius: 16, style: .continuous)
                .fill(.white)
                .shadow(color: .black.opacity(0.04), radius: 6, y: 2)
        )
    }
}

#Preview {
    HomeView()
        .appPreviewEnvironments(loggedIn: true, completedOnboarding: true)
}
