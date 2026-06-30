package com.medatlas.features.profile

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.medatlas.core.common.UiState
import com.medatlas.domain.model.UserProgress
import com.medatlas.domain.usecase.GetUserProgressUseCase
import com.medatlas.domain.usecase.LogoutUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileState(val progress: UserProgress? = null, override val isLoading: Boolean = false) : UiState

class ProfileViewModel(
    private val getProgress: GetUserProgressUseCase,
    private val logout: LogoutUseCase,
    private val onLogout: () -> Unit,
) {
    private val _state = MutableStateFlow(ProfileState())
    val state: StateFlow<ProfileState> = _state.asStateFlow()

    fun load(userId: String) {
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main).launch {
            getProgress(userId).collect { _state.update { s -> s.copy(progress = it) } }
        }
    }

    fun logout() {
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main).launch {
            logout()
            onLogout()
        }
    }
}

@Composable
fun ProfileScreen(viewModel: ProfileViewModel, userId: String, onSettings: () -> Unit) {
    val state by viewModel.state.collectAsState()
    LaunchedEffect(userId) { viewModel.load(userId) }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Mi perfil", style = MaterialTheme.typography.headlineMedium)
        state.progress?.let { p ->
            StatCard("Tiempo estudiado", "${p.studyTimeMinutes} min")
            StatCard("Racha", "${p.streakDays} días")
            StatCard("Promedio", "${p.averageGrade}")
            StatCard("Logros", p.achievements.joinToString())
        }
        OutlinedButton(onSettings, Modifier.fillMaxWidth()) { Text("Configuración") }
        Button({ viewModel.logout() }, Modifier.fillMaxWidth()) { Text("Cerrar sesión") }
    }
}

@Composable
private fun StatCard(label: String, value: String) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.labelLarge)
            Text(value, style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
fun SettingsScreen() {
    var dark by remember { mutableStateOf(false) }
    var notif by remember { mutableStateOf(true) }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Configuración", style = MaterialTheme.typography.headlineMedium)
        SettingRow("Modo oscuro", dark) { dark = it }
        SettingRow("Notificaciones", notif) { notif = it }
    }
}

@Composable
private fun SettingRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label)
        Switch(checked, onChange)
    }
}
