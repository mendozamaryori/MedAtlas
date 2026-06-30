package com.medatlas

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.medatlas.core.navigation.MedAtlasNavHost
import com.medatlas.core.navigation.MedAtlasRoute
import com.medatlas.core.theme.MedAtlasTheme
import com.medatlas.data.mock.MockData
import com.medatlas.domain.model.AppSettings
import com.medatlas.domain.repository.SettingsRepository
import org.koin.compose.koinInject

class MainActivity : ComponentActivity() {

    private val requestNotificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        requestNotificationPermissionIfNeeded()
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
            val settingsRepo = koinInject<SettingsRepository>()
            val settings by settingsRepo.settings.collectAsState(initial = AppSettings())
            MedAtlasTheme(darkTheme = settings.darkMode) {
                Surface(Modifier.fillMaxSize()) {
                    MedAtlasNavHost(navController, MockData.demoUser.uid)
                }
            }
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
