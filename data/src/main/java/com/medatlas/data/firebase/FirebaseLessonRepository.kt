package com.medatlas.data.firebase

import com.google.firebase.firestore.FirebaseFirestore
import com.medatlas.domain.model.Lesson
import com.medatlas.domain.repository.LessonRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/**
 * Lecciones desde Firestore (colección `lessons`), filtradas por curso y ordenadas.
 */
class FirebaseLessonRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
) : LessonRepository {

    override fun getLessons(courseId: String): Flow<List<Lesson>> = callbackFlow {
        val registration = firestore.collection(FirestoreCollections.LESSONS)
            .whereEqualTo("courseId", courseId)
            .addSnapshotListener { snapshot, _ ->
                val lessons = snapshot?.documents?.map { it.toLesson() }
                    ?.sortedBy { it.order }
                    .orEmpty()
                trySend(lessons)
            }
        awaitClose { registration.remove() }
    }

    override fun getAllLessons(): Flow<List<Lesson>> = callbackFlow {
        val registration = firestore.collection(FirestoreCollections.LESSONS)
            .addSnapshotListener { snapshot, _ ->
                val lessons = snapshot?.documents?.map { it.toLesson() }
                    ?.sortedBy { it.order }
                    .orEmpty()
                trySend(lessons)
            }
        awaitClose { registration.remove() }
    }

    override fun getLesson(lessonId: String): Flow<Lesson?> = callbackFlow {
        val registration = firestore.collection(FirestoreCollections.LESSONS)
            .document(lessonId)
            .addSnapshotListener { snapshot, _ ->
                trySend(snapshot?.takeIf { it.exists() }?.toLesson())
            }
        awaitClose { registration.remove() }
    }
}
