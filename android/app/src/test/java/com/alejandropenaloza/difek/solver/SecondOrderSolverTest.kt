
package com.alejandropenaloza.difek.solver

import com.alejandropenaloza.difek.model.EquationType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for the second-order differential equation solver.
 */
class SecondOrderSolverTest {

    private val solver = SecondOrderSolver()

    @Test
    fun solvesDistinctRealRoots() {
        val solution = solver.solve(listOf(1.0, -5.0, 6.0))

        assertEquals(
            "y(x) = C1e^((3.0)x) + C2e^((2.0)x)",
            solution.result
        )
    }

    @Test
    fun solvesRepeatedRealRoot() {
        val solution = solver.solve(listOf(1.0, -4.0, 4.0))

        assertEquals(
            "y(x) = (C1 + C2x)e^((2.0)x)",
            solution.result
        )
    }

    @Test
    fun solvesComplexConjugateRoots() {
        val solution = solver.solve(listOf(1.0, 2.0, 5.0))

        assertEquals(
            "y(x) = e^((-1.0)x)" +
                    "(C1cos((2.0)x) + C2sin((2.0)x))",
            solution.result
        )
    }

    @Test
    fun solvesNonmonicEquation() {
        val solution = solver.solve(listOf(2.0, -6.0, 4.0))

        assertEquals(
            "y(x) = C1e^((2.0)x) + C2e^((1.0)x)",
            solution.result
        )
    }

    @Test
    fun solvesNegativeLeadingCoefficient() {
        val solution = solver.solve(listOf(-1.0, -2.0, -5.0))

        assertEquals(
            "y(x) = e^((-1.0)x)" +
                    "(C1cos((2.0)x) + C2sin((2.0)x))",
            solution.result
        )
    }

    @Test
    fun solvesZeroConstantCoefficient() {
        val solution = solver.solve(listOf(1.0, -2.0, 0.0))

        assertEquals(
            "y(x) = C1e^((2.0)x) + C2e^((0.0)x)",
            solution.result
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsMissingCoefficients() {
        solver.solve(listOf(1.0, 2.0))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsExcessCoefficients() {
        solver.solve(listOf(1.0, 2.0, 3.0, 4.0))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsZeroLeadingCoefficient() {
        solver.solve(listOf(0.0, 2.0, 3.0))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNaNCoefficient() {
        solver.solve(listOf(Double.NaN, 2.0, 3.0))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInfiniteCoefficient() {
        solver.solve(listOf(1.0, Double.POSITIVE_INFINITY, 3.0))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsDiscriminantOverflow() {
        solver.solve(listOf(1.0, 1e308, 1.0))
    }

    @Test
    fun returnsCorrectEquationMetadata() {
        val solution = solver.solve(listOf(1.0, -5.0, 6.0))

        assertEquals(
            EquationType.SECOND_ORDER_ODE,
            solution.equationType
        )

        assertEquals(
            "(1.0)y'' + (-5.0)y' + (6.0)y = 0",
            solution.equation
        )
    }

    @Test
    fun generatesIntermediateSteps() {
        val solution = solver.solve(listOf(1.0, -5.0, 6.0))

        assertTrue(solution.steps.contains("D = 1.0"))
        assertTrue(solution.steps.contains("r1 = 3.0"))
        assertTrue(solution.steps.contains("r2 = 2.0"))
    }
}
