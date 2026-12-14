package com.alejandropenaloza.difek.solver

import com.alejandropenaloza.difek.model.EquationType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for the transport equation solver.
 */
class TransportSolverTest {

    private val solver = TransportSolver()

    @Test
    fun solvesPositivePropagationSpeed() {
        val solution = solver.solve(listOf(3.0))

        assertEquals("u_t + 3u_x = 0", solution.equation)
        assertEquals("u(t,x) = f(x - 3t)", solution.result)
    }

    @Test
    fun solvesNegativePropagationSpeed() {
        val solution = solver.solve(listOf(-3.0))

        assertEquals("u_t - 3u_x = 0", solution.equation)
        assertEquals("u(t,x) = f(x + 3t)", solution.result)
    }

    @Test
    fun solvesZeroPropagationSpeed() {
        val solution = solver.solve(listOf(0.0))

        assertEquals("u_t = 0", solution.equation)
        assertEquals("u(t,x) = f(x)", solution.result)
    }

    @Test
    fun solvesPositiveDecimalPropagationSpeed() {
        val solution = solver.solve(listOf(0.5))

        assertEquals("u_t + 0.5u_x = 0", solution.equation)
        assertEquals("u(t,x) = f(x - 0.5t)", solution.result)
    }

    @Test
    fun solvesNegativeDecimalPropagationSpeed() {
        val solution = solver.solve(listOf(-0.5))

        assertEquals("u_t - 0.5u_x = 0", solution.equation)
        assertEquals("u(t,x) = f(x + 0.5t)", solution.result)
    }

    @Test
    fun simplifiesPositiveUnitPropagationSpeed() {
        val solution = solver.solve(listOf(1.0))

        assertEquals("u_t + u_x = 0", solution.equation)
        assertEquals("u(t,x) = f(x - t)", solution.result)
    }

    @Test
    fun simplifiesNegativeUnitPropagationSpeed() {
        val solution = solver.solve(listOf(-1.0))

        assertEquals("u_t - u_x = 0", solution.equation)
        assertEquals("u(t,x) = f(x + t)", solution.result)
    }

    @Test
    fun normalizesNegativeZero() {
        val solution = solver.solve(listOf(-0.0))

        assertEquals("u_t = 0", solution.equation)
        assertEquals("u(t,x) = f(x)", solution.result)
        assertTrue(solution.steps.contains("dx/dt = 0"))
    }

    @Test
    fun preservesSmallNonzeroPropagationSpeed() {
        val solution = solver.solve(listOf(1e-8))

        assertEquals(
            "u_t + 0.00000001u_x = 0",
            solution.equation
        )

        assertEquals(
            "u(t,x) = f(x - 0.00000001t)",
            solution.result
        )
    }

    @Test
    fun simplifiesPositiveSpeedIntermediateSteps() {
        val solution = solver.solve(listOf(3.0))

        assertTrue(solution.steps.contains("dx/dt = 3"))
        assertTrue(solution.steps.contains("du/dt = u_t + 3u_x = 0"))
        assertTrue(solution.steps.contains("x = x0 + 3t"))
        assertTrue(solution.steps.contains("x0 = x - 3t"))
    }

    @Test
    fun simplifiesNegativeSpeedIntermediateSteps() {
        val solution = solver.solve(listOf(-3.0))

        assertTrue(solution.steps.contains("dx/dt = -3"))
        assertTrue(solution.steps.contains("du/dt = u_t - 3u_x = 0"))
        assertTrue(solution.steps.contains("x = x0 - 3t"))
        assertTrue(solution.steps.contains("x0 = x + 3t"))
    }

    @Test
    fun simplifiesZeroSpeedIntermediateSteps() {
        val solution = solver.solve(listOf(0.0))

        assertTrue(solution.steps.contains("dx/dt = 0"))
        assertTrue(solution.steps.contains("du/dt = u_t = 0"))
        assertTrue(solution.steps.contains("x = x0"))
        assertTrue(solution.steps.contains("x0 = x"))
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
        val solution = solver.solve(listOf(3.0))

        assertEquals(
            EquationType.TRANSPORT_PDE,
            solution.equationType
        )
    }

    @Test
    fun providesSolutionSteps() {
        val solution = solver.solve(listOf(3.0))

        assertTrue(solution.steps.isNotEmpty())
        assertTrue(
            solution.steps.contains(
                "The solution remains constant along characteristics."
            )
        )
        assertTrue(
            solution.steps.contains("Construct the general solution.")
        )
    }
}
