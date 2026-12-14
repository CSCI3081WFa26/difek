package com.alejandropenaloza.difek.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InputValidatorTest {

    @Test
    fun parsePositiveCoefficient() {
        assertEquals(
            5.0,
            InputValidator.parseCoefficient("5")!!,
            0.0
        )
    }

    @Test
    fun parseNegativeCoefficient() {
        assertEquals(
            -3.0,
            InputValidator.parseCoefficient("-3")!!,
            0.0
        )
    }

    @Test
    fun parseDecimalCoefficient() {
        assertEquals(
            2.5,
            InputValidator.parseCoefficient("2.5")!!,
            0.0
        )
    }

    @Test
    fun parseZeroCoefficient() {
        assertEquals(
            0.0,
            InputValidator.parseCoefficient("0")!!,
            0.0
        )
    }

    @Test
    fun parseCoefficientWithWhitespace() {
        assertEquals(
            4.5,
            InputValidator.parseCoefficient(" 4.5 ")!!,
            0.0
        )
    }

    @Test
    fun rejectNullInput() {
        assertNull(
            InputValidator.parseCoefficient(null)
        )
    }

    @Test
    fun rejectEmptyInput() {
        assertNull(
            InputValidator.parseCoefficient("")
        )
    }

    @Test
    fun rejectBlankInput() {
        assertNull(
            InputValidator.parseCoefficient("   ")
        )
    }

    @Test
    fun rejectNonNumericalInput() {
        assertNull(
            InputValidator.parseCoefficient("abc")
        )
    }

    @Test
    fun rejectNaN() {
        assertNull(
            InputValidator.parseCoefficient("NaN")
        )
    }

    @Test
    fun rejectPositiveInfinity() {
        assertNull(
            InputValidator.parseCoefficient("Infinity")
        )
    }

    @Test
    fun rejectNegativeInfinity() {
        assertNull(
            InputValidator.parseCoefficient("-Infinity")
        )
    }

    @Test
    fun acceptPositiveLeadingCoefficient() {
        assertTrue(
            InputValidator.isValidLeadingCoefficient(2.0)
        )
    }

    @Test
    fun acceptNegativeLeadingCoefficient() {
        assertTrue(
            InputValidator.isValidLeadingCoefficient(-2.0)
        )
    }

    @Test
    fun rejectZeroLeadingCoefficient() {
        assertFalse(
            InputValidator.isValidLeadingCoefficient(0.0)
        )
    }

    @Test
    fun rejectNegativeZeroLeadingCoefficient() {
        assertFalse(
            InputValidator.isValidLeadingCoefficient(-0.0)
        )
    }

    @Test
    fun rejectNaNLeadingCoefficient() {
        assertFalse(
            InputValidator.isValidLeadingCoefficient(Double.NaN)
        )
    }

    @Test
    fun rejectInfiniteLeadingCoefficient() {
        assertFalse(
            InputValidator.isValidLeadingCoefficient(
                Double.POSITIVE_INFINITY
            )
        )
    }
}
