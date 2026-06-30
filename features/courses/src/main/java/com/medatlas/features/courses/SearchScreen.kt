package com.medatlas.features.courses

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.medatlas.core.common.UiState
import com.medatlas.core.theme.EmptyState
import com.medatlas.core.theme.MedAtlasCard
import com.medatlas.core.theme.SectionHeader
import com.medatlas.domain.model.AnatomyModel
import com.medatlas.domain.model.Course
import com.medatlas.domain.model.Lesson
import com.medatlas.domain.usecase.GetAllLessonsUseCase
import com.medatlas.domain.usecase.GetCoursesUseCase
import com.medatlas.domain.usecase.GetModelsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SearchState(
    val query: String = "",
    val courses: List<Course> = emptyList(),
    val lessons: List<Lesson> = emptyList(),
    val models: List<AnatomyModel> = emptyList(),
    override val isLoading: Boolean = false,
) : UiState {
    private val q get() = query.trim().lowercase()
    val hasQuery get() = q.length >= 2

    val matchedCourses: List<Course>
        get() = if (!hasQuery) emptyList() else courses.filter {
            it.title.lowercase().contains(q) || it.description.lowercase().contains(q) || it.category.lowercase().contains(q)
        }

    val matchedLessons: List<Lesson>
        get() = if (!hasQuery) emptyList() else lessons.filter {
            it.title.lowercase().contains(q) || it.content.lowercase().contains(q)
        }

    val matchedModels: List<AnatomyModel>
        get() = if (!hasQuery) emptyList() else models.filter {
            it.title.lowercase().contains(q) ||
                it.category.lowercase().contains(q) ||
                it.organs.any { o -> o.lowercase().contains(q) }
        }

    val totalMatches get() = matchedCourses.size + matchedLessons.size + matchedModels.size
}

class SearchViewModel(
    private val getCourses: GetCoursesUseCase,
    private val getAllLessons: GetAllLessonsUseCase,
    private val getModels: GetModelsUseCase,
) {
    private val _state = MutableStateFlow(SearchState())
    val state: StateFlow<SearchState> = _state.asStateFlow()
    private val scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main)

    fun load() {
        scope.launch { getCourses().collect { c -> _state.update { it.copy(courses = c) } } }
        scope.launch { getAllLessons().collect { l -> _state.update { it.copy(lessons = l) } } }
        scope.launch { getModels().collect { m -> _state.update { it.copy(models = m) } } }
    }

    fun onQueryChange(value: String) {
        _state.update { it.copy(query = value) }
    }
}

@Composable
fun SearchScreen(
    viewModel: SearchViewModel,
    onOpenCourse: (String) -> Unit,
    onOpenLesson: (String) -> Unit,
    onBack: () -> Unit,
) {
    val state by viewModel.state.collectAsState()
    androidx.compose.runtime.LaunchedEffect(Unit) { viewModel.load() }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
            }
            OutlinedTextField(
                value = state.query,
                onValueChange = viewModel::onQueryChange,
                modifier = Modifier.weight(1f),
                placeholder = { Text("Buscar cursos, lecciones, estructuras…") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
            )
        }

        when {
            !state.hasQuery -> EmptyState(
                icon = Icons.Filled.Search,
                title = "Busca en MedAtlas",
                subtitle = "Escribe al menos 2 letras para encontrar cursos, lecciones y estructuras anatómicas.",
            )
            state.totalMatches == 0 -> EmptyState(
                icon = Icons.Filled.Search,
                title = "Sin resultados",
                subtitle = "No encontramos nada para \"${state.query}\". Prueba con otro término.",
            )
            else -> LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (state.matchedCourses.isNotEmpty()) {
                    item { SectionHeader("Cursos") }
                    items(state.matchedCourses, key = { "c-${it.id}" }) { c ->
                        ResultRow(Icons.Filled.School, c.title, c.category.ifBlank { "Curso" }) { onOpenCourse(c.id) }
                    }
                }
                if (state.matchedLessons.isNotEmpty()) {
                    item { SectionHeader("Lecciones") }
                    items(state.matchedLessons, key = { "l-${it.id}" }) { l ->
                        ResultRow(Icons.AutoMirrored.Filled.MenuBook, l.title, "${l.durationMin} min") { onOpenLesson(l.id) }
                    }
                }
                if (state.matchedModels.isNotEmpty()) {
                    item { SectionHeader("Estructuras 3D") }
                    items(state.matchedModels, key = { "m-${it.id}" }) { m ->
                        ResultRow(Icons.Filled.ViewInAr, m.title, m.category, onClick = null)
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultRow(icon: ImageVector, title: String, subtitle: String, onClick: (() -> Unit)?) {
    MedAtlasCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
