package com.medatlas.features.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Grade
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.medatlas.core.common.UiState
import com.medatlas.core.theme.MedAtlasCard
import com.medatlas.core.theme.SectionHeader
import com.medatlas.core.theme.StatCard
import com.medatlas.domain.model.User
import com.medatlas.domain.model.UserProgress
import com.medatlas.domain.usecase.GetCurrentUserUseCase
import com.medatlas.domain.usecase.GetUserProgressUseCase
import com.medatlas.domain.usecase.LogoutUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileState(
    val user: User? = null,
    val progress: UserProgress? = null,
    override val isLoading: Boolean = false,
) : UiState

class ProfileViewModel(
    private val getCurrentUser: GetCurrentUserUseCase,
    private val getProgress: GetUserProgressUseCase,
    private val logout: LogoutUseCase,
    private val onLogout: () -> Unit,
) {
    private val _state = MutableStateFlow(ProfileState())
    val state: StateFlow<ProfileState> = _state.asStateFlow()
    private val scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main)

    fun load(userId: String) {
        scope.launch { getCurrentUser().collect { u -> _state.update { it.copy(user = u) } } }
        scope.launch { getProgress(userId).collect { p -> _state.update { it.copy(progress = p) } } }
    }

    fun logout() {
        scope.launch {
            logout()
            onLogout()
        }
    }
}

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    userId: String,
    onSettings: () -> Unit,
    onHistory: () -> Unit,
    onAchievements: () -> Unit,
    onCertificates: () -> Unit,
) {
    val state by viewModel.state.collectAsState()
    LaunchedEffect(userId) { viewModel.load(userId) }

    val user = state.user
    val progress = state.progress
    val studyMinutes = progress?.studyTimeMinutes ?: 0

    LazyColumn(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { ProfileHeader(user) }

        item { SectionHeader("Mi progreso") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(Icons.Filled.Schedule, formatStudyTime(studyMinutes), "Tiempo total", Modifier.weight(1f))
                StatCard(Icons.Filled.LocalFireDepartment, "${progress?.streakDays ?: 0}", "Racha (días)", Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(Icons.Filled.Grade, "${progress?.averageGrade ?: 0.0}", "Promedio", Modifier.weight(1f))
                StatCard(Icons.Filled.EmojiEvents, "${progress?.achievements?.size ?: 0}", "Logros", Modifier.weight(1f))
            }
        }

        val achievements = progress?.achievements ?: emptyList()
        if (achievements.isNotEmpty()) {
            item { SectionHeader("Logros obtenidos") }
            item {
                MedAtlasCard {
                    achievements.forEach { a ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(12.dp))
                            Text(a, style = MaterialTheme.typography.bodyMedium)
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }
        }

        item {
            OutlinedButton(onClick = onAchievements, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.EmojiEvents, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Mis logros")
            }
        }
        item {
            OutlinedButton(onClick = onCertificates, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.WorkspacePremium, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Mis certificados")
            }
        }
        item {
            OutlinedButton(onClick = onHistory, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.History, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Ver historial")
            }
        }
        item {
            OutlinedButton(onClick = onSettings, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.Settings, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Configuración")
            }
        }
    }
}

@Composable
private fun ProfileHeader(user: User?) {
    MedAtlasCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    initials(user?.name),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    user?.name ?: "Estudiante",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    user?.email ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                val detail = listOfNotNull(
                    user?.career?.takeIf { it.isNotBlank() },
                    user?.semester?.takeIf { it.isNotBlank() }?.let { "$it semestre" },
                ).joinToString(" · ")
                if (detail.isNotBlank()) {
                    Text(detail, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

private fun initials(name: String?): String {
    if (name.isNullOrBlank()) return "U"
    return name.trim().split(" ").take(2).mapNotNull { it.firstOrNull()?.uppercaseChar() }.joinToString("")
}

private fun formatStudyTime(minutes: Int): String {
    val h = minutes / 60
    val m = minutes % 60
    return if (h > 0) "${h}h ${m}m" else "${m}m"
}
