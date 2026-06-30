package com.medatlas.data.firebase

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.medatlas.core.common.AppException
import com.medatlas.core.common.AppResult
import com.medatlas.domain.model.User
import com.medatlas.domain.repository.AuthRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Implementación real de [AuthRepository] con Firebase Authentication + Firestore.
 * El perfil del usuario se persiste en la colección `users/{uid}`.
 */
class FirebaseAuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
) : AuthRepository {

    override val currentUser: Flow<User?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { fb ->
            val fbUser = fb.currentUser
            trySend(
                fbUser?.let {
                    User(uid = it.uid, name = it.displayName.orEmpty(), email = it.email.orEmpty())
                },
            )
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    override suspend fun loginWithEmail(email: String, password: String): AppResult<User> = try {
        val result = auth.signInWithEmailAndPassword(email, password).await()
        val uid = result.user?.uid
            ?: return AppResult.Error(AppException("No se pudo obtener el usuario"))
        AppResult.Success(fetchUserProfile(uid, email))
    } catch (e: Exception) {
        AppResult.Error(AppException(e.message ?: "Error al iniciar sesión", e))
    }

    override suspend fun register(name: String, email: String, password: String): AppResult<User> = try {
        val result = auth.createUserWithEmailAndPassword(email, password).await()
        val fbUser = result.user
            ?: return AppResult.Error(AppException("No se pudo crear el usuario"))
        fbUser.updateProfile(userProfileChangeRequest { displayName = name }).await()
        val user = User(uid = fbUser.uid, name = name, email = email)
        firestore.collection(FirestoreCollections.USERS)
            .document(fbUser.uid)
            .set(user.toMap())
            .await()
        AppResult.Success(user)
    } catch (e: Exception) {
        AppResult.Error(AppException(e.message ?: "Error al registrar", e))
    }

    override suspend fun logout(): AppResult<Unit> = try {
        auth.signOut()
        AppResult.Success(Unit)
    } catch (e: Exception) {
        AppResult.Error(AppException(e.message ?: "Error al cerrar sesión", e))
    }

    override suspend fun isLoggedIn(): Boolean = auth.currentUser != null

    private suspend fun fetchUserProfile(uid: String, email: String): User {
        val doc = firestore.collection(FirestoreCollections.USERS).document(uid).get().await()
        return if (doc.exists()) {
            doc.toUser()
        } else {
            User(uid = uid, name = auth.currentUser?.displayName.orEmpty(), email = email)
        }
    }
}
