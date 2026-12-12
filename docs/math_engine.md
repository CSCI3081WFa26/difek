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

The solver architecture follows the Strategy design pattern, allowing different mathematical algorithms to implement a common interface.

They support the following equations:

| Equation type | General form | Solution method |
|---|---|---|
| First-order linear ODE | `y' + ay = 0` | Separation of variables |
| Second-order linear ODE | `ay'' + by' + cy = 0` | Characteristic equation |
| Transport PDE | `u_t + cu_x = 0` | Method of characteristics |

Note that the second-order ODE solver supports distinct real roots, repeated real roots, and complex conjugate roots.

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
