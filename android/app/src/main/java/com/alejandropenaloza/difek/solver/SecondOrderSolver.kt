package com.alejandropenaloza.difek.solver

import com.alejandropenaloza.difek.model.EquationType
import com.alejandropenaloza.difek.model.Solution
import com.alejandropenaloza.difek.util.MathFormatter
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

        val equation = MathFormatter.formatLinearExpression(
            listOf(
                a to "y''",
                b to "y'",
                c to "y"
            )
        ) + " = 0"

        val characteristicEquation =
            MathFormatter.formatLinearExpression(
                listOf(
                    a to "r^2",
                    b to "r",
                    c to ""
                )
            ) + " = 0"

        val discriminant = b * b - 4 * a * c

        require(discriminant.isFinite()) {
            "The discriminant exceeds the supported numerical range."
        }

        val steps = mutableListOf(
            "Assume a solution of the form y = e^(rx).",
            "Obtain the characteristic equation.",
            characteristicEquation,
            "Calculate the discriminant.",
            "D = b^2 - 4ac",
            "D = ${MathFormatter.formatNumber(discriminant)}"
        )

        val result = when {
            discriminant > 0.0 -> {
                val r1 = (-b + sqrt(discriminant)) / (2 * a)
                val r2 = (-b - sqrt(discriminant)) / (2 * a)

                require(r1.isFinite() && r2.isFinite()) {
                    "The roots exceed the supported numerical range."
                }

                steps.add("D > 0: two distinct real roots.")
                steps.add("r1 = ${MathFormatter.formatNumber(r1)}")
                steps.add("r2 = ${MathFormatter.formatNumber(r2)}")

                val factor1 =
                    MathFormatter.formatExponentialFactor(r1)

                val factor2 =
                    MathFormatter.formatExponentialFactor(r2)

                "y(x) = C1${factor1} + C2${factor2}"
            }

            discriminant == 0.0 -> {
                val r = -b / (2 * a)

                require(r.isFinite()) {
                    "The root exceeds the supported numerical range."
                }

                steps.add("D = 0: one repeated real root.")
                steps.add("r = ${MathFormatter.formatNumber(r)}")

                val factor =
                    MathFormatter.formatExponentialFactor(r)

                if (r == 0.0) {
                    "y(x) = C1 + C2x"
                } else {
                    "y(x) = (C1 + C2x)$factor"
                }
            }

            else -> {
                val alpha = -b / (2 * a)
                val beta = sqrt(-discriminant) / (2 * abs(a))

                require(alpha.isFinite() && beta.isFinite()) {
                    "The roots exceed the supported numerical range."
                }

                steps.add("D < 0: two complex conjugate roots.")
                steps.add("alpha = ${MathFormatter.formatNumber(alpha)}")
                steps.add("beta = ${MathFormatter.formatNumber(beta)}")

                val imaginaryTerm =
                    MathFormatter.formatTerm(beta, "i")

                if (alpha == 0.0) {
                    steps.add("r = +/- $imaginaryTerm")
                } else {
                    val realTerm = MathFormatter.formatNumber(alpha)
                    steps.add("r = $realTerm +/- $imaginaryTerm")
                }

                val argument = MathFormatter.formatTerm(beta, "x")

                val factor =
                    MathFormatter.formatExponentialFactor(alpha)

                val trigonometricExpression =
                    "C1cos($argument) + C2sin($argument)"

                if (alpha == 0.0) {
                    "y(x) = $trigonometricExpression"
                } else {
                    "y(x) = $factor($trigonometricExpression)"
                }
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
