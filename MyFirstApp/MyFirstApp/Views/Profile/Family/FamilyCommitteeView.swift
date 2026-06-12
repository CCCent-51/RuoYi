//
//  FamilyCommitteeView.swift
//  MyFirstApp
//

import SwiftUI

struct FamilyCommitteeView: View {
    @Environment(FamilyStore.self) private var familyStore
    @Binding var path: NavigationPath

    private let primaryBlue = Color(red: 0.2, green: 0.45, blue: 0.95)
    private let pageBackground = Color(red: 0.96, green: 0.97, blue: 0.99)
    private let gold = Color(red: 0.95, green: 0.68, blue: 0.18)
    private let cardRadius: CGFloat = 16

    var body: some View {
        VStack(spacing: 0) {
            ScrollView {
                VStack(alignment: .leading, spacing: 20) {
                    headerSection
                    memberList
                }
                .padding(.horizontal, 20)
                .padding(.top, 12)
                .padding(.bottom, 24)
            }
            .scrollBounceBehavior(.basedOnSize)

            inviteButton
                .padding(.horizontal, 20)
                .padding(.top, 8)
                .padding(.bottom, 20)
                .background(pageBackground)
        }
        .background(pageBackground.ignoresSafeArea())
        .navigationTitle("所有数码监护人")
        .navigationBarTitleDisplayMode(.inline)
        .toolbar(.hidden, for: .tabBar)
    }

    private var headerSection: some View {
        VStack(alignment: .leading, spacing: 6) {
            Text("群成员权限管控")
                .font(.system(size: 22, weight: .bold))
                .foregroundStyle(Color(red: 0.06, green: 0.08, blue: 0.16))

            Text("目前共 \(familyStore.members.count) 名成员绑定在当前家庭")
                .font(.system(size: 13))
                .foregroundStyle(.secondary)
        }
    }

    private var memberList: some View {
        VStack(spacing: 12) {
            ForEach(familyStore.members) { member in
                Button {
                    path.append(ProfileRoute.memberDetail(member.id))
                } label: {
                    CommitteeMemberRow(member: member)
                }
                .buttonStyle(.plain)
            }
        }
    }

    private var inviteButton: some View {
        Button {
            path.append(ProfileRoute.familyInvite)
        } label: {
            HStack(spacing: 8) {
                Image(systemName: "person.badge.plus")
                Text("生成新家人投递信物")
            }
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
}

// MARK: - Member Row

private struct CommitteeMemberRow: View {
    let member: FamilyMember

    private let gold = Color(red: 0.95, green: 0.68, blue: 0.18)

    var body: some View {
        HStack(alignment: .center, spacing: 14) {
            Text(member.shortName)
                .font(.system(size: 18, weight: .bold))
                .foregroundStyle(.white)
                .frame(width: 48, height: 48)
                .background(Circle().fill(member.color))

            VStack(alignment: .leading, spacing: 6) {
                HStack(spacing: 8) {
                    Text(member.name)
                        .font(.system(size: 16, weight: .bold))
                        .foregroundStyle(Color(red: 0.08, green: 0.1, blue: 0.18))

                    if member.isOwner {
                        HStack(spacing: 3) {
                            Image(systemName: "crown.fill")
                                .font(.system(size: 9))
                            Text("Owner")
                                .font(.system(size: 10, weight: .semibold))
                        }
                        .foregroundStyle(gold)
                        .padding(.horizontal, 8)
                        .padding(.vertical, 3)
                        .background(
                            Capsule().fill(gold.opacity(0.15))
                        )
                    }
                }

                Text("绑定号: \(member.maskedPhone) · 绑定于 \(member.joinDate)")
                    .font(.system(size: 12))
                    .foregroundStyle(.secondary)
            }

            Spacer(minLength: 8)

            Text(member.roleTag)
                .font(.system(size: 12, weight: .medium))
                .foregroundStyle(Color(red: 0.45, green: 0.48, blue: 0.55))
                .padding(.horizontal, 10)
                .padding(.vertical, 6)
                .background(
                    RoundedRectangle(cornerRadius: 8, style: .continuous)
                        .fill(Color(red: 0.94, green: 0.95, blue: 0.97))
                )
        }
        .padding(16)
        .background(
            RoundedRectangle(cornerRadius: cardRadius, style: .continuous)
                .fill(.white)
                .shadow(color: .black.opacity(0.04), radius: 8, y: 3)
        )
    }

    private var cardRadius: CGFloat { 16 }
}

#Preview {
    NavigationStack {
        FamilyCommitteeView(path: .constant(NavigationPath()))
    }
    .appPreviewEnvironments(loggedIn: true, completedOnboarding: true)
}
