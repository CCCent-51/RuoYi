//
//  FamilyMember.swift
//  MyFirstApp
//

import SwiftUI

enum FamilySystemRole: String, Hashable, CaseIterable {
    case owner
    case admin
    case member

    var displayName: String {
        switch self {
        case .owner: "家主"
        case .admin: "管理员"
        case .member: "普通成员"
        }
    }
}

struct FamilyMember: Identifiable, Hashable {
    let id: Int
    let name: String
    let shortName: String
    let roleTag: String
    let maskedPhone: String
    let joinDate: String
    let wechatAccount: String
    var familyNickname: String
    let systemRole: FamilySystemRole
    let isOwner: Bool
    let colorRed: Double
    let colorGreen: Double
    let colorBlue: Double
    let tagColorRed: Double
    let tagColorGreen: Double
    let tagColorBlue: Double

    var color: Color {
        Color(red: colorRed, green: colorGreen, blue: colorBlue)
    }

    var roleTagColor: Color {
        Color(red: tagColorRed, green: tagColorGreen, blue: tagColorBlue)
    }

    static let mockMembers: [FamilyMember] = [
        FamilyMember(
            id: 1,
            name: "小明",
            shortName: "明",
            roleTag: "家主",
            maskedPhone: "138****8888",
            joinDate: "2026-06-01",
            wechatAccount: "Xia***ing",
            familyNickname: "小明",
            systemRole: .owner,
            isOwner: true,
            colorRed: 0.25, colorGreen: 0.55, colorBlue: 0.98,
            tagColorRed: 0.88, tagColorGreen: 0.93, tagColorBlue: 0.98
        ),
        FamilyMember(
            id: 2,
            name: "小红",
            shortName: "红",
            roleTag: "太太",
            maskedPhone: "139****6666",
            joinDate: "2026-06-02",
            wechatAccount: "Hong***23",
            familyNickname: "小红",
            systemRole: .member,
            isOwner: false,
            colorRed: 0.95, colorGreen: 0.38, colorBlue: 0.48,
            tagColorRed: 0.98, tagColorGreen: 0.88, tagColorBlue: 0.9
        ),
        FamilyMember(
            id: 3,
            name: "王爷爷",
            shortName: "爷",
            roleTag: "老爷爷",
            maskedPhone: "136****1234",
            joinDate: "2026-06-05",
            wechatAccount: "Wang***88",
            familyNickname: "王爷爷",
            systemRole: .member,
            isOwner: false,
            colorRed: 0.98, colorGreen: 0.58, colorBlue: 0.22,
            tagColorRed: 0.99, tagColorGreen: 0.92, tagColorBlue: 0.82
        )
    ]
}
