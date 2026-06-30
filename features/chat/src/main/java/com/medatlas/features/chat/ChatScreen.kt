package com.medatlas.features.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.medatlas.core.common.AppResult
import com.medatlas.core.common.UiState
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
        scope.launch { history(userId).collect { _state.update { s -> s.copy(messages = it) } } }
    }

    fun onInput(v: String) = _state.update { it.copy(input = v) }

    fun send() {
        val q = _state.value.input.trim()
        if (q.isBlank()) return
        scope.launch {
            _state.update { it.copy(isLoading = true, input = "") }
            when (ask(userId, q)) {
                is AppResult.Success -> _state.update { it.copy(isLoading = false) }
                is AppResult.Error -> _state.update { it.copy(isLoading = false) }
            }
        }
    }
}

@Composable
fun ChatScreen(viewModel: ChatViewModel) {
    val state by viewModel.state.collectAsState()
    LaunchedEffect(Unit) { viewModel.load() }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Asistente IA", style = MaterialTheme.typography.headlineMedium)
        LazyColumn(Modifier.weight(1f).padding(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.messages, key = { it.id }) { msg ->
                val align = if (msg.isFromUser) Alignment.End else Alignment.Start
                val bg = if (msg.isFromUser) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                Box(Modifier.fillMaxWidth(), contentAlignment = if (msg.isFromUser) Alignment.CenterEnd else Alignment.CenterStart) {
                    Text(msg.content, Modifier.background(bg, RoundedCornerShape(12.dp)).padding(12.dp).widthIn(max = 280.dp))
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(state.input, viewModel::onInput, Modifier.weight(1f), placeholder = { Text("Pregunta...") })
            Spacer(Modifier.width(8.dp))
            IconButton(viewModel::send, enabled = !state.isLoading) { Text("→") }
        }
    }
}
