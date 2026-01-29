package com.example.scicalc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.scicalc.ui.theme.ScientificCalculatorTheme
import com.example.scicalc.ui.GraphScreen

class GraphActivity : ComponentActivity() {
    companion object {
        const val EXTRA_EXPR = "extra_expression"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val expr = intent?.getStringExtra(EXTRA_EXPR) ?: ""
        setContent {
            ScientificCalculatorTheme {
                GraphScreen(expression = expr)
            }
        }
    }
} 