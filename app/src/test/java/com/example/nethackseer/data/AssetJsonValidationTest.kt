package com.example.nethackseer.data

import com.google.gson.JsonParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

// Runs locally as a unit test
class AssetJsonValidationTest {

    private fun getAssetFile(relativePath: String): File {
        val candidate1 = File("src/main/assets/$relativePath")
        if (candidate1.exists()) return candidate1

        val candidate2 = File("app/src/main/assets/$relativePath")
        if (candidate2.exists()) return candidate2

        throw AssertionError("Asset file not found at src/main/assets/$relativePath or app/src/main/assets/$relativePath")
    }

    // Check if monsters500.json exists, is a valid array, and has valid monster fields
    @Test
    fun monsters500Json_schema_isValid() {
        val file = getAssetFile("nethack_data/nethack500/monsters500.json")
        assertTrue("monsters500.json should exist", file.exists())

        val jsonText = file.readText()
        val jsonElement = JsonParser.parseString(jsonText)
        assertTrue("monsters500.json root should be a JSON array", jsonElement.isJsonArray)

        val jsonArray = jsonElement.asJsonArray
        assertTrue("monsters500.json should contain monster entries", jsonArray.size() > 0)

        for (element in jsonArray) {
            val obj = element.asJsonObject
            assertTrue("Monster entry should have name", obj.has("name") && !obj["name"].asString.isNullOrBlank())
            assertTrue("Monster entry should have symbol", obj.has("symbol"))
            assertTrue("Monster entry should have attacks", obj.has("attacks") && obj["attacks"].isJsonArray)
            assertTrue("Monster entry should have level_details", obj.has("level_details") && obj["level_details"].isJsonObject)
            assertTrue("Monster entry should have size_details", obj.has("size_details") && obj["size_details"].isJsonObject)
        }
    }

    // Check if gendered monster names (e.g. gnome ruler) exist in monsters500.json
    @Test
    fun monsters500Json_gnomeRuler_containsGenderedNames() {
        val file = getAssetFile("nethack_data/nethack500/monsters500.json")
        val jsonText = file.readText()
        val jsonArray = JsonParser.parseString(jsonText).asJsonArray

        val gnomeRuler = jsonArray.find { it.asJsonObject["name"].asString == "gnome ruler" }?.asJsonObject
        assertNotNull("gnome ruler should exist in monsters500.json", gnomeRuler)
        assertEquals("gnome king", gnomeRuler?.get("male_name")?.asString)
        assertEquals("gnome queen", gnomeRuler?.get("female_name")?.asString)
    }

    // Check if objects500.json exists, is a valid array, and has valid item fields
    @Test
    fun objects500Json_schema_isValid() {
        val file = getAssetFile("nethack_data/nethack500/objects500.json")
        assertTrue("objects500.json should exist", file.exists())

        val jsonText = file.readText()
        val jsonElement = JsonParser.parseString(jsonText)
        assertTrue("objects500.json root should be a JSON array", jsonElement.isJsonArray)

        val jsonArray = jsonElement.asJsonArray
        assertTrue("objects500.json should contain item entries", jsonArray.size() > 0)

        for (element in jsonArray) {
            val obj = element.asJsonObject
            assertTrue("Item entry should have name", obj.has("name") && !obj["name"].asString.isNullOrBlank())
            assertTrue("Item entry should have symbol", obj.has("symbol"))
            assertTrue("Item entry should have description", obj.has("description"))
            assertTrue("Item entry should have smallDamage", obj.has("smallDamage") && !obj["smallDamage"].asString.isNullOrBlank())
            assertTrue("Item entry should have largeDamage", obj.has("largeDamage") && !obj["largeDamage"].asString.isNullOrBlank())
            if (obj.has("summary") && !obj["summary"].isJsonNull) {
                assertTrue("Item summary should not be blank", !obj["summary"].asString.isNullOrBlank())
            }
            if (obj.has("effects") && !obj["effects"].isJsonNull) {
                assertTrue("Item effects should be a JSON array", obj["effects"].isJsonArray)
                for (effect in obj["effects"].asJsonArray) {
                    assertTrue("Item effect entry should not be blank", !effect.asString.isNullOrBlank())
                }
            }
        }
    }

    // Check if properties.json exists, is a valid array, and has valid property fields
    @Test
    fun propertiesJson_schema_isValid() {
        val file = getAssetFile("nethack_data/properties.json")
        assertTrue("properties.json should exist", file.exists())

        val jsonText = file.readText()
        val jsonElement = JsonParser.parseString(jsonText)
        assertTrue("properties.json root should be a JSON array", jsonElement.isJsonArray)

        val jsonArray = jsonElement.asJsonArray
        assertTrue("properties.json should contain property entries", jsonArray.size() > 0)

        for (element in jsonArray) {
            val obj = element.asJsonObject
            assertTrue("Property entry should have id", obj.has("id") && !obj["id"].asString.isNullOrBlank())
            assertTrue("Property entry should have name", obj.has("name"))
        }
    }

    // Check if artifact500.json exists, is a valid array of 33 artifacts, and has valid fields
    @Test
    fun artifact500Json_schema_isValid() {
        val file = getAssetFile("nethack_data/nethack500/artifact500.json")
        assertTrue("artifact500.json should exist", file.exists())

        val jsonText = file.readText()
        val jsonElement = JsonParser.parseString(jsonText)
        assertTrue("artifact500.json root should be a JSON array", jsonElement.isJsonArray)

        val jsonArray = jsonElement.asJsonArray
        assertEquals("artifact500.json must contain exactly 33 artifacts", 33, jsonArray.size())

        for (element in jsonArray) {
            val obj = element.asJsonObject
            assertTrue("Artifact should have name", obj.has("name") && !obj["name"].asString.isNullOrBlank())
            assertTrue("Artifact should have baseItem", obj.has("baseItem") && !obj["baseItem"].asString.isNullOrBlank())
            assertTrue("Artifact should have alignment", obj.has("alignment"))
            assertTrue("Artifact should have wieldedProperties array", obj.has("wieldedProperties") && obj["wieldedProperties"].isJsonArray)
            assertTrue("Artifact should have carriedProperties array", obj.has("carriedProperties") && obj["carriedProperties"].isJsonArray)
            assertTrue("Artifact should have specialEffects array", obj.has("specialEffects") && obj["specialEffects"].isJsonArray)
        }
    }

    // Check if dungeon500.json exists, is a valid array, and has valid feature fields
    @Test
    fun dungeon500Json_schema_isValid() {
        // Arrange
        val file = getAssetFile("nethack_data/nethack500/dungeon500.json")
        assertTrue("dungeon500.json should exist", file.exists())

        // Act
        val jsonText = file.readText()
        val jsonElement = JsonParser.parseString(jsonText)

        // Assert
        assertTrue("dungeon500.json root should be a JSON array", jsonElement.isJsonArray)
        val jsonArray = jsonElement.asJsonArray
        assertTrue("dungeon500.json should contain dungeon feature entries", jsonArray.size() >= 37)

        val allowedCategories = setOf("furniture", "terrain", "trap")
        for (element in jsonArray) {
            val obj = element.asJsonObject
            assertTrue("Entry should have name", obj.has("name") && !obj["name"].asString.isNullOrBlank())
            assertTrue("Entry should have valid category", obj.has("category") && obj["category"].asString in allowedCategories)
            assertTrue("Entry should have symbol", obj.has("symbol") && !obj["symbol"].asString.isNullOrBlank())
            assertTrue("Entry should have color", obj.has("color") && !obj["color"].asString.isNullOrBlank())
            assertTrue("Entry should have summary", obj.has("summary"))
            assertTrue("Entry should have description", obj.has("description"))
            assertTrue("Entry should have effects array", obj.has("effects") && obj["effects"].isJsonArray)
        }
    }

    // checks if roles500.json exists, has all 13 roles, and has valid boilerplate fields
    @Test
    fun roles500Json_schema_isValid() {
        val file = getAssetFile("nethack_data/nethack500/roles500.json")
        assertTrue("roles500.json should exist", file.exists())

        val jsonText = file.readText()
        val jsonElement = JsonParser.parseString(jsonText)
        assertTrue("roles500.json root should be a JSON array", jsonElement.isJsonArray)

        val jsonArray = jsonElement.asJsonArray
        assertEquals("roles500.json must contain all 13 roles", 13, jsonArray.size())

        for (element in jsonArray) {
            val obj = element.asJsonObject
            assertTrue("Role should have name", obj.has("name") && !obj["name"].asString.isNullOrBlank())
            assertTrue("Role should have code", obj.has("code") && !obj["code"].asString.isNullOrBlank())
            assertTrue("Role should have symbol", obj.has("symbol") && !obj["symbol"].asString.isNullOrBlank())
            assertTrue("Role should have color", obj.has("color") && !obj["color"].asString.isNullOrBlank())
            assertTrue("Role should have alignments array", obj.has("alignments") && obj["alignments"].isJsonArray)
            assertTrue("Role should have races array", obj.has("races") && obj["races"].isJsonArray)
            assertTrue("Role should have questArtifact", obj.has("questArtifact") && !obj["questArtifact"].asString.isNullOrBlank())
            assertTrue("Role should have summary", obj.has("summary"))
            assertTrue("Role should have description", obj.has("description"))
            assertTrue("Role should have notes array", obj.has("notes") && obj["notes"].isJsonArray)
        }
    }
}
