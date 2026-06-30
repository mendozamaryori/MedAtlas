package com.medatlas.features.anatomy

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.medatlas.core.common.AppResult
import com.medatlas.core.common.UiState
import com.medatlas.domain.model.AnatomyModel
import com.medatlas.domain.usecase.GetModelsUseCase
import com.medatlas.domain.usecase.SearchOrgansUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AnatomyState(
    val models: List<AnatomyModel> = emptyList(),
    val query: String = "",
    val selected: AnatomyModel? = null,
    override val isLoading: Boolean = false,
) : UiState

class AnatomyViewModel(
    private val getModels: GetModelsUseCase,
    private val search: SearchOrgansUseCase,
) {
    private val _state = MutableStateFlow(AnatomyState())
    val state: StateFlow<AnatomyState> = _state.asStateFlow()
    private val scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main)

    fun load() {
        scope.launch {
            _state.update { it.copy(isLoading = true) }
            getModels().collect { _state.update { s -> s.copy(models = it, isLoading = false) } }
        }
    }

    fun search(query: String) {
        _state.update { it.copy(query = query) }
        scope.launch {
            when (val r = search(query)) {
                is AppResult.Success<List<AnatomyModel>> -> _state.update { it.copy(models = r.data) }
                is AppResult.Error -> Unit
            }
        }
    }

    fun select(model: AnatomyModel?) = _state.update { it.copy(selected = model) }
}

@Composable
fun AnatomyScreen(viewModel: AnatomyViewModel) {
    val state by viewModel.state.collectAsState()
    LaunchedEffect(Unit) { viewModel.load() }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Modelos 3D", style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(state.query, viewModel::search, label = { Text("Buscar órganos") }, modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.models, key = { it.id }) { model ->
                Card(Modifier.fillMaxWidth().clickable { viewModel.select(model) }) {
                    Column(Modifier.padding(16.dp)) {
                        Text(model.title, style = MaterialTheme.typography.titleLarge)
                        Text(model.description, maxLines = 2)
                    }
                }
            }
        }
        state.selected?.let {
            Card(Modifier.fillMaxWidth().padding(top = 12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Column(Modifier.padding(16.dp)) {
                    Text("SceneView/Filament — ${it.glbUrl}")
                    Text("Órganos: ${it.organs.joinToString()}")
                }
            }
        }
    }
}
