package com.example.mobile_encore.navigation

sealed class AppRoute(val route: String) {
    data object Splash: AppRoute("splash")
    data object OnBoarding: AppRoute(route = "onboarding")
    data object Auth: AppRoute(route = "auth")
    data object Home: AppRoute(route = "home")
}
