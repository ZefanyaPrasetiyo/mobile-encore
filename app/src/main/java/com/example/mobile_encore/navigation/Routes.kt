package com.example.mobile_encore.navigation

sealed class AppRoute(val route: String) {
    data object Splash: AppRoute("splash")
    data object OnBoarding: AppRoute(route = "onboarding")
    data object Login: AppRoute(route = "auth/login")
    data object Register: AppRoute(route = "auth/register")
    data object Home: AppRoute(route = "home")

    data object ConcertDetail: AppRoute("concert_detail/{eventId}"){
        fun CreateRoute(eventId: String) = "concert_detail/{eventId}"
    }

    data object Search : AppRoute("search")

    data object History : AppRoute("history")

    data object Profile : AppRoute("profile")
}
