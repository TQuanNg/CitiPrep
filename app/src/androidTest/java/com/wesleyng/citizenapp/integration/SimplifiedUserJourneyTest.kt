package com.wesleyng.citizenapp.integration

import androidx.compose.ui.test.*
import androidx.compose.ui.test.ExperimentalTestApi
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
 * Simplified End-to-End Integration Test
 *
 * Tests critical user journey without strict UI element dependencies
 */
@OptIn(ExperimentalTestApi::class)
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class SimplifiedUserJourneyTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setup() {
        hiltRule.inject()
    }

    private fun waitForAppContent(timeoutMillis: Long = 30_000) {
        // Using waitUntilAtLeastOneExists avoids throwing when no compose hierarchy is ready yet.
        composeTestRule.waitUntilAtLeastOneExists(
            matcher = hasTestTag("nav_home"),
            timeoutMillis = timeoutMillis
        )
    }

    @Test
    fun completeUserJourney_navigationAndInteraction() {
        waitForAppContent()

        // Navigate to Question screen
        composeTestRule.onNodeWithTag("nav_question").assertExists().performClick()
        composeTestRule.waitForIdle()

        // Navigate to Dashboard
        composeTestRule.onNodeWithTag("nav_dashboard").assertExists().performClick()
        composeTestRule.waitForIdle()

        // Navigate to Dictionary
        composeTestRule.onNodeWithTag("nav_dictionary").assertExists().performClick()
        composeTestRule.waitForIdle()

        // Return to Home
        composeTestRule.onNodeWithTag("nav_home").assertExists().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onRoot().assertExists()
    }

    @Test
    fun navigationFlow_allBottomNavScreensAccessible() {
        waitForAppContent()

        val navigationTags = listOf(
            "nav_home",
            "nav_dictionary",
            "nav_question",
            "nav_dashboard"
        )

        navigationTags.forEach { tag ->
            composeTestRule
                .onNodeWithTag(tag)
                .assertExists()
                .assertIsEnabled()
                .performClick()

            composeTestRule.waitForIdle()
            composeTestRule.onRoot().assertExists()
        }
    }

    @Test
    fun appDoesNotCrash_withBasicUserInteractions() {
        waitForAppContent()

        repeat(3) {
            composeTestRule.onNodeWithTag("nav_question").performClick()
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("nav_home").performClick()
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("nav_dictionary").performClick()
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("nav_dashboard").performClick()
            composeTestRule.waitForIdle()
        }

        composeTestRule.onRoot().assertExists()
    }
}
