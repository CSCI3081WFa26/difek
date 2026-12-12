package com.alejandropenaloza.difek.solver

import com.alejandropenaloza.difek.model.EquationType
import com.alejandropenaloza.difek.model.Solution

/**
 * Defines the common contract for differential equation solvers.
 */
interface EquationSolver {

    /**
     * The type of differential equation supported by this solver.
     */
    val equationType: EquationType

    /**
     * Solves a differential equation using the supplied coefficients.
     *
     * @param coefficients The coefficients of the differential equation.
     * @return The analytical solution and intermediate solution steps.
     * @throws IllegalArgumentException If the coefficients are invalid.
     */
    fun solve(coefficients: List<Double>): Solution
}
