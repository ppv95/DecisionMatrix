# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is an Android application called "Decision Matrix" built with Kotlin and Jetpack Compose. The app helps users evaluate ideas/projects using a decision matrix with criteria like effort, impact, and profitability. The app is in early development with basic UI components and domain models defined.

## Development Commands

### Build and Test
- `./gradlew build` - Build the entire project
- `./gradlew assembleDebug` - Build debug APK
- `./gradlew assembleRelease` - Build release APK
- `./gradlew test` - Run unit tests
- `./gradlew connectedAndroidTest` - Run instrumented tests (requires connected device/emulator)
- `./gradlew testDebugUnitTest` - Run debug unit tests specifically
- `./gradlew clean` - Clean build artifacts

### Install and Run
- `./gradlew installDebug` - Install debug APK to connected device/emulator
- Use Android Studio's run configuration or `adb install` for APK installation

## Architecture and Code Structure

### Package Structure
- `com.example.decisonmatrix` - Root package
  - `domain.model` - Domain models (Idea, User, Effort, Impact, Profitability enums)
  - `features` - Feature-specific screens (LoginScreen, RegisterScreen)
  - `ui.theme` - Compose theming (Color, Theme, Type)

### Key Components
- **MainActivity**: Entry point with Compose setup and Scaffold
- **MatrixApp**: Main app composable that displays IdeasCard
- **IdeasCard**: Displays idea information in a card format with effort/impact metrics
- **AddIdeaScreen**: Form for adding new ideas with sliders for rating criteria
- **Domain Models**:
  - `Idea`: Core data class with id, name, effort, and impact
  - `Effort`, `Impact`, `Profitability`: Enums with 5-level rating scales

### Technology Stack
- **UI Framework**: Jetpack Compose with Material 3
- **Language**: Kotlin
- **Build System**: Gradle with Kotlin DSL
- **Target SDK**: 35, Min SDK: 24
- **Testing**: JUnit 4, Espresso, Compose UI testing

### Current State
The app is in early development with:
- Basic UI screens defined but not fully connected
- Domain models established with rating enums
- TODO comments indicating missing functionality (database integration, navigation, state management)
- Hard-coded values in UI components that need to be replaced with dynamic data

## Development Notes

### Common Issues
- Package naming inconsistency: Some files reference `domain.model` while others use `domain.models`
- Missing navigation between screens
- Incomplete slider functionality in AddIdeaScreen
- No data persistence layer implemented yet

### Next Development Steps
- Implement proper navigation (likely Compose Navigation)
- Add data persistence (Room database or similar)
- Connect UI components to actual data models
- Implement proper state management
- Add form validation and error handling