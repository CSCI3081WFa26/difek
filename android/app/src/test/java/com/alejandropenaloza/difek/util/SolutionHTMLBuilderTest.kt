package com.alejandropenaloza.difek.util

import com.alejandropenaloza.difek.model.EquationType
import com.alejandropenaloza.difek.model.Solution
import com.alejandropenaloza.difek.solver.FirstOrderSolver
import com.alejandropenaloza.difek.solver.SecondOrderSolver
import com.alejandropenaloza.difek.solver.TransportSolver
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tests HTML document construction and mathematical
 * solution presentation.
 */
class SolutionHTMLBuilderTest {

    private val solution = FirstOrderSolver().solve(
        listOf(2.0)
    )

    @Test
    fun buildsCompleteHTMLDocument() {
        val html = SolutionHTMLBuilder.build(solution)

        assertTrue(html.contains("<!DOCTYPE html>"))
        assertTrue(html.contains("<html"))
        assertTrue(html.contains("<head>"))
        assertTrue(html.contains("<body>"))
        assertTrue(html.contains("</html>"))
    }

    @Test
    fun referencesLocalKatexStylesheet() {
        val html = SolutionHTMLBuilder.build(solution)

        assertTrue(
            html.contains("href=\"katex/katex.min.css\"")
        )
    }

    @Test
    fun referencesLocalKatexScript() {
        val html = SolutionHTMLBuilder.build(solution)

        assertTrue(
            html.contains("src=\"katex/katex.min.js\"")
        )
    }

    @Test
    fun doesNotReferenceExternalResources() {
        val html = SolutionHTMLBuilder.build(solution)

        assertFalse(html.contains("https://"))
        assertFalse(html.contains("http://"))
    }

    @Test
    fun includesDifferentialEquation() {
        val html = SolutionHTMLBuilder.build(solution)

        assertTrue(html.contains("y&#39; + 2y = 0"))
    }

    @Test
    fun includesExplanatorySteps() {
        val html = SolutionHTMLBuilder.build(solution)

        assertTrue(
            html.contains(
                """<p class="step-text">Integrate both sides.</p>"""
            )
        )
    }

    @Test
    fun convertsMathematicalStepsToLatex() {
        val html = SolutionHTMLBuilder.build(solution)

        assertTrue(
            html.contains(
                """<div class="math">\frac{dy}{dx} = -2y</div>"""
            )
        )
    }

    @Test
    fun includesGeneralSolution() {
        val html = SolutionHTMLBuilder.build(solution)

        assertTrue(html.contains("General solution"))
        assertTrue(html.contains("y(x) = Ce^{-2x}"))
    }

    @Test
    fun rendersSecondOrderSolution() {
        val secondOrderSolution = SecondOrderSolver().solve(
            listOf(1.0, 2.0, 5.0)
        )

        val html = SolutionHTMLBuilder.build(secondOrderSolution)

        assertTrue(
            html.contains(
                """y(x) = e^{-x}(C_{1}\cos(2x) + C_{2}\sin(2x))"""
            )
        )
    }

    @Test
    fun rendersTransportSolution() {
        val transportSolution = TransportSolver().solve(
            listOf(3.0)
        )

        val html = SolutionHTMLBuilder.build(transportSolution)

        assertTrue(html.contains("u(t,x) = f(x - 3t)"))
        assertTrue(html.contains("x_{0} = x - 3t"))
    }

    @Test
    fun escapesHTMLMarkupInExplanatoryText() {
        val customSolution = Solution(
            equationType = EquationType.FIRST_ORDER_ODE,
            equation = "y' = 0",
            steps = listOf("<script>alert('test')</script>"),
            result = "y(x) = C"
        )

        val html = SolutionHTMLBuilder.build(customSolution)

        assertTrue(
            html.contains(
                "&lt;script&gt;alert(&#39;test&#39;)&lt;/script&gt;"
            )
        )

        assertFalse(
            html.contains("<script>alert('test')</script>")
        )
    }

    @Test
    fun escapesComparisonOperators() {
        val secondOrderSolution = SecondOrderSolver().solve(
            listOf(1.0, 0.0, 1.0)
        )

        val html = SolutionHTMLBuilder.build(secondOrderSolution)

        assertTrue(html.contains("D &lt; 0"))
    }

    @Test
    fun disablesTrustedKatexCommands() {
        val html = SolutionHTMLBuilder.build(solution)

        assertTrue(html.contains("trust: false"))
    }

    @Test
    fun includesRenderingFallback() {
        val html = SolutionHTMLBuilder.build(solution)

        assertTrue(html.contains("catch (error)"))
        assertTrue(html.contains("element.textContent = latex"))
    }

    @Test
    fun handlesSolutionWithoutIntermediateSteps() {
        val customSolution = Solution(
            equationType = EquationType.FIRST_ORDER_ODE,
            equation = "y' = 0",
            steps = emptyList(),
            result = "y(x) = C"
        )

        val html = SolutionHTMLBuilder.build(customSolution)

        assertTrue(html.contains("y(x) = C"))
        assertTrue(html.contains("</html>"))
    }
}
