package com.example.game

import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

object CombatHelpers {

    fun isCurrentlyFlying(enemy: EnemyEntity): Boolean =
        enemy.type.isFlying && enemy.groundedTimer <= 0f

    fun nearestPointOnPaths(origin: Vec2, paths: List<List<Vec2>>): Pair<Int, Vec2> {
        var bestLane = 0
        var bestPoint = paths.firstOrNull()?.firstOrNull() ?: Vec2(0.5f, 0.5f)
        var bestDist = Float.MAX_VALUE
        paths.forEachIndexed { laneIdx, path ->
            path.forEach { pt ->
                val d = origin.distanceTo(pt)
                if (d < bestDist) {
                    bestDist = d
                    bestLane = laneIdx
                    bestPoint = pt
                }
            }
        }
        return bestLane to bestPoint
    }

    fun applyDamage(
        enemy: EnemyEntity,
        rawAmount: Float
    ): EnemyEntity {
        val mult = if (enemy.groundedTimer > 0f) 1f + enemy.vulnBonus else 1f
        return enemy.copy(
            hp = enemy.hp - (rawAmount * mult),
            hitFlash = 0.14f
        )
    }

    fun addBurnStacks(enemy: EnemyEntity, stacksToAdd: Int, duration: Float = 4.5f, dpsPerStack: Float = 14f): EnemyEntity {
        val newStacks = (enemy.burnStacks + stacksToAdd).coerceAtMost(6)
        return enemy.copy(
            burnStacks = newStacks,
            burnTimer = max(enemy.burnTimer, duration),
            burnDps = max(enemy.burnDps, newStacks * dpsPerStack)
        )
    }

    fun moveEnemyAlongPath(
        enemy: EnemyEntity,
        path: List<Vec2>,
        stepDistance: Float,
        forward: Boolean
    ): Pair<EnemyEntity, Boolean> {
        if (path.size < 2) return enemy to false
        var wpIdx = enemy.waypointIndex.coerceIn(0, path.lastIndex - 1)
        var segProg = enemy.segmentProgress
        var distTraveled = enemy.distanceTraveled
        var remaining = stepDistance.coerceAtLeast(0f)

        if (forward) {
            while (remaining > 0f && wpIdx < path.lastIndex) {
                val a = path[wpIdx]
                val b = path[wpIdx + 1]
                val segLen = max(0.0001f, a.distanceTo(b))
                val leftOnSeg = segLen * (1f - segProg)
                if (remaining < leftOnSeg) {
                    val delta = remaining / segLen
                    segProg += delta
                    distTraveled += remaining
                    remaining = 0f
                } else {
                    remaining -= leftOnSeg
                    distTraveled += leftOnSeg
                    wpIdx++
                    segProg = 0f
                }
            }
            if (wpIdx >= path.lastIndex) {
                return enemy.copy(
                    waypointIndex = path.lastIndex,
                    segmentProgress = 0f,
                    distanceTraveled = distTraveled,
                    position = path.last()
                ) to true
            }
        } else {
            // Walking backwards (Fear / Blue Mold / Melted Ice slide!)
            while (remaining > 0f && (wpIdx > 0 || segProg > 0f)) {
                val a = path[wpIdx]
                val b = path[wpIdx + 1]
                val segLen = max(0.0001f, a.distanceTo(b))
                val doneOnSeg = segLen * segProg
                if (remaining <= doneOnSeg) {
                    val delta = remaining / segLen
                    segProg -= delta
                    distTraveled = max(0f, distTraveled - remaining)
                    remaining = 0f
                } else {
                    remaining -= doneOnSeg
                    distTraveled = max(0f, distTraveled - doneOnSeg)
                    if (wpIdx > 0) {
                        wpIdx--
                        segProg = 1f
                    } else {
                        segProg = 0f
                        break
                    }
                }
            }
        }

        val a = path[wpIdx]
        val b = path[min(wpIdx + 1, path.lastIndex)]
        val nx = a.x + (b.x - a.x) * segProg
        val ny = a.y + (b.y - a.y) * segProg
        return enemy.copy(
            waypointIndex = wpIdx,
            segmentProgress = segProg,
            distanceTraveled = distTraveled,
            position = Vec2(nx, ny)
        ) to false
    }

    fun buildPizzaShrapnel(
        origin: Vec2,
        damage: Float,
        range: Float,
        level: Int,
        ownerPadId: Int,
        allocId: () -> Long
    ): List<ProjectileEntity> {
        val speed = 0.85f
        val life = ((range * 2f) / speed).coerceIn(0.35f, 1.2f)
        return (0 until 8).map { i ->
            val ang = (i * (Math.PI * 2.0 / 8.0)).toFloat()
            ProjectileEntity(
                id = allocId(),
                from = origin,
                position = origin,
                targetId = -1L,
                targetFallback = Vec2(origin.x + cos(ang) * range * 2f, origin.y + sin(ang) * range * 2f),
                velocityOverride = Vec2(cos(ang) * speed, sin(ang) * speed),
                lifeRemaining = life,
                speed = speed,
                damage = damage * 0.52f,
                towerType = TowerType.PIZZA,
                branch = Level4Branch.PIZZA_SLICES,
                level = level,
                splashRadius = 0.045f,
                isShrapnel = true,
                ownerPadId = ownerPadId
            )
        }
    }

    fun buildOvenSoldiers(
        tower: TowerEntity,
        paths: List<List<Vec2>>,
        count: Int,
        allocId: () -> Long
    ): List<AllyEntity> {
        val (_, roadPt) = nearestPointOnPaths(tower.position, paths)
        val kind = when (tower.branch) {
            Level4Branch.OVEN_BOWS -> AllyKind.GINGER_ARCHER
            Level4Branch.OVEN_ARMOUR -> AllyKind.GINGER_ARMOUR
            else -> AllyKind.GINGERBREAD
        }
        val (maxHp, dmg, interval, canAir) = when (kind) {
            AllyKind.GINGER_ARCHER -> listOf(140f + tower.level * 22f, 28f, 0.62f, 1f)
            AllyKind.GINGER_ARMOUR -> listOf(380f, 34f, 0.78f, 0f)
            else -> listOf(110f + tower.level * 40f, 14f + tower.level * 7f, 0.76f, 0f)
        }
        return (0 until count).map { idx ->
            val ox = (idx - 1) * 0.032f
            val oy = if (idx == 1) -0.014f else 0.010f
            val home = Vec2((roadPt.x + ox).coerceIn(0.08f, 0.92f), (roadPt.y + oy).coerceIn(0.10f, 0.88f))
            AllyEntity(
                id = allocId(),
                ownerPadId = tower.padId,
                kind = kind,
                position = home,
                homePosition = home,
                hp = maxHp,
                maxHp = maxHp,
                damage = dmg,
                attackInterval = interval,
                canHitAir = canAir > 0.5f
            )
        }
    }

    fun buildLobsterAlly(
        tower: TowerEntity,
        paths: List<List<Vec2>>,
        allocId: () -> Long
    ): AllyEntity {
        val (_, roadPt) = nearestPointOnPaths(tower.position, paths)
        return AllyEntity(
            id = allocId(),
            ownerPadId = tower.padId,
            kind = AllyKind.LOBSTER,
            position = roadPt,
            homePosition = roadPt,
            hp = 520f,
            maxHp = 520f,
            damage = 66f,
            attackInterval = 1.35f,
            canHitAir = false,
            isAoe = true
        )
    }

    fun buildSousChefs(paths: List<List<Vec2>>, allocId: () -> Long): List<AllyEntity> {
        val gates = paths.mapNotNull { it.lastOrNull() }.distinct()
        val list = mutableListOf<AllyEntity>()
        gates.forEach { gate ->
            for (i in 0 until 3) {
                val ox = (i - 1) * 0.048f
                val oy = -0.055f - if (i == 1) 0.016f else 0f
                val home = Vec2((gate.x + ox).coerceIn(0.08f, 0.92f), (gate.y + oy).coerceIn(0.12f, 0.88f))
                list += AllyEntity(
                    id = allocId(),
                    ownerPadId = -100,
                    kind = AllyKind.SOUS_CHEF,
                    position = home,
                    homePosition = home,
                    hp = 190f,
                    maxHp = 190f,
                    damage = 22f,
                    attackInterval = 0.72f
                )
            }
        }
        return list
    }

    fun turnEnemyToAlly(
        enemy: EnemyEntity,
        ownerPadId: Int,
        branch: Level4Branch?,
        allocId: () -> Long
    ): AllyEntity {
        val isMates = branch == Level4Branch.ALCOHOL_MATES
        val isWild = branch == Level4Branch.ALCOHOL_ALCOHOLISM
        val kind = if (isMates) AllyKind.MATE_ALLY else AllyKind.DRUNK_ENEMY
        val hp = enemy.maxHp * if (isMates) 0.95f else 0.85f
        val drain = when {
            isMates -> 0f
            isWild -> enemy.maxHp * 0.14f
            else -> enemy.maxHp * 0.08f
        }
        val dmg = when {
            isMates -> 26f
            isWild -> 54f
            else -> 28f
        }
        return AllyEntity(
            id = allocId(),
            ownerPadId = ownerPadId,
            kind = kind,
            position = enemy.position,
            homePosition = enemy.position,
            hp = hp,
            maxHp = hp,
            damage = dmg,
            attackInterval = if (isMates) 0.82f else 0.65f,
            hpDrainPerSec = drain,
            canHitAir = isMates,
            spreadDrunk = isWild
        )
    }
}
