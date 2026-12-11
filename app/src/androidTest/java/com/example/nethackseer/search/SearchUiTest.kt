package com.example.nethackseer.search

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.nethackseer.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * End-to-end black-box Compose UI tests for HomeScreen search bar
 * interactions, empty/invalid query states, and result navigation.
 */
@RunWith(AndroidJUnit4::class)
class SearchUiTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    // Verifies HomeScreen displays app title, search bar placeholder, and category buttons
    @Test
    fun homeScreen_displaysTitleSearchBarAndCategories() {
        composeTestRule.onNodeWithText("NetHackSeer").assertIsDisplayed()
        composeTestRule.onNodeWithText("Search items and monsters...").assertIsDisplayed()
        composeTestRule.onNodeWithText("Items").assertIsDisplayed()
        composeTestRule.onNodeWithText("Monsters").assertIsDisplayed()
        composeTestRule.onNodeWithText("Artifacts").assertIsDisplayed()
    }

    // Verifies typing a query in the search bar displays matching results and clicking navigates to detail
    @Test
    fun searchBar_typingQueryDisplaysResultAndNavigatesToDetail() {
        composeTestRule.onNodeWithText("Search items and monsters...").performClick()
        composeTestRule.onAllNodes(hasSetTextAction()).onLast().performTextInput("Excalibur")

        composeTestRule.waitUntil(timeoutMillis = 10_000) {
            composeTestRule
                .onAllNodes(hasText("Excalibur") and hasClickAction() and !hasSetTextAction())
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        // Click the matching SearchResultRow button
        composeTestRule
            .onNode(hasText("Excalibur") and hasClickAction() and !hasSetTextAction())
            .performClick()

        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithText("Wielded Properties").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithText("Wielded Properties").assertIsDisplayed()
    }

    // Verifies searching an invalid query renders the empty results message
    @Test
    fun searchBar_invalidQueryDisplaysNoResultsMessage() {
        val invalidQuery = "xyznonexistent999"
        composeTestRule.onNodeWithText("Search items and monsters...").performClick()
        composeTestRule.onAllNodes(hasSetTextAction()).onLast().performTextInput(invalidQuery)

        composeTestRule.waitUntil(timeoutMillis = 10_000) {
            composeTestRule
                .onAllNodesWithText("No results found for \"$invalidQuery\"")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        composeTestRule.onNodeWithText("No results found for \"$invalidQuery\"").assertIsDisplayed()
    }

    // Verifies clicking the Clear search icon resets the search query
    @Test
    fun searchBar_clearButtonResetsQuery() {
        composeTestRule.onNodeWithText("Search items and monsters...").performClick()
        composeTestRule.onAllNodes(hasSetTextAction()).onLast().performTextInput("dragon")

        composeTestRule.onAllNodesWithContentDescription("Clear search").onLast().assertIsDisplayed()
        composeTestRule.onAllNodesWithContentDescription("Clear search").onLast().performClick()

        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithContentDescription("Clear search").fetchSemanticsNodes().isEmpty()
        }
    }
}
