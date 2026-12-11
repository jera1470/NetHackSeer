package com.example.nethackseer.navigation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.nethackseer.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * End-to-end black-box Compose UI tests for category navigation,
 * TypeList filtering, detail screen transitions, and backstack popping.
 */
@RunWith(AndroidJUnit4::class)
class NavigationUiTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    // Verifies clicking Monsters category opens TypeList and top bar Back returns Home
    @Test
    fun monstersCategory_opensListAndBackButtonReturnsHome() {
        composeTestRule.onNodeWithText("Monsters").performClick()

        composeTestRule.waitUntil(timeoutMillis = 10_000) {
            composeTestRule.onAllNodesWithText("Search Monsters...").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithText("Monsters").assertIsDisplayed()
        composeTestRule.onNodeWithText("Search Monsters...").assertIsDisplayed()

        composeTestRule.onNodeWithContentDescription("Back").performClick()
        composeTestRule.onNodeWithText("NetHackSeer").assertIsDisplayed()
    }

    // Verifies clicking Items category opens TypeList and renders item entries
    @Test
    fun itemsCategory_opensListAndDisplaysItems() {
        composeTestRule.onNodeWithText("Items").performClick()

        composeTestRule.waitUntil(timeoutMillis = 10_000) {
            composeTestRule.onAllNodesWithText("Search Items...").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithText("Items").assertIsDisplayed()

        composeTestRule.onNodeWithContentDescription("Back").performClick()
        composeTestRule.onNodeWithText("NetHackSeer").assertIsDisplayed()
    }

    // Verifies Properties category -> DetailScreen navigation and Back button return
    // this is my example of AAA testing to get the idea of it
    @Test
    fun propertiesCategory_opensListAndNavigatesToDetail() {
        // arrange
        composeTestRule.onNodeWithText("Properties").performClick()
        composeTestRule.waitUntil(timeoutMillis = 10_000) {
            composeTestRule.onAllNodesWithText("Search Properties...").fetchSemanticsNodes().isNotEmpty()
        }

        // act
        composeTestRule.onAllNodes(hasSetTextAction()).onLast().performTextInput("bark")
        Espresso.closeSoftKeyboard()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule
                .onAllNodes(hasText("bark") and hasClickAction() and !hasSetTextAction())
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeTestRule
            .onNode(hasText("bark") and hasClickAction() and !hasSetTextAction())
            .performClick()

        // assert
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithText("Description").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithText("Sound").assertIsDisplayed()
        composeTestRule.onNodeWithText("The monster barks, and may howl on a full moon.").assertIsDisplayed()

        composeTestRule.onNodeWithContentDescription("Back").performClick()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithText("Properties").fetchSemanticsNodes().isNotEmpty()
        }
    }

    // verifies Dungeon Features category -> DetailScreen navigation and Back button return
    @Test
    fun dungeonFeaturesCategory_opensListAndNavigatesToDetail() {
        composeTestRule.onNodeWithText("Dungeon Features").performClick()
        composeTestRule.waitUntil(timeoutMillis = 10_000) {
            composeTestRule.onAllNodesWithText("Search Dungeon Features...").fetchSemanticsNodes().isNotEmpty()
        }

        composeTestRule.onAllNodes(hasSetTextAction()).onLast().performTextInput("altar")
        Espresso.closeSoftKeyboard()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule
                .onAllNodes(hasText("altar") and hasClickAction() and !hasSetTextAction())
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeTestRule
            .onNode(hasText("altar") and hasClickAction() and !hasSetTextAction())
            .performClick()

        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithText("Furniture").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithText("Furniture").assertIsDisplayed()
        composeTestRule.onNodeWithText("Details coming soon.").assertIsDisplayed()

        composeTestRule.onNodeWithContentDescription("Back").performClick()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithText("Dungeon Features").fetchSemanticsNodes().isNotEmpty()
        }
    }

    // verifies navigating to an entity with a slash in its name (pool / moat) does not crash
    @Test
    fun dungeonFeaturesCategory_poolSlashMoat_navigatesSafelyToDetail() {
        composeTestRule.onNodeWithText("Dungeon Features").performClick()
        composeTestRule.waitUntil(timeoutMillis = 10_000) {
            composeTestRule.onAllNodesWithText("Search Dungeon Features...").fetchSemanticsNodes().isNotEmpty()
        }

        composeTestRule.onAllNodes(hasSetTextAction()).onLast().performTextInput("pool")
        Espresso.closeSoftKeyboard()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule
                .onAllNodes(hasText("pool / moat") and hasClickAction() and !hasSetTextAction())
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeTestRule
            .onNode(hasText("pool / moat") and hasClickAction() and !hasSetTextAction())
            .performClick()

        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithText("Terrain").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithText("Pool / moat").assertIsDisplayed()
        composeTestRule.onNodeWithText("Terrain").assertIsDisplayed()
    }

    // verifies Roles category -> DetailScreen navigation and Back button return
    @Test
    fun rolesCategory_opensListAndNavigatesToDetail() {
        composeTestRule.onNodeWithText("Roles").performClick()
        composeTestRule.waitUntil(timeoutMillis = 10_000) {
            composeTestRule.onAllNodesWithText("Search Roles...").fetchSemanticsNodes().isNotEmpty()
        }

        composeTestRule.onAllNodes(hasSetTextAction()).onLast().performTextInput("Archeologist")
        Espresso.closeSoftKeyboard()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule
                .onAllNodes(hasText("Archeologist") and hasClickAction() and !hasSetTextAction())
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeTestRule
            .onNode(hasText("Archeologist") and hasClickAction() and !hasSetTextAction())
            .performClick()

        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithText("Lawful, Neutral").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithText("Lawful, Neutral").assertIsDisplayed()
        composeTestRule.onNodeWithText("Details coming soon.").assertIsDisplayed()

        composeTestRule.onNodeWithContentDescription("Back").performClick()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithText("Roles").fetchSemanticsNodes().isNotEmpty()
        }
    }

    // Verifies Artifacts category -> DetailScreen navigation and system backstack popping
    @Test
    fun artifactsCategory_navigatesToDetailAndSystemBackPopsStack() {
        composeTestRule.onNodeWithText("Artifacts").performClick()

        composeTestRule.waitUntil(timeoutMillis = 10_000) {
            composeTestRule.onAllNodesWithText("Excalibur").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithText("Excalibur").performClick()

        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithText("Wielded Properties").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithText("Wielded Properties").assertIsDisplayed()

        // System back button pops DetailScreen back to Artifacts TypeList
        Espresso.pressBack()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithText("Search Artifacts...").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithText("Artifacts").assertIsDisplayed()

        // System back button pops Artifacts TypeList back to HomeScreen
        Espresso.pressBack()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithText("NetHackSeer").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithText("NetHackSeer").assertIsDisplayed()
    }

    // Verifies TypeList displays empty state message when filter query has no matches
    @Test
    fun typeList_invalidFilterDisplaysEmptyStateMessage() {
        val invalidFilter = "zzzznotfound"
        composeTestRule.onNodeWithText("Artifacts").performClick()

        composeTestRule.waitUntil(timeoutMillis = 10_000) {
            composeTestRule.onAllNodesWithText("Search Artifacts...").fetchSemanticsNodes().isNotEmpty()
        }

        composeTestRule.onAllNodes(hasSetTextAction()).onLast().performTextInput(invalidFilter)

        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule
                .onAllNodesWithText("No Artifacts found matching \"$invalidFilter\"")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeTestRule.onNodeWithText("No Artifacts found matching \"$invalidFilter\"").assertIsDisplayed()
    }
}
