package com.medatlas.core.navigation

sealed class MedAtlasRoute(val route: String) {
    data object Splash : MedAtlasRoute("splash")
    data object Login : MedAtlasRoute("login")
    data object Main : MedAtlasRoute("main")
    data object Home : MedAtlasRoute("home")
    data object Anatomy : MedAtlasRoute("anatomy")
    data object Chat : MedAtlasRoute("chat")
    data object Profile : MedAtlasRoute("profile")
    data object Settings : MedAtlasRoute("settings")
}
