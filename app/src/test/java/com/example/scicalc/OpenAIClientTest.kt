package com.example.scicalc

import com.example.scicalc.data.OpenAIClient
import com.google.gson.Gson
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import kotlinx.coroutines.test.runTest as runBlockingTest

class OpenAIClientTest {
    private val server = MockWebServer()
    private lateinit var client: OpenAIClient

    @Before
    fun setup() {
        server.start()
        client = OpenAIClient(server.url("/").toString(), "test-key")
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun testExplainParsesChatResponse() = runBlockingTest {
        val json = "{\"steps\":[{\"desc\":\"Step 1\"},{\"desc\":\"Step 2\"}],\"summary\":\"ok\"}"
        val body = Gson().toJson(mapOf("choices" to listOf(mapOf("message" to mapOf("content" to json)))))
        server.enqueue(MockResponse().setResponseCode(200).setBody(body))

        val out = client.explain("1+2", "DEG")
        assertTrue(out.contains("Step"))
    }
}
