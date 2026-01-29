package com.example.scicalc

import com.example.scicalc.util.ExpressionParser
import org.junit.Assert.assertEquals
import org.junit.Test

class ExpressionParserGraphTest {
    private val parser = ExpressionParser()

    @Test
    fun testEvaluateWithX() {
        val res = parser.evaluateWithX("x^2 + 2*x", 3.0)
        assertEquals(3.0*3.0 + 2*3.0, res, 0.0001)
    }
}