# Integration Tests - User Journey

## Overview
This directory contains end-to-end integration tests for the Citizen App, testing complete user flows from onboarding through all major features.

## Test Files

### 1. **UserJourneyIntegrationTest.kt**
Complete user journey testing:
- ✅ Onboarding (zipcode entry)
- ✅ Study Questions (view, scroll, bookmark)
- ✅ Take Quiz (10 questions, submit answers)
- ✅ Review Flashcards (flip cards, rate reviews)
- ✅ Check Dashboard (verify progress tracking)

### 2. **SimplifiedUserJourneyTest.kt**
Simplified navigation and interaction tests:
- ✅ Bottom navigation accessibility
- ✅ Screen-to-screen navigation
- ✅ Stress test (rapid navigation)
- ✅ No-crash verification

## Running Tests

### From Android Studio
1. Right-click on `integration` folder
2. Select "Run Tests in 'integration'"
3. Tests will run on connected device/emulator

### From Command Line
```bash
# Run all integration tests
./gradlew connectedAndroidTest

# Run specific test class
./gradlew connectedAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.example.citizenapp.integration.UserJourneyIntegrationTest

# Run with logs
./gradlew connectedAndroidTest --info
```

### Using ADB
```bash
# Install and run tests
adb shell am instrument -w -r -e class com.example.citizenapp.integration.UserJourneyIntegrationTest \
  com.example.citizenapp.test/androidx.test.runner.AndroidJUnitRunner
```

## Prerequisites

### Device/Emulator Setup
- ✅ Android device or emulator running (API 24+)
- ✅ Enable animations for realistic testing
- ✅ Clear app data before test for fresh start:
  ```bash
  adb shell pm clear com.example.citizenapp
  ```

### Dependencies
All required testing dependencies are in `app/build.gradle.kts`:
- Hilt Testing
- Compose UI Test
- JUnit
- Espresso
- Navigation Testing

## Test Tags Reference

The following test tags are available in the app:

### Navigation
- `nav_home` - Home bottom nav item
- `nav_dictionary` - Dictionary bottom nav item  
- `nav_question` - Questions bottom nav item
- `nav_dashboard` - Dashboard bottom nav item

### Onboarding
- `zipcode_input` - Zipcode text field

### Questions
- `question_list` - Scrollable question list

### Quiz
- `quiz_options` - Quiz answer options container
- `answer_option_0`, `answer_option_1`, etc. - Individual answer buttons

### Flashcards
- `flashcard_content` - Main flashcard content
- `review_good`, `review_hard`, etc. - Review rating buttons

## Test Patterns

### Waiting for UI Elements
```kotlin
composeTestRule.waitUntil(timeoutMillis = 5000) {
    composeTestRule
        .onAllNodesWithText("Expected Text")
        .fetchSemanticsNodes().isNotEmpty()
}
```

### Safe Click with Fallback
```kotlin
try {
    composeTestRule
        .onNodeWithText("Button")
        .performClick()
} catch (e: Exception) {
    // Fallback action
    composeTestRule
        .onNodeWithTag("button_tag")
        .performClick()
}
```

### Verify Screen Loaded
```kotlin
composeTestRule
    .onNodeWithText("Screen Title", substring = true, ignoreCase = true)
    .assertExists()
```

## Troubleshooting

### Tests Fail to Find Elements
1. Check if test tags are added to composables
2. Increase wait timeout values
3. Add `Thread.sleep()` for async operations
4. Use `useUnmergedTree = true` parameter

### Tests Timeout
1. Increase `timeoutMillis` in wait functions
2. Check if device is slow/overloaded
3. Disable animations temporarily

### Flaky Tests
1. Add explicit waits between actions
2. Use `waitForIdle()` before assertions
3. Clear app data before each test run

### Hilt Injection Fails
1. Ensure `@HiltAndroidTest` annotation is present
2. Check that `hiltRule.inject()` is called in `@Before`
3. Verify Hilt dependencies in gradle

## Adding More Tests

### Adding New Test Cases
1. Create new test function with `@Test` annotation
2. Follow the pattern: Setup → Action → Verify
3. Use descriptive test names with backticks

### Adding Test Tags
Add test tags to composables:
```kotlin
Button(
    onClick = { },
    modifier = Modifier.testTag("my_button")
) {
    Text("Click Me")
}
```

### Testing Data Persistence
```kotlin
// Save data in test
composeTestRule.onNodeWithTag("save_button").performClick()

// Kill and restart app
composeTestRule.activityRule.scenario.close()
composeTestRule.activityRule.scenario.launch(MainActivity::class.java)

// Verify data persisted
composeTestRule.onNodeWithText("Saved Data").assertExists()
```

## CI/CD Integration

### GitHub Actions Example
```yaml
- name: Run Integration Tests
  run: ./gradlew connectedAndroidTest
  
- name: Upload Test Results
  uses: actions/upload-artifact@v2
  if: always()
  with:
    name: test-results
    path: app/build/reports/androidTests/
```

## Test Reports

Test results are generated in:
- `app/build/reports/androidTests/connected/index.html`
- `app/build/outputs/androidTest-results/`

Open `index.html` in browser to view detailed test report.

## Best Practices

1. ✅ **Keep tests independent** - Each test should work standalone
2. ✅ **Use test tags** - More reliable than text matching
3. ✅ **Add waits** - UI rendering is async
4. ✅ **Clean state** - Clear data between test runs
5. ✅ **Descriptive names** - Test names should explain what they test
6. ✅ **Handle flakiness** - Add retries for network-dependent tests
7. ✅ **Test real scenarios** - Mimic actual user behavior
8. ✅ **Group related tests** - Use inner classes for test organization

## Performance

### Test Execution Time
- **UserJourneyIntegrationTest**: ~2-3 minutes
- **SimplifiedUserJourneyTest**: ~30-60 seconds

### Optimization Tips
- Run tests on emulator with x86 ABI (faster)
- Disable animations: `adb shell settings put global animator_duration_scale 0`
- Use parallel execution when possible
- Skip heavy UI tests in CI, run locally

## Support

For issues or questions:
1. Check existing test documentation
2. Review Compose Testing docs: https://developer.android.com/jetpack/compose/testing
3. Check Hilt Testing guide: https://developer.android.com/training/dependency-injection/hilt-testing

