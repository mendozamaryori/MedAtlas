package com.medatlas.data.repository

import com.medatlas.core.common.AppException
import com.medatlas.core.common.AppResult
import com.medatlas.data.mock.MockData
import com.medatlas.domain.model.AnatomyModel
import com.medatlas.domain.model.ChatMessage
import com.medatlas.domain.model.Course
import com.medatlas.domain.model.Lesson
import com.medatlas.domain.model.Question
import com.medatlas.domain.model.QuizResult
import com.medatlas.domain.model.User
import com.medatlas.domain.model.UserProgress
import com.medatlas.domain.repository.AiRepository
import com.medatlas.domain.repository.AnatomyRepository
import com.medatlas.domain.repository.AuthRepository
import com.medatlas.domain.repository.CourseRepository
import com.medatlas.domain.repository.LessonRepository
import com.medatlas.domain.repository.ProgressRepository
import com.medatlas.domain.repository.QuizRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlin.random.Random

class MockAuthRepository : AuthRepository {
    private val _user = MutableStateFlow<User?>(null)
    override val currentUser = _user.asStateFlow()

    override suspend fun loginWithEmail(email: String, password: String): AppResult<User> {
        delay(600)
        return if (email.contains("@") && password.length >= 6) {
            val user = MockData.demoUser.copy(email = email)
            _user.value = user
            AppResult.Success(user)
        } else AppResult.Error(AppException("Credenciales inválidas"))
    }

    override suspend fun register(name: String, email: String, password: String): AppResult<User> {
        delay(600)
        return if (name.isNotBlank() && email.contains("@") && password.length >= 6) {
            val user = MockData.demoUser.copy(name = name, email = email)
            _user.value = user
            AppResult.Success(user)
        } else AppResult.Error(AppException("Datos de registro inválidos"))
    }

    override suspend fun logout(): AppResult<Unit> {
        _user.value = null
        return AppResult.Success(Unit)
    }

    override suspend fun isLoggedIn() = _user.value != null
}

class MockAnatomyRepository : AnatomyRepository {
    override fun getModels(): Flow<List<AnatomyModel>> = flow {
        delay(400)
        emit(MockData.anatomyModels)
    }

    override suspend fun searchOrgans(query: String): AppResult<List<AnatomyModel>> {
        delay(300)
        val results = MockData.anatomyModels.filter {
            it.organs.any { o -> o.contains(query, true) } || it.title.contains(query, true)
        }
        return AppResult.Success(results)
    }
}

class MockAiRepository : AiRepository {
    private val sessions = mutableMapOf<String, MutableStateFlow<List<ChatMessage>>>()

    override fun getChatHistory(userId: String) =
        sessions.getOrPut(userId) { MutableStateFlow(MockData.chatHistory) }.asStateFlow()

    override suspend fun askQuestion(userId: String, question: String): AppResult<ChatMessage> {
        delay(900)
        val session = sessions.getOrPut(userId) { MutableStateFlow(emptyList()) }
        val userMsg = ChatMessage("u-${Random.nextInt(9999)}", question, true, System.currentTimeMillis())
        val aiMsg = ChatMessage(
            "a-${Random.nextInt(9999)}",
            if (question.contains("radial", true)) "El nervio radial nace del plexo braquial (C5-T1)."
            else "Revisa el modelo 3D en la sección de Anatomía.",
            false,
            System.currentTimeMillis(),
        )
        session.value = session.value + userMsg + aiMsg
        return AppResult.Success(aiMsg)
    }
}

class MockCourseRepository : CourseRepository {
    override fun getCourses(): Flow<List<Course>> = flow {
        delay(300)
        emit(MockData.courses)
    }
}

class MockLessonRepository : LessonRepository {
    override fun getLessons(courseId: String): Flow<List<Lesson>> = flow {
        delay(250)
        emit(MockData.lessons.filter { it.courseId == courseId }.sortedBy { it.order })
    }

    override fun getLesson(lessonId: String): Flow<Lesson?> = flow {
        delay(150)
        emit(MockData.lessons.firstOrNull { it.id == lessonId })
    }

    override fun getAllLessons(): Flow<List<Lesson>> = flow {
        delay(200)
        emit(MockData.lessons.sortedBy { it.order })
    }
}

class MockQuizRepository : QuizRepository {
    private val results = MutableStateFlow<List<QuizResult>>(emptyList())

    override fun getQuestions(courseId: String): Flow<List<Question>> = flow {
        delay(250)
        emit(MockData.questions.filter { it.courseId == courseId })
    }

    override suspend fun saveResult(result: QuizResult): AppResult<Unit> {
        results.value = results.value + result.copy(id = "r-${System.currentTimeMillis()}")
        return AppResult.Success(Unit)
    }

    override fun getResults(userId: String): Flow<List<QuizResult>> = results.asStateFlow()
}

class MockProgressRepository : ProgressRepository {
    private val progress = MutableStateFlow(MockData.userProgress)
    override fun getUserProgress(userId: String) = progress.asStateFlow()

    override suspend fun saveProgress(progress: UserProgress): AppResult<Unit> {
        delay(300)
        this.progress.value = progress
        return AppResult.Success(Unit)
    }
}
