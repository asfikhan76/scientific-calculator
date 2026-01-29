package com.example.scicalc

import com.example.scicalc.data.AIRepository
import com.example.scicalc.data.AiExplainResponse
import com.example.scicalc.data.Step
import com.example.scicalc.viewmodel.CalculatorViewModel
import com.example.scicalc.util.PreferencesManager
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class FakeAIRepo(private val response: AiExplainResponse): AIRepository {
    override suspend fun explainExpressionStructured(expression: String, mode: String): AiExplainResponse = response
}

class FakePrefs: PreferencesManager {
    private val store = mutableMapOf<String, Any>()
    override fun getString(key: String): String? = store[key] as? String
    override fun putString(key: String, value: String) { store[key] = value }
    override fun getBoolean(key: String, default: Boolean): Boolean = store[key] as? Boolean ?: default
    override fun putBoolean(key: String, value: Boolean) { store[key] = value }
}

class CalculatorViewModelTest {
    @Test
    fun testRequestExplanation() = runBlocking {
        val response = AiExplainResponse(steps = listOf(Step(desc = "Step1"), Step(desc = "Step2")), summary = "ok")
        val repo = FakeAIRepo(response)
        val prefs = FakePrefs()
        // set consent so explanation proceeds
        prefs.putBoolean("AI_CONSENT", true)
        val vm = CalculatorViewModel(repo, prefs)
        // set expression
        vm.onButtonPressed("1")
        vm.onButtonPressed("+")
        vm.onButtonPressed("2")
        vm.requestExplanation()
        // wait up to 2s for coroutine to complete
        var waited = 0L
        while (vm.explanation.value == null && waited < 2000) {
            kotlinx.coroutines.delay(50)
            waited += 50
        }
        assertEquals(response, vm.explanation.value)
        assertEquals(true, vm.explanation.value?.steps?.isNotEmpty())
    }
}