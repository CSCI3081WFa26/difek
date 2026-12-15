# Application Architecture


`difek` separates Android presentation, mathematical computation,
numerical validation, mathematical formatting, rendering, and shared
data models.

The application uses two activities: `MainActivity` for equation
selection and `SolverActivity` for equation-specific input and
solution presentation.


## UML Diagram

```mermaid
classDiagram
    class AppCompatActivity {
        <<Android Framework>>
    }

    class WebView {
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
        #onDestroy()
        -createSolver() EquationSolver
        -configureEquation()
        -configureActions()
        -configureSolutionWebView()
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

    class MathRenderer {
        <<object>>
        +toLatex(expression: String) String
        +isMathExpression(step: String) Boolean
    }

    class SolutionHTMLBuilder {
        <<object>>
        +build(solution: Solution) String
        -renderMath(expression: String) String
        -renderText(text: String) String
        -escapeHtml(text: String) String
    }

    AppCompatActivity <|-- MainActivity
    AppCompatActivity <|-- SolverActivity

    MainActivity ..> SolverActivity : explicit intent
    MainActivity ..> EquationType : selects

    SolverActivity --> EquationSolver : uses
    SolverActivity --> EquationType : selected type
    SolverActivity ..> InputValidator : validates
    SolverActivity ..> Solution : presents
    SolverActivity ..> SolutionHTMLBuilder : uses
    SolverActivity ..> WebView : configures

    EquationSolver <|.. FirstOrderSolver
    EquationSolver <|.. SecondOrderSolver
    EquationSolver <|.. TransportSolver

    EquationSolver ..> Solution : returns
    EquationSolver ..> EquationType : identifies

    FirstOrderSolver ..> MathFormatter : uses
    SecondOrderSolver ..> MathFormatter : uses
    TransportSolver ..> MathFormatter : uses

    Solution --> EquationType : identifies

    SolutionHTMLBuilder ..> Solution : consumes
    SolutionHTMLBuilder ..> MathRenderer : uses
```

The diagram focuses on application-defined components, relevant
Android framework classes, and their primary relationships.
Framework internals, compiler-generated members, and external
JavaScript library internals are omitted.


## Design Decisions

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

Mathematical solvers, numerical validation, mathematical formatting,
and HTML document generation are implemented independently of
Android framework components.

The presentation layer handles user interaction, navigation,
validation feedback, and the display of rendered solutions.

The shared `Solution` data model provides a common representation
of mathematical results without introducing dependencies on Android
or external rendering libraries.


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


### Mathematical Rendering

The rendering subsystem transforms mathematical solutions into
formatted expressions without modifying the underlying mathematical
algorithms or shared solution model.

Rendering responsibilities are distributed across three components:

- `MathRenderer` converts mathematical expressions into LaTeX and
  distinguishes mathematical expressions from explanatory text.
- `SolutionHTMLBuilder` constructs HTML documents containing the
  equation, intermediate steps, and general solution.
- `SolverActivity` configures an Android WebView and displays the
  generated HTML document using KaTeX.

KaTeX is bundled locally as an application asset, allowing mathematical
typesetting without requiring an internet connection.

The rendering utilities remain independent of the Android runtime,
while WebView integration is managed by the presentation layer.

This design preserves the separation between mathematical computation,
expression formatting, document generation, and visual presentation.


### WebView Configuration and Lifecycle

The WebView is configured specifically for displaying locally generated
mathematical solutions.

JavaScript is enabled to support KaTeX, while network loading,
external navigation, general file access, and content access
are restricted.

The WebView is cleared when the solver interface is reset and
destroyed when `SolverActivity` is destroyed.

These restrictions and lifecycle operations limit unnecessary WebView
capabilities and support appropriate resource management.


### Event-Driven Solution Presentation

Mathematical solutions are rendered asynchronously within the WebView.

Automatic scrolling is triggered through the `WebViewClient.onPageFinished()`
callback rather than immediately after requesting HTML rendering.

This approach coordinates solution presentation with the WebView page-loading
lifecycle and avoids introducing arbitrary execution delays.

The callback checks the WebView visibility and excludes blank pages to
prevent automatic downward scrolling when the solver interface is reset.

Reset operations independently restore the interface to its initial state
and scroll back to the coefficient input fields.


### Rendering Design Trade-offs

`MathRenderer` uses regular expressions and controlled mathematical
expression formats produced by the application's solvers.

This approach avoids introducing a general-purpose mathematical parser
or symbolic computation library solely for presentation purposes.

Although sufficient for the currently supported equation types,
additional mathematical notation may require extending the conversion
rules and their corresponding tests.

If KaTeX cannot render an expression, the generated HTML document
retains its textual LaTeX representation rather than interrupting
the presentation of the remaining solution.


## Testability

The separation of mathematical computation, validation, formatting,
and document generation from the Android runtime allows these
components to be tested using local JVM tests.


### Mathematical Engine Integration Testing

The mathematical engine includes local JVM integration tests that verify
the interaction between input validation, solver implementations,
mathematical formatting, and the shared solution model.

The tests exercise the solvers through the common `EquationSolver`
interface and verify consistent behavior across all supported equation
types.

These tests complement individual component unit tests without requiring
an Android device or emulator.


### Rendering Utility Testing

The rendering utilities are tested independently through local JVM
unit tests.

`MathRendererTest` verifies mathematical expression conversion,
LaTeX notation, and expression classification.

`SolutionHTMLBuilderTest` verifies HTML document construction,
mathematical content inclusion, local asset references, HTML escaping,
and rendering fallback configuration.

These tests verify the generated representations and documents
without requiring an Android WebView.


### Android Interface Testing

Android-specific user interface behavior is tested separately from
the mathematical engine and rendering utilities.

Automated instrumented tests are implemented using Espresso and
AndroidJUnitRunner.

The instrumented test suite includes:

- `MainActivityTest`: verifies equation selection and navigation
  to the corresponding solver interface.
- `SolverActivityTest`: verifies equation-specific coefficient fields,
  solution presentation, input validation, reset behavior, and
  navigation back to the home screen.

These tests exercise application workflows through the Android
user interface and require a running emulator or connected Android device.

Manual emulator testing complements automated testing by verifying
visual presentation, actual mathematical typesetting, keyboard behavior,
and automatic scrolling.

Offline mathematical rendering has also been verified manually
with network connectivity disabled.

Actual KaTeX rendering and WebView behavior require an Android
runtime and are therefore outside the scope of local JVM tests.
