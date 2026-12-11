package com.example.nethackseer.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.nethackseer.data.local.AppDatabase
import com.example.nethackseer.data.local.entity.DungeonFeatureEntity
import com.example.nethackseer.data.local.entity.ItemEntity
import com.example.nethackseer.data.local.entity.MonsterEntity
import com.example.nethackseer.data.local.entity.RoleEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.time.Duration.Companion.seconds

// runs on Android device
@RunWith(AndroidJUnit4::class)
class DatabasePopulationTest {

    private lateinit var database: AppDatabase
    private lateinit var monsters: List<MonsterEntity>
    private lateinit var items: List<ItemEntity>
    private lateinit var dungeonFeatures: List<DungeonFeatureEntity>
    private lateinit var roles: List<RoleEntity>

    @Before
    fun setUp() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val scope = CoroutineScope(Dispatchers.IO)
        database = AppDatabase.getDatabase(context, scope)

        // Wait for population to complete from assets
        withTimeout(10.seconds) {
            monsters = database.monsterDao().getAll().first { it.isNotEmpty() }
            items = database.itemDao().getAll().first { it.isNotEmpty() }
            dungeonFeatures = database.dungeonFeatureDao().getAll().first { it.isNotEmpty() }
            roles = database.roleDao().getAll().first { it.isNotEmpty() }
        }
    }

    // Verifies monsters and items tables are populated from asset JSON files
    @Test
    fun databasePopulation_onOpen_tablesNotEmpty() {
        assertTrue("Monsters table should not be empty", monsters.isNotEmpty())
        assertTrue("Items table should not be empty", items.isNotEmpty())
    }

    // Verifies pre-seeded database contains sample unique monster Croesus
    @Test
    fun databasePopulation_monsters_containsCroesus() {
        val croesus = monsters.find { it.name.equals("Croesus", ignoreCase = true) }
        assertNotNull("Croesus monster should exist in database", croesus)
    }

    // Verifies pre-seeded database contains gendered monster names for gnome ruler
    @Test
    fun databasePopulation_gnomeRuler_containsGenderedNames() {
        val gnomeRuler = monsters.find { it.name.equals("gnome ruler", ignoreCase = true) }
        assertNotNull("gnome ruler monster should exist in database", gnomeRuler)
        assertEquals("gnome king", gnomeRuler?.maleName)
        assertEquals("gnome queen", gnomeRuler?.femaleName)
    }

    // Verifies pre-seeded database contains sample iconic item Amulet of Yendor
    @Test
    fun databasePopulation_items_containsAmuletOfYendor() {
        val amulet = items.find { it.name.contains("Amulet of Yendor", ignoreCase = true) }
        assertNotNull("Amulet of Yendor item should exist in database", amulet)
    }

    // verifies pre-seeded database contains dungeon features from dungeon500.json
    @Test
    fun databasePopulation_dungeonFeatures_containsAltarAndTraps() {
        assertEquals(37, dungeonFeatures.size)
        assertNotNull(dungeonFeatures.find { it.name == "altar" && it.category == "furniture" })
        assertNotNull(dungeonFeatures.find { it.name == "arrow trap" && it.category == "trap" })
    }

    // verifies pre-seeded database contains all 13 roles from roles500.json
    @Test
    fun databasePopulation_roles_containsAllThirteenRoles() {
        assertEquals(13, roles.size)
        assertNotNull(roles.find { it.name == "Archeologist" && it.code == "Arc" })
        assertNotNull(roles.find { it.name == "Wizard" && it.code == "Wiz" })
    }
}
