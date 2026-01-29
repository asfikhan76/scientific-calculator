package com.example.scicalc.data

interface AIRepository {
    suspend fun explainExpressionStructured(expression: String, mode: String): AiExplainResponse
}