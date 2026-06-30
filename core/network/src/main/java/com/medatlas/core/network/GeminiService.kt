package com.medatlas.core.network

import io.ktor.client.HttpClient
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Cliente del API REST de Google Gemini (generativelanguage). Recibe un prompt y devuelve texto.
 * La API key se inyecta desde fuera (BuildConfig) para no exponerla en el código.
 *
 * La key se obtiene en Google AI Studio. Desde 2026 las claves nuevas son de autenticación
 * (prefijo `AQ.`); las antiguas eran `AIza...`. Ambas funcionan en el endpoint nativo si se envían
 * en la cabecera `x-goog-api-key`. Si la API responde con error se lanza una excepción con el
 * mensaje real para facilitar el diagnóstico.
 */
class GeminiService(
    private val client: HttpClient = HttpClientFactory.create(),
    private val apiKey: String,
) {
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    suspend fun generate(prompt: String): String {
        require(apiKey.isNotBlank()) { "GEMINI_API_KEY no configurada en local.properties" }
        val httpResponse = client.post(ENDPOINT) {
            header("x-goog-api-key", apiKey)
            contentType(ContentType.Application.Json)
            setBody(GeminiRequest(listOf(GeminiContent(listOf(GeminiPart(prompt))))))
        }
        val raw = httpResponse.bodyAsText()

        if (!httpResponse.status.isSuccess()) {
            val message = runCatching { json.decodeFromString<GeminiError>(raw).error?.message }
                .getOrNull()
                ?: raw.take(200)
            throw GeminiException("Gemini ${httpResponse.status.value}: $message")
        }

        val response = json.decodeFromString<GeminiResponse>(raw)
        val text = response.candidates.firstOrNull()?.content?.parts?.firstOrNull()?.text?.trim()
        if (!text.isNullOrBlank()) return text

        val blockReason = response.promptFeedback?.blockReason
        throw GeminiException(
            if (blockReason != null) "La respuesta fue bloqueada por el filtro de seguridad ($blockReason)."
            else "El modelo no devolvió contenido.",
        )
    }

    private companion object {
        // Modelo actual y estable de Gemini para texto.
        const val ENDPOINT =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent"
    }
}

class GeminiException(message: String) : Exception(message)

@Serializable
data class GeminiRequest(val contents: List<GeminiContent>)

@Serializable
data class GeminiContent(val parts: List<GeminiPart>)

@Serializable
data class GeminiPart(val text: String)

@Serializable
data class GeminiResponse(
    val candidates: List<GeminiCandidate> = emptyList(),
    val promptFeedback: GeminiPromptFeedback? = null,
)

@Serializable
data class GeminiCandidate(val content: GeminiContent? = null)

@Serializable
data class GeminiPromptFeedback(val blockReason: String? = null)

@Serializable
data class GeminiError(val error: GeminiErrorBody? = null)

@Serializable
data class GeminiErrorBody(val code: Int = 0, val message: String? = null, val status: String? = null)
