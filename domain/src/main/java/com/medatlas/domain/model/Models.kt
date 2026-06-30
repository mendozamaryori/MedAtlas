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
)

@Serializable
data class Course(
    val id: String,
    val title: String,
    val description: String,
    val teacher: String,
    val progressPercent: Int = 0,
)

@Serializable
data class UserProgress(
    val userId: String,
    val studyTimeMinutes: Int = 0,
    val streakDays: Int = 0,
    val averageGrade: Double = 0.0,
    val achievements: List<String> = emptyList(),
)

@Serializable
data class ChatMessage(
    val id: String,
    val content: String,
    val isFromUser: Boolean,
    val timestamp: Long,
)
