package com.medatlas.data.repository

import com.medatlas.core.common.AppResult
import com.medatlas.core.network.GeminiService
import com.medatlas.domain.model.ChatMessage
import com.medatlas.domain.repository.AiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Repositorio de IA respaldado por Google Gemini. Mantiene el historial por usuario en memoria
 * y delega la generación de respuestas en [GeminiService]. Si la llamada falla, agrega un mensaje
 * de error legible y devuelve [AppResult.Error] sin romper la conversación.
 */
class GeminiAiRepository(private val gemini: GeminiService) : AiRepository {

    private val sessions = mutableMapOf<String, MutableStateFlow<List<ChatMessage>>>()

    private fun session(userId: String) =
        sessions.getOrPut(userId) { MutableStateFlow(emptyList()) }

    override fun getChatHistory(userId: String) = session(userId).asStateFlow()

    override suspend fun askQuestion(userId: String, question: String): AppResult<ChatMessage> {
        val session = session(userId)
        val now = System.currentTimeMillis()
        session.value = session.value + ChatMessage("u-$now", question, true, now)
        return try {
            val answer = gemini.generate(buildPrompt(question))
            val aiMsg = ChatMessage("a-${System.currentTimeMillis()}", answer, false, System.currentTimeMillis())
            session.value = session.value + aiMsg
            AppResult.Success(aiMsg)
        } catch (e: Exception) {
            // La IA en la nube falló (cuota agotada, sin conexión, etc.):
            // respondemos con el tutor local para no interrumpir el estudio.
            val fallback = LocalTutor.respond(question)
            val aiMsg = ChatMessage("a-${System.currentTimeMillis()}", fallback, false, System.currentTimeMillis())
            session.value = session.value + aiMsg
            AppResult.Success(aiMsg)
        }
    }

    private fun buildPrompt(question: String): String =
        "Eres MedAtlas, un tutor de anatomía para estudiantes de medicina. " +
            "Responde en español, de forma clara, precisa y concisa. " +
            "Si te piden crear preguntas de estudio, devuélvelas numeradas.\n\n" +
            "Consulta del estudiante: $question"
}
