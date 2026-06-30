package com.medatlas.core.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.medatlas.features.authentication.LoginScreen
import com.medatlas.features.authentication.LoginViewModel
import com.medatlas.features.authentication.SplashScreen
import com.medatlas.features.authentication.SplashViewModel
import com.medatlas.features.profile.SettingsScreen
import org.koin.compose.koinInject

@Composable
fun MedAtlasNavHost(navController: NavHostController, userId: String) {
    NavHost(navController, startDestination = MedAtlasRoute.Splash.route) {
        composable(MedAtlasRoute.Splash.route) {
            SplashScreen(koinInject<SplashViewModel>())
        }
        composable(MedAtlasRoute.Login.route) {
            LoginScreen(koinInject<LoginViewModel>())
        }
        composable(MedAtlasRoute.Main.route) {
            MainScaffold(
                userId = userId,
                onSettings = { navController.navigate(MedAtlasRoute.Settings.route) },
            )
        }
        composable(MedAtlasRoute.Settings.route) { SettingsScreen() }
    }
}
