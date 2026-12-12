package com.alejandropenaloza.difek.solver

import com.alejandropenaloza.difek.model.EquationType
import com.alejandropenaloza.difek.model.Solution
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Solves second-order homogeneous linear differential equations
 * with constant coefficients using the characteristic equation.
 */
class SecondOrderSolver : EquationSolver {

    override val equationType = EquationType.SECOND_ORDER_ODE

    /**
     * Solves ay'' + by' + cy = 0.
     *
     * @param coefficients A list containing a, b and c, respectively.
     * @return The general solution and intermediate steps.
     */
    override fun solve(coefficients: List<Double>): Solution {
        require(coefficients.size == 3) {
            "Exactly three coefficients are required."
        }

        require(coefficients.all { it.isFinite() }) {
            "All coefficients must be finite."
        }

        val (a, b, c) = coefficients

        require(a != 0.0) {
            "The leading coefficient must be nonzero."
        }

        val equation = "($a)y'' + ($b)y' + ($c)y = 0"

        val discriminant = b * b - 4 * a * c

        require(discriminant.isFinite()) {
            "The discriminant exceeds the supported numerical range."
        }

        val steps = mutableListOf(
            "Assume a solution of the form y = e^(rx).",
            "Obtain the characteristic equation.",
            "($a)r^2 + ($b)r + ($c) = 0",
            "Calculate the discriminant.",
            "D = b^2 - 4ac",
            "D = $discriminant"
        )

        val result = when {
            discriminant > 0.0 -> {
                val r1 = (-b + sqrt(discriminant)) / (2 * a)
                val r2 = (-b - sqrt(discriminant)) / (2 * a)

                require(r1.isFinite() && r2.isFinite()) {
                    "The roots exceed the supported numerical range."
                }

                steps.add("D > 0: two distinct real roots.")
                steps.add("r1 = $r1")
                steps.add("r2 = $r2")

                "y(x) = C1e^(($r1)x) + C2e^(($r2)x)"
            }

            discriminant == 0.0 -> {
                val r = -b / (2 * a)

                require(r.isFinite()) {
                    "The root exceeds the supported numerical range."
                }

                steps.add("D = 0: one repeated real root.")
                steps.add("r = $r")

                "y(x) = (C1 + C2x)e^(($r)x)"
            }

            else -> {
                val alpha = -b / (2 * a)
                val beta = sqrt(-discriminant) / (2 * abs(a))

                require(alpha.isFinite() && beta.isFinite()) {
                    "The roots exceed the supported numerical range."
                }

                steps.add("D < 0: two complex conjugate roots.")
                steps.add("alpha = $alpha")
                steps.add("beta = $beta")
                steps.add("r = $alpha +/- ${beta}i")

                "y(x) = e^(($alpha)x)" +
                        "(C1cos(($beta)x) + C2sin(($beta)x))"
            }
        }

        steps.add("Construct the general solution.")

        return Solution(
            equationType = equationType,
            equation = equation,
            steps = steps.toList(),
            result = result
        )
    }
}
