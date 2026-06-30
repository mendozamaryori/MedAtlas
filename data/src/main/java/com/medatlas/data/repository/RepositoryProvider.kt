package com.medatlas.data.repository

import com.medatlas.core.common.MedAtlasConstants
import com.medatlas.data.firebase.FirebaseAnatomyRepository
import com.medatlas.data.firebase.FirebaseAuthRepository
import com.medatlas.data.firebase.FirebaseCourseRepository
import com.medatlas.data.firebase.FirebaseProgressRepository
import com.medatlas.domain.repository.AiRepository
import com.medatlas.domain.repository.AnatomyRepository
import com.medatlas.domain.repository.AuthRepository
import com.medatlas.domain.repository.CourseRepository
import com.medatlas.domain.repository.ProgressRepository

/**
 * Selecciona la implementación de cada repositorio según [MedAtlasConstants.USE_FIREBASE].
 * Mantiene las dependencias de Firebase encapsuladas en el módulo `data`,
 * de modo que `core:di` no necesita conocer el SDK.
 */
object RepositoryProvider {

    fun auth(): AuthRepository =
        if (MedAtlasConstants.USE_FIREBASE) FirebaseAuthRepository() else MockAuthRepository()

    fun course(): CourseRepository =
        if (MedAtlasConstants.USE_FIREBASE) FirebaseCourseRepository() else MockCourseRepository()

    fun progress(): ProgressRepository =
        if (MedAtlasConstants.USE_FIREBASE) FirebaseProgressRepository() else MockProgressRepository()

    fun anatomy(): AnatomyRepository =
        if (MedAtlasConstants.USE_FIREBASE) FirebaseAnatomyRepository() else MockAnatomyRepository()

    // IA (Gemini) seguirá en mock hasta integrarse (Fase 2).
    fun ai(): AiRepository = MockAiRepository()
}
