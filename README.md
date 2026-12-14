# Difek
------------------------------------------------------------------------------

<p align="center">
  <img src="docs/difek_logo.png" alt="difek logo" width="500">
</p>

Difek is a native Android application designed to solve selected ordinary and partial differential equations, providing step-by-step analytical solutions through an intuitive user interface.

## Project Overview

Developed as part of the CSCI 3081W — Program Design and Development course at the University of Minnesota, Difek combines classical mathematical methods with modern software engineering practices.

## Planned Features

- First-order linear ODE solver using separation of variables.
- Second-order linear ODE solver using characteristic equations.
- Transport PDE solver using the method of characteristics.
- Step-by-step analytical solutions.
- Mathematical typesetting and input validation.

## Technology Stack

- **Language:** Kotlin
- **User interface:** Android Views and XML
- **Development environment:** Android Studio
- **Build system:** Gradle
- **Testing:** JUnit and Espresso
- **Continuous integration:** GitHub Actions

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
│   │   │   │   │   └── MainActivity.kt
│   │   │   │   ├── res/
│   │   │   │   └── AndroidManifest.xml
│   │   │   ├── test/
│   │   │   │   └── java/com/alejandropenaloza/difek/
│   │   │   │       └── solver/
│   │   │   │           ├── FirstOrderSolverTest.kt
│   │   │   │           ├── SecondOrderSolverTest.kt
│   │   │   │           └── TransportSolverTest.kt
│   │   │   └── androidTest/
│   │   └── build.gradle.kts
│   ├── gradle/
│   ├── build.gradle.kts
│   ├── gradle.properties
│   ├── gradlew
│   ├── gradlew.bat
│   └── settings.gradle.kts
├── docs/
│   ├── difek_logo.png
│   └── math_engine.md
├── .gitignore
└── README.md
```

### Directory Overview

- `.github/workflows/` — Continuous integration configuration.
- `android/` — Native Android application and Gradle build configuration.
- `model/` — Shared mathematical data models.
- `solver/` — Differential equation solving algorithms and common solver interface.
- `res/` — Android layouts, themes, icons, and other resources.
- `test/` — Local JVM unit tests.
- `androidTest/` — Android instrumented tests.
- `docs/` — Technical documentation and project branding.

## Documentation

- [Mathematical Engine](docs/math_engine.md) — Architecture, supported equations, testing, design decisions, and limitations.

## Development Status

This project is currently under initial development. Features, documentation, and automated tests will be introduced incrementally.
