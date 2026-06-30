package com.medatlas.domain.repository

import com.medatlas.core.common.AppResult
import com.medatlas.domain.model.AnatomyModel
import com.medatlas.domain.model.AppSettings
import com.medatlas.domain.model.ChatMessage
import com.medatlas.domain.model.Course
import com.medatlas.domain.model.Lesson
import com.medatlas.domain.model.Question
import com.medatlas.domain.model.QuizResult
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

interface LessonRepository {
    fun getLessons(courseId: String): Flow<List<Lesson>>
    fun getLesson(lessonId: String): Flow<Lesson?>
    fun getAllLessons(): Flow<List<Lesson>>
}

interface FavoritesRepository {
    val favorites: Flow<Set<String>>
    suspend fun toggle(id: String)
    suspend fun isFavorite(id: String): Boolean
}

interface CertificateRepository {
    /** courseId -> timestamp de emisión. */
    val issued: Flow<Map<String, Long>>
    suspend fun issueIfAbsent(courseId: String): Long
}

interface QuizRepository {
    fun getQuestions(courseId: String): Flow<List<Question>>
    suspend fun saveResult(result: QuizResult): AppResult<Unit>
    fun getResults(userId: String): Flow<List<QuizResult>>
}

interface ProgressRepository {
    fun getUserProgress(userId: String): Flow<UserProgress>
    suspend fun saveProgress(progress: UserProgress): AppResult<Unit>
}

interface SettingsRepository {
    val settings: Flow<AppSettings>
    suspend fun setDarkMode(enabled: Boolean)
    suspend fun setLanguage(language: String)
    suspend fun setNotifications(enabled: Boolean)
}
