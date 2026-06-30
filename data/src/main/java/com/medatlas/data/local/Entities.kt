package com.medatlas.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.medatlas.domain.model.Course
import com.medatlas.domain.model.Lesson

@Entity(tableName = "courses")
data class CourseEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val teacher: String,
    val progressPercent: Int,
    val category: String,
    val durationHours: Int,
    val lessonCount: Int,
    val imageUrl: String,
)

@Entity(tableName = "lessons")
data class LessonEntity(
    @PrimaryKey val id: String,
    val courseId: String,
    val title: String,
    val content: String,
    val order: Int,
    val durationMin: Int,
    val modelId: String,
)

internal fun Course.toEntity() = CourseEntity(
    id, title, description, teacher, progressPercent, category, durationHours, lessonCount, imageUrl,
)

internal fun CourseEntity.toDomain() = Course(
    id, title, description, teacher, progressPercent, category, durationHours, lessonCount, imageUrl,
)

internal fun Lesson.toEntity() = LessonEntity(
    id, courseId, title, content, order, durationMin, modelId,
)

internal fun LessonEntity.toDomain() = Lesson(
    id, courseId, title, content, order, durationMin, modelId,
)
