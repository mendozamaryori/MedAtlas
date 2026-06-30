package com.medatlas.data.repository

import com.medatlas.data.mock.MockData

/**
 * Tutor local de respaldo. Cuando la IA en la nube (Gemini) no está disponible
 * —por ejemplo, cuota agotada (`limit: 0`) o sin conexión—, genera respuestas útiles
 * a partir del contenido real de los cursos y preguntas de la app, para que el
 * asistente siga funcionando durante la demostración.
 */
object LocalTutor {

    private val stopWords = setOf(
        "que", "de", "la", "el", "los", "las", "un", "una", "unos", "unas", "y", "o", "u",
        "en", "a", "al", "del", "es", "son", "cual", "cuales", "como", "donde", "cuando",
        "por", "para", "se", "su", "sus", "con", "lo", "le", "me", "mi", "tu", "te", "the",
        "cuanto", "cuanta", "cuantos", "cuantas", "sobre", "entre", "esta", "este", "estos",
        "estas", "ese", "esa", "explica", "explicame", "dime", "habla", "hablame", "sirve",
    )

    fun respond(question: String): String {
        val isSummary = question.trim().lowercase().let {
            it.startsWith("resume") || it.contains("resume de forma") || it.contains("resumen")
        }
        if (isSummary) {
            val content = question.substringAfterLast(": ", question)
            return summarize(content)
        }
        return answer(question)
    }

    private fun summarize(content: String): String {
        val sentences = content.split(Regex("(?<=[.])\\s+")).map { it.trim() }.filter { it.length > 10 }
        val top = sentences.take(3)
        val body = if (top.isEmpty()) content.take(280) else top.joinToString(" ")
        return "Resumen:\n$body\n\n(Respuesta del tutor local; la IA en la nube no está disponible)"
    }

    private fun answer(question: String): String {
        val tokens = tokenize(question)
        if (tokens.isEmpty()) {
            return defaultReply()
        }

        // Mejor lección que coincide con la consulta.
        val lesson = MockData.lessons.maxByOrNull { l ->
            score(tokens, "${l.title} ${l.content}")
        }
        val lessonScore = lesson?.let { score(tokens, "${it.title} ${it.content}") } ?: 0

        // Mejor pregunta/explicación que coincide.
        val q = MockData.questions.maxByOrNull { score(tokens, "${it.text} ${it.explanation}") }
        val qScore = q?.let { score(tokens, "${it.text} ${it.explanation}") } ?: 0

        if (lessonScore == 0 && qScore == 0) {
            return defaultReply()
        }

        val sb = StringBuilder()
        if (lesson != null && lessonScore > 0) {
            sb.append("Según la lección «${lesson.title}»:\n")
            sb.append(lesson.content.trim())
        }
        if (q != null && qScore > 0) {
            if (sb.isNotEmpty()) sb.append("\n\n")
            sb.append("Dato clave: ${q.explanation}")
        }
        sb.append("\n\n(Respuesta del tutor local; la IA en la nube no está disponible)")
        return sb.toString()
    }

    private fun defaultReply(): String =
        "Soy tu tutor de anatomía. Puedo ayudarte con temas como el sistema óseo, " +
            "muscular, nervioso, el corazón, los pulmones, el cráneo, histología, embriología, " +
            "fisiología, el sistema endocrino y el urinario. Formula tu pregunta usando alguno de " +
            "estos términos.\n\n(Respuesta del tutor local; la IA en la nube no está disponible)"

    private fun tokenize(text: String): List<String> =
        normalize(text)
            .split(Regex("[^a-z0-9]+"))
            .filter { it.length > 2 && it !in stopWords }

    private fun score(tokens: List<String>, text: String): Int {
        val normalized = normalize(text)
        return tokens.count { normalized.contains(it) }
    }

    private fun normalize(text: String): String =
        text.lowercase()
            .replace('á', 'a').replace('é', 'e').replace('í', 'i')
            .replace('ó', 'o').replace('ú', 'u').replace('ü', 'u').replace('ñ', 'n')
}
