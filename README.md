<p align="center">
  <img src="https://github.com/TQuanNg/CitiPrep/blob/main/assets/app_icon.png" width="96" style="border-radius:16px; border:1px solid rgba(128,128,128,0.4);"/>
</p>

<h1 align="center">CitizenApp</h1>

An interactive Android application designed to help users prepare for U.S. citizenship exams. The app provides comprehensive study materials, quizzes, flashcards, and performance tracking across multiple USCIS question banks.

## 📱 App Screenshot
<p align="center">
  <img src="https://github.com/TQuanNg/CitiPrep/blob/main/assets/flashcard_screenshot.png" width="250"/>
  <img src="https://github.com/TQuanNg/CitiPrep/blob/main/assets/home_page_screenshot.png" width="250"/>
  <img src="https://github.com/TQuanNg/CitiPrep/blob/main/assets/quiz_question_screenshot.png" width="250"/>
</p>


## 🎯 Features

### Core Functionality
- **Multiple Question Banks**: Support for both 2008 and 2025 USCIS question versions
- **Study Modes**:
  -  **Flashcards**: Interactive spaced repetition learning with 4 confidence levels
  -  **Questions**: Browse and filter questions by category
  -  **Quiz Mode**: Timed quizzes with performance tracking
  -  **Writing Tests**: Practice writing answers to test questions
  -  **Text-to-Speech**: Audio pronunciation support for all content
- **Personalization**:
  -  Zipcode-based dynamic answers (Representatives, Senators, Capital, etc.)
  -  Multiple theme options (Light, Dark, Purple, Green) with adaptive layouts
  -  Vietnamese language support

### Dashboard & Analytics
- **Performance Metrics**:
  - Overall mastery percentage calculation
  - Category-specific mastery tracking
  - Quiz performance history
  - Daily flashcard review tracking
  
### User Settings
- Theme selection (Light, Dark, Purple, Green)
- Question bank version selection (2008 vs 2025)
- Zipcode management for location-based answers
- Language preference (English/Vietnamese)

## 🏗️ Architecture

### Tech Stack
- **Language**: Kotlin
- **UI Framework**: Jetpack Compose with Material 3
- **Database**: Room with SQLite
- **Dependency Injection**: Hilt
- **Networking**: Retrofit + OkHttp
- **Data Storage**: DataStore (Preferences & Proto)
- **Annotation Processing**: KSP (Kotlin Symbol Processing)
- **Async**: Coroutines with Flow

### Project Structure
```
app/src/main/java/com/wesleyng/citizenapp/
├── data/
│   ├── database/          # Room database entities, DAOs, and database class
│   ├── remote/            # Retrofit API interfaces and network models
│   ├── repository/        # Repository implementation layer
│   ├── datastore/         # DataStore configuration and preferences
│   └── util/
│       ├── parser/        # JSON parsing utilities
│       └── resolver/      # Dynamic question resolvers (state-based answers)
├── domain/
│   ├── model/             # Business logic models
│   ├── repository/        # Repository interfaces
│   └── usecase/           # Use case implementations
├── ui/
│   ├── screen/            # Composable screens
│   │   ├── home/
│   │   ├── dashboard/
│   │   ├── flashcard/
│   │   ├── dictionary/
│   │   ├── question/
│   │   ├── quiz/
│   │   ├── onboarding/
│   │   ├── setting/
│   │   └── splash/
│   ├── navigation/        # Navigation graph and routes
│   ├── components/        # Reusable UI components
│   ├── theme/             # Material 3 themes and colors
│   └── util/              # UI utilities (formatters, etc.)
├── CitizenApplication.kt  # Hilt entry point
└── MainActivity.kt        # Main activity with navigation graph
```

## 🚀 Getting Started

### Prerequisites
- Android Studio 2024.1 or later
- Java 11 or higher
- Android SDK 24+ (minimum)
- Android SDK 36 (target)

### Installation

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd CitizenApp
   ```

2. **Set up local properties**
   Create or update `local.properties`:
   ```properties
   sdk.dir=/path/to/android/sdk
   ```

3. **Sync Gradle**
   ```bash
   ./gradlew build
   ```

4. **Run the app**
   - Use Android Studio's Run button, or
   ```bash
   ./gradlew installDebug
   ```

## 📚 Data Models

### Core Entities

#### Question
- Supports both static and dynamic questions
- Dynamic questions have resolvers (SENATOR, CAPITAL, GOVERNOR, etc.)
- Translations in English and Vietnamese
- Categories for filtering (Civics, Geography, Government, etc.)

#### Flashcard & FlashcardStat
- Tracks learning progress with 4 confidence levels (1-4)
- Records review dates for spaced repetition
- Links to question IDs for relationship tracking

#### Quiz Attempt
- Records quiz performance data
- Tracks correct/incorrect answers
- Stores quiz metadata (version, category, date)

#### Writing Test Attempt
- Tracks written answer performance
- Records accuracy metrics
- Supports dynamic and static questions

## 🔧 Configuration

### Themes
Four theme options with adaptive colors:
- **Light**: Primary blue (#3782a0), light backgrounds
- **Dark**: Dark backgrounds, light text
- **Purple**: Purple accent colors
- **Green**: Green accent colors (lighter shade)

### Dynamic Question Resolution
The app handles location-specific questions via `StateDataProvider`:
- **SENATOR**: Current U.S. Senators for user's state
- **REPRESENTATIVE**: Congressional representative
- **GOVERNOR**: State governor
- **CAPITAL**: State capital
- **CHIEF_JUSTICE**: Current Chief Justice of the Supreme Court
- **PRESIDENT**: Current U.S. President
- **VICE_PRESIDENT**: Current Vice President
- **SPEAKER**: Speaker of the House


### Accessibility
- Text-to-Speech support
- Adjustable text sizing
- High contrast modes
- Screen reader compatibility

## 🧪 Testing

### Test Coverage
- Integration tests for user journeys
- Unit tests for ViewModels and Use Cases
- Repository tests with mock data

### Running Tests
```bash
./gradlew test                    # Unit tests
./gradlew connectedAndroidTest    # Instrumented tests
```

## 📦 Building & Release

### Debug Build
```bash
./gradlew assembleDebug
```

### Release Build (AAB)
```bash
./gradlew bundleRelease
```

### Build Output
- Debug APK: `app/build/outputs/apk/debug/`
- Release Bundle: `app/build/outputs/bundle/release/`

**Release Configuration**:
- ProGuard minification: Enabled
- Resource shrinking: Enabled
- Target SDK: 36
- Min SDK: 24

## 🌐 Data Sources

### Local Data
- Questions stored in `dynamic_question_answer.json`
- Embedded in app for offline access

### Remote Data (Optional)
- Dynamic questions can be fetched from GitHub repository
- Allows updates without app reinstalls
- Fallback to local JSON if network unavailable

### DataStore
- User preferences stored in encrypted DataStore
- Theme, language, zipcode, and version selections
- Automatic persistence without manual writes

## 📄 License

This is not an official government app. This app provides publicly available information for educational purposes only.

## 👨‍💻 Development Notes

### Code Guidelines
- Follow Kotlin coding conventions
- Use proper dependency injection with Hilt
- Leverage coroutines for async operations
- Prefer Flow over LiveData for state management
- Use sealed classes for type-safe state


**Current Version**: 1.0 (Build 8)  
**Target SDK**: 36  
**Min SDK**: 24  
**Last Updated**: March 2026

