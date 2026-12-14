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

    class MathFormatter {
        <<object>>
        +formatNumber(value: Double) String
        +formatTerm(coefficient: Double, symbol: String) String
        +formatSignedTerm(coefficient: Double, symbol: String) String
        +formatLinearExpression(terms: List) String
        +formatExponentialFactor(coefficient: Double, variable: String) String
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

    FirstOrderSolver ..> MathFormatter : uses
    SecondOrderSolver ..> MathFormatter : uses
    TransportSolver ..> MathFormatter : uses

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


### Shared Mathematical Formatting

The `MathFormatter` object centralizes mathematical expression formatting
across all solver implementations.

Previously, each solver constructed mathematical expressions independently.
This introduced duplicated formatting logic and inconsistencies in the
representation of coefficients, signs, zero terms, and exponential factors.

Extracting these responsibilities into a shared utility provides:

- Consistent mathematical notation across equation types.
- Reduced duplication of expression construction logic.
- Improved separation of mathematical computation and formatting.
- Independent testing of mathematical formatting behavior.
- Easier maintenance and extension of the mathematical engine.

The solvers remain responsible for their respective mathematical algorithms,
while `MathFormatter` is responsible for constructing and simplifying
their textual mathematical representations.

This refactoring supports the Single Responsibility Principle and
reduces duplicated logic without changing the common solver interface.


### Testability

The separation of mathematical and validation logic from the
Android runtime allows these components to be tested using
local JVM unit tests.

#### Mathematical Engine Integration Testing

The mathematical engine includes local JVM integration tests that verify
the interaction between input validation, solver implementations,
mathematical formatting, and the shared solution model.

The tests exercise the solvers through the common `EquationSolver`
interface and verify consistent behavior across all supported equation
types.

These tests complement individual component unit tests without requiring
an Android device or emulator.

Android-specific user interface behavior is tested separately from the
mathematical engine.
