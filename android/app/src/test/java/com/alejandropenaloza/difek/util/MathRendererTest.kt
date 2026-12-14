package com.alejandropenaloza.difek.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for mathematical expression-to-LaTeX conversion.
 */
class MathRendererTest {

    @Test
    fun convertsOrdinaryDerivative() {
        assertEquals(
            "\\frac{dy}{dx} = -2y",
            MathRenderer.toLatex("dy/dx = -2y")
        )
    }

    @Test
    fun convertsSeparatedDifferential() {
        assertEquals(
            "\\frac{dy}{y} = -2dx",
            MathRenderer.toLatex("dy/y = -2dx")
        )
    }

    @Test
    fun convertsCharacteristicDerivative() {
        assertEquals(
            "\\frac{dx}{dt} = 3",
            MathRenderer.toLatex("dx/dt = 3")
        )
    }

    @Test
    fun convertsTotalDerivative() {
        assertEquals(
            "\\frac{du}{dt} = u_t + 3u_x = 0",
            MathRenderer.toLatex("du/dt = u_t + 3u_x = 0")
        )
    }

    @Test
    fun convertsPositiveExponential() {
        assertEquals(
            "e^{2x}",
            MathRenderer.toLatex("e^(2x)")
        )
    }

    @Test
    fun convertsNegativeExponential() {
        assertEquals(
            "e^{-2x}",
            MathRenderer.toLatex("e^(-2x)")
        )
    }

    @Test
    fun convertsDecimalExponential() {
        assertEquals(
            "e^{-0.6x}",
            MathRenderer.toLatex("e^(-0.6x)")
        )
    }

    @Test
    fun convertsUnitExponential() {
        assertEquals(
            "e^{x}",
            MathRenderer.toLatex("e^(x)")
        )
    }

    @Test
    fun convertsCharacteristicEquation() {
        assertEquals(
            "r^{2} - 3r + 2 = 0",
            MathRenderer.toLatex("r^2 - 3r + 2 = 0")
        )
    }

    @Test
    fun convertsDiscriminant() {
        assertEquals(
            "D = b^{2} - 4ac",
            MathRenderer.toLatex("D = b^2 - 4ac")
        )
    }

    @Test
    fun convertsIndexedConstants() {
        assertEquals(
            "C_{1} + C_{2}x",
            MathRenderer.toLatex("C1 + C2x")
        )
    }

    @Test
    fun convertsIndexedRoots() {
        assertEquals(
            "r_{1} = 2",
            MathRenderer.toLatex("r1 = 2")
        )
    }

    @Test
    fun convertsInitialCharacteristicPosition() {
        assertEquals(
            "x_{0} = x - 3t",
            MathRenderer.toLatex("x0 = x - 3t")
        )
    }

    @Test
    fun convertsGreekLetters() {
        assertEquals(
            "\\alpha = -1, \\beta = 2",
            MathRenderer.toLatex("alpha = -1, beta = 2")
        )
    }

    @Test
    fun convertsPlusMinusSymbol() {
        assertEquals(
            "r = -1 \\pm 2i",
            MathRenderer.toLatex("r = -1 +/- 2i")
        )
    }

    @Test
    fun convertsNaturalLogarithm() {
        assertEquals(
            "\\ln|y| = -2x + C_{1}",
            MathRenderer.toLatex("ln|y| = -2x + C1")
        )
    }

    @Test
    fun convertsTrigonometricFunctions() {
        assertEquals(
            "C_{1}\\cos(x) + C_{2}\\sin(x)",
            MathRenderer.toLatex("C1cos(x) + C2sin(x)")
        )
    }

    @Test
    fun convertsFirstOrderSolution() {
        assertEquals(
            "y(x) = Ce^{-2x}",
            MathRenderer.toLatex("y(x) = Ce^(-2x)")
        )
    }

    @Test
    fun convertsDistinctRootSolution() {
        assertEquals(
            "y(x) = C_{1}e^{2x} + C_{2}e^{x}",
            MathRenderer.toLatex(
                "y(x) = C1e^(2x) + C2e^(x)"
            )
        )
    }

    @Test
    fun convertsRepeatedRootSolution() {
        assertEquals(
            "y(x) = (C_{1} + C_{2}x)e^{x}",
            MathRenderer.toLatex(
                "y(x) = (C1 + C2x)e^(x)"
            )
        )
    }

    @Test
    fun convertsComplexRootSolution() {
        assertEquals(
            "y(x) = e^{-x}(C_{1}\\cos(2x) + C_{2}\\sin(2x))",
            MathRenderer.toLatex(
                "y(x) = e^(-x)(C1cos(2x) + C2sin(2x))"
            )
        )
    }

    @Test
    fun preservesTransportSolution() {
        assertEquals(
            "u(t,x) = f(x - 3t)",
            MathRenderer.toLatex("u(t,x) = f(x - 3t)")
        )
    }

    @Test
    fun preservesZeroCoefficientSolution() {
        assertEquals(
            "y(x) = C",
            MathRenderer.toLatex("y(x) = C")
        )
    }

    @Test
    fun recognizesMathematicalExpression() {
        assertTrue(
            MathRenderer.isMathExpression("dy/dx = -2y")
        )
    }

    @Test
    fun recognizesDiscriminantExpression() {
        assertTrue(
            MathRenderer.isMathExpression("D = b^2 - 4ac")
        )
    }

    @Test
    fun rejectsExplanatorySentence() {
        assertFalse(
            MathRenderer.isMathExpression("Integrate both sides.")
        )
    }

    @Test
    fun rejectsExplanatorySentenceContainingEquation() {
        assertFalse(
            MathRenderer.isMathExpression(
                "Include the zero solution by allowing C = 0."
            )
        )
    }

    @Test
    fun rejectsDiscriminantExplanation() {
        assertFalse(
            MathRenderer.isMathExpression(
                "D = 0: one repeated real root."
            )
        )
    }

    @Test
    fun rejectsEmptyExpression() {
        assertFalse(MathRenderer.isMathExpression(""))
    }

    @Test
    fun rejectsBlankExpression() {
        assertFalse(MathRenderer.isMathExpression("   "))
    }
}
