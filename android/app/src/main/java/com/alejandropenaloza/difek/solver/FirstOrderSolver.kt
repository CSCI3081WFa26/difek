package com.alejandropenaloza.difek.solver

import com.alejandropenaloza.difek.model.EquationType
import com.alejandropenaloza.difek.model.Solution
import com.alejandropenaloza.difek.util.MathFormatter


/**
 * Solves first-order homogeneous linear differential equations
 * with constant coefficients using separation of variables.
 */
class FirstOrderSolver : EquationSolver {

    override val equationType = EquationType.FIRST_ORDER_ODE

    /**
     * Solves y' + ay = 0.
     *
     * @param coefficients A list containing coefficient a.
     * @return The general solution and intermediate steps.
     */
    override fun solve(coefficients: List<Double>): Solution {
        require(coefficients.size == 1) {
            "Exactly one coefficient is required."
        }

        val a = coefficients[0]

        require(a.isFinite()) {
            "The coefficient must be finite."
        }

        val equation = "y'" +
                MathFormatter.formatSignedTerm(a, "y") +
                " = 0"

        if (a == 0.0) {
            return Solution(
                equationType = equationType,
                equation = equation,
                steps = listOf(
                    "The coefficient a is zero.",
                    "dy/dx = 0",
                    "Integrate both sides.",
                    "y(x) = C"
                ),
                result = "y(x) = C"
            )
        }

        val derivativeTerm = MathFormatter.formatTerm(-a, "y")
        val differentialTerm = MathFormatter.formatTerm(-a, "dx")
        val integratedTerm = MathFormatter.formatTerm(-a, "x")
        val exponentialFactor = MathFormatter.formatExponentialFactor(-a)

        val steps = listOf(
            "Rearrange the differential equation.",
            "dy/dx = $derivativeTerm",
            "For nonzero solutions, separate the variables.",
            "dy/y = $differentialTerm",
            "Integrate both sides.",
            "ln|y| = $integratedTerm + C1",
            "Exponentiate and absorb constants.",
            "Include the zero solution by allowing C = 0."
        )

        val result = "y(x) = C$exponentialFactor"

        return Solution(
            equationType = equationType,
            equation = equation,
            steps = steps,
            result = result
        )
    }
}
