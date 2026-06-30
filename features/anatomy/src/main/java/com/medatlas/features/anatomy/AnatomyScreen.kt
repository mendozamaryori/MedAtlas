package com.medatlas.features.anatomy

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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.medatlas.core.common.AppResult
import com.medatlas.core.common.UiState
import com.medatlas.core.theme.EmptyState
import com.medatlas.core.theme.ImageAngleViewer
import com.medatlas.core.theme.MedAtlasCard
import com.medatlas.core.theme.SkeletonBox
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
            getModels().collect { list -> _state.update { s -> s.copy(models = list, isLoading = false) } }
        }
    }

    fun search(query: String) {
        _state.update { it.copy(query = query) }
        if (query.isBlank()) {
            load()
            return
        }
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
    var fullScreen by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { viewModel.load() }

    LazyColumn(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column {
                Text("Biblioteca", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(
                    "Estructuras anatómicas · desliza para verlas en distintos ángulos",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item {
            OutlinedTextField(
                value = state.query,
                onValueChange = viewModel::search,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Buscar órganos o estructuras") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
            )
        }

        state.selected?.let { model ->
            item { SelectedModelCard(model, onFullScreen = { fullScreen = true }) }
        }

        when {
            state.isLoading -> items(3) { ModelSkeleton() }
            state.models.isEmpty() -> item {
                EmptyState(
                    icon = Icons.Filled.ViewInAr,
                    title = "Sin resultados",
                    subtitle = "No encontramos modelos para tu búsqueda.",
                )
            }
            else -> items(state.models, key = { it.id }) { model ->
                ModelCard(model, selected = state.selected?.id == model.id) { viewModel.select(model) }
            }
        }
    }

    if (fullScreen) {
        state.selected?.let { model ->
            FullScreenModelDialog(model, onDismiss = { fullScreen = false })
        }
    }
}

@Composable
private fun ModelCard(model: AnatomyModel, selected: Boolean, onClick: () -> Unit) {
    MedAtlasCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(52.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.ViewInAr, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(model.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    model.category,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    model.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                )
            }
        }
    }
}

@Composable
private fun SelectedModelCard(model: AnatomyModel, onFullScreen: () -> Unit) {
    MedAtlasCard {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text(model.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            IconButton(onClick = onFullScreen) {
                Icon(Icons.Filled.Fullscreen, contentDescription = "Pantalla completa")
            }
        }
        Spacer(Modifier.height(8.dp))
        ImageAngleViewer(
            imageUrls = model.imageUrls,
            contentDescription = model.title,
            modifier = Modifier.fillMaxWidth().height(260.dp),
        )
        if (model.organs.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Text("Estructuras", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                model.organs.take(4).forEach { organ ->
                    AssistChip(onClick = {}, label = { Text(organ) })
                }
            }
        }
    }
}

@Composable
private fun FullScreenModelDialog(model: AnatomyModel, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.scrim) {
            Column(Modifier.fillMaxSize()) {
                Row(
                    Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        model.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.inverseOnSurface,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Cerrar", tint = MaterialTheme.colorScheme.inverseOnSurface)
                    }
                }
                ImageAngleViewer(imageUrls = model.imageUrls, contentDescription = model.title, modifier = Modifier.weight(1f).fillMaxWidth())
                if (model.description.isNotBlank()) {
                    Text(
                        model.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.inverseOnSurface,
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ModelSkeleton() {
    MedAtlasCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SkeletonBox(Modifier.size(52.dp), height = 52.dp, cornerRadius = 14.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                SkeletonBox(Modifier.fillMaxWidth(0.6f), height = 16.dp)
                Spacer(Modifier.height(8.dp))
                SkeletonBox(Modifier.fillMaxWidth(), height = 12.dp)
            }
        }
    }
}
