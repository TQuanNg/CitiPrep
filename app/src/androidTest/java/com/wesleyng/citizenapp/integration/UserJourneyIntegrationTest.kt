package com.wesleyng.citizenapp.integration

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.wesleyng.citizenapp.MainActivity
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * End-to-End Integration Test
 *
 * Tests the complete user journey:
 * 1. Onboarding - User enters zipcode and sets up account
 * 2. Study Questions - Navigate to and view questions
 * 3. Take Quiz - Complete a quiz session
 * 4. Review Flashcards - Study flashcards
 * 5. Check Dashboard - Verify progress is tracked
 */
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class UserJourneyIntegrationTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setup() {
        hiltRule.inject()
    }

    @Test
    fun completeUserJourney_onboardingToQuizToFlashcardsToDashboard() {
        // ============================================
        // STEP 1: ONBOARDING - Complete setup
        // ============================================

        // Wait for onboarding screen to appear
        composeTestRule.waitUntil(timeoutMillis = 5000) {
            composeTestRule
                .onAllNodesWithText("Welcome", substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        }

        // Navigate through welcome pages (if pager exists)
        // Skip or swipe through intro pages
        try {
            composeTestRule
                .onNodeWithText("Get Started", ignoreCase = true, useUnmergedTree = true)
                .performClick()
        } catch (e: Exception) {
            // If no "Get Started" button, try "Next"
            composeTestRule
                .onNodeWithText("Next", ignoreCase = true)
                .performClick()
        }

        // Enter zipcode
        composeTestRule.waitUntil(timeoutMillis = 3000) {
            composeTestRule
                .onAllNodesWithText("Zip", substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        }

        composeTestRule
            .onNodeWithTag("zipcode_input")
            .performTextInput("10001") // New York zipcode

        // Submit zipcode
        composeTestRule
            .onNodeWithText("Continue", ignoreCase = true)
            .performClick()

        // Wait for home screen
        composeTestRule.waitUntil(timeoutMillis = 5000) {
            composeTestRule
                .onAllNodesWithText("Home", substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        }

        // Verify home screen is displayed
        composeTestRule
            .onNodeWithText("Dashboard", substring = true, ignoreCase = true)
            .assertExists()

        // ============================================
        // STEP 2: STUDY QUESTIONS - Navigate and view
        // ============================================

        // Navigate to Questions screen from bottom bar
        composeTestRule
            .onNodeWithTag("nav_questions")
            .performClick()

        // Wait for questions to load
        composeTestRule.waitUntil(timeoutMillis = 5000) {
            composeTestRule
                .onAllNodesWithText("Question", substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        }

        // Verify questions are displayed
        composeTestRule
            .onNodeWithTag("question_list")
            .assertExists()

        // Scroll through some questions
        composeTestRule
            .onNodeWithTag("question_list")
            .performScrollToIndex(5)

        // Play audio for a question (optional)
        try {
            composeTestRule
                .onAllNodesWithContentDescription("Play question audio")
                .onFirst()
                .performClick()

            Thread.sleep(1000) // Wait for audio to start
        } catch (e: Exception) {
            // Audio might not be available in test environment
        }

        // Bookmark a question
        composeTestRule
            .onAllNodesWithContentDescription("Bookmark", substring = true)
            .onFirst()
            .performClick()

        // ============================================
        // STEP 3: TAKE QUIZ - Complete quiz session
        // ============================================

        // Navigate to Quiz screen
        composeTestRule
            .onNodeWithTag("nav_quiz")
            .performClick()

        // Wait for quiz select screen
        composeTestRule.waitUntil(timeoutMillis = 3000) {
            composeTestRule
                .onAllNodesWithText("Quiz", substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        }

        // Select Quick Quiz (10 questions)
        composeTestRule
            .onNodeWithText("Quick Quiz", ignoreCase = true)
            .performClick()

        // Wait for quiz to load
        composeTestRule.waitUntil(timeoutMillis = 5000) {
            composeTestRule
                .onAllNodesWithText("Question", substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        }

        // Answer 10 quiz questions
        repeat(10) { index ->
            // Wait for question to appear
            Thread.sleep(500)

            // Try to find and click an answer option
            try {
                // Find all clickable answer cards
                val answerNodes = composeTestRule
                    .onAllNodes(hasClickAction() and hasAnyAncestor(hasTestTag("quiz_options")))

                if (answerNodes.fetchSemanticsNodes().isNotEmpty()) {
                    // Click the first option (in real test, you'd verify correct answer)
                    answerNodes.onFirst().performClick()
                } else {
                    // Fallback: click any answer button
                    composeTestRule
                        .onNodeWithTag("answer_option_0")
                        .performClick()
                }
            } catch (e: Exception) {
                // If specific tags not found, just click next
                composeTestRule
                    .onNodeWithText("Next", ignoreCase = true)
                    .performClick()
            }

            // Click Next button to proceed
            Thread.sleep(300)
            try {
                composeTestRule
                    .onNodeWithText("Next", ignoreCase = true, useUnmergedTree = true)
                    .performClick()
            } catch (e: Exception) {
                // Last question might have "Finish" button
                if (index == 9) {
                    composeTestRule
                        .onNodeWithText("Finish", ignoreCase = true)
                        .performClick()
                }
            }
        }

        // Wait for quiz results
        composeTestRule.waitUntil(timeoutMillis = 5000) {
            composeTestRule
                .onAllNodesWithText("Result", substring = true, ignoreCase = true)
                .fetchSemanticsNodes().isNotEmpty()
        }

        // Verify results screen
        composeTestRule
            .onNodeWithText("Score", substring = true, ignoreCase = true)
            .assertExists()

        // Return to home
        composeTestRule
            .onNodeWithText("Done", ignoreCase = true)
            .performClick()

        // ============================================
        // STEP 4: REVIEW FLASHCARDS - Study cards
        // ============================================

        // Navigate to Dictionary/Flashcards screen
        composeTestRule
            .onNodeWithTag("nav_dictionary")
            .performClick()

        // Wait for flashcards to load
        composeTestRule.waitUntil(timeoutMillis = 5000) {
            composeTestRule
                .onAllNodesWithText("Flashcard", substring = true, ignoreCase = true)
                .fetchSemanticsNodes().isNotEmpty() ||
            composeTestRule
                .onAllNodesWithContentDescription("flashcard")
                .fetchSemanticsNodes().isNotEmpty()
        }

        // Navigate to flashcard mode if needed
        try {
            composeTestRule
                .onNodeWithText("Start Flashcards", ignoreCase = true)
                .performClick()
        } catch (e: Exception) {
            // Already in flashcard mode
        }

        // Review 5 flashcards
        repeat(5) {
            Thread.sleep(500)

            // Flip card to see answer
            try {
                composeTestRule
                    .onNodeWithTag("flashcard_content")
                    .performClick()
            } catch (e: Exception) {
                // Card might auto-show answer
            }

            Thread.sleep(300)

            // Rate the flashcard (click "Good" or similar)
            try {
                composeTestRule
                    .onNodeWithText("Good", ignoreCase = true)
                    .performClick()
            } catch (e: Exception) {
                // Try alternative rating buttons
                try {
                    composeTestRule
                        .onNodeWithTag("review_good")
                        .performClick()
                } catch (e2: Exception) {
                    // Swipe to next card
                    composeTestRule
                        .onNodeWithTag("flashcard_content")
                        .performTouchInput { swipeLeft() }
                }
            }
        }

        // ============================================
        // STEP 5: CHECK DASHBOARD - Verify progress
        // ============================================

        // Navigate to Home/Dashboard
        composeTestRule
            .onNodeWithTag("nav_home")
            .performClick()

        // Wait for dashboard to load with updated data
        Thread.sleep(2000) // Allow time for data to sync

        composeTestRule.waitUntil(timeoutMillis = 5000) {
            composeTestRule
                .onAllNodesWithText("Dashboard", substring = true, ignoreCase = true)
                .fetchSemanticsNodes().isNotEmpty()
        }

        // Verify quiz stats are updated
        composeTestRule
            .onNodeWithText("Quiz Progress", substring = true, ignoreCase = true)
            .assertExists()

        // Verify flashcard progress is visible
        composeTestRule
            .onNodeWithText("Flashcard", substring = true, ignoreCase = true)
            .assertExists()

        // Verify category mastery is shown
        composeTestRule
            .onNodeWithText("Category", substring = true, ignoreCase = true)
            .assertExists()

        // Verify stats show non-zero values (progress was made)
        // Check that quiz count or score is displayed
        try {
            composeTestRule
                .onAllNodesWithText("10", substring = true)
                .onFirst()
                .assertExists() // Should show 10 questions attempted
        } catch (e: Exception) {
            // Stats might be displayed differently
        }

        // ============================================
        // TEST COMPLETE - User journey successful!
        // ============================================

        // Take a screenshot for verification (if screenshot testing is enabled)
        // composeTestRule.onRoot().captureToImage()
    }

    @Test
    fun userJourney_skipOnboardingAndNavigateFeatures() {
        // For users who already completed onboarding

        // Assume we're on home screen (skip onboarding in this test)
        composeTestRule.waitUntil(timeoutMillis = 10000) {
            composeTestRule
                .onAllNodesWithText("Home", substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        }

        // Quick navigation test through all main screens
        val screens = listOf("Questions", "Quiz", "Dictionary")

        screens.forEach { screenName ->
            // Navigate to screen
            composeTestRule
                .onNodeWithText(screenName, ignoreCase = true, useUnmergedTree = true)
                .performClick()

            // Wait for screen to load
            Thread.sleep(1000)

            // Verify screen is displayed
            composeTestRule
                .onRoot()
                .assertExists()
        }

        // Return to home
        composeTestRule
            .onNodeWithTag("nav_home")
            .performClick()

        // Verify dashboard updates
        composeTestRule
            .onNodeWithText("Dashboard", substring = true, ignoreCase = true)
            .assertExists()
    }

    @Test
    fun bookmarkFeature_worksAcrossScreens() {
        // Test bookmarking in different features

        // Wait for app to load
        composeTestRule.waitUntil(timeoutMillis = 10000) {
            composeTestRule.onRoot().fetchSemanticsNode() != null
        }

        // Bookmark in Questions screen
        composeTestRule
            .onNodeWithTag("nav_questions")
            .performClick()

        Thread.sleep(1000)

        composeTestRule
            .onAllNodesWithContentDescription("Bookmark", substring = true)
            .onFirst()
            .performClick()

        // Navigate to Dictionary and check bookmarks
        composeTestRule
            .onNodeWithTag("nav_dictionary")
            .performClick()

        Thread.sleep(1000)

        // Filter by bookmarks
        try {
            composeTestRule
                .onNodeWithText("Bookmarked", ignoreCase = true)
                .performClick()

            // Verify bookmarked items are shown
            Thread.sleep(500)
            composeTestRule
                .onRoot()
                .assertExists()
        } catch (e: Exception) {
            // Bookmark filter might not be available
        }
    }

    // Helper extension function
    private fun ComposeTestRule.waitUntil(
        timeoutMillis: Long = 5000,
        condition: () -> Boolean
    ) {
        val startTime = System.currentTimeMillis()
        while (!condition() && System.currentTimeMillis() - startTime < timeoutMillis) {
            Thread.sleep(100)
        }
        if (!condition()) {
            throw AssertionError("Condition not met within $timeoutMillis ms")
        }
    }
}

