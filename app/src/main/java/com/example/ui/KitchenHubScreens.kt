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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.game.GameCatalog
import com.example.game.PlayerProgress
import com.example.game.StageDefinition
import com.example.ui.theme.BasilGreen
import com.example.ui.theme.BerryPlum
import com.example.ui.theme.CheddarGold
import com.example.ui.theme.ChiliRed
import com.example.ui.theme.EspressoInk
import com.example.ui.theme.FrostMint
import com.example.ui.theme.WarmIvory

@Composable
fun PlayMapTab(
    progress: PlayerProgress,
    onPlayStage: (StageDefinition) -> Unit,
    onOpenSecretIngredients: () -> Unit,
    onOpenPowers: () -> Unit,
    onReplayStory: () -> Unit,
    onGoHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bannerPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_hero_banner_1798203238696) else null

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Hero artwork banner with Kitchen Rush title + Stars & Cigs badges
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(3.dp, EspressoInk),
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box {
                    AsyncImage(
                        model = R.drawable.img_hero_banner_1798203238696,
                        contentDescription = stringResource(R.string.cd_hero_banner),
                        placeholder = bannerPreview,
                        error = bannerPreview,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(145.dp)
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, EspressoInk.copy(alpha = 0.78f)),
                                    startY = 60f
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(14.dp)
                    ) {
                        BoldCheeseText(text = stringResource(R.string.app_name), height = 28.dp)
                        Text(stringResource(R.string.tagline), style = MaterialTheme.typography.titleSmall, color = WarmIvory)
                    }
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = EspressoInk.copy(alpha = 0.9f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(2.dp, CheddarGold)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = CheddarGold, modifier = Modifier.size(15.dp))
                                Text("${progress.availableStars}", style = MaterialTheme.typography.labelLarge, color = WarmIvory)
                            }
                        }
                        Surface(
                            color = BerryPlum.copy(alpha = 0.95f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(2.dp, CheddarGold)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text("${progress.cigs} CIGS", style = MaterialTheme.typography.labelMedium, color = WarmIvory)
                            }
                        }
                    }
                }
            }
        }

        // Quick Subcategory Row: Secret Ingredients Almanac + Equipped Kitchen Powers
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(2.5.dp, EspressoInk),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("open_secret_ingredients_button")
                        .clickable(onClick = onOpenSecretIngredients)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("SECRET INGREDIENTS", style = MaterialTheme.typography.labelLarge, color = EspressoInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${progress.discoveredEnemies.size}/${com.example.game.EnemyType.entries.size} Foes Logged", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Surface(
                    color = BerryPlum,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(2.5.dp, EspressoInk),
                    modifier = Modifier
                        .weight(0.9f)
                        .testTag("open_powers_button")
                        .clickable(onClick = onOpenPowers)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("POWERS (${progress.equippedPowers.size}/3)", style = MaterialTheme.typography.labelLarge, color = CheddarGold, maxLines = 1)
                        Text("${progress.cigs} Cigs ready", style = MaterialTheme.typography.bodySmall, color = WarmIvory)
                    }
                }
                Surface(
                    color = CheddarGold,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(2.5.dp, EspressoInk),
                    modifier = Modifier
                        .testTag("replay_story_button")
                        .clickable(onClick = onReplayStory)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("STORY", style = MaterialTheme.typography.labelLarge, color = EspressoInk, maxLines = 1)
                        Text("Intro", style = MaterialTheme.typography.bodySmall, color = EspressoInk.copy(alpha = 0.78f))
                    }
                }
                Surface(
                    color = ChiliRed,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(2.5.dp, EspressoInk),
                    modifier = Modifier
                        .testTag("go_home_from_map_button")
                        .clickable(onClick = onGoHome)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("HOME", style = MaterialTheme.typography.labelLarge, color = WarmIvory, maxLines = 1)
                        Text("Title", style = MaterialTheme.typography.bodySmall, color = WarmIvory.copy(alpha = 0.85f))
                    }
                }
            }
        }

        val chapters = GameCatalog.stages.groupBy { it.chapter }
        chapters.forEach { (chapterTitle, chapterStages) ->
            item(key = "chapter_$chapterTitle") {
                val chapterAccent = when (chapterStages.firstOrNull()?.themeId) {
                    "rubbish" -> Color(0xFF6B7069)
                    "dining" -> ChiliRed
                    "kitchen" -> FrostMint
                    "apocalypse" -> BerryPlum
                    else -> BasilGreen
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(chapterAccent)
                            .border(2.dp, EspressoInk, CircleShape)
                    )
                    BoldCheeseText(text = chapterTitle, height = 20.dp)
                }
            }
            items(chapterStages, key = { it.id }) { stage ->
                val bestStars = progress.stageBestStars[stage.id] ?: 0
                val unlocked = GameCatalog.isStageUnlocked(stage, progress)
                StageCard(stage = stage, bestStars = bestStars, unlocked = unlocked, onPlay = { onPlayStage(stage) })
            }
        }

        // Endless Mode section (3 giant maps unlocked after completing Act 5: Stage 5)
        item(key = "endless_header") {
            val endlessOpen = GameCatalog.isEndlessUnlocked(progress)
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .background(if (endlessOpen) CheddarGold else Color(0xFF8C857D))
                        .border(2.dp, EspressoInk)
                )
                BoldCheeseText(text = "ENDLESS MODE", height = 20.dp)
                if (!endlessOpen) {
                    Text(
                        text = "• Beat Act 5: Stage 5",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        items(GameCatalog.endlessStages, key = { it.id }) { stage ->
            val unlocked = GameCatalog.isEndlessUnlocked(progress)
            val bestWave = progress.endlessBestWaves[stage.id] ?: 0
            EndlessStageCard(
                stage = stage,
                bestWave = bestWave,
                unlocked = unlocked,
                onPlay = { onPlayStage(stage) }
            )
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.local_save_notice),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            )
        }
    }
}

@Composable
private fun StageCard(
    stage: StageDefinition,
    bestStars: Int,
    unlocked: Boolean,
    onPlay: () -> Unit
) {
    val badgeColor = when {
        !unlocked -> Color(0xFFB3ABA2)
        stage.isBossStage -> BerryPlum
        stage.themeId == "rubbish" -> Color(0xFF6B7069)
        stage.themeId == "dining" -> ChiliRed
        stage.themeId == "kitchen" -> FrostMint
        stage.themeId == "apocalypse" -> Color(0xFF5D268A)
        stage.themeId == "grill" -> ChiliRed
        stage.themeId == "courtyard" -> FrostMint
        else -> BasilGreen
    }
    Surface(
        color = if (unlocked) MaterialTheme.colorScheme.surface else Color(0xFFE6DFD5),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(if (stage.isBossStage && unlocked) 3.dp else 2.5.dp, if (stage.isBossStage && unlocked) CheddarGold else EspressoInk),
        shadowElevation = if (unlocked) 4.dp else 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("stage_card_${stage.id}")
            .clickable(enabled = unlocked, onClick = onPlay)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(badgeColor)
                    .border(2.5.dp, EspressoInk, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (!unlocked) {
                    Icon(Icons.Default.Lock, contentDescription = "Locked", tint = EspressoInk, modifier = Modifier.size(26.dp))
                } else {
                    androidx.compose.foundation.Canvas(modifier = Modifier.size(40.dp)) {
                        val sprite = when {
                            stage.isBossStage -> com.example.game.PixelSpriteCatalog.enemySprite(com.example.game.EnemyType.BOSS_DONUT, 0)
                            stage.index % 3 == 1 -> com.example.game.PixelSpriteCatalog.enemySprite(com.example.game.EnemyType.BUG_BEETLE, 0)
                            stage.index % 3 == 2 -> com.example.game.PixelSpriteCatalog.enemySprite(com.example.game.EnemyType.RODENT_MOUSE, 0)
                            else -> com.example.game.PixelSpriteCatalog.enemySprite(com.example.game.EnemyType.CROISSANT_FLYER, 0)
                        }
                        drawImage(
                            image = sprite,
                            dstOffset = androidx.compose.ui.unit.IntOffset.Zero,
                            dstSize = androidx.compose.ui.unit.IntSize(size.width.toInt(), size.height.toInt()),
                            filterQuality = androidx.compose.ui.graphics.FilterQuality.None
                        )
                    }
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stage.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = if (unlocked) EspressoInk else EspressoInk.copy(alpha = 0.6f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (stage.isBossStage) {
                        Surface(color = ChiliRed, shape = RoundedCornerShape(8.dp), border = BorderStroke(1.5.dp, EspressoInk)) {
                            Text("BOSS", style = MaterialTheme.typography.labelSmall, color = CheddarGold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }
                }
                val prevStageName = GameCatalog.stages.firstOrNull { it.index == stage.index - 1 }?.name ?: "previous stage"
                Text(
                    text = if (unlocked) stage.subtitle else "Earn 1★ on $prevStageName to unlock",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    repeat(3) { i ->
                        Icon(
                            Icons.Default.Star,
                            contentDescription = null,
                            tint = if (i < bestStars) CheddarGold else Color.LightGray,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    Text("${stage.waves.size} waves", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Button(
                onClick = onPlay,
                enabled = unlocked,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (stage.isBossStage) BerryPlum else ChiliRed,
                    disabledContainerColor = Color(0xFFBDB5AA)
                ),
                border = BorderStroke(2.dp, EspressoInk),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                modifier = Modifier.height(48.dp).testTag("play_stage_${stage.id}")
            ) {
                Icon(if (unlocked) Icons.Default.PlayArrow else Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                Text(if (unlocked) stringResource(R.string.play_now) else "LOCKED", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun EndlessStageCard(
    stage: StageDefinition,
    bestWave: Int,
    unlocked: Boolean,
    onPlay: () -> Unit
) {
    val accent = when {
        !unlocked -> Color(0xFFB3ABA2)
        stage.themeId == "kitchen" -> FrostMint
        stage.themeId == "apocalypse" -> BerryPlum
        else -> BasilGreen
    }
    Surface(
        color = if (unlocked) MaterialTheme.colorScheme.surface else Color(0xFFE6DFD5),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(if (unlocked) 3.dp else 2.dp, if (unlocked) CheddarGold else EspressoInk),
        shadowElevation = if (unlocked) 5.dp else 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("endless_card_${stage.id}")
            .clickable(enabled = unlocked, onClick = onPlay)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(accent)
                    .border(2.5.dp, EspressoInk),
                contentAlignment = Alignment.Center
            ) {
                if (!unlocked) {
                    Icon(Icons.Default.Lock, contentDescription = "Locked", tint = EspressoInk, modifier = Modifier.size(26.dp))
                } else {
                    Text("∞", style = MaterialTheme.typography.headlineLarge, color = WarmIvory)
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stage.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = if (unlocked) EspressoInk else EspressoInk.copy(alpha = 0.6f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Surface(color = BerryPlum, shape = RoundedCornerShape(6.dp), border = BorderStroke(1.5.dp, EspressoInk)) {
                        Text("GIANT", style = MaterialTheme.typography.labelSmall, color = CheddarGold, modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp))
                    }
                }
                Text(
                    text = if (unlocked) "Best: Wave $bestWave • ${stage.pads.size} Plots • ∞ Waves" else "Beat Act 5: Stage 5 to unlock",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Button(
                onClick = onPlay,
                enabled = unlocked,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BerryPlum,
                    disabledContainerColor = Color(0xFFBDB5AA)
                ),
                border = BorderStroke(2.dp, EspressoInk),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                modifier = Modifier.height(48.dp).testTag("play_stage_${stage.id}")
            ) {
                Icon(if (unlocked) Icons.Default.PlayArrow else Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                Text(if (unlocked) "ENDLESS" else "LOCKED", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
fun HeroCustomizerTab(
    progress: PlayerProgress,
    onSelectOrUnlockSkin: (String) -> Unit,
    onSelectAbility: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeSkin = GameCatalog.heroSkins.firstOrNull { it.id == progress.selectedSkinId } ?: GameCatalog.heroSkins.first()
    val heroArtRes = homeArtworkForSkin(activeSkin.id)
    val avatarPreview = if (LocalInspectionMode.current) painterResource(heroArtRes) else null
    val skinRingColor = when (activeSkin.id) {
        "act1_picnic" -> BasilGreen
        "act2_dishie" -> Color(0xFF7D786F)
        "act3_server" -> Color(0xFF3E4B5B)
        "act4_head_chef" -> CheddarGold
        "act5_dark_wizard" -> BerryPlum
        "post_sue_sous" -> Color(0xFFD99A2B)
        "post_sue_evil" -> Color(0xFF4F1D6E)
        "rat_sue" -> Color(0xFFC47CA8)
        "rat_wizard_king" -> Color(0xFF7A45C7)
        "jethro_1" -> Color(0xFF3E8E5A)
        "jethro_2" -> Color(0xFF9C5BFF)
        "golden_baker" -> CheddarGold
        "shadow_ramen" -> BerryPlum
        else -> ChiliRed
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(3.dp, EspressoInk),
                shadowElevation = 5.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(136.dp)
                            .height(86.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .border(3.5.dp, skinRingColor, RoundedCornerShape(18.dp))
                    ) {
                        AsyncImage(
                            model = heroArtRes,
                            contentDescription = stringResource(R.string.cd_chef_avatar),
                            placeholder = avatarPreview,
                            error = avatarPreview,
                            contentScale = ContentScale.Crop,
                            alignment = Alignment.CenterEnd,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(activeSkin.name, style = MaterialTheme.typography.headlineMedium, color = EspressoInk)
                        Text(activeSkin.subtitle, style = MaterialTheme.typography.titleSmall, color = skinRingColor)
                        Text(
                            text = "Equip any unlocked skin to update the full-screen Home Screen artwork!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = CheddarGold, modifier = Modifier.size(16.dp))
                            Text("${progress.availableStars} Stars available", style = MaterialTheme.typography.labelMedium, color = EspressoInk)
                        }
                    }
                }
            }
        }

        item {
            BoldCheeseText(text = "CHEF SKINS", height = 22.dp)
        }

        items(GameCatalog.heroSkins, key = { it.id }) { skin ->
            val unlocked = GameCatalog.isSkinUnlocked(skin, progress)
            val selected = progress.selectedSkinId == skin.id
            val swatch = when (skin.id) {
                "act1_picnic" -> BasilGreen
                "act2_dishie" -> Color(0xFF7D786F)
                "act3_server" -> Color(0xFF3E4B5B)
                "act4_head_chef" -> CheddarGold
                "act5_dark_wizard" -> BerryPlum
                "post_sue_sous" -> Color(0xFFD99A2B)
                "post_sue_evil" -> Color(0xFF4F1D6E)
                "rat_sue" -> Color(0xFFC47CA8)
                "rat_wizard_king" -> Color(0xFF7A45C7)
                "jethro_1" -> Color(0xFF3E8E5A)
                "jethro_2" -> Color(0xFF9C5BFF)
                "golden_baker" -> CheddarGold
                "shadow_ramen" -> BerryPlum
                else -> ChiliRed
            }
            Surface(
                color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(if (selected) 3.dp else 2.dp, EspressoInk),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("skin_${skin.id}")
                    .clickable { onSelectOrUnlockSkin(skin.id) }
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(swatch.copy(alpha = 0.25f))
                            .border(2.5.dp, EspressoInk, RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        androidx.compose.foundation.Canvas(modifier = Modifier.size(38.dp)) {
                            val bmp = com.example.game.PixelSpriteCatalog.heroSprite(skin.id, 0, true)
                            drawImage(
                                image = bmp,
                                dstOffset = androidx.compose.ui.unit.IntOffset.Zero,
                                dstSize = androidx.compose.ui.unit.IntSize(size.width.toInt(), size.height.toInt()),
                                filterQuality = androidx.compose.ui.graphics.FilterQuality.None
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(skin.name, style = MaterialTheme.typography.titleMedium, color = EspressoInk)
                        Text(skin.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    when {
                        selected -> Icon(Icons.Default.CheckCircle, contentDescription = "Equipped", tint = BasilGreen)
                        unlocked -> Text("EQUIP", style = MaterialTheme.typography.labelMedium, color = EspressoInk)
                        skin.unlockStageId != null -> Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(2.dp, EspressoInk)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(13.dp), tint = EspressoInk)
                                Text(skin.unlockLabel, style = MaterialTheme.typography.labelSmall, color = EspressoInk)
                            }
                        }
                        else -> Surface(
                            color = if (progress.availableStars >= skin.starCost) CheddarGold else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(2.dp, EspressoInk)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(13.dp), tint = EspressoInk)
                                Text("${skin.starCost}", style = MaterialTheme.typography.labelMedium, color = EspressoInk)
                                Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(13.dp), tint = ChiliRed)
                            }
                        }
                    }
                }
            }
        }

        item {
            Text("HERO ACTIVE ABILITY", style = MaterialTheme.typography.headlineMedium, color = EspressoInk, modifier = Modifier.padding(top = 6.dp))
        }

        items(GameCatalog.heroAbilities, key = { it.id }) { ability ->
            val selected = progress.selectedAbilityId == ability.id
            Surface(
                color = if (selected) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(if (selected) 3.dp else 2.dp, EspressoInk),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ability_${ability.id}")
                    .clickable { onSelectAbility(ability.id) }
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (ability.id == "flame_flambe") ChiliRed else if (ability.id == "soup_shield") BasilGreen else CheddarGold)
                            .border(2.dp, EspressoInk, RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (ability.id == "flame_flambe") Icons.Default.Whatshot else Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = WarmIvory
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(ability.name, style = MaterialTheme.typography.titleMedium, color = EspressoInk)
                        Text(ability.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Cooldown: ${ability.cooldown.toInt()}s", style = MaterialTheme.typography.labelSmall, color = ChiliRed)
                    }
                    if (selected) {
                        Icon(Icons.Default.CheckCircle, contentDescription = "Selected ability", tint = BasilGreen)
                    }
                }
            }
        }
    }
}
