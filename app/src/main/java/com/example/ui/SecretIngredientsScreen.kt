package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.game.EnemyFamily
import com.example.game.EnemyType
import com.example.game.PixelSpriteCatalog
import com.example.game.PlayerProgress
import com.example.ui.theme.BasilGreen
import com.example.ui.theme.BerryPlum
import com.example.ui.theme.CheddarGold
import com.example.ui.theme.ChiliRed
import com.example.ui.theme.EspressoInk
import com.example.ui.theme.FrostMint
import com.example.ui.theme.WarmIvory

@Composable
fun SecretIngredientsScreen(
    progress: PlayerProgress,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val discoveredCount = progress.discoveredEnemies.size
    val totalCount = EnemyType.entries.size

    Column(modifier = modifier.fillMaxSize()) {
        // Header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("back_secret_ingredients")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = EspressoInk)
            }
            Column(modifier = Modifier.weight(1f)) {
                BoldCheeseText("SECRET INGREDIENTS", height = 22.dp)
                Text(
                    text = "Enemy Almanac • $discoveredCount / $totalCount Discovered",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            EnemyFamily.entries.forEach { family ->
                val members = EnemyType.entries.filter { it.family == family }
                if (members.isNotEmpty()) {
                    item(key = "hdr_${family.name}") {
                        Text(
                            text = family.label.uppercase(),
                            style = MaterialTheme.typography.titleMedium,
                            color = ChiliRed,
                            modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
                        )
                    }
                    items(members, key = { it.name }) { enemy ->
                        val discovered = progress.discoveredEnemies.contains(enemy.name)
                        IngredientCard(enemy = enemy, discovered = discovered)
                    }
                }
            }
        }
    }
}

@Composable
private fun IngredientCard(enemy: EnemyType, discovered: Boolean) {
    val badgeColor = when (enemy.family) {
        EnemyFamily.BUG -> BasilGreen
        EnemyFamily.RODENT -> Color(0xFF7D7B87)
        EnemyFamily.PASTRY -> CheddarGold
        EnemyFamily.HEAVY -> Color(0xFF9C4E32)
        EnemyFamily.BOSS -> BerryPlum
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(2.5.dp, EspressoInk),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ingredient_${enemy.name.lowercase()}")
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(badgeColor.copy(alpha = 0.25f))
                    .border(2.dp, EspressoInk, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(44.dp)) {
                    val bmp = PixelSpriteCatalog.enemySprite(enemy, 0)
                    drawImage(
                        image = bmp,
                        dstOffset = IntOffset.Zero,
                        dstSize = IntSize(size.width.toInt(), size.height.toInt()),
                        colorFilter = if (discovered) null else ColorFilter.tint(EspressoInk.copy(alpha = 0.72f)),
                        filterQuality = FilterQuality.None
                    )
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (discovered) enemy.displayName else "??? (${enemy.family.label})",
                        style = MaterialTheme.typography.titleMedium,
                        color = EspressoInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Surface(
                        color = if (enemy.isFlying) FrostMint else WarmIvory,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.5.dp, EspressoInk)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                if (enemy.isFlying) Icons.Default.Air else Icons.Default.DirectionsWalk,
                                contentDescription = null,
                                tint = EspressoInk,
                                modifier = Modifier.size(11.dp)
                            )
                            Text(if (enemy.isFlying) "AIR" else "GND", style = MaterialTheme.typography.labelSmall, color = EspressoInk)
                        }
                    }
                }

                Text(
                    text = if (discovered) enemy.abilityText else "Encounter this foe in battle to unlock its recipe entry.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )

                if (discovered) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        StatChip(Icons.Default.Favorite, ChiliRed, "${enemy.baseHp.toInt()} HP (-${enemy.kitchenDamage})")
                        StatChip(Icons.Default.Speed, BasilGreen, "${(enemy.baseSpeed * 100).toInt()} SPD")
                        StatChip(Icons.Default.MonetizationOn, CheddarGold, "+${enemy.goldReward}g")
                    }
                }
            }
        }
    }
}

@Composable
private fun StatChip(icon: androidx.compose.ui.graphics.vector.ImageVector, tint: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(13.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = EspressoInk)
    }
}
