# Development Environment

This document describes the development environment, dependencies,
build configuration, and verification procedures used in `difek`.


### Technology Stack

| Component | Technology |
| --- | --- |
| Programming language | Kotlin |
| Application platform | Android |
| User interface | Android Views and XML |
| UI components | Material Design 3 |
| Build automation | Gradle |
| Local unit testing | JUnit |
| Instrumented testing | AndroidX Test and Espresso |
| Static analysis | Android Lint |
| Version control | Git |
| Repository hosting | GitHub |
| Continuous integration | GitHub Actions |

The mathematical engine is implemented directly in Kotlin without
external symbolic mathematics libraries.


### Development Environment

The application was developed using the following environment:

| Component | Version or configuration |
| --- | --- |
| Operating system | Windows 11 (64-bit) |
| Primary IDE | Android Studio |
| Secondary editor | Visual Studio Code |
| Terminal | Git Bash |
| Gradle | 9.6.0 |
| Android Gradle Plugin | 9.5.3 |
| Gradle daemon JDK | Java 25 |
| Java source compatibility | Java 11 |
| Java target compatibility | Java 11 |
| Development emulator | Medium Phone API 37.0 |

Gradle is executed through the repository's Gradle Wrapper.
A separate system-wide Gradle installation is not required.

Kotlin support is provided through the Android Gradle Plugin.


### Android Application Configuration

| Property | Value |
| --- | --- |
| Application name | difek |
| Application ID | com.alejandropenaloza.difek |
| Minimum SDK | API 24 |
| Compile SDK | API 37 |
| Target SDK | API 37 |
| Version code | 1 |
| Version name | 1.0 |

The Android SDK and virtual devices are managed through
Android Studio.

The application version configuration does not necessarily
correspond to a published GitHub release.


### Dependencies

Dependencies are managed through the Gradle version catalog
and the application-level Gradle configuration.

#### Application dependencies

| Dependency | Version | Purpose |
| --- | --- | --- |
| AndroidX Core KTX | 1.19.1 | Kotlin Android extensions |
| AndroidX AppCompat | 1.8.0 | Activity and compatibility support |
| AndroidX Activity KTX | 1.13.0 | Activity extensions |
| AndroidX ConstraintLayout | 2.2.2 | Android layout support |
| Material Components | 1.14.0 | Material Design UI components |
| AndroidX SplashScreen | 1.0.1 | Application splash screen |

#### Testing Dependencies

| Dependency | Version | Purpose |
| --- | --- | --- |
| JUnit | 4.13.2 | Local JVM unit testing |
| AndroidX Test JUnit | 1.3.0 | Android instrumented testing |
| Espresso Core | 3.7.0 | Automated Android UI testing |

#### Configuration Files

The following files constitute the authoritative sources
for the project's build configuration:

| File | Responsibility |
| --- | --- |
| `android/gradle/libs.versions.toml` | Dependency and plugin versions |
| `android/app/build.gradle.kts` | Application configuration and dependencies |
| `android/build.gradle.kts` | Project-level plugin configuration |
| `android/settings.gradle.kts` | Project structure and repositories |
| `android/gradle.properties` | Gradle configuration properties |
| `android/gradle/gradle-daemon-jvm.properties` | Gradle daemon JVM requirements |
| `android/gradle/wrapper/gradle-wrapper.properties` | Gradle distribution |
| `.github/workflows/android.yml` | Continuous integration environment |

The versions documented here should be maintained consistently
with these configuration files.


### Project Setup

It is required:

- Git
- Android Studio
- Compatible JDK
- Required Android SDK components
- Android emulator or compatible physical Android device

Set up:

1. Clone the repository.
2. Open the `android/` directory in Android Studio.
3. Synchronize the project with Gradle.
4. Install any required Android SDK components.
5. Configure an Android Virtual Device through Device Manager
   or connect a compatible physical Android device.

Machine-specific Android SDK configuration is stored in
`android/local.properties`, which is excluded from version control.


### Build and Execution

Unless otherwise specified, the following commands are executed
from the `android/` directory using Git Bash.

Inspect the Gradle environment:

```bash
./gradlew --version
```

Compile and verify the application:

```bash
./gradlew build
```

Generate a debug APK:

```bash
./gradlew assembleDebug
```

The generated debug APK is located at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Clean generated build outputs:

```bash
./gradlew clean
```

Run the application.
Open the project in Android Studio, select a running emulator
or connected Android device, and execute the application
using the Run action.


### Mathematical Rendering Dependency

The application bundles KaTeX v0.16.22 under:

`android/app/src/main/assets/katex/`

The bundled distribution includes JavaScript, CSS, fonts, and the
original MIT license.

KaTeX is loaded through Android WebView using local application assets.
No external CDN, Node.js installation, or internet connection is
required for mathematical rendering.

JavaScript is enabled for local typesetting, while network loading,
external navigation, and general file and content access are restricted.

Dependency information and licensing are documented in the README.md
and LICENSE files within the KaTeX asset directory.


### Testing

#### Local Unit Tests

Local unit tests are located under:

```text
app/src/test/
```

These tests verify mathematical solvers, numerical input validation,
mathematical expression formatting, LaTeX conversion, and HTML
document generation independently of the Android runtime.

The local JVM test suite also includes integration tests that verify
the interaction between mathematical engine components.

Execute the complete debug unit test suite:

```bash
./gradlew :app:testDebugUnitTest
```

Execute an individual test class:

```bash
./gradlew :app:testDebugUnitTest --tests "com.alejandropenaloza.difek.util.InputValidatorTest"
```

The generated HTML test report is located at:

```text
app/build/reports/tests/testDebugUnitTest/index.html
```

#### Instrumented Tests

Instrumented tests are located under:

```text
app/src/androidTest/
```

These tests use AndroidJUnitRunner and Espresso to verify
application workflows within an Android environment.

The instrumented test suite includes:

- `MainActivityTest`: equation selection and activity navigation.
- `SolverActivityTest`: coefficient field configuration, solution
  presentation, input validation, reset behavior, and back navigation.

Execute the complete instrumented test suite:

```bash
./gradlew connectedDebugAndroidTest
```

Execute an individual instrumented test class:

```bash
./gradlew connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.alejandropenaloza.difek.MainActivityTest
```

Instrumented tests require a running emulator or connected
physical Android device.

The generated HTML test report is located at:

```text
app/build/reports/androidTests/connected/debug/index.html
```

Generated test reports are excluded from version control.

#### Manual Testing

Manual application verification is performed using the
Android emulator.

Verification includes:

- Application startup and splash screen.
- Activity navigation.
- Equation-specific coefficient inputs.
- Mathematical solution presentation.
- Invalid input handling.
- Reset functionality.
- Virtual keyboard behavior.
- Automatic solution scrolling.
- Offline mathematical rendering.
- Repeated calculations and solution presentation.

Manual verification complements automated instrumented testing,
particularly for visual mathematical typesetting, keyboard behavior,
and automatic solution scrolling.


### Static Analysis

Android Lint is used to identify potential defects,
compatibility issues, accessibility problems, and
performance improvements.

Execute Android Lint:

```bash
./gradlew :app:lintDebug
```

The generated reports are located under:

```text
app/build/reports/
```

The primary HTML report is:

```text
app/build/reports/lint-results-debug.html
```

Lint warnings are reviewed individually rather than
automatically suppressed or corrected.

Non-blocking warnings may be deferred when their resolution
does not affect current application functionality.

Generated reports are excluded from version control.

### Final Regression Verification

Before merging a development increment or publishing an application
release, perform the complete automated verification sequence.

From the `android/` directory, execute:

```bash
./gradlew clean build
./gradlew connectedDebugAndroidTest
```

The first command performs a clean build, including compilation,
local JVM testing, static analysis, and application assembly.

The second command executes the instrumented Android test suite
and requires a running emulator or connected physical device.

The verification procedure should satisfy the following criteria:

- Successful application compilation and assembly.
- All local JVM tests pass.
- All instrumented Android tests pass.
- Android Lint reports no errors.
- Remaining Lint warnings are reviewed and documented.
- Manual regression verification is successful.
- Continuous integration checks pass before merging.

Non-blocking static analysis warnings may be deferred to future
maintenance when they do not compromise application functionality.

Manual verification remains necessary for behaviors not explicitly
covered by automated tests, including actual mathematical typesetting,
offline rendering, and automatic solution scrolling.


### Continuous Integration

The continuous integration workflow is defined in:

```text
.github/workflows/android.yml
```

The workflow is triggered by:

- Pushes to `main`.
- Pushes to `develop`.
- Pull requests targeting `main`.

The workflow performs the following operations:

1. Checks out the repository.
2. Configures Java 25.
3. Configures the Android SDK.
4. Configures Gradle.
5. Executes the application build.

The Gradle build verifies compilation, local unit tests,
application packaging, and static analysis.

Instrumented Android tests are executed separately from
the current continuous integration workflow.

#### Generated Resources and Version Control

Android Studio generates resources and configuration files
during project initialization and development.

Some generated resources may not be directly referenced
by the current application implementation, like generated build outputs, gradle and Kotlin caches, machine-specific SDK configuration, IDE-specific configuration...

Generated launcher icon variants, adaptive icons, and
distribution-related icon assets are retained to support
different Android device configurations and potential
future distribution.

Version-controlled Gradle configuration and wrapper files
are retained to support reproducible builds.


### Troubleshooting

### Gradle JDK Configuration

If a build fails because a required JDK executable is
missing, verify the configured Gradle JDK in Android Studio.

Inspect and restart the Gradle environment:

```bash
./gradlew --stop
./gradlew --version
./gradlew build
```

A complete JDK should be used rather than an incomplete
Java runtime supplied by another development tool.

#### Android Emulator Initialization

If the emulator fails to initialize correctly, perform
a cold boot through Android Studio's Device Manager.

More disruptive recovery procedures, such as wiping
emulator data, should only be considered when necessary.

Android Debug Bridge (ADB) is provided through the Android SDK Platform-Tools package.

If `adb` is not recognized by Git Bash, verify the Android
SDK installation directory.

For a default Windows SDK installation, ADB can be executed
directly:

```bash
"$HOME/AppData/Local/Android/Sdk/platform-tools/adb.exe" devices
```

Alternatively, add Platform-Tools to the current terminal's PATH:

```bash
export PATH="$PATH:$HOME/AppData/Local/Android/Sdk/platform-tools"
```

This modification applies only to the current terminal session.

#### Emulator Virtual Keyboard

The emulator may recognize the host computer keyboard
as a connected physical keyboard.

To enable the virtual keyboard while a physical keyboard
is connected, execute:

```bash
adb shell settings put secure show_ime_with_hard_keyboard 1
```

Verify the setting:

```bash
adb shell settings get secure show_ime_with_hard_keyboard
```

The expected value is `1`.

These commands modify emulator settings rather than
application source code.


### Environment Maintenance

Dependency and development environment changes should be
reflected in the relevant Gradle configuration files and
this documentation.

Dependency upgrades should be followed by:

1. Local JVM testing.
2. Instrumented Android testing.
3. Static analysis.
4. Application build verification.
5. Manual application verification where applicable.
6. Continuous integration verification.

The complete verification sequence is described in the
[Final Regression Verification](#final-regression-verification) section.

```bash
./gradlew :app:dependencies
```

### Related Documentation

- [Application Architecture](architecture.md)
- [Mathematical Engine](math_engine.md)
- [Project README](../README.md)
