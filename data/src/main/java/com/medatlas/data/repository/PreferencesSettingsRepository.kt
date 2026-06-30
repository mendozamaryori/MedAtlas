package com.medatlas.data.repository

import android.content.Context
import com.medatlas.domain.model.AppSettings
import com.medatlas.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Persiste las preferencias de la app en SharedPreferences y las expone como Flow reactivo. */
class PreferencesSettingsRepository(context: Context) : SettingsRepository {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val _settings = MutableStateFlow(readCurrent())
    override val settings: Flow<AppSettings> = _settings.asStateFlow()

    private fun readCurrent() = AppSettings(
        darkMode = prefs.getBoolean(KEY_DARK, false),
        language = prefs.getString(KEY_LANG, "es") ?: "es",
        notificationsEnabled = prefs.getBoolean(KEY_NOTIF, true),
    )

    override suspend fun setDarkMode(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DARK, enabled).apply()
        _settings.value = _settings.value.copy(darkMode = enabled)
    }

    override suspend fun setLanguage(language: String) {
        prefs.edit().putString(KEY_LANG, language).apply()
        _settings.value = _settings.value.copy(language = language)
    }

    override suspend fun setNotifications(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_NOTIF, enabled).apply()
        _settings.value = _settings.value.copy(notificationsEnabled = enabled)
    }

    private companion object {
        const val PREFS_NAME = "medatlas_settings"
        const val KEY_DARK = "dark_mode"
        const val KEY_LANG = "language"
        const val KEY_NOTIF = "notifications"
    }
}
