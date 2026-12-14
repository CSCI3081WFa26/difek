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

/**
 * Reusable activity for displaying supported differential equations
 * and collecting their coefficients.
 */
class SolverActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_EQUATION_TYPE = "equation_type"
    }

    private lateinit var equationType: EquationType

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

        configureEquation()

        findViewById<ImageButton>(R.id.buttonBack)
            .setOnClickListener {
                finish()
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
}
