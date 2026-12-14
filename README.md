# Difek
------------------------------------------------------------------------------

<p align="center">
  <img src="docs/difek_logo.png" alt="difek logo" width="500">
</p>

Difek is a native Android application designed to solve selected ordinary and partial differential equations, providing step-by-step analytical solutions through an intuitive user interface.


## Project Overview

Developed as part of the CSCI 3081W — Program Design and Development course at the University of Minnesota, Difek combines classical mathematical methods with modern software engineering practices.


## Features

- First-order homogeneous linear ODE solver using separation of variables.
- Second-order homogeneous linear ODE solver using the characteristic equation.
- Transport equation solver using the method of characteristics.
- Step-by-step mathematical solutions.
- Reusable solver interface with equation-specific coefficient inputs.
- Numerical input validation and persistent error feedback.
- Custom application branding, splash screen, and dark Material Design interface.
- Local unit testing and automated continuous integration.


## Technology Stack

- Language: Kotlin
- User interface: Android Views and XML
- Development environment: Android Studio
- Build system: Gradle
- Testing: JUnit and Espresso
- Continuous integration: GitHub Actions


## Project Structure

```text
difek/
├── .github/
│   └── workflows/
│       └── android.yml
├── android/
│   ├── app/
│   │   ├── src/
│   │   │   ├── main/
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
│   │   │   │   │   │   └── InputValidator.kt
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
│   │   │   │       ├── solver/
│   │   │   │       │   ├── FirstOrderSolverTest.kt
│   │   │   │       │   ├── SecondOrderSolverTest.kt
│   │   │   │       │   └── TransportSolverTest.kt
│   │   │   │       └── util/
│   │   │   │           └── InputValidatorTest.kt
│   │   │   └── androidTest/
│   │   └── build.gradle.kts
│   ├── gradle/
│   ├── build.gradle.kts
│   ├── settings.gradle.kts
│   ├── gradlew
│   └── gradlew.bat
├── docs/
│   ├── difek_logo.png
│   ├── math_engine.md
│   ├── architecture.md
│   └── development-environment.md
├── .gitignore
└── README.md
```

The directory tree highlights the primary application components
and omits some generated Android resources and configuration files.


### Directory Overview

- `.github/workflows/` — Continuous integration configuration.
- `android/` — Native Android application and Gradle build configuration.
- `model/` — Shared mathematical data models.
- `solver/` — Differential equation solving algorithms and common solver interface.
- `res/` — Android layouts, themes, icons, and other resources.
- `test/` — Local JVM unit tests.
- `androidTest/` — Android instrumented tests.
- `docs/` — Technical documentation and project branding.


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

This separation reduces duplication and allows mathematical and
validation logic to be tested independently of the Android runtime.


## Documentation

- [Mathematical Engine](docs/math_engine.md) — Architecture, supported equations, testing, design decisions, and limitations.
- [Development Environment](docs/development_env.md) —
  development tools, dependencies, build instructions, and testing.
- [Application Architecture](docs/architecture.md) — UML class diagram and software design decisions.


## Development Status

`difek` is under active development toward its initial stable release (v1.0.0).
