package com.alejandropenaloza.difek.solver

import com.alejandropenaloza.difek.model.EquationType
import com.alejandropenaloza.difek.model.Solution

/**
 * Solves first-order homogeneous linear differential equations
 * with constant coefficients using separation of variables.
 */
class FirstOrderSolver : EquationSolver {

    override val equationType = EquationType.FIRST_ORDER_ODE

    /**
     * Solves y' + ay = 0.
     *
     * @param coefficients A list containing the coefficient a.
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

        val equation = "y' + ($a)y = 0"

        val steps = listOf(
            "Rearrange the differential equation.",
            "dy/dx = (${-a})y",
            "For nonzero solutions, separate the variables.",
            "dy/y = (${-a}) dx",
            "Integrate both sides.",
            "ln|y| = (${-a})x + C1",
            "Exponentiate and absorb constants.",
            "Include the zero solution by allowing C = 0."
        )

        val result = if (a == 0.0) {
            "y(x) = C"
        } else {
            "y(x) = Ce^((${-a})x)"
        }

        return Solution(
            equationType = equationType,
            equation = equation,
            steps = steps,
            result = result
        )
    }
}
