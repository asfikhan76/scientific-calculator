package com.example.scicalc

import com.example.scicalc.data.GeminiClient
import com.example.scicalc.data.GeminiResponse
import com.example.scicalc.data.GeminiRequest
import com.google.gson.Gson
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import kotlinx.coroutines.test.runTest as runBlockingTest

class GeminiClientTest {
    private val server = MockWebServer()
    private lateinit var client: GeminiClient

    @Before
    fun setup() {
        server.start()
        client = GeminiClient("test-key", server.url("/").toString())
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun testExplainParsesResponse() = runBlockingTest {
        val json = "{\"steps\":[{\"desc\":\"1+2=3\"}],\"summary\":\"ok\"}"
        val respBody = Gson().toJson(mapOf("choices" to listOf(mapOf("text" to json))))
        server.enqueue(MockResponse().setResponseCode(200).setBody(respBody))

        val out = client.explain("1+2", "DEG")
        assertTrue(out.contains("steps"))
    }
}
