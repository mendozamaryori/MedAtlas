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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Schedule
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
import com.medatlas.core.theme.EmptyState
import com.medatlas.core.theme.MedAtlasCard
import com.medatlas.core.theme.NetworkImage
import com.medatlas.core.theme.SkeletonBox
import com.medatlas.domain.model.Course
import com.medatlas.domain.usecase.GetCoursesUseCase
import com.medatlas.domain.usecase.GetFavoritesUseCase
import com.medatlas.domain.usecase.ToggleFavoriteUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CoursesState(
    val courses: List<Course> = emptyList(),
    val favorites: Set<String> = emptySet(),
    override val isLoading: Boolean = false,
) : UiState

class CoursesViewModel(
    private val getCourses: GetCoursesUseCase,
    private val getFavorites: GetFavoritesUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
) {
    private val _state = MutableStateFlow(CoursesState())
    val state: StateFlow<CoursesState> = _state.asStateFlow()
    private val scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main)

    fun load() {
        scope.launch {
            _state.update { it.copy(isLoading = true) }
            getCourses().collect { list -> _state.update { it.copy(courses = list, isLoading = false) } }
        }
        scope.launch { getFavorites().collect { favs -> _state.update { it.copy(favorites = favs) } } }
    }

    fun toggleFav(id: String) {
        scope.launch { toggleFavorite(id) }
    }
}

@Composable
fun CoursesCatalogScreen(
    viewModel: CoursesViewModel,
    onOpenCourse: (String) -> Unit,
    onBack: () -> Unit,
) {
    val state by viewModel.state.collectAsState()
    LaunchedEffect(Unit) { viewModel.load() }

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
                Column {
                    Text("Catálogo de cursos", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(
                        "${state.courses.size} cursos disponibles",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        when {
            state.isLoading -> items(3) { CourseCardSkeleton() }
            state.courses.isEmpty() -> item {
                EmptyState(
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    title = "Sin cursos",
                    subtitle = "Aún no hay cursos disponibles.",
                )
            }
            else -> items(state.courses, key = { it.id }) { course ->
                CourseCatalogCard(
                    course = course,
                    favorite = state.favorites.contains(course.id),
                    onClick = { onOpenCourse(course.id) },
                    onToggleFavorite = { viewModel.toggleFav(course.id) },
                )
            }
        }
    }
}

@Composable
internal fun CourseCatalogCard(
    course: Course,
    favorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    MedAtlasCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            NetworkImage(
                url = course.imageUrl,
                contentDescription = course.title,
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(16.dp)),
                fallbackIcon = Icons.AutoMirrored.Filled.MenuBook,
            )
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                if (course.category.isNotBlank()) {
                    Text(course.category.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
                Text(course.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(course.teacher, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    if (favorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = "Favorito",
                    tint = if (favorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("${course.durationHours}h · ${course.lessonCount} lecciones", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.weight(1f))
            Text(statusLabel(course.progressPercent), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(6.dp))
        LinearProgressIndicator(progress = { course.progressPercent / 100f }, modifier = Modifier.fillMaxWidth())
    }
}

internal fun statusLabel(progress: Int): String = when {
    progress >= 100 -> "Completado"
    progress > 0 -> "En curso · $progress%"
    else -> "No iniciado"
}

@Composable
private fun CourseCardSkeleton() {
    MedAtlasCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SkeletonBox(Modifier.size(64.dp), height = 64.dp, cornerRadius = 16.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                SkeletonBox(Modifier.fillMaxWidth(0.6f), height = 16.dp)
                Spacer(Modifier.height(8.dp))
                SkeletonBox(Modifier.fillMaxWidth(0.4f), height = 12.dp)
            }
        }
        Spacer(Modifier.height(12.dp))
        SkeletonBox(Modifier.fillMaxWidth(), height = 8.dp)
    }
}
