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

    /**
     * Versión del contenido educativo empaquetado en [MockData].
     *
     * Incrementa este número cada vez que cambie el contenido (cursos, lecciones,
     * modelos o preguntas) para que el seeder reescriba las colecciones en el próximo
     * arranque, en lugar de omitirlas por estar ya pobladas con datos antiguos.
     */
    private const val CONTENT_VERSION = 2L
    private const val META_COLLECTION = "meta"
    private const val META_DOC = "content"

    suspend fun seedIfEmpty(firestore: FirebaseFirestore = FirebaseFirestore.getInstance()) {
        if (!MedAtlasConstants.USE_FIREBASE) {
            Timber.tag(TAG).w("USE_FIREBASE=false, no se siembra nada.")
            return
        }

        val installedVersion = readInstalledVersion(firestore)
        if (installedVersion >= CONTENT_VERSION) {
            Timber.tag(TAG).i("Contenido v%d al día, no se reescribe.", installedVersion)
            return
        }

        Timber.tag(TAG).i(
            "Sembrando/actualizando contenido (v%d -> v%d)...",
            installedVersion,
            CONTENT_VERSION,
        )
        upsertCollection(
            firestore,
            FirestoreCollections.COURSES,
            MockData.courses.associate { it.id to it.toMap() },
        )
        upsertCollection(
            firestore,
            FirestoreCollections.MODELS,
            MockData.anatomyModels.associate { it.id to it.toMap() },
        )
        upsertCollection(
            firestore,
            FirestoreCollections.LESSONS,
            MockData.lessons.associate { it.id to it.toMap() },
        )
        upsertCollection(
            firestore,
            FirestoreCollections.QUESTIONS,
            MockData.questions.associate { it.id to it.toMap() },
        )

        markVersion(firestore)
    }

    /** Devuelve la versión de contenido ya escrita en Firestore, o 0 si no existe. */
    private suspend fun readInstalledVersion(firestore: FirebaseFirestore): Long {
        return try {
            firestore.collection(META_COLLECTION).document(META_DOC).get().await()
                .getLong("version") ?: 0L
        } catch (e: Exception) {
            Timber.tag(TAG).w(e, "No se pudo leer la versión de contenido, se asume 0.")
            0L
        }
    }

    private suspend fun markVersion(firestore: FirebaseFirestore) {
        try {
            firestore.collection(META_COLLECTION).document(META_DOC)
                .set(mapOf("version" to CONTENT_VERSION, "updatedAt" to System.currentTimeMillis()))
                .await()
            Timber.tag(TAG).i("Versión de contenido marcada como v%d.", CONTENT_VERSION)
        } catch (e: Exception) {
            Timber.tag(TAG).e(e, "No se pudo marcar la versión de contenido.")
        }
    }

    /** Escribe (o sobrescribe) todos los documentos de una colección. */
    private suspend fun upsertCollection(
        firestore: FirebaseFirestore,
        collection: String,
        documents: Map<String, Map<String, Any?>>,
    ) {
        try {
            documents.forEach { (id, data) ->
                firestore.collection(collection).document(id).set(data).await()
            }
            Timber.tag(TAG).i("'%s' actualizada con %d documentos.", collection, documents.size)
        } catch (e: Exception) {
            // PERMISSION_DENIED suele indicar reglas restrictivas o BD en modo producción.
            Timber.tag(TAG).e(e, "Error al sembrar '%s': %s", collection, e.message)
        }
    }
}
