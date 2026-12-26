package com.hsos.calculator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ExpressionEvaluatorTest {
    @Test fun respectsOperatorPrecedence() {
        assertEquals(14.0, evaluateExpression("2 + 3 * 4"), 0.000001)
    }

    @Test fun supportsParentheses() {
        assertEquals(20.0, evaluateExpression("(2 + 3) * 4"), 0.000001)
    }

    @Test fun supportsUnarySignsAndDecimals() {
        assertEquals(-1.5, evaluateExpression("-(2.5 - 1)"), 0.000001)
        assertEquals(0.75, evaluateExpression(".5 + .25"), 0.000001)
    }

    @Test fun supportsDivisionAndMultiplication() {
        assertEquals(2.5, evaluateExpression("10 / 2 * .5"), 0.000001)
    }

    @Test fun rejectsDivisionByZero() {
        assertThrows(IllegalArgumentException::class.java) {
            evaluateExpression("7 / (3 - 3)")
        }
    }

    @Test fun rejectsMalformedExpressions() {
        assertThrows(IllegalArgumentException::class.java) { evaluateExpression("2 +") }
        assertThrows(IllegalArgumentException::class.java) { evaluateExpression("(2 + 3") }
        assertThrows(IllegalArgumentException::class.java) { evaluateExpression("2 ** 3") }
        assertThrows(IllegalArgumentException::class.java) { evaluateExpression("") }
    }

    @Test fun rejectsExpressionsAboveLengthLimit() {
        assertThrows(IllegalArgumentException::class.java) {
            evaluateExpression("1".repeat(257))
        }
    }
}
