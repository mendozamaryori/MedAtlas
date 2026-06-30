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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.medatlas.core.theme.EmptyState
import com.medatlas.core.theme.MedAtlasCard
import com.medatlas.core.theme.SectionHeader
import com.medatlas.core.theme.StatCard
import com.medatlas.domain.model.Course
import com.medatlas.domain.model.QuizResult
import com.medatlas.domain.model.UserProgress
import com.medatlas.domain.usecase.GetCoursesUseCase
import com.medatlas.domain.usecase.GetQuizResultsUseCase
import com.medatlas.domain.usecase.GetUserProgressUseCase
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HistoryState(
    val progress: UserProgress? = null,
    val results: List<QuizResult> = emptyList(),
    val courses: List<Course> = emptyList(),
    override val isLoading: Boolean = false,
) : UiState {
    val quizAverage: Int
        get() = if (results.isEmpty()) 0 else results.sumOf { it.scorePercent } / results.size

    fun courseTitle(id: String): String = courses.firstOrNull { it.id == id }?.title ?: "Curso"
}

class HistoryViewModel(
    private val getProgress: GetUserProgressUseCase,
    private val getResults: GetQuizResultsUseCase,
    private val getCourses: GetCoursesUseCase,
    private val userId: String,
) {
    private val _state = MutableStateFlow(HistoryState())
    val state: StateFlow<HistoryState> = _state.asStateFlow()
    private val scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main)

    fun load() {
        scope.launch {
            _state.update { it.copy(isLoading = true) }
            getProgress(userId).collect { p -> _state.update { it.copy(progress = p, isLoading = false) } }
        }
        scope.launch { getResults(userId).collect { r -> _state.update { it.copy(results = r) } } }
        scope.launch { getCourses().collect { c -> _state.update { it.copy(courses = c) } } }
    }
}

@Composable
fun HistoryScreen(viewModel: HistoryViewModel, onBack: () -> Unit) {
    val state by viewModel.state.collectAsState()
    LaunchedEffect(Unit) { viewModel.load() }

    val progress = state.progress
    val studyMinutes = progress?.studyTimeMinutes ?: 0

    LazyColumn(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
                Spacer(Modifier.width(4.dp))
                Text("Historial", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
        }

        item { SectionHeader("Resumen") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(Icons.Filled.Schedule, formatTime(studyMinutes), "Tiempo total", Modifier.weight(1f))
                StatCard(Icons.Filled.LocalFireDepartment, "${progress?.streakDays ?: 0}", "Racha (días)", Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(Icons.Filled.CheckCircle, "${progress?.completedLessons?.size ?: 0}", "Lecciones", Modifier.weight(1f))
                StatCard(Icons.Filled.Quiz, "${state.quizAverage}%", "Media quizzes", Modifier.weight(1f))
            }
        }

        item { SectionHeader("Quizzes realizados") }
        if (state.results.isEmpty()) {
            item {
                EmptyState(
                    icon = Icons.Filled.History,
                    title = "Aún no hay actividad",
                    subtitle = "Cuando completes quizzes aparecerán aquí con tu puntaje y la fecha.",
                )
            }
        } else {
            items(state.results, key = { it.id.ifBlank { "${it.courseId}-${it.timestamp}" } }) { result ->
                QuizResultRow(
                    title = state.courseTitle(result.courseId),
                    result = result,
                )
            }
        }
    }
}

@Composable
private fun QuizResultRow(title: String, result: QuizResult) {
    val accent = when {
        result.scorePercent >= 70 -> MaterialTheme.colorScheme.primary
        result.scorePercent >= 50 -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.error
    }
    MedAtlasCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(48.dp).background(accent, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "${result.scorePercent}%",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    "${result.correct}/${result.total} correctas · ${formatDate(result.timestamp)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private fun formatTime(minutes: Int): String {
    val h = minutes / 60
    val m = minutes % 60
    return if (h > 0) "${h}h ${m}m" else "${m}m"
}

private fun formatDate(timestamp: Long): String =
    SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(timestamp))
