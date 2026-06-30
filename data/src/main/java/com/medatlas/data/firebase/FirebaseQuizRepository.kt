package com.medatlas.data.firebase

import com.google.firebase.firestore.FirebaseFirestore
import com.medatlas.core.common.AppException
import com.medatlas.core.common.AppResult
import com.medatlas.domain.model.Question
import com.medatlas.domain.model.QuizResult
import com.medatlas.domain.repository.QuizRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Preguntas de quiz (colección `questions`) y resultados (`quizResults`) en Firestore.
 */
class FirebaseQuizRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
) : QuizRepository {

    override fun getQuestions(courseId: String): Flow<List<Question>> = callbackFlow {
        val registration = firestore.collection(FirestoreCollections.QUESTIONS)
            .whereEqualTo("courseId", courseId)
            .addSnapshotListener { snapshot, _ ->
                trySend(snapshot?.documents?.map { it.toQuestion() }.orEmpty())
            }
        awaitClose { registration.remove() }
    }

    override suspend fun saveResult(result: QuizResult): AppResult<Unit> = try {
        firestore.collection(FirestoreCollections.QUIZ_RESULTS).add(result.toMap()).await()
        AppResult.Success(Unit)
    } catch (e: Exception) {
        AppResult.Error(AppException(e.message ?: "Error al guardar el resultado", e))
    }

    override fun getResults(userId: String): Flow<List<QuizResult>> = callbackFlow {
        val registration = firestore.collection(FirestoreCollections.QUIZ_RESULTS)
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, _ ->
                val items = snapshot?.documents?.map { it.toQuizResult() }
                    ?.sortedByDescending { it.timestamp }
                    .orEmpty()
                trySend(items)
            }
        awaitClose { registration.remove() }
    }
}
