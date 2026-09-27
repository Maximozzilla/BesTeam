# Implementation Plan - PMP Quiz App

This plan outlines the creation of a comprehensive PMP (Project Management Professional) Quiz App, focusing on IT software project workflows, multiple-choice questions across various modules, achievements, and scoring.

## User Review Required

> [!IMPORTANT]
> The app will use hardcoded questions for this initial implementation. In a production scenario, these would ideally be fetched from a remote API or a local database.

## Proposed Changes

### Dependencies & Setup

#### [MODIFY] [build.gradle.kts](file:///C:/Claude/BesTeam/app/build.gradle.kts)
- Add Navigation Compose dependency.
- Add ViewModel Compose dependency.
- Add Serialization (for type-safe navigation if preferred, or use simple string routes).

---

### Data Models & Repository

#### [NEW] [Models.kt](file:///C:/Claude/BesTeam/app/src/main/java/com/besteam/data/Models.kt)
- Define `Question` (text, options, correctIndex, explanation).
- Define `PmpModule` (id, title, description, questions).
- Define `Achievement` (id, title, description, isUnlocked).
- Define `QuizResult` (score, totalQuestions, moduleTitle).

#### [NEW] [PmpRepository.kt](file:///C:/Claude/BesTeam/app/src/main/java/com/besteam/data/PmpRepository.kt)
- Provide a set of PMP modules and questions.
- Include modules for Scope, Schedule, Cost, Risk, Agile, etc.
- Manage local state for scores and achievements (using a simple in-memory or DataStore approach for persistence).

---

### ViewModels & UI Logic

#### [NEW] [QuizViewModel.kt](file:///C:/Claude/BesTeam/app/src/main/java/com/besteam/ui/QuizViewModel.kt)
- Manage quiz state: current question index, selected answers, timer (optional).
- Handle answer submission and score calculation.
- Achievement unlocking logic.

#### [NEW] [MainViewModel.kt](file:///C:/Claude/BesTeam/app/src/main/java/com/besteam/ui/MainViewModel.kt)
- Manage overall app state: unlocked achievements, past scores.

---

### UI Components (Jetpack Compose)

#### [NEW] [Screens.kt](file:///C:/Claude/BesTeam/app/src/main/java/com/besteam/ui/Screens.kt)
- `HomeScreen`: Welcome, summary of achievements/scores.
- `ModulesScreen`: List of PMP modules to select from.
- `QuizScreen`: Question display, options, "Next" button.
- `ResultScreen`: Final score, performance summary, "Retry" and "Back to Modules" buttons.
- `AchievementsScreen`: List of earned and pending achievements.

#### [MODIFY] [MainActivity.kt](file:///C:/Claude/BesTeam/app/src/main/java/com/besteam/MainActivity.kt)
- Set up NavHost and define routes.
- Wire up the ViewModels.

---

## Verification Plan

### Automated Tests
- Unit tests for `QuizViewModel` to verify scoring logic and achievement unlocking.
- Unit tests for `PmpRepository` to ensure all modules have questions and valid answers.

### Manual Verification
1.  Launch the app and navigate to the Modules screen.
2.  Start a quiz in the "Agile Management" module.
3.  Complete the quiz and verify the score on the Result screen.
4.  Check if an achievement is unlocked upon successful completion.
5.  Test the "Retry" button to ensure the quiz resets correctly.
6.  Verify that questions do not repeat within a single quiz session.
