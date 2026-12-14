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
        val solution = solver.solve(listOf(1.0, -3.0, 2.0))

        assertEquals("y'' - 3y' + 2y = 0", solution.equation)
        assertEquals(
            "y(x) = C1e^(2x) + C2e^(x)",
            solution.result
        )
    }

    @Test
    fun solvesRepeatedRealRoot() {
        val solution = solver.solve(listOf(1.0, -2.0, 1.0))

        assertEquals("y'' - 2y' + y = 0", solution.equation)
        assertEquals(
            "y(x) = (C1 + C2x)e^(x)",
            solution.result
        )
    }

    @Test
    fun solvesComplexConjugateRoots() {
        val solution = solver.solve(listOf(1.0, 2.0, 5.0))

        assertEquals("y'' + 2y' + 5y = 0", solution.equation)
        assertEquals(
            "y(x) = e^(-x)(C1cos(2x) + C2sin(2x))",
            solution.result
        )
    }

    @Test
    fun simplifiesDistinctRootsWithZeroRoot() {
        val solution = solver.solve(listOf(1.0, -2.0, 0.0))

        assertEquals("y'' - 2y' = 0", solution.equation)
        assertEquals(
            "y(x) = C1e^(2x) + C2",
            solution.result
        )
    }

    @Test
    fun simplifiesDistinctRootsWithFirstRootZero() {
        val solution = solver.solve(listOf(1.0, 2.0, 0.0))

        assertEquals("y'' + 2y' = 0", solution.equation)
        assertEquals(
            "y(x) = C1 + C2e^(-2x)",
            solution.result
        )
    }

    @Test
    fun simplifiesRepeatedZeroRoot() {
        val solution = solver.solve(listOf(1.0, 0.0, 0.0))

        assertEquals("y'' = 0", solution.equation)
        assertEquals("y(x) = C1 + C2x", solution.result)
        assertTrue(solution.steps.contains("r = 0"))
    }

    @Test
    fun simplifiesPurelyImaginaryUnitRoots() {
        val solution = solver.solve(listOf(1.0, 0.0, 1.0))

        assertEquals("y'' + y = 0", solution.equation)
        assertEquals(
            "y(x) = C1cos(x) + C2sin(x)",
            solution.result
        )
        assertTrue(solution.steps.contains("r = +/- i"))
    }

    @Test
    fun simplifiesPurelyImaginaryNonunitRoots() {
        val solution = solver.solve(listOf(1.0, 0.0, 4.0))

        assertEquals("y'' + 4y = 0", solution.equation)
        assertEquals(
            "y(x) = C1cos(2x) + C2sin(2x)",
            solution.result
        )
        assertTrue(solution.steps.contains("r = +/- 2i"))
    }

    @Test
    fun simplifiesUnitImaginaryPartWithNonzeroRealPart() {
        val solution = solver.solve(listOf(1.0, 2.0, 2.0))

        assertEquals(
            "y(x) = e^(-x)(C1cos(x) + C2sin(x))",
            solution.result
        )
        assertTrue(solution.steps.contains("r = -1 +/- i"))
    }

    @Test
    fun solvesNonunitLeadingCoefficient() {
        val solution = solver.solve(listOf(2.0, -6.0, 4.0))

        assertEquals("2y'' - 6y' + 4y = 0", solution.equation)
        assertEquals(
            "y(x) = C1e^(2x) + C2e^(x)",
            solution.result
        )
    }

    @Test
    fun solvesNegativeLeadingCoefficient() {
        val solution = solver.solve(listOf(-1.0, 0.0, -1.0))

        assertEquals("-y'' - y = 0", solution.equation)
        assertEquals(
            "y(x) = C1cos(x) + C2sin(x)",
            solution.result
        )
    }

    @Test
    fun solvesDecimalCoefficients() {
        val solution = solver.solve(listOf(0.5, -1.5, 1.0))

        assertEquals("0.5y'' - 1.5y' + y = 0", solution.equation)
        assertEquals(
            "y(x) = C1e^(2x) + C2e^(x)",
            solution.result
        )
    }

    @Test
    fun preservesNonintegerRoots() {
        val solution = solver.solve(listOf(4.0, -4.0, 1.0))

        assertEquals(
            "y(x) = (C1 + C2x)e^(0.5x)",
            solution.result
        )
    }

    @Test
    fun simplifiesCharacteristicEquation() {
        val solution = solver.solve(listOf(1.0, -3.0, 2.0))

        assertTrue(solution.steps.contains("r^2 - 3r + 2 = 0"))
    }

    @Test
    fun preservesUnitConstantInCharacteristicEquation() {
        val solution = solver.solve(listOf(1.0, 0.0, 1.0))

        assertTrue(solution.steps.contains("r^2 + 1 = 0"))
    }

    @Test
    fun formatsDiscriminantAndRoots() {
        val solution = solver.solve(listOf(1.0, -3.0, 2.0))

        assertTrue(solution.steps.contains("D = 1"))
        assertTrue(solution.steps.contains("r1 = 2"))
        assertTrue(solution.steps.contains("r2 = 1"))
    }

    @Test
    fun normalizesNegativeZero() {
        val solution = solver.solve(listOf(1.0, -0.0, -0.0))

        assertEquals("y'' = 0", solution.equation)
        assertEquals("y(x) = C1 + C2x", solution.result)
        assertTrue(solution.steps.contains("r = 0"))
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
        solver.solve(listOf(0.0, 2.0, 1.0))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNegativeZeroLeadingCoefficient() {
        solver.solve(listOf(-0.0, 2.0, 1.0))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNaN() {
        solver.solve(listOf(1.0, Double.NaN, 1.0))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsPositiveInfinity() {
        solver.solve(listOf(1.0, 2.0, Double.POSITIVE_INFINITY))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNegativeInfinity() {
        solver.solve(listOf(1.0, Double.NEGATIVE_INFINITY, 1.0))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsDiscriminantOverflow() {
        solver.solve(listOf(1.0, Double.MAX_VALUE, 1.0))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsRootOverflow() {
        solver.solve(listOf(Double.MIN_VALUE, 1.0, 0.0))
    }

    @Test
    fun returnsCorrectEquationType() {
        val solution = solver.solve(listOf(1.0, -3.0, 2.0))

        assertEquals(
            EquationType.SECOND_ORDER_ODE,
            solution.equationType
        )
    }

    @Test
    fun providesSolutionSteps() {
        val solution = solver.solve(listOf(1.0, -3.0, 2.0))

        assertTrue(solution.steps.isNotEmpty())
        assertTrue(
            solution.steps.contains("Construct the general solution.")
        )
    }
}
