package com.alejandropenaloza.difek.util

import org.junit.Assert.assertEquals
import org.junit.Test

class MathFormatterTest {

    @Test
    fun formatsIntegerWithoutDecimalPlaces() {
        assertEquals("2", MathFormatter.formatNumber(2.0))
    }

    @Test
    fun preservesDecimalValue() {
        assertEquals("2.125", MathFormatter.formatNumber(2.125))
    }

    @Test
    fun formatsNegativeNumber() {
        assertEquals("-2.5", MathFormatter.formatNumber(-2.5))
    }

    @Test
    fun normalizesNegativeZero() {
        assertEquals("0", MathFormatter.formatNumber(-0.0))
    }

    @Test
    fun preservesSmallNonzeroValue() {
        assertEquals("0.00000001", MathFormatter.formatNumber(1e-8))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNaN() {
        MathFormatter.formatNumber(Double.NaN)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInfinity() {
        MathFormatter.formatNumber(Double.POSITIVE_INFINITY)
    }

    @Test
    fun formatsPositiveUnitCoefficient() {
        assertEquals("x", MathFormatter.formatTerm(1.0, "x"))
    }

    @Test
    fun formatsNegativeUnitCoefficient() {
        assertEquals("-x", MathFormatter.formatTerm(-1.0, "x"))
    }

    @Test
    fun formatsZeroCoefficient() {
        assertEquals("0", MathFormatter.formatTerm(0.0, "x"))
    }

    @Test
    fun formatsNonunitCoefficient() {
        assertEquals("3x", MathFormatter.formatTerm(3.0, "x"))
    }

    @Test
    fun formatsPositiveSignedTerm() {
        assertEquals(
            " + 2x",
            MathFormatter.formatSignedTerm(2.0, "x")
        )
    }

    @Test
    fun formatsNegativeSignedTerm() {
        assertEquals(
            " - 2x",
            MathFormatter.formatSignedTerm(-2.0, "x")
        )
    }

    @Test
    fun omitsZeroSignedTerm() {
        assertEquals(
            "",
            MathFormatter.formatSignedTerm(0.0, "x")
        )
    }

    @Test
    fun formatsCharacteristicExpression() {
        assertEquals(
            "r^2 - 3r + 2",
            MathFormatter.formatLinearExpression(
                listOf(
                    1.0 to "r^2",
                    -3.0 to "r",
                    2.0 to ""
                )
            )
        )
    }

    @Test
    fun omitsZeroTerms() {
        assertEquals(
            "r^2",
            MathFormatter.formatLinearExpression(
                listOf(
                    1.0 to "r^2",
                    0.0 to "r",
                    0.0 to ""
                )
            )
        )
    }

    @Test
    fun formatsAllZeroExpression() {
        assertEquals(
            "0",
            MathFormatter.formatLinearExpression(
                listOf(
                    0.0 to "x",
                    0.0 to "y"
                )
            )
        )
    }

    @Test
    fun formatsExponentialFactor() {
        assertEquals(
            "e^(-2x)",
            MathFormatter.formatExponentialFactor(-2.0)
        )
    }

    @Test
    fun omitsZeroExponentialFactor() {
        assertEquals(
            "",
            MathFormatter.formatExponentialFactor(-0.0)
        )
    }

    @Test
    fun preservesUnitConstantTerms() {
        assertEquals("1", MathFormatter.formatTerm(1.0, ""))
        assertEquals("-1", MathFormatter.formatTerm(-1.0, ""))
    }
}
