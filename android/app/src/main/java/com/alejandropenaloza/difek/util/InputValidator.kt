package com.alejandropenaloza.difek.util

/**
 * Provides numerical input validation independently
 * of the Android user interface.
 */
object InputValidator {

    /**
     * Parses a finite numerical coefficient.
     *
     * Returns null when the input is missing,
     * invalid, or non-finite.
     */
    fun parseCoefficient(input: String?): Double? {
        val value = input
            ?.trim()
            ?.toDoubleOrNull()

        return value?.takeIf { it.isFinite() }
    }

    /**
     * Determines whether a coefficient can be used
     * as the leading coefficient of a second-order ODE.
     */
    fun isValidLeadingCoefficient(value: Double): Boolean {
        return value.isFinite() && value != 0.0
    }
}
