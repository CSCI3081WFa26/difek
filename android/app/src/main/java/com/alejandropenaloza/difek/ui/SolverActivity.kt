package com.alejandropenaloza.difek.ui

import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.alejandropenaloza.difek.R
import com.alejandropenaloza.difek.model.EquationType
import com.google.android.material.textfield.TextInputLayout
import android.widget.Toast
import com.alejandropenaloza.difek.model.Solution
import com.alejandropenaloza.difek.solver.EquationSolver
import com.alejandropenaloza.difek.solver.FirstOrderSolver
import com.alejandropenaloza.difek.solver.SecondOrderSolver
import com.alejandropenaloza.difek.solver.TransportSolver
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

/**
 * Reusable activity for displaying supported differential equations
 * and collecting their coefficients.
 */
class SolverActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_EQUATION_TYPE = "equation_type"
    }

    private lateinit var equationType: EquationType
    private lateinit var solver: EquationSolver

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_solver)

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.solverRoot)
        ) { view, insets ->

            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            view.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }

        val selectedType = intent.getStringExtra(EXTRA_EQUATION_TYPE)

        val resolvedType = EquationType.entries.find {
            it.name == selectedType
        }

        if (resolvedType == null) {
            finish()
            return
        }

        equationType = resolvedType
        solver = createSolver()

        configureEquation()
        configureActions()

        findViewById<ImageButton>(R.id.buttonBack)
            .setOnClickListener {
                finish()
            }
    }

    /**
     * Creates the mathematical solver associated with
     * the selected equation type.
     */
    private fun createSolver(): EquationSolver {
        return when (equationType) {
            EquationType.FIRST_ORDER_ODE -> FirstOrderSolver()
            EquationType.SECOND_ORDER_ODE -> SecondOrderSolver()
            EquationType.TRANSPORT_PDE -> TransportSolver()
        }
    }

    /**
     * Configures the interface according to the selected equation.
     */
    private fun configureEquation() {
        val title = findViewById<TextView>(R.id.solverTitle)
        val method = findViewById<TextView>(R.id.solverMethod)
        val equation = findViewById<TextView>(R.id.solverEquation)

        val inputA = findViewById<TextInputLayout>(R.id.inputLayoutA)
        val inputB = findViewById<TextInputLayout>(R.id.inputLayoutB)
        val inputC = findViewById<TextInputLayout>(R.id.inputLayoutC)

        when (equationType) {

            EquationType.FIRST_ORDER_ODE -> {
                title.setText(R.string.first_order_title)
                method.setText(R.string.first_order_method)
                equation.setText(R.string.first_order_equation)

                inputA.visibility = View.VISIBLE
                inputB.visibility = View.GONE
                inputC.visibility = View.GONE
            }

            EquationType.SECOND_ORDER_ODE -> {
                title.setText(R.string.second_order_title)
                method.setText(R.string.second_order_method)
                equation.setText(R.string.second_order_equation)

                inputA.visibility = View.VISIBLE
                inputB.visibility = View.VISIBLE
                inputC.visibility = View.VISIBLE
            }

            EquationType.TRANSPORT_PDE -> {
                title.setText(R.string.transport_title)
                method.setText(R.string.transport_method)
                equation.setText(R.string.transport_equation)

                inputA.visibility = View.GONE
                inputB.visibility = View.GONE
                inputC.visibility = View.VISIBLE
            }
        }
    }

    /**
     * Reads a numerical coefficient from an input field.
     */
    private fun readCoefficient(
        inputId: Int,
        layoutId: Int
    ): Double? {
        val input = findViewById<TextInputEditText>(inputId)
        val layout = findViewById<TextInputLayout>(layoutId)

        val value = input.text
            ?.toString()
            ?.trim()
            ?.toDoubleOrNull()

        if (value == null || !value.isFinite()) {
            layout.error = getString(R.string.invalid_coefficient)
            return null
        }

        layout.error = null

        return value
    }

    /**
     * Collects coefficients in the order required by
     * the selected mathematical solver.
     */
    private fun collectCoefficients(): List<Double>? {
        return when (equationType) {

            EquationType.FIRST_ORDER_ODE -> {
                val a = readCoefficient(
                    R.id.inputA,
                    R.id.inputLayoutA
                ) ?: return null

                listOf(a)
            }

            EquationType.SECOND_ORDER_ODE -> {
                val a = readCoefficient(
                    R.id.inputA,
                    R.id.inputLayoutA
                ) ?: return null

                val b = readCoefficient(
                    R.id.inputB,
                    R.id.inputLayoutB
                ) ?: return null

                val c = readCoefficient(
                    R.id.inputC,
                    R.id.inputLayoutC
                ) ?: return null

                listOf(a, b, c)
            }

            EquationType.TRANSPORT_PDE -> {
                val c = readCoefficient(
                    R.id.inputC,
                    R.id.inputLayoutC
                ) ?: return null

                listOf(c)
            }
        }
    }

    /**
     * Executes the selected mathematical solver using
     * the coefficients supplied by the user.
     */
    private fun solveEquation() {
        clearSolution()

        val coefficients = collectCoefficients() ?: return

        try {
            val solution = solver.solve(coefficients)

            displaySolution(solution)

        } catch (exception: IllegalArgumentException) {
            val message = exception.message
                ?: getString(R.string.invalid_equation)

            Toast.makeText(
                this,
                getString(R.string.solver_error, message),
                Toast.LENGTH_LONG
            ).show()
        }
    }

    /**
     * Displays the mathematical procedure and final solution.
     */
    private fun displaySolution(solution: Solution) {
        findViewById<TextView>(R.id.solutionSteps).text =
            solution.steps.joinToString(separator = "\n\n")

        findViewById<TextView>(R.id.solutionResult).text =
            solution.result

        findViewById<View>(R.id.resultContainer).visibility =
            View.VISIBLE
    }

    /**
     * Restores the solution panel to its initial state.
     */
    private fun clearSolution() {
        findViewById<TextView>(R.id.solutionSteps)
            .setText(R.string.solution_placeholder)

        findViewById<TextView>(R.id.solutionResult).text = ""

        findViewById<View>(R.id.resultContainer).visibility =
            View.GONE
    }

    /**
     * Clears coefficient inputs, validation errors,
     * and the displayed solution.
     */
    private fun resetEquation() {
        val inputIds = listOf(
            R.id.inputA,
            R.id.inputB,
            R.id.inputC
        )

        val layoutIds = listOf(
            R.id.inputLayoutA,
            R.id.inputLayoutB,
            R.id.inputLayoutC
        )

        inputIds.forEach { id ->
            findViewById<TextInputEditText>(id).text?.clear()
        }

        layoutIds.forEach { id ->
            findViewById<TextInputLayout>(id).error = null
        }

        clearSolution()
    }

    /**
     * Registers event listeners for solver actions.
     */
    private fun configureActions() {
        findViewById<MaterialButton>(R.id.buttonSolve)
            .setOnClickListener {
                solveEquation()
            }

        findViewById<MaterialButton>(R.id.buttonReset)
            .setOnClickListener {
                resetEquation()
            }
    }
}
