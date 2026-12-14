package com.alejandropenaloza.difek.solver

import com.alejandropenaloza.difek.model.EquationType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for the first-order differential equation solver.
 */
class FirstOrderSolverTest {

    private val solver = FirstOrderSolver()

    @Test
    fun solvesPositiveCoefficient() {
        val solution = solver.solve(listOf(2.0))
        assertEquals(
            "y' + 2y = 0",
            solution.equation
        )
        assertEquals(
            "y(x) = Ce^(-2x)",
            solution.result
        )
    }

    @Test
    fun solvesNegativeCoefficient() {
        val solution = solver.solve(listOf(-2.0))
        assertEquals(
            "y' - 2y = 0",
            solution.equation
        )
        assertEquals(
            "y(x) = Ce^(2x)",
            solution.result
        )
    }

    @Test
    fun solvesZeroCoefficient() {
        val solution = solver.solve(listOf(0.0))
        assertEquals("y' = 0", solution.equation)
        assertEquals("y(x) = C", solution.result)
    }

    @Test
    fun solvesDecimalCoefficient() {
        val solution = solver.solve(listOf(0.6))
        assertEquals("y' + 0.6y = 0", solution.equation)
        assertEquals(
            "y(x) = Ce^(-0.6x)",
            solution.result
        )
    }
    @Test
    fun simplifiesPositiveUnitCoefficient() {
        val solution = solver.solve(listOf(1.0))

        assertEquals("y' + y = 0", solution.equation)
        assertEquals("y(x) = Ce^(-x)", solution.result)
    }

    @Test
    fun simplifiesNegativeUnitCoefficient() {
        val solution = solver.solve(listOf(-1.0))

        assertEquals("y' - y = 0", solution.equation)
        assertEquals("y(x) = Ce^(x)", solution.result)
    }

    @Test
    fun normalizesNegativeZero() {
        val solution = solver.solve(listOf(-0.0))

        assertEquals("y' = 0", solution.equation)
        assertEquals("y(x) = C", solution.result)

        assertFalse(solution.steps.any { it.contains("-0.0") })
    }

    @Test
    fun simplifiesIntermediateSteps() {
        val solution = solver.solve(listOf(2.0))

        assertTrue(solution.steps.contains("dy/dx = -2y"))
        assertTrue(solution.steps.contains("dy/y = -2dx"))
        assertTrue(solution.steps.contains("ln|y| = -2x + C1"))
    }

    @Test
    fun simplifiesZeroCoefficientDerivation() {
        val solution = solver.solve(listOf(0.0))

        assertTrue(solution.steps.contains("dy/dx = 0"))
        assertTrue(solution.steps.contains("y(x) = C"))

        assertFalse(solution.steps.any { it.contains("dy/y") })
    }

    @Test
    fun preservesSmallNonzeroCoefficient() {
        val solution = solver.solve(listOf(1e-8))

        assertEquals(
            "y' + 0.00000001y = 0",
            solution.equation
        )

        assertEquals(
            "y(x) = Ce^(-0.00000001x)",
            solution.result
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsMissingCoefficient() {
        solver.solve(emptyList())
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsExcessCoefficients() {
        solver.solve(listOf(1.0, 2.0))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNaN() {
        solver.solve(listOf(Double.NaN))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsPositiveInfinity() {
        solver.solve(listOf(Double.POSITIVE_INFINITY))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNegativeInfinity() {
        solver.solve(listOf(Double.NEGATIVE_INFINITY))
    }

    @Test
    fun returnsCorrectEquationType() {
        val solution = solver.solve(listOf(2.0))

        assertEquals(
            EquationType.FIRST_ORDER_ODE,
            solution.equationType
        )
    }

    @Test
    fun providesSolutionSteps() {
        val solution = solver.solve(listOf(2.0))

        assertTrue(solution.steps.isNotEmpty())
    }

    @Test
    fun includesZeroSolution() {
        val solution = solver.solve(listOf(2.0))

        assertTrue(
            solution.steps.contains(
                "Include the zero solution by allowing C = 0."
            )
        )
    }
}
