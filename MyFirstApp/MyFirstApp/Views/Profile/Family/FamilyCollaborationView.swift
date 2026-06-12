//
//  FamilyCollaborationView.swift
//  MyFirstApp
//

import SwiftUI

struct FamilyCollaborationView: View {
    @Environment(FamilyStore.self) private var familyStore
    @Binding var path: NavigationPath

    private let primaryBlue = Color(red: 0.2, green: 0.45, blue: 0.95)
    private let pageBackground = Color(red: 0.96, green: 0.97, blue: 0.99)
    private let gold = Color(red: 0.95, green: 0.68, blue: 0.18)
    private let cardRadius: CGFloat = 20

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 20) {
                pageHeader
                quotaCard
                guardianSection
                faqCard
                inviteButton
            }
            .padding(.horizontal, 20)
            .padding(.top, 8)
            .padding(.bottom, 32)
        }
        .scrollBounceBehavior(.basedOnSize)
        .background(pageBackground.ignoresSafeArea())
        .navigationTitle("我的大家庭")
        .navigationBarTitleDisplayMode(.inline)
        .toolbar(.hidden, for: .tabBar)
    }

    // MARK: - Header

    private var pageHeader: some View {
        HStack(alignment: .top) {
            VStack(alignment: .leading, spacing: 6) {
                Text("COLLABORATION")
                    .font(.system(size: 11, weight: .semibold))
                    .foregroundStyle(primaryBlue)
                    .tracking(0.8)

                Text("我的大家庭")
                    .font(.system(size: 28, weight: .bold))
                    .foregroundStyle(Color(red: 0.06, green: 0.08, blue: 0.16))
            }

            Spacer()

            Button {
                path.append(ProfileRoute.familyCommittee)
            } label: {
                Image(systemName: "person.badge.plus")
                    .font(.system(size: 18, weight: .medium))
                    .foregroundStyle(Color(red: 0.35, green: 0.38, blue: 0.45))
                    .frame(width: 44, height: 44)
                    .background(
                        Circle()
                            .fill(.white)
                            .shadow(color: .black.opacity(0.06), radius: 8, y: 3)
                    )
            }
            .buttonStyle(.plain)
        }
    }

    // MARK: - Quota Card

    private var quotaCard: some View {
        HStack(alignment: .center, spacing: 16) {
            VStack(alignment: .leading, spacing: 10) {
                Text("家庭席位限额")
                    .font(.system(size: 10, weight: .semibold))
                    .foregroundStyle(.white.opacity(0.85))
                    .padding(.horizontal, 10)
                    .padding(.vertical, 4)
                    .background(Capsule().fill(.white.opacity(0.15)))

                Text("协作看护家庭席位")
                    .font(.system(size: 17, weight: .bold))
                    .foregroundStyle(.white)

                Text("钻石家庭卡享有 8 位监护人最高权限，食品药品库随时同步。")
                    .font(.system(size: 12))
                    .foregroundStyle(.white.opacity(0.72))
                    .lineSpacing(3)
            }

            Spacer(minLength: 0)

            seatProgressRing
        }
        .padding(20)
        .background(
            RoundedRectangle(cornerRadius: cardRadius, style: .continuous)
                .fill(
                    LinearGradient(
                        colors: [
                            Color(red: 0.1, green: 0.12, blue: 0.22),
                            Color(red: 0.16, green: 0.14, blue: 0.28)
                        ],
                        startPoint: .topLeading,
                        endPoint: .bottomTrailing
                    )
                )
                .shadow(color: Color(red: 0.1, green: 0.12, blue: 0.22).opacity(0.35), radius: 14, y: 8)
        )
    }

    private var seatProgressRing: some View {
        let progress = Double(familyStore.usedSeats) / Double(familyStore.maxSeats)

        return ZStack {
            Circle()
                .stroke(.white.opacity(0.15), lineWidth: 5)
                .frame(width: 72, height: 72)

            Circle()
                .trim(from: 0, to: progress)
                .stroke(primaryBlue, style: StrokeStyle(lineWidth: 5, lineCap: .round))
                .frame(width: 72, height: 72)
                .rotationEffect(.degrees(-90))

            VStack(spacing: 0) {
                Text("\(familyStore.usedSeats)")
                    .font(.system(size: 22, weight: .bold))
                    .foregroundStyle(.white)
                Text("8 席")
                    .font(.system(size: 10))
                    .foregroundStyle(.white.opacity(0.7))
            }
        }
    }

    // MARK: - Guardian List

    private var guardianSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            HStack {
                Text("监护群英榜")
                    .font(.system(size: 13))
                    .foregroundStyle(.secondary)

                Spacer()

                Button {
                    path.append(ProfileRoute.familyCommittee)
                } label: {
                    Text("管理群权限 ->")
                        .font(.system(size: 13, weight: .medium))
                        .foregroundStyle(primaryBlue)
                }
            }
            .padding(.horizontal, 4)

            if familyStore.members.count <= 4 {
                HStack(spacing: 10) {
                    ForEach(familyStore.members) { member in
                        guardianCardButton(for: member)
                            .frame(maxWidth: .infinity)
                    }
                }
            } else {
                ScrollView(.horizontal, showsIndicators: false) {
                    HStack(spacing: 10) {
                        ForEach(familyStore.members) { member in
                            guardianCardButton(for: member)
                                .frame(width: 108)
                        }
                    }
                    .padding(.horizontal, 2)
                    .padding(.vertical, 4)
                }
            }
        }
    }

    private func guardianCardButton(for member: FamilyMember) -> some View {
        Button {
            path.append(ProfileRoute.memberDetail(member.id))
        } label: {
            GuardianHeroCard(member: member)
        }
        .buttonStyle(GuardianCardPressStyle())
    }

    // MARK: - FAQ

    private var faqCard: some View {
        VStack(alignment: .leading, spacing: 14) {
            HStack(spacing: 8) {
                Image(systemName: "info.circle")
                    .font(.system(size: 16))
                    .foregroundStyle(Color(red: 0.35, green: 0.38, blue: 0.45))

                Text("为什么开启家庭协作版?")
                    .font(.system(size: 14, weight: .semibold))
                    .foregroundStyle(Color(red: 0.08, green: 0.1, blue: 0.18))
            }

            VStack(alignment: .leading, spacing: 10) {
                faqItem("云端同步：小明添加牛奶，爷爷手机立刻可见到期日。")
                faqItem("全家预警：物品过期时，所有成员同步收到微信 / 短信提醒。")
                faqItem("老人关怀：远程关注长辈药箱，过期药品第一时间通知全家。")
            }
        }
        .padding(18)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(
            RoundedRectangle(cornerRadius: cardRadius, style: .continuous)
                .fill(.white)
                .overlay(
                    RoundedRectangle(cornerRadius: cardRadius, style: .continuous)
                        .stroke(Color(red: 0.82, green: 0.84, blue: 0.88), lineWidth: 1)
                )
        )
    }

    private func faqItem(_ text: String) -> some View {
        HStack(alignment: .top, spacing: 8) {
            Text("•")
                .font(.system(size: 13, weight: .bold))
                .foregroundStyle(primaryBlue)
            Text(text)
                .font(.system(size: 13))
                .foregroundStyle(Color(red: 0.35, green: 0.38, blue: 0.45))
                .lineSpacing(3)
        }
    }

    // MARK: - Invite

    private var inviteButton: some View {
        Button {
            path.append(ProfileRoute.familyInvite)
        } label: {
            Text("发送微信卡片邀请新守护人 ->")
                .font(.system(size: 15, weight: .medium))
                .foregroundStyle(gold)
                .frame(maxWidth: .infinity)
                .frame(height: 52)
                .background(
                    RoundedRectangle(cornerRadius: 26, style: .continuous)
                        .fill(Color(red: 0.98, green: 0.97, blue: 0.95))
                        .shadow(color: .black.opacity(0.04), radius: 8, y: 3)
                )
        }
        .buttonStyle(.plain)
    }
}

// MARK: - Guardian Hero Card

private struct GuardianHeroCard: View {
    let member: FamilyMember

    var body: some View {
        VStack(spacing: 8) {
            Text(member.shortName)
                .font(.system(size: 18, weight: .bold))
                .foregroundStyle(.white)
                .frame(width: 48, height: 48)
                .background(Circle().fill(member.color))

            Text(member.name)
                .font(.system(size: 13, weight: .semibold))
                .foregroundStyle(Color(red: 0.08, green: 0.1, blue: 0.18))
                .lineLimit(1)
                .minimumScaleFactor(0.85)

            Text(member.roleTag)
                .font(.system(size: 10, weight: .medium))
                .foregroundStyle(member.color)
                .padding(.horizontal, 8)
                .padding(.vertical, 3)
                .background(Capsule().fill(member.roleTagColor))
        }
        .frame(maxWidth: .infinity)
        .padding(.horizontal, 8)
        .padding(.vertical, 14)
        .background(
            RoundedRectangle(cornerRadius: 14, style: .continuous)
                .fill(.white)
                .shadow(color: .black.opacity(0.05), radius: 6, y: 2)
        )
    }
}

private struct GuardianCardPressStyle: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .scaleEffect(configuration.isPressed ? 0.96 : 1.0)
            .animation(.easeOut(duration: 0.14), value: configuration.isPressed)
    }
}

#Preview {
    NavigationStack {
        FamilyCollaborationView(path: .constant(NavigationPath()))
    }
    .appPreviewEnvironments(loggedIn: true, completedOnboarding: true)
}
