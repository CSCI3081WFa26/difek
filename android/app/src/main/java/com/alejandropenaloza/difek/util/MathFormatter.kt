package com.alejandropenaloza.difek.util

import java.math.BigDecimal
import kotlin.math.abs

/**
 * Provides consistent formatting of numerical values
 * and mathematical expressions.
 *
 * Formatting does not modify the underlying numerical
 * computations performed by the mathematical solvers.
 */
object MathFormatter {

    /**
     * Formats a finite numerical value without unnecessary
     * trailing zeros or negative zero.
     */
    fun formatNumber(value: Double): String {
        require(value.isFinite()) {
            "The value must be finite."
        }

        if (value == 0.0) {
            return "0"
        }

        return BigDecimal.valueOf(value)
            .stripTrailingZeros()
            .toPlainString()
    }

    /**
     * Formats a coefficient multiplied by a symbolic term.
     */
    fun formatTerm(
        coefficient: Double,
        symbol: String
    ): String {
        require(coefficient.isFinite()) {
            "The coefficient must be finite."
        }
        if (symbol.isEmpty()) {
            return formatNumber(coefficient)
        }

        return when (coefficient) {
            0.0 -> "0"
            1.0 -> symbol
            -1.0 -> "-$symbol"
            else -> "${formatNumber(coefficient)}$symbol"
        }
    }

    /**
     * Formats a signed term appended to an existing expression.
     * Zero terms are omitted.
     */
    fun formatSignedTerm(
        coefficient: Double,
        symbol: String
    ): String {
        require(coefficient.isFinite()) {
            "The coefficient must be finite."
        }

        return when {
            coefficient == 0.0 -> ""
            coefficient > 0.0 ->
                " + ${formatTerm(coefficient, symbol)}"
            else ->
                " - ${formatTerm(abs(coefficient), symbol)}"
        }
    }

    /**
     * Formats a sum of coefficient-symbol pairs,
     * omitting terms with zero coefficients.
     */
    fun formatLinearExpression(
        terms: List<Pair<Double, String>>
    ): String {
        val expression = StringBuilder()

        for ((coefficient, symbol) in terms) {
            if (coefficient == 0.0) {
                continue
            }

            if (expression.isEmpty()) {
                expression.append(
                    formatTerm(coefficient, symbol)
                )
            } else {
                expression.append(
                    formatSignedTerm(coefficient, symbol)
                )
            }
        }

        return expression.toString().ifEmpty { "0" }
    }

    /**
     * Formats an exponential factor, omitting it when
     * the exponent coefficient is zero.
     */
    fun formatExponentialFactor(
        coefficient: Double,
        variable: String = "x"
    ): String {
        require(coefficient.isFinite()) {
            "The coefficient must be finite."
        }

        if (coefficient == 0.0) {
            return ""
        }

        val exponent = formatTerm(coefficient, variable)

        return "e^($exponent)"
    }
}
