package com.medatlas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.medatlas.core.navigation.MedAtlasNavHost
import com.medatlas.core.navigation.MedAtlasRoute
import com.medatlas.core.theme.MedAtlasTheme
import com.medatlas.data.mock.MockData

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as MedAtlasApplication

        setContent {
            val navController = rememberNavController()
            LaunchedEffect(navController) {
                app.nav.onSplashNavigate = { loggedIn ->
                    val dest = if (loggedIn) MedAtlasRoute.Main.route else MedAtlasRoute.Login.route
                    navController.navigate(dest) { popUpTo(MedAtlasRoute.Splash.route) { inclusive = true } }
                }
                app.nav.onLoginSuccess = {
                    navController.navigate(MedAtlasRoute.Main.route) { popUpTo(MedAtlasRoute.Login.route) { inclusive = true } }
                }
                app.nav.onLogout = {
                    navController.navigate(MedAtlasRoute.Login.route) { popUpTo(MedAtlasRoute.Main.route) { inclusive = true } }
                }
            }
            MedAtlasTheme {
                Surface(Modifier.fillMaxSize()) {
                    MedAtlasNavHost(navController, MockData.demoUser.uid)
                }
            }
        }
    }
}
