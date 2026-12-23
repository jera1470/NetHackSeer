package com.example.nethackseer.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.nethackseer.data.NetHackRepository
import com.example.nethackseer.data.local.ObjectReferenceLoader
import com.example.nethackseer.data.local.entity.ArtifactEntity
import com.example.nethackseer.data.local.entity.DungeonFeatureEntity
import com.example.nethackseer.data.local.entity.ItemEntity
import com.example.nethackseer.data.local.entity.MonsterEntity
import com.example.nethackseer.data.local.entity.PropertyEntity
import com.example.nethackseer.data.local.entity.RoleEntity
import com.example.nethackseer.data.local.extensions.*
import com.example.nethackseer.data.model.ObjectReferenceData
import com.example.nethackseer.ui.utils.formatArtifactProperty
import com.example.nethackseer.ui.utils.formatItemProperty
import com.example.nethackseer.ui.utils.getSymbolDisplayName
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class IntrinsicChance(
    val name: String,
    val chanceText: String
)

data class MonsterDetails(
    val name: String,
    val symbol: String,
    val color: String,
    val difficulty: Int,
    val levelText: String,
    val ac: Int,
    val mr: Int,
    val speedSlow: Int,
    val speedBase: Int,
    val speedFast: Int,
    val weight: Int,
    val nutrition: Int,
    val size: String,
    val alignmentText: String,
    val baseExp: Int,
    val resistances: List<String>,
    val specialEffects: List<String>,
    val conferredIntrinsics: List<IntrinsicChance>,
    val attacks: List<String>,
    val propertyBulletPoints: List<String>,
    val maleName: String? = null,
    val femaleName: String? = null,
    val isMindFlayer: Boolean = false,
    val isGiant: Boolean = false,
    val giantChanceText: String = ""
)

data class ItemDetails(
    val name: String,
    val description: String?,
    val material: String,
    val weight: Int,
    val value: Int,
    val symbol: String,
    val color: String,
    val propertyIds: List<String>,
    val ac: String?,
    val mc: Int?,
    val nutrition: Int?,
    val damageSmall: String?,
    val damageLarge: String?,
    val charge: Boolean,
    val magic: Boolean,
    val subCategory: String,
    val headerSubtitle: String = "",
    val probabilityText: String? = null,
    val delay: Int? = null,
    val delayLabel: String = "Delay",
    val hitBonus: Int? = null,
    val spellLevel: Int? = null,
    val zapDirectionText: String? = null,
    val conferredProperties: List<String> = emptyList(),
    val capabilities: List<String> = emptyList(),
    val summary: String = "",
    val effects: List<String> = emptyList(),
    val referenceData: ObjectReferenceData? = null
)

data class ArtifactDetails(
    val name: String,
    val baseItem: String,
    val alignment: String,
    val role: String? = null,
    val wieldedProperties: List<String> = emptyList(),
    val carriedProperties: List<String> = emptyList(),
    val attackToHitBonus: String? = null,
    val attackModifier: String? = null,
    val attackTypeModifier: String? = null,
    val damageTarget: String? = null,
    val invokedPower: String? = null,
    val specialEffects: List<String> = emptyList(),
    val symbol: String = "WEAPON_CLASS",
    val color: String = "HI_METAL"
)

data class PropertyDetails(
    val name: String,
    val description: String,
    val summary: String,
    val type: String
)

data class DungeonFeatureDetails(
    val name: String,
    val category: String,
    val symbol: String,
    val color: String,
    val summary: String,
    val description: String,
    val effects: List<String> = emptyList()
)

data class RoleDetails(
    val name: String,
    val code: String,
    val symbol: String,
    val color: String,
    val alignments: List<String>,
    val races: List<String>,
    val questArtifact: String,
    val summary: String,
    val description: String,
    val notes: List<String> = emptyList()
)

sealed class EntityUiState {
    object Loading : EntityUiState()
    data class MonsterSuccess(val monsterDetails: MonsterDetails) : EntityUiState()
    data class ItemSuccess(val itemDetails: ItemDetails) : EntityUiState()
    data class ArtifactSuccess(val artifactDetails: ArtifactDetails) : EntityUiState()
    data class PropertySuccess(val propertyDetails: PropertyDetails) : EntityUiState()
    data class DungeonFeatureSuccess(val dungeonFeatureDetails: DungeonFeatureDetails) : EntityUiState()
    data class RoleSuccess(val roleDetails: RoleDetails) : EntityUiState()
    data class Error(val message: String) : EntityUiState()
}

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: NetHackRepository,
    private val referenceDataProvider: (String) -> ObjectReferenceData? = { null }
) : ViewModel() {

    private val entityId: String = savedStateHandle.get<String>("entityId") ?: "Unknown"

    private val _uiState = MutableStateFlow<EntityUiState>(EntityUiState.Loading)
    val uiState: StateFlow<EntityUiState> = _uiState.asStateFlow()

    init {
        loadEntity()
    }

    private fun loadEntity() {
        if (entityId == "Unknown") {
            _uiState.value = EntityUiState.Error("Entity ID missing")
            return
        }

        viewModelScope.launch {
            // monster code
            val monster = repository.getMonsterByName(entityId).first()
            if (monster != null) {
                // Collect all flag IDs
                val flagIds = mutableListOf<String>()
                if (monster.m1Flags != "0") flagIds.addAll(monster.m1Flags.split("|").map { it.trim() })
                if (monster.m2Flags != "0") flagIds.addAll(monster.m2Flags.split("|").map { it.trim() })
                if (monster.m3Flags != "0") flagIds.addAll(monster.m3Flags.split("|").map { it.trim() })
                if (monster.genoFlags != "0") flagIds.addAll(monster.genoFlags.split("|").map { it.trim() })

                // Add attack and damage types to fetch readable names
                monster.activeAttacks.forEach {
                    flagIds.add(it.type)
                    if (it.damageType != "AD_NONE") {
                        flagIds.add(it.damageType)
                    }
                }
                
                val properties = if (flagIds.isNotEmpty()) {
                    repository.getPropertiesByIds(flagIds).first()
                } else {
                    emptyList()
                }

                _uiState.value = EntityUiState.MonsterSuccess(mapToMonsterDetails(monster, properties))
                return@launch
            }

            // item code
            val item = repository.getItemByName(entityId).first()
            if (item != null) {
                _uiState.value = EntityUiState.ItemSuccess(mapToItemDetails(item))
                return@launch
            }

            // artifact code
            val artifact = repository.getArtifactByName(entityId).first()
            if (artifact != null) {
                val baseItem = repository.getItemByName(artifact.baseItem).first()
                _uiState.value = EntityUiState.ArtifactSuccess(mapToArtifactDetails(artifact, baseItem))
                return@launch
            }

            // property code
            val property = repository.getPropertyByName(entityId).first()
            if (property != null) {
                _uiState.value = EntityUiState.PropertySuccess(mapToPropertyDetails(property))
                return@launch
            }

            // dungeon feature code
            val dungeonFeature = repository.getDungeonFeatureByName(entityId).first()
            if (dungeonFeature != null) {
                _uiState.value = EntityUiState.DungeonFeatureSuccess(mapToDungeonFeatureDetails(dungeonFeature))
                return@launch
            }

            // role code
            val role = repository.getRoleByName(entityId).first()
            if (role != null) {
                _uiState.value = EntityUiState.RoleSuccess(mapToRoleDetails(role))
                return@launch
            }

            _uiState.value = EntityUiState.Error("Entity '$entityId' not found")
        }
    }

    private fun mapToMonsterDetails(monster: MonsterEntity, properties: List<PropertyEntity>): MonsterDetails {
        val mlevel = monster.level
        val levelText = if (mlevel > 49) {
            val hp = 2 * (mlevel - 6)
            "${hp / 4} ($mlevel)"
        } else {
            "$mlevel"
        }

        val mmove = monster.moveRate
        val slow = if (mmove < 12) (2 * mmove + 1) / 3 else 4 + (mmove / 3)
        val fast = (4 * mmove + 2) / 3

        val size = monster.size.removePrefix("MZ_").lowercase().replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }

        val alignmentText = when {
            monster.alignment == -128 -> "Unaligned"
            monster.alignment == 0 -> "0 (Neutral)"
            monster.alignment > 0 -> "${monster.alignment} (Lawful)"
            else -> "${monster.alignment} (Chaotic)"
        }

        val baseExp = calculateExperience(monster)

        val resistancesList = if (monster.resistances == "0") {
            listOf("None")
        } else {
            monster.resistances.split("|").map {
                when (val id = it.trim()) {
                    "MR_ELEC" -> "Shock"
                    "MR_DISINT" -> "Disintegrate"
                    else -> id.removePrefix("MR_").lowercase()
                        .replaceFirstChar { char -> if (char.isLowerCase()) char.titlecase() else char.toString() }
                }
            }
        }

        // conferred intrinsics and special effects logic
        val baseConferred = MonsterData.getResolvedConferredResistances(monster)
        val specialEffects = MonsterData.getEatingSpecialEffects(monster, baseConferred)

        val isGiant = monster.isGiant
        val isMindFlayer = monster.isMindFlayer
        
        val poolMultiplier = if (isMindFlayer) 2L else 1L
        val poolSize = baseConferred.size + (if (isGiant) 1 else 0)
        val giantFailMultiplier = if (isGiant && baseConferred.isEmpty()) 2L else 1L
        val finalDenomBase = poolSize.toLong() * poolMultiplier * giantFailMultiplier

        var giantChanceText = ""
        if (isGiant) {
            val common = getGcd(1, finalDenomBase)
            val dNum = 1 / common
            val dDen = finalDenomBase / common
            val perc = ((dNum.toDouble() / dDen.toDouble()) * 100.0).toInt()
            giantChanceText = "($perc%)"
        }

        val conferredIntrinsics = baseConferred.map { id ->
            val isBeeOrScorpion = monster.name.contains("killer bee", ignoreCase = true) || monster.name.contains("scorpion", ignoreCase = true)
            val [num, den] = when {
                id.contains("TELEPATHY", ignoreCase = true) -> 1L to 1L
                id.contains("TELEPORT", ignoreCase = true) && !id.contains(
                    "CONTROL",
                    ignoreCase = true
                ) ->
                    monster.level.toLong().coerceAtMost(10L) to 10L

                id.contains("TELEPORT", ignoreCase = true) && id.contains(
                    "CONTROL",
                    ignoreCase = true
                ) ->
                    monster.level.toLong().coerceAtMost(12L) to 12L

                id.contains("POISON", ignoreCase = true) && isBeeOrScorpion ->
                    (monster.level.toLong() + 5).coerceAtMost(20L) to 20L

                id.contains("ACID", ignoreCase = true) -> {
                    val lvl = monster.level.toLong()
                    if (lvl >= 3) 1L to 1L
                    else (18 * lvl - lvl * lvl) to 45L
                }

                id.contains("STONE", ignoreCase = true) -> {
                    val lvl = monster.level.toLong()
                    if (lvl >= 6) 1L to 1L
                    else (21 * lvl - lvl * lvl) to 90L
                }

                else -> monster.level.toLong().coerceAtMost(15L) to 15L
            }

            val finalDen = finalDenomBase * den
            val common = getGcd(num, finalDen)
            val displayNum = num / common
            val displayDen = finalDen / common
            val totalChanceExact = (displayNum.toDouble() / displayDen.toDouble()) * 100.0
            val percentage = totalChanceExact.toInt().coerceIn(0, 100)
            val prefix =
                if (totalChanceExact > percentage.toDouble() && percentage < 100) "~" else ""

            var name = when (id) {
                "MR_ELEC" -> "Shock"
                "MR_DISINT" -> "Disintegrate"
                else -> id.removePrefix("MR_").lowercase().replace("_", " ")
                    .replaceFirstChar { char -> if (char.isLowerCase()) char.titlecase() else char.toString() }
            }
            if (id.contains("ACID") || id.contains("STONE")) {
                name += " (3-18 turns)"
            }
            IntrinsicChance(name, "($prefix$percentage%)")
        }

        val attacksFormatted = monster.activeAttacks.map { attack ->
            val typeName = properties.find { it.id == attack.type }?.name
                ?: attack.type.removePrefix("AT_").lowercase().replace("_", " ")
            val damageName = if (attack.damageType == "AD_NONE") {
                ""
            } else {
                properties.find { it.id == attack.damageType }?.name
                    ?: attack.damageType.removePrefix("AD_").lowercase().replace("_", " ")
            }
            val diceString = if (attack.diceCount == 0 && attack.diceSides == 0) {
                ""
            } else {
                "${attack.diceCount}d${attack.diceSides} "
            }
            "• ${typeName.replaceFirstChar { it.uppercase() }} $diceString$damageName".trimEnd()
        }

        val propertyBulletPoints = mutableListOf<String>()
        val m1Properties = properties.filter { it.id.startsWith("M1_") }
        val otherProperties = properties.filter { 
            it.id.startsWith("M2_") || 
            it.id.startsWith("M3_") || 
            it.id.startsWith("G_") 
        }
        val isInediate = monster.isInediate
        
        m1Properties.forEach { prop -> propertyBulletPoints.add(prop.summary.ifEmpty { prop.description }) }
        if (isInediate) propertyBulletPoints.add("does not need to eat.")
        otherProperties.forEach { prop -> propertyBulletPoints.add(prop.summary.ifEmpty { prop.description }) }

        return MonsterDetails(
            name = monster.name,
            symbol = monster.symbol,
            color = monster.color,
            difficulty = monster.difficulty,
            levelText = levelText,
            ac = monster.ac,
            mr = monster.mr,
            speedSlow = slow,
            speedBase = mmove,
            speedFast = fast,
            weight = monster.weight,
            nutrition = monster.nutritionValue,
            size = size,
            alignmentText = alignmentText,
            baseExp = baseExp,
            resistances = resistancesList,
            specialEffects = specialEffects,
            conferredIntrinsics = conferredIntrinsics,
            attacks = attacksFormatted,
            propertyBulletPoints = propertyBulletPoints,
            maleName = monster.maleName,
            femaleName = monster.femaleName,
            isMindFlayer = isMindFlayer,
            isGiant = isGiant,
            giantChanceText = giantChanceText
        )
    }

    private fun mapToItemDetails(item: ItemEntity): ItemDetails {
        val acText = "${item.ac}"

        val damageSmall = item.smallDamage.takeIf { it.isNotEmpty() && it != "0" }
        val damageLarge = item.largeDamage.takeIf { it.isNotEmpty() && it != "0" }

        val categoryDisplayName = getSymbolDisplayName(item.symbol)
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }

        val formattedSubCategory = if (item.subCategory != "0" && item.subCategory.isNotEmpty() && item.subCategory != "P_NONE") {
            item.subCategory
                .removePrefix("-P_")
                .removePrefix("P_")
                .removePrefix("ARM_")
                .lowercase()
                .replace("_", " ") // e.g. P_PICK_AXE -> pick axe
                .replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
        } else null

        val isArmor = item.symbol == "ARMOR_CLASS" || item.subCategory.startsWith("ARM_")
        val subCategoryLabel = if (isArmor) "Slot" else "Skill"

        val headerSubtitle = buildString {
            append(categoryDisplayName)
            if (formattedSubCategory != null && !formattedSubCategory.equals(categoryDisplayName, ignoreCase = true)) {
                append("  |  $subCategoryLabel: $formattedSubCategory")
            }
        }

        val probabilityText = if (item.probability > 0) {
            val perc = item.probability / 10.0
            "$perc%"
        } else null

        val zapDirectionText = when (item.zapDirection) {
            "RAY" -> "Beam / Ray"
            "IMMEDIATE" -> "Immediate"
            "NODIR" -> "No Direction"
            else -> if (item.zapDirection != "0" && item.zapDirection.isNotEmpty()) item.zapDirection else null
        }

        val delayLabel = when (item.symbol) {
            "ARMOR_CLASS" -> "Equip Delay"
            "FOOD_CLASS" -> "Eat Time"
            "TOOL_CLASS" -> "Use Delay"
            "SPBOOK_CLASS" -> "Read Time"
            else -> "Delay"
        }

        val conferredProperties = if (item.property != "0" && item.property.isNotEmpty() && item.property != "null") {
            item.property.split("|").map { formatItemProperty(it.trim()) }
        } else {
            emptyList()
        }

        val capabilities = mutableListOf<String>()
        if (item.magicItem) capabilities.add("Magical item")
        if (item.charge) {
            val chargeLabel = if (item.symbol in setOf("WEAPON_CLASS", "ARMOR_CLASS", "RING_CLASS")) {
                "Enchantable"
            } else {
                "Chargeable"
            }
            capabilities.add(chargeLabel)
        }
        if (item.merge) capabilities.add("Stackable")
        if (item.unique) capabilities.add("Unique")
        if (item.tough) capabilities.add("Immune to destruction")
        if (item.notWish) capabilities.add("Cannot be wished for")

        val formattedMaterial = if (item.material.isNotEmpty() && item.material != "0") {
            item.material.lowercase().replace("_", " ").replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
        } else "Unknown"

        return ItemDetails(
            name = item.name,
            description = item.description,
            material = formattedMaterial,
            weight = item.weight,
            value = item.value,
            symbol = item.symbol,
            color = item.color,
            propertyIds = if (item.property != "0") item.property.split("|").map { it.trim() } else emptyList(),
            ac = acText,
            mc = if (item.magicCancellation > 0) item.magicCancellation else null,
            nutrition = if (item.nutrition > 0) item.nutrition else null,
            damageSmall = damageSmall,
            damageLarge = damageLarge,
            charge = item.charge,
            magic = item.magicItem,
            subCategory = item.subCategory,
            headerSubtitle = headerSubtitle,
            probabilityText = probabilityText,
            delay = if (item.delay > 0) item.delay else null,
            delayLabel = delayLabel,
            hitBonus = if (
                item.hitBonus != 0 ||
                item.symbol == "WEAPON_CLASS" ||
                (item.subCategory != "P_NONE" && (item.subCategory.startsWith("P_") || item.subCategory.startsWith("-P_")))
            ) item.hitBonus else null,
            spellLevel = if (item.spellLevel > 0) item.spellLevel else null,
            zapDirectionText = zapDirectionText,
            conferredProperties = conferredProperties,
            capabilities = capabilities,
            summary = item.summary.orEmpty(),
            effects = if (item.effects.isNotBlank()) {
                item.effects.split("|").map { it.trim() }.filter { it.isNotEmpty() }
            } else {
                emptyList()
            },
            referenceData = referenceDataProvider(item.name)
        )
    }

    private fun mapToPropertyDetails(property: PropertyEntity): PropertyDetails {
        return PropertyDetails(
            name = property.name,
            description = property.description,
            summary = property.summary,
            type = property.type
        )
    }

    private fun getGcd(a: Long, b: Long): Long = if (b == 0L) a else getGcd(b, a % b)

    private fun calculateExperience(monster: MonsterEntity): Int {
        if (monster.name.equals("mail daemon", ignoreCase = true)) return 1

        var level = monster.level
        if (level > 49) {
            val hp = 2 * (level - 6)
            level = hp / 4
        }

        var tmp = 1 + level * level

        val ac = monster.ac
        if (ac < 3) {
            tmp += (7 - ac) * (if (ac < 0) 2 else 1)
        }

        if (monster.moveRate > 12) {
            tmp += if (monster.moveRate > 18) 5 else 3
        }

        val lowAttackTypes = setOf("AT_ANY", "AT_NONE", "AT_CLAW", "AT_BITE", "AT_KICK", "AT_BUTT")
        monster.activeAttacks.forEach { attack ->
            if (!lowAttackTypes.contains(attack.type)) {
                tmp += when (attack.type) {
                    "AT_WEAP" -> 5
                    "AT_MAGC" -> 10
                    else -> 3
                }
            }
        }

        val elementalDamageTypes = setOf(
            "AD_MAGM", "AD_FIRE", "AD_COLD", "AD_SLEE",
            "AD_DISN", "AD_ELEC", "AD_DRST", "AD_ACID", "AD_SPC1"
        )
        monster.activeAttacks.forEach { attack ->
            val adtyp = attack.damageType
            if (elementalDamageTypes.contains(adtyp)) {
                tmp += 2 * level
            } else if (adtyp == "AD_DRLI" || adtyp == "AD_STON" || adtyp == "AD_SLIM") {
                tmp += 50
            } else if (adtyp != "AD_PHYS" && adtyp != "AD_NONE") {
                tmp += level
            }

            if (attack.diceCount * attack.diceSides > 23) {
                tmp += level
            }

            if (adtyp == "AD_WRAP" && monster.symbol == "S_EEL") {
                tmp += 1000
            }
        }

        if (monster.isExtraNasty ||
            monster.isLord ||
            monster.isPrince ||
            monster.symbol == "S_DEMON") {
            tmp += 7 * level
        }

        if (level > 8) {
            tmp += 50
        }

        return tmp
    }

    private fun mapToArtifactDetails(artifact: ArtifactEntity, baseItem: ItemEntity?): ArtifactDetails {
        val wielded =
            if (artifact.wieldedProperties.isNotEmpty() && artifact.wieldedProperties != "0") {
            artifact.wieldedProperties.split("|").map {
                formatArtifactProperty(it.trim())
            }
        } else {
            emptyList()
        }

        val carried = if (artifact.carriedProperties.isNotEmpty() && artifact.carriedProperties != "0") {
            artifact.carriedProperties.split("|").map {
                formatArtifactProperty(it.trim())
            }
        } else {
            emptyList()
        }

        val formattedAttackType = when (artifact.attackTypeModifier) {
            "AD_PHYS" -> "Physical"
            "AD_DRLI" -> "Drain life"
            "AD_FIRE" -> "Fire"
            "AD_COLD" -> "Cold"
            "AD_ELEC" -> "Shock"
            "AD_MAGM" -> "Magic missile"
            null, "0", "AD_NONE" -> null
            else -> artifact.attackTypeModifier.removePrefix("AD_").lowercase().replace("_", " ")
                .replaceFirstChar {
                    if (it.isLowerCase())
                        it.titlecase()
                    else
                        it.toString()
                }
        }

        val formattedInvoked = when (artifact.invokedPower) {
            "LEV_TELE" -> "Levitate / Teleport"
            null, "0" -> null
            else -> artifact.invokedPower.lowercase().replace("_", " ")
                .replaceFirstChar {
                    if (it.isLowerCase())
                        it.titlecase()
                    else
                        it.toString() }
        }

        val specialEffects = if (artifact.specialEffects.isNotEmpty()) {
            artifact.specialEffects.split("|").map { it.trim() }.filter { it.isNotEmpty() }
        } else {
            emptyList()
        }

        return ArtifactDetails(
            name = artifact.name,
            baseItem = artifact.baseItem,
            alignment = artifact.alignment,
            role = artifact.role,
            wieldedProperties = wielded,
            carriedProperties = carried,
            attackToHitBonus = artifact.attackToHitBonus,
            attackModifier = artifact.attackModifier,
            attackTypeModifier = formattedAttackType,
            damageTarget = artifact.damageTarget,
            invokedPower = formattedInvoked,
            specialEffects = specialEffects,
            symbol = baseItem?.symbol ?: "WEAPON_CLASS",
            color = baseItem?.color ?: "HI_METAL"
        )
    }

    private fun mapToDungeonFeatureDetails(feature: DungeonFeatureEntity): DungeonFeatureDetails {
        val effectsList = if (feature.effects.isNotBlank()) {
            feature.effects.split("|").map { it.trim() }.filter { it.isNotEmpty() }
        } else {
            emptyList()
        }

        return DungeonFeatureDetails(
            name = feature.name,
            category = feature.category,
            symbol = feature.symbol,
            color = feature.color,
            summary = feature.summary,
            description = feature.description,
            effects = effectsList
        )
    }

    private fun mapToRoleDetails(role: RoleEntity): RoleDetails {
        fun splitPipe(raw: String): List<String> =
            if (raw.isNotBlank()) raw.split("|").map { it.trim() }.filter { it.isNotEmpty() } else emptyList()

        return RoleDetails(
            name = role.name,
            code = role.code,
            symbol = role.symbol,
            color = role.color,
            alignments = splitPipe(role.alignments),
            races = splitPipe(role.races),
            questArtifact = role.questArtifact,
            summary = role.summary,
            description = role.description,
            notes = splitPipe(role.notes)
        )
    }

    // factory for creating the viewmodel with repository
    companion object {
        fun Factory(repository: NetHackRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(
                    modelClass: Class<T>,
                    extras: CreationExtras
                ): T {
                    val savedStateHandle = extras.createSavedStateHandle()
                    val app = extras[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                    val provider: (String) -> ObjectReferenceData? = { name ->
                        app?.let { ObjectReferenceLoader.getForItem(it, name) }
                    }
                    return DetailViewModel(savedStateHandle, repository, provider) as T
                }
            }
    }
}
