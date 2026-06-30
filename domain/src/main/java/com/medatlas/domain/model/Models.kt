package com.medatlas.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class User(
    val uid: String,
    val name: String,
    val email: String,
    val career: String = "",
    val semester: String = "",
)

@Serializable
data class AnatomyModel(
    val id: String,
    val title: String,
    val category: String,
    val glbUrl: String,
    val description: String,
    val organs: List<String> = emptyList(),
    /** Imágenes de la estructura desde distintos ángulos (se deslizan para simular un modelo 3D). */
    val imageUrls: List<String> = emptyList(),
)

@Serializable
data class Course(
    val id: String,
    val title: String,
    val description: String,
    val teacher: String,
    val progressPercent: Int = 0,
    val category: String = "",
    val durationHours: Int = 0,
    val lessonCount: Int = 0,
    val imageUrl: String = "",
)

@Serializable
data class Lesson(
    val id: String,
    val courseId: String,
    val title: String,
    val content: String,
    val order: Int = 0,
    val durationMin: Int = 0,
    val modelId: String = "",
)

@Serializable
data class UserProgress(
    val userId: String,
    val studyTimeMinutes: Int = 0,
    val streakDays: Int = 0,
    val averageGrade: Double = 0.0,
    val achievements: List<String> = emptyList(),
    val completedLessons: List<String> = emptyList(),
)

@Serializable
data class ChatMessage(
    val id: String,
    val content: String,
    val isFromUser: Boolean,
    val timestamp: Long,
)

@Serializable
data class AppSettings(
    val darkMode: Boolean = false,
    val language: String = "es",
    val notificationsEnabled: Boolean = true,
)

@Serializable
data class Question(
    val id: String,
    val courseId: String,
    val text: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String = "",
)

@Serializable
data class Certificate(
    val courseId: String,
    val courseTitle: String,
    val studentName: String,
    val issuedAt: Long,
)

@Serializable
data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val unlocked: Boolean = false,
)

@Serializable
data class QuizResult(
    val id: String = "",
    val userId: String,
    val courseId: String,
    val correct: Int,
    val total: Int,
    val timestamp: Long,
) {
    val scorePercent: Int get() = if (total == 0) 0 else (correct * 100) / total
}
