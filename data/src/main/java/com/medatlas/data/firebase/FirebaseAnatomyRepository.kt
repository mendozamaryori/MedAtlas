package com.medatlas.data.firebase

import com.google.firebase.firestore.FirebaseFirestore
import com.medatlas.core.common.AppException
import com.medatlas.core.common.AppResult
import com.medatlas.domain.model.AnatomyModel
import com.medatlas.domain.repository.AnatomyRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Modelos anatómicos desde Firestore (colección `models`).
 * La búsqueda se filtra en cliente porque Firestore no ofrece full-text;
 * el conjunto de modelos es pequeño y acotado.
 */
class FirebaseAnatomyRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
) : AnatomyRepository {

    override fun getModels(): Flow<List<AnatomyModel>> = callbackFlow {
        val registration = firestore.collection(FirestoreCollections.MODELS)
            .addSnapshotListener { snapshot, _ ->
                trySend(snapshot?.documents?.map { it.toAnatomyModel() }.orEmpty())
            }
        awaitClose { registration.remove() }
    }

    override suspend fun searchOrgans(query: String): AppResult<List<AnatomyModel>> = try {
        val all = firestore.collection(FirestoreCollections.MODELS).get().await()
            .documents.map { it.toAnatomyModel() }
        val results = all.filter { model ->
            model.title.contains(query, ignoreCase = true) ||
                model.organs.any { it.contains(query, ignoreCase = true) }
        }
        AppResult.Success(results)
    } catch (e: Exception) {
        AppResult.Error(AppException(e.message ?: "Error al buscar órganos", e))
    }
}
