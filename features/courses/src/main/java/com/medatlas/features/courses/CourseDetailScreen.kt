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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.Button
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
import androidx.compose.ui.draw.clip
import com.medatlas.core.common.UiState
import com.medatlas.core.theme.MedAtlasCard
import com.medatlas.core.theme.NetworkImage
import com.medatlas.core.theme.ProgressRing
import com.medatlas.core.theme.SectionHeader
import com.medatlas.domain.model.Course
import com.medatlas.domain.model.Lesson
import com.medatlas.domain.usecase.GetCoursesUseCase
import com.medatlas.domain.usecase.GetFavoritesUseCase
import com.medatlas.domain.usecase.GetLessonsUseCase
import com.medatlas.domain.usecase.GetUserProgressUseCase
import com.medatlas.domain.usecase.ToggleFavoriteUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CourseDetailState(
    val course: Course? = null,
    val lessons: List<Lesson> = emptyList(),
    val completed: Set<String> = emptySet(),
    val isFavorite: Boolean = false,
    override val isLoading: Boolean = false,
) : UiState

class CourseDetailViewModel(
    private val getCourses: GetCoursesUseCase,
    private val getLessons: GetLessonsUseCase,
    private val getProgress: GetUserProgressUseCase,
    private val getFavorites: GetFavoritesUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
    private val userId: String,
) {
    private val _state = MutableStateFlow(CourseDetailState())
    val state: StateFlow<CourseDetailState> = _state.asStateFlow()
    private val scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main)
    private var courseId: String = ""

    fun load(courseId: String) {
        this.courseId = courseId
        scope.launch {
            _state.update { it.copy(isLoading = true) }
            getCourses().collect { list -> _state.update { it.copy(course = list.firstOrNull { c -> c.id == courseId }, isLoading = false) } }
        }
        scope.launch { getLessons(courseId).collect { l -> _state.update { it.copy(lessons = l) } } }
        scope.launch { getProgress(userId).collect { p -> _state.update { it.copy(completed = p.completedLessons.toSet()) } } }
        scope.launch { getFavorites().collect { favs -> _state.update { it.copy(isFavorite = favs.contains(courseId)) } } }
    }

    fun toggleFav() {
        scope.launch { toggleFavorite(courseId) }
    }
}

@Composable
fun CourseDetailScreen(
    viewModel: CourseDetailViewModel,
    courseId: String,
    onOpenLesson: (String) -> Unit,
    onStartQuiz: (String) -> Unit,
    onBack: () -> Unit,
) {
    val state by viewModel.state.collectAsState()
    LaunchedEffect(courseId) { viewModel.load(courseId) }

    val total = state.lessons.size
    val done = state.lessons.count { state.completed.contains(it.id) }
    val ratio = if (total == 0) 0f else done.toFloat() / total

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
                Spacer(Modifier.weight(1f))
                IconButton(onClick = viewModel::toggleFav) {
                    Icon(
                        if (state.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = "Favorito",
                        tint = if (state.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                    )
                }
            }
        }

        state.course?.let { course ->
            if (course.imageUrl.isNotBlank()) {
                item {
                    NetworkImage(
                        url = course.imageUrl,
                        contentDescription = course.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(18.dp)),
                    )
                }
            }
            item {
                MedAtlasCard {
                    if (course.category.isNotBlank()) {
                        Text(course.category.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                    Text(course.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text("Por ${course.teacher} · ${course.durationHours}h", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    Text(course.description, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ProgressRing(progress = ratio, centerLabel = "${(ratio * 100).toInt()}%", size = 72.dp, strokeWidth = 8.dp)
                        Spacer(Modifier.width(16.dp))
                        Text("$done de $total lecciones completadas", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        item {
            Button(onClick = { onStartQuiz(courseId) }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.Quiz, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Iniciar quiz del curso")
            }
        }

        item { SectionHeader("Lecciones") }
        items(state.lessons, key = { it.id }) { lesson ->
            LessonRow(
                lesson = lesson,
                completed = state.completed.contains(lesson.id),
                onClick = { onOpenLesson(lesson.id) },
            )
        }
    }
}

@Composable
private fun LessonRow(lesson: Lesson, completed: Boolean, onClick: () -> Unit) {
    MedAtlasCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(40.dp)
                    .background(
                        if (completed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (completed) {
                    Icon(Icons.Filled.Check, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text("${lesson.order}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(lesson.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text("${lesson.durationMin} min", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        }
    }
}
