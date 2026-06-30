package com.medatlas.data.firebase

import com.google.firebase.firestore.FirebaseFirestore
import com.medatlas.domain.model.Course
import com.medatlas.domain.repository.CourseRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/**
 * Lectura de cursos desde Firestore en tiempo real (colección `courses`).
 */
class FirebaseCourseRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
) : CourseRepository {

    override fun getCourses(): Flow<List<Course>> = callbackFlow {
        val registration = firestore.collection(FirestoreCollections.COURSES)
            .addSnapshotListener { snapshot, _ ->
                val courses = snapshot?.documents?.map { it.toCourse() }.orEmpty()
                trySend(courses)
            }
        awaitClose { registration.remove() }
    }
}
