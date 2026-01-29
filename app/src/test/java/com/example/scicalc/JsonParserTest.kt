package com.example.scicalc

import com.example.scicalc.data.AiExplainResponse
import com.example.scicalc.data.JsonParser
import org.junit.Assert.assertEquals
import org.junit.Test

class JsonParserTest {
    @Test
    fun parseValidJson() {
        val json = "{\"steps\":[{\"desc\":\"3+4=7\"}],\"summary\":\"Ok\"}"
        val r = JsonParser.parseToResponse(json)
        assertEquals("Ok", r.summary)
        assertEquals(1, r.steps.size)
        assertEquals("3+4=7", r.steps[0].desc)
    }

    @Test
    fun extractJsonFromText() {
        val text = "Model output:\n{\"steps\":[{\"desc\":\"1+2=3\"}],\"summary\":\"s\"}\nEnd"
        val r = JsonParser.parseToResponse(text)
        assertEquals("s", r.summary)
    }
}