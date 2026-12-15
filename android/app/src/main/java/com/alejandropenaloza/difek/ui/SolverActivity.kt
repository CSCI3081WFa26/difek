package com.alejandropenaloza.difek.ui

import android.annotation.SuppressLint
import android.graphics.Color
import android.graphics.Rect
import android.os.Bundle
import android.view.inputmethod.InputMethodManager
import android.view.View
import android.widget.ImageButton
import android.widget.ScrollView
import android.widget.TextView
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.alejandropenaloza.difek.R
import com.alejandropenaloza.difek.model.EquationType
import com.google.android.material.textfield.TextInputLayout
import com.alejandropenaloza.difek.model.Solution
import com.alejandropenaloza.difek.solver.EquationSolver
import com.alejandropenaloza.difek.solver.FirstOrderSolver
import com.alejandropenaloza.difek.solver.SecondOrderSolver
import com.alejandropenaloza.difek.util.InputValidator
import com.alejandropenaloza.difek.util.SolutionHTMLBuilder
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

        configureSolutionWebView()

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
     * Reads and validates a coefficient using
     * the independent input validator.
     */
    private fun readCoefficient(
        inputId: Int,
        layoutId: Int
    ): Double? {
        val input = findViewById<TextInputEditText>(inputId)
        val layout = findViewById<TextInputLayout>(layoutId)

        val value = InputValidator.parseCoefficient(
            input.text?.toString()
        )

        layout.error = if (value == null) {
            getString(R.string.invalid_coefficient)
        } else {
            null
        }

        return value
    }

    /**
     * Validates and collects all coefficients required
     * by the selected mathematical solver.
     */
    private fun collectCoefficients(): List<Double>? {
        return when (equationType) {

            EquationType.FIRST_ORDER_ODE -> {
                val a = readCoefficient(
                    R.id.inputA,
                    R.id.inputLayoutA
                )

                if (a == null) {
                    null
                } else {
                    listOf(a)
                }
            }

            EquationType.SECOND_ORDER_ODE -> {
                val a = readCoefficient(
                    R.id.inputA,
                    R.id.inputLayoutA
                )

                val b = readCoefficient(
                    R.id.inputB,
                    R.id.inputLayoutB
                )

                val c = readCoefficient(
                    R.id.inputC,
                    R.id.inputLayoutC
                )

                val validLeadingCoefficient =
                    a != null &&
                            InputValidator.isValidLeadingCoefficient(a)

                if (a != null && !validLeadingCoefficient) {
                    findViewById<TextInputLayout>(
                        R.id.inputLayoutA
                    ).error = getString(
                        R.string.invalid_leading_coefficient
                    )
                }

                if (
                    a == null ||
                    b == null ||
                    c == null ||
                    !validLeadingCoefficient
                ) {
                    null
                } else {
                    listOf(a, b, c)
                }
            }

            EquationType.TRANSPORT_PDE -> {
                val c = readCoefficient(
                    R.id.inputC,
                    R.id.inputLayoutC
                )

                if (c == null) {
                    null
                } else {
                    listOf(c)
                }
            }
        }
    }

    /**
     * Validates the inputs, executes the mathematical
     * solver, and presents the generated solution.
     */
    private fun solveEquation() {
        clearSolution()
        clearSolverError()

        val coefficients = collectCoefficients()

        if (coefficients == null) {
            showSolverError(
                getString(R.string.invalid_coefficients)
            )
            return
        }

        try {
            val solution = solver.solve(coefficients)

            hideKeyboard()
            displaySolution(solution)

        } catch (exception: IllegalArgumentException) {
            val message = exception.message
                ?: getString(R.string.invalid_equation)

            showSolverError(
                getString(R.string.solver_error, message)
            )
        }
    }

    /**
     * Displays a mathematical solution using locally rendered
     * HTML and LaTeX.
     */
    private fun displaySolution(solution: Solution) {
        val webView = findViewById<WebView>(R.id.solutionWebView)

        val solutionSteps =
            findViewById<TextView>(R.id.solutionSteps)

        val solutionResult =
            findViewById<TextView>(R.id.solutionResult)

        val resultContainer =
            findViewById<View>(R.id.resultContainer)

        // Retain the plain-text representation.
        solutionSteps.text = solution.steps.joinToString("\n\n")
        solutionResult.text = solution.result

        // Hide the plain-text presentation.
        solutionSteps.visibility = View.GONE
        resultContainer.visibility = View.GONE

        // Construct and display the typeset solution.
        val html = SolutionHTMLBuilder.build(solution)

        webView.visibility = View.VISIBLE

        webView.loadDataWithBaseURL(
            "file:///android_asset/",
            html,
            "text/html",
            "UTF-8",
            null
        )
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

        val webView = findViewById<WebView>(R.id.solutionWebView)

        webView.stopLoading()
        webView.loadUrl("about:blank")
        webView.visibility = View.GONE

        findViewById<TextView>(R.id.solutionSteps).visibility =
            View.VISIBLE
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
        clearSolverError()
        hideKeyboard()

        findViewById<ScrollView>(
            R.id.solverRoot
        ).smoothScrollTo(0, 0)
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

    /**
     * Displays a persistent solver error message.
     */
    private fun showSolverError(message: String) {
        val errorView = findViewById<TextView>(R.id.solverError)

        errorView.text = message
        errorView.visibility = View.VISIBLE
    }

    /**
     * Removes the current solver error message.
     */
    private fun clearSolverError() {
        val errorView = findViewById<TextView>(R.id.solverError)

        errorView.text = ""
        errorView.visibility = View.GONE
    }

    /**
     * Dismisses the software keyboard and clears
     * the currently focused input field.
     */
    private fun hideKeyboard() {
        val focusedView = currentFocus ?: return

        val inputMethodManager =
            getSystemService(InputMethodManager::class.java)

        inputMethodManager?.hideSoftInputFromWindow(
            focusedView.windowToken,
            0
        )

        focusedView.clearFocus()
    }

    /**
     * Scrolls the interface to the generated solution.
     */
    private fun scrollToSolution() {
        val scrollView = findViewById<ScrollView>(
            R.id.solverRoot
        )

        val solutionCard = findViewById<View>(
            R.id.solutionCard
        )

        scrollView.post {
            val rectangle = Rect()

            solutionCard.getDrawingRect(rectangle)

            scrollView.offsetDescendantRectToMyCoords(
                solutionCard,
                rectangle
            )

            scrollView.smoothScrollTo(0, rectangle.top)
        }
    }

    /**
     * Configures the WebView for offline mathematical rendering.
     *
     * JavaScript is enabled exclusively for the locally bundled
     * KaTeX rendering library.
     */
    @SuppressLint("SetJavaScriptEnabled")
    private fun configureSolutionWebView() {
        val webView = findViewById<WebView>(R.id.solutionWebView)

        webView.setBackgroundColor(Color.TRANSPARENT)

        webView.settings.apply {
            javaScriptEnabled = true
            allowFileAccess = false
            allowContentAccess = false
            blockNetworkLoads = true
            domStorageEnabled = false
            setSupportZoom(false)
            builtInZoomControls = false
            displayZoomControls = false
        }

        webView.webViewClient = object : WebViewClient() {

            override fun shouldOverrideUrlLoading(
                view: WebView,
                request: WebResourceRequest
            ): Boolean {
                return true
            }

            override fun onPageFinished(
                view: WebView,
                url: String?
            ) {
                super.onPageFinished(view, url)

                if (
                    view.visibility == View.VISIBLE &&
                    url != "about:blank"
                ) {
                    scrollToSolution()
                }
            }
        }

        webView.isVerticalScrollBarEnabled = false
        webView.isHorizontalScrollBarEnabled = false
    }

    override fun onDestroy() {
        val webView = findViewById<WebView>(R.id.solutionWebView)

        webView.stopLoading()

        (webView.parent as? android.view.ViewGroup)
            ?.removeView(webView)

        webView.destroy()

        super.onDestroy()
    }
}
