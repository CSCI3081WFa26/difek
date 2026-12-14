package com.alejandropenaloza.difek.integration

import com.alejandropenaloza.difek.model.EquationType
import com.alejandropenaloza.difek.solver.EquationSolver
import com.alejandropenaloza.difek.solver.FirstOrderSolver
import com.alejandropenaloza.difek.solver.SecondOrderSolver
import com.alejandropenaloza.difek.solver.TransportSolver
import com.alejandropenaloza.difek.util.InputValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Integration tests for the mathematical engine.
 *
 * Verifies the interaction between input validation,
 * solver implementations, mathematical formatting,
 * and the shared solution model.
 */
class MathematicalEngineTest {

    private val solvers: List<EquationSolver> = listOf(
        FirstOrderSolver(),
        SecondOrderSolver(),
        TransportSolver()
    )

    @Test
    fun providesSolverForEverySupportedEquationType() {
        val supportedTypes = solvers.map { it.equationType }

        assertEquals(
            EquationType.entries.toSet(),
            supportedTypes.toSet()
        )

        assertEquals(
            supportedTypes.size,
            supportedTypes.distinct().size
        )
    }

    @Test
    fun solvesFirstOrderEquationFromValidatedInput() {
        val solver: EquationSolver = FirstOrderSolver()

        val coefficients = listOf(" -2.0 ").map {
            requireNotNull(InputValidator.parseCoefficient(it))
        }

        val solution = solver.solve(coefficients)

        assertEquals(solver.equationType, solution.equationType)
        assertEquals("y' - 2y = 0", solution.equation)
        assertEquals("y(x) = Ce^(2x)", solution.result)
        assertTrue(solution.steps.isNotEmpty())
    }

    @Test
    fun solvesSecondOrderEquationFromValidatedInput() {
        val solver: EquationSolver = SecondOrderSolver()

        val coefficients = listOf("1", "0", "1").map {
            requireNotNull(InputValidator.parseCoefficient(it))
        }

        assertTrue(
            InputValidator.isValidLeadingCoefficient(coefficients[0])
        )

        val solution = solver.solve(coefficients)

        assertEquals(solver.equationType, solution.equationType)
        assertEquals("y'' + y = 0", solution.equation)
        assertEquals(
            "y(x) = C1cos(x) + C2sin(x)",
            solution.result
        )
        assertTrue(solution.steps.isNotEmpty())
    }

    @Test
    fun solvesTransportEquationFromValidatedInput() {
        val solver: EquationSolver = TransportSolver()

        val coefficients = listOf("-1.0").map {
            requireNotNull(InputValidator.parseCoefficient(it))
        }

        val solution = solver.solve(coefficients)

        assertEquals(solver.equationType, solution.equationType)
        assertEquals("u_t - u_x = 0", solution.equation)
        assertEquals("u(t,x) = f(x + t)", solution.result)
        assertTrue(solution.steps.isNotEmpty())
    }

    @Test
    fun allSolversProduceCompleteSolutions() {
        val inputs = mapOf(
            EquationType.FIRST_ORDER_ODE to listOf(2.0),
            EquationType.SECOND_ORDER_ODE to listOf(1.0, -3.0, 2.0),
            EquationType.TRANSPORT_PDE to listOf(3.0)
        )

        for (solver in solvers) {
            val coefficients = inputs.getValue(solver.equationType)
            val solution = solver.solve(coefficients)

            assertEquals(solver.equationType, solution.equationType)
            assertTrue(solution.equation.isNotBlank())
            assertTrue(solution.steps.isNotEmpty())
            assertTrue(solution.steps.all { it.isNotBlank() })
            assertTrue(solution.result.isNotBlank())
        }
    }

    @Test
    fun allSolversNormalizeNegativeZero() {
        val inputs = mapOf(
            EquationType.FIRST_ORDER_ODE to listOf(-0.0),
            EquationType.SECOND_ORDER_ODE to listOf(1.0, -0.0, -0.0),
            EquationType.TRANSPORT_PDE to listOf(-0.0)
        )

        for (solver in solvers) {
            val coefficients = inputs.getValue(solver.equationType)
            val solution = solver.solve(coefficients)

            val expressions = listOf(
                solution.equation,
                solution.result
            ) + solution.steps

            assertFalse(
                expressions.any { it.contains("-0.0") }
            )
        }
    }
}
