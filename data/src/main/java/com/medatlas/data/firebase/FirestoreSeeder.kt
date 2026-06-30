package com.medatlas.data.firebase

import com.google.firebase.firestore.FirebaseFirestore
import com.medatlas.core.common.MedAtlasConstants
import com.medatlas.data.mock.MockData
import kotlinx.coroutines.tasks.await
import timber.log.Timber

/**
 * Carga inicial de contenido educativo en Firestore (cursos y modelos).
 *
 * Solo escribe si las colecciones están vacías, para no duplicar datos.
 * IMPORTANTE: debe ejecutarse mientras las reglas de Firestore permiten escritura
 * (modo prueba). Tras sembrar, despliega `firestore.rules` (contenido de solo lectura).
 *
 * Revisa Logcat con el filtro `MedAtlas-Seed` para ver el resultado o el error.
 */
object FirestoreSeeder {

    private const val TAG = "MedAtlas-Seed"

    suspend fun seedIfEmpty(firestore: FirebaseFirestore = FirebaseFirestore.getInstance()) {
        if (!MedAtlasConstants.USE_FIREBASE) {
            Timber.tag(TAG).w("USE_FIREBASE=false, no se siembra nada.")
            return
        }
        Timber.tag(TAG).i("Iniciando seed de Firestore...")
        seedCollectionIfEmpty(
            firestore,
            FirestoreCollections.COURSES,
            MockData.courses.associate { it.id to it.toMap() },
        )
        seedCollectionIfEmpty(
            firestore,
            FirestoreCollections.MODELS,
            MockData.anatomyModels.associate { it.id to it.toMap() },
        )
    }

    private suspend fun seedCollectionIfEmpty(
        firestore: FirebaseFirestore,
        collection: String,
        documents: Map<String, Map<String, Any?>>,
    ) {
        try {
            val existing = firestore.collection(collection).limit(1).get().await()
            if (!existing.isEmpty) {
                Timber.tag(TAG).i("'%s' ya tiene datos, se omite.", collection)
                return
            }
            documents.forEach { (id, data) ->
                firestore.collection(collection).document(id).set(data).await()
            }
            Timber.tag(TAG).i("'%s' sembrada con %d documentos.", collection, documents.size)
        } catch (e: Exception) {
            // PERMISSION_DENIED suele indicar reglas restrictivas o BD en modo producción.
            Timber.tag(TAG).e(e, "Error al sembrar '%s': %s", collection, e.message)
        }
    }
}
