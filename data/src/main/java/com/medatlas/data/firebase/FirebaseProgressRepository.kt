package com.medatlas.data.firebase

import com.google.firebase.firestore.FirebaseFirestore
import com.medatlas.core.common.AppException
import com.medatlas.core.common.AppResult
import com.medatlas.domain.model.UserProgress
import com.medatlas.domain.repository.ProgressRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Progreso del estudiante persistido en Firestore (`progress/{userId}`).
 */
class FirebaseProgressRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
) : ProgressRepository {

    override fun getUserProgress(userId: String): Flow<UserProgress> = callbackFlow {
        val registration = firestore.collection(FirestoreCollections.PROGRESS)
            .document(userId)
            .addSnapshotListener { snapshot, _ ->
                val progress = snapshot
                    ?.takeIf { it.exists() }
                    ?.toUserProgress(userId)
                    ?: UserProgress(userId = userId)
                trySend(progress)
            }
        awaitClose { registration.remove() }
    }

    override suspend fun saveProgress(progress: UserProgress): AppResult<Unit> = try {
        firestore.collection(FirestoreCollections.PROGRESS)
            .document(progress.userId)
            .set(progress.toMap())
            .await()
        AppResult.Success(Unit)
    } catch (e: Exception) {
        AppResult.Error(AppException(e.message ?: "Error al guardar progreso", e))
    }
}
