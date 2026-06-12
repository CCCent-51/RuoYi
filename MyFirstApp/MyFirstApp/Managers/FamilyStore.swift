//
//  FamilyStore.swift
//  MyFirstApp
//

import Foundation

@Observable
final class FamilyStore {
    static let shared = FamilyStore()

    var members: [FamilyMember] = FamilyMember.mockMembers
    let maxSeats = 8

    var usedSeats: Int { members.count }

    let inviteCode = "QX-888-FAMILY"

    var ownerName: String {
        members.first(where: \.isOwner)?.name ?? "小明"
    }

    private init() {}

    func member(id: Int) -> FamilyMember? {
        members.first { $0.id == id }
    }

    func removeMember(id: Int) {
        members.removeAll { $0.id == id }
    }

    func updateNickname(id: Int, nickname: String) {
        guard let index = members.firstIndex(where: { $0.id == id }) else { return }
        members[index].familyNickname = nickname
    }
}
