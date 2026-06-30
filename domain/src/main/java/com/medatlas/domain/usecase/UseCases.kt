package com.medatlas.domain.usecase

import com.medatlas.core.common.AppException
import com.medatlas.core.common.AppResult
import com.medatlas.domain.model.AnatomyModel
import com.medatlas.domain.model.ChatMessage
import com.medatlas.domain.model.User
import com.medatlas.domain.model.UserProgress
import com.medatlas.domain.repository.AiRepository
import com.medatlas.domain.repository.AnatomyRepository
import com.medatlas.domain.repository.AuthRepository
import com.medatlas.domain.repository.CourseRepository
import com.medatlas.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.Flow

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
        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            return AppResult.Error(AppException("Nombre, email y contraseña son obligatorios"))
        }
        if (password.length < 6) {
            return AppResult.Error(AppException("La contraseña debe tener al menos 6 caracteres"))
        }
        return authRepository.register(name, email, password)
    }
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

class SaveProgressUseCase(private val repo: ProgressRepository) {
    suspend operator fun invoke(progress: UserProgress) = repo.saveProgress(progress)
}
