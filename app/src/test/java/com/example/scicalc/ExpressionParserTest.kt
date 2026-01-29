package com.example.scicalc

import com.example.scicalc.util.ExpressionParser
import org.junit.Assert.assertEquals
import org.junit.Test

class ExpressionParserTest {
    private val parser = ExpressionParser()

    @Test
    fun testBasic() {
        assertEquals(7.0, parser.evaluate("3+4"), 0.0001)
    }

    @Test
    fun testFunctionsDeg() {
        val res = parser.evaluate("sin(30)", ExpressionParser.Mode.DEG)
        assertEquals(0.5, res, 0.0001)
    }
}