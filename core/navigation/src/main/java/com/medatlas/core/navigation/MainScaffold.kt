package com.medatlas.core.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.medatlas.features.anatomy.AnatomyScreen
import com.medatlas.features.anatomy.AnatomyViewModel
import com.medatlas.features.chat.ChatScreen
import com.medatlas.features.chat.ChatViewModel
import com.medatlas.features.courses.HomeScreen
import com.medatlas.features.courses.HomeViewModel
import com.medatlas.features.profile.ProfileScreen
import com.medatlas.features.profile.ProfileViewModel
import org.koin.compose.koinInject

private data class NavTab(val label: String, val icon: ImageVector)

private val navTabs = listOf(
    NavTab("Dashboard", Icons.Filled.GridView),
    NavTab("Biblioteca", Icons.AutoMirrored.Filled.MenuBook),
    NavTab("Asistente IA", Icons.Filled.SmartToy),
    NavTab("Perfil", Icons.Filled.Person),
)

/**
 * Shell principal con barra de navegación inferior. Reutiliza las pantallas existentes
 * (Dashboard, Biblioteca/3D, Chat IA y Perfil) como pestañas persistentes.
 */
@Composable
fun MainScaffold(
    userId: String,
    onSettings: () -> Unit,
    onOpenCourses: () -> Unit,
    onOpenCourse: (String) -> Unit,
    onHistory: () -> Unit,
    onAchievements: () -> Unit,
    onSearch: () -> Unit,
    onCertificates: () -> Unit,
) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    Scaffold(
        bottomBar = {
            NavigationBar {
                navTabs.forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = tab == index,
                        onClick = { tab = index },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) },
                    )
                }
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when (tab) {
                0 -> HomeScreen(
                    viewModel = koinInject<HomeViewModel>(),
                    onAnatomy = { tab = 1 },
                    onChat = { tab = 2 },
                    onProfile = { tab = 3 },
                    onOpenCourses = onOpenCourses,
                    onOpenCourse = onOpenCourse,
                    onSearch = onSearch,
                )
                1 -> AnatomyScreen(koinInject<AnatomyViewModel>())
                2 -> ChatScreen(koinInject<ChatViewModel>())
                3 -> ProfileScreen(koinInject<ProfileViewModel>(), userId, onSettings, onHistory, onAchievements, onCertificates)
            }
        }
    }
}
