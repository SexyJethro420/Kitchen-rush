package com.example.game

import kotlin.math.max
import kotlin.math.min

enum class StageThemeArchetype {
    BUGS,
    RODENTS,
    PASTRY,
    MIXED_RAID,
    BOSS_GAUNTLET
}

/**
 * Generates longer, more spread-out waves for every level, including 12-wave Boss levels on
 * every 5th stage (Lv 5, 10, 15). Each wave computes a unique autoNextSeconds timer based on
 * enemy count, enemy types/weights, spawn duration, and the map's actual track length.
 */
object StageWaveBuilder {

    fun buildWaves(
        stageIndex: Int,
        archetype: StageThemeArchetype,
        laneCount: Int,
        paths: List<List<Vec2>>,
        isBossStage: Boolean
    ): List<WaveDefinition> {
        val totalWaves = if (isBossStage) 12 else if (stageIndex <= 3) 6 else if (stageIndex <= 9) 7 else 8
        val avgLen = PathUtils.averagePathLength(paths)
        val waves = mutableListOf<WaveDefinition>()

        for (w in 1..totalWaves) {
            val isFinal = w == totalWaves
            val isMiniBoss = isBossStage && (w == 4 || w == 8)
            val groups = buildWaveGroups(stageIndex, w, totalWaves, archetype, laneCount, isFinal, isMiniBoss)
            val title = waveTitle(archetype, w, isFinal, isMiniBoss)
            val timer = computeAutoNextSeconds(groups, avgLen)
            val bonus = (36 + w * 9 + if (isFinal) 90 else if (isMiniBoss) 55 else 0)
            waves += WaveDefinition(
                waveNumber = w,
                title = title,
                groups = groups,
                bonusGold = bonus,
                autoNextSeconds = timer
            )
        }
        return waves
    }

    /**
     * Generates an infinite escalating wave for Endless Mode maps (Boss wave every 5th wave!).
     */
    fun buildEndlessWave(
        waveNumber: Int,
        laneCount: Int,
        paths: List<List<Vec2>>
    ): WaveDefinition {
        val avgLen = PathUtils.averagePathLength(paths)
        val isBoss = waveNumber % 5 == 0
        val arch = when ((waveNumber - 1) % 4) {
            0 -> StageThemeArchetype.BUGS
            1 -> StageThemeArchetype.RODENTS
            2 -> StageThemeArchetype.PASTRY
            else -> StageThemeArchetype.MIXED_RAID
        }
        val groups = buildWaveGroups(
            stageIndex = (10 + waveNumber * 2).coerceAtMost(60),
            w = (waveNumber % 10).let { if (it == 0) 10 else it },
            totalWaves = 12,
            archetype = if (isBoss) StageThemeArchetype.BOSS_GAUNTLET else arch,
            laneCount = laneCount,
            isFinal = isBoss,
            isMiniBoss = false
        ).toMutableList()
        if (isBoss && waveNumber >= 10) {
            groups += WaveSpawnGroup(
                type = if (waveNumber % 15 == 0) EnemyType.BOSS_DONUT else EnemyType.BOSS_DEEPFRYER,
                count = (waveNumber / 10).coerceAtMost(3),
                interval = 3.2f,
                delayBefore = 2.0f,
                laneIndex = 0
            )
        }
        val timer = computeAutoNextSeconds(groups, avgLen).coerceIn(18f, 52f)
        val title = if (isBoss) "ENDLESS BOSS W$waveNumber!" else "Endless Wave $waveNumber"
        return WaveDefinition(
            waveNumber = waveNumber,
            title = title,
            groups = groups,
            bonusGold = 45 + waveNumber * 10 + if (isBoss) 110 else 0,
            autoNextSeconds = timer
        )
    }

    /**
     * Unique wave timer scaling directly with:
     * - actual spawn spread duration
     * - enemy type difficulty (Bosses & heavy slow tanks add extra breathing room)
     * - total map track length (longer winding paths get longer auto-wave intervals!)
     */
    fun computeAutoNextSeconds(groups: List<WaveSpawnGroup>, avgPathLen: Float): Float {
        var spawnWindow = 0f
        var typeWeight = 0f
        groups.forEach { g ->
            spawnWindow += g.delayBefore + g.count * g.interval * 0.65f
            val perEnemy = when {
                g.type.isBoss -> 9.5f
                g.type.kitchenDamage >= 2 -> 1.85f
                g.type.isFlying -> 0.85f
                g.type.baseSpeed >= 0.14f -> 0.50f
                else -> 0.90f
            }
            typeWeight += g.count * perEnemy
        }
        val trackFactor = (avgPathLen * 11f).coerceIn(10f, 30f)
        return (spawnWindow * 0.72f + typeWeight * 0.34f + trackFactor * 0.42f).coerceIn(16f, 64f)
    }

    private data class ArchetypeRoster(
        val swarm: EnemyType,
        val tank: EnemyType,
        val flyer: EnemyType,
        val brute: EnemyType,
        val bossA: EnemyType,
        val bossB: EnemyType
    )

    private fun buildWaveGroups(
        stageIndex: Int,
        w: Int,
        totalWaves: Int,
        archetype: StageThemeArchetype,
        laneCount: Int,
        isFinal: Boolean,
        isMiniBoss: Boolean
    ): List<WaveSpawnGroup> {
        val scale = 1f + (stageIndex - 1) * 0.08f
        val list = mutableListOf<WaveSpawnGroup>()
        fun lane(i: Int) = if (laneCount <= 1) 0 else i % laneCount

        val (swarm, tank, flyer, brute, bossA, bossB) = when (archetype) {
            StageThemeArchetype.BUGS -> ArchetypeRoster(
                EnemyType.BUG_ANT, EnemyType.BUG_BEETLE, EnemyType.BUG_FLY,
                EnemyType.BUG_WASP, EnemyType.BOSS_QUEEN_MANTIS, EnemyType.BOSS_GLUTTON
            )
            StageThemeArchetype.RODENTS -> ArchetypeRoster(
                EnemyType.RODENT_MOUSE, EnemyType.RODENT_RAT, EnemyType.RODENT_BAT,
                EnemyType.RODENT_RACCOON, EnemyType.BOSS_RAT_KING, EnemyType.BOSS_DEEPFRYER
            )
            StageThemeArchetype.PASTRY -> ArchetypeRoster(
                EnemyType.JELLY_NIBBLER, EnemyType.SUGAR_SPRINTER, EnemyType.CROISSANT_FLYER,
                EnemyType.BURRITO_BRUTE, EnemyType.BOSS_GLUTTON, EnemyType.BOSS_DONUT
            )
            StageThemeArchetype.MIXED_RAID -> ArchetypeRoster(
                EnemyType.BUG_ANT, EnemyType.RODENT_RAT, EnemyType.CROISSANT_FLYER,
                EnemyType.IRON_POT_KNIGHT, EnemyType.BOSS_DEEPFRYER, EnemyType.BOSS_RAT_KING
            )
            StageThemeArchetype.BOSS_GAUNTLET -> ArchetypeRoster(
                EnemyType.SUGAR_SPRINTER, EnemyType.IRON_POT_KNIGHT, EnemyType.BUG_WASP,
                EnemyType.RODENT_RACCOON, EnemyType.BOSS_DONUT, EnemyType.BOSS_QUEEN_MANTIS
            )
        }

        if (isFinal) {
            list += WaveSpawnGroup(tank, (4 + w / 2).coerceAtMost(8), 1.35f, laneIndex = lane(0))
            list += WaveSpawnGroup(bossA, 1, 2.2f, delayBefore = 1.6f, laneIndex = lane(0))
            if (totalWaves >= 12 || stageIndex >= 10) {
                list += WaveSpawnGroup(bossB, 1, 2.4f, delayBefore = 3.2f, laneIndex = lane(1))
            }
            list += WaveSpawnGroup(flyer, (6 + stageIndex / 2).coerceAtMost(14), 0.78f, delayBefore = 1.4f, laneIndex = lane(1))
            list += WaveSpawnGroup(swarm, (8 + stageIndex / 2).coerceAtMost(18), 0.56f, delayBefore = 1.2f, laneIndex = lane(0))
            return list
        }

        if (isMiniBoss) {
            list += WaveSpawnGroup(if (w == 4) bossB else bossA, 1, 2.2f, laneIndex = lane(w))
            list += WaveSpawnGroup(tank, (3 + w / 2), 1.35f, delayBefore = 1.0f, laneIndex = lane(w + 1))
            list += WaveSpawnGroup(flyer, 6 + w / 2, 0.85f, delayBefore = 1.4f, laneIndex = lane(w))
            return list
        }

        // Long, spread-out standard waves tailored to wave number & lane count
        val baseCount = ((6 + w * 2) * scale).toInt().coerceIn(7, 22)
        val spread = max(0.42f, 1.08f - w * 0.045f)

        list += WaveSpawnGroup(swarm, baseCount, spread, laneIndex = lane(0))
        if (laneCount > 1 && w >= 2) {
            list += WaveSpawnGroup(swarm, max(4, baseCount / 2), spread * 1.1f, delayBefore = 1.4f, laneIndex = lane(1))
        }
        if (w >= 2) {
            list += WaveSpawnGroup(flyer, min(14, 3 + w + stageIndex / 4), 0.92f, delayBefore = 1.5f, laneIndex = lane(1))
        }
        if (w >= 3) {
            list += WaveSpawnGroup(tank, min(10, 2 + w / 2 + stageIndex / 5), 1.48f, delayBefore = 1.6f, laneIndex = lane(0))
        }
        if (w >= 4) {
            list += WaveSpawnGroup(brute, min(8, 2 + w / 2), 1.75f, delayBefore = 1.9f, laneIndex = lane(1))
        }
        if (w >= 6 && totalWaves >= 8) {
            list += WaveSpawnGroup(EnemyType.IRON_POT_KNIGHT, min(6, 2 + stageIndex / 5), 1.8f, delayBefore = 2.0f, laneIndex = lane(0))
        }
        return list
    }

    private fun waveTitle(archetype: StageThemeArchetype, w: Int, isFinal: Boolean, isMiniBoss: Boolean): String {
        if (isFinal) return "BOSS FINALE!"
        if (isMiniBoss) return if (w == 4) "Mini-Boss Raid!" else "Second Boss!"
        return when (archetype) {
            StageThemeArchetype.BUGS -> listOf("Ant Scouts", "Fly Swarm", "Beetle March", "Wasp Raid", "Brood Tide", "Hive Push", "Queen's Guard")[((w - 1) % 7)]
            StageThemeArchetype.RODENTS -> listOf("Cheese Mice", "Cellar Rats", "Bat Flurry", "Trash Bandits", "Sewer Pack", "Rat Surge", "Crown Guards")[((w - 1) % 7)]
            StageThemeArchetype.PASTRY -> listOf("Jelly March", "Sugar Blitz", "Sky Croissants", "Burrito Wall", "Glaze Rush", "Oven Riot", "Royal Feast")[((w - 1) % 7)]
            StageThemeArchetype.MIXED_RAID -> listOf("First Raid", "Twin Flanks", "Wing Storm", "Heavy Pantry", "Night Rush", "Crossfire", "Iron Tide")[((w - 1) % 7)]
            StageThemeArchetype.BOSS_GAUNTLET -> listOf("Vanguard", "Scouts", "Air Siege", "Boss Wave", "Reload", "Heavy Line", "Swarm", "Boss Wave", "Brute Tide", "Sky Chaos", "Last Call", "BOSS FINALE!")[(w - 1).coerceIn(0, 11)]
        }
    }
}
