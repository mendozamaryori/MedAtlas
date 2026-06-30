package com.medatlas.features.profile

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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.medatlas.core.common.UiState
import com.medatlas.core.theme.AchievementBadge
import com.medatlas.core.theme.MedAtlasCard
import com.medatlas.domain.model.Achievement
import com.medatlas.domain.usecase.GetAchievementsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AchievementsState(
    val achievements: List<Achievement> = emptyList(),
    override val isLoading: Boolean = false,
) : UiState {
    val unlockedCount: Int get() = achievements.count { it.unlocked }
}

class AchievementsViewModel(
    private val getAchievements: GetAchievementsUseCase,
    private val userId: String,
) {
    private val _state = MutableStateFlow(AchievementsState())
    val state: StateFlow<AchievementsState> = _state.asStateFlow()
    private val scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main)

    fun load() {
        scope.launch {
            _state.update { it.copy(isLoading = true) }
            getAchievements(userId).collect { list -> _state.update { it.copy(achievements = list, isLoading = false) } }
        }
    }
}

private fun iconFor(id: String): ImageVector = when (id) {
    "first_lesson" -> Icons.Filled.Star
    "ten_hours" -> Icons.Filled.Schedule
    "streak_7" -> Icons.Filled.LocalFireDepartment
    "perfect_quiz" -> Icons.Filled.Quiz
    "ten_lessons" -> Icons.AutoMirrored.Filled.MenuBook
    "quiz_master" -> Icons.Filled.School
    else -> Icons.Filled.EmojiEvents
}

@Composable
fun AchievementsScreen(viewModel: AchievementsViewModel, onBack: () -> Unit) {
    val state by viewModel.state.collectAsState()
    LaunchedEffect(Unit) { viewModel.load() }

    val total = state.achievements.size
    val unlocked = state.unlockedCount
    val ratio = if (total == 0) 0f else unlocked.toFloat() / total

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(Modifier.fillMaxWidth().height(56.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
            }
            Spacer(Modifier.width(4.dp))
            Text("Logros", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }

        MedAtlasCard(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            Text(
                "$unlocked de $total desbloqueados",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(progress = { ratio }, modifier = Modifier.fillMaxWidth())
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(state.achievements, key = { it.id }) { a ->
                AchievementBadge(
                    icon = iconFor(a.id),
                    label = a.title,
                    unlocked = a.unlocked,
                )
            }
        }
    }
}
