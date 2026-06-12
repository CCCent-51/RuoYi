//
//  ProfileRoute.swift
//  MyFirstApp
//

import Foundation

enum ProfileRoute: Hashable {
    case upgrade
    case payment(MembershipPlan)
    case result(MembershipPlan)
    case pushConfig
    case familyCollaboration
    case familyCommittee
    case memberDetail(Int)
    case familyInvite
    case joinFamily
    case aboutApp
    case contactUs
}
