package com.medatlas.domain.usecase

import com.medatlas.core.common.AppException
import com.medatlas.core.common.AppResult
import com.medatlas.domain.model.User
import com.medatlas.domain.repository.AuthRepository
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RegisterUseCaseTest {

    @Test
    fun `registro exitoso retorna usuario`() = runTest {
        val user = User("1", "Ana", "ana@medatlas.com")
        val result = RegisterUseCase(FakeAuthRepository(user))("Ana", "ana@medatlas.com", "123456")
        assertTrue(result is AppResult.Success)
        assertEquals(user, (result as AppResult.Success).data)
    }

    @Test
    fun `campos vacios retornan error`() = runTest {
        val result = RegisterUseCase(FakeAuthRepository())("", "", "")
        assertTrue(result is AppResult.Error)
    }

    @Test
    fun `password corta retorna error`() = runTest {
        val result = RegisterUseCase(FakeAuthRepository())("Ana", "ana@medatlas.com", "123")
        assertTrue(result is AppResult.Error)
    }

    private class FakeAuthRepository(private val user: User? = null) : AuthRepository {
        override val currentUser = flowOf(null)
        override suspend fun loginWithEmail(email: String, password: String) =
            user?.let { AppResult.Success(it) } ?: AppResult.Error(AppException("Error"))
        override suspend fun register(name: String, email: String, password: String) =
            user?.let { AppResult.Success(it) } ?: AppResult.Error(AppException("Error"))
        override suspend fun logout() = AppResult.Success(Unit)
        override suspend fun isLoggedIn() = false
    }
}
