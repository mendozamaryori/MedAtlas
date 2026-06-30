package com.medatlas.core.common

sealed class AppResult<out T> {
    data class Success<T>(val data: T) : AppResult<T>()
    data class Error(val exception: AppException) : AppResult<Nothing>()
}

data class AppException(
    override val message: String,
    override val cause: Throwable? = null,
    val code: String? = null,
) : Exception(message, cause)

interface UiState {
    val isLoading: Boolean get() = false
    val errorMessage: String? get() = null
}

object MedAtlasConstants {
    const val APP_NAME = "MedAtlas"
    const val SPLASH_DELAY_MS = 2_000L

    /**
     * Activa los repositorios reales de Firebase.
     * Pon en `true` SOLO después de:
     *  1. Añadir `app/google-services.json`
     *  2. Descomentar los plugins Firebase en `app/build.gradle.kts`
     * Con `false` se usan los repositorios mock (sin backend).
     */
    const val USE_FIREBASE = true
}
