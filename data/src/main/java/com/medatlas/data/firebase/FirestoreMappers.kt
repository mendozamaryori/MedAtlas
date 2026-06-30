package com.medatlas.data.firebase

import com.google.firebase.firestore.DocumentSnapshot
import com.medatlas.domain.model.AnatomyModel
import com.medatlas.domain.model.Course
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
)

internal fun Course.toMap(): Map<String, Any?> = mapOf(
    "title" to title,
    "description" to description,
    "teacher" to teacher,
    "progressPercent" to progressPercent,
)

internal fun DocumentSnapshot.toAnatomyModel(): AnatomyModel {
    @Suppress("UNCHECKED_CAST")
    val organs = (get("organs") as? List<String>).orEmpty()
    return AnatomyModel(
        id = id,
        title = getString("title").orEmpty(),
        category = getString("category").orEmpty(),
        glbUrl = getString("glbUrl").orEmpty(),
        description = getString("description").orEmpty(),
        organs = organs,
    )
}

internal fun AnatomyModel.toMap(): Map<String, Any?> = mapOf(
    "title" to title,
    "category" to category,
    "glbUrl" to glbUrl,
    "description" to description,
    "organs" to organs,
)

internal fun DocumentSnapshot.toUserProgress(fallbackUserId: String): UserProgress {
    @Suppress("UNCHECKED_CAST")
    val achievements = (get("achievements") as? List<String>).orEmpty()
    return UserProgress(
        userId = id.ifBlank { fallbackUserId },
        studyTimeMinutes = (getLong("studyTimeMinutes") ?: 0L).toInt(),
        streakDays = (getLong("streakDays") ?: 0L).toInt(),
        averageGrade = getDouble("averageGrade") ?: 0.0,
        achievements = achievements,
    )
}

internal fun UserProgress.toMap(): Map<String, Any?> = mapOf(
    "studyTimeMinutes" to studyTimeMinutes,
    "streakDays" to streakDays,
    "averageGrade" to averageGrade,
    "achievements" to achievements,
)
