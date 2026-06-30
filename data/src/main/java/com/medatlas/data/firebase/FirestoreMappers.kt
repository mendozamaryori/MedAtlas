package com.medatlas.data.firebase

import com.google.firebase.firestore.DocumentSnapshot
import com.medatlas.domain.model.AnatomyModel
import com.medatlas.domain.model.Course
import com.medatlas.domain.model.Lesson
import com.medatlas.domain.model.Question
import com.medatlas.domain.model.QuizResult
import com.medatlas.domain.model.User
import com.medatlas.domain.model.UserProgress

/**
 * Conversores entre documentos Firestore y modelos de dominio.
 * Centralizar el mapeo evita acoplar el dominio al SDK de Firebase.
 */
internal object FirestoreCollections {
    const val USERS = "users"
    const val COURSES = "courses"
    const val MODELS = "models"
    const val PROGRESS = "progress"
    const val LESSONS = "lessons"
    const val QUESTIONS = "questions"
    const val QUIZ_RESULTS = "quizResults"
}

internal fun DocumentSnapshot.toUser(): User = User(
    uid = id,
    name = getString("name").orEmpty(),
    email = getString("email").orEmpty(),
    career = getString("career").orEmpty(),
    semester = getString("semester").orEmpty(),
)

internal fun User.toMap(): Map<String, Any?> = mapOf(
    "name" to name,
    "email" to email,
    "career" to career,
    "semester" to semester,
)

internal fun DocumentSnapshot.toCourse(): Course = Course(
    id = id,
    title = getString("title").orEmpty(),
    description = getString("description").orEmpty(),
    teacher = getString("teacher").orEmpty(),
    progressPercent = (getLong("progressPercent") ?: 0L).toInt(),
    category = getString("category").orEmpty(),
    durationHours = (getLong("durationHours") ?: 0L).toInt(),
    lessonCount = (getLong("lessonCount") ?: 0L).toInt(),
    imageUrl = getString("imageUrl").orEmpty(),
)

internal fun Course.toMap(): Map<String, Any?> = mapOf(
    "title" to title,
    "description" to description,
    "teacher" to teacher,
    "progressPercent" to progressPercent,
    "category" to category,
    "durationHours" to durationHours,
    "lessonCount" to lessonCount,
    "imageUrl" to imageUrl,
)

internal fun DocumentSnapshot.toLesson(): Lesson = Lesson(
    id = id,
    courseId = getString("courseId").orEmpty(),
    title = getString("title").orEmpty(),
    content = getString("content").orEmpty(),
    order = (getLong("order") ?: 0L).toInt(),
    durationMin = (getLong("durationMin") ?: 0L).toInt(),
    modelId = getString("modelId").orEmpty(),
)

internal fun Lesson.toMap(): Map<String, Any?> = mapOf(
    "courseId" to courseId,
    "title" to title,
    "content" to content,
    "order" to order,
    "durationMin" to durationMin,
    "modelId" to modelId,
)

internal fun DocumentSnapshot.toQuestion(): Question {
    @Suppress("UNCHECKED_CAST")
    val options = (get("options") as? List<String>).orEmpty()
    return Question(
        id = id,
        courseId = getString("courseId").orEmpty(),
        text = getString("text").orEmpty(),
        options = options,
        correctIndex = (getLong("correctIndex") ?: 0L).toInt(),
        explanation = getString("explanation").orEmpty(),
    )
}

internal fun Question.toMap(): Map<String, Any?> = mapOf(
    "courseId" to courseId,
    "text" to text,
    "options" to options,
    "correctIndex" to correctIndex,
    "explanation" to explanation,
)

internal fun DocumentSnapshot.toQuizResult(): QuizResult = QuizResult(
    id = id,
    userId = getString("userId").orEmpty(),
    courseId = getString("courseId").orEmpty(),
    correct = (getLong("correct") ?: 0L).toInt(),
    total = (getLong("total") ?: 0L).toInt(),
    timestamp = getLong("timestamp") ?: 0L,
)

internal fun QuizResult.toMap(): Map<String, Any?> = mapOf(
    "userId" to userId,
    "courseId" to courseId,
    "correct" to correct,
    "total" to total,
    "timestamp" to timestamp,
)

internal fun DocumentSnapshot.toAnatomyModel(): AnatomyModel {
    @Suppress("UNCHECKED_CAST")
    val organs = (get("organs") as? List<String>).orEmpty()
    @Suppress("UNCHECKED_CAST")
    val imageUrls = (get("imageUrls") as? List<String>).orEmpty()
    return AnatomyModel(
        id = id,
        title = getString("title").orEmpty(),
        category = getString("category").orEmpty(),
        glbUrl = getString("glbUrl").orEmpty(),
        description = getString("description").orEmpty(),
        organs = organs,
        imageUrls = imageUrls,
    )
}

internal fun AnatomyModel.toMap(): Map<String, Any?> = mapOf(
    "title" to title,
    "category" to category,
    "glbUrl" to glbUrl,
    "description" to description,
    "organs" to organs,
    "imageUrls" to imageUrls,
)

internal fun DocumentSnapshot.toUserProgress(fallbackUserId: String): UserProgress {
    @Suppress("UNCHECKED_CAST")
    val achievements = (get("achievements") as? List<String>).orEmpty()
    @Suppress("UNCHECKED_CAST")
    val completedLessons = (get("completedLessons") as? List<String>).orEmpty()
    return UserProgress(
        userId = id.ifBlank { fallbackUserId },
        studyTimeMinutes = (getLong("studyTimeMinutes") ?: 0L).toInt(),
        streakDays = (getLong("streakDays") ?: 0L).toInt(),
        averageGrade = getDouble("averageGrade") ?: 0.0,
        achievements = achievements,
        completedLessons = completedLessons,
    )
}

internal fun UserProgress.toMap(): Map<String, Any?> = mapOf(
    "studyTimeMinutes" to studyTimeMinutes,
    "streakDays" to streakDays,
    "averageGrade" to averageGrade,
    "achievements" to achievements,
    "completedLessons" to completedLessons,
)
