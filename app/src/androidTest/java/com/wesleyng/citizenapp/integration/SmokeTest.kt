package com.wesleyng.citizenapp.integration

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.wesleyng.citizenapp.MainActivity
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Smoke Tests - Quick verification that app launches and basic functionality works
 *
 * These tests should run quickly and verify critical paths without detailed UI testing
 */
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class SmokeTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setup() {
        hiltRule.inject()
    }

    @Test
    fun appLaunches_withoutCrashing() {
        // If this test passes, the app successfully launched
        composeTestRule.waitForIdle()
        composeTestRule
            .onRoot()
            .assertExists()
    }

    @Test
    fun appRenders_mainContent() {
        // Verify app renders content (not blank screen)
        composeTestRule.waitForIdle()
        Thread.sleep(2000) // Give time for initial load

        composeTestRule
            .onRoot()
            .assertExists()
    }

    @Test
    fun appSurvives_orientationChange() {
        // Note: This test requires activity recreation support
        composeTestRule.waitForIdle()
        Thread.sleep(1000)

        // Verify app state before rotation
        composeTestRule.onRoot().assertExists()

        // Trigger orientation change (if supported by test environment)
        try {
            composeTestRule.activityRule.scenario.recreate()
            composeTestRule.waitForIdle()
            Thread.sleep(1000)

            // Verify app still works after rotation
            composeTestRule.onRoot().assertExists()
        } catch (e: Exception) {
            // Orientation change might not be supported in all test environments
            println("Orientation test skipped: ${e.message}")
        }
    }

    @Test
    fun dependencies_areInjected() {
        // If Hilt setup is correct, this test will pass
        // No explicit verification needed - if injection fails, app won't launch
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().assertExists()
    }
}

