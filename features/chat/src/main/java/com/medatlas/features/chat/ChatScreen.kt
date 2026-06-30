package com.medatlas.features.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.medatlas.core.common.AppResult
import com.medatlas.core.common.UiState
import com.medatlas.core.theme.EmptyState
import com.medatlas.domain.model.ChatMessage
import com.medatlas.domain.usecase.AskAiUseCase
import com.medatlas.domain.usecase.GetChatHistoryUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ChatState(
    val messages: List<ChatMessage> = emptyList(),
    val input: String = "",
    override val isLoading: Boolean = false,
) : UiState

class ChatViewModel(
    private val userId: String,
    private val history: GetChatHistoryUseCase,
    private val ask: AskAiUseCase,
) {
    private val _state = MutableStateFlow(ChatState())
    val state: StateFlow<ChatState> = _state.asStateFlow()
    private val scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main)

    fun load() {
        scope.launch { history(userId).collect { msgs -> _state.update { it.copy(messages = msgs) } } }
    }

    fun onInput(value: String) = _state.update { it.copy(input = value) }

    fun send() {
        val question = _state.value.input.trim()
        if (question.isBlank() || _state.value.isLoading) return
        scope.launch {
            _state.update { it.copy(isLoading = true, input = "") }
            when (ask(userId, question)) {
                is AppResult.Success -> _state.update { it.copy(isLoading = false) }
                is AppResult.Error -> _state.update { it.copy(isLoading = false) }
            }
        }
    }
}

private val quickPrompts = listOf(
    "Explícame el sistema cardiovascular",
    "Resume la anatomía del corazón",
    "Crea 5 preguntas de estudio sobre el cráneo",
    "¿Qué es el plexo braquial?",
)

@Composable
fun ChatScreen(viewModel: ChatViewModel) {
    val state by viewModel.state.collectAsState()
    val listState = rememberLazyListState()
    LaunchedEffect(Unit) { viewModel.load() }
    LaunchedEffect(state.messages.size, state.isLoading) {
        val count = state.messages.size + if (state.isLoading) 1 else 0
        if (count > 0) listState.animateScrollToItem(count - 1)
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(16.dp)) {
        Text("Asistente IA", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(
            "Pregunta lo que necesites sobre anatomía",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.padding(top = 8.dp))

        if (state.messages.isEmpty() && !state.isLoading) {
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                EmptyState(
                    icon = Icons.Filled.SmartToy,
                    title = "Tu tutor de anatomía",
                    subtitle = "Hazme una pregunta o elige una sugerencia para empezar.",
                )
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(state.messages, key = { it.id }) { msg -> MessageBubble(msg) }
                if (state.isLoading) {
                    item { TypingBubble() }
                }
            }
        }

        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            quickPrompts.forEach { prompt ->
                AssistChip(onClick = { viewModel.onInput(prompt) }, label = { Text(prompt) })
            }
        }
        Spacer(Modifier.padding(top = 8.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = state.input,
                onValueChange = viewModel::onInput,
                modifier = Modifier.weight(1f),
                placeholder = { Text("Escribe tu pregunta...") },
                maxLines = 4,
            )
            Spacer(Modifier.padding(start = 8.dp))
            IconButton(onClick = viewModel::send, enabled = !state.isLoading && state.input.isNotBlank()) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Enviar", tint = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun MessageBubble(msg: ChatMessage) {
    val bg = if (msg.isFromUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
    val fg = if (msg.isFromUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
    val shape = if (msg.isFromUser) {
        RoundedCornerShape(16.dp, 16.dp, 4.dp, 16.dp)
    } else {
        RoundedCornerShape(16.dp, 16.dp, 16.dp, 4.dp)
    }
    Box(
        Modifier.fillMaxWidth(),
        contentAlignment = if (msg.isFromUser) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        Text(
            msg.content,
            color = fg,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier
                .widthIn(max = 300.dp)
                .background(bg, shape)
                .padding(horizontal = 14.dp, vertical = 10.dp),
        )
    }
}

@Composable
private fun TypingBubble() {
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
        Text(
            "Escribiendo…",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier
                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp),
        )
    }
}
