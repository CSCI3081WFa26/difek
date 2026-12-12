
package com.alejandropenaloza.difek.solver

import com.alejandropenaloza.difek.model.EquationType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for the first-order differential equation solver.
 */
class FirstOrderSolverTest {

    private val solver = FirstOrderSolver()

    @Test
    fun solvesPositiveCoefficient() {
        val solution = solver.solve(listOf(3.0))

        assertEquals(
            "y(x) = Ce^((-3.0)x)",
            solution.result
        )
    }

    @Test
    fun solvesNegativeCoefficient() {
        val solution = solver.solve(listOf(-2.0))

        assertEquals(
            "y(x) = Ce^((2.0)x)",
            solution.result
        )
    }

    @Test
    fun solvesZeroCoefficient() {
        val solution = solver.solve(listOf(0.0))

        assertEquals("y(x) = C", solution.result)
    }

    @Test
    fun solvesDecimalCoefficient() {
        val solution = solver.solve(listOf(0.5))

        assertEquals(
            "y(x) = Ce^((-0.5)x)",
            solution.result
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsMissingCoefficient() {
        solver.solve(emptyList())
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsExcessCoefficients() {
        solver.solve(listOf(2.0, 3.0))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNaNCoefficient() {
        solver.solve(listOf(Double.NaN))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInfiniteCoefficient() {
        solver.solve(listOf(Double.POSITIVE_INFINITY))
    }

    @Test
    fun returnsCorrectEquationMetadata() {
        val solution = solver.solve(listOf(3.0))

        assertEquals(
            EquationType.FIRST_ORDER_ODE,
            solution.equationType
        )

        assertEquals(
            "y' + (3.0)y = 0",
            solution.equation
        )
    }

    @Test
    fun generatesIntermediateSteps() {
        val solution = solver.solve(listOf(3.0))

        assertTrue(
            solution.steps.contains("dy/y = (-3.0) dx")
        )

        assertTrue(
            solution.steps.contains("ln|y| = (-3.0)x + C1")
        )
    }
}
