package com.example.game

import androidx.compose.runtime.Immutable

@Immutable
data class Vec2(val x: Float, val y: Float) {
    fun distanceTo(other: Vec2): Float {
        val dx = x - other.x
        val dy = y - other.y
        return kotlin.math.sqrt(dx * dx + dy * dy)
    }
}

enum class Level4Branch(
    val id: String,
    val displayName: String,
    val shortLabel: String,
    val summary: String,
    val cost: Int
) {
    // Chili
    CHILI_RING("chili_ring", "Ring Beam", "RING", "Constant ramping single-target beam", 170),
    CHILI_FLAMES("chili_flames", "Inferno Flames", "FLAMES", "Multi-target flame bursts with Burn", 175),
    // Pizza
    PIZZA_SLICES("pizza_slices", "8-Slice Shrapnel", "SLICES", "Launches 8 slices radially at 2x range", 185),
    PIZZA_TRIPLE_CHEESE("pizza_triple_cheese", "Triple Cheese", "CHEESE", "Sticky zone freezes 0.2s & slows 2s", 175),
    // Ice Cream
    ICE_FREEZER("ice_freezer", "Deep Freezer", "FREEZE", "Slows & damages ALL foes in range", 170),
    ICE_MELT("ice_melt", "Melted Spill", "MELT", "Enemies slide backwards on path", 185),
    // Oven
    OVEN_BOWS("oven_bows", "Ginger Archers", "BOWS", "Soldiers gain bows to hit flying foes", 165),
    OVEN_ARMOUR("oven_armour", "Sugar Armour", "ARMOUR", "Huge HP & block strength (ground)", 165),
    // Cheese
    CHEESE_BLUE_MOLD("cheese_blue_mold", "Blue Mold", "MOLD", "Sends foes to start once + bonus dmg", 180),
    CHEESE_CHARCUTERIE("cheese_charcuterie", "Charcuterie", "PACIFY", "Slow 0-dmg hit removes HP loss at gate", 180),
    // Kebabs
    KEBAB_SKEWER("kebab_skewer", "Giant Skewer", "SKEWER", "Instakills <45% HP or deals 45% max HP", 190),
    KEBAB_FLAME_GRILL("kebab_flame_grill", "Flame Grill", "GRILL", "Spikes more foes faster + 3s Burn", 180),
    // Soup
    SOUP_CHOWDER("soup_chowder", "Thick Chowder", "CHOWDER", "Longer ground +45% dmg taken", 180),
    SOUP_SPILL("soup_spill", "Boiling Spill", "SPILL", "Path puddle burns, slows & ramps dmg", 185),
    // Alcohol
    ALCOHOL_MATES("alcohol_mates", "Pub Mates", "MATES", "No HP drain + throws cans at air foes", 195),
    ALCOHOL_ALCOHOLISM("alcohol_alcoholism", "Wild Binge", "BINGE", "Fast HP drain, massive dmg & spreads", 190),
    // Shellfish
    SHELLFISH_ROTTEN("shellfish_rotten", "Rotten Tide", "ROTTEN", "Hits ALL in range every 0.5s", 195),
    SHELLFISH_LOBSTER("shellfish_lobster", "Giant Lobster", "LOBSTER", "High-HP AoE path guardian respawns", 210)
}

enum class TowerTargetMode {
    AIR_AND_GROUND_FRONT,
    GROUND_ONLY_FRONT,
    AIR_FIRST_THEN_GROUND,
    AIR_ONLY_FRONT
}

enum class TowerType(
    val displayName: String,
    val shortName: String,
    val roleLabel: String,
    val baseCost: Int,
    val upgradeCostLv2: Int,
    val upgradeCostLv3: Int,
    val targetMode: TowerTargetMode,
    val branchA: Level4Branch,
    val branchB: Level4Branch,
    val unlockStarCost: Int = 0
) {
    CHILI(
        displayName = "Chili",
        shortName = "CHILI",
        roleLabel = "All • Front",
        baseCost = 70,
        upgradeCostLv2 = 95,
        upgradeCostLv3 = 135,
        targetMode = TowerTargetMode.AIR_AND_GROUND_FRONT,
        branchA = Level4Branch.CHILI_RING,
        branchB = Level4Branch.CHILI_FLAMES,
        unlockStarCost = 0
    ),
    PIZZA(
        displayName = "Pizza",
        shortName = "PIZZA",
        roleLabel = "Ground AoE",
        baseCost = 95,
        upgradeCostLv2 = 120,
        upgradeCostLv3 = 155,
        targetMode = TowerTargetMode.GROUND_ONLY_FRONT,
        branchA = Level4Branch.PIZZA_SLICES,
        branchB = Level4Branch.PIZZA_TRIPLE_CHEESE,
        unlockStarCost = 0
    ),
    ICE_CREAM(
        displayName = "Ice Cream",
        shortName = "ICE",
        roleLabel = "Air First!",
        baseCost = 85,
        upgradeCostLv2 = 105,
        upgradeCostLv3 = 140,
        targetMode = TowerTargetMode.AIR_FIRST_THEN_GROUND,
        branchA = Level4Branch.ICE_FREEZER,
        branchB = Level4Branch.ICE_MELT,
        unlockStarCost = 0
    ),
    OVEN(
        displayName = "Oven",
        shortName = "OVEN",
        roleLabel = "Soldiers",
        baseCost = 90,
        upgradeCostLv2 = 115,
        upgradeCostLv3 = 150,
        targetMode = TowerTargetMode.GROUND_ONLY_FRONT,
        branchA = Level4Branch.OVEN_BOWS,
        branchB = Level4Branch.OVEN_ARMOUR,
        unlockStarCost = 0
    ),
    CHEESE(
        displayName = "Cheese",
        shortName = "CHEESE",
        roleLabel = "Fear AoE",
        baseCost = 100,
        upgradeCostLv2 = 125,
        upgradeCostLv3 = 160,
        targetMode = TowerTargetMode.AIR_AND_GROUND_FRONT,
        branchA = Level4Branch.CHEESE_BLUE_MOLD,
        branchB = Level4Branch.CHEESE_CHARCUTERIE,
        unlockStarCost = 1
    ),
    KEBABS(
        displayName = "Kebabs",
        shortName = "KEBAB",
        roleLabel = "Spike Stun",
        baseCost = 95,
        upgradeCostLv2 = 120,
        upgradeCostLv3 = 155,
        targetMode = TowerTargetMode.GROUND_ONLY_FRONT,
        branchA = Level4Branch.KEBAB_SKEWER,
        branchB = Level4Branch.KEBAB_FLAME_GRILL,
        unlockStarCost = 2
    ),
    SOUP(
        displayName = "Soup",
        shortName = "SOUP",
        roleLabel = "Ground Air",
        baseCost = 90,
        upgradeCostLv2 = 110,
        upgradeCostLv3 = 145,
        targetMode = TowerTargetMode.AIR_ONLY_FRONT,
        branchA = Level4Branch.SOUP_CHOWDER,
        branchB = Level4Branch.SOUP_SPILL,
        unlockStarCost = 2
    ),
    ALCOHOL(
        displayName = "Alcohol",
        shortName = "BREW",
        roleLabel = "Turn Ally",
        baseCost = 115,
        upgradeCostLv2 = 140,
        upgradeCostLv3 = 175,
        targetMode = TowerTargetMode.GROUND_ONLY_FRONT,
        branchA = Level4Branch.ALCOHOL_MATES,
        branchB = Level4Branch.ALCOHOL_ALCOHOLISM,
        unlockStarCost = 3
    ),
    SHELLFISH(
        displayName = "Shellfish",
        shortName = "SHELL",
        roleLabel = "Instakill",
        baseCost = 125,
        upgradeCostLv2 = 150,
        upgradeCostLv3 = 185,
        targetMode = TowerTargetMode.AIR_AND_GROUND_FRONT,
        branchA = Level4Branch.SHELLFISH_ROTTEN,
        branchB = Level4Branch.SHELLFISH_LOBSTER,
        unlockStarCost = 3
    );

    val canHitAir: Boolean
        get() = targetMode != TowerTargetMode.GROUND_ONLY_FRONT

    fun upgradeCostForNext(currentLevel: Int): Int? = when (currentLevel) {
        1 -> upgradeCostLv2
        2 -> upgradeCostLv3
        else -> null
    }
}

enum class TargetPriority(val label: String, val shortLabel: String) {
    FIRST("Front First", "FRONT"),
    LOWEST_HP("Lowest HP", "LOW HP"),
    HIGHEST_SPEED("Fastest", "FAST"),
    STRONGEST("Strongest", "TANK");

    fun next(): TargetPriority {
        val values = entries
        return values[(ordinal + 1) % values.size]
    }
}

enum class EnemyFamily(val label: String) {
    BUG("Pixel Bug"),
    RODENT("Rodent"),
    PASTRY("Pastry"),
    HEAVY("Kitchen Heavy"),
    BOSS("Boss")
}

enum class EnemyType(
    val displayName: String,
    val family: EnemyFamily,
    val abilityText: String,
    val baseHp: Float,
    val baseSpeed: Float,
    val kitchenDamage: Int,
    val goldReward: Int,
    val scoreReward: Int,
    val isFlying: Boolean = false,
    val isBoss: Boolean = false,
    val radius: Float = 0.026f
) {
    // --- Bug Theme (fast, swarms, ground + flying) ---
    BUG_ANT(
        "Ant Scout", EnemyFamily.BUG, "Tiny speedy swarmer that rushes in packs.",
        baseHp = 34f, baseSpeed = 0.145f, kitchenDamage = 1, goldReward = 8, scoreReward = 45, radius = 0.019f
    ),
    BUG_BEETLE(
        "Shell Beetle", EnemyFamily.BUG, "Hardened carapace absorbs early shots.",
        baseHp = 115f, baseSpeed = 0.088f, kitchenDamage = 1, goldReward = 14, scoreReward = 75, radius = 0.025f
    ),
    BUG_FLY(
        "Kitchen Fly", EnemyFamily.BUG, "Erratic fast flyer that ignores ground traps.",
        baseHp = 38f, baseSpeed = 0.165f, kitchenDamage = 1, goldReward = 10, scoreReward = 65, isFlying = true, radius = 0.021f
    ),
    BUG_WASP(
        "Pepper Wasp", EnemyFamily.BUG, "Aggressive airborne raider.",
        baseHp = 72f, baseSpeed = 0.148f, kitchenDamage = 1, goldReward = 16, scoreReward = 90, isFlying = true, radius = 0.024f
    ),
    BOSS_QUEEN_MANTIS(
        "Queen Mantis", EnemyFamily.BOSS, "Towering bug monarch. Steals 10 HP!",
        baseHp = 1150f, baseSpeed = 0.048f, kitchenDamage = 10, goldReward = 150, scoreReward = 1000, isBoss = true, radius = 0.050f
    ),

    // --- Rodent Theme (weak mice, medium slow rats, flying bats, raccoon brute) ---
    RODENT_MOUSE(
        "Tiny Mouse", EnemyFamily.RODENT, "Quick cheese thief with low health.",
        baseHp = 44f, baseSpeed = 0.138f, kitchenDamage = 1, goldReward = 10, scoreReward = 55, radius = 0.021f
    ),
    RODENT_RAT(
        "Cellar Rat", EnemyFamily.RODENT, "Sturdy slow gnawer with medium HP.",
        baseHp = 155f, baseSpeed = 0.068f, kitchenDamage = 1, goldReward = 18, scoreReward = 90, radius = 0.027f
    ),
    RODENT_BAT(
        "Pantry Bat", EnemyFamily.RODENT, "Fast fragile flyer gliding over walls.",
        baseHp = 52f, baseSpeed = 0.172f, kitchenDamage = 1, goldReward = 14, scoreReward = 80, isFlying = true, radius = 0.024f
    ),
    RODENT_RACCOON(
        "Trash Bandit", EnemyFamily.RODENT, "Chunky brute hauling stolen recipes (2 HP).",
        baseHp = 280f, baseSpeed = 0.058f, kitchenDamage = 2, goldReward = 32, scoreReward = 175, radius = 0.032f
    ),
    BOSS_RAT_KING(
        "The Rat King", EnemyFamily.BOSS, "Crowned rodent juggernaut. Steals 10 HP!",
        baseHp = 1550f, baseSpeed = 0.045f, kitchenDamage = 10, goldReward = 190, scoreReward = 1250, isBoss = true, radius = 0.052f
    ),

    // --- Pastry & Heavy Kitchen Theme ---
    JELLY_NIBBLER(
        "Jelly Nibbler", EnemyFamily.PASTRY, "Bouncy gelatin monster with balanced stats.",
        baseHp = 68f, baseSpeed = 0.098f, kitchenDamage = 1, goldReward = 14, scoreReward = 65, radius = 0.025f
    ),
    SUGAR_SPRINTER(
        "Sugar Sprinter", EnemyFamily.PASTRY, "Hyper frosted cupcake racing the track.",
        baseHp = 54f, baseSpeed = 0.168f, kitchenDamage = 1, goldReward = 16, scoreReward = 85, radius = 0.022f
    ),
    CROISSANT_FLYER(
        "Flying Croissant", EnemyFamily.PASTRY, "Flaky winged pastry immune to ground AoE.",
        baseHp = 84f, baseSpeed = 0.128f, kitchenDamage = 1, goldReward = 20, scoreReward = 110, isFlying = true, radius = 0.027f
    ),
    BURRITO_BRUTE(
        "Burrito Brute", EnemyFamily.HEAVY, "Heavy wrapped tank costing 2 Kitchen HP.",
        baseHp = 225f, baseSpeed = 0.068f, kitchenDamage = 2, goldReward = 28, scoreReward = 155, radius = 0.032f
    ),
    IRON_POT_KNIGHT(
        "Iron Pot Tank", EnemyFamily.HEAVY, "Cast-iron armored knight costing 2 HP.",
        baseHp = 350f, baseSpeed = 0.054f, kitchenDamage = 2, goldReward = 38, scoreReward = 215, radius = 0.035f
    ),
    BOSS_GLUTTON(
        "King Glutton", EnemyFamily.BOSS, "Berry jelly titan with golden crown (10 HP).",
        baseHp = 1650f, baseSpeed = 0.044f, kitchenDamage = 10, goldReward = 180, scoreReward = 1200, isBoss = true, radius = 0.053f
    ),
    BOSS_DEEPFRYER(
        "Baron Deepfryer", EnemyFamily.BOSS, "Sizzling iron boss leaving heat waves (10 HP).",
        baseHp = 2100f, baseSpeed = 0.046f, kitchenDamage = 10, goldReward = 220, scoreReward = 1500, isBoss = true, radius = 0.054f
    ),
    BOSS_DONUT(
        "Donut Tyrant", EnemyFamily.BOSS, "Supreme frosted glaze monarch (10 HP).",
        baseHp = 2600f, baseSpeed = 0.048f, kitchenDamage = 10, goldReward = 270, scoreReward = 1900, isBoss = true, radius = 0.056f
    )
}

@Immutable
data class TowerPad(val id: Int, val position: Vec2)

@Immutable
data class TowerEntity(
    val padId: Int,
    val position: Vec2,
    val type: TowerType,
    val level: Int = 1,
    val branch: Level4Branch? = null,
    val priority: TargetPriority = TargetPriority.FIRST,
    val cooldownTimer: Float = 0f,
    val spawnTimer: Float = 0f,
    val aimAngle: Float = 0f,
    val recoil: Float = 0f,
    val totalSpent: Int = type.baseCost,
    val beamTargetId: Long? = null,
    val beamRampTime: Float = 0f,
    val cheeseAffectedEnemyIds: Set<Long> = emptySet(),
    val lobsterAlive: Boolean = false
)

enum class AllyKind {
    GINGERBREAD,
    GINGER_ARCHER,
    GINGER_ARMOUR,
    SOUS_CHEF,
    LOBSTER,
    DRUNK_ENEMY,
    MATE_ALLY
}

@Immutable
data class AllyEntity(
    val id: Long,
    val ownerPadId: Int,
    val kind: AllyKind,
    val position: Vec2,
    val homePosition: Vec2,
    val hp: Float,
    val maxHp: Float,
    val damage: Float,
    val attackCooldown: Float = 0f,
    val attackInterval: Float = 0.75f,
    val hpDrainPerSec: Float = 0f,
    val canHitAir: Boolean = false,
    val isAoe: Boolean = false,
    val spreadDrunk: Boolean = false,
    val blockedEnemyId: Long? = null,
    val facingRight: Boolean = true,
    val swingAnim: Float = 0f
)

@Immutable
data class EnemyEntity(
    val id: Long,
    val type: EnemyType,
    val pathIndex: Int, // Which path lane (0 or 1) this enemy follows
    val hp: Float,
    val maxHp: Float,
    val waypointIndex: Int,
    val segmentProgress: Float,
    val distanceTraveled: Float,
    val position: Vec2,
    val slowTimer: Float = 0f,
    val slowFactor: Float = 1f,
    val burnTimer: Float = 0f,
    val burnDps: Float = 0f,
    val burnStacks: Int = 0,
    val stunTimer: Float = 0f,
    val fearTimer: Float = 0f,
    val slideBackTimer: Float = 0f,
    val groundedTimer: Float = 0f,
    val vulnBonus: Float = 0f, // Extra damage taken while grounded by Chowder
    val pacified: Boolean = false, // Hit by Charcuterie -> 0 Kitchen HP damage!
    val hitFlash: Float = 0f,
    val bobPhase: Float = 0f,
    val blockedByAllyId: Long? = null
)

@Immutable
data class ProjectileEntity(
    val id: Long,
    val from: Vec2,
    val position: Vec2,
    val targetId: Long,
    val targetFallback: Vec2,
    val velocityOverride: Vec2? = null, // Used for 8 radial pizza shrapnel slices!
    val lifeRemaining: Float = 3f,
    val speed: Float,
    val damage: Float,
    val towerType: TowerType,
    val branch: Level4Branch? = null,
    val level: Int,
    val splashRadius: Float,
    val appliesSlow: Boolean = false,
    val slowFactor: Float = 0.65f,
    val appliesBurn: Boolean = false,
    val isShrapnel: Boolean = false,
    val ownerPadId: Int = -1
)

enum class GroundZoneKind {
    HOT_SAUCE,
    TRIPLE_CHEESE,
    MELTED_ICE,
    SOUP_SPILL
}

@Immutable
data class GroundZone(
    val id: Long,
    val kind: GroundZoneKind,
    val position: Vec2,
    val radius: Float,
    val elapsed: Float,
    val duration: Float
)

@Immutable
data class EffectEntity(
    val id: Long,
    val kind: EffectKind,
    val position: Vec2,
    val radius: Float,
    val elapsed: Float,
    val duration: Float,
    val text: String = "",
    val angle: Float = 0f
)

enum class EffectKind {
    SPLASH_RING,
    FROST_NOVA,
    GARLIC_WAVE,
    DRAGON_BEAM,
    KEBAB_SPIKE,
    SKEWER_LINE,
    FLOATING_TEXT,
    HIT_SPARK,
    GATE_DAMAGE,
    INSTAKILL_FLASH
}

@Immutable
data class HeroEntity(
    val position: Vec2,
    val targetPosition: Vec2,
    val skinId: String,
    val abilityId: String,
    val autoAttackEnabled: Boolean = true,
    val attackCooldown: Float = 0f,
    val skillCooldown: Float = 0f,
    val skillMaxCooldown: Float = 16f,
    val swingAnim: Float = 0f,
    val walkPhase: Float = 0f,
    val facingRight: Boolean = true,
    val energyDrinkActive: Boolean = false,
    val smokeBreakActive: Boolean = false
)

@Immutable
data class WaveSpawnGroup(
    val type: EnemyType,
    val count: Int,
    val interval: Float,
    val delayBefore: Float = 0f,
    val laneIndex: Int = 0
)

@Immutable
data class WaveDefinition(
    val waveNumber: Int,
    val title: String,
    val groups: List<WaveSpawnGroup>,
    val bonusGold: Int = 38,
    val autoNextSeconds: Float = 22f
)

@Immutable
data class StageDefinition(
    val id: String,
    val index: Int,
    val name: String,
    val subtitle: String,
    val themeId: String,
    val startingGold: Int,
    val paths: List<List<Vec2>>,
    val pads: List<TowerPad>,
    val waves: List<WaveDefinition>,
    val landmarks: List<MapLandmark> = emptyList(),
    val hpMultiplier: Float = 1f,
    val speedMultiplier: Float = 1f,
    val cigWinReward: Int = 28,
    val isDaily: Boolean = false,
    val isBossStage: Boolean = false,
    val chapter: String = "Act 1 • Garden Picnic",
    val isEndless: Boolean = false
)

@Immutable
data class KitchenPower(
    val id: String,
    val name: String,
    val description: String,
    val cigCost: Int,
    val isActiveSpell: Boolean
)

@Immutable
data class HeroSkin(
    val id: String,
    val name: String,
    val subtitle: String,
    val starCost: Int,
    val unlockStageId: String? = null,
    val unlockLabel: String = ""
)

@Immutable
data class HeroAbility(
    val id: String,
    val name: String,
    val description: String,
    val cooldown: Float
)

@Immutable
data class PerkItem(
    val id: String,
    val name: String,
    val description: String,
    val starCost: Int,
    val maxLevel: Int = 2
)

@Immutable
data class LeaderboardEntry(
    val rank: Int,
    val chefName: String,
    val score: Int,
    val stars: Int,
    val stageLabel: String,
    val isPlayer: Boolean = false
)

@Immutable
data class DailyChallengeInfo(
    val dateKey: String,
    val title: String,
    val modifierText: String,
    val stage: StageDefinition,
    val bonusStars: Int
)

enum class GamePhase {
    PREP,
    PLAYING,
    PAUSED,
    VICTORY,
    DEFEAT
}

@Immutable
data class GameUiState(
    val stage: StageDefinition,
    val phase: GamePhase = GamePhase.PREP,
    val kitchenHp: Int = 20,
    val maxKitchenHp: Int = 20,
    val shieldHp: Int = 0,
    val gold: Int = 240,
    val score: Int = 0,
    val waveIndex: Int = 0,
    val totalWaves: Int = 6,
    val waveActive: Boolean = false,
    val canCallWaveEarly: Boolean = false,
    val nextWaveCountdown: Float = 0f,
    val nextWaveTotalSeconds: Float = 0f,
    val earlyWaveBonusGold: Int = 35,
    val gameSpeed: Float = 1f,
    val hotSauceCooldown: Float = 0f,
    val hotSauceMaxCooldown: Float = 14f,
    val isTargetingHotSauce: Boolean = false,
    val isHeroSelected: Boolean = false,
    val selectedPadId: Int? = null,
    val towers: List<TowerEntity> = emptyList(),
    val allies: List<AllyEntity> = emptyList(),
    val enemies: List<EnemyEntity> = emptyList(),
    val projectiles: List<ProjectileEntity> = emptyList(),
    val groundZones: List<GroundZone> = emptyList(),
    val effects: List<EffectEntity> = emptyList(),
    val hero: HeroEntity,
    val equippedPowers: List<String> = emptyList(),
    val burntToastUsed: Boolean = false,
    val smokeBreakUsed: Boolean = false,
    val starsEarned: Int = 0,
    val cigsEarned: Int = 0,
    val enemiesDefeated: Int = 0,
    val bossIncomingBanner: String? = null,
    val statusToast: String? = null,
    val introDialogue: List<DialogueLine> = emptyList(),
    val isFinalTwistOpen: Boolean = false
)

@Immutable
data class PlayerProgress(
    val totalStars: Int = 4,
    val spentStars: Int = 0,
    val cigs: Int = 25,
    val unlockedTowers: Set<String> = setOf("CHILI", "PIZZA", "ICE_CREAM", "OVEN"),
    val unlockedPowers: Set<String> = emptySet(),
    val equippedPowers: List<String> = emptyList(), // Max 3 brought into each battle!
    val discoveredEnemies: Set<String> = setOf("BUG_ANT", "BUG_BEETLE", "BUG_FLY", "RODENT_MOUSE"),
    val stageBestStars: Map<String, Int> = emptyMap(),
    val perkLevels: Map<String, Int> = emptyMap(),
    val unlockedSkins: Set<String> = setOf("act1_picnic", "classic_toque"),
    val selectedSkinId: String = "act1_picnic",
    val selectedAbilityId: String = "spatula_slam",
    val completedDailyKeys: Set<String> = emptySet(),
    val bestScore: Int = 0,
    val playerRuns: List<LeaderboardEntry> = emptyList(),
    val chefName: String = "Chef You",
    val hasSeenIntro: Boolean = false,
    val hasSeenEnding: Boolean = false,
    val endlessBestWaves: Map<String, Int> = emptyMap()
) {
    val availableStars: Int get() = (totalStars - spentStars).coerceAtLeast(0)
}
