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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.medatlas.core.common.AppResult
import com.medatlas.core.common.UiState
import com.medatlas.core.theme.ImageAngleViewer
import com.medatlas.core.theme.MedAtlasCard
import com.medatlas.domain.model.AnatomyModel
import com.medatlas.domain.model.Lesson
import com.medatlas.domain.model.UserProgress
import com.medatlas.domain.usecase.AskAiUseCase
import com.medatlas.domain.usecase.CompleteLessonUseCase
import com.medatlas.domain.usecase.GetLessonUseCase
import com.medatlas.domain.usecase.GetModelsUseCase
import com.medatlas.domain.usecase.GetUserProgressUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LessonUiState(
    val lesson: Lesson? = null,
    val progress: UserProgress? = null,
    val models: List<AnatomyModel> = emptyList(),
    val aiAnswer: String = "",
    val isAsking: Boolean = false,
    override val isLoading: Boolean = false,
) : UiState

class LessonViewModel(
    private val getLesson: GetLessonUseCase,
    private val getProgress: GetUserProgressUseCase,
    private val getModels: GetModelsUseCase,
    private val completeLesson: CompleteLessonUseCase,
    private val ask: AskAiUseCase,
    private val userId: String,
) {
    private val _state = MutableStateFlow(LessonUiState())
    val state: StateFlow<LessonUiState> = _state.asStateFlow()
    private val scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main)

    fun load(lessonId: String) {
        scope.launch {
            _state.update { it.copy(isLoading = true) }
            getLesson(lessonId).collect { l -> _state.update { it.copy(lesson = l, isLoading = false) } }
        }
        scope.launch { getProgress(userId).collect { p -> _state.update { it.copy(progress = p) } } }
        scope.launch { getModels().collect { m -> _state.update { it.copy(models = m) } } }
    }

    fun markComplete() {
        val lesson = _state.value.lesson ?: return
        val progress = _state.value.progress ?: UserProgress(userId)
        scope.launch { completeLesson(progress, lesson.id, lesson.durationMin) }
    }

    fun askAi(question: String) {
        if (question.isBlank() || _state.value.isAsking) return
        scope.launch {
            _state.update { it.copy(isAsking = true, aiAnswer = "") }
            val answer = when (val r = ask(userId, question)) {
                is AppResult.Success -> r.data.content
                is AppResult.Error -> "No se pudo obtener respuesta del asistente. ${r.exception.message}"
            }
            _state.update { it.copy(isAsking = false, aiAnswer = answer) }
        }
    }

    fun summarize() {
        val lesson = _state.value.lesson ?: return
        askAi("Resume de forma breve y clara, para un estudiante de medicina, esta lección titulada '${lesson.title}': ${lesson.content}")
    }
}

@Composable
fun LessonScreen(viewModel: LessonViewModel, lessonId: String, onBack: () -> Unit) {
    val state by viewModel.state.collectAsState()
    var question by remember { mutableStateOf("") }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    LaunchedEffect(lessonId) { viewModel.load(lessonId) }

    val lesson = state.lesson
    val completed = lesson != null && state.progress?.completedLessons?.contains(lesson.id) == true
    val model = lesson?.let { l -> state.models.firstOrNull { it.id == l.modelId } }
    val angleImages = model?.imageUrls.orEmpty()

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
    LazyColumn(
        Modifier.fillMaxSize().padding(padding).background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
                Spacer(Modifier.width(4.dp))
                Text(
                    lesson?.title ?: "Lección",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        lesson?.let { l ->
            if (angleImages.isNotEmpty()) {
                item {
                    MedAtlasCard {
                        Text("Estructura anatómica", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(8.dp))
                        ImageAngleViewer(
                            imageUrls = angleImages,
                            contentDescription = model?.title,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(240.dp),
                        )
                    }
                }
            }

            item {
                MedAtlasCard {
                    Text("${l.durationMin} min de lectura", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(8.dp))
                    Text(l.content, style = MaterialTheme.typography.bodyMedium)
                }
            }

            item {
                MedAtlasCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text("Pregúntale a la IA", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = question,
                            onValueChange = { question = it },
                            modifier = Modifier.weight(1f),
                            placeholder = { Text("Duda sobre esta lección...") },
                            maxLines = 3,
                        )
                        Spacer(Modifier.width(8.dp))
                        IconButton(
                            onClick = {
                                viewModel.askAi(question)
                                question = ""
                            },
                            enabled = !state.isAsking && question.isNotBlank(),
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Preguntar", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(onClick = viewModel::summarize, enabled = !state.isAsking, modifier = Modifier.fillMaxWidth()) {
                        Text("Resumir esta lección con IA")
                    }
                    if (state.isAsking) {
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.height(18.dp).width(18.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                            Text("Consultando…", style = MaterialTheme.typography.bodySmall)
                        }
                    } else if (state.aiAnswer.isNotBlank()) {
                        Spacer(Modifier.height(12.dp))
                        Text(state.aiAnswer, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        viewModel.markComplete()
                        scope.launch { snackbarHostState.showSnackbar("¡Lección completada! 🎉") }
                    },
                    enabled = !completed,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Filled.Check, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (completed) "Lección completada" else "Marcar como completada")
                }
            }
        }
    }
    }
}
