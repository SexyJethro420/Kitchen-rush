package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Upgrade
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.game.DailyChallengeInfo
import com.example.game.GameCatalog
import com.example.game.LeaderboardEntry
import com.example.game.PlayerProgress
import com.example.game.StageDefinition
import com.example.ui.theme.BasilGreen
import com.example.ui.theme.CheddarGold
import com.example.ui.theme.ChiliRed
import com.example.ui.theme.EspressoInk
import com.example.ui.theme.WarmIvory

@Composable
fun PerksTab(
    progress: PlayerProgress,
    onUpgradePerk: (String) -> Unit,
    onUnlockTower: (com.example.game.TowerType) -> Unit,
    onUnlockPower: (String) -> Unit,
    onToggleEquipPower: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val gatePreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_kitchen_gate_1798203241413) else null

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(3.dp, EspressoInk),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box {
                    AsyncImage(
                        model = R.drawable.img_kitchen_gate_1798203241413,
                        contentDescription = stringResource(R.string.cd_kitchen_gate),
                        placeholder = gatePreview,
                        error = gatePreview,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                    )
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = EspressoInk.copy(alpha = 0.9f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(2.dp, CheddarGold)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = CheddarGold, modifier = Modifier.size(16.dp))
                                Text("${progress.availableStars}★", style = MaterialTheme.typography.labelLarge, color = WarmIvory)
                            }
                        }
                        Surface(
                            color = com.example.ui.theme.BerryPlum,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(2.dp, CheddarGold)
                        ) {
                            Text(
                                text = "${progress.cigs} CIGS",
                                style = MaterialTheme.typography.labelLarge,
                                color = WarmIvory,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        // ---- KITCHEN POWERS (Cigs Currency, max 3 equipped!) ----
        item {
            BoldCheeseText(text = "KITCHEN POWERS", height = 22.dp)
            Text(
                text = "Earned after every match (win or lose!). Equip up to 3: ${progress.equippedPowers.size}/3 active.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        items(GameCatalog.kitchenPowers, key = { "pw_${it.id}" }) { power ->
            val unlocked = progress.unlockedPowers.contains(power.id)
            val equipped = progress.equippedPowers.contains(power.id)
            val canAfford = progress.cigs >= power.cigCost
            val canEquipMore = progress.equippedPowers.size < 3

            Surface(
                color = if (equipped) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(if (equipped) 3.dp else 2.dp, EspressoInk),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(power.name, style = MaterialTheme.typography.titleMedium, color = EspressoInk)
                        Text(power.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (!unlocked) {
                        Button(
                            onClick = { onUnlockPower(power.id) },
                            enabled = canAfford,
                            colors = ButtonDefaults.buttonColors(containerColor = com.example.ui.theme.BerryPlum),
                            border = BorderStroke(2.dp, EspressoInk),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(48.dp).testTag("unlock_power_${power.id}")
                        ) {
                            Text("${power.cigCost} CIGS", style = MaterialTheme.typography.labelMedium, color = WarmIvory)
                        }
                    } else {
                        Button(
                            onClick = { onToggleEquipPower(power.id) },
                            enabled = equipped || canEquipMore,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (equipped) BasilGreen else CheddarGold,
                                contentColor = if (equipped) WarmIvory else EspressoInk
                            ),
                            border = BorderStroke(2.dp, EspressoInk),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(48.dp).testTag("equip_power_${power.id}")
                        ) {
                            Text(if (equipped) "EQUIPPED" else "EQUIP", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        // ---- UNLOCKABLE FOOD TOWERS ----
        item {
            BoldCheeseText(text = "UNLOCK TOWERS", height = 22.dp, modifier = Modifier.padding(top = 6.dp))
        }

        items(com.example.game.TowerType.entries.filter { it.unlockStarCost > 0 }, key = { "tw_${it.name}" }) { type ->
            val unlocked = progress.unlockedTowers.contains(type.name)
            val canAfford = progress.availableStars >= type.unlockStarCost
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(2.dp, EspressoInk),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    androidx.compose.foundation.Canvas(modifier = Modifier.size(40.dp)) {
                        val bmp = com.example.game.PixelSpriteCatalog.towerSprite(type, 1)
                        drawImage(bmp, androidx.compose.ui.unit.IntOffset.Zero, androidx.compose.ui.unit.IntSize(size.width.toInt(), size.height.toInt()), filterQuality = androidx.compose.ui.graphics.FilterQuality.None)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(type.displayName, style = MaterialTheme.typography.titleMedium, color = EspressoInk)
                        Text("${type.roleLabel} • 2 Lv4 Branches", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (unlocked) {
                        Icon(Icons.Default.CheckCircle, contentDescription = "Unlocked", tint = BasilGreen)
                    } else {
                        Button(
                            onClick = { onUnlockTower(type) },
                            enabled = canAfford,
                            colors = ButtonDefaults.buttonColors(containerColor = ChiliRed),
                            border = BorderStroke(2.dp, EspressoInk),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(48.dp).testTag("unlock_tower_${type.name.lowercase()}")
                        ) {
                            Text("${type.unlockStarCost}★", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        item {
            BoldCheeseText(text = "KITCHEN PERKS", height = 22.dp, modifier = Modifier.padding(top = 6.dp))
            Text(
                text = "Spend Chef Stars earned from victories to upgrade every future run.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        items(GameCatalog.perks, key = { it.id }) { perk ->
            val currentLv = progress.perkLevels[perk.id] ?: 0
            val isMaxed = currentLv >= perk.maxLevel
            val canBuy = !isMaxed && progress.availableStars >= perk.starCost

            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(2.5.dp, EspressoInk),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (currentLv > 0) BasilGreen else MaterialTheme.colorScheme.surfaceVariant)
                            .border(2.dp, EspressoInk, RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (isMaxed) Icons.Default.CheckCircle else Icons.Default.Upgrade,
                            contentDescription = null,
                            tint = if (currentLv > 0) WarmIvory else EspressoInk
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(perk.name, style = MaterialTheme.typography.titleMedium, color = EspressoInk)
                        Text(perk.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            repeat(perk.maxLevel) { i ->
                                Box(
                                    modifier = Modifier
                                        .size(width = 22.dp, height = 8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (i < currentLv) CheddarGold else Color.LightGray)
                                        .border(1.dp, EspressoInk, RoundedCornerShape(4.dp))
                                )
                            }
                        }
                    }
                    Button(
                        onClick = { onUpgradePerk(perk.id) },
                        enabled = canBuy,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ChiliRed,
                            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant
                        ),
                        border = BorderStroke(2.dp, EspressoInk),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.height(48.dp).testTag("perk_buy_${perk.id}")
                    ) {
                        if (isMaxed) {
                            Text("MAX", style = MaterialTheme.typography.labelMedium, color = EspressoInk)
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text("${perk.starCost}", style = MaterialTheme.typography.labelMedium)
                                Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(13.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DailyChallengeTab(
    progress: PlayerProgress,
    onPlayDaily: (StageDefinition) -> Unit,
    modifier: Modifier = Modifier
) {
    val daily: DailyChallengeInfo = remember { GameCatalog.dailyChallengeForToday() }
    val completed = progress.completedDailyKeys.contains(daily.dateKey)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Surface(
                color = ChiliRed,
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(3.dp, EspressoInk),
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = CheddarGold, modifier = Modifier.size(28.dp))
                        Text("TODAY'S SPECIAL", style = MaterialTheme.typography.labelLarge, color = CheddarGold)
                    }
                    BoldCheeseText(text = daily.title, height = 26.dp)
                    Text(daily.modifierText, style = MaterialTheme.typography.bodyLarge, color = WarmIvory.copy(alpha = 0.94f))

                    Surface(
                        color = EspressoInk.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.5.dp, CheddarGold)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = CheddarGold, modifier = Modifier.size(18.dp))
                            Text(
                                text = if (completed) "BONUS CLAIMED (+${daily.bonusStars} Stars)" else "Reward: +${daily.bonusStars} Bonus Chef Stars!",
                                style = MaterialTheme.typography.labelLarge,
                                color = WarmIvory
                            )
                        }
                    }

                    Button(
                        onClick = { onPlayDaily(daily.stage) },
                        colors = ButtonDefaults.buttonColors(containerColor = CheddarGold, contentColor = EspressoInk),
                        border = BorderStroke(2.5.dp, EspressoInk),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("play_daily_button")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(if (completed) "PLAY AGAIN" else "ACCEPT CHALLENGE", style = MaterialTheme.typography.titleLarge)
                    }
                }
            }
        }

        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(2.5.dp, EspressoInk),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("DAILY KITCHEN RULES", style = MaterialTheme.typography.titleLarge, color = EspressoInk)
                    Text("• Fresh modifier rotates every day automatically.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("• Protect the 20 HP Recipe Vault to earn up to 3 stars + daily bonus.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("• Bonus stars spend immediately in the Perks & Hero tabs!", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun LeaderboardTab(
    progress: PlayerProgress,
    onRenameChef: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val trophyPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_trophy_banner_1798203239599) else null
    var showRenameDialog by remember { mutableStateOf(false) }

    val merged: List<LeaderboardEntry> = remember(progress.playerRuns) {
        (GameCatalog.rivalLeaderboard + progress.playerRuns)
            .sortedByDescending { it.score }
            .take(10)
            .mapIndexed { idx, entry -> entry.copy(rank = idx + 1) }
    }

    if (showRenameDialog) {
        var draft by remember { mutableStateOf(progress.chefName) }
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text("Chef Name", style = MaterialTheme.typography.headlineMedium) },
            text = {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it.take(16) },
                    singleLine = true,
                    label = { Text("Display Name") }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onRenameChef(draft)
                    showRenameDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) { Text("Cancel") }
            }
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(3.dp, EspressoInk),
                modifier = Modifier.fillMaxWidth()
            ) {
                AsyncImage(
                    model = R.drawable.img_trophy_banner_1798203239599,
                    contentDescription = stringResource(R.string.cd_trophy_banner),
                    placeholder = trophyPreview,
                    error = trophyPreview,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    BoldCheeseText(text = "LEADERBOARD", height = 22.dp)
                    Text("Local rankings • Best: ${progress.bestScore}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(
                    onClick = { showRenameDialog = true },
                    modifier = Modifier.testTag("rename_chef_button")
                ) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit Chef Name", tint = EspressoInk)
                }
            }
        }

        itemsIndexed(merged) { _, entry ->
            val medal = when (entry.rank) {
                1 -> CheddarGold
                2 -> Color(0xFFD6DCE2)
                3 -> Color(0xFFCD8A55)
                else -> MaterialTheme.colorScheme.surfaceVariant
            }
            Surface(
                color = if (entry.isPlayer) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(if (entry.isPlayer) 3.dp else 2.dp, EspressoInk),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(medal)
                            .border(2.dp, EspressoInk, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("#${entry.rank}", style = MaterialTheme.typography.labelMedium, color = EspressoInk)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (entry.isPlayer) "${entry.chefName} (YOU)" else entry.chefName,
                            style = MaterialTheme.typography.titleMedium,
                            color = EspressoInk
                        )
                        Text(entry.stageLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = CheddarGold, modifier = Modifier.size(18.dp))
                        Text("${entry.score}", style = MaterialTheme.typography.labelLarge, color = EspressoInk)
                    }
                }
            }
        }
    }
}
