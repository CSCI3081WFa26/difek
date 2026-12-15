package com.alejandropenaloza.difek.ui

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.Visibility
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.alejandropenaloza.difek.MainActivity
import com.alejandropenaloza.difek.R
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumented tests for coefficient inputs, solution presentation,
 * validation, reset behavior, and solver navigation.
 */
@RunWith(AndroidJUnit4::class)
class SolverActivityTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    /**
     * Opens a solver through its corresponding home screen card.
     */
    private fun openSolver(cardId: Int) {
        onView(withId(cardId))
            .perform(scrollTo(), click())
    }

    /**
     * Enters a coefficient and closes the software keyboard.
     */
    private fun enterCoefficient(inputId: Int, value: String) {
        onView(withId(inputId))
            .perform(
                scrollTo(),
                replaceText(value),
                closeSoftKeyboard()
            )
    }

    /**
     * Submits the currently entered coefficients.
     */
    private fun solveEquation() {
        onView(withId(R.id.buttonSolve))
            .perform(scrollTo(), click())
    }

    /**
     * Verifies the visibility of a coefficient input layout.
     */
    private fun assertCoefficientVisibility(
        layoutId: Int,
        visibility: Visibility
    ) {
        onView(withId(layoutId))
            .check(matches(withEffectiveVisibility(visibility)))
    }

    /**
     * Verifies that a solution has been generated and presented.
     */
    private fun assertSolutionPresented(expectedResult: String) {
        onView(withId(R.id.solutionWebView))
            .check(matches(withEffectiveVisibility(Visibility.VISIBLE)))

        onView(withId(R.id.solutionResult))
            .check(matches(withText(expectedResult)))

        onView(withId(R.id.solverError))
            .check(matches(withEffectiveVisibility(Visibility.GONE)))
    }

    @Test
    fun firstOrderSolverDisplaysOnlyCoefficientA() {
        openSolver(R.id.cardFirstOrder)

        assertCoefficientVisibility(
            R.id.inputLayoutA,
            Visibility.VISIBLE
        )

        assertCoefficientVisibility(
            R.id.inputLayoutB,
            Visibility.GONE
        )

        assertCoefficientVisibility(
            R.id.inputLayoutC,
            Visibility.GONE
        )
    }

    @Test
    fun secondOrderSolverDisplaysAllCoefficients() {
        openSolver(R.id.cardSecondOrder)

        assertCoefficientVisibility(
            R.id.inputLayoutA,
            Visibility.VISIBLE
        )

        assertCoefficientVisibility(
            R.id.inputLayoutB,
            Visibility.VISIBLE
        )

        assertCoefficientVisibility(
            R.id.inputLayoutC,
            Visibility.VISIBLE
        )
    }

    @Test
    fun transportSolverDisplaysOnlyCoefficientC() {
        openSolver(R.id.cardTransport)

        assertCoefficientVisibility(
            R.id.inputLayoutA,
            Visibility.GONE
        )

        assertCoefficientVisibility(
            R.id.inputLayoutB,
            Visibility.GONE
        )

        assertCoefficientVisibility(
            R.id.inputLayoutC,
            Visibility.VISIBLE
        )
    }

    @Test
    fun firstOrderSolverPresentsSolution() {
        openSolver(R.id.cardFirstOrder)

        enterCoefficient(R.id.inputA, "2")

        solveEquation()

        assertSolutionPresented("y(x) = Ce^(-2x)")
    }

    @Test
    fun secondOrderSolverPresentsSolution() {
        openSolver(R.id.cardSecondOrder)

        enterCoefficient(R.id.inputA, "1")
        enterCoefficient(R.id.inputB, "-3")
        enterCoefficient(R.id.inputC, "2")

        solveEquation()

        assertSolutionPresented(
            "y(x) = C1e^(2x) + C2e^(x)"
        )
    }

    @Test
    fun transportSolverPresentsSolution() {
        openSolver(R.id.cardTransport)

        enterCoefficient(R.id.inputC, "3")

        solveEquation()

        assertSolutionPresented("u(t,x) = f(x - 3t)")
    }

    @Test
    fun emptyCoefficientDisplaysValidationError() {
        openSolver(R.id.cardFirstOrder)

        solveEquation()

        onView(withId(R.id.solverError))
            .perform(scrollTo())
            .check(matches(isDisplayed()))
            .check(matches(withText(R.string.invalid_coefficients)))

        onView(withId(R.id.solutionWebView))
            .check(matches(withEffectiveVisibility(Visibility.GONE)))
    }

    @Test
    fun zeroLeadingCoefficientDisplaysValidationError() {
        openSolver(R.id.cardSecondOrder)

        enterCoefficient(R.id.inputA, "0")
        enterCoefficient(R.id.inputB, "1")
        enterCoefficient(R.id.inputC, "2")

        solveEquation()

        onView(withId(R.id.solverError))
            .perform(scrollTo())
            .check(matches(isDisplayed()))
            .check(matches(withText(R.string.invalid_coefficients)))

        onView(withId(R.id.solutionWebView))
            .check(matches(withEffectiveVisibility(Visibility.GONE)))
    }

    @Test
    fun resetClearsInputsAndSolution() {
        openSolver(R.id.cardFirstOrder)

        enterCoefficient(R.id.inputA, "2")

        solveEquation()

        assertSolutionPresented("y(x) = Ce^(-2x)")

        onView(withId(R.id.buttonReset))
            .perform(scrollTo(), click())

        onView(withId(R.id.inputA))
            .check(matches(withText("")))

        onView(withId(R.id.solutionWebView))
            .check(matches(withEffectiveVisibility(Visibility.GONE)))

        onView(withId(R.id.solutionSteps))
            .check(matches(withText(R.string.solution_placeholder)))

        onView(withId(R.id.solutionResult))
            .check(matches(withText("")))

        onView(withId(R.id.solverError))
            .check(matches(withEffectiveVisibility(Visibility.GONE)))
    }

    @Test
    fun backButtonReturnsToHomeScreen() {
        openSolver(R.id.cardFirstOrder)

        onView(withId(R.id.buttonBack))
            .perform(scrollTo(), click())

        onView(withId(R.id.cardFirstOrder))
            .perform(scrollTo())
            .check(matches(isDisplayed()))
    }
}
