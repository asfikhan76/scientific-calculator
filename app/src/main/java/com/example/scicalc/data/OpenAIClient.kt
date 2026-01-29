package com.example.scicalc.data

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.POST
import java.io.IOException

data class ChatRequest(val model: String, val messages: List<Map<String, String>>)
data class ChatChoice(val message: Map<String, String>)
data class ChatResponse(val choices: List<ChatChoice>)

interface OpenAIService {
    @Headers("Content-Type: application/json")
    @POST("v1/chat/completions")
    suspend fun chatCompletion(@Header("Authorization") authorization: String, @Body request: ChatRequest): ChatResponse
}

class OpenAIClient(baseUrl: String = "https://api.openai.com/", private val apiKey: String) {
    private val service: OpenAIService

    init {
        val logger = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }
        val client = OkHttpClient.Builder()
            .addInterceptor(logger)
            .addInterceptor(Interceptor { chain ->
                val req = chain.request().newBuilder().header("Authorization", "Bearer $apiKey").build()
                chain.proceed(req)
            })
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        service = retrofit.create(OpenAIService::class.java)
    }

    suspend fun explain(expression: String, mode: String): String {
        val prompt = "Explain step-by-step how to compute: $expression. Return JSON with fields: {steps:[{desc,value,latex}], summary, latex, difficulty}. Only return JSON."
        val req = ChatRequest(model = "gpt-4o-mini", messages = listOf(mapOf("role" to "user", "content" to prompt)))

        var attempt = 0
        val maxAttempts = 3
        var lastEx: Exception? = null
        while (attempt < maxAttempts) {
            try {
                val res = service.chatCompletion("Bearer $apiKey", req)
                val content = res.choices.firstOrNull()?.message?.get("content") ?: ""
                // Validate parseability
                JsonParser.parseToResponse(content)
                return content
            } catch (e: IOException) {
                lastEx = e
                attempt++
                kotlinx.coroutines.delay(500L * attempt)
            } catch (e: Exception) {
                // parse error: bubble up so repository can fallback
                throw e
            }
        }
        throw lastEx ?: IOException("OpenAI unknown error")
    }
} 