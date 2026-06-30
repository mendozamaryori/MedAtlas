package com.medatlas.data.repository

import android.content.Context
import com.medatlas.core.common.MedAtlasConstants
import com.medatlas.core.network.GeminiService
import com.medatlas.data.BuildConfig
import com.medatlas.data.local.MedAtlasDatabase
import com.medatlas.data.firebase.FirebaseAuthRepository
import com.medatlas.data.firebase.FirebaseCourseRepository
import com.medatlas.data.firebase.FirebaseLessonRepository
import com.medatlas.data.firebase.FirebaseProgressRepository
import com.medatlas.data.firebase.FirebaseQuizRepository
import com.medatlas.domain.repository.AiRepository
import com.medatlas.domain.repository.AnatomyRepository
import com.medatlas.domain.repository.AuthRepository
import com.medatlas.domain.repository.CourseRepository
import com.medatlas.domain.repository.LessonRepository
import com.medatlas.domain.repository.ProgressRepository
import com.medatlas.domain.repository.QuizRepository

/**
 * Selecciona la implementación de cada repositorio según [MedAtlasConstants.USE_FIREBASE].
 * Mantiene las dependencias de Firebase encapsuladas en el módulo `data`,
 * de modo que `core:di` no necesita conocer el SDK.
 */
object RepositoryProvider {

    @Volatile
    private var database: MedAtlasDatabase? = null

    private fun db(context: Context): MedAtlasDatabase =
        database ?: synchronized(this) {
            database ?: MedAtlasDatabase.create(context.applicationContext).also { database = it }
        }

    fun auth(): AuthRepository =
        if (MedAtlasConstants.USE_FIREBASE) FirebaseAuthRepository() else MockAuthRepository()

    /**
     * Cursos con caché offline (Room) cuando Firebase está activo; en modo mock
     * los datos ya son locales y se devuelve la implementación directa.
     */
    fun course(context: Context): CourseRepository =
        if (MedAtlasConstants.USE_FIREBASE) CachingCourseRepository(FirebaseCourseRepository(), db(context).courseDao())
        else MockCourseRepository()

    fun progress(): ProgressRepository =
        if (MedAtlasConstants.USE_FIREBASE) FirebaseProgressRepository() else MockProgressRepository()

    // El catálogo de estructuras anatómicas es contenido fijo de la app con imágenes
    // empaquetadas en assets, así que siempre se sirve localmente (carga instantánea y offline),
    // independientemente de Firebase. Las lecciones referencian estos modelos por id (m1..m8).
    fun anatomy(): AnatomyRepository = MockAnatomyRepository()

    fun lessons(context: Context): LessonRepository =
        if (MedAtlasConstants.USE_FIREBASE) CachingLessonRepository(FirebaseLessonRepository(), db(context).lessonDao())
        else MockLessonRepository()

    fun quiz(): QuizRepository =
        if (MedAtlasConstants.USE_FIREBASE) FirebaseQuizRepository() else MockQuizRepository()

    // IA: usa Gemini si hay API key configurada en local.properties; si no, responde con mock.
    fun ai(): AiRepository {
        val key = BuildConfig.GEMINI_API_KEY
        return if (key.isBlank()) MockAiRepository()
        else GeminiAiRepository(GeminiService(apiKey = key))
    }
}
