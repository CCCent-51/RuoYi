//
//  MemberDetailView.swift
//  MyFirstApp
//

import SwiftUI

struct MemberDetailView: View {
    @Environment(\.dismiss) private var dismiss
    @Environment(FamilyStore.self) private var familyStore

    let memberId: Int

    @State private var nickname = ""
    @State private var selectedRole: MemberRoleOption = .member
    @State private var showRemoveAlert = false

    private let primaryBlue = Color(red: 0.2, green: 0.45, blue: 0.95)
    private let pageBackground = Color(red: 0.96, green: 0.97, blue: 0.99)
    private let gold = Color(red: 0.95, green: 0.68, blue: 0.18)
    private let cardRadius: CGFloat = 18

    private var member: FamilyMember? {
        familyStore.member(id: memberId)
    }

    var body: some View {
        Group {
            if let member {
                detailContent(member)
            } else {
                ContentUnavailableView("成员不存在", systemImage: "person.slash")
            }
        }
        .background(pageBackground.ignoresSafeArea())
        .navigationTitle("成员详情")
        .navigationBarTitleDisplayMode(.inline)
        .toolbar(.hidden, for: .tabBar)
        .toolbar {
            ToolbarItem(placement: .topBarTrailing) {
                HStack(spacing: 4) {
                    Image(systemName: "crown.fill")
                        .font(.system(size: 10))
                    Text("管理中")
                        .font(.system(size: 11, weight: .semibold))
                }
                .foregroundStyle(gold)
                .padding(.horizontal, 10)
                .padding(.vertical, 5)
                .background(Capsule().fill(gold.opacity(0.15)))
            }
        }
        .onAppear {
            if let member {
                nickname = member.familyNickname
                selectedRole = member.systemRole == .admin ? .admin : .member
            }
        }
        .overlay {
            if showRemoveAlert, let member {
                RemoveMemberAlert(
                    memberName: member.name,
                    onCancel: { showRemoveAlert = false },
                    onConfirm: {
                        familyStore.removeMember(id: memberId)
                        showRemoveAlert = false
                        dismiss()
                    }
                )
            }
        }
    }

    @ViewBuilder
    private func detailContent(_ member: FamilyMember) -> some View {
        ScrollView {
            VStack(spacing: 16) {
                profileCard(member)
                privilegeCard(member)
                actionButtons(member)
            }
            .padding(.horizontal, 20)
            .padding(.top, 12)
            .padding(.bottom, 32)
        }
        .scrollBounceBehavior(.basedOnSize)
    }

    // MARK: - Profile Card

    private func profileCard(_ member: FamilyMember) -> some View {
        VStack(spacing: 18) {
            VStack(spacing: 10) {
                Text(member.shortName)
                    .font(.system(size: 28, weight: .bold))
                    .foregroundStyle(.white)
                    .frame(width: 72, height: 72)
                    .background(Circle().fill(member.color))

                Text("家庭成员")
                    .font(.system(size: 11, weight: .medium))
                    .foregroundStyle(.secondary)
                    .padding(.horizontal, 12)
                    .padding(.vertical, 4)
                    .background(Capsule().fill(Color(red: 0.94, green: 0.95, blue: 0.97)))
            }

            VStack(alignment: .leading, spacing: 8) {
                Text("家庭内小名")
                    .font(.system(size: 12))
                    .foregroundStyle(.secondary)

                TextField("输入小名", text: $nickname)
                    .font(.system(size: 15, weight: .medium))
                    .padding(.horizontal, 14)
                    .padding(.vertical, 12)
                    .background(
                        RoundedRectangle(cornerRadius: 12, style: .continuous)
                            .fill(Color(red: 0.96, green: 0.97, blue: 0.99))
                    )
                    .onChange(of: nickname) { _, newValue in
                        familyStore.updateNickname(id: memberId, nickname: newValue)
                    }
            }
            .frame(maxWidth: .infinity, alignment: .leading)

            HStack(spacing: 16) {
                infoColumn(title: "微信授权账号", value: member.wechatAccount)
                infoColumn(title: "加入时间", value: member.joinDate)
            }

            VStack(alignment: .leading, spacing: 10) {
                Text("分配系统角色 (特权分流)")
                    .font(.system(size: 12))
                    .foregroundStyle(.secondary)

                if member.isOwner {
                    Text("家主")
                        .font(.system(size: 15, weight: .semibold))
                        .foregroundStyle(Color(red: 0.08, green: 0.1, blue: 0.18))
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 12)
                        .background(
                            RoundedRectangle(cornerRadius: 12, style: .continuous)
                                .fill(Color(red: 0.96, green: 0.97, blue: 0.99))
                        )
                } else {
                    rolePicker
                }

                Text("* 只有主创建者拥有转授管理员的权利，管理员可获得邀请家人的特权。家主身份不可转让。")
                    .font(.system(size: 11))
                    .foregroundStyle(.secondary)
                    .lineSpacing(3)
            }
            .frame(maxWidth: .infinity, alignment: .leading)
        }
        .padding(20)
        .familyDetailCardStyle(radius: cardRadius)
    }

    private var rolePicker: some View {
        HStack(spacing: 0) {
            ForEach(MemberRoleOption.allCases, id: \.self) { role in
                Button {
                    withAnimation(.spring(response: 0.32, dampingFraction: 0.78)) {
                        selectedRole = role
                    }
                } label: {
                    Text(role.title)
                        .font(.system(size: 13, weight: selectedRole == role ? .semibold : .regular))
                        .foregroundStyle(
                            selectedRole == role
                                ? Color(red: 0.08, green: 0.1, blue: 0.18)
                                : .secondary
                        )
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 11)
                        .background(
                            RoundedRectangle(cornerRadius: 10, style: .continuous)
                                .fill(selectedRole == role ? .white : .clear)
                                .shadow(
                                    color: selectedRole == role ? .black.opacity(0.06) : .clear,
                                    radius: 4,
                                    y: 2
                                )
                        )
                }
                .buttonStyle(.plain)
            }
        }
        .padding(4)
        .background(
            RoundedRectangle(cornerRadius: 12, style: .continuous)
                .fill(Color(red: 0.94, green: 0.95, blue: 0.97))
        )
    }

    private func infoColumn(title: String, value: String) -> some View {
        VStack(alignment: .leading, spacing: 6) {
            Text(title)
                .font(.system(size: 11))
                .foregroundStyle(.secondary)
            Text(value)
                .font(.system(size: 14, weight: .semibold, design: .monospaced))
                .foregroundStyle(Color(red: 0.08, green: 0.1, blue: 0.18))
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }

    // MARK: - Privileges

    private func privilegeCard(_ member: FamilyMember) -> some View {
        VStack(alignment: .leading, spacing: 14) {
            HStack(spacing: 8) {
                Image(systemName: "shield.fill")
                    .font(.system(size: 15))
                    .foregroundStyle(Color(red: 0.18, green: 0.68, blue: 0.42))

                Text("当前角色专属权利清单")
                    .font(.system(size: 14, weight: .semibold))
                    .foregroundStyle(Color(red: 0.12, green: 0.45, blue: 0.32))
            }

            VStack(spacing: 12) {
                PrivilegeRow(
                    allowed: true,
                    text: "接收多端过期极速健康预警"
                )
                PrivilegeRow(
                    allowed: true,
                    text: "自由添加与管理公共批次保质物品"
                )
                PrivilegeRow(
                    allowed: false,
                    text: member.isOwner
                        ? "可编辑所有家人称呼与分配特权"
                        : "不可编辑其他家人称呼或分配特权"
                )
                PrivilegeRow(
                    allowed: false,
                    text: member.isOwner
                        ? "可主动发送新微信口令邀请家人"
                        : "不可主动发送新微信口令邀请家人"
                )
            }
        }
        .padding(20)
        .familyDetailCardStyle(radius: cardRadius)
    }

    // MARK: - Actions

    private func actionButtons(_ member: FamilyMember) -> some View {
        VStack(spacing: 12) {
            if !member.isOwner {
                outlineButton(
                    title: "提升为管理员",
                    icon: "shield",
                    color: Color(red: 0.55, green: 0.35, blue: 0.85)
                ) {
                    withAnimation(.spring(response: 0.32, dampingFraction: 0.78)) {
                        selectedRole = .admin
                    }
                }

                outlineButton(
                    title: "移出家庭成员",
                    icon: "person.badge.minus",
                    color: Color(red: 0.88, green: 0.28, blue: 0.3)
                ) {
                    showRemoveAlert = true
                }
            }
        }
        .padding(.top, 4)
    }

    private func outlineButton(
        title: String,
        icon: String,
        color: Color,
        action: @escaping () -> Void
    ) -> some View {
        Button(action: action) {
            HStack(spacing: 8) {
                Image(systemName: icon)
                Text(title)
            }
            .font(.system(size: 15, weight: .medium))
            .foregroundStyle(color)
            .frame(maxWidth: .infinity)
            .frame(height: 48)
            .background(
                RoundedRectangle(cornerRadius: 24, style: .continuous)
                    .fill(.white)
                    .overlay(
                        RoundedRectangle(cornerRadius: 24, style: .continuous)
                            .stroke(color.opacity(0.45), lineWidth: 1)
                    )
            )
        }
        .buttonStyle(.plain)
    }
}

// MARK: - Supporting Types

private enum MemberRoleOption: CaseIterable {
    case admin
    case member

    var title: String {
        switch self {
        case .admin: "管理员 (Admin)"
        case .member: "普通成员 (Member)"
        }
    }
}

private struct PrivilegeRow: View {
    let allowed: Bool
    let text: String

    var body: some View {
        HStack(alignment: .top, spacing: 10) {
            Image(systemName: allowed ? "checkmark.circle.fill" : "info.circle")
                .font(.system(size: 15))
                .foregroundStyle(
                    allowed
                        ? Color(red: 0.18, green: 0.68, blue: 0.42)
                        : Color(red: 0.65, green: 0.68, blue: 0.72)
                )
                .padding(.top, 1)

            Text(text)
                .font(.system(size: 13))
                .foregroundStyle(Color(red: 0.25, green: 0.28, blue: 0.35))
                .lineSpacing(3)

            Spacer()
        }
    }
}

// MARK: - Remove Alert

private struct RemoveMemberAlert: View {
    let memberName: String
    let onCancel: () -> Void
    let onConfirm: () -> Void

    var body: some View {
        ZStack {
            Color.black.opacity(0.35)
                .ignoresSafeArea()
                .onTapGesture(perform: onCancel)

            VStack(spacing: 20) {
                ZStack {
                    Circle()
                        .fill(Color(red: 1.0, green: 0.92, blue: 0.94))
                        .frame(width: 56, height: 56)

                    Image(systemName: "exclamationmark.triangle.fill")
                        .font(.system(size: 24))
                        .foregroundStyle(Color(red: 0.95, green: 0.68, blue: 0.18))
                }

                Text("确定将\(memberName)移出家庭？")
                    .font(.system(size: 17, weight: .bold))
                    .foregroundStyle(Color(red: 0.08, green: 0.1, blue: 0.18))
                    .multilineTextAlignment(.center)

                Text("移出后，对方将立即失去公共物品的到期查看、编辑及消息报警推送权限。")
                    .font(.system(size: 13))
                    .foregroundStyle(Color(red: 0.45, green: 0.48, blue: 0.55))
                    .multilineTextAlignment(.center)
                    .lineSpacing(4)

                HStack(spacing: 12) {
                    Button(action: onCancel) {
                        Text("取消")
                            .font(.system(size: 15, weight: .medium))
                            .foregroundStyle(Color(red: 0.35, green: 0.38, blue: 0.45))
                            .frame(maxWidth: .infinity)
                            .frame(height: 44)
                            .background(
                                RoundedRectangle(cornerRadius: 22, style: .continuous)
                                    .fill(Color(red: 0.94, green: 0.95, blue: 0.97))
                            )
                    }

                    Button(action: onConfirm) {
                        Text("确定移出")
                            .font(.system(size: 15, weight: .semibold))
                            .foregroundStyle(.white)
                            .frame(maxWidth: .infinity)
                            .frame(height: 44)
                            .background(
                                RoundedRectangle(cornerRadius: 22, style: .continuous)
                                    .fill(Color(red: 0.88, green: 0.28, blue: 0.3))
                            )
                    }
                }
            }
            .padding(24)
            .background(
                RoundedRectangle(cornerRadius: 20, style: .continuous)
                    .fill(.white)
            )
            .padding(.horizontal, 36)
        }
        .transition(.opacity.combined(with: .scale(scale: 0.95)))
    }
}

private extension View {
    func familyDetailCardStyle(radius: CGFloat) -> some View {
        background(
            RoundedRectangle(cornerRadius: radius, style: .continuous)
                .fill(.white)
                .shadow(color: .black.opacity(0.04), radius: 8, y: 3)
        )
    }
}

#Preview {
    NavigationStack {
        MemberDetailView(memberId: 2)
    }
    .appPreviewEnvironments(loggedIn: true, completedOnboarding: true)
}
