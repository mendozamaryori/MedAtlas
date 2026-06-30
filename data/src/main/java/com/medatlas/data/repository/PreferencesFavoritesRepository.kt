package com.medatlas.data.repository

import android.content.Context
import com.medatlas.domain.repository.FavoritesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Favoritos (cursos y lecciones) persistidos localmente en SharedPreferences. */
class PreferencesFavoritesRepository(context: Context) : FavoritesRepository {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val _favorites = MutableStateFlow(read())
    override val favorites: Flow<Set<String>> = _favorites.asStateFlow()

    private fun read(): Set<String> = prefs.getStringSet(KEY, emptySet())?.toSet() ?: emptySet()

    override suspend fun toggle(id: String) {
        val updated = _favorites.value.toMutableSet().apply {
            if (!add(id)) remove(id)
        }
        prefs.edit().putStringSet(KEY, updated).apply()
        _favorites.value = updated
    }

    override suspend fun isFavorite(id: String): Boolean = _favorites.value.contains(id)

    private companion object {
        const val PREFS_NAME = "medatlas_favorites"
        const val KEY = "favorite_ids"
    }
}
