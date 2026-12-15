package com.example.mobile_encore.navigation

import android.content.Intent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.mobile_encore.screens.home.HomeScreen
import com.example.mobile_encore.screens.onboarding.OnboardingScreen
import com.example.mobile_encore.screens.splash.SplashScreen
import com.example.mobile_encore.ui.components.FloatingNavBar

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val tabRoutes = setOf(
        AppRoute.Home.route,
        AppRoute.Search.route,
        AppRoute.History.route,
        AppRoute.Profile.route
    )
    val showFloatingNavBar = currentRoute in tabRoutes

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
                                navController.navigate(AppRoute.ConcertDetail.CreateRoute(eventId))
                            }
                        }
                    )
                }

                composable(
                    route = AppRoute.ConcertDetail.route,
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
                        onBookTicketClick = { event, selectedCategory ->
                            // Lanjut ke halaman order/checkout
                        }
                    )
                }

                composable(AppRoute.Search.route) {
                    // SearchScreen()
                }
                composable(AppRoute.History.route) {
                    // HistoryScreen()
                }
                composable(AppRoute.Profile.route) {
                    // ProfileScreen()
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