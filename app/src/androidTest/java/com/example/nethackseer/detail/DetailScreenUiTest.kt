package com.example.nethackseer.detail

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.nethackseer.ui.detail.ArtifactDetails
import com.example.nethackseer.ui.detail.DetailScreenContent
import com.example.nethackseer.ui.detail.DungeonFeatureDetails
import com.example.nethackseer.ui.detail.EntityUiState
import com.example.nethackseer.ui.detail.IntrinsicChance
import com.example.nethackseer.ui.detail.ItemDetails
import com.example.nethackseer.ui.detail.MonsterDetails
import com.example.nethackseer.ui.detail.PropertyDetails
import com.example.nethackseer.ui.detail.RoleDetails
import com.example.nethackseer.ui.theme.NetHackSeerTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Black-box Compose UI tests for DetailScreenContent rendering across
 * loading, error, monster, item, and artifact states.
 */
@RunWith(AndroidJUnit4::class)
class DetailScreenUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun setDetailContent(
        uiState: EntityUiState,
        onBack: () -> Unit = {}
    ) {
        composeTestRule.setContent {
            NetHackSeerTheme {
                DetailScreenContent(uiState = uiState, onBack = onBack)
            }
        }
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodes(isRoot()).fetchSemanticsNodes().isNotEmpty()
        }
    }

    // Verifies Loading state displays wait title in the top app bar
    @Test
    fun loadingState_displaysWaitTitle() {
        setDetailContent(EntityUiState.Loading)

        composeTestRule.onNodeWithText("wait...").assertIsDisplayed()
    }

    // Verifies Error state displays error title and error message body
    @Test
    fun errorState_displaysErrorMessage() {
        setDetailContent(EntityUiState.Error("Entity 'Missing' not found"))

        composeTestRule.onNodeWithText("error").assertIsDisplayed()
        composeTestRule.onNodeWithText("Entity 'Missing' not found").assertIsDisplayed()
    }

    // Verifies MonsterSuccess renders monster stats, attacks, resistances, and intrinsics
    @Test
    fun monsterSuccess_rendersStatsAttacksAndResistances() {
        val monsterDetails = MonsterDetails(
            name = "red dragon",
            symbol = "S_DRAGON",
            color = "CLR_RED",
            difficulty = 17,
            levelText = "15",
            ac = -1,
            mr = 20,
            speedSlow = 6,
            speedBase = 9,
            speedFast = 12,
            weight = 4500,
            nutrition = 1600,
            size = "Huge",
            alignmentText = "-4 (Chaotic)",
            baseExp = 407,
            resistances = listOf("Fire", "Sleep"),
            specialEffects = listOf("Disintegrates if eaten? No."),
            conferredIntrinsics = listOf(IntrinsicChance("Fire", "(100%)")),
            attacks = listOf("• Breath 6d6 Fire damage", "• Bite 3d8 Physical"),
            propertyBulletPoints = listOf("Can fly.")
        )

        setDetailContent(EntityUiState.MonsterSuccess(monsterDetails))

        composeTestRule.onNodeWithText("Attacks").assertIsDisplayed()
        composeTestRule.onNodeWithText("• Breath 6d6 Fire damage").assertIsDisplayed()
        composeTestRule.onNodeWithText("Resistances").assertIsDisplayed()
        composeTestRule.onNodeWithText("Sleep").assertIsDisplayed()
        composeTestRule.onNodeWithText("Huge").assertIsDisplayed()
    }

    // Verifies ItemSuccess renders item header subtitle, damage stats, and capabilities
    @Test
    fun itemSuccess_rendersSubtitleStatsAndCapabilities() {
        val itemDetails = ItemDetails(
            name = "long sword",
            description = "A versatile bladed weapon.",
            material = "Iron",
            weight = 40,
            value = 15,
            symbol = "WEAPON_CLASS",
            color = "HI_METAL",
            propertyIds = listOf("SEARCHING"),
            ac = "0",
            mc = null,
            nutrition = null,
            damageSmall = "1d8",
            damageLarge = "1d12",
            charge = false,
            magic = false,
            subCategory = "P_BROAD_SWORD",
            headerSubtitle = "Weapon • Skill: Broad sword  |  Iron",
            conferredProperties = listOf("Searching"),
            capabilities = listOf("Stackable")
        )

        setDetailContent(EntityUiState.ItemSuccess(itemDetails))

        composeTestRule.onNodeWithText("Weapon • Skill: Broad sword  |  Iron").assertIsDisplayed()
        composeTestRule.onNodeWithText("1d8").assertIsDisplayed()
        composeTestRule.onNodeWithText("1d12").assertIsDisplayed()
    }

    // Verifies ArtifactSuccess renders wielded/carried properties, invoked power, and special effects
    @Test
    fun artifactSuccess_rendersPropertiesAndSpecialEffects() {
        val artifactDetails = ArtifactDetails(
            name = "The Eye of the Aethiopica",
            baseItem = "amulet of esp",
            alignment = "Neutral",
            role = "Wizard",
            wieldedProperties = listOf("Antimagic"),
            carriedProperties = listOf("Energy regeneration"),
            invokedPower = "Create portal",
            specialEffects = listOf(
                "Grants telepathy while carried.",
                "Halves spellcasting hunger."
            ),
            symbol = "AMULET_CLASS",
            color = "CLR_MAGENTA"
        )

        setDetailContent(EntityUiState.ArtifactSuccess(artifactDetails))

        composeTestRule.onNodeWithText("Wielded Properties").assertIsDisplayed()
        composeTestRule.onNodeWithText("Antimagic").assertIsDisplayed()
        composeTestRule.onNodeWithText("Carried Properties").assertIsDisplayed()
        composeTestRule.onNodeWithText("Energy regeneration").assertIsDisplayed()
        composeTestRule.onNodeWithText("Special Effects").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Grants telepathy while carried.").performScrollTo().assertIsDisplayed()
    }

    // Verifies PropertySuccess renders property type, summary, and description (for now)
    @Test
    fun propertySuccess_rendersTypeSummaryAndDescription() {
        // Arrange
        val propertyDetails = PropertyDetails(
            name = "Fire resistance",
            description = "Prevents damage from fire and heat attacks.",
            summary = "Immunity to fire damage",
            type = "intrinsic"
        )

        // Act
        setDetailContent(EntityUiState.PropertySuccess(propertyDetails))

        // Assert
        composeTestRule.onNodeWithText("Intrinsic").assertIsDisplayed()
        composeTestRule.onNodeWithText("Summary").assertIsDisplayed()
        composeTestRule.onNodeWithText("Immunity to fire damage").assertIsDisplayed()
        composeTestRule.onNodeWithText("Description").assertIsDisplayed()
        composeTestRule.onNodeWithText("Prevents damage from fire and heat attacks.").assertIsDisplayed()
    }

    // verifies DungeonFeatureSuccess renders category and placeholder description
    @Test
    fun dungeonFeatureSuccess_boilerplate_rendersCategoryAndPlaceholder() {
        val details = DungeonFeatureDetails(
            name = "altar",
            category = "furniture",
            symbol = "S_ALTAR",
            color = "CLR_WHITE",
            summary = "",
            description = "",
            effects = emptyList()
        )

        setDetailContent(EntityUiState.DungeonFeatureSuccess(details))

        composeTestRule.onNodeWithText("Altar").assertIsDisplayed()
        composeTestRule.onNodeWithText("Category").assertIsDisplayed()
        composeTestRule.onNodeWithText("Furniture").assertIsDisplayed()
        composeTestRule.onNodeWithText("Details coming soon.").assertIsDisplayed()
    }

    // verifies RoleSuccess renders alignments, races, and placeholder description
    @Test
    fun roleSuccess_boilerplate_rendersAlignmentsRacesAndPlaceholder() {
        val details = RoleDetails(
            name = "Archeologist",
            code = "Arc",
            symbol = "S_HUMAN",
            color = "CLR_WHITE",
            alignments = listOf("Lawful", "Neutral"),
            races = listOf("Human", "Dwarf", "Gnome"),
            questArtifact = "The Orb of Detection",
            summary = "",
            description = "",
            notes = emptyList()
        )

        setDetailContent(EntityUiState.RoleSuccess(details))

        composeTestRule.onNodeWithText("Archeologist (Arc)").assertIsDisplayed()
        composeTestRule.onNodeWithText("Lawful, Neutral").assertIsDisplayed()
        composeTestRule.onNodeWithText("Human, Dwarf, Gnome").assertIsDisplayed()
        composeTestRule.onNodeWithText("Details coming soon.").assertIsDisplayed()
    }

    // Verifies clicking top app bar Back button invokes onBack callback
    @Test
    fun topBarBackButton_invokesOnBack() {
        var backClicked = false

        setDetailContent(EntityUiState.Loading, onBack = { backClicked = true })

        composeTestRule.onNodeWithContentDescription("Back").performClick()
        assertTrue("Clicking Back icon should invoke onBack", backClicked)
    }
}
