package com.hsos.calculator

/**
 * Evaluates arithmetic expressions without using a scripting engine or dynamic code execution.
 * Supported operators: +, -, *, /, unary signs, decimals, and parentheses.
 */
fun evaluateExpression(expression: String): Double {
    require(expression.isNotBlank()) { "Enter an expression." }
    require(expression.length <= 256) { "Expression is too long." }
    return ExpressionParser(expression).parse()
}

private class ExpressionParser(private val source: String) {
    private var position = 0

    fun parse(): Double {
        val value = parseExpression()
        skipWhitespace()
        require(position == source.length) { "Unexpected character at position ${position + 1}." }
        require(value.isFinite()) { "Result is outside the supported range." }
        return value
    }

    private fun parseExpression(): Double {
        var value = parseTerm()
        while (true) {
            skipWhitespace()
            value = when (peek()) {
                '+' -> {
                    position++
                    value + parseTerm()
                }
                '-' -> {
                    position++
                    value - parseTerm()
                }
                else -> return value
            }
        }
    }

    private fun parseTerm(): Double {
        var value = parseUnary()
        while (true) {
            skipWhitespace()
            value = when (peek()) {
                '*' -> {
                    position++
                    value * parseUnary()
                }
                '/' -> {
                    position++
                    val divisor = parseUnary()
                    require(divisor != 0.0) { "Cannot divide by zero." }
                    value / divisor
                }
                else -> return value
            }
        }
    }

    private fun parseUnary(): Double {
        skipWhitespace()
        return when (peek()) {
            '+' -> {
                position++
                parseUnary()
            }
            '-' -> {
                position++
                -parseUnary()
            }
            else -> parsePrimary()
        }
    }

    private fun parsePrimary(): Double {
        skipWhitespace()
        if (peek() == '(') {
            position++
            val value = parseExpression()
            skipWhitespace()
            require(peek() == ')') { "Missing closing parenthesis." }
            position++
            return value
        }
        return parseNumber()
    }

    private fun parseNumber(): Double {
        skipWhitespace()
        val start = position
        var hasDigit = false
        while (peek()?.isDigit() == true) {
            hasDigit = true
            position++
        }
        if (peek() == '.') {
            position++
            while (peek()?.isDigit() == true) {
                hasDigit = true
                position++
            }
        }
        require(hasDigit) { "Expected a number at position ${start + 1}." }
        return source.substring(start, position).toDoubleOrNull()
            ?: throw IllegalArgumentException("Invalid number.")
    }

    private fun skipWhitespace() {
        while (peek()?.isWhitespace() == true) position++
    }

    private fun peek(): Char? = source.getOrNull(position)
}
