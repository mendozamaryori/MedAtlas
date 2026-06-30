package com.medatlas.features.quiz

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.medatlas.core.common.AppResult
import com.medatlas.core.common.UiState
import com.medatlas.core.theme.EmptyState
import com.medatlas.core.theme.MedAtlasCard
import com.medatlas.core.theme.ProgressRing
import com.medatlas.domain.model.Question
import com.medatlas.domain.model.QuizResult
import com.medatlas.domain.usecase.GetQuizQuestionsUseCase
import com.medatlas.domain.usecase.SaveQuizResultUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QuizUiState(
    val questions: List<Question> = emptyList(),
    val currentIndex: Int = 0,
    val answers: List<Int> = emptyList(),
    val finished: Boolean = false,
    val saved: Boolean = false,
    override val isLoading: Boolean = false,
) : UiState {
    val current: Question? get() = questions.getOrNull(currentIndex)
    val selected: Int get() = answers.getOrElse(currentIndex) { -1 }
    val correctCount: Int get() = questions.indices.count { answers.getOrElse(it) { -1 } == questions[it].correctIndex }
}

class QuizViewModel(
    private val getQuestions: GetQuizQuestionsUseCase,
    private val saveResult: SaveQuizResultUseCase,
    private val userId: String,
) {
    private val _state = MutableStateFlow(QuizUiState())
    val state: StateFlow<QuizUiState> = _state.asStateFlow()
    private val scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main)
    private var courseId: String = ""

    fun load(courseId: String) {
        this.courseId = courseId
        scope.launch {
            _state.update { it.copy(isLoading = true) }
            getQuestions(courseId).collect { qs ->
                _state.update {
                    it.copy(questions = qs, answers = List(qs.size) { -1 }, isLoading = false)
                }
            }
        }
    }

    fun select(option: Int) {
        val s = _state.value
        if (s.selected != -1) return
        val updated = s.answers.toMutableList().also { it[s.currentIndex] = option }
        _state.update { it.copy(answers = updated) }
    }

    fun next() {
        val s = _state.value
        if (s.currentIndex < s.questions.lastIndex) {
            _state.update { it.copy(currentIndex = it.currentIndex + 1) }
        } else {
            finish()
        }
    }

    private fun finish() {
        val s = _state.value
        _state.update { it.copy(finished = true) }
        scope.launch {
            val result = QuizResult(
                userId = userId,
                courseId = courseId,
                correct = s.correctCount,
                total = s.questions.size,
                timestamp = System.currentTimeMillis(),
            )
            if (saveResult(result) is AppResult.Success) {
                _state.update { it.copy(saved = true) }
            }
        }
    }

    fun retry() {
        _state.update {
            it.copy(currentIndex = 0, answers = List(it.questions.size) { -1 }, finished = false, saved = false)
        }
    }
}

@Composable
fun QuizScreen(viewModel: QuizViewModel, courseId: String, onBack: () -> Unit) {
    val state by viewModel.state.collectAsState()
    LaunchedEffect(courseId) { viewModel.load(courseId) }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
            }
            Spacer(Modifier.width(4.dp))
            Text("Quiz", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }

        when {
            state.isLoading -> Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
            state.questions.isEmpty() -> EmptyState(
                icon = Icons.Filled.Quiz,
                title = "Sin preguntas",
                subtitle = "Este curso aún no tiene un quiz disponible.",
            )
            state.finished -> QuizResults(state, viewModel::retry, onBack)
            else -> QuizQuestion(state, viewModel::select, viewModel::next)
        }
    }
}

@Composable
private fun QuizQuestion(state: QuizUiState, onSelect: (Int) -> Unit, onNext: () -> Unit) {
    val q = state.current ?: return
    val answered = state.selected != -1
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                "Pregunta ${state.currentIndex + 1} de ${state.questions.size}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { (state.currentIndex + 1f) / state.questions.size },
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).height(8.dp),
            )
        }
        item {
            MedAtlasCard {
                Text(q.text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }
        }
        items(q.options.indices.toList()) { i ->
            OptionRow(
                text = q.options[i],
                state = optionState(i, state.selected, q.correctIndex, answered),
                onClick = { onSelect(i) },
            )
        }
        if (answered && q.explanation.isNotBlank()) {
            item {
                MedAtlasCard {
                    Text("Explicación", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(4.dp))
                    Text(q.explanation, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        item {
            AnimatedVisibility(visible = answered) {
                Button(onClick = onNext, modifier = Modifier.fillMaxWidth()) {
                    Text(if (state.currentIndex < state.questions.lastIndex) "Siguiente" else "Ver resultados")
                }
            }
        }
    }
}

private enum class OptState { NEUTRAL, CORRECT, WRONG }

private fun optionState(index: Int, selected: Int, correctIndex: Int, answered: Boolean): OptState = when {
    !answered -> OptState.NEUTRAL
    index == correctIndex -> OptState.CORRECT
    index == selected -> OptState.WRONG
    else -> OptState.NEUTRAL
}

@Composable
private fun OptionRow(text: String, state: OptState, onClick: () -> Unit) {
    val border = when (state) {
        OptState.CORRECT -> MaterialTheme.colorScheme.primary
        OptState.WRONG -> MaterialTheme.colorScheme.error
        OptState.NEUTRAL -> MaterialTheme.colorScheme.outline
    }
    val bg = when (state) {
        OptState.CORRECT -> MaterialTheme.colorScheme.primaryContainer
        OptState.WRONG -> MaterialTheme.colorScheme.errorContainer
        OptState.NEUTRAL -> MaterialTheme.colorScheme.surface
    }
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        when (state) {
            OptState.CORRECT -> Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            OptState.WRONG -> Icon(Icons.Filled.Cancel, contentDescription = null, tint = MaterialTheme.colorScheme.error)
            OptState.NEUTRAL -> {}
        }
    }
}

@Composable
private fun QuizResults(state: QuizUiState, onRetry: () -> Unit, onBack: () -> Unit) {
    val percent = if (state.questions.isEmpty()) 0 else (state.correctCount * 100) / state.questions.size
    val message = when {
        percent >= 90 -> "¡Excelente dominio!"
        percent >= 70 -> "¡Buen trabajo!"
        percent >= 50 -> "Vas por buen camino."
        else -> "Repasa el material e inténtalo de nuevo."
    }
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            Spacer(Modifier.height(8.dp))
            ProgressRing(progress = percent / 100f, centerLabel = "$percent%")
            Spacer(Modifier.height(12.dp))
            Text(message, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text(
                "${state.correctCount} de ${state.questions.size} correctas",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        item {
            Text(
                "Revisión",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        items(state.questions) { q ->
            val chosen = state.answers.getOrElse(state.questions.indexOf(q)) { -1 }
            val ok = chosen == q.correctIndex
            MedAtlasCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (ok) Icons.Filled.CheckCircle else Icons.Filled.Cancel,
                        contentDescription = null,
                        tint = if (ok) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(q.text, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "Respuesta: ${q.options.getOrNull(q.correctIndex).orEmpty()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                if (q.explanation.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(q.explanation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        item {
            Button(onClick = onRetry, modifier = Modifier.fillMaxWidth()) { Text("Reintentar") }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Volver al curso") }
        }
    }
}
