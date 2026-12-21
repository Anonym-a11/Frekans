package com.example

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<MainActivity>()

  @Test
  fun `main activity launches and displays UI`() {
    composeRule.waitUntil(timeoutMillis = 5_000) {
      composeRule.onAllNodesWithTag("signup_email_input").fetchSemanticsNodes().isNotEmpty() ||
        composeRule.onAllNodesWithTag("nav_discover").fetchSemanticsNodes().isNotEmpty()
    }
    val hasSignUp = composeRule.onAllNodesWithTag("signup_email_input").fetchSemanticsNodes().isNotEmpty()
    val hasDiscover = composeRule.onAllNodesWithTag("nav_discover").fetchSemanticsNodes().isNotEmpty()
    assertTrue("Expected either sign-up or discover screen to be visible", hasSignUp || hasDiscover)
  }
}
