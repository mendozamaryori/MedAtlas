package com.medatlas.features.courses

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.medatlas.core.common.UiState
import com.medatlas.core.theme.AchievementBadge
import com.medatlas.core.theme.EmptyState
import com.medatlas.core.theme.MedAtlasCard
import com.medatlas.core.theme.ProgressRing
import com.medatlas.core.theme.QuickActionCard
import com.medatlas.core.theme.SectionHeader
import com.medatlas.core.theme.SkeletonBox
import com.medatlas.core.theme.StatCard
import com.medatlas.core.theme.StreakBanner
import com.medatlas.domain.model.Course
import com.medatlas.domain.model.UserProgress
import com.medatlas.domain.usecase.GetCoursesUseCase
import com.medatlas.domain.usecase.GetUserProgressUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeState(
    val courses: List<Course> = emptyList(),
    val progress: UserProgress? = null,
    override val isLoading: Boolean = false,
) : UiState

class HomeViewModel(
    private val getCourses: GetCoursesUseCase,
    private val getProgress: GetUserProgressUseCase,
    private val userId: String,
) {
    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()
    private val scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main)

    fun load() {
        scope.launch {
            _state.update { it.copy(isLoading = true) }
            getCourses().collect { list -> _state.update { it.copy(courses = list, isLoading = false) } }
        }
        scope.launch {
            getProgress(userId).collect { p -> _state.update { it.copy(progress = p) } }
        }
    }
}

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onAnatomy: () -> Unit,
    onChat: () -> Unit,
    onProfile: () -> Unit,
    onOpenCourses: () -> Unit = {},
    onOpenCourse: (String) -> Unit = {},
    onSearch: () -> Unit = {},
) {
    val state by viewModel.state.collectAsState()
    LaunchedEffect(Unit) { viewModel.load() }

    val overall = if (state.courses.isEmpty()) 0f
    else state.courses.map { it.progressPercent }.average().toFloat() / 100f
    val completed = state.courses.count { it.progressPercent >= 100 }
    val studyMinutes = state.progress?.studyTimeMinutes ?: 0
    val streak = state.progress?.streakDays ?: 0

    LazyColumn(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { GreetingHeader(onSearch) }

        item {
            MedAtlasCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ProgressRing(
                        progress = overall,
                        centerLabel = "${(overall * 100).toInt()}%",
                        size = 110.dp,
                    )
                    Spacer(Modifier.width(20.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Progreso general", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(
                            "${state.courses.size} cursos en tu biblioteca",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(Icons.Filled.Schedule, formatStudyTime(studyMinutes), "Tiempo total", Modifier.weight(1f))
                StatCard(Icons.Filled.CheckCircle, "$completed", "Cursos completos", Modifier.weight(1f))
            }
        }

        item {
            StreakBanner(
                days = streak,
                subtitle = if (streak > 0) "¡Sigue así! Estudia hoy para mantener tu racha."
                else "Estudia hoy para empezar tu racha.",
            )
        }

        item { SectionHeader("Acceso rápido") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickActionCard(Icons.Filled.ViewInAr, "Anatomía 3D", onAnatomy, Modifier.weight(1f))
                QuickActionCard(Icons.Filled.SmartToy, "Asistente IA", onChat, Modifier.weight(1f))
                QuickActionCard(Icons.Filled.Person, "Mi perfil", onProfile, Modifier.weight(1f))
            }
        }

        item { SectionHeader("Continuar aprendiendo", actionLabel = "Ver todos", onAction = onOpenCourses) }
        if (state.isLoading) {
            items(3) { CourseSkeleton() }
        } else if (state.courses.isEmpty()) {
            item {
                EmptyState(
                    icon = Icons.Filled.Inbox,
                    title = "Aún no tienes cursos",
                    subtitle = "Cuando comiences un curso aparecerá aquí para que continúes.",
                )
            }
        } else {
            items(state.courses, key = { it.id }) { course ->
                CourseProgressCard(course, onClick = { onOpenCourse(course.id) })
            }
        }

        item { SectionHeader("Logros") }
        item { AchievementsRow(state.progress) }
        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun GreetingHeader(onSearch: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("¡Hola! 👋", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                "Continúa tu aprendizaje de anatomía",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        IconButton(onClick = onSearch) {
            Icon(Icons.Filled.Search, contentDescription = "Buscar", tint = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun CourseProgressCard(course: Course, onClick: () -> Unit) {
    MedAtlasCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(56.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(course.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1)
                Text(
                    course.teacher,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { course.progressPercent / 100f },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "${course.progressPercent}% completado",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun CourseSkeleton() {
    MedAtlasCard {
        SkeletonBox(Modifier.fillMaxWidth(0.6f), height = 18.dp)
        Spacer(Modifier.height(8.dp))
        SkeletonBox(Modifier.fillMaxWidth(0.4f), height = 12.dp)
        Spacer(Modifier.height(12.dp))
        SkeletonBox(Modifier.fillMaxWidth(), height = 8.dp)
    }
}

@Composable
private fun AchievementsRow(progress: UserProgress?) {
    val studyMinutes = progress?.studyTimeMinutes ?: 0
    val streak = progress?.streakDays ?: 0
    val achievements = progress?.achievements ?: emptyList()
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        AchievementBadge(Icons.Filled.School, "Primer curso", streak > 0 || studyMinutes > 0, Modifier.weight(1f))
        AchievementBadge(Icons.Filled.Schedule, "10 horas", studyMinutes >= 600, Modifier.weight(1f))
        AchievementBadge(Icons.Filled.EmojiEvents, "Quiz perfecto", achievements.any { it.contains("quiz", true) }, Modifier.weight(1f))
    }
}

private fun formatStudyTime(minutes: Int): String {
    val h = minutes / 60
    val m = minutes % 60
    return if (h > 0) "${h}h ${m}m" else "${m}m"
}
