package com.example.nethackseer.data

import com.example.nethackseer.data.local.dao.ArtifactDao
import com.example.nethackseer.data.local.dao.DungeonFeatureDao
import com.example.nethackseer.data.local.dao.ItemDao
import com.example.nethackseer.data.local.dao.MonsterDao
import com.example.nethackseer.data.local.dao.PropertyDao
import com.example.nethackseer.data.local.dao.RoleDao
import com.example.nethackseer.data.local.entity.ArtifactEntity
import com.example.nethackseer.data.local.entity.DungeonFeatureEntity
import com.example.nethackseer.data.local.entity.ItemEntity
import com.example.nethackseer.data.local.entity.MonsterEntity
import com.example.nethackseer.data.local.entity.PropertyEntity
import com.example.nethackseer.data.local.entity.RoleEntity
import com.example.nethackseer.ui.components.SearchResultItem
import com.example.nethackseer.ui.utils.getDisplayChar
import com.example.nethackseer.ui.utils.getSymbolDisplayName
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class NetHackRepository(
    private val monsterDao: MonsterDao,
    private val itemDao: ItemDao,
    private val propertyDao: PropertyDao,
    private val artifactDao: ArtifactDao,
    private val dungeonFeatureDao: DungeonFeatureDao,
    private val roleDao: RoleDao
) {
    val allMonsters: Flow<List<MonsterEntity>> = monsterDao.getAll()
    val allItems: Flow<List<ItemEntity>> = itemDao.getAll()
    val allArtifacts: Flow<List<ArtifactEntity>> = artifactDao.getAll()
    val allProperties: Flow<List<PropertyEntity>> = propertyDao.getAllProperties()
    val allDungeonFeatures: Flow<List<DungeonFeatureEntity>> = dungeonFeatureDao.getAll()
    val allRoles: Flow<List<RoleEntity>> = roleDao.getAll()

    /**
     * Get all names from monsters, items, properties, artifacts, dungeon features, and roles, combined and sorted.
     */
    val allNames: Flow<List<String>> = combine(
        listOf(
            monsterDao.getAllNames(),
            itemDao.getAllNames(),
            propertyDao.getAllNames(),
            artifactDao.getAllNames(),
            dungeonFeatureDao.getAllNames(),
            roleDao.getAllNames()
        )
    ) { lists ->
        lists.flatMap { it }.sorted()
    }

    /**
     * Search for monsters, items, and artifacts matching a text query (name, gendered name, or glyph display character).
     *
     * @param query The text query to search with
     *
     * @return a Flow giving a list of SearchResultItem objects that match the query
     */
    fun searchMonstersItems(query: String): Flow<List<SearchResultItem>> = combine(
        allMonsters,
        allItems,
        allArtifacts,
        allDungeonFeatures,
        allRoles
    ) { monsters, items, artifacts, dungeonFeatures, roles ->
        val trimmedQuery = query.trim().lowercase()
        if (trimmedQuery.isEmpty()) {
            emptyList()
        } else {
            val itemMap = items.associateBy { it.name.lowercase() }

            val monsterResults = monsters.filter { monster ->
                monster.name.contains(trimmedQuery, ignoreCase = true) ||
                        monster.maleName?.contains(trimmedQuery, ignoreCase = true) == true ||
                        monster.femaleName?.contains(trimmedQuery, ignoreCase = true) == true ||
                        getDisplayChar(monster.symbol).equals(trimmedQuery, ignoreCase = true) ||
                        getSymbolDisplayName(monster.symbol).contains(trimmedQuery, ignoreCase = true)
            }.map { monster ->
                SearchResultItem(
                    name = monster.name,
                    category = "monster",
                    symbol = monster.symbol,
                    color = monster.color
                )
            }

            val itemResults = items.filter { item ->
                item.name.contains(trimmedQuery, ignoreCase = true) ||
                        getDisplayChar(item.symbol).equals(trimmedQuery, ignoreCase = true)
            }.map { item ->
                SearchResultItem(
                    name = item.name,
                    category = "item",
                    symbol = item.symbol,
                    color = item.color
                )
            }

            val artifactResults = artifacts.filter { artifact ->
                artifact.name.contains(trimmedQuery, ignoreCase = true) ||
                        artifact.baseItem.contains(trimmedQuery, ignoreCase = true)
            }.map { artifact ->
                val baseItem = itemMap[artifact.baseItem.lowercase()]
                SearchResultItem(
                    name = artifact.name,
                    category = "artifact",
                    symbol = baseItem?.symbol ?: "WEAPON_CLASS",
                    color = baseItem?.color ?: "HI_METAL"
                )
            }

            val dungeonFeatureResults = dungeonFeatures.filter { feature ->
                feature.name.contains(trimmedQuery, ignoreCase = true) ||
                        feature.category.contains(trimmedQuery, ignoreCase = true) ||
                        getDisplayChar(feature.symbol).equals(trimmedQuery, ignoreCase = true) ||
                        getSymbolDisplayName(feature.symbol).contains(trimmedQuery, ignoreCase = true)
            }.map { feature ->
                SearchResultItem(
                    name = feature.name,
                    category = "dungeon_feature",
                    symbol = feature.symbol,
                    color = feature.color
                )
            }

            val roleResults = roles.filter { role ->
                role.name.contains(trimmedQuery, ignoreCase = true) ||
                        role.code.equals(trimmedQuery, ignoreCase = true)
            }.map { role ->
                SearchResultItem(
                    name = role.name,
                    category = "role",
                    symbol = role.symbol,
                    color = role.color
                )
            }

            (monsterResults + itemResults + artifactResults + dungeonFeatureResults + roleResults).sortedBy { it.name }
        }
    }

    /**
     * Get a monster by name.
     */
    fun getMonsterByName(name: String): Flow<MonsterEntity?> = monsterDao.getMonsterByName(name)

    /**
     * Get an item by name.
     */
    fun getItemByName(name: String): Flow<ItemEntity?> = itemDao.getItemByName(name)

    /**
     * Get a property by name.
     */
    fun getPropertyByName(name: String): Flow<PropertyEntity?> = propertyDao.getPropertyByName(name)

    /**
     * Get an artifact by name.
     */
    fun getArtifactByName(name: String): Flow<ArtifactEntity?> = artifactDao.getArtifactByName(name)

    /**
     * Get a dungeon feature by name.
     */
    fun getDungeonFeatureByName(name: String): Flow<DungeonFeatureEntity?> =
        dungeonFeatureDao.getDungeonFeatureByName(name)

    /**
     * Get a role by name.
     */
    fun getRoleByName(name: String): Flow<RoleEntity?> = roleDao.getRoleByName(name)

    /**
     * Resolves a list of property IDs (e.g., ["M1_ANIMAL", "M1_NOHANDS"]) into full PropertyEntity objects.
     */
    fun getPropertiesByIds(ids: List<String>): Flow<List<PropertyEntity>> =
        propertyDao.getPropertiesByIds(ids)
}
