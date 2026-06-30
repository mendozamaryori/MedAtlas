package com.medatlas.data.repository

import com.medatlas.data.local.CourseDao
import com.medatlas.data.local.LessonDao
import com.medatlas.data.local.toDomain
import com.medatlas.data.local.toEntity
import com.medatlas.domain.model.Course
import com.medatlas.domain.model.Lesson
import com.medatlas.domain.repository.CourseRepository
import com.medatlas.domain.repository.LessonRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * Cursos con caché local (Room) como fuente de la verdad para soporte offline.
 * El contenido remoto se sincroniza en segundo plano y se persiste en Room;
 * la UI siempre observa la caché, por lo que funciona sin conexión.
 */
class CachingCourseRepository(
    private val remote: CourseRepository,
    private val dao: CourseDao,
) : CourseRepository {

    override fun getCourses(): Flow<List<Course>> = channelFlow {
        launch {
            runCatching {
                remote.getCourses().collect { courses ->
                    if (courses.isNotEmpty()) dao.upsertAll(courses.map { it.toEntity() })
                }
            }.onFailure { Timber.w(it, "No se pudo sincronizar cursos; se usa caché local") }
        }
        val job = launch {
            dao.observeAll().collect { entities -> trySend(entities.map { it.toDomain() }) }
        }
        awaitClose { job.cancel() }
    }
}

/**
 * Lecciones con caché local (Room). Igual estrategia que [CachingCourseRepository].
 */
class CachingLessonRepository(
    private val remote: LessonRepository,
    private val dao: LessonDao,
) : LessonRepository {

    override fun getLessons(courseId: String): Flow<List<Lesson>> = channelFlow {
        launch {
            runCatching {
                remote.getLessons(courseId).collect { lessons ->
                    if (lessons.isNotEmpty()) dao.upsertAll(lessons.map { it.toEntity() })
                }
            }.onFailure { Timber.w(it, "No se pudo sincronizar lecciones; se usa caché local") }
        }
        val job = launch {
            dao.observeByCourse(courseId).collect { entities -> trySend(entities.map { it.toDomain() }) }
        }
        awaitClose { job.cancel() }
    }

    override fun getAllLessons(): Flow<List<Lesson>> = channelFlow {
        launch {
            runCatching {
                remote.getAllLessons().collect { lessons ->
                    if (lessons.isNotEmpty()) dao.upsertAll(lessons.map { it.toEntity() })
                }
            }.onFailure { Timber.w(it, "No se pudo sincronizar lecciones; se usa caché local") }
        }
        val job = launch {
            dao.observeAll().collect { entities -> trySend(entities.map { it.toDomain() }) }
        }
        awaitClose { job.cancel() }
    }

    override fun getLesson(lessonId: String): Flow<Lesson?> = channelFlow {
        launch {
            runCatching {
                remote.getLesson(lessonId).collect { lesson ->
                    lesson?.let { dao.upsert(it.toEntity()) }
                }
            }.onFailure { Timber.w(it, "No se pudo sincronizar la lección; se usa caché local") }
        }
        val job = launch {
            dao.observeById(lessonId).collect { entity -> trySend(entity?.toDomain()) }
        }
        awaitClose { job.cancel() }
    }
}
