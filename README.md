# Windows-Style Standard Calculator for Android

[![Android](https://img.shields.io/badge/Platform-Android-3DDC84?style=flat&logo=android&logoColor=white)](https://developer.android.com/)
[![Java](https://img.shields.io/badge/Language-Java%2011-ED8B00?style=flat&logo=openjdk&logoColor=white)](https://www.oracle.com/java/)
[![Gradle Build](https://img.shields.io/badge/Build-Passing-brightgreen?style=flat&logo=gradle&logoColor=white)](https://gradle.org/)
[![Min SDK](https://img.shields.io/badge/Min%20SDK-24-blue?style=flat)](https://developer.android.com/)
[![Target SDK](https://img.shields.io/badge/Target%20SDK-37-blue?style=flat)](https://developer.android.com/)

A native Android calculator application engineered in Java, designed to replicate the exact look, feel, and functionality of the **Windows 10/11 Standard Calculator**.

This project was developed for **MIPT Praktikos darbas #3**, following modern Android software design principles, clean architecture separation, strict zero-third-party math library constraints, automated unit test coverage, and lifecycle persistence.

---

## Table of Contents

- [Overview](#overview)
- [Key Features](#key-features)
  - [Calculation Model](#calculation-model)
  - [Arithmetic & Math Operations](#arithmetic--math-operations)
  - [Memory Functions (M-Bar)](#memory-functions-m-bar)
  - [Interactive History Panel](#interactive-history-panel)
  - [Screen Rotation & Lifecycle Persistence](#screen-rotation--lifecycle-persistence)
  - [Precision & Floating-Point Safety](#precision--floating-point-safety)
  - [Localization (i18n)](#localization-i18n)
- [Architecture & Code Structure](#architecture--code-structure)
- [Unit Testing & QA](#unit-testing--qa)
- [Requirements & Tech Stack](#requirements--tech-stack)
- [Getting Started](#getting-started)
  - [Cloning the Repository](#cloning-the-repository)
  - [Running Unit Tests](#running-unit-tests)
  - [Building the APK](#building-the-apk)
- [AI-Assisted Development Sessions](#ai-assisted-development-sessions)
- [Repository & Author](#repository--author)

---

## Overview

The goal of this application is to deliver a robust, user-friendly, and responsive calculator adhering to the standard Windows Calculator UX. It features:
- A custom calculation engine written **from scratch** without external expression-evaluator libraries (such as exp4j or mxparser).
- Sequential calculation precedence matching standard desktop calculators.
- Real-time expression preview and large dynamic result formatting.
- Full memory register manipulation with reactive visual indicators.
- Overlay sliding history panel allowing previous result retrieval.
- Comprehensive screen orientation (portrait and landscape) state retention.

---

## Key Features

### Calculation Model
Unlike scientific calculators that strictly follow operator precedence (BODMAS / PEMDAS), this application implements the **Standard Sequential Execution Model** (identical to Windows Standard Calculator). Each operation is evaluated immediately against the accumulator:
$$\text{Input: } 2 + 3 \times 4 = 20 \quad (\text{not } 14)$$

Repeated pressing of the equals (`=`) button repeats the last applied operator and operand, enabling rapid repetitive calculations (e.g., $10 + 2 = 12 \xrightarrow{=} 14 \xrightarrow{=} 16$).

### Arithmetic & Math Operations

| Button | Operation | Description |
| :---: | :--- | :--- |
| `+`, `−`, `×`, `÷` | Binary Operations | Basic arithmetic: addition, subtraction, multiplication, and division. |
| `²√x` | Square Root | Computes $\sqrt{x}$ using high-precision iterative Newton-Raphson approximation. |
| `x²` | Square | Calculates $x^2$. |
| `1/x` | Reciprocal | Calculates $\frac{1}{x}$. Safe guard against $x = 0$. |
| `%` | Percentage | Context-aware percentage: calculates percentage of the current accumulator (e.g., $200 + 10\% = 220$), or direct percentage if no accumulator. |
| `+/−` | Negate | Toggles the sign of the current value between positive and negative. |
| `⌫` | Backspace | Removes the last entered digit or decimal separator. Reverts to `0` when empty. |
| `CE` | Clear Entry | Clears only the current display input without resetting the accumulator. |
| `C` | Clear All | Resets the entire calculation state, accumulator, operator, and expression. |
| `,` / `.` | Decimal Separator | Appends decimal comma/period; prevents duplicate separators. |

### Memory Functions (M-Bar)
The calculator includes a fully functional memory bar with reactive UI states:
- **`MS` (Memory Store):** Saves the current value into the memory register.
- **`MR` (Memory Recall):** Retrieves the saved memory value back onto the display.
- **`M+` (Memory Add):** Adds the current display number to the value in memory.
- **`M−` (Memory Subtract):** Subtracts the current display number from the memory value.
- **`MC` (Memory Clear):** Clears the memory register.

> **UI State Indication:** When memory is empty, `MC` and `MR` buttons are visually dimmed and disabled (35% opacity), mirroring Windows desktop behavior. As soon as a value is stored, they activate and become fully opaque.

### Interactive History Panel
- Accessible via the top-right history clock button (`ic_history`).
- Slides open an overlay panel displaying all past calculations with their full expressions and resulting values.
- **Click-to-Recall:** Tapping any past item immediately loads its result into the active calculator display and closes the panel.
- **Clear History:** A trash bin action icon at the bottom of the panel resets the history list.
- Hardware/system **Back button** support gracefully closes the history panel before exiting the app.

### Screen Rotation & Lifecycle Persistence
During configuration changes (e.g., rotating between portrait and landscape) or when Android destroys the activity to reclaim memory:
- Complete engine state is serialized (`CalculatorEngine.State`) and persisted in `onSaveInstanceState`.
- Restores active input, accumulator, pending operator, expression string, memory register, history records, and the open/closed state of the history panel.

### Precision & Floating-Point Safety
- Core calculations are performed using Java's `java.math.BigDecimal` configured with `MathContext(16, RoundingMode.HALF_UP)`.
- Eliminates standard IEEE-754 double precision rounding errors (such as $0.1 + 0.2 = 0.30000000000000004$).
- Division by zero is detected and caught safely, presenting a localized friendly message (*"Cannot divide by zero"* / *"Dalyba iš nulio negalima"*) instead of crashing.

### Localization (i18n)
Full string resource localization:
- **English** (Default fallback: `res/values/strings.xml`)
- **Lithuanian** (`res/values-lt/strings.xml`)

---

## Architecture & Code Structure

The project follows a clean, decoupled MVC-style pattern separating Android UI views from arithmetic logic:

```
app/src/
├── main/
│   ├── java/com/example/skaiiuokl/
│   │   ├── MainActivity.java         # Controller: View binding, UI events, lifecycle state
│   │   ├── CalculatorEngine.java     # Model: Pure business logic, BigDecimal math, memory, history
│   │   ├── HistoryAdapter.java       # Adapter: RecyclerView adapter for history items
│   │   └── HistoryItem.java          # Model: Immutable history entry entity (expression & result)
│   └── res/
│       ├── layout/
│       │   ├── activity_main.xml     # Main calculator UI layout with history overlay
│       │   └── item_history.xml      # Individual history list item row layout
│       ├── drawable/                 # Custom button states (bg_btn_digit, bg_btn_op, bg_btn_equals)
│       ├── values/strings.xml        # English strings & UI labels
│       └── values-lt/strings.xml     # Lithuanian strings & UI labels
└── test/
    └── java/com/example/skaiiuokl/
        └── CalculatorEngineTest.java # JUnit 4 automated unit test suite
```

---

## Unit Testing & QA

Automated unit tests are implemented in `CalculatorEngineTest.java` using JUnit 4. The test suite verifies:
- Basic operations (`testAddition`, `testSubtraction`, `testMultiplication`, `testDivision`).
- Division by zero error handling (`testDivisionByZero`).
- Unary functions: square root (`testSquareRoot`), square (`testSquare`), reciprocal (`testReciprocal`), percentage (`testPercent`), negation (`testNegate`).
- Edge cases: decimal inputs (`testDecimalInput`), backspace editing (`testBackspace`), clear vs clear entry (`testClearEntry`, `testClearAll`).
- Sequential chaining and repeated equals (`testChainedOperations`, `testRepeatedEquals`).
- Memory operations (`testMemoryOperations`: MS, MR, M+, M-, MC).
- State persistence and serialization (`testStateSaveAndRestore`).
- History operations and clearing (`testHistoryClear`).

All unit tests execute successfully:
```bash
./gradlew testDebugUnitTest
# Result: BUILD SUCCESSFUL (100% tests passing)
```

---

## Requirements & Tech Stack

| Component | Specification |
| :--- | :--- |
| **Operating System** | Windows, macOS, Linux |
| **IDE** | Android Studio (Ladybug 2024.2+ / Koala / Iguana) |
| **JDK** | Java Development Kit (JDK) 11 or higher |
| **Android SDK** | `minSdk 24` (Android 7.0 Nougat) |
| **Target SDK** | `targetSdk 37` |
| **Libraries** | AndroidX AppCompat, ConstraintLayout, Material Components, JUnit |
| **Math Dependencies** | None (100% custom `BigDecimal` implementation) |

---

## Getting Started

### Cloning the Repository
```bash
git clone https://github.com/said76302-lab/Calculator.git
cd Calculator
```

### Running Unit Tests
In the project root directory, run:
```bash
# Windows
.\gradlew.bat testDebugUnitTest

# macOS / Linux
./gradlew testDebugUnitTest
```

### Building the APK
To assemble the debug APK:
```bash
# Windows
.\gradlew.bat assembleDebug

# macOS / Linux
./gradlew assembleDebug
```
The compiled APK will be located at:
`app/build/outputs/apk/debug/app-debug.apk`

---

## AI-Assisted Development Sessions

As required by the practical task specification, the development workflow was carried out across separate AI sessions documented in detail in [`Sesiju_sarasas.md`](Sesiju_sarasas.md):

1. **Sesija #1: Architektūros derinimas (`/grill-me`) ir kodo generavimas**
   - Interactive specification interview, architecture definition.
   - Core `CalculatorEngine`, `MainActivity`, UI layouts, vector assets, and initial unit test generation.
2. **Sesija #2: Kodo peržiūra („Code Review“) ir 2 prioritetiniai pakeitimai**
   - Comprehensive code inspection.
   - Implementation of configuration/screen rotation persistence (`onSaveInstanceState`, `saveState()`, `restoreState()`).
   - Implementation of full memory operations (`MS`, `MR`, `M+`, `M−`, `MC`) and reactive UI states.
3. **Sesija #3: Vartotojo dokumentacija (`README.md`)**
   - Creation of the complete, professional project documentation for the GitHub repository.
4. **Sesija #4: GitHub commit ir push veiksmai**
   - Staging, committing, and pushing all project files to GitHub `origin/master`.

---

## Repository & Author

- **GitHub Repository:** [said76302-lab/Calculator](https://github.com/said76302-lab/Calculator.git)
- **Course:** MIPT Praktikos darbas #3
- **Date:** 2026-11-11
