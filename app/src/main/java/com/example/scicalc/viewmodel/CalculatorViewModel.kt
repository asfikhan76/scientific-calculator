package com.example.scicalc.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.scicalc.data.AIRepository
import com.example.scicalc.data.AiExplainResponse
import com.example.scicalc.util.ExpressionParser
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CalculatorUiState(
    val expression: String = "",
    val result: String? = null,
    val history: List<String> = emptyList(),
    val isDegree: Boolean = true
)

@HiltViewModel
class CalculatorViewModel @Inject constructor(private val aiRepository: AIRepository, private val prefs: com.example.scicalc.util.PreferencesManager): ViewModel() {
    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    private val _explanationJson = MutableStateFlow<String?>(null)
    val explanationJson: StateFlow<String?> = _explanationJson.asStateFlow()

    private val _explanation = MutableStateFlow<AiExplainResponse?>(null)
    val explanation: StateFlow<AiExplainResponse?> = _explanation.asStateFlow()

    private val _isExplaining = MutableStateFlow(false)
    val isExplaining: StateFlow<Boolean> = _isExplaining.asStateFlow()

    private val _needsConsent = MutableStateFlow(!prefs.getBoolean("AI_CONSENT", false))
    val needsConsent: StateFlow<Boolean> = _needsConsent.asStateFlow()

    private val parser = ExpressionParser()

    // Simple memory register
    private var memory: Double = 0.0

    // Very small undo/redo stack
    private val undoStack = ArrayDeque<String>()
    private val redoStack = ArrayDeque<String>()

    fun onButtonPressed(label: String) {
        when(label) {
            "=" -> compute()
            "C" -> clearAll()
            "CE" -> clearEntry()
            else -> append(label)
        }
    }

    fun toggleDegree() {
        _uiState.value = _uiState.value.copy(isDegree = !_uiState.value.isDegree)
    }

    fun memoryAdd() {
        val current = _uiState.value.result?.toDoubleOrNull()
        if (current != null) memory += current
    }

    fun memoryRecall() {
        _uiState.value = _uiState.value.copy(expression = _uiState.value.expression + memory.toString())
    }

    fun memoryClear() { memory = 0.0 }

    fun undo() {
        val expr = _uiState.value.expression
        if (expr.isNotEmpty()) {
            undoStack.addFirst(expr)
            val newExpr = expr.dropLast(1)
            _uiState.value = _uiState.value.copy(expression = newExpr)
        }
    }

    fun redo() {
        if (undoStack.isNotEmpty()) {
            val next = undoStack.removeFirst()
            _uiState.value = _uiState.value.copy(expression = next)
        }
    }

    fun clearEntry() {
        _uiState.value = _uiState.value.copy(expression = "")
    }

    private fun append(text: String) {
        _uiState.value = _uiState.value.copy(expression = _uiState.value.expression + text)
    }

    private fun clearAll() {
        _uiState.value = CalculatorUiState()
        undoStack.clear()
        redoStack.clear()
    }

    private fun compute() {
        viewModelScope.launch {
            val expr = _uiState.value.expression
            try {
                val result = parser.evaluate(expr, if (_uiState.value.isDegree) ExpressionParser.Mode.DEG else ExpressionParser.Mode.RAD)
                _uiState.value = _uiState.value.copy(result = result.toString(), history = listOf("$expr = $result") + _uiState.value.history)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(result = "Error: ${e.message}")
            }
        }
    }

    fun onHistoryItemClicked(item: String) {
        _uiState.value = _uiState.value.copy(expression = item.substringBefore(" = "))
    }

    fun requestExplanation() {
        val expr = _uiState.value.expression
        if (expr.isBlank()) return
        if (_needsConsent.value) return // caller should show consent dialog
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.Default) {
            _isExplaining.value = true
            try {
                val structured = aiRepository.explainExpressionStructured(expr, if (_uiState.value.isDegree) "DEG" else "RAD")
                _explanation.value = structured
                _explanationJson.value = try { com.google.gson.Gson().toJson(structured) } catch (_: Exception) { null }
            } catch (e: Exception) {
                // On error, clear explanation and keep error info in JSON field
                _explanation.value = null
                _explanationJson.value = "Error: ${e.message}"
            } finally {
                _isExplaining.value = false
            }
        }
    }

    fun giveConsent() {
        prefs.putBoolean("AI_CONSENT", true)
        _needsConsent.value = false
    }

    fun revokeConsent() {
        prefs.putBoolean("AI_CONSENT", false)
        _needsConsent.value = true
    }
}