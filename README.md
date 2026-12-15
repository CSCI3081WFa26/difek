# difek
------------------------------------------------------------------------------

<p align="center">
  <img src="docs/difek_logo.png" alt="difek logo" width="500">
</p>

Difek is a native Android application designed to solve selected ordinary and partial differential equations, providing step-by-step analytical solutions through an intuitive user interface.


Developed as part of the CSCI 3081W — Program Design and Development course at the University of Minnesota, Difek combines classical mathematical methods with modern software engineering practices.


## Features

- First-order homogeneous linear ODE solver using separation of variables.
- Second-order homogeneous linear ODE solver using the characteristic equation.
- Transport equation solver using the method of characteristics.
- Step-by-step mathematical solutions with simplified expressions.
- LaTeX-based mathematical typesetting using locally bundled KaTeX assets.
- Offline mathematical computation and rendering.
- Reusable solver interface with equation-specific coefficient inputs.
- Numerical input validation and persistent error feedback.
- Custom application branding, splash screen, and dark Material Design interface.


## Screenshots

### Application overview

<p align="center">
  <img src="docs/screenshots/splash.png" width="30%" alt="Application splash screen">
  <img src="docs/screenshots/home.png" width="30%" alt="Application home screen">
  <img src="docs/screenshots/second_order_ode_solver.png" width="30%" alt="Second-order ODE solver">
</p>

### Mathematical solutions and input validation

<p align="center">
  <img src="docs/screenshots/second_order_ode_solution_ex.png" width="40%" alt="Typeset second-order ODE solution">
  <img src="docs/screenshots/invalid_coefficient.png" width="40%" alt="Invalid coefficient validation">
</p>


## Technology Stack

- Language: Kotlin
- User interface: Android Views and XML
- Mathematical rendering: KaTeX and Android WebView
- Development environment: Android Studio
- Build system: Gradle
- Testing: JUnit and Espresso
- Continuous integration: GitHub Actions


## Project Structure

```
difek/
├── .github/
│   └── workflows/
│       └── android.yml
├── android/
│   ├── app/
│   │   ├── src/
│   │   │   ├── main/
│   │   │   │   ├── assets/
│   │   │   │   │   └── katex/
│   │   │   │   │       ├── fonts/
│   │   │   │   │       ├── katex.min.css
│   │   │   │   │       ├── katex.min.js
│   │   │   │   │       ├── LICENSE
│   │   │   │   │       └── README.md
│   │   │   │   ├── java/com/alejandropenaloza/difek/
│   │   │   │   │   ├── model/
│   │   │   │   │   │   ├── EquationType.kt
│   │   │   │   │   │   └── Solution.kt
│   │   │   │   │   ├── solver/
│   │   │   │   │   │   ├── EquationSolver.kt
│   │   │   │   │   │   ├── FirstOrderSolver.kt
│   │   │   │   │   │   ├── SecondOrderSolver.kt
│   │   │   │   │   │   └── TransportSolver.kt
│   │   │   │   │   ├── ui/
│   │   │   │   │   │   └── SolverActivity.kt
│   │   │   │   │   ├── util/
│   │   │   │   │   │   ├── InputValidator.kt
│   │   │   │   │   │   ├── MathFormatter.kt
│   │   │   │   │   │   ├── MathRenderer.kt
│   │   │   │   │   │   └── SolutionHTMLBuilder.kt
│   │   │   │   │   └── MainActivity.kt
│   │   │   │   ├── res/
│   │   │   │   │   ├── drawable-nodpi/
│   │   │   │   │   ├── layout/
│   │   │   │   │   │   ├── activity_main.xml
│   │   │   │   │   │   └── activity_solver.xml
│   │   │   │   │   └── values/
│   │   │   │   └── AndroidManifest.xml
│   │   │   ├── test/
│   │   │   │   └── java/com/alejandropenaloza/difek/
│   │   │   │       ├── integration/
│   │   │   │       │   └── MathematicalEngineTest.kt
│   │   │   │       ├── solver/
│   │   │   │       │   ├── FirstOrderSolverTest.kt
│   │   │   │       │   ├── SecondOrderSolverTest.kt
│   │   │   │       │   └── TransportSolverTest.kt
│   │   │   │       └── util/
│   │   │   │           ├── InputValidatorTest.kt
│   │   │   │           ├── MathFormatterTest.kt
│   │   │   │           ├── MathRendererTest.kt
│   │   │   │           └── SolutionHTMLBuilderTest.kt
│   │   │   └── androidTest/
│   │   │       └── java/com/alejandropenaloza/difek/
│   │   │           ├── ui/
│   │   │           │   └── SolverActivityTest.kt
│   │   │           └── MainActivityTest.kt
│   │   └── build.gradle.kts
│   ├── gradle/
│   ├── build.gradle.kts
│   ├── settings.gradle.kts
│   ├── gradlew
│   └── gradlew.bat
├── docs/
│   ├── screenshots/
│   │   ├── splash.png
│   │   ├── home.png
│   │   ├── second_order_ode_solver.png
│   │   ├── second_order_ode_solution_ex.png
│   │   └── invalid_coefficient.png
│   ├── difek_logo.png
│   ├── math_engine.md
│   ├── architecture.md
│   └── development_env.md
├── scripts/
│   └── add_screenshot_borders.py
├── .gitignore
└── README.md
```

The directory tree highlights the primary application components
and omits some generated Android resources and configuration files.


### Directory Overview

- `.github/workflows/` — Continuous integration configuration.
- `android/` — Native Android application and Gradle build configuration.
- `android/app/src/main/assets/` — Locally bundled KaTeX library, fonts, and licensing configuration.
- `android/app/src/java/com/alejandropenaloza/difek/model/` — Shared mathematical data models.
- `android/app/src/java/com/alejandropenaloza/difek/solver/` — Differential equation solving algorithms and common solver interface.
- `android/app/src/main/java/com/alejandropenaloza/difek/ui/` — Android solver interface and user interaction.
- `android/app/src/main/java/com/alejandropenaloza/difek/util/` — Input validation, mathematical formatting, and rendering utilities.
- `android/app/src/main/res/` — Android layouts, themes, icons, and other resources.
- `android/app/src/test/` — Local JVM unit tests.
- `android/app/src/androidTest/` — Automated instrumented Android UI tests using Espresso.
- `docs/` — Project architecture, mathematical engine, development environment, and documentation assets.
- `docs/screenshots/` — Application screenshots demosntrating functionality and visual presentation.
- `scripts/` — Auxiliary utilities for documentation maintenance.


## Application Architecture

difek separates its mathematical engine from its Android user interface.

- `MainActivity` provides application startup and equation selection.
- `SolverActivity` provides a reusable interface for all supported
  equation types.
- `EquationSolver` defines a common contract for mathematical solvers.
- Concrete solver classes implement equation-specific mathematical methods.
- `Solution` encapsulates the equation, intermediate steps, and result.
- `InputValidator` provides numerical validation independently of
  Android components.

The application uses explicit intents for activity navigation and
a Strategy-based design for selecting mathematical algorithms.

This separation reduces duplication and allows mathematical, 
validation, formatting, and document generation logic to be 
tested independently of the Android runtime.


### Mathematical Rendering Pipeline

Mathematical computation and presentation are separated to maintain a modular and independently testable architecture.

```mermaid
flowchart LR
    A[EquationSolver] --> B[Solution]
    B --> C[SolutionHTMLBuilder]
    C -.-> D[MathRenderer]
    C --> E[WebView]
    F[Local KaTeX assets] --> E
```

- **EquationSolver:** Computes the mathematical solution and intermediate steps.
- **SolutionHTMLBuilder:** Constructs an HTML document from the solution.
- **MathRenderer:** Converts mathematical expressions into LaTeX.
- **WebView and KaTeX:** Render the formatted mathematical solution within the Android interface.

KaTeX (v0.16.22) is bundled locally, enabling mathematical typesetting without an internet connection.


## Development Utilities

The `scripts/add_screenshot_borders.py` utility adds borders to
application screenshots to improve their visibility across GitHub's
light and dark themes.

To execute it from the repository root:

```bash
python -m pip install pillow
python scripts/add_screenshot_borders.py
```

The script modifies screenshots in place and is independent of
the Android application and its build process.


## Testing

The application uses JUnit for local JVM unit and integration testing.

The mathematical engine and rendering utilities are tested independently
of the Android user interface, allowing their functionality to be
verified without an emulator.

### Local Test Coverage

| Test suite | Tests |
|---|---:|
| First-order ODE solver | 18 |
| Second-order ODE solver | 28 |
| Transport equation solver | 19 |
| Input validation | 18 |
| Mathematical formatting | 20 |
| Mathematical engine integration | 6 |
| LaTeX conversion | 30 |
| HTML solution generation | 15 |
| Generated example test | 1 |
| **Total** | **155** |

The test suites cover mathematical solutions, special cases, expression
simplification, input validation, numerical range protection,
mathematical engine integration, LaTeX conversion, HTML generation,
and HTML escaping.

Offline mathematical rendering has also been verified manually
using the Android emulator.

Run the local JVM test suite from the `android/` directory:

```bash
./gradlew :app:testDebugUnitTest
```

Run the complete build and local verification:

```bash
./gradlew clean build
```

Local JVM tests are also executed through the Android CI workflow
using GitHub Actions.


## Documentation

- [Mathematical Engine](docs/math_engine.md) — Architecture, supported equations, testing, design decisions, and limitations.
- [Development Environment](docs/development_env.md) —
  development tools, dependencies, build instructions, and testing.
- [Application Architecture](docs/architecture.md) — UML class diagram and software design decisions.


-----------------------------------------------------------------------------------------------------

## Development Status

The initial implementation of `difek` is complete and has
successfully passed automated testing, static analysis, and
manual regression verification.

(Version 1.0.0) includes three differential equation solvers,
offline mathematical typesetting, input validation, and
automated Android UI testing.
