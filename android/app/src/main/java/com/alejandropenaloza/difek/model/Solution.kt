package com.alejandropenaloza.difek.model

/**
 * Represents the analytical solution of a differential equation.
 *
 * @property equationType The type of differential equation.
 * @property equation The original differential equation.
 * @property steps The intermediate mathematical solution steps.
 * @property result The final analytical solution.
 */
data class Solution(
    val equationType: EquationType,
    val equation: String,
    val steps: List<String>,
    val result: String
)
