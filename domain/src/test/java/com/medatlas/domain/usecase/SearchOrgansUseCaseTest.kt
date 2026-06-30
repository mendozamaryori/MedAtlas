package com.medatlas.domain.usecase

import com.medatlas.core.common.AppResult
import com.medatlas.domain.model.AnatomyModel
import com.medatlas.domain.repository.AnatomyRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchOrgansUseCaseTest {

    private val sample = listOf(
        AnatomyModel("m1", "Sistema Nervioso", "NERVOUS", "url", "desc", listOf("Nervio radial")),
    )

    @Test
    fun `busqueda vacia retorna error`() = runTest {
        val result = SearchOrgansUseCase(FakeAnatomyRepository(sample))("  ")
        assertTrue(result is AppResult.Error)
    }

    @Test
    fun `busqueda valida retorna coincidencias`() = runTest {
        val result = SearchOrgansUseCase(FakeAnatomyRepository(sample))("radial")
        assertTrue(result is AppResult.Success)
        assertEquals(1, (result as AppResult.Success).data.size)
    }

    private class FakeAnatomyRepository(private val models: List<AnatomyModel>) : AnatomyRepository {
        override fun getModels(): Flow<List<AnatomyModel>> = flowOf(models)
        override suspend fun searchOrgans(query: String): AppResult<List<AnatomyModel>> {
            val results = models.filter { m ->
                m.title.contains(query, true) || m.organs.any { it.contains(query, true) }
            }
            return AppResult.Success(results)
        }
    }
}
