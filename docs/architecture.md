# Application Architecture


`difek` separates Android presentation, mathematical computation,
numerical validation, and shared data models.

The application uses two activities: `MainActivity` for equation
selection and `SolverActivity` for equation-specific input and
solution presentation.


## UML Diagram

```mermaid
classDiagram
    class AppCompatActivity {
        <<Android Framework>>
    }

    class MainActivity {
        -SPLASH_DURATION_MS: Long
        #onCreate(savedInstanceState: Bundle?)
        -configureEquationCards()
        -openSolver(equationType: EquationType)
    }

    class SolverActivity {
        -equationType: EquationType
        -solver: EquationSolver
        #onCreate(savedInstanceState: Bundle?)
        -createSolver() EquationSolver
        -configureEquation()
        -configureActions()
        -readCoefficient(inputId: Int, layoutId: Int) Double?
        -collectCoefficients() List~Double~?
        -solveEquation()
        -displaySolution(solution: Solution)
        -clearSolution()
        -resetEquation()
        -showSolverError(message: String)
        -clearSolverError()
        -hideKeyboard()
        -scrollToSolution()
    }

    class InputValidator {
        <<object>>
        +parseCoefficient(input: String?) Double?
        +isValidLeadingCoefficient(value: Double) Boolean
    }

    class EquationSolver {
        <<interface>>
        +equationType: EquationType
        +solve(coefficients: List~Double~) Solution
    }

    class FirstOrderSolver {
        +equationType: EquationType
        +solve(coefficients: List~Double~) Solution
    }

    class SecondOrderSolver {
        +equationType: EquationType
        +solve(coefficients: List~Double~) Solution
    }

    class TransportSolver {
        +equationType: EquationType
        +solve(coefficients: List~Double~) Solution
    }

    class Solution {
        <<data class>>
        +equationType: EquationType
        +equation: String
        +steps: List~String~
        +result: String
    }

    class EquationType {
        <<enumeration>>
        FIRST_ORDER_ODE
        SECOND_ORDER_ODE
        TRANSPORT_PDE
    }

    AppCompatActivity <|-- MainActivity
    AppCompatActivity <|-- SolverActivity

    MainActivity ..> SolverActivity : explicit intent
    MainActivity ..> EquationType : selects

    SolverActivity --> EquationSolver : uses
    SolverActivity --> EquationType : selected type
    SolverActivity ..> InputValidator : validates
    SolverActivity ..> Solution : presents

    EquationSolver <|.. FirstOrderSolver
    EquationSolver <|.. SecondOrderSolver
    EquationSolver <|.. TransportSolver

    EquationSolver ..> Solution : returns
    EquationSolver ..> EquationType : identifies

    Solution --> EquationType : identifies
```

The diagram focuses on application-defined components and
their primary relationships. Android framework internals and
compiler-generated members are omitted.


### Reusable Solver Activity

A single `SolverActivity` supports all implemented equation types.
The selected equation type determines the displayed coefficient
fields, mathematical method, and solver implementation.

This avoids duplicating activities, layouts, and event-handling logic.


### Strategy Design Pattern

The `EquationSolver` interface defines a common contract for
mathematical algorithms.

Each concrete solver implements a different mathematical
strategy while exposing the same interface to the presentation layer.

Additional mathematical solvers can be introduced without
duplicating the common solution presentation logic.


### Separation of Concerns

Mathematical solvers and numerical validation are implemented
independently of Android framework components.

The presentation layer handles user interaction, navigation,
validation feedback, and solution rendering.


### Testability

The separation of mathematical and validation logic from the
Android runtime allows these components to be tested using
local JVM unit tests.

Android-specific interactions can be verified separately through
instrumented tests.
