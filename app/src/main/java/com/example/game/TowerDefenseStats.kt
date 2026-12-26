package com.example.game

import androidx.compose.runtime.Immutable

@Immutable
data class TowerStats(
    val damage: Float,
    val range: Float,
    val fireInterval: Float,
    val splashRadius: Float,
    val projectileSpeed: Float,
    val slowFactor: Float = 1f,
    val appliesBurn: Boolean = false
)

object TowerDefenseStats {

    fun statsFor(
        type: TowerType,
        level: Int,
        branch: Level4Branch? = null,
        sharpBladesLevel: Int = 0
    ): TowerStats {
        val dmgMult = 1f + (sharpBladesLevel * 0.14f)
        val raw = when (type) {
            TowerType.CHILI -> when {
                branch == Level4Branch.CHILI_RING -> TowerStats(26f, 0.31f, 0.16f, 0f, 1.4f, appliesBurn = true)
                branch == Level4Branch.CHILI_FLAMES -> TowerStats(68f, 0.31f, 0.68f, 0.085f, 0.95f, appliesBurn = true)
                level == 1 -> TowerStats(30f, 0.23f, 0.78f, 0f, 0.88f)
                level == 2 -> TowerStats(52f, 0.26f, 0.65f, 0f, 0.98f, appliesBurn = true)
                else -> TowerStats(86f, 0.29f, 0.56f, 0f, 1.08f, appliesBurn = true)
            }
            TowerType.PIZZA -> when {
                branch == Level4Branch.PIZZA_SLICES -> TowerStats(96f, 0.31f, 1.08f, 0.13f, 0.74f)
                branch == Level4Branch.PIZZA_TRIPLE_CHEESE -> TowerStats(74f, 0.30f, 1.15f, 0.14f, 0.72f, slowFactor = 0.45f)
                level == 1 -> TowerStats(28f, 0.22f, 1.42f, 0.09f, 0.60f)
                level == 2 -> TowerStats(48f, 0.25f, 1.24f, 0.115f, 0.66f)
                else -> TowerStats(72f, 0.28f, 1.10f, 0.135f, 0.70f)
            }
            TowerType.ICE_CREAM -> when {
                branch == Level4Branch.ICE_FREEZER -> TowerStats(22f, 0.29f, 0.42f, 0.29f, 1.2f, slowFactor = 0.42f)
                branch == Level4Branch.ICE_MELT -> TowerStats(44f, 0.29f, 1.10f, 0.12f, 0.80f, slowFactor = 0.55f)
                level == 1 -> TowerStats(18f, 0.23f, 0.88f, 0.065f, 0.74f, slowFactor = 0.66f)
                level == 2 -> TowerStats(32f, 0.26f, 0.75f, 0.082f, 0.82f, slowFactor = 0.54f)
                else -> TowerStats(48f, 0.28f, 0.65f, 0.095f, 0.90f, slowFactor = 0.44f)
            }
            TowerType.OVEN -> when {
                branch == Level4Branch.OVEN_BOWS -> TowerStats(28f, 0.27f, 0.65f, 0f, 1.0f)
                branch == Level4Branch.OVEN_ARMOUR -> TowerStats(36f, 0.23f, 0.78f, 0f, 1.0f)
                level == 1 -> TowerStats(16f, 0.21f, 0.85f, 0f, 1.0f)
                level == 2 -> TowerStats(24f, 0.22f, 0.78f, 0f, 1.0f)
                else -> TowerStats(34f, 0.24f, 0.72f, 0f, 1.0f)
            }
            TowerType.CHEESE -> when {
                branch == Level4Branch.CHEESE_BLUE_MOLD -> TowerStats(40f, 0.29f, 1.05f, 0.15f, 0.8f)
                branch == Level4Branch.CHEESE_CHARCUTERIE -> TowerStats(0f, 0.30f, 2.85f, 0f, 0.9f)
                level == 1 -> TowerStats(14f, 0.22f, 1.25f, 0.10f, 0.8f)
                level == 2 -> TowerStats(24f, 0.25f, 1.12f, 0.12f, 0.8f)
                else -> TowerStats(34f, 0.27f, 1.02f, 0.14f, 0.8f)
            }
            TowerType.KEBABS -> when {
                branch == Level4Branch.KEBAB_SKEWER -> TowerStats(90f, 0.30f, 1.95f, 0.06f, 1.2f)
                branch == Level4Branch.KEBAB_FLAME_GRILL -> TowerStats(68f, 0.28f, 0.72f, 0.08f, 1.2f, appliesBurn = true)
                level == 1 -> TowerStats(36f, 0.23f, 1.18f, 0f, 1.2f)
                level == 2 -> TowerStats(58f, 0.25f, 1.04f, 0f, 1.2f)
                else -> TowerStats(82f, 0.27f, 0.92f, 0f, 1.2f)
            }
            TowerType.SOUP -> when {
                branch == Level4Branch.SOUP_CHOWDER -> TowerStats(52f, 0.30f, 1.10f, 0.13f, 0.78f)
                branch == Level4Branch.SOUP_SPILL -> TowerStats(48f, 0.30f, 1.25f, 0.135f, 0.78f, appliesBurn = true)
                level == 1 -> TowerStats(22f, 0.25f, 1.35f, 0.095f, 0.76f)
                level == 2 -> TowerStats(34f, 0.27f, 1.22f, 0.11f, 0.78f)
                else -> TowerStats(46f, 0.29f, 1.12f, 0.125f, 0.80f)
            }
            TowerType.ALCOHOL -> when {
                branch == Level4Branch.ALCOHOL_MATES -> TowerStats(0f, 0.28f, 4.4f, 0f, 0.85f)
                branch == Level4Branch.ALCOHOL_ALCOHOLISM -> TowerStats(0f, 0.27f, 2.9f, 0f, 0.85f)
                level == 1 -> TowerStats(0f, 0.22f, 4.5f, 0f, 0.82f)
                level == 2 -> TowerStats(0f, 0.24f, 3.8f, 0f, 0.82f)
                else -> TowerStats(0f, 0.26f, 3.3f, 0f, 0.82f)
            }
            TowerType.SHELLFISH -> when {
                branch == Level4Branch.SHELLFISH_ROTTEN -> TowerStats(28f, 0.28f, 0.50f, 0.28f, 1.0f)
                branch == Level4Branch.SHELLFISH_LOBSTER -> TowerStats(64f, 0.28f, 1.65f, 0.09f, 1.0f)
                level == 1 -> TowerStats(40f, 0.24f, 1.48f, 0f, 1.0f)
                level == 2 -> TowerStats(65f, 0.26f, 1.32f, 0f, 1.0f)
                else -> TowerStats(95f, 0.28f, 1.18f, 0f, 1.0f)
            }
        }
        return raw.copy(damage = raw.damage * dmgMult)
    }

    fun computeSellRefund(tower: TowerEntity): Int = (tower.totalSpent * 0.70f).toInt()

    fun calculateStars(kitchenHp: Int, maxHp: Int): Int = when {
        kitchenHp >= maxHp -> 3
        kitchenHp >= 8 -> 2
        kitchenHp >= 1 -> 1
        else -> 0
    }

    fun calculateCigsReward(stage: StageDefinition, stars: Int, wavesCleared: Int): Int =
        if (stars > 0) {
            when (stars) {
                3 -> stage.cigWinReward + 15
                2 -> stage.cigWinReward + 5
                else -> stage.cigWinReward
            }
        } else {
            (4 + wavesCleared * 3).coerceAtMost(stage.cigWinReward / 2)
        }

    /**
     * Strict range & tower-specific target rules:
     * - Chili: all troops, front first
     * - Pizza / Kebabs / Alcohol: ground only, front first
     * - Ice Cream: air + ground, FLYING in front first!
     * - Soup: FLYING only! (Spill puddle hits ground via GroundZone)
     * - Cheese / Shellfish: all troops, front first
     */
    fun selectTarget(
        enemies: List<EnemyEntity>,
        tower: TowerEntity,
        range: Float
    ): EnemyEntity? {
        val inRange = enemies.filter { e ->
            e.hp > 0f && tower.position.distanceTo(e.position) <= range
        }
        if (inRange.isEmpty()) return null

        val eligible = when (tower.type.targetMode) {
            TowerTargetMode.GROUND_ONLY_FRONT -> inRange.filter { !it.type.isFlying || it.groundedTimer > 0f }
            TowerTargetMode.AIR_ONLY_FRONT -> inRange.filter { it.type.isFlying && it.groundedTimer <= 0f }
                .ifEmpty { inRange.filter { it.type.isFlying } }
            TowerTargetMode.AIR_FIRST_THEN_GROUND -> {
                val flyers = inRange.filter { it.type.isFlying && it.groundedTimer <= 0f }
                if (flyers.isNotEmpty()) flyers else inRange
            }
            TowerTargetMode.AIR_AND_GROUND_FRONT -> inRange
        }
        if (eligible.isEmpty()) return null

        // Charcuterie prioritizes non-pacified enemies!
        val pool = if (tower.branch == Level4Branch.CHEESE_CHARCUTERIE) {
            eligible.filter { !it.pacified }.ifEmpty { return null }
        } else eligible

        return when (tower.priority) {
            TargetPriority.FIRST -> pool.maxByOrNull { it.distanceTraveled }
            TargetPriority.LOWEST_HP -> pool.minByOrNull { it.hp }
            TargetPriority.HIGHEST_SPEED -> pool.maxByOrNull { it.type.baseSpeed * it.slowFactor }
            TargetPriority.STRONGEST -> pool.maxByOrNull { it.hp }
        }
    }
}
