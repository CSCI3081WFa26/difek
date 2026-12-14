package com.alejandropenaloza.difek.solver

import com.alejandropenaloza.difek.model.EquationType
import com.alejandropenaloza.difek.model.Solution
import com.alejandropenaloza.difek.util.MathFormatter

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

        val differentialExpression =
            "u_t" + MathFormatter.formatSignedTerm(c, "u_x")

        val equation = "$differentialExpression = 0"

        val characteristicPosition =
            "x0" + MathFormatter.formatSignedTerm(c, "t")

        val initialPosition =
            "x" + MathFormatter.formatSignedTerm(-c, "t")

        val steps = listOf(
            "Apply the method of characteristics.",
            "dx/dt = ${MathFormatter.formatNumber(c)}",
            "du/dt = $differentialExpression = 0",
            "Integrate the characteristic equation.",
            "x = $characteristicPosition",
            "Solve for the initial characteristic position.",
            "x0 = $initialPosition",
            "The solution remains constant along characteristics.",
            "Construct the general solution."
        )

        val result = "u(t,x) = f($initialPosition)"

        return Solution(
            equationType = equationType,
            equation = equation,
            steps = steps,
            result = result
        )
    }
}
