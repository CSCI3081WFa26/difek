# Mathematical Engine
-----------------------------------------------------------------------------

`difek` implements analytical solving procedures for selected ordinary and partial differential equations. The mathematical engine is implemented directly in Kotlin and operates independently of Android-specific functionality and external symbolic computation libraries.

## Architecture

The mathematical engine is organized around the following components:

| Component | Responsibility |
|---|---|
| `EquationType` | Identifies supported differential equation types. |
| `Solution` | Represents the original equation, intermediate steps, and final analytical solution. |
| `EquationSolver` | Defines the common contract for solver implementations. |
| `FirstOrderSolver` | Implements separation of variables. |
| `SecondOrderSolver` | Implements the characteristic equation method. |
| `TransportSolver` | Implements the method of characteristics. |


The mathematical engine is implemented in Kotlin and operates independently
of the Android user interface.

Each supported differential equation is handled by a dedicated solver
implementing the common `EquationSolver` interface. The solvers return
a `Solution` containing the differential equation, intermediate derivation
steps, and general solution.

```mermaid
classDiagram
    direction TB

    class EquationSolver {
        <<interface>>
    }

    class FirstOrderSolver
    class SecondOrderSolver
    class TransportSolver

    class MathFormatter {
        <<object>>
    }

    EquationSolver <|.. FirstOrderSolver
    EquationSolver <|.. SecondOrderSolver
    EquationSolver <|.. TransportSolver

    FirstOrderSolver ..> MathFormatter : uses
    SecondOrderSolver ..> MathFormatter : uses
    TransportSolver ..> MathFormatter : uses
```


The common solver interface follows the Strategy design pattern, allowing
the application to select a solver according to the requested equation type
without coupling the user interface to its mathematical implementation.

The shared `MathFormatter` utility centralizes expression simplification
and ensures consistent mathematical notation across all supported solvers.


The solver architecture follows the Strategy design pattern, allowing different mathematical algorithms to implement a common interface.

They support the following equations:

| Equation type | General form | Solution method |
|---|---|---|
| First-order linear ODE | `y' + ay = 0` | Separation of variables |
| Second-order linear ODE | `ay'' + by' + cy = 0` | Characteristic equation |
| Transport PDE | `u_t + cu_x = 0` | Method of characteristics |

Note that the second-order ODE solver supports distinct real roots, repeated real roots, and complex conjugate roots.


## Mathematical Expression Formatting

The `MathFormatter` utility provides reusable operations for constructing
and simplifying mathematical expressions.

| Method | Responsibility |
|---|---|
| `formatNumber()` | Formats finite numerical values without unnecessary trailing zeros. |
| `formatTerm()` | Formats individual mathematical terms and simplifies unit coefficients. |
| `formatSignedTerm()` | Constructs signed terms within mathematical expressions. |
| `formatLinearExpression()` | Combines terms while omitting zero coefficients. |
| `formatExponentialFactor()` | Constructs exponential factors and omits factors with zero exponents. |

The formatting utility is shared by all three solver implementations.

### Simplification Rules

- Remove unnecessary decimal places from integer-valued coefficients.
- Normalize negative zero to zero.
- Omit zero terms from mathematical expressions.
- Omit unit coefficients when multiplying mathematical symbols.
- Preserve unit coefficients when representing standalone constants.
- Represent negative terms using subtraction rather than addition
  of negative coefficients.
- Omit exponential factors equal to one.
- Preserve small nonzero coefficients without arbitrary rounding.


### Special Mathematical Cases

The solvers explicitly handle or simplify the following cases:

| Equation type | Special case | General solution |
|---|---|---|
| First-order ODE | Zero coefficient | $y(x) = C$ |
| Second-order ODE | One distinct root is zero | $y(x) = C_1 + C_2e^{rx}$ |
| Second-order ODE | Repeated zero root | $y(x) = C_1 + C_2x$ |
| Second-order ODE | Purely imaginary roots | $y(x) = C_1\cos(\beta x) + C_2\sin(\beta x)$ |
| Transport PDE | Zero propagation speed | $u(t,x) = f(x)$ |

For the distinct-root case, the arbitrary constants may be interchanged
depending on the order in which the characteristic roots are calculated.

These simplifications improve mathematical readability without changing
the underlying solution methods.


## Design Decisions

- Mathematical procedures are implemented directly in Kotlin to maintain control over the solving algorithms and intermediate solution steps.
- Solvers share a common interface and return standardized solution objects.
- Coefficients are supplied through a `List<Double>` to accommodate different equation types without introducing separate input models.
- Each solver validates its required coefficient count and mathematical preconditions.
- Analytical solutions and intermediate steps are represented as strings to simplify presentation and user interface integration.

## Testing

The mathematical engine includes 34 JUnit unit tests distributed across three test classes:

| Test class | Number of tests |
|---|---:|
| `FirstOrderSolverTest` | 10 |
| `SecondOrderSolverTest` | 14 |
| `TransportSolverTest` | 10 |
| **Total** | **34** |

The tests cover:

- Expected analytical solutions.
- Special mathematical cases.
- Invalid coefficient counts and values.
- Equation metadata.
- Intermediate mathematical steps.
- Three discriminant cases of the second-order ODE solver.

Tests are executed locally through Gradle and automatically through the GitHub Actions continuous integration workflow.


## Limitations

The engine supports predefined homogeneous differential equation forms with constant coefficients.

Arbitrary equation parsing, variable coefficients, nonhomogeneous equations, and initial-value or boundary-value problems are outside the current scope.

The transport solver expresses its general solution in terms of an arbitrary function without accepting or evaluating a specific initial profile.

Coefficients and numerical computations use Kotlin's `Double` type. Floating-point arithmetic may introduce rounding, overflow, underflow, and loss of precision.

The second-order ODE solver uses the standard quadratic formula and exact comparison of the discriminant with zero. These approaches may produce numerical inaccuracies when roots are nearly repeated or when coefficients differ significantly in magnitude.

The existing validation rejects certain nonfinite intermediate results but does not guarantee numerical stability across the entire floating-point range.

### Solution Representation

Analytical solutions are represented as strings rather than structured symbolic expressions.

Consequently, the engine does not currently support general symbolic manipulation.

Mathematical typesetting using LaTeX is planned for the user interface.
However, mathematical typesetting is independent of symbolic computation
and does not provide algebraic manipulation or verification capabilities.

### Input Representation

The common solver interface accepts an ordered list of numerical coefficients. Although this simplifies the interface, coefficient positions depend on the selected equation type and must be interpreted and validated by each concrete solver.

Unit tests verify generated mathematical expressions through string comparisons.

This approach is sensitive to formatting changes and does not independently verify that the resulting functions satisfy the original differential equations through symbolic substitution or numerical residual evaluation.

-----------------------------------------------------------------------------

The following are potential improvements that represent prospective future development rather than requirements for the current implementation.

- Introduce numerically stable characteristic root computation.
- Improve numerical precision and discriminant classification.
- Introduce strongly typed equation input models.
- Represent analytical solutions using structured mathematical expressions.
- Implement automatic mathematical simplification.
- Introduce symbolic or residual-based solution verification.
- Extend support to additional differential equation families and initial-value problems.

These improvements represent potential future development rather than requirements for the current implementation.
