//
//  ProfileRouteNavigation.swift
//  MyFirstApp
//

import SwiftUI

enum ProfileRouteNavigation {
    @ViewBuilder
    static func destination(for route: ProfileRoute, path: Binding<NavigationPath>) -> some View {
        switch route {
        case .upgrade:
            MembershipUpgradeView(path: path)
        case .payment(let plan):
            MembershipPaymentView(path: path, plan: plan)
        case .result(let plan):
            PaymentResultView(path: path, plan: plan)
        case .pushConfig:
            PushNotificationConfigView(path: path)
        case .familyCollaboration:
            FamilyCollaborationView(path: path)
        case .familyCommittee:
            FamilyCommitteeView(path: path)
        case .memberDetail(let memberId):
            MemberDetailView(memberId: memberId)
        case .familyInvite:
            FamilyInviteView(path: path)
        case .joinFamily:
            JoinFamilyView()
        case .aboutApp:
            AboutAppView()
        case .contactUs:
            ContactUsView()
        }
    }
}
