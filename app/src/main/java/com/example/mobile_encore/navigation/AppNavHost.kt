package com.example.mobile_encore.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.mobile_encore.screens.auth.login.LoginScreen
import com.example.mobile_encore.screens.auth.register.RegisterScreen
import com.example.mobile_encore.screens.onboarding.OnboardingScreen
import com.example.mobile_encore.screens.splash.SplashScreen

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
){
    NavHost(
        navController = navController,
        startDestination = AppRoute.Splash.route,
        modifier = modifier
    ) {
        composable(AppRoute.Splash.route) {
            SplashScreen(
                onFinished = {
                    navController.navigate(AppRoute.OnBoarding.route) {
                        popUpTo(AppRoute.Splash.route) {inclusive = true}
                    }
                }
            )
        }

        composable(AppRoute.OnBoarding.route) {
            OnboardingScreen(
                onContinueToAuth = {
                    navController.navigate(AppRoute.Login.route) {
                        popUpTo(AppRoute.OnBoarding.route) {inclusive = true}
                    }
                },
                onContinueToRegister = {
                    navController.navigate(AppRoute.OnBoarding.route) {
                        popUpTo(AppRoute.Register.route) {inclusive = true}
                    }
                }
            )
        }
        composable(AppRoute.Login.route) {
            LoginScreen(
                    onLoginClick = {
                        navController.navigate(AppRoute.Login.route) {
                            popUpTo(AppRoute.Home.route) {inclusive = true}
                        }
                    },
                onRegisterClick = {
                    navController.navigate(AppRoute.Login.route) {
                        popUpTo(AppRoute.Register.route) {inclusive = true}
                    }
                }
            )
        }
        composable (AppRoute.Register.route){
            RegisterScreen(
                OnSingIn = {
                    navController.navigate(AppRoute.Register.route) {
                        popUpTo(AppRoute.Login.route) {inclusive = true}
                    }
                },
                OnContinueToLogin = {
                    navController.navigate(AppRoute.Register.route) {
                        popUpTo(AppRoute.Login.route) {inclusive = true}
                    }
                },
                onRegisWithGoogle = {}
            )

        }
    }
}
