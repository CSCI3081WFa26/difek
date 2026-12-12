
package com.alejandropenaloza.difek.solver

import com.alejandropenaloza.difek.model.EquationType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for the transport differential equation solver.
 */
class TransportSolverTest {

    private val solver = TransportSolver()

    @Test
    fun solvesPositiveSpeed() {
        val solution = solver.solve(listOf(3.0))

        assertEquals(
            "u(t,x) = f(x - 3.0t)",
            solution.result
        )
    }

    @Test
    fun solvesNegativeSpeed() {
        val solution = solver.solve(listOf(-2.0))

        assertEquals(
            "u(t,x) = f(x + 2.0t)",
            solution.result
        )
    }

    @Test
    fun solvesZeroSpeed() {
        val solution = solver.solve(listOf(0.0))

        assertEquals(
            "u(t,x) = f(x)",
            solution.result
        )
    }

    @Test
    fun solvesDecimalSpeed() {
        val solution = solver.solve(listOf(0.5))

        assertEquals(
            "u(t,x) = f(x - 0.5t)",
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
            EquationType.TRANSPORT_PDE,
            solution.equationType
        )

        assertEquals(
            "u_t + (3.0)u_x = 0",
            solution.equation
        )
    }

    @Test
    fun generatesIntermediateSteps() {
        val solution = solver.solve(listOf(3.0))

        assertTrue(
            solution.steps.contains("dx/dt = 3.0")
        )

        assertTrue(
            solution.steps.contains(
                "du/dt = u_t + (3.0)u_x = 0"
            )
        )

        assertTrue(
            solution.steps.contains("x0 = x - (3.0)t")
        )
    }
}
