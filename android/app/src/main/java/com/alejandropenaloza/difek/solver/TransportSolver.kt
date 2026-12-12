package com.alejandropenaloza.difek.solver

import com.alejandropenaloza.difek.model.EquationType
import com.alejandropenaloza.difek.model.Solution

/**
 * Solves first-order linear transport equations with constant
 * propagation speed using the method of characteristics.
 */
class TransportSolver : EquationSolver {

    override val equationType = EquationType.TRANSPORT_PDE

    /**
     * Solves u_t + cu_x = 0.
     *
     * @param coefficients A list containing the propagation speed c.
     * @return The general solution and intermediate steps.
     */
    override fun solve(coefficients: List<Double>): Solution {
        require(coefficients.size == 1) {
            "Exactly one coefficient is required."
        }

        val c = coefficients[0]

        require(c.isFinite()) {
            "The coefficient must be finite."
        }

        val equation = "u_t + ($c)u_x = 0"

        val steps = listOf(
            "Apply the method of characteristics.",
            "dx/dt = $c",
            "du/dt = u_t + ($c)u_x = 0",
            "Integrate the characteristic equation.",
            "x = ($c)t + x0",
            "Solve for the initial characteristic position.",
            "x0 = x - ($c)t",
            "The solution remains constant along characteristics.",
            "Construct the general solution."
        )

        val result = when {
            c > 0.0 -> "u(t,x) = f(x - ${c}t)"
            c < 0.0 -> "u(t,x) = f(x + ${-c}t)"
            else -> "u(t,x) = f(x)"
        }

        return Solution(
            equationType = equationType,
            equation = equation,
            steps = steps,
            result = result
        )
    }
}
