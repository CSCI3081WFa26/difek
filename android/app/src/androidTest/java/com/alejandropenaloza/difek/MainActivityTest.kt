package com.alejandropenaloza.difek

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumented tests for home screen presentation and navigation.
 */
@RunWith(AndroidJUnit4::class)
class MainActivityTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    @Test
    fun homeScreenDisplaysSupportedEquationTypes() {
        onView(withId(R.id.cardFirstOrder))
            .perform(scrollTo())
            .check(matches(isDisplayed()))

        onView(withId(R.id.cardSecondOrder))
            .perform(scrollTo())
            .check(matches(isDisplayed()))

        onView(withId(R.id.cardTransport))
            .perform(scrollTo())
            .check(matches(isDisplayed()))
    }

    @Test
    fun opensFirstOrderSolver() {
        onView(withId(R.id.cardFirstOrder))
            .perform(scrollTo(), click())

        onView(withId(R.id.solverTitle))
            .check(matches(withText(R.string.first_order_title)))
    }

    @Test
    fun opensSecondOrderSolver() {
        onView(withId(R.id.cardSecondOrder))
            .perform(scrollTo(), click())

        onView(withId(R.id.solverTitle))
            .check(matches(withText(R.string.second_order_title)))
    }

    @Test
    fun opensTransportSolver() {
        onView(withId(R.id.cardTransport))
            .perform(scrollTo(), click())

        onView(withId(R.id.solverTitle))
            .check(matches(withText(R.string.transport_title)))
    }
}
