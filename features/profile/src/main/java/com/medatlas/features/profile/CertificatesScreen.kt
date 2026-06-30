package com.medatlas.features.profile

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.medatlas.core.common.UiState
import com.medatlas.core.theme.EmptyState
import com.medatlas.domain.model.Certificate
import com.medatlas.domain.model.Course
import com.medatlas.domain.model.User
import com.medatlas.domain.usecase.GetAllLessonsUseCase
import com.medatlas.domain.usecase.GetCoursesUseCase
import com.medatlas.domain.usecase.GetCurrentUserUseCase
import com.medatlas.domain.usecase.GetIssuedCertificatesUseCase
import com.medatlas.domain.usecase.GetUserProgressUseCase
import com.medatlas.domain.usecase.IssueCertificateUseCase
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CertificatesState(
    val completedCourses: List<Course> = emptyList(),
    val issued: Map<String, Long> = emptyMap(),
    val user: User? = null,
    override val isLoading: Boolean = false,
) : UiState {
    val certificates: List<Certificate>
        get() = completedCourses.map { c ->
            Certificate(
                courseId = c.id,
                courseTitle = c.title,
                studentName = user?.name ?: "Estudiante",
                issuedAt = issued[c.id] ?: System.currentTimeMillis(),
            )
        }.sortedByDescending { it.issuedAt }
}

class CertificatesViewModel(
    private val getCourses: GetCoursesUseCase,
    private val getAllLessons: GetAllLessonsUseCase,
    private val getProgress: GetUserProgressUseCase,
    private val getCurrentUser: GetCurrentUserUseCase,
    private val getIssued: GetIssuedCertificatesUseCase,
    private val issueCertificate: IssueCertificateUseCase,
    private val userId: String,
) {
    private val _state = MutableStateFlow(CertificatesState())
    val state: StateFlow<CertificatesState> = _state.asStateFlow()
    private val scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main)

    fun load() {
        scope.launch {
            _state.update { it.copy(isLoading = true) }
            combine(getCourses(), getAllLessons(), getProgress(userId)) { courses, lessons, progress ->
                val done = progress.completedLessons.toSet()
                courses.filter { course ->
                    val courseLessons = lessons.filter { it.courseId == course.id }
                    courseLessons.isNotEmpty() && courseLessons.all { done.contains(it.id) }
                }
            }.collect { completed ->
                completed.forEach { issueCertificate(it.id) }
                _state.update { it.copy(completedCourses = completed, isLoading = false) }
            }
        }
        scope.launch { getIssued().collect { map -> _state.update { it.copy(issued = map) } } }
        scope.launch { getCurrentUser().collect { u -> _state.update { it.copy(user = u) } } }
    }
}

@Composable
fun CertificatesScreen(viewModel: CertificatesViewModel, onBack: () -> Unit) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    LaunchedEffect(Unit) { viewModel.load() }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(Modifier.fillMaxWidth().height(56.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
            }
            Spacer(Modifier.width(4.dp))
            Text("Certificados", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }

        if (state.certificates.isEmpty()) {
            EmptyState(
                icon = Icons.Filled.WorkspacePremium,
                title = "Aún no tienes certificados",
                subtitle = "Completa todas las lecciones de un curso para obtener tu certificado.",
            )
        } else {
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                items(state.certificates, key = { it.courseId }) { cert ->
                    CertificateCard(cert) { shareCertificate(context, cert) }
                }
            }
        }
    }
}

@Composable
private fun CertificateCard(cert: Certificate, onShare: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(20.dp))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            Icons.Filled.WorkspacePremium,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.height(40.dp),
        )
        Spacer(Modifier.height(8.dp))
        Text("CERTIFICADO DE FINALIZACIÓN", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(12.dp))
        Text("Se otorga a", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(cert.studentName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text("por completar con éxito el curso", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(cert.courseTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(12.dp))
        Text("MedAtlas · ${formatDate(cert.issuedAt)}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(16.dp))
        OutlinedButton(onClick = onShare, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Filled.Share, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Compartir")
        }
    }
}

private fun shareCertificate(context: Context, cert: Certificate) {
    val text = "🎓 ¡He completado el curso \"${cert.courseTitle}\" en MedAtlas!\n" +
        "Otorgado a ${cert.studentName} el ${formatDate(cert.issuedAt)}."
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "Compartir certificado"))
}

private fun formatDate(timestamp: Long): String =
    SimpleDateFormat("dd 'de' MMMM 'de' yyyy", Locale("es")).format(Date(timestamp))
