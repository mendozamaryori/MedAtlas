package com.medatlas.data.repository

import android.content.Context
import com.medatlas.domain.repository.CertificateRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Fechas de emisión de certificados persistidas localmente.
 * Cada curso completado al 100% registra una sola vez su fecha (no se sobrescribe).
 */
class PreferencesCertificateRepository(context: Context) : CertificateRepository {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val _issued = MutableStateFlow(read())
    override val issued: Flow<Map<String, Long>> = _issued.asStateFlow()

    private fun read(): Map<String, Long> =
        prefs.all.entries
            .filter { it.value is Long }
            .associate { it.key to it.value as Long }

    override suspend fun issueIfAbsent(courseId: String): Long {
        _issued.value[courseId]?.let { return it }
        val now = System.currentTimeMillis()
        prefs.edit().putLong(courseId, now).apply()
        _issued.value = _issued.value + (courseId to now)
        return now
    }

    private companion object {
        const val PREFS_NAME = "medatlas_certificates"
    }
}
