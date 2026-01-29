package com.example.scicalc.data

import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit

class GeminiClient(private val apiKey: String, baseUrl: String = "https://api.generative.googleapis.com/") {
    private val gson = Gson()
    private val service: GeminiService

    init {
        val logger = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }
        val client = OkHttpClient.Builder()
            .addInterceptor(logger)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()

        service = retrofit.create(GeminiService::class.java)
    }

    suspend fun explain(expression: String, mode: String): String = withContext(Dispatchers.IO) {
        val prompt = "Explain step-by-step how to compute: $expression. Return JSON with fields: {steps:[{desc,value,latex}], summary, latex, difficulty}. Only return JSON."
        val req = GeminiRequest(model = "gemini-1.5-flash", prompt = prompt)

        var attempt = 0
        val maxAttempts = 3
        var lastEx: Exception? = null
        while (attempt < maxAttempts) {
            try {
                val res = service.generate("Bearer $apiKey", req)
                val content = res.choices?.firstOrNull()?.text
                if (!content.isNullOrBlank()) {
                    // Validate parseability
                    JsonParser.parseToResponse(content)
                    return@withContext content
                }
                return@withContext ""
            } catch (e: IOException) {
                lastEx = e
                attempt++
                kotlinx.coroutines.delay(500L * attempt)
            } catch (e: Exception) {
                // parse error: bubble up so repository can fallback
                throw e
            }
        }
        throw lastEx ?: IOException("Gemini unknown error")
    }
} 