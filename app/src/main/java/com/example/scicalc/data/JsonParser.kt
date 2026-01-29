package com.example.scicalc.data

import com.google.gson.Gson
import com.google.gson.JsonSyntaxException

object JsonParser {
    private val gson = Gson()

    fun parseToResponse(json: String): AiExplainResponse {
        try {
            // allow both direct object or a wrapper object
            return gson.fromJson(json, AiExplainResponse::class.java)
        } catch (e: JsonSyntaxException) {
            // sometimes JSON is embedded in surrounding text, try to extract first {..}
            val first = json.indexOf('{')
            val last = json.lastIndexOf('}')
            if (first >= 0 && last > first) {
                try {
                    return gson.fromJson(json.substring(first, last + 1), AiExplainResponse::class.java)
                } catch (_: Exception) { }
            }
            throw e
        }
    }
}