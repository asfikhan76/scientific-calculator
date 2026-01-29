package com.example.scicalc.util

import kotlin.math.*

class ExpressionParser {
    enum class Mode { DEG, RAD }

    private val functions = mapOf<String, (Double)->Double>(
        "sin" to { x -> sin(x) },
        "cos" to { x -> cos(x) },
        "tan" to { x -> tan(x) },
        "sqrt" to { x -> sqrt(x) },
        "ln" to { x -> ln(x) },
        "log" to { x -> log10(x) },
        "exp" to { x -> exp(x) }
    )

    // A simple shunting-yard + eval with function support and constants
    fun evaluate(expr: String, mode: Mode = Mode.RAD): Double {
        val tokens = tokenize(expr)
        val rpn = toRPN(tokens)
        return evalRPN(rpn, mode, null)
    }

    // Evaluate expression where variable 'x' is substituted with xValue
    fun evaluateWithX(expr: String, xValue: Double, mode: Mode = Mode.RAD): Double {
        val tokens = tokenize(expr)
        val rpn = toRPN(tokens)
        return evalRPN(rpn, mode, xValue)
    }

    private fun tokenize(s: String): List<String> {
        val out = mutableListOf<String>()
        var i = 0
        while (i < s.length) {
            val c = s[i]
            when {
                c.isWhitespace() -> i++
                c.isDigit() || c == '.' -> {
                    val start = i
                    while (i < s.length && (s[i].isDigit() || s[i]=='.')) i++
                    out += s.substring(start, i)
                }
                c.isLetter() -> {
                    val start = i
                    while (i < s.length && s[i].isLetter()) i++
                    out += s.substring(start, i)
                }
                else -> {
                    out += c.toString()
                    i++
                }
            }
        }
        return out
    }

    private fun toRPN(tokens: List<String>): List<String> {
        val out = mutableListOf<String>()
        val ops = ArrayDeque<String>()
        val prec = mapOf("+" to 1, "-" to 1, "*" to 2, "/" to 2, "^" to 3)

        for (t in tokens) {
            when {
                t.toDoubleOrNull() != null -> out += t
                t == "pi" || t == "π" -> out += Math.PI.toString()
                t == "e" -> out += Math.E.toString()
                t == "x" -> out += "x"
                functions.containsKey(t) -> ops.addFirst(t)
                t == "," -> {
                    while (ops.isNotEmpty() && ops.first() != "(") out += ops.removeFirst()
                }
                t == "(" -> ops.addFirst(t)
                t == ")" -> {
                    while (ops.isNotEmpty() && ops.first() != "(") out += ops.removeFirst()
                    if (ops.isNotEmpty() && ops.first() == "(") ops.removeFirst()
                    if (ops.isNotEmpty() && functions.containsKey(ops.first())) out += ops.removeFirst()
                }
                prec.containsKey(t) -> {
                    while (ops.isNotEmpty() && prec.containsKey(ops.first()) && prec[ops.first()]!! >= prec[t]!!) out += ops.removeFirst()
                    ops.addFirst(t)
                }
                else -> throw IllegalArgumentException("Unknown token: '$t' while parsing tokens=$tokens")
            }
        }
        while (ops.isNotEmpty()) out += ops.removeFirst()
        return out
    }

    private fun evalRPN(rpn: List<String>, mode: Mode, xValue: Double?): Double {
        val st = ArrayDeque<Double>()
        for (t in rpn) {
            when {
                t == "x" -> {
                    val v = xValue ?: throw IllegalArgumentException("x variable not provided")
                    st.addFirst(v)
                }
                t.toDoubleOrNull() != null -> st.addFirst(t.toDouble())
                functions.containsKey(t) -> {
                    val a = st.removeFirst()
                    val arg = if (mode==Mode.DEG) Math.toRadians(a) else a
                    st.addFirst(functions[t]!!(arg))
                }
                t == "+" -> { val b = st.removeFirst(); val a = st.removeFirst(); st.addFirst(a+b) }
                t == "-" -> { val b = st.removeFirst(); val a = st.removeFirst(); st.addFirst(a-b) }
                t == "*" -> { val b = st.removeFirst(); val a = st.removeFirst(); st.addFirst(a*b) }
                t == "/" -> { val b = st.removeFirst(); val a = st.removeFirst(); st.addFirst(a/b) }
                t == "^" -> { val b = st.removeFirst(); val a = st.removeFirst(); st.addFirst(a.pow(b)) }
                else -> throw IllegalArgumentException("Unknown RPN token: $t")
            }
        }
        return st.first()
    }
}