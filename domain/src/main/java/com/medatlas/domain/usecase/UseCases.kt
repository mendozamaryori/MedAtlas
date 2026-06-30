package com.medatlas.domain.usecase

import com.medatlas.core.common.AppException
import com.medatlas.core.common.AppResult
import com.medatlas.domain.model.Achievement
import com.medatlas.domain.model.AnatomyModel
import com.medatlas.domain.model.ChatMessage
import com.medatlas.domain.model.Lesson
import com.medatlas.domain.model.Question
import com.medatlas.domain.model.QuizResult
import com.medatlas.domain.model.User
import com.medatlas.domain.model.UserProgress
import com.medatlas.domain.repository.AiRepository
import com.medatlas.domain.repository.AnatomyRepository
import com.medatlas.domain.repository.AuthRepository
import com.medatlas.domain.repository.CertificateRepository
import com.medatlas.domain.repository.CourseRepository
import com.medatlas.domain.repository.FavoritesRepository
import com.medatlas.domain.repository.LessonRepository
import com.medatlas.domain.repository.ProgressRepository
import com.medatlas.domain.repository.QuizRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class LoginUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(email: String, password: String): AppResult<User> {
        if (email.isBlank() || password.isBlank()) {
            return AppResult.Error(AppException("Email y contraseña son obligatorios"))
        }
        return authRepository.loginWithEmail(email, password)
    }
}

class RegisterUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(name: String, email: String, password: String): AppResult<User> {
        val cleanName = name.trim()
        val cleanEmail = email.trim()
        if (cleanName.isBlank() || cleanEmail.isBlank() || password.isBlank()) {
            return AppResult.Error(AppException("Nombre, email y contraseña son obligatorios"))
        }
        if (cleanName.length < 2) {
            return AppResult.Error(AppException("El nombre debe tener al menos 2 caracteres"))
        }
        if (!EMAIL_REGEX.matches(cleanEmail)) {
            return AppResult.Error(AppException("Ingresa un correo electrónico válido"))
        }
        if (password.length < 6) {
            return AppResult.Error(AppException("La contraseña debe tener al menos 6 caracteres"))
        }
        return authRepository.register(cleanName, cleanEmail, password)
    }

    companion object {
        val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }
}

class GetCurrentUserUseCase(private val authRepository: AuthRepository) {
    operator fun invoke(): Flow<User?> = authRepository.currentUser
}

class LogoutUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke() = authRepository.logout()
}

class GetModelsUseCase(private val repo: AnatomyRepository) {
    operator fun invoke(): Flow<List<AnatomyModel>> = repo.getModels()
}

class SearchOrgansUseCase(private val repo: AnatomyRepository) {
    suspend operator fun invoke(query: String): AppResult<List<AnatomyModel>> =
        if (query.isBlank()) AppResult.Error(AppException("Búsqueda vacía"))
        else repo.searchOrgans(query)
}

class AskAiUseCase(private val repo: AiRepository) {
    suspend operator fun invoke(userId: String, question: String): AppResult<ChatMessage> =
        if (question.isBlank()) AppResult.Error(AppException("Pregunta vacía"))
        else repo.askQuestion(userId, question)
}

class GetChatHistoryUseCase(private val repo: AiRepository) {
    operator fun invoke(userId: String) = repo.getChatHistory(userId)
}

class GetCoursesUseCase(private val repo: CourseRepository) {
    operator fun invoke() = repo.getCourses()
}

class GetUserProgressUseCase(private val repo: ProgressRepository) {
    operator fun invoke(userId: String) = repo.getUserProgress(userId)
}

class GetLessonsUseCase(private val repo: LessonRepository) {
    operator fun invoke(courseId: String): Flow<List<Lesson>> = repo.getLessons(courseId)
}

class GetLessonUseCase(private val repo: LessonRepository) {
    operator fun invoke(lessonId: String): Flow<Lesson?> = repo.getLesson(lessonId)
}

class GetAllLessonsUseCase(private val repo: LessonRepository) {
    operator fun invoke(): Flow<List<Lesson>> = repo.getAllLessons()
}

class CompleteLessonUseCase(private val progressRepo: ProgressRepository) {
    /** Marca una lección como completada y suma su tiempo al progreso del usuario. */
    suspend operator fun invoke(current: UserProgress, lessonId: String, durationMin: Int) = progressRepo.saveProgress(
        current.copy(
            completedLessons = (current.completedLessons + lessonId).distinct(),
            studyTimeMinutes = current.studyTimeMinutes + durationMin,
        ),
    )
}

class GetFavoritesUseCase(private val repo: FavoritesRepository) {
    operator fun invoke(): Flow<Set<String>> = repo.favorites
}

class ToggleFavoriteUseCase(private val repo: FavoritesRepository) {
    suspend operator fun invoke(id: String) = repo.toggle(id)
}

class GetQuizQuestionsUseCase(private val repo: QuizRepository) {
    operator fun invoke(courseId: String): Flow<List<Question>> = repo.getQuestions(courseId)
}

class SaveQuizResultUseCase(private val repo: QuizRepository) {
    suspend operator fun invoke(result: QuizResult) = repo.saveResult(result)
}

class GetQuizResultsUseCase(private val repo: QuizRepository) {
    operator fun invoke(userId: String): Flow<List<QuizResult>> = repo.getResults(userId)
}

class IssueCertificateUseCase(private val repo: CertificateRepository) {
    suspend operator fun invoke(courseId: String): Long = repo.issueIfAbsent(courseId)
}

class GetIssuedCertificatesUseCase(private val repo: CertificateRepository) {
    operator fun invoke(): Flow<Map<String, Long>> = repo.issued
}

/**
 * Calcula los logros desbloqueados a partir del progreso del usuario y sus quizzes.
 * Las reglas son deterministas y se recalculan de forma reactiva.
 */
class GetAchievementsUseCase(
    private val progressRepo: ProgressRepository,
    private val quizRepo: QuizRepository,
) {
    operator fun invoke(userId: String): Flow<List<Achievement>> =
        combine(progressRepo.getUserProgress(userId), quizRepo.getResults(userId)) { progress, results ->
            val perfectQuiz = results.any { it.total > 0 && it.correct == it.total }
            listOf(
                Achievement(
                    "first_lesson",
                    "Primer paso",
                    "Completa tu primera lección",
                    progress.completedLessons.isNotEmpty(),
                ),
                Achievement(
                    "ten_hours",
                    "Maratón de estudio",
                    "Acumula 10 horas de estudio",
                    progress.studyTimeMinutes >= 600,
                ),
                Achievement(
                    "streak_7",
                    "Constancia",
                    "Mantén una racha de 7 días",
                    progress.streakDays >= 7,
                ),
                Achievement(
                    "perfect_quiz",
                    "Puntaje perfecto",
                    "Responde un quiz sin errores",
                    perfectQuiz,
                ),
                Achievement(
                    "ten_lessons",
                    "Aprendiz dedicado",
                    "Completa 10 lecciones",
                    progress.completedLessons.size >= 10,
                ),
                Achievement(
                    "quiz_master",
                    "Examinado",
                    "Realiza 5 quizzes",
                    results.size >= 5,
                ),
            )
        }
}

class SaveProgressUseCase(private val repo: ProgressRepository) {
    suspend operator fun invoke(progress: UserProgress) = repo.saveProgress(progress)
}
