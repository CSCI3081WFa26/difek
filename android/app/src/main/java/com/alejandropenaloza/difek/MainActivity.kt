package com.alejandropenaloza.difek

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.os.SystemClock
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import android.content.Intent
import com.alejandropenaloza.difek.model.EquationType
import com.alejandropenaloza.difek.ui.SolverActivity
import com.google.android.material.card.MaterialCardView

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val startupTime = SystemClock.elapsedRealtime()
        val splashScreen = installSplashScreen()

        super.onCreate(savedInstanceState)

        splashScreen.setKeepOnScreenCondition {
            savedInstanceState == null &&
                    SystemClock.elapsedRealtime() - startupTime < SPLASH_DURATION_MS
        }

        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        configureEquationCards()
    }

    companion object {
        // Extended duration for demonstration purposes.
        private const val SPLASH_DURATION_MS = 4000L
    }

    /**
     * Registers click listeners for the supported equation cards.
     */
    private fun configureEquationCards() {
        findViewById<MaterialCardView>(R.id.cardFirstOrder)
            .setOnClickListener {
                openSolver(EquationType.FIRST_ORDER_ODE)
            }

        findViewById<MaterialCardView>(R.id.cardSecondOrder)
            .setOnClickListener {
                openSolver(EquationType.SECOND_ORDER_ODE)
            }

        findViewById<MaterialCardView>(R.id.cardTransport)
            .setOnClickListener {
                openSolver(EquationType.TRANSPORT_PDE)
            }
    }

    /**
     * Opens the reusable solver activity for the selected equation.
     */
    private fun openSolver(equationType: EquationType) {
        val intent = Intent(this, SolverActivity::class.java)

        intent.putExtra(
            SolverActivity.EXTRA_EQUATION_TYPE,
            equationType.name
        )

        startActivity(intent)
    }
}