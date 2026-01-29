package com.example.scicalc.data

object LocalFallback {
    fun generateFor(expr: String): AiExplainResponse {
        // Very simple deterministic explanation: split on + and - for demonstration
        val parts = Regex("(?=[+-])").split(expr)
        val steps = parts.mapIndexed { idx, part ->
            Step(desc = "Step ${idx+1}: evaluate $part", value = null, latex = null)
        }
        val summary = "Computed in ${steps.size} step(s) using local fallback"
        return AiExplainResponse(steps = steps, summary = summary)
    }
}