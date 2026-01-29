package com.example.scicalc.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DefaultAIRepository(
    private val useGemini: Boolean,
    private val geminiClient: GeminiClient?,
    private val openAIClient: OpenAIClient?
) : AIRepository {
    override suspend fun explainExpressionStructured(expression: String, mode: String): AiExplainResponse = withContext(Dispatchers.IO) {
        // Sanitize expression before sending
        val safe = expression.replace(Regex("[^0-9a-zA-Z+\\\\-*/().,°πe\\\\s]"), "")

        // Local deterministic fallback for simple arithmetic
        if (safe.matches(Regex("^[0-9+\\\\-*/(). ]+$"))) {
            return@withContext LocalFallback.generateFor(safe)
        }

        try {
            val jsonStr = if (useGemini) {
                geminiClient?.explain(safe, mode) ?: throw IllegalStateException("Gemini client not configured")
            } else {
                openAIClient?.explain(safe, mode) ?: throw IllegalStateException("OpenAI client not configured")
            }

            // parse JSON to AiExplainResponse
            val parsed = JsonParser.parseToResponse(jsonStr)
            if (parsed.steps.isEmpty() && parsed.summary.isBlank()) {
                // fallback if empty
                LocalFallback.generateFor(safe)
            } else parsed
        } catch (e: Exception) {
            // on any error, fallback to local generator
            LocalFallback.generateFor(safe)
        }
    }
}