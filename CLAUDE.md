# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is an Android application project named "Revolut prepare" using Kotlin and Jetpack Compose. The project follows modern Android development practices with Material Design 3.

## Build System & Commands

- **Build the project**: `./gradlew build`
- **Run unit tests**: `./gradlew test`  
- **Run instrumented tests**: `./gradlew connectedAndroidTest`
- **Assemble debug APK**: `./gradlew assembleDebug`
- **Assemble release APK**: `./gradlew assembleRelease`
- **Clean project**: `./gradlew clean`
- **Run single test class**: `./gradlew test --tests "com.revolut.prepare.ExampleUnitTest"`

## Architecture

### Core Structure
- **Package**: `com.revolut.prepare`
- **Target SDK**: 36 (Android 15+)
- **Min SDK**: 29 (Android 10+)
- **Kotlin version**: 2.0.21
- **Java compatibility**: 11

### Key Components
- **MainActivity.kt**: Single activity using Jetpack Compose
- **UI Theme**: Material Design 3 with dynamic color support (Android 12+)
- **Theme files**: Located in `app/src/main/java/com/revolut/prepare/ui/theme/`
  - `Theme.kt`: Main theme configuration with dark/light mode support
  - `Color.kt`: Color definitions
  - `Type.kt`: Typography definitions

### Dependencies Management
- Uses Gradle version catalogs (`gradle/libs.versions.toml`)
- Jetpack Compose BOM for version alignment
- Standard Android testing framework (JUnit, Espresso)

#### Key Dependencies
- **Kotlin Coroutines**: 1.10.2 - For asynchronous programming
- **Hilt**: 2.57 - Dependency injection framework (uses KAPT)
  - Includes Hilt Navigation Compose integration (1.2.0)
- **Retrofit**: 3.0.0 - HTTP client for API calls
  - Includes Gson converter and OkHttp 5.1.0 logging interceptor
- **Navigation Components**: 2.9.3 - For navigation between screens
  - Includes Fragment KTX, Navigation UI, and Navigation Compose
- **Fragment KTX**: 1.8.8 - For classic UI and fragment support

### Testing Structure
- Unit tests: `app/src/test/java/com/revolut/prepare/`
- Instrumented tests: `app/src/androidTest/java/com/revolut/prepare/`
- Test runner: AndroidJUnitRunner

## Development Notes

- The project uses Jetpack Compose for UI with edge-to-edge display support
- Material 3 theming with dynamic colors when available
- ProGuard configuration exists but is disabled in debug builds
- Standard Android resource structure in `app/src/main/res/`