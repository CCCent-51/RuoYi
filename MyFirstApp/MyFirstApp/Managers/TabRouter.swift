//
//  TabRouter.swift
//  MyFirstApp
//

import Foundation

@Observable
final class TabRouter {
    var selectedTab = 0
    var pendingProfileRoute: ProfileRoute?

    func openProfile(_ route: ProfileRoute? = nil) {
        pendingProfileRoute = route
        selectedTab = 3
    }

    func consumeProfileRoute() -> ProfileRoute? {
        defer { pendingProfileRoute = nil }
        return pendingProfileRoute
    }
}
