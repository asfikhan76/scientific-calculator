package com.example.scicalc.data

data class AiExplainResponse(
    val steps: List<Step> = emptyList(),
    val summary: String = "",
    val latex: String? = null,
    val difficulty: String? = null
)

data class Step(
    val desc: String = "",
    val value: String? = null,
    val latex: String? = null
)