package com.medatlas.domain.usecase

import com.medatlas.core.common.AppResult
import com.medatlas.domain.model.UserProgress
import com.medatlas.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SaveProgressUseCaseTest {

    @Test
    fun `guardar progreso delega en el repositorio`() = runTest {
        val repo = FakeProgressRepository()
        val progress = UserProgress("u1", studyTimeMinutes = 120, streakDays = 3)
        val result = SaveProgressUseCase(repo)(progress)
        assertTrue(result is AppResult.Success)
        assertEquals(progress, repo.lastSaved)
    }

    private class FakeProgressRepository : ProgressRepository {
        var lastSaved: UserProgress? = null
        override fun getUserProgress(userId: String): Flow<UserProgress> = flowOf(UserProgress(userId))
        override suspend fun saveProgress(progress: UserProgress): AppResult<Unit> {
            lastSaved = progress
            return AppResult.Success(Unit)
        }
    }
}
