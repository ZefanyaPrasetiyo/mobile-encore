package com.example.mobile_encore.navigation

import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.mobile_encore.screens.auth.login.LoginScreen
import com.example.mobile_encore.screens.auth.register.RegisterScreen
import com.example.mobile_encore.screens.concert_detail.ConcertDetailScreen
import com.example.mobile_encore.screens.event.EventScreen
import com.example.mobile_encore.screens.history.HistoryScreen
import com.example.mobile_encore.screens.home.HomeScreen
import com.example.mobile_encore.screens.onboarding.OnboardingScreen
import com.example.mobile_encore.screens.order.OrderScreen
import com.example.mobile_encore.screens.payment.PaymentScreen
import com.example.mobile_encore.screens.payment_callback.PaymentCallbackScreen
import com.example.mobile_encore.screens.profile.ProfileScreen
import com.example.mobile_encore.screens.search.SearchScreen
import com.example.mobile_encore.screens.splash.SplashScreen
import com.example.mobile_encore.screens.ticket_qr.TicketQrScreen
import com.example.mobile_encore.ui.components.FloatingNavBar

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    deepLinkUri: Uri? = null
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val tabRoutes = setOf(
        AppRoute.Home.route,
        AppRoute.Events.route,
        AppRoute.Search.route,
        AppRoute.History.route,
        AppRoute.Profile.route
    )
    val showFloatingNavBar = currentRoute in tabRoutes

    // Handle deep link
    var handledDeepLink by remember { mutableStateOf(false) }

    if (deepLinkUri != null && !handledDeepLink) {
        android.util.Log.d("AppNavHost", "Processing deep link: $deepLinkUri")

        when {
            deepLinkUri.host == "payment-callback" && deepLinkUri.scheme == "encore" -> {
                val orderId = deepLinkUri.getQueryParameter("order_id")
                    ?: deepLinkUri.pathSegments?.lastOrNull()
                if (orderId != null) {
                    android.util.Log.d("AppNavHost", "Navigating to payment callback for order: $orderId")
                    navController.navigate("payment_callback/$orderId")
                    handledDeepLink = true
                }
            }
        }
    }

    Scaffold(
        containerColor = Color.Black,
        modifier = modifier
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = AppRoute.Splash.route
            ) {
                composable(AppRoute.Splash.route) {
                    SplashScreen(
                        onFinished = {
                            navController.navigate(AppRoute.OnBoarding.route) {
                                popUpTo(AppRoute.Splash.route) { inclusive = true }
                            }
                        }
                    )
                }
                composable(AppRoute.OnBoarding.route) {
                    OnboardingScreen(
                        onContinueToAuth = {
                            navController.navigate(AppRoute.Login.route) {
                                popUpTo(AppRoute.OnBoarding.route) { inclusive = true }
                            }
                        },
                        onContinueToRegister = {
                            navController.navigate(AppRoute.Register.route) {
                                popUpTo(AppRoute.OnBoarding.route) { inclusive = true }
                            }
                        }
                    )
                }
                composable(AppRoute.Login.route) {
                    LoginScreen(
                        onLoginClick = {
                            navController.navigate(AppRoute.Home.route) {
                                popUpTo(AppRoute.Login.route) { inclusive = true }
                            }
                        },
                        onRegisterClick = {
                            navController.navigate(AppRoute.Register.route) {
                                popUpTo(AppRoute.Login.route) { inclusive = true }
                            }
                        },
                        onContinueToHome = {
                            navController.navigate(AppRoute.Home.route) {
                                popUpTo(AppRoute.Login.route) { inclusive = true }
                            }
                        }
                    )
                }
                composable(AppRoute.Register.route) {
                    RegisterScreen(
                        OnSingIn = {
                            navController.navigate(AppRoute.Login.route) {
                                popUpTo(AppRoute.Register.route) { inclusive = true }
                            }
                        },
                        OnContinueToLogin = {
                            navController.navigate(AppRoute.Login.route) {
                                popUpTo(AppRoute.Register.route) { inclusive = true }
                            }
                        },
                        onRegisWithGoogle = {}
                    )
                }
                composable(AppRoute.Home.route) {
                    HomeScreen(
                        currentRoute = AppRoute.Home.route,
                        onNavigate = { targetRoute ->
                            if (targetRoute != currentRoute) {
                                navController.navigate(targetRoute) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        onEventClick = { eventId ->
                            if (eventId.isNotBlank()) {
                                navController.navigate(AppRoute.ConcertDetail.createRoute(eventId))
                            }
                        }
                    )
                }

                composable(AppRoute.Events.route) {
                    EventScreen(
                        currentRoute = AppRoute.Events.route,
                        onNavigate = { targetRoute ->
                            if (targetRoute != currentRoute) {
                                navController.navigate(targetRoute) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        onEventClick = { eventId ->
                            if (eventId.isNotBlank()) {
                                navController.navigate(AppRoute.ConcertDetail.createRoute(eventId))
                            }
                        },
                        onBackClick = {
                            navController.navigateUp()
                        }
                    )
                }

                composable(
                    route = "concert_detail/{eventId}",
                    arguments = listOf(
                        navArgument("eventId") {
                            type = NavType.StringType
                        }
                    )
                ) { backStackEntry ->
                    val eventId = backStackEntry.arguments?.getString("eventId").orEmpty()

                    ConcertDetailScreen(
                        eventId = eventId,
                        onBackClick = {
                            navController.navigateUp()
                        },
                        navController = navController
                    )
                }

                composable(
                    route = "order/{eventId}/{ticketCategoryId}",
                    arguments = listOf(
                        navArgument("eventId") {
                            type = NavType.StringType
                        },
                        navArgument("ticketCategoryId") {
                            type = NavType.StringType
                        }
                    )
                ) { backStackEntry ->
                    OrderScreen(
                        onBackClick = {
                            navController.navigateUp()
                        },
                        navController = navController
                    )
                }

                composable(
                    route = "ticket_qr/{ticketId}",
                    arguments = listOf(
                        navArgument("ticketId") {
                            type = NavType.StringType
                        }
                    )
                ) { backStackEntry ->
                    val ticketId = backStackEntry.arguments?.getString("ticketId").orEmpty()

                    TicketQrScreen(
                        onBackClick = {
                            navController.navigateUp()
                        }
                    )
                }

                composable(
                    route = "payment/{url}",
                    arguments = listOf(
                        navArgument("url") {
                            type = NavType.StringType
                        }
                    )
                ) { backStackEntry ->
                    val encodedUrl = backStackEntry.arguments?.getString("url").orEmpty()
                    val url = Uri.decode(encodedUrl)

                    PaymentScreen(
                        paymentUrl = url,
                        onBackClick = {
                            navController.navigateUp()
                        }
                    )
                }

                composable(
                    route = "payment_callback/{orderId}",
                    arguments = listOf(
                        navArgument("orderId") {
                            type = NavType.StringType
                        }
                    )
                ) { backStackEntry ->
                    val orderId = backStackEntry.arguments?.getString("orderId").orEmpty()

                    PaymentCallbackScreen(
                        onBackClick = {
                            navController.navigateUp()
                        },
                        onHomeClick = {
                            navController.navigate("home") {
                                popUpTo("home") { inclusive = false }
                            }
                        }
                    )
                }

                composable(AppRoute.Search.route) {
                    SearchScreen(
                        onEventClick = { eventId ->
                            if (eventId.isNotBlank()) {
                                navController.navigate(AppRoute.ConcertDetail.createRoute(eventId))
                            }
                        }
                    )
                }
                composable(AppRoute.History.route) {
                    HistoryScreen(
                        onBackClick = {
                            navController.navigateUp()
                        },
                        navController = navController
                    )
                }
                composable(AppRoute.Profile.route) {
                    ProfileScreen(
                        onLogoutClick = {
                            navController.navigate(AppRoute.Login.route) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    )
                }
            }

            if (showFloatingNavBar) {
                FloatingNavBar(
                    currentRoute = currentRoute,
                    onNavigate = { targetRoute ->
                        if (targetRoute != currentRoute) {
                            navController.navigate(targetRoute) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }
    }
}
