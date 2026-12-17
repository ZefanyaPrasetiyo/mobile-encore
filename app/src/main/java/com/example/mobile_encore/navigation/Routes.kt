package com.example.mobile_encore.navigation

import android.net.Uri

sealed class AppRoute(val route: String) {
    data object Splash: AppRoute("splash")
    data object OnBoarding: AppRoute(route = "onboarding")
    data object Login: AppRoute(route = "auth/login")
    data object Register: AppRoute(route = "auth/register")
    data object Home: AppRoute(route = "home")
    data object Events: AppRoute(route = "events")
    data object ConcertDetail: AppRoute("concert_detail/{eventId}"){
        fun createRoute(eventId: String) = "concert_detail/$eventId"
    }
    data object Order: AppRoute("order/{eventId}/{ticketCategoryId}"){
        fun createRoute(eventId: String, ticketCategoryId: String) = "order/$eventId/$ticketCategoryId"
    }
    data object TicketQr: AppRoute("ticket_qr/{ticketId}"){
        fun createRoute(ticketId: String) = "ticket_qr/$ticketId"
    }
    data object PaymentCallback: AppRoute("payment_callback/{orderId}"){
        fun createRoute(orderId: String) = "payment_callback/$orderId"
    }
    data object Payment: AppRoute("payment/{url}"){
        fun createRoute(url: String) = "payment/${Uri.encode(url)}"
    }
    data object Search : AppRoute("search")
    data object History : AppRoute("history")
    data object Profile : AppRoute("profile")
}
