package com.example.game

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.atan2
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val progressStore = ProgressStore(application.applicationContext)

    private val _progress = MutableStateFlow(PlayerProgress())
    val progress: StateFlow<PlayerProgress> = _progress.asStateFlow()

    private val _gameState = MutableStateFlow<GameUiState?>(null)
    val gameState: StateFlow<GameUiState?> = _gameState.asStateFlow()

    private var simJob: Job? = null
    private var nextEnemyId = 1L
    private var nextProjectileId = 1L
    private var nextEffectId = 1L
    private var nextZoneId = 1L
    private var nextAllyId = 1L

    private data class ScheduledSpawn(
        val type: EnemyType,
        val spawnAtElapsed: Float,
        val laneIndex: Int
    )

    private val waveQueue: MutableList<ScheduledSpawn> = mutableListOf()
    private var waveElapsed = 0f
    private var activeWaveRewardClaimed = false
    private var activeWaveBonusGold = 0
    private var bossBannerTimer = 0f
    private var toastTimer = 0f
    private var globalTime = 0f
    private var matchResultRecorded = false

    init {
        viewModelScope.launch {
            progressStore.progressFlow.collect { loaded ->
                _progress.value = loaded
            }
        }
    }

    fun startStage(stage: StageDefinition) {
        val prog = _progress.value
        if (!GameCatalog.isStageUnlocked(stage, prog)) {
            if (stage.isEndless) {
                showToast("Beat Act 5: Stage 5 to unlock Endless Mode!")
            } else {
                val prev = GameCatalog.stages.firstOrNull { it.index == stage.index - 1 }
                showToast("Earn 1★ on ${prev?.name ?: "previous stage"} to unlock!")
            }
            return
        }
        val extraGold = (prog.perkLevels["extra_garnish"] ?: 0) * 45
        val perkShield = if ((prog.perkLevels["pantry_shield"] ?: 0) > 0) 3 else 0
        val powerShield = if (prog.equippedPowers.contains("extra_lives")) 5 else 0
        val whiskMult = cooldownMultiplier(prog)
        val ability = GameCatalog.heroAbilities.firstOrNull { it.id == prog.selectedAbilityId }
            ?: GameCatalog.heroAbilities.first()

        waveQueue.clear()
        waveElapsed = 0f
        activeWaveRewardClaimed = false
        activeWaveBonusGold = 0
        bossBannerTimer = 0f
        toastTimer = 0f
        matchResultRecorded = false
        nextEnemyId = 1L
        nextProjectileId = 1L
        nextEffectId = 1L
        nextZoneId = 1L
        nextAllyId = 1L

        val gatePt = stage.paths.firstOrNull()?.lastOrNull() ?: Vec2(0.92f, 0.50f)
        val startHeroPos = Vec2((gatePt.x - 0.14f).coerceIn(0.16f, 0.86f), gatePt.y.coerceIn(0.18f, 0.82f))
        val initialAllies = if (prog.equippedPowers.contains("sous_chefs")) {
            CombatHelpers.buildSousChefs(stage.paths) { nextAllyId++ }
        } else emptyList()

        _gameState.value = GameUiState(
            stage = stage,
            phase = GamePhase.PREP,
            kitchenHp = 20,
            maxKitchenHp = 20,
            shieldHp = perkShield + powerShield,
            gold = stage.startingGold + extraGold,
            score = 0,
            waveIndex = 0,
            totalWaves = if (stage.isEndless) 999 else stage.waves.size,
            waveActive = false,
            canCallWaveEarly = false,
            nextWaveCountdown = 0f,
            nextWaveTotalSeconds = 0f,
            earlyWaveBonusGold = 0,
            gameSpeed = 1f,
            hotSauceCooldown = 0f,
            hotSauceMaxCooldown = 14f * whiskMult,
            hero = HeroEntity(
                position = startHeroPos,
                targetPosition = startHeroPos,
                skinId = prog.selectedSkinId,
                abilityId = ability.id,
                autoAttackEnabled = true,
                skillMaxCooldown = ability.cooldown * whiskMult,
                energyDrinkActive = prog.equippedPowers.contains("energy_drink"),
                smokeBreakActive = false
            ),
            allies = initialAllies,
            equippedPowers = prog.equippedPowers.take(3),
            statusToast = if (initialAllies.isNotEmpty()) "Sous Chefs ready! Tap a plot to build!" else "Tap a wood plot & launch Wave 1!",
            introDialogue = StoryCatalog.levelIntro(stage)
        )
        toastTimer = 3.2f
        startLoop()
    }

    fun dismissLevelDialogue() {
        _gameState.update { it?.copy(introDialogue = emptyList()) }
    }

    fun openFinalTwist() {
        _gameState.update { it?.copy(isFinalTwistOpen = true) }
    }

    fun completeFinalTwist() {
        _gameState.update {
            it?.copy(
                isFinalTwistOpen = false,
                statusToast = "Endless Mode & Sue skins unlocked!"
            )
        }
        toastTimer = 3.6f
        viewModelScope.launch {
            progressStore.saveProgress { p ->
                val updated = p.copy(hasSeenEnding = true)
                updated.copy(unlockedSkins = updated.unlockedSkins + GameCatalog.unlockedActSkinsFor(updated))
            }
        }
    }

    fun markIntroSeen() {
        viewModelScope.launch {
            progressStore.saveProgress { it.copy(hasSeenIntro = true) }
        }
    }

    fun exitGame() {
        simJob?.cancel()
        simJob = null
        _gameState.value = null
    }

    fun togglePause() {
        _gameState.update { st ->
            st ?: return@update null
            when (st.phase) {
                GamePhase.PLAYING -> st.copy(phase = GamePhase.PAUSED)
                GamePhase.PAUSED -> st.copy(phase = GamePhase.PLAYING)
                else -> st
            }
        }
    }

    // 1X -> 2X -> 4X -> 1X
    fun toggleSpeed() {
        _gameState.update { st ->
            st ?: return@update null
            val next = when {
                st.gameSpeed < 1.5f -> 2f
                st.gameSpeed < 3f -> 4f
                else -> 1f
            }
            st.copy(gameSpeed = next, statusToast = "Speed ${next.toInt()}X")
        }
        toastTimer = 1.2f
    }

    fun toggleHeroAutoAttack() {
        _gameState.update { st ->
            st ?: return@update null
            val enabled = !st.hero.autoAttackEnabled
            st.copy(
                hero = st.hero.copy(autoAttackEnabled = enabled),
                statusToast = if (enabled) "Hero Auto-Attack ON" else "Hero Auto-Attack OFF"
            )
        }
        toastTimer = 1.5f
    }

    fun toggleHotSauceMode() {
        _gameState.update { st ->
            st ?: return@update null
            if (st.hotSauceCooldown > 0f) {
                toastTimer = 1.4f
                return@update st.copy(statusToast = "Hot Sauce cooling down!")
            }
            st.copy(
                isTargetingHotSauce = !st.isTargetingHotSauce,
                isHeroSelected = false,
                selectedPadId = null
            )
        }
    }

    fun clearSelection() {
        _gameState.update { it?.copy(selectedPadId = null, isTargetingHotSauce = false, isHeroSelected = false) }
    }

    fun onFieldTapped(pos: Vec2) {
        val st = _gameState.value ?: return
        if (st.introDialogue.isNotEmpty() || st.isFinalTwistOpen) return
        if (st.phase == GamePhase.VICTORY || st.phase == GamePhase.DEFEAT || st.phase == GamePhase.PAUSED) return

        // 1. Hot Sauce splash targeting
        if (st.isTargetingHotSauce) {
            castHotSauce(pos)
            return
        }

        // 2. If Hero is already selected, tap moves the Hero there!
        if (st.isHeroSelected) {
            val clamped = Vec2(pos.x.coerceIn(0.06f, 0.94f), pos.y.coerceIn(0.08f, 0.89f))
            _gameState.update { cur ->
                cur?.copy(
                    hero = cur.hero.copy(targetPosition = clamped),
                    isHeroSelected = false,
                    statusToast = "Chef moving!"
                )
            }
            toastTimer = 1.2f
            return
        }

        // 3. Tap on the Hero directly to select for movement (NO MOVE button!)
        if (pos.distanceTo(st.hero.position) <= 0.095f) {
            _gameState.update { cur ->
                cur?.copy(
                    isHeroSelected = true,
                    selectedPadId = null,
                    statusToast = "Tap destination to move Hero!"
                )
            }
            toastTimer = 1.8f
            return
        }

        // 4. Check nearest tower pad (slightly tighter hit radius on dense Endless maps)
        val padHitRadius = if (st.stage.isEndless) 0.068f else 0.088f
        val nearestPad = st.stage.pads.minByOrNull { it.position.distanceTo(pos) }
        if (nearestPad != null && nearestPad.position.distanceTo(pos) <= padHitRadius) {
            _gameState.update { cur -> cur?.copy(selectedPadId = nearestPad.id, isHeroSelected = false) }
        } else {
            _gameState.update { cur -> cur?.copy(selectedPadId = null, isHeroSelected = false) }
        }
    }

    fun buildTower(padId: Int, type: TowerType) {
        val prog = _progress.value
        val st = _gameState.value ?: return
        if (!prog.unlockedTowers.contains(type.name)) {
            showToast("Unlock ${type.displayName} in Perks (${type.unlockStarCost}★)!")
            return
        }
        val pad = st.stage.pads.firstOrNull { it.id == padId } ?: return
        if (st.towers.any { it.padId == padId }) return
        if (st.gold < type.baseCost) {
            showToast("Need ${type.baseCost}g to build ${type.displayName}!")
            return
        }

        val newTower = TowerEntity(
            padId = padId,
            position = pad.position,
            type = type,
            level = 1,
            totalSpent = type.baseCost
        )
        val extraAllies = if (type == TowerType.OVEN) {
            CombatHelpers.buildOvenSoldiers(newTower, st.stage.paths, 3) { nextAllyId++ }
        } else emptyList()

        _gameState.update { cur ->
            cur?.copy(
                gold = cur.gold - type.baseCost,
                towers = cur.towers + newTower,
                allies = cur.allies + extraAllies,
                selectedPadId = padId,
                effects = cur.effects + EffectEntity(
                    id = nextEffectId++,
                    kind = EffectKind.FLOATING_TEXT,
                    position = Vec2(pad.position.x, pad.position.y - 0.04f),
                    radius = 0.03f,
                    elapsed = 0f,
                    duration = 0.9f,
                    text = type.shortName
                )
            )
        }
    }

    fun upgradeTower(padId: Int) {
        val st = _gameState.value ?: return
        val tower = st.towers.firstOrNull { it.padId == padId } ?: return
        val cost = tower.type.upgradeCostForNext(tower.level) ?: return
        if (st.gold < cost) {
            showToast("Need ${cost}g to upgrade!")
            return
        }
        val upgraded = tower.copy(level = tower.level + 1, totalSpent = tower.totalSpent + cost)
        val refreshedAllies = if (upgraded.type == TowerType.OVEN) {
            st.allies.filter { it.ownerPadId != padId } +
                CombatHelpers.buildOvenSoldiers(upgraded, st.stage.paths, 3) { nextAllyId++ }
        } else st.allies

        _gameState.update { cur ->
            cur?.copy(
                gold = cur.gold - cost,
                towers = cur.towers.map { if (it.padId == padId) upgraded else it },
                allies = refreshedAllies,
                effects = cur.effects + EffectEntity(
                    id = nextEffectId++,
                    kind = EffectKind.FLOATING_TEXT,
                    position = Vec2(tower.position.x, tower.position.y - 0.04f),
                    radius = 0.04f,
                    elapsed = 0f,
                    duration = 0.9f,
                    text = "LV ${upgraded.level}!"
                )
            )
        }
    }

    fun chooseTowerBranch(padId: Int, branch: Level4Branch) {
        val st = _gameState.value ?: return
        val tower = st.towers.firstOrNull { it.padId == padId } ?: return
        if (tower.level != 3 || tower.branch != null) return
        if (branch != tower.type.branchA && branch != tower.type.branchB) return
        if (st.gold < branch.cost) {
            showToast("Need ${branch.cost}g for ${branch.displayName}!")
            return
        }
        val upgraded = tower.copy(
            level = 4,
            branch = branch,
            totalSpent = tower.totalSpent + branch.cost,
            lobsterAlive = branch == Level4Branch.SHELLFISH_LOBSTER
        )
        val newAllies = when {
            upgraded.type == TowerType.OVEN -> st.allies.filter { it.ownerPadId != padId } +
                CombatHelpers.buildOvenSoldiers(upgraded, st.stage.paths, 3) { nextAllyId++ }
            branch == Level4Branch.SHELLFISH_LOBSTER -> st.allies.filter { it.ownerPadId != padId } +
                CombatHelpers.buildLobsterAlly(upgraded, st.stage.paths) { nextAllyId++ }
            else -> st.allies
        }
        _gameState.update { cur ->
            cur?.copy(
                gold = cur.gold - branch.cost,
                towers = cur.towers.map { if (it.padId == padId) upgraded else it },
                allies = newAllies,
                effects = cur.effects + EffectEntity(
                    id = nextEffectId++,
                    kind = EffectKind.FLOATING_TEXT,
                    position = Vec2(tower.position.x, tower.position.y - 0.05f),
                    radius = 0.05f,
                    elapsed = 0f,
                    duration = 1.2f,
                    text = "${branch.shortLabel}!"
                )
            )
        }
    }

    fun sellTower(padId: Int) {
        val st = _gameState.value ?: return
        val tower = st.towers.firstOrNull { it.padId == padId } ?: return
        val refund = TowerDefenseStats.computeSellRefund(tower)
        _gameState.update { cur ->
            cur?.copy(
                gold = cur.gold + refund,
                towers = cur.towers.filterNot { it.padId == padId },
                allies = cur.allies.filterNot { it.ownerPadId == padId },
                selectedPadId = null,
                effects = cur.effects + EffectEntity(
                    id = nextEffectId++,
                    kind = EffectKind.FLOATING_TEXT,
                    position = tower.position,
                    radius = 0.03f,
                    elapsed = 0f,
                    duration = 0.9f,
                    text = "+${refund}g"
                )
            )
        }
    }

    fun cycleTowerPriority(padId: Int) {
        _gameState.update { st ->
            st ?: return@update null
            st.copy(
                towers = st.towers.map { t ->
                    if (t.padId == padId) t.copy(priority = t.priority.next()) else t
                }
            )
        }
    }

    private fun nextWaveFor(stage: StageDefinition, nextWaveIdxZeroBased: Int): WaveDefinition =
        if (stage.isEndless) {
            StageWaveBuilder.buildEndlessWave(nextWaveIdxZeroBased + 1, stage.paths.size, stage.paths)
        } else {
            stage.waves[nextWaveIdxZeroBased]
        }

    fun triggerNextWave() {
        val st = _gameState.value ?: return
        if (st.phase == GamePhase.VICTORY || st.phase == GamePhase.DEFEAT) return
        if (st.waveActive || (!st.stage.isEndless && st.waveIndex >= st.totalWaves)) return

        val wave = nextWaveFor(st.stage, st.waveIndex)
        enqueueWave(wave, baseOffset = 0f, st.stage.paths.size)
        waveElapsed = 0f
        activeWaveRewardClaimed = false
        activeWaveBonusGold = wave.bonusGold
        val hasBoss = wave.groups.any { it.type.isBoss }
        if (hasBoss) bossBannerTimer = 3.4f
        val hasMoreWaves = st.stage.isEndless || (st.waveIndex + 1) < st.totalWaves
        val nextDur = if (hasMoreWaves) wave.autoNextSeconds else 0f

        _gameState.update { cur ->
            cur?.copy(
                phase = GamePhase.PLAYING,
                waveIndex = cur.waveIndex + 1,
                waveActive = true,
                canCallWaveEarly = hasMoreWaves,
                nextWaveCountdown = nextDur,
                nextWaveTotalSeconds = nextDur,
                earlyWaveBonusGold = if (hasMoreWaves) calculateEarlyGold(nextDur) else 0,
                bossIncomingBanner = if (hasBoss) wave.title else null,
                statusToast = "Wave ${wave.waveNumber}: ${wave.title}"
            )
        }
        toastTimer = 2.4f
    }

    fun callWaveEarly() {
        val st = _gameState.value ?: return
        if (!st.canCallWaveEarly || (!st.stage.isEndless && st.waveIndex >= st.totalWaves)) return
        val nextWave = nextWaveFor(st.stage, st.waveIndex)
        val bonus = calculateEarlyGold(st.nextWaveCountdown)
        enqueueWave(nextWave, baseOffset = waveElapsed + 0.1f, st.stage.paths.size)
        activeWaveBonusGold = nextWave.bonusGold
        val hasBoss = nextWave.groups.any { it.type.isBoss }
        if (hasBoss) bossBannerTimer = 3.4f
        val hasMoreWaves = st.stage.isEndless || (st.waveIndex + 1) < st.totalWaves
        val nextDur = if (hasMoreWaves) nextWave.autoNextSeconds else 0f

        _gameState.update { cur ->
            cur?.copy(
                gold = cur.gold + bonus,
                waveIndex = cur.waveIndex + 1,
                waveActive = true,
                canCallWaveEarly = hasMoreWaves,
                nextWaveCountdown = nextDur,
                nextWaveTotalSeconds = nextDur,
                earlyWaveBonusGold = if (hasMoreWaves) calculateEarlyGold(nextDur) else 0,
                bossIncomingBanner = if (hasBoss) nextWave.title else cur.bossIncomingBanner,
                statusToast = "EARLY WAVE ${nextWave.waveNumber}! +${bonus}g"
            )
        }
        toastTimer = 2.0f
    }

    private fun calculateEarlyGold(secondsRemaining: Float): Int =
        (secondsRemaining * 2.8f).toInt().coerceAtLeast(5)

    private fun enqueueWave(wave: WaveDefinition, baseOffset: Float, laneCount: Int) {
        var cursor = baseOffset
        wave.groups.forEach { group ->
            cursor += group.delayBefore
            val safeLane = group.laneIndex.coerceIn(0, max(0, laneCount - 1))
            repeat(group.count) { i ->
                waveQueue += ScheduledSpawn(group.type, cursor + i * group.interval, safeLane)
            }
            cursor += group.count * group.interval * 0.45f
        }
        waveQueue.sortBy { it.spawnAtElapsed }
    }

    private fun castHotSauce(target: Vec2) {
        val st = _gameState.value ?: return
        val spicyLv = _progress.value.perkLevels["spicy_recipe"] ?: 0
        val dmg = 90f * (1f + spicyLv * 0.25f)
        val radius = 0.16f * (1f + spicyLv * 0.18f)

        val updatedEnemies = st.enemies.map { e ->
            if (e.position.distanceTo(target) <= radius) {
                CombatHelpers.addBurnStacks(CombatHelpers.applyDamage(e, dmg), stacksToAdd = 2, duration = 4f)
            } else e
        }
        _gameState.update { cur ->
            cur?.copy(
                enemies = updatedEnemies,
                hotSauceCooldown = cur.hotSauceMaxCooldown,
                isTargetingHotSauce = false,
                groundZones = cur.groundZones + GroundZone(nextZoneId++, GroundZoneKind.HOT_SAUCE, target, radius, 0f, 5.2f),
                effects = cur.effects + EffectEntity(nextEffectId++, EffectKind.SPLASH_RING, target, radius, 0f, 0.7f, "SPICY!")
            )
        }
    }

    fun castBurntToast() {
        val st = _gameState.value ?: return
        if (!st.equippedPowers.contains("burnt_toast") || st.burntToastUsed) return
        val burned = st.enemies.map { e -> CombatHelpers.addBurnStacks(e, 3, duration = 5.5f, dpsPerStack = 18f) }
        _gameState.update { cur ->
            cur?.copy(
                enemies = burned,
                burntToastUsed = true,
                effects = cur.effects + EffectEntity(nextEffectId++, EffectKind.FLOATING_TEXT, Vec2(0.5f, 0.35f), 0.1f, 0f, 1.4f, "BURNT TOAST!"),
                statusToast = "3x Burn on ALL foes!"
            )
        }
        toastTimer = 2.0f
    }

    fun castSmokeBreak() {
        val st = _gameState.value ?: return
        if (!st.equippedPowers.contains("smoke_break") || st.smokeBreakUsed) return
        _gameState.update { cur ->
            cur?.copy(
                hero = cur.hero.copy(smokeBreakActive = true),
                smokeBreakUsed = true,
                effects = cur.effects + EffectEntity(nextEffectId++, EffectKind.GARLIC_WAVE, cur.hero.position, 0.24f, 0f, 0.8f, "SMOKE BREAK!"),
                statusToast = "Chef Hero UNLEASHED!"
            )
        }
        toastTimer = 2.4f
    }

    fun activateHeroAbility() {
        val st = _gameState.value ?: return
        if (st.hero.skillCooldown > 0f) {
            showToast("Hero skill cooling down!")
            return
        }
        val pinLv = _progress.value.perkLevels["iron_pin"] ?: 0
        val power = (1f + pinLv * 0.30f) * if (st.hero.smokeBreakActive) 2.6f else 1f
        val heroPos = st.hero.position
        var hpHeal = 0
        val updatedEnemies = st.enemies.map { e ->
            when (st.hero.abilityId) {
                "flame_flambe" -> if (e.position.distanceTo(heroPos) <= 0.26f) {
                    CombatHelpers.addBurnStacks(CombatHelpers.applyDamage(e, 85f * power), 2, 4.5f)
                } else e
                "soup_shield" -> {
                    hpHeal = 2
                    if (e.position.distanceTo(heroPos) <= 0.22f) {
                        CombatHelpers.applyDamage(e, 55f * power).copy(stunTimer = max(e.stunTimer, 1.2f))
                    } else e
                }
                else -> if (e.position.distanceTo(heroPos) <= 0.24f) {
                    CombatHelpers.applyDamage(e, 95f * power).copy(stunTimer = max(e.stunTimer, 1.6f))
                } else e
            }
        }
        _gameState.update { cur ->
            cur?.copy(
                kitchenHp = (cur.kitchenHp + hpHeal).coerceAtMost(cur.maxKitchenHp),
                enemies = updatedEnemies,
                hero = cur.hero.copy(skillCooldown = cur.hero.skillMaxCooldown, swingAnim = 0.45f),
                effects = cur.effects + EffectEntity(
                    id = nextEffectId++,
                    kind = if (st.hero.abilityId == "soup_shield") EffectKind.FROST_NOVA else EffectKind.GARLIC_WAVE,
                    position = heroPos,
                    radius = 0.22f,
                    elapsed = 0f,
                    duration = 0.6f,
                    text = if (hpHeal > 0) "+2 HP!" else "BAM!"
                )
            )
        }
    }

    // ---- PROGRESSION / UNLOCKS / CIGS ----
    fun unlockTower(type: TowerType) {
        viewModelScope.launch {
            progressStore.saveProgress { p ->
                if (p.unlockedTowers.contains(type.name) || p.availableStars < type.unlockStarCost) p
                else p.copy(
                    spentStars = p.spentStars + type.unlockStarCost,
                    unlockedTowers = p.unlockedTowers + type.name
                )
            }
        }
    }

    fun unlockPower(powerId: String) {
        val power = GameCatalog.kitchenPowers.firstOrNull { it.id == powerId } ?: return
        viewModelScope.launch {
            progressStore.saveProgress { p ->
                if (p.unlockedPowers.contains(powerId) || p.cigs < power.cigCost) p
                else {
                    val autoEquip = if (p.equippedPowers.size < 3) p.equippedPowers + powerId else p.equippedPowers
                    p.copy(
                        cigs = p.cigs - power.cigCost,
                        unlockedPowers = p.unlockedPowers + powerId,
                        equippedPowers = autoEquip
                    )
                }
            }
        }
    }

    fun toggleEquipPower(powerId: String) {
        viewModelScope.launch {
            progressStore.saveProgress { p ->
                if (!p.unlockedPowers.contains(powerId)) return@saveProgress p
                val next = if (p.equippedPowers.contains(powerId)) {
                    p.equippedPowers - powerId
                } else if (p.equippedPowers.size < 3) {
                    p.equippedPowers + powerId
                } else p.equippedPowers
                p.copy(equippedPowers = next)
            }
        }
    }

    fun upgradePerk(perkId: String) {
        val perk = GameCatalog.perks.firstOrNull { it.id == perkId } ?: return
        viewModelScope.launch {
            progressStore.saveProgress { p ->
                val cur = p.perkLevels[perkId] ?: 0
                if (cur >= perk.maxLevel || p.availableStars < perk.starCost) p
                else p.copy(
                    spentStars = p.spentStars + perk.starCost,
                    perkLevels = p.perkLevels + (perkId to (cur + 1))
                )
            }
        }
    }

    fun selectOrUnlockSkin(skinId: String) {
        val skin = GameCatalog.heroSkins.firstOrNull { it.id == skinId } ?: return
        viewModelScope.launch {
            progressStore.saveProgress { p ->
                when {
                    GameCatalog.isSkinUnlocked(skin, p) -> p.copy(
                        unlockedSkins = p.unlockedSkins + skinId,
                        selectedSkinId = skinId
                    )
                    skin.unlockStageId != null -> p // Unlocked by Act / Story progression only
                    p.availableStars >= skin.starCost -> p.copy(
                        spentStars = p.spentStars + skin.starCost,
                        unlockedSkins = p.unlockedSkins + skinId,
                        selectedSkinId = skinId
                    )
                    else -> p
                }
            }
        }
    }

    fun selectHeroAbility(abilityId: String) {
        viewModelScope.launch { progressStore.saveProgress { it.copy(selectedAbilityId = abilityId) } }
    }

    fun updateChefName(newName: String) {
        val clean = newName.trim().take(16).ifEmpty { "Chef You" }
        viewModelScope.launch { progressStore.saveProgress { it.copy(chefName = clean) } }
    }

    private fun cooldownMultiplier(p: PlayerProgress): Float =
        max(0.55f, 1f - (p.perkLevels["turbo_whisk"] ?: 0) * 0.18f)

    private fun showToast(msg: String) {
        toastTimer = 2.0f
        _gameState.update { it?.copy(statusToast = msg) }
    }

    private fun startLoop() {
        simJob?.cancel()
        simJob = viewModelScope.launch {
            while (isActive) {
                delay(33L)
                val st = _gameState.value ?: break
                if (st.introDialogue.isEmpty() && !st.isFinalTwistOpen &&
                    (st.phase == GamePhase.PLAYING || st.phase == GamePhase.PREP)
                ) {
                    val dt = 0.033f * st.gameSpeed
                    tick(dt)
                }
            }
        }
    }

    private fun tick(dt: Float) {
        globalTime += dt
        val cur = _gameState.value ?: return
        val prog = _progress.value
        val sharpLv = prog.perkLevels["sharp_blades"] ?: 0

        var gold = cur.gold
        var score = cur.score
        var kitchenHp = cur.kitchenHp
        var shieldHp = cur.shieldHp
        var enemiesDefeated = cur.enemiesDefeated
        val discoveredNow = mutableSetOf<String>()

        val enemies = cur.enemies.toMutableList()
        val projectiles = cur.projectiles.toMutableList()
        val zones = cur.groundZones.map { it.copy(elapsed = it.elapsed + dt) }.filter { it.elapsed < it.duration }.toMutableList()
        val effects = cur.effects.map { it.copy(elapsed = it.elapsed + dt) }.filter { it.elapsed < it.duration }.toMutableList()
        val towers = cur.towers.toMutableList()
        val allies = cur.allies.toMutableList()

        // Cooldowns & timers
        val hotSauceCd = max(0f, cur.hotSauceCooldown - dt)
        bossBannerTimer = max(0f, bossBannerTimer - dt)
        toastTimer = max(0f, toastTimer - dt)

        // 1. Spawning
        if (cur.waveActive) {
            waveElapsed += dt
            val it = waveQueue.iterator()
            while (it.hasNext()) {
                val sp = it.next()
                if (sp.spawnAtElapsed <= waveElapsed) {
                    val path = cur.stage.paths.getOrElse(sp.laneIndex) { cur.stage.paths.first() }
                    val endlessScale = if (cur.stage.isEndless) {
                        1f + (cur.waveIndex - 1).coerceAtLeast(0) * 0.14f
                    } else 1f
                    val hp = sp.type.baseHp * cur.stage.hpMultiplier * endlessScale
                    enemies += EnemyEntity(
                        id = nextEnemyId++,
                        type = sp.type,
                        pathIndex = sp.laneIndex,
                        hp = hp,
                        maxHp = hp,
                        waypointIndex = 0,
                        segmentProgress = 0f,
                        distanceTraveled = 0f,
                        position = path.first(),
                        bobPhase = Random.nextFloat() * 6.28f
                    )
                    discoveredNow += sp.type.name
                    it.remove()
                }
            }
        }

        // 2. Ground Zones affect enemies
        for (z in zones) {
            for (i in enemies.indices) {
                var e = enemies[i]
                if (e.hp <= 0f || e.position.distanceTo(z.position) > z.radius) continue
                when (z.kind) {
                    GroundZoneKind.HOT_SAUCE -> if (!CombatHelpers.isCurrentlyFlying(e)) {
                        e = e.copy(hp = e.hp - 22f * dt)
                        e = CombatHelpers.addBurnStacks(e, 1, 2f, 12f)
                    }
                    GroundZoneKind.TRIPLE_CHEESE -> if (!CombatHelpers.isCurrentlyFlying(e)) {
                        e = e.copy(
                            slowTimer = max(e.slowTimer, 2.0f),
                            slowFactor = min(e.slowFactor, 0.42f),
                            stunTimer = if (z.elapsed < 0.25f) max(e.stunTimer, 0.2f) else e.stunTimer
                        )
                    }
                    GroundZoneKind.MELTED_ICE -> if (!CombatHelpers.isCurrentlyFlying(e)) {
                        e = e.copy(slideBackTimer = max(e.slideBackTimer, 0.6f), slowTimer = max(e.slowTimer, 1.0f), slowFactor = min(e.slowFactor, 0.6f))
                    }
                    GroundZoneKind.SOUP_SPILL -> if (!CombatHelpers.isCurrentlyFlying(e)) {
                        val ramp = 1f + (z.elapsed / z.duration) * 1.4f
                        e = e.copy(
                            hp = e.hp - 26f * ramp * dt,
                            slowTimer = max(e.slowTimer, 1.0f),
                            slowFactor = min(e.slowFactor, 0.55f)
                        )
                        e = CombatHelpers.addBurnStacks(e, 1, 2.2f, 14f)
                    }
                }
                enemies[i] = e
            }
        }

        // 3. Allies update (block, fight, drain HP, throw cans if Mate)
        val newDrunkSpawns = mutableListOf<AllyEntity>()
        val allyIter = allies.listIterator()
        while (allyIter.hasNext()) {
            var a = allyIter.next()
            if (a.hpDrainPerSec > 0f) {
                a = a.copy(hp = a.hp - a.hpDrainPerSec * dt)
            }
            if (a.hp <= 0f) {
                allyIter.remove()
                continue
            }
            val cd = max(0f, a.attackCooldown - dt)
            val swing = max(0f, a.swingAnim - dt)
            val aggroRange = if (a.canHitAir) 0.26f else 0.11f
            val targetIdx = enemies.indexOfFirst { e ->
                e.hp > 0f && e.position.distanceTo(a.position) <= aggroRange &&
                    (a.canHitAir || !CombatHelpers.isCurrentlyFlying(e))
            }
            if (targetIdx >= 0 && cd <= 0f) {
                val target = enemies[targetIdx]
                a = a.copy(facingRight = target.position.x >= a.position.x, swingAnim = 0.25f, attackCooldown = a.attackInterval)
                if (a.spreadDrunk && !target.type.isBoss && !target.type.isFlying && Random.nextFloat() < 0.28f) {
                    newDrunkSpawns += CombatHelpers.turnEnemyToAlly(target, a.ownerPadId, Level4Branch.ALCOHOL_ALCOHOLISM) { nextAllyId++ }
                    enemies[targetIdx] = target.copy(hp = -1f)
                } else if (a.isAoe) {
                    for (j in enemies.indices) {
                        if (enemies[j].position.distanceTo(a.position) <= 0.12f && !CombatHelpers.isCurrentlyFlying(enemies[j])) {
                            enemies[j] = CombatHelpers.applyDamage(enemies[j], a.damage)
                        }
                    }
                    effects += EffectEntity(nextEffectId++, EffectKind.HIT_SPARK, target.position, 0.06f, 0f, 0.28f)
                } else {
                    enemies[targetIdx] = CombatHelpers.applyDamage(target, a.damage)
                    effects += EffectEntity(nextEffectId++, EffectKind.HIT_SPARK, target.position, 0.03f, 0f, 0.2f)
                }
                // Enemy strikes blocking melee ally back
                if (!target.type.isFlying && target.position.distanceTo(a.position) <= 0.06f) {
                    val retal = if (target.type.isBoss) 38f else if (target.type.kitchenDamage >= 2) 18f else 9f
                    a = a.copy(hp = a.hp - retal * dt * 2.5f)
                }
            } else {
                a = a.copy(attackCooldown = cd, swingAnim = swing)
            }
            allyIter.set(a)
        }
        allies += newDrunkSpawns

        // 4. Move enemies along paths, apply DoTs, handle Kitchen breaches
        val keptEnemies = mutableListOf<EnemyEntity>()
        for (raw in enemies) {
            var e = raw.copy(
                hitFlash = max(0f, raw.hitFlash - dt),
                bobPhase = raw.bobPhase + dt * 5f,
                slowTimer = max(0f, raw.slowTimer - dt),
                stunTimer = max(0f, raw.stunTimer - dt),
                fearTimer = max(0f, raw.fearTimer - dt),
                slideBackTimer = max(0f, raw.slideBackTimer - dt),
                groundedTimer = max(0f, raw.groundedTimer - dt),
                burnTimer = max(0f, raw.burnTimer - dt)
            )
            if (e.slowTimer <= 0f) e = e.copy(slowFactor = 1f)
            if (e.burnTimer > 0f) {
                e = e.copy(hp = e.hp - e.burnDps * dt)
            } else if (e.burnStacks > 0) {
                e = e.copy(burnStacks = 0, burnDps = 0f)
            }

            if (e.hp <= 0f) {
                if (raw.hp > -0.5f) {
                    gold += e.type.goldReward
                    score += e.type.scoreReward
                    enemiesDefeated++
                }
                continue
            }

            val blocker = if (!CombatHelpers.isCurrentlyFlying(e)) {
                allies.firstOrNull { a -> a.hp > 0f && a.position.distanceTo(e.position) <= 0.048f && a.kind != AllyKind.MATE_ALLY }
            } else null
            if (blocker != null && e.fearTimer <= 0f && e.slideBackTimer <= 0f) {
                keptEnemies += e.copy(blockedByAllyId = blocker.id)
                continue
            }

            val path = cur.stage.paths.getOrElse(e.pathIndex) { cur.stage.paths.first() }
            if (e.stunTimer > 0f) {
                keptEnemies += e.copy(blockedByAllyId = null)
                continue
            }
            val moveForward = e.fearTimer <= 0f && e.slideBackTimer <= 0f
            val speedMult = if (e.slideBackTimer > 0f) 0.72f else e.slowFactor
            val stepDist = e.type.baseSpeed * cur.stage.speedMultiplier * speedMult * dt
            val (moved, reachedGate) = CombatHelpers.moveEnemyAlongPath(e.copy(blockedByAllyId = null), path, stepDist, moveForward)
            if (reachedGate && moveForward) {
                if (moved.pacified) {
                    effects += EffectEntity(nextEffectId++, EffectKind.FLOATING_TEXT, path.last(), 0.04f, 0f, 1.0f, "PACIFIED! 0 HP")
                } else {
                    var dmg = moved.type.kitchenDamage
                    if (shieldHp > 0) {
                        val absorbed = min(shieldHp, dmg)
                        shieldHp -= absorbed
                        dmg -= absorbed
                    }
                    kitchenHp = max(0, kitchenHp - dmg)
                    effects += EffectEntity(nextEffectId++, EffectKind.GATE_DAMAGE, path.last(), 0.11f, 0f, 0.7f, "-${moved.type.kitchenDamage} HP")
                }
            } else {
                keptEnemies += moved
            }
        }
        enemies.clear()
        enemies += keptEnemies

        // 5. Chef Hero update
        var hero = cur.hero.copy(
            attackCooldown = max(0f, cur.hero.attackCooldown - dt),
            skillCooldown = max(0f, cur.hero.skillCooldown - dt),
            swingAnim = max(0f, cur.hero.swingAnim - dt)
        )
        val haste = (if (hero.energyDrinkActive) 1.65f else 1f) * (if (hero.smokeBreakActive) 2.1f else 1f)
        val distToTarget = hero.position.distanceTo(hero.targetPosition)
        if (distToTarget > 0.01f) {
            val step = 0.25f * haste * dt
            val t = min(1f, step / distToTarget)
            val nx = hero.position.x + (hero.targetPosition.x - hero.position.x) * t
            val ny = hero.position.y + (hero.targetPosition.y - hero.position.y) * t
            hero = hero.copy(
                position = Vec2(nx, ny),
                facingRight = hero.targetPosition.x >= hero.position.x,
                walkPhase = hero.walkPhase + dt * 7f * haste
            )
        }
        if (hero.autoAttackEnabled && hero.attackCooldown <= 0f) {
            val reach = if (hero.smokeBreakActive) 0.24f else 0.145f
            val tgtIdx = enemies.indexOfFirst { it.hp > 0f && it.position.distanceTo(hero.position) <= reach }
            if (tgtIdx >= 0) {
                val pinLv = prog.perkLevels["iron_pin"] ?: 0
                val dmg = 26f * (1f + pinLv * 0.30f) * (if (hero.smokeBreakActive) 3.0f else 1f)
                val target = enemies[tgtIdx]
                enemies[tgtIdx] = CombatHelpers.applyDamage(target, dmg)
                hero = hero.copy(
                    attackCooldown = 0.62f / haste,
                    swingAnim = 0.25f,
                    facingRight = target.position.x >= hero.position.x
                )
                effects += EffectEntity(nextEffectId++, EffectKind.HIT_SPARK, target.position, 0.045f, 0f, 0.22f)
            }
        }

        // 6. Towers update (strict range + exact targeting rules + all 18 Lv4 branches!)
        val activeEnemyCount = enemies.count { it.hp > 0f }
        for (ti in towers.indices) {
            var tw = towers[ti]
            val stats = TowerDefenseStats.statsFor(tw.type, tw.level, tw.branch, sharpLv)
            var cd = max(0f, tw.cooldownTimer - dt)
            var spTimer = max(0f, tw.spawnTimer - dt)
            var recoil = max(0f, tw.recoil - dt * 4f)

            // Oven periodically respawns dead Gingerbread men
            if (tw.type == TowerType.OVEN) {
                val alive = allies.count { it.ownerPadId == tw.padId && it.hp > 0f }
                if (alive < 3 && spTimer <= 0f) {
                    val replacements = CombatHelpers.buildOvenSoldiers(tw, cur.stage.paths, 1) { nextAllyId++ }
                    allies += replacements
                    spTimer = if (tw.branch == Level4Branch.OVEN_ARMOUR) 4.2f else 3.4f
                }
                towers[ti] = tw.copy(spawnTimer = spTimer, cooldownTimer = cd, recoil = recoil)
                continue
            }

            // Chili Ring: continuous ramping beam!
            if (tw.branch == Level4Branch.CHILI_RING) {
                val tgtIdx = enemies.indexOfFirst { it.id == tw.beamTargetId && it.hp > 0f && tw.position.distanceTo(it.position) <= stats.range }
                    .takeIf { it >= 0 }
                    ?: TowerDefenseStats.selectTarget(enemies, tw, stats.range)?.let { picked -> enemies.indexOfFirst { it.id == picked.id } } ?: -1
                if (tgtIdx >= 0) {
                    val tgt = enemies[tgtIdx]
                    val ramp = if (tgt.id == tw.beamTargetId) min(4f, tw.beamRampTime + dt) else 0f
                    val dps = stats.damage * (1.8f + ramp * 1.6f)
                    enemies[tgtIdx] = CombatHelpers.applyDamage(tgt, dps * dt)
                    tw = tw.copy(beamTargetId = tgt.id, beamRampTime = ramp, aimAngle = atan2(tgt.position.y - tw.position.y, tgt.position.x - tw.position.x))
                } else {
                    tw = tw.copy(beamTargetId = null, beamRampTime = 0f)
                }
                towers[ti] = tw
                continue
            }

            val target = TowerDefenseStats.selectTarget(enemies, tw, stats.range)
            if (target != null && cd <= 0f) {
                cd = stats.fireInterval
                recoil = 1f
                val aim = atan2(target.position.y - tw.position.y, target.position.x - tw.position.x)
                tw = tw.copy(aimAngle = aim)

                when (tw.type) {
                    TowerType.ICE_CREAM -> if (tw.branch == Level4Branch.ICE_FREEZER) {
                        for (ei in enemies.indices) {
                            val e = enemies[ei]
                            if (e.hp > 0f && tw.position.distanceTo(e.position) <= stats.range) {
                                enemies[ei] = CombatHelpers.applyDamage(e, stats.damage).copy(
                                    slowTimer = max(e.slowTimer, 1.5f),
                                    slowFactor = min(e.slowFactor, stats.slowFactor)
                                )
                            }
                        }
                        effects += EffectEntity(nextEffectId++, EffectKind.FROST_NOVA, tw.position, stats.range, 0f, 0.35f)
                    } else {
                        projectiles += ProjectileEntity(
                            id = nextProjectileId++, from = tw.position, position = tw.position,
                            targetId = target.id, targetFallback = target.position,
                            speed = stats.projectileSpeed, damage = stats.damage, towerType = tw.type,
                            branch = tw.branch, level = tw.level, splashRadius = stats.splashRadius,
                            appliesSlow = true, slowFactor = stats.slowFactor, ownerPadId = tw.padId
                        )
                    }

                    TowerType.CHILI -> if (tw.branch == Level4Branch.CHILI_FLAMES) {
                        enemies.filter { it.hp > 0f && tw.position.distanceTo(it.position) <= stats.range }.take(3).forEach { multi ->
                            projectiles += ProjectileEntity(
                                id = nextProjectileId++, from = tw.position, position = tw.position,
                                targetId = multi.id, targetFallback = multi.position,
                                speed = stats.projectileSpeed, damage = stats.damage, towerType = tw.type,
                                branch = tw.branch, level = tw.level, splashRadius = stats.splashRadius,
                                appliesBurn = true, ownerPadId = tw.padId
                            )
                        }
                    } else {
                        projectiles += ProjectileEntity(
                            id = nextProjectileId++, from = tw.position, position = tw.position,
                            targetId = target.id, targetFallback = target.position,
                            speed = stats.projectileSpeed, damage = stats.damage, towerType = tw.type,
                            branch = tw.branch, level = tw.level, splashRadius = 0f,
                            appliesBurn = stats.appliesBurn, ownerPadId = tw.padId
                        )
                    }

                    TowerType.PIZZA -> {
                        projectiles += ProjectileEntity(
                            id = nextProjectileId++, from = tw.position, position = tw.position,
                            targetId = target.id, targetFallback = target.position,
                            speed = stats.projectileSpeed, damage = stats.damage, towerType = tw.type,
                            branch = tw.branch, level = tw.level, splashRadius = stats.splashRadius,
                            ownerPadId = tw.padId
                        )
                    }

                    TowerType.CHEESE -> {
                        if (tw.branch == Level4Branch.CHEESE_CHARCUTERIE) {
                            val idx = enemies.indexOfFirst { it.id == target.id }
                            if (idx >= 0) {
                                enemies[idx] = enemies[idx].copy(pacified = true, hitFlash = 0.2f)
                                effects += EffectEntity(nextEffectId++, EffectKind.FLOATING_TEXT, target.position, 0.04f, 0f, 0.8f, "PACIFIED")
                            }
                        } else {
                            val newAffected = tw.cheeseAffectedEnemyIds.toMutableSet()
                            for (ei in enemies.indices) {
                                var e = enemies[ei]
                                if (e.hp > 0f && e.position.distanceTo(target.position) <= stats.splashRadius) {
                                    val bonus = if (tw.branch == Level4Branch.CHEESE_BLUE_MOLD && newAffected.contains(e.id)) 1.6f else 1f
                                    e = CombatHelpers.applyDamage(e, stats.damage * bonus)
                                    if (tw.branch == Level4Branch.CHEESE_BLUE_MOLD && !newAffected.contains(e.id)) {
                                        e = e.copy(fearTimer = 5.5f)
                                        newAffected += e.id
                                    } else if (Random.nextFloat() < 0.24f) {
                                        e = e.copy(fearTimer = max(e.fearTimer, 3.0f))
                                    }
                                    enemies[ei] = e
                                }
                            }
                            tw = tw.copy(cheeseAffectedEnemyIds = newAffected)
                            effects += EffectEntity(nextEffectId++, EffectKind.GARLIC_WAVE, target.position, stats.splashRadius, 0f, 0.45f)
                        }
                    }

                    TowerType.KEBABS -> {
                        if (tw.branch == Level4Branch.KEBAB_SKEWER) {
                            val idx = enemies.indexOfFirst { it.id == target.id }
                            if (idx >= 0) {
                                val e = enemies[idx]
                                val dmg = if (e.hp / e.maxHp < 0.45f && !e.type.isBoss) e.hp + 10f else e.maxHp * 0.45f
                                enemies[idx] = CombatHelpers.applyDamage(e, dmg).copy(stunTimer = max(e.stunTimer, 0.35f))
                                effects += EffectEntity(nextEffectId++, EffectKind.SKEWER_LINE, target.position, 0.14f, 0f, 0.42f, "SKEWER!")
                            }
                        } else {
                            val hits = if (tw.branch == Level4Branch.KEBAB_FLAME_GRILL) 3 else 1
                            enemies.filter { it.hp > 0f && tw.position.distanceTo(it.position) <= stats.range && !CombatHelpers.isCurrentlyFlying(it) }
                                .sortedByDescending { it.distanceTraveled }.take(hits).forEach { foe ->
                                    val idx = enemies.indexOfFirst { it.id == foe.id }
                                    if (idx >= 0) {
                                        var updated = CombatHelpers.applyDamage(enemies[idx], stats.damage).copy(stunTimer = max(enemies[idx].stunTimer, 0.2f))
                                        if (stats.appliesBurn) updated = CombatHelpers.addBurnStacks(updated, 1, 3.0f)
                                        enemies[idx] = updated
                                        effects += EffectEntity(nextEffectId++, EffectKind.KEBAB_SPIKE, foe.position, 0.05f, 0f, 0.32f)
                                    }
                                }
                        }
                    }

                    TowerType.SOUP -> {
                        val groundDur = if (tw.branch == Level4Branch.SOUP_CHOWDER) 5.0f else 3.0f
                        val vuln = if (tw.branch == Level4Branch.SOUP_CHOWDER) 0.45f else 0f
                        for (ei in enemies.indices) {
                            val e = enemies[ei]
                            if (e.hp > 0f && e.position.distanceTo(target.position) <= stats.splashRadius) {
                                enemies[ei] = CombatHelpers.applyDamage(e, stats.damage).copy(
                                    groundedTimer = max(e.groundedTimer, groundDur),
                                    vulnBonus = max(e.vulnBonus, vuln)
                                )
                            }
                        }
                        if (tw.branch == Level4Branch.SOUP_SPILL) {
                            zones += GroundZone(nextZoneId++, GroundZoneKind.SOUP_SPILL, target.position, 0.11f, 0f, 4.5f)
                        }
                        effects += EffectEntity(nextEffectId++, EffectKind.SPLASH_RING, target.position, stats.splashRadius, 0f, 0.4f, "SPLASH!")
                    }

                    TowerType.ALCOHOL -> {
                        val idx = enemies.indexOfFirst { it.id == target.id && !it.type.isBoss && !CombatHelpers.isCurrentlyFlying(it) }
                        if (idx >= 0) {
                            val converted = enemies[idx]
                            allies += CombatHelpers.turnEnemyToAlly(converted, tw.padId, tw.branch) { nextAllyId++ }
                            enemies[idx] = converted.copy(hp = -1f)
                            effects += EffectEntity(
                                nextEffectId++, EffectKind.FLOATING_TEXT, converted.position, 0.04f, 0f, 1.0f,
                                if (tw.branch == Level4Branch.ALCOHOL_MATES) "MATE!" else "DRUNK!"
                            )
                        }
                    }

                    TowerType.SHELLFISH -> {
                        if (tw.branch == Level4Branch.SHELLFISH_ROTTEN) {
                            val chance = (0.35f / max(1, activeEnemyCount)).coerceIn(0.02f, 0.55f)
                            for (ei in enemies.indices) {
                                val e = enemies[ei]
                                if (e.hp > 0f && tw.position.distanceTo(e.position) <= stats.range) {
                                    if (!e.type.isBoss && Random.nextFloat() < chance) {
                                        enemies[ei] = e.copy(hp = 0f)
                                        effects += EffectEntity(nextEffectId++, EffectKind.INSTAKILL_FLASH, e.position, 0.07f, 0f, 0.45f, "KO!")
                                    } else {
                                        enemies[ei] = CombatHelpers.applyDamage(e, stats.damage)
                                    }
                                }
                            }
                        } else {
                            // Exact Shellfish scaling: 1 enemy = 100% instakill!
                            val instakillChance = (1f / max(1, activeEnemyCount)).coerceIn(0.04f, 1f)
                            val idx = enemies.indexOfFirst { it.id == target.id }
                            if (idx >= 0) {
                                val e = enemies[idx]
                                if (!e.type.isBoss && (activeEnemyCount <= 1 || Random.nextFloat() < instakillChance)) {
                                    enemies[idx] = e.copy(hp = 0f)
                                    effects += EffectEntity(nextEffectId++, EffectKind.INSTAKILL_FLASH, e.position, 0.09f, 0f, 0.55f, "SNAP! KO!")
                                } else {
                                    enemies[idx] = CombatHelpers.applyDamage(e, stats.damage)
                                    effects += EffectEntity(nextEffectId++, EffectKind.HIT_SPARK, e.position, 0.045f, 0f, 0.25f)
                                }
                            }
                        }
                    }

                    else -> Unit
                }
            }
            towers[ti] = tw.copy(cooldownTimer = cd, spawnTimer = spTimer, recoil = recoil)
        }

        // 7. Projectiles update
        val nextProjectiles = mutableListOf<ProjectileEntity>()
        for (p in projectiles) {
            if (p.velocityOverride != null) {
                val np = Vec2(p.position.x + p.velocityOverride.x * dt, p.position.y + p.velocityOverride.y * dt)
                val life = p.lifeRemaining - dt
                val hitIdx = enemies.indexOfFirst { it.hp > 0f && it.position.distanceTo(np) <= 0.055f && !CombatHelpers.isCurrentlyFlying(it) }
                if (hitIdx >= 0) {
                    enemies[hitIdx] = CombatHelpers.applyDamage(enemies[hitIdx], p.damage)
                    effects += EffectEntity(nextEffectId++, EffectKind.HIT_SPARK, np, 0.03f, 0f, 0.2f)
                } else if (life > 0f && np.x in -0.1f..1.1f && np.y in -0.1f..1.1f) {
                    nextProjectiles += p.copy(position = np, lifeRemaining = life)
                }
                continue
            }
            val tgt = enemies.firstOrNull { it.id == p.targetId && it.hp > 0f }
            val dest = tgt?.position ?: p.targetFallback
            val dist = p.position.distanceTo(dest)
            val step = p.speed * dt
            if (dist <= step + 0.024f) {
                // Impact!
                if (p.splashRadius > 0f) {
                    for (ei in enemies.indices) {
                        var e = enemies[ei]
                        if (e.hp > 0f && e.position.distanceTo(dest) <= p.splashRadius &&
                            (p.towerType != TowerType.PIZZA || !CombatHelpers.isCurrentlyFlying(e))
                        ) {
                            e = CombatHelpers.applyDamage(e, p.damage)
                            if (p.appliesSlow) e = e.copy(slowTimer = max(e.slowTimer, 2.2f), slowFactor = min(e.slowFactor, p.slowFactor))
                            if (p.appliesBurn) e = CombatHelpers.addBurnStacks(e, 1, 3.5f)
                            enemies[ei] = e
                        }
                    }
                    if (p.branch == Level4Branch.PIZZA_SLICES && !p.isShrapnel) {
                        nextProjectiles += CombatHelpers.buildPizzaShrapnel(dest, p.damage, 0.28f, p.level, p.ownerPadId) { nextProjectileId++ }
                    }
                    if (p.branch == Level4Branch.PIZZA_TRIPLE_CHEESE) {
                        zones += GroundZone(nextZoneId++, GroundZoneKind.TRIPLE_CHEESE, dest, p.splashRadius, 0f, 2.6f)
                    }
                    if (p.branch == Level4Branch.ICE_MELT) {
                        zones += GroundZone(nextZoneId++, GroundZoneKind.MELTED_ICE, dest, p.splashRadius, 0f, 2.6f)
                    }
                    effects += EffectEntity(nextEffectId++, EffectKind.SPLASH_RING, dest, p.splashRadius, 0f, 0.32f)
                } else {
                    val idx = enemies.indexOfFirst { it.id == p.targetId && it.hp > 0f }
                    if (idx >= 0) {
                        var e = CombatHelpers.applyDamage(enemies[idx], p.damage)
                        if (p.appliesSlow) e = e.copy(slowTimer = max(e.slowTimer, 2.0f), slowFactor = min(e.slowFactor, p.slowFactor))
                        if (p.appliesBurn) e = CombatHelpers.addBurnStacks(e, 1, 3.0f)
                        enemies[idx] = e
                    }
                    effects += EffectEntity(nextEffectId++, EffectKind.HIT_SPARK, dest, 0.025f, 0f, 0.16f)
                }
            } else {
                val t = step / dist
                val np = Vec2(p.position.x + (dest.x - p.position.x) * t, p.position.y + (dest.y - p.position.y) * t)
                nextProjectiles += p.copy(position = np, targetFallback = dest)
            }
        }

        // 8. Continuous auto-timed waves (NO breaks!) & Lobster respawn
        var waveActive = cur.waveActive
        var waveIndex = cur.waveIndex
        var nextWaveCountdown = cur.nextWaveCountdown
        var nextWaveTotalSeconds = cur.nextWaveTotalSeconds
        var bossBanner = if (bossBannerTimer > 0f) cur.bossIncomingBanner else null
        var toastMsg = if (toastTimer > 0f) cur.statusToast else null
        var phase = cur.phase
        var starsEarned = cur.starsEarned
        var cigsEarned = cur.cigsEarned

        if (waveActive && phase == GamePhase.PLAYING) {
            val hasMoreWavesBeforeLaunch = cur.stage.isEndless || waveIndex < cur.totalWaves
            // Tick countdown timer to auto-launch the next wave!
            if (hasMoreWavesBeforeLaunch) {
                nextWaveCountdown = max(0f, nextWaveCountdown - dt)
            }

            val currentCleared = waveQueue.isEmpty() && enemies.isEmpty()
            val shouldAutoLaunchNext = hasMoreWavesBeforeLaunch && (nextWaveCountdown <= 0f || currentCleared)

            if (shouldAutoLaunchNext) {
                // Award completion bonus for finishing wave before launching next
                gold += activeWaveBonusGold
                // Respawn dead Giant Lobsters between waves
                towers.filter { it.branch == Level4Branch.SHELLFISH_LOBSTER }.forEach { lt ->
                    val alive = allies.any { it.ownerPadId == lt.padId && it.kind == AllyKind.LOBSTER && it.hp > 0f }
                    if (!alive) allies += CombatHelpers.buildLobsterAlly(lt, cur.stage.paths) { nextAllyId++ }
                }

                val nextWave = nextWaveFor(cur.stage, waveIndex)
                enqueueWave(nextWave, baseOffset = waveElapsed + 0.1f, cur.stage.paths.size)
                activeWaveBonusGold = nextWave.bonusGold
                waveIndex++
                val hasMore = cur.stage.isEndless || waveIndex < cur.totalWaves
                nextWaveCountdown = if (hasMore) nextWave.autoNextSeconds else 0f
                nextWaveTotalSeconds = nextWaveCountdown
                if (nextWave.groups.any { it.type.isBoss }) {
                    bossBanner = nextWave.title
                    bossBannerTimer = 3.4f
                }
                toastMsg = "Wave ${nextWave.waveNumber}: ${nextWave.title}"
                toastTimer = 2.4f
            } else if (!cur.stage.isEndless && currentCleared && waveIndex >= cur.totalWaves && kitchenHp > 0) {
                waveActive = false
                if (!activeWaveRewardClaimed) {
                    gold += activeWaveBonusGold
                    activeWaveRewardClaimed = true
                }
                phase = GamePhase.VICTORY
                starsEarned = TowerDefenseStats.calculateStars(kitchenHp, cur.maxKitchenHp)
                cigsEarned = TowerDefenseStats.calculateCigsReward(cur.stage, starsEarned, waveIndex)
                recordMatchResult(cur.stage, score, starsEarned, cigsEarned, waveIndex, discoveredNow)
            }
        }

        if (kitchenHp <= 0 && phase != GamePhase.DEFEAT) {
            phase = GamePhase.DEFEAT
            waveActive = false
            starsEarned = 0
            cigsEarned = if (cur.stage.isEndless) {
                max(15, waveIndex * 6)
            } else {
                TowerDefenseStats.calculateCigsReward(cur.stage, 0, waveIndex)
            }
            recordMatchResult(cur.stage, score, 0, cigsEarned, waveIndex, discoveredNow)
        } else if (discoveredNow.isNotEmpty()) {
            recordDiscoveredEnemies(discoveredNow)
        }

        val canCallEarly = waveActive && (cur.stage.isEndless || waveIndex < cur.totalWaves)
        val earlyBonus = if (canCallEarly) calculateEarlyGold(nextWaveCountdown) else 0

        _gameState.value = cur.copy(
            phase = phase,
            kitchenHp = kitchenHp,
            shieldHp = shieldHp,
            gold = gold,
            score = score,
            waveIndex = waveIndex,
            waveActive = waveActive,
            canCallWaveEarly = canCallEarly,
            nextWaveCountdown = nextWaveCountdown,
            nextWaveTotalSeconds = nextWaveTotalSeconds,
            earlyWaveBonusGold = earlyBonus,
            hotSauceCooldown = hotSauceCd,
            towers = towers,
            allies = allies,
            enemies = enemies,
            projectiles = nextProjectiles,
            groundZones = zones,
            effects = effects,
            hero = hero,
            starsEarned = starsEarned,
            cigsEarned = cigsEarned,
            enemiesDefeated = enemiesDefeated,
            bossIncomingBanner = bossBanner,
            statusToast = toastMsg
        )
    }

    private fun recordDiscoveredEnemies(newIds: Set<String>) {
        if (newIds.isEmpty()) return
        val curSet = _progress.value.discoveredEnemies
        if (curSet.containsAll(newIds)) return
        viewModelScope.launch {
            progressStore.saveProgress { p -> p.copy(discoveredEnemies = p.discoveredEnemies + newIds) }
        }
    }

    private fun recordMatchResult(
        stage: StageDefinition,
        score: Int,
        stars: Int,
        cigsEarned: Int,
        waveReached: Int,
        discovered: Set<String>
    ) {
        if (matchResultRecorded) return
        matchResultRecorded = true
        viewModelScope.launch {
            progressStore.saveProgress { p ->
                if (stage.isEndless) {
                    val prevWave = p.endlessBestWaves[stage.id] ?: 0
                    val nextEndless = if (waveReached > prevWave) {
                        p.endlessBestWaves + (stage.id to waveReached)
                    } else p.endlessBestWaves
                    val nextRuns = (p.playerRuns + LeaderboardEntry(
                        0, p.chefName, score, 3, "${stage.name} (W$waveReached)", isPlayer = true
                    )).sortedByDescending { it.score }.take(8)
                    return@saveProgress p.copy(
                        cigs = p.cigs + cigsEarned,
                        discoveredEnemies = p.discoveredEnemies + discovered,
                        endlessBestWaves = nextEndless,
                        bestScore = max(p.bestScore, score),
                        playerRuns = nextRuns
                    )
                }

                val prevBest = p.stageBestStars[stage.id] ?: 0
                val gainedNewStars = max(0, stars - prevBest)
                val dailyBonus = if (stage.isDaily && stars > 0) {
                    val key = stage.id.removePrefix("daily_")
                    if (!p.completedDailyKeys.contains(key)) 2 else 0
                } else 0
                val nextRuns = if (stars > 0) {
                    (p.playerRuns + LeaderboardEntry(0, p.chefName, score, stars, stage.name, isPlayer = true))
                        .sortedByDescending { it.score }
                        .take(8)
                } else p.playerRuns

                val updatedBase = p.copy(
                    totalStars = p.totalStars + gainedNewStars + dailyBonus,
                    cigs = p.cigs + cigsEarned,
                    discoveredEnemies = p.discoveredEnemies + discovered,
                    stageBestStars = if (stars > prevBest) p.stageBestStars + (stage.id to stars) else p.stageBestStars,
                    completedDailyKeys = if (stage.isDaily && stars > 0) p.completedDailyKeys + stage.id.removePrefix("daily_") else p.completedDailyKeys,
                    bestScore = max(p.bestScore, score),
                    playerRuns = nextRuns
                )
                val autoSkins = GameCatalog.unlockedActSkinsFor(updatedBase)
                updatedBase.copy(unlockedSkins = updatedBase.unlockedSkins + autoSkins)
            }
        }
    }
}
