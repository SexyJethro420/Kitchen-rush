package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SmokingRooms
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.Upgrade
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.game.GamePhase
import com.example.game.GameUiState
import com.example.game.Level4Branch
import com.example.game.PixelSpriteCatalog
import com.example.game.TowerDefenseStats
import com.example.game.TowerEntity
import com.example.game.TowerType
import com.example.game.Vec2
import com.example.ui.theme.BasilGreen
import com.example.ui.theme.BerryPlum
import com.example.ui.theme.CheddarGold
import com.example.ui.theme.ChiliRed
import com.example.ui.theme.EspressoInk
import com.example.ui.theme.FrostMint
import com.example.ui.theme.OvenGlow
import com.example.ui.theme.WarmIvory

import com.example.game.StoryCatalog

@Composable
fun GameScreen(
    state: GameUiState,
    unlockedTowers: Set<String>,
    onFieldTap: (Vec2) -> Unit,
    onStartWave: () -> Unit,
    onCallWaveEarly: () -> Unit,
    onBuildTower: (Int, TowerType) -> Unit,
    onUpgradeTower: (Int) -> Unit,
    onChooseBranch: (Int, Level4Branch) -> Unit,
    onSellTower: (Int) -> Unit,
    onCyclePriority: (Int) -> Unit,
    onClearSelection: () -> Unit,
    onToggleHotSauce: () -> Unit,
    onToggleHeroAutoAttack: () -> Unit,
    onActivateHeroSkill: () -> Unit,
    onCastBurntToast: () -> Unit,
    onCastSmokeBreak: () -> Unit,
    onToggleSpeed: () -> Unit,
    onTogglePause: () -> Unit,
    onRestart: () -> Unit,
    onExit: () -> Unit,
    onHome: () -> Unit,
    onNextStage: () -> Unit,
    onDismissDialogue: () -> Unit,
    onOpenFinalTwist: () -> Unit,
    onCompleteFinalTwist: () -> Unit
) {
    BackHandler {
        when {
            state.isFinalTwistOpen -> onCompleteFinalTwist()
            state.introDialogue.isNotEmpty() -> onDismissDialogue()
            state.selectedPadId != null || state.isTargetingHotSauce || state.isHeroSelected -> onClearSelection()
            state.phase == GamePhase.PLAYING || state.phase == GamePhase.PREP -> onTogglePause()
            else -> onExit()
        }
    }

    val selectedTower = state.selectedPadId?.let { id -> state.towers.firstOrNull { it.padId == id } }

    Box(modifier = Modifier.fillMaxSize().background(EspressoInk)) {
        BattlefieldCanvas(
            state = state,
            onFieldTap = onFieldTap,
            modifier = Modifier.fillMaxSize()
        )

        // Ultra-compact single-row top-left HUD bar (minimal gaps, maximum battlefield view)
        CornerControlsHud(
            state = state,
            onStartWave = onStartWave,
            onCallWaveEarly = onCallWaveEarly,
            onToggleHotSauce = onToggleHotSauce,
            onToggleHeroAutoAttack = onToggleHeroAutoAttack,
            onActivateHeroSkill = onActivateHeroSkill,
            onCastBurntToast = onCastBurntToast,
            onCastSmokeBreak = onCastSmokeBreak,
            onToggleSpeed = onToggleSpeed,
            onTogglePause = onTogglePause,
            modifier = Modifier
                .align(Alignment.TopStart)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(start = 4.dp, top = 2.dp)
        )

        // Boss Incoming / Status Toast Banner tucked neatly at top-right
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(top = 6.dp, end = 8.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            AnimatedVisibility(visible = state.bossIncomingBanner != null, enter = fadeIn(), exit = fadeOut()) {
                state.bossIncomingBanner?.let { banner ->
                    Surface(
                        color = ChiliRed,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(2.5.dp, EspressoInk),
                        shadowElevation = 5.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.Whatshot, contentDescription = null, tint = CheddarGold, modifier = Modifier.size(16.dp))
                            BoldCheeseText(text = banner, height = 18.dp)
                        }
                    }
                }
            }

            AnimatedVisibility(visible = state.statusToast != null, enter = fadeIn(), exit = fadeOut()) {
                state.statusToast?.let { toast ->
                    Surface(
                        color = EspressoInk.copy(alpha = 0.88f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.5.dp, CheddarGold)
                    ) {
                        Text(
                            text = toast,
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmIvory,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Targeting instruction pill
        AnimatedVisibility(
            visible = state.isTargetingHotSauce || state.isHeroSelected,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 12.dp)
        ) {
            Surface(
                color = if (state.isTargetingHotSauce) ChiliRed else CheddarGold,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(2.dp, EspressoInk)
            ) {
                Text(
                    text = if (state.isTargetingHotSauce) "TAP TO SPLASH HOT SAUCE!" else "TAP DESTINATION FOR CHEF HERO!",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (state.isTargetingHotSauce) WarmIvory else EspressoInk,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        // Bottom Context Panel: ONLY appears when a pad or tower is selected!
        AnimatedVisibility(
            visible = state.selectedPadId != null,
            enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            val padId = state.selectedPadId ?: 0
            if (selectedTower == null) {
                BuildTowerPanel(
                    gold = state.gold,
                    unlockedTowers = unlockedTowers,
                    onBuild = { type -> onBuildTower(padId, type) },
                    onClose = onClearSelection
                )
            } else {
                UpgradeTowerPanel(
                    tower = selectedTower,
                    gold = state.gold,
                    onUpgrade = { onUpgradeTower(padId) },
                    onChooseBranch = { branch -> onChooseBranch(padId, branch) },
                    onSell = { onSellTower(padId) },
                    onCyclePriority = { onCyclePriority(padId) },
                    onClose = onClearSelection
                )
            }
        }

        if (state.phase == GamePhase.PAUSED) {
            PauseOverlay(state.stage.name, onTogglePause, onRestart, onExit, onHome)
        }

        if (state.phase == GamePhase.VICTORY || state.phase == GamePhase.DEFEAT) {
            MatchResultOverlay(state, onNextStage, onRestart, onHome, onOpenFinalTwist)
        }

        // Per-level Stardew-style dialogue intro
        if (state.introDialogue.isNotEmpty() && state.phase != GamePhase.VICTORY && state.phase != GamePhase.DEFEAT) {
            StardewDialogueOverlay(
                lines = state.introDialogue,
                finishLabel = "DEFEND!",
                onFinish = onDismissDialogue
            )
        }

        // Finale twist sequence after beating Level 25!
        if (state.isFinalTwistOpen) {
            StardewDialogueOverlay(
                lines = StoryCatalog.finalTwistSequence,
                finishLabel = "PICNIC!",
                isFinalTwist = true,
                onFinish = onCompleteFinalTwist
            )
        }
    }
}

@Composable
private fun CornerControlsHud(
    state: GameUiState,
    onStartWave: () -> Unit,
    onCallWaveEarly: () -> Unit,
    onToggleHotSauce: () -> Unit,
    onToggleHeroAutoAttack: () -> Unit,
    onActivateHeroSkill: () -> Unit,
    onCastBurntToast: () -> Unit,
    onCastSmokeBreak: () -> Unit,
    onToggleSpeed: () -> Unit,
    onTogglePause: () -> Unit,
    modifier: Modifier = Modifier
) {
    val speedLabel = "${state.gameSpeed.toInt()}X"
    val waveText = when {
        state.stage.isEndless && state.canCallWaveEarly -> "W${state.waveIndex} ∞ ${state.nextWaveCountdown.toInt() + 1}s"
        state.stage.isEndless -> "W${state.waveIndex} ∞"
        state.canCallWaveEarly -> "W${state.waveIndex}/${state.totalWaves} ${state.nextWaveCountdown.toInt() + 1}s"
        else -> "W${state.waveIndex}/${state.totalWaves}"
    }
    val canStart = !state.waveActive && (state.stage.isEndless || state.waveIndex < state.totalWaves)
    val canEarly = state.canCallWaveEarly
    val showToastBtn = state.equippedPowers.contains("burnt_toast") && !state.burntToastUsed && state.phase == GamePhase.PLAYING
    val showSmokeBtn = state.equippedPowers.contains("smoke_break") && !state.smokeBreakUsed && state.phase == GamePhase.PLAYING

    Surface(
        color = EspressoInk.copy(alpha = 0.78f),
        shape = RoundedCornerShape(9.dp),
        border = BorderStroke(1.5.dp, EspressoInk),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 3.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CompactStatChip(Icons.Default.Favorite, ChiliRed, if (state.shieldHp > 0) "${state.kitchenHp}+${state.shieldHp}" else "${state.kitchenHp}", stringResource(R.string.cd_kitchen_hp))
            CompactStatChip(Icons.Default.MonetizationOn, CheddarGold, "${state.gold}g", stringResource(R.string.cd_gold_coins))
            CompactStatChip(Icons.Default.LocalFireDepartment, OvenGlow, waveText, stringResource(R.string.cd_wave_counter))

            CompactActionChip(
                label = when {
                    canEarly -> "+${state.earlyWaveBonusGold}g"
                    state.waveActive -> "END"
                    state.waveIndex == 0 -> "W1"
                    else -> "W${state.waveIndex + 1}"
                },
                icon = if (canEarly) Icons.Default.FastForward else Icons.Default.PlayArrow,
                bgColor = if (canEarly) OvenGlow else if (canStart) BasilGreen else MaterialTheme.colorScheme.surfaceVariant,
                fgColor = if (canEarly || canStart) WarmIvory else MaterialTheme.colorScheme.onSurfaceVariant,
                contentDesc = if (canEarly) "Call next wave early" else "Start wave",
                testTag = if (canEarly) "call_wave_early_button" else "start_wave_button",
                enabled = canStart || canEarly,
                onClick = { if (canEarly) onCallWaveEarly() else onStartWave() }
            )
            CompactActionChip(
                label = if (state.hotSauceCooldown <= 0f) "HOT" else "${state.hotSauceCooldown.toInt() + 1}s",
                icon = Icons.Default.Whatshot,
                bgColor = if (state.isTargetingHotSauce) EspressoInk else if (state.hotSauceCooldown <= 0f) ChiliRed else MaterialTheme.colorScheme.surfaceVariant,
                fgColor = if (state.isTargetingHotSauce) CheddarGold else if (state.hotSauceCooldown <= 0f) WarmIvory else MaterialTheme.colorScheme.onSurfaceVariant,
                contentDesc = stringResource(R.string.cd_hot_sauce),
                testTag = "hot_sauce_button",
                onClick = onToggleHotSauce
            )
            CompactActionChip(
                label = if (state.hero.autoAttackEnabled) "AUTO" else "MAN",
                icon = Icons.Default.TrackChanges,
                bgColor = if (state.hero.autoAttackEnabled) BasilGreen else MaterialTheme.colorScheme.surfaceVariant,
                fgColor = if (state.hero.autoAttackEnabled) WarmIvory else EspressoInk,
                contentDesc = "Toggle Hero Auto-Attack",
                testTag = "hero_auto_attack_button",
                onClick = onToggleHeroAutoAttack
            )
            CompactActionChip(
                label = if (state.hero.skillCooldown <= 0f) "HERO" else "${state.hero.skillCooldown.toInt() + 1}s",
                icon = Icons.Default.AutoAwesome,
                bgColor = if (state.hero.skillCooldown <= 0f) FrostMint else MaterialTheme.colorScheme.surfaceVariant,
                fgColor = if (state.hero.skillCooldown <= 0f) EspressoInk else MaterialTheme.colorScheme.onSurfaceVariant,
                contentDesc = stringResource(R.string.cd_hero_skill),
                testTag = "hero_skill_button",
                onClick = onActivateHeroSkill
            )
            if (showToastBtn) {
                CompactActionChip(
                    label = "BRN",
                    icon = Icons.Default.LocalFireDepartment,
                    bgColor = OvenGlow,
                    fgColor = WarmIvory,
                    contentDesc = "Burnt Toast",
                    testTag = "power_burnt_toast",
                    onClick = onCastBurntToast
                )
            }
            if (showSmokeBtn) {
                CompactActionChip(
                    label = "SMK",
                    icon = Icons.Default.SmokingRooms,
                    bgColor = BerryPlum,
                    fgColor = CheddarGold,
                    contentDesc = "Smoke Break",
                    testTag = "power_smoke_break",
                    onClick = onCastSmokeBreak
                )
            }
            CompactIconButton(
                label = speedLabel,
                icon = Icons.Default.FastForward,
                bgColor = when {
                    state.gameSpeed >= 3.5f -> ChiliRed
                    state.gameSpeed >= 1.5f -> CheddarGold
                    else -> WarmIvory
                },
                fgColor = if (state.gameSpeed >= 3.5f) WarmIvory else EspressoInk,
                contentDesc = stringResource(R.string.cd_speed_toggle),
                testTag = "speed_toggle_button",
                onClick = onToggleSpeed
            )
            CompactIconButton(
                label = null,
                icon = Icons.Default.Pause,
                bgColor = WarmIvory,
                fgColor = EspressoInk,
                contentDesc = stringResource(R.string.cd_pause_game),
                testTag = "pause_button",
                onClick = onTogglePause
            )
        }
    }
}

@Composable
private fun CompactStatChip(
    icon: ImageVector,
    iconTint: Color,
    text: String,
    contentDesc: String
) {
    Surface(
        color = WarmIvory.copy(alpha = 0.96f),
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, EspressoInk),
        modifier = Modifier.height(22.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(icon, contentDescription = contentDesc, tint = iconTint, modifier = Modifier.size(11.dp))
            Text(text, style = MaterialTheme.typography.labelSmall, fontSize = 9.sp, color = EspressoInk, maxLines = 1)
        }
    }
}

@Composable
private fun CompactIconButton(
    label: String?,
    icon: ImageVector,
    bgColor: Color,
    fgColor: Color,
    contentDesc: String,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, EspressoInk),
        modifier = Modifier
            .height(22.dp)
            .testTag(testTag)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Icon(icon, contentDescription = contentDesc, tint = fgColor, modifier = Modifier.size(12.dp))
            if (label != null) {
                Text(label, style = MaterialTheme.typography.labelSmall, fontSize = 9.sp, color = fgColor, maxLines = 1)
            }
        }
    }
}

@Composable
private fun CompactActionChip(
    label: String,
    icon: ImageVector,
    bgColor: Color,
    fgColor: Color,
    contentDesc: String,
    testTag: String,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, EspressoInk),
        modifier = Modifier
            .height(22.dp)
            .testTag(testTag)
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(icon, contentDescription = contentDesc, tint = fgColor, modifier = Modifier.size(11.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, fontSize = 8.sp, color = fgColor, maxLines = 1)
        }
    }
}

@Composable
private fun BuildTowerPanel(
    gold: Int,
    unlockedTowers: Set<String>,
    onBuild: (TowerType) -> Unit,
    onClose: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(3.dp, EspressoInk),
        shadowElevation = 10.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BoldCheeseText("BUILD TOWER", height = 20.dp, modifier = Modifier.padding(start = 4.dp))
                IconButton(onClick = onClose, modifier = Modifier.testTag("close_build_panel")) {
                    Icon(Icons.Default.Close, contentDescription = "Close build menu", tint = EspressoInk)
                }
            }
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(TowerType.entries, key = { it.name }) { type ->
                    val unlocked = unlockedTowers.contains(type.name)
                    val canAfford = unlocked && gold >= type.baseCost
                    Surface(
                        color = when {
                            !unlocked -> Color.LightGray.copy(alpha = 0.35f)
                            canAfford -> MaterialTheme.colorScheme.surfaceVariant
                            else -> Color.LightGray.copy(alpha = 0.55f)
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(2.dp, EspressoInk),
                        modifier = Modifier
                            .width(82.dp)
                            .testTag("build_${type.name.lowercase()}")
                            .clickable(onClick = { onBuild(type) })
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Canvas(modifier = Modifier.size(34.dp)) {
                                    val bmp = PixelSpriteCatalog.towerSprite(type, 1)
                                    drawImage(bmp, IntOffset.Zero, IntSize(size.width.toInt(), size.height.toInt()), filterQuality = FilterQuality.None, alpha = if (unlocked) 1f else 0.4f)
                                }
                                if (!unlocked) {
                                    Icon(Icons.Default.Lock, contentDescription = "Locked", tint = EspressoInk, modifier = Modifier.size(18.dp))
                                }
                            }
                            Text(type.shortName, style = MaterialTheme.typography.labelSmall, color = EspressoInk, maxLines = 1)
                            Text(type.roleLabel, style = MaterialTheme.typography.bodySmall, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                text = if (unlocked) "${type.baseCost}g" else "${type.unlockStarCost}★",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (!unlocked) BerryPlum else if (canAfford) BasilGreen else ChiliRed
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UpgradeTowerPanel(
    tower: TowerEntity,
    gold: Int,
    onUpgrade: () -> Unit,
    onChooseBranch: (Level4Branch) -> Unit,
    onSell: () -> Unit,
    onCyclePriority: () -> Unit,
    onClose: () -> Unit
) {
    val nextCost = tower.type.upgradeCostForNext(tower.level)
    val refund = TowerDefenseStats.computeSellRefund(tower)

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(3.dp, EspressoInk),
        shadowElevation = 10.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("${tower.type.displayName} • LV ${tower.level}", style = MaterialTheme.typography.titleLarge, color = EspressoInk, maxLines = 1)
                        Row {
                            repeat(4) { i ->
                                Icon(Icons.Default.Star, null, tint = if (i < tower.level) (if (tower.level == 4) ChiliRed else CheddarGold) else Color.LightGray, modifier = Modifier.size(15.dp))
                            }
                        }
                    }
                    Text(
                        text = tower.branch?.let { "${it.displayName}: ${it.summary}" }
                            ?: if (tower.level == 3) "Pick a Level 4 specialization branch!" else tower.type.roleLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onClose, modifier = Modifier.testTag("close_upgrade_panel")) {
                    Icon(Icons.Default.Close, contentDescription = "Close panel", tint = EspressoInk)
                }
            }

            // At Level 3: Show TWO distinct Level 4 Branch upgrade choices!
            if (tower.level == 3 && tower.branch == null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(tower.type.branchA, tower.type.branchB).forEach { branch ->
                        val canAfford = gold >= branch.cost
                        Surface(
                            color = if (canAfford) ChiliRed else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(2.5.dp, EspressoInk),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("branch_${branch.id}")
                                .clickable(onClick = { onChooseBranch(branch) })
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text("${branch.shortLabel} (${branch.cost}g)", style = MaterialTheme.typography.labelLarge, color = if (canAfford) WarmIvory else EspressoInk)
                                Text(branch.summary, style = MaterialTheme.typography.bodySmall, fontSize = 10.sp, color = if (canAfford) WarmIvory.copy(alpha = 0.92f) else EspressoInk, textAlign = TextAlign.Center, maxLines = 2)
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(2.dp, EspressoInk),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("cycle_priority_button").clickable(onClick = onCyclePriority)
                ) {
                    Column(verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.TrackChanges, "Change target priority", tint = EspressoInk, modifier = Modifier.size(16.dp))
                        Text(tower.priority.shortLabel, style = MaterialTheme.typography.labelSmall, color = EspressoInk)
                    }
                }

                if (tower.level < 3) {
                    Surface(
                        color = if (nextCost != null && gold >= nextCost) BasilGreen else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(2.dp, EspressoInk),
                        modifier = Modifier.weight(1.35f).height(48.dp).testTag("upgrade_tower_button").clickable(enabled = nextCost != null, onClick = onUpgrade)
                    ) {
                        Column(verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Upgrade, "Upgrade tower", tint = if (nextCost != null && gold >= nextCost) WarmIvory else EspressoInk, modifier = Modifier.size(17.dp))
                            Text("LV ${tower.level + 1} (${nextCost}g)", style = MaterialTheme.typography.labelSmall, color = if (nextCost != null && gold >= nextCost) WarmIvory else EspressoInk)
                        }
                    }
                } else {
                    Surface(
                        color = CheddarGold.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(2.dp, EspressoInk),
                        modifier = Modifier.weight(1.35f).height(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(if (tower.branch != null) "MAX • ${tower.branch.shortLabel}" else "CHOOSE LV4 ↑", style = MaterialTheme.typography.labelSmall, color = EspressoInk)
                        }
                    }
                }

                Surface(
                    color = CheddarGold.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(2.dp, EspressoInk),
                    modifier = Modifier.weight(0.85f).height(48.dp).testTag("sell_tower_button").clickable(onClick = onSell)
                ) {
                    Column(verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("SELL", style = MaterialTheme.typography.labelSmall, color = EspressoInk)
                        Text("+${refund}g", style = MaterialTheme.typography.labelSmall, color = ChiliRed)
                    }
                }
            }
        }
    }
}

@Composable
private fun PauseOverlay(
    stageName: String,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onExitToMap: () -> Unit,
    onHome: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize().background(EspressoInk.copy(alpha = 0.7f)), contentAlignment = Alignment.Center) {
        Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(26.dp), border = BorderStroke(4.dp, EspressoInk), modifier = Modifier.fillMaxWidth(0.72f).padding(12.dp)) {
            Column(modifier = Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                BoldCheeseText(stringResource(R.string.paused_title), height = 24.dp)
                Text(stageName, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Button(onClick = onResume, colors = ButtonDefaults.buttonColors(containerColor = BasilGreen), border = BorderStroke(2.5.dp, EspressoInk), modifier = Modifier.fillMaxWidth().height(48.dp).testTag("resume_button")) {
                    Text(stringResource(R.string.resume), style = MaterialTheme.typography.titleLarge)
                }
                OutlinedButton(onClick = onRestart, border = BorderStroke(2.5.dp, EspressoInk), modifier = Modifier.fillMaxWidth().height(48.dp).testTag("restart_button")) {
                    Icon(Icons.Default.Refresh, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Retry", style = MaterialTheme.typography.titleMedium, color = EspressoInk)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onExitToMap, border = BorderStroke(2.dp, EspressoInk), modifier = Modifier.weight(1f).height(48.dp).testTag("exit_game_button")) {
                        Text("Map", style = MaterialTheme.typography.titleMedium, color = EspressoInk)
                    }
                    OutlinedButton(onClick = onHome, border = BorderStroke(2.dp, EspressoInk), modifier = Modifier.weight(1f).height(48.dp).testTag("pause_home_button")) {
                        Text("Home", style = MaterialTheme.typography.titleMedium, color = ChiliRed)
                    }
                }
            }
        }
    }
}

@Composable
private fun MatchResultOverlay(
    state: GameUiState,
    onNextStage: () -> Unit,
    onRetry: () -> Unit,
    onHome: () -> Unit,
    onOpenFinalTwist: () -> Unit
) {
    val isVictory = state.phase == GamePhase.VICTORY
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_trophy_banner_1798203239599) else null
    val hasNextLevel = !state.stage.isEndless && isVictory && !state.stage.isDaily && state.stage.index < 25
    Box(modifier = Modifier.fillMaxSize().background(EspressoInk.copy(alpha = 0.78f)), contentAlignment = Alignment.Center) {
        Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(28.dp), border = BorderStroke(4.dp, EspressoInk), modifier = Modifier.fillMaxWidth(0.76f).padding(12.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (isVictory) {
                    AsyncImage(model = R.drawable.img_trophy_banner_1798203239599, contentDescription = stringResource(R.string.cd_trophy_banner), placeholder = previewPainter, error = previewPainter, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth().aspectRatio(21f / 6.5f))
                }
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BoldCheeseText(
                        when {
                            state.stage.isEndless -> "ENDLESS OVER!"
                            isVictory -> stringResource(R.string.victory_title)
                            else -> stringResource(R.string.defeat_title)
                        },
                        height = 24.dp
                    )
                    Text(
                        text = state.stage.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (state.stage.isEndless) {
                        Text(
                            text = "WAVE ${state.waveIndex} SURVIVED!",
                            style = MaterialTheme.typography.headlineSmall,
                            color = BerryPlum
                        )
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            repeat(3) { i ->
                                Icon(Icons.Default.Star, null, tint = if (i < state.starsEarned) CheddarGold else Color.LightGray, modifier = Modifier.size(32.dp))
                            }
                        }
                    }
                    Surface(color = BerryPlum, shape = RoundedCornerShape(12.dp), border = BorderStroke(2.dp, EspressoInk)) {
                        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.SmokingRooms, null, tint = CheddarGold, modifier = Modifier.size(16.dp))
                            Text("+${state.cigsEarned} CIGS EARNED!", style = MaterialTheme.typography.labelLarge, color = WarmIvory)
                        }
                    }
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(14.dp), border = BorderStroke(2.dp, EspressoInk), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                            ResultStat("SCORE", "${state.score}")
                            ResultStat(if (state.stage.isEndless) "WAVE" else "KITCHEN", if (state.stage.isEndless) "${state.waveIndex}" else "${state.kitchenHp}/20")
                            ResultStat("KO'D", "${state.enemiesDefeated}")
                        }
                    }
                    if (!state.stage.isEndless && isVictory && !state.stage.isDaily && state.stage.index == 25) {
                        Button(onClick = onOpenFinalTwist, colors = ButtonDefaults.buttonColors(containerColor = BerryPlum), border = BorderStroke(2.5.dp, CheddarGold), modifier = Modifier.fillMaxWidth().height(48.dp).testTag("confront_sue_button")) {
                            Text("CONFRONT SUE!", style = MaterialTheme.typography.titleLarge, color = CheddarGold)
                        }
                    }
                    // Clear Retry, Next Level, and Home actions at the end of every level
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onRetry,
                            colors = ButtonDefaults.buttonColors(containerColor = if (isVictory) CheddarGold else ChiliRed),
                            border = BorderStroke(2.dp, EspressoInk),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("replay_stage_button")
                        ) {
                            Text("RETRY", style = MaterialTheme.typography.labelLarge, color = if (isVictory) EspressoInk else WarmIvory, maxLines = 1)
                        }
                        if (hasNextLevel) {
                            Button(
                                onClick = onNextStage,
                                colors = ButtonDefaults.buttonColors(containerColor = BasilGreen),
                                border = BorderStroke(2.dp, EspressoInk),
                                modifier = Modifier.weight(1.15f).height(48.dp).testTag("next_stage_button")
                            ) {
                                Text("NEXT LEVEL", style = MaterialTheme.typography.labelLarge, color = WarmIvory, maxLines = 1)
                            }
                        }
                        OutlinedButton(
                            onClick = onHome,
                            border = BorderStroke(2.dp, EspressoInk),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("home_result_button")
                        ) {
                            Text("HOME", style = MaterialTheme.typography.labelLarge, color = EspressoInk, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleLarge, color = EspressoInk)
    }
}
