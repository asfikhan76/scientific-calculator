package com.example.scicalc.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Simplified adapter: switchable between Gemini and OpenAI via a flag. In production, put keys in BuildConfig or EncryptedSharedPreferences.
class AIAdapter(private val useGemini: Boolean = true, private val apiKey: String? = null) {

    suspend fun explainExpression(expression: String, mode: String = "DEG"): String = withContext(Dispatchers.IO) {
        // Local fallback deterministic explanation for simple arithmetic
        val safe = expression.replace(Regex("[^0-9a-zA-Z+\\\\-*/().,°πe\\\\s]"), "")
        if (safe.matches(Regex("^[0-9+\\\\-*/(). ]+$"))) {
            return@withContext "Local steps: compute left-to-right applying precedence. (Simple fallback)"
        }

        // Placeholder: real implementation should call Gemini or OpenAI via secure HTTP
        if (useGemini) {
            // Build and send request to Gemini (pseudocode)
            return@withContext "[Gemini response stub] Step-by-step solution for: $expression"
        } else {
            return@withContext "[OpenAI response stub] Step-by-step solution for: $expression"
        }
    }
}