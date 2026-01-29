package com.example.scicalc

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class CalculatorComposeTest {
    @get:org.junit.Rule
    val hiltRule = HiltAndroidRule(this)

    @get:org.junit.Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    @Test
    fun simpleAdditionShowsResult() {
        // Press 1 + 2 = and assert result shows 3.0
        composeRule.onNodeWithText("1").performClick()
        composeRule.onNodeWithText("+").performClick()
        composeRule.onNodeWithText("2").performClick()
        composeRule.onNodeWithText("=").performClick()

        // Wait for any async work and assert
        composeRule.waitForIdle()
        composeRule.onNodeWithText("3.0").assertExists()
    }

    @Test
    fun explainShowsConsentDialogWhenNoConsent() {
        // By default consent is not given; pressing Explain should display the consent dialog
        composeRule.onNodeWithText("Explain").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Allow AI explanations?").assertExists()
    }

    @Test
    fun explainFlowWithConsentShowsBottomSheet() {
        // Enter expression 1+2, then Press Explain -> Agree -> expect deterministic Explanation bottom sheet appears
        composeRule.onNodeWithText("1").performClick()
        composeRule.onNodeWithText("+").performClick()
        composeRule.onNodeWithText("2").performClick()

        composeRule.onNodeWithText("Explain").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("I Agree").performClick()
        composeRule.waitForIdle()

        // After agreeing, the bottom sheet with title "Explanation" should show
        composeRule.onNodeWithText("Explanation").assertExists()
        // The TestAppModule provides a fake step containing the expression and value
        composeRule.onNodeWithText("FakeStep for: 1+2").assertExists()
        composeRule.onNodeWithText("= 42").assertExists()
    }
}
