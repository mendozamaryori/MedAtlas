package com.medatlas.domain.repository

import com.medatlas.core.common.AppResult
import com.medatlas.domain.model.AnatomyModel
import com.medatlas.domain.model.ChatMessage
import com.medatlas.domain.model.Course
import com.medatlas.domain.model.User
import com.medatlas.domain.model.UserProgress
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val currentUser: Flow<User?>
    suspend fun loginWithEmail(email: String, password: String): AppResult<User>
    suspend fun register(name: String, email: String, password: String): AppResult<User>
    suspend fun logout(): AppResult<Unit>
    suspend fun isLoggedIn(): Boolean
}

interface AnatomyRepository {
    fun getModels(): Flow<List<AnatomyModel>>
    suspend fun searchOrgans(query: String): AppResult<List<AnatomyModel>>
}

interface AiRepository {
    fun getChatHistory(userId: String): Flow<List<ChatMessage>>
    suspend fun askQuestion(userId: String, question: String): AppResult<ChatMessage>
}

interface CourseRepository {
    fun getCourses(): Flow<List<Course>>
}

interface ProgressRepository {
    fun getUserProgress(userId: String): Flow<UserProgress>
    suspend fun saveProgress(progress: UserProgress): AppResult<Unit>
}
