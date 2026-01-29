package com.example.scicalc.data

import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

// Example request/response structures. Adjust to match the actual Gemini REST API.
data class GeminiRequest(val model: String, val prompt: String)
data class GeminiChoice(val text: String)
data class GeminiResponse(val choices: List<GeminiChoice>?)

interface GeminiService {
    @POST("v1/generate")
    suspend fun generate(@Header("Authorization") authorization: String, @Body request: GeminiRequest): GeminiResponse
}