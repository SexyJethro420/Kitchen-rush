package com.example.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Upgrade
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.game.GameCatalog
import com.example.game.KitchenAudioThemes
import com.example.game.PixelSpriteCatalog
import com.example.game.PlayerProgress
import com.example.ui.theme.BasilGreen
import com.example.ui.theme.BerryPlum
import com.example.ui.theme.CheddarGold
import com.example.ui.theme.ChiliRed
import com.example.ui.theme.EspressoInk
import com.example.ui.theme.WarmIvory
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun homeArtworkForSkin(skinId: String): Int = when (skinId) {
    "act1_picnic" -> R.drawable.img_home_3d_act1_1798218542505
    "act2_dishie" -> R.drawable.img_home_3d_act2_1798218544970
    "act3_server" -> R.drawable.img_home_3d_act3_1798218544154
    "act4_head_chef" -> R.drawable.img_home_3d_act4_v2_1798218564339
    "act5_dark_wizard" -> R.drawable.img_home_3d_act5_1798218566974
    "post_sue_sous" -> R.drawable.img_home_3d_sue_sous_1798218566418
    "post_sue_evil" -> R.drawable.img_home_3d_sue_evil_1798218568049
    "rat_sue" -> R.drawable.img_home_3d_rat_sue_1798218570200
    "rat_wizard_king" -> R.drawable.img_home_3d_rat_wizard_king_1798218591058
    "jethro_1" -> R.drawable.img_home_3d_jethro_1_1798272305410
    "jethro_2" -> R.drawable.img_home_3d_jethro_2_1798272306772
    "shadow_ramen" -> R.drawable.img_home_3d_act5_1798218566974
    "golden_baker" -> R.drawable.img_home_3d_act4_v2_1798218564339
    else -> R.drawable.img_home_3d_act4_v2_1798218564339
}

@Composable
fun HomeScreen(
    progress: PlayerProgress,
    audioMuted: Boolean = false,
    onToggleAudio: () -> Unit = {},
    onStart: () -> Unit,
    onOpenOutfits: () -> Unit,
    onOpenPerks: () -> Unit,
    onOpenStory: () -> Unit
) {
    val activeSkin = GameCatalog.heroSkins.firstOrNull { it.id == progress.selectedSkinId }
        ?: GameCatalog.heroSkins.first()
    val themeTrack = remember(activeSkin.id) { KitchenAudioThemes.themeForSkin(activeSkin.id) }
    val artworkRes = homeArtworkForSkin(activeSkin.id)
    val previewPainter = if (LocalInspectionMode.current) painterResource(artworkRes) else null

    val infinite = rememberInfiniteTransition(label = "home_living_scene")
    val startScale by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1.035f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )
    // Subtle living 3D Ken Burns drift + gentle breathing tilt on the background artwork
    val bgScale by infinite.animateFloat(
        initialValue = 1.07f,
        targetValue = 1.13f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 11000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bg_zoom"
    )
    val bgShiftX by infinite.animateFloat(
        initialValue = -18f,
        targetValue = 16f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bg_pan_x"
    )
    val bgShiftY by infinite.animateFloat(
        initialValue = -9f,
        targetValue = 9f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bg_pan_y"
    )
    val bgTiltY by infinite.animateFloat(
        initialValue = -1.2f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 10400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bg_tilt_y"
    )
    val ambientPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ambient_phase"
    )

    val unlockedSkinCount = GameCatalog.heroSkins.count { GameCatalog.isSkinUnlocked(it, progress) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(EspressoInk)
            .clipToBounds()
    ) {
        // Full-screen subtly animated 3D character artwork for the currently equipped outfit
        AsyncImage(
            model = artworkRes,
            contentDescription = "${activeSkin.name} full-screen animated 3D character preview",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            alignment = Alignment.CenterEnd,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = bgScale
                    scaleY = bgScale
                    translationX = bgShiftX
                    translationY = bgShiftY
                    rotationY = bgTiltY
                    rotationX = -bgShiftY * 0.045f
                    cameraDistance = 18f * density
                }
        )

        // Subtle skin-themed ambient living particle overlay (rain, embers, pollen, magic dust)
        HomeAmbientEffect(
            skinId = activeSkin.id,
            phase = ambientPhase,
            modifier = Modifier.fillMaxSize()
        )

        // Smooth left-to-right gradient scrim so the title & START button are crisp while artwork gleams on the right
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0.0f to EspressoInk.copy(alpha = 0.88f),
                        0.38f to EspressoInk.copy(alpha = 0.62f),
                        0.62f to EspressoInk.copy(alpha = 0.16f),
                        1.0f to Color.Transparent
                    )
                )
        )

        // Gentle bottom vignette for balance
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.32f)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, EspressoInk.copy(alpha = 0.48f))
                    )
                )
        )

        // Top-right progress pills (Audio toggle, Stars, Cigs)
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(top = 10.dp, end = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = EspressoInk.copy(alpha = 0.85f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(2.dp, if (audioMuted) WarmIvory.copy(alpha = 0.45f) else CheddarGold),
                modifier = Modifier
                    .size(48.dp)
                    .testTag("home_audio_toggle")
                    .clickable(onClick = onToggleAudio)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (audioMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = if (audioMuted) "Unmute audio" else "Mute audio",
                        tint = if (audioMuted) WarmIvory.copy(alpha = 0.65f) else CheddarGold,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Surface(
                color = EspressoInk.copy(alpha = 0.85f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(2.dp, CheddarGold)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = CheddarGold, modifier = Modifier.size(16.dp))
                    Text("${progress.availableStars}", style = MaterialTheme.typography.labelLarge, color = WarmIvory)
                }
            }
            Surface(
                color = BerryPlum.copy(alpha = 0.92f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(2.dp, CheddarGold)
            ) {
                Text(
                    text = "${progress.cigs} CIGS",
                    style = MaterialTheme.typography.labelMedium,
                    color = WarmIvory,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }

        // Left-side hero layout: Title, Equipped Skin Badge, BIG Enticing START Button, Secondary Quick Links
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(start = 28.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.Start
        ) {
            BoldCheeseText(text = stringResource(R.string.app_name), height = 46.dp)
            Text(
                text = "Defend the recipes across 5 Acts & Endless Mode!",
                style = MaterialTheme.typography.titleMedium,
                color = WarmIvory,
                maxLines = 2
            )

            // Current equipped outfit preview pill (tappable to change outfit!)
            Surface(
                color = EspressoInk.copy(alpha = 0.82f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(2.dp, CheddarGold),
                modifier = Modifier
                    .testTag("home_active_skin_badge")
                    .clickable(onClick = onOpenOutfits)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(WarmIvory.copy(alpha = 0.14f), RoundedCornerShape(10.dp))
                            .border(1.5.dp, CheddarGold, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(30.dp)) {
                            val bmp = PixelSpriteCatalog.heroSprite(activeSkin.id, 0, true)
                            drawImage(
                                image = bmp,
                                dstOffset = IntOffset.Zero,
                                dstSize = IntSize(size.width.toInt(), size.height.toInt()),
                                filterQuality = FilterQuality.None
                            )
                        }
                    }
                    Column {
                        Text(
                            text = activeSkin.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = CheddarGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$unlockedSkinCount/${GameCatalog.heroSkins.size} outfits unlocked • Tap to swap",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = WarmIvory.copy(alpha = 0.86f),
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            // Large enticing START button
            Button(
                onClick = onStart,
                colors = ButtonDefaults.buttonColors(containerColor = ChiliRed),
                border = BorderStroke(4.dp, CheddarGold),
                shape = RoundedCornerShape(22.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 10.dp, pressedElevation = 3.dp),
                contentPadding = PaddingValues(horizontal = 36.dp, vertical = 12.dp),
                modifier = Modifier
                    .scale(startScale)
                    .height(66.dp)
                    .width(268.dp)
                    .testTag("home_start_button")
            ) {
                Icon(
                    Icons.Default.PlayArrow,
                    contentDescription = null,
                    tint = CheddarGold,
                    modifier = Modifier.size(36.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                BoldCheeseText(text = "START", height = 30.dp)
            }

            // Secondary quick navigation pills
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HomeQuickButton(
                    label = "OUTFITS",
                    icon = Icons.Default.Checkroom,
                    bgColor = BasilGreen,
                    testTag = "home_outfits_button",
                    onClick = onOpenOutfits
                )
                HomeQuickButton(
                    label = "PERKS",
                    icon = Icons.Default.Upgrade,
                    bgColor = BerryPlum,
                    testTag = "home_perks_button",
                    onClick = onOpenPerks
                )
                HomeQuickButton(
                    label = "STORY",
                    icon = Icons.Default.MenuBook,
                    bgColor = CheddarGold,
                    fgColor = EspressoInk,
                    testTag = "home_story_button",
                    onClick = onOpenStory
                )
            }
        }

        // Bottom-right subtle badge naming the featured Act artwork
        Surface(
            color = EspressoInk.copy(alpha = 0.72f),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.5.dp, WarmIvory.copy(alpha = 0.45f)),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(end = 14.dp, bottom = 10.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = CheddarGold, modifier = Modifier.size(13.dp))
                Text(
                    text = "${activeSkin.subtitle} • ♪ ${themeTrack.label}",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    color = WarmIvory,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun HomeQuickButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    bgColor: Color,
    fgColor: Color = WarmIvory,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(2.dp, EspressoInk),
        modifier = Modifier
            .height(48.dp)
            .testTag(testTag)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(icon, contentDescription = label, tint = fgColor, modifier = Modifier.size(17.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = fgColor, maxLines = 1)
        }
    }
}

private data class AmbientParticle(
    val baseX: Float,
    val baseY: Float,
    val speed: Float,
    val size: Float,
    val drift: Float,
    val offset: Float
)

@Composable
private fun HomeAmbientEffect(
    skinId: String,
    phase: Float,
    modifier: Modifier = Modifier
) {
    val isRain = skinId == "act2_dishie"
    val isEmber = skinId == "act4_head_chef" || skinId == "golden_baker"
    val isMagic = skinId == "act5_dark_wizard" || skinId == "shadow_ramen" || skinId == "rat_wizard_king"
    val isTimeStorm = skinId == "post_sue_evil"
    val isJamFirefly = skinId == "rat_sue"
    val isCandle = skinId == "act3_server"
    val isJethro1 = skinId == "jethro_1"
    val isJethro2 = skinId == "jethro_2"
    val isSmokeScene = isJethro1 || isJethro2

    val particles = remember(skinId) {
        val count = if (isRain) 34 else if (isSmokeScene) 30 else 24
        List(count) { i ->
            val seed = (i * 9301 + 49297) % 233280
            val s2 = (seed * 7 + 131) % 233280
            val s3 = (s2 * 13 + 97) % 233280
            AmbientParticle(
                baseX = (seed / 233280f),
                baseY = (s2 / 233280f),
                speed = if (isRain) 2.6f + (s3 % 18) / 10f else if (isSmokeScene) 0.45f + (s3 % 10) / 14f else 0.7f + (s3 % 12) / 12f,
                size = if (isRain) 14f + (seed % 14) else if (isSmokeScene && i < 12) 24f + (s3 % 28) else 2.2f + (s3 % 45) / 10f,
                drift = if (isSmokeScene) 0.045f + (s2 % 30) / 1000f else 0.018f + (s2 % 24) / 1000f,
                offset = (s3 / 233280f)
            )
        }
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val twoPi = (2.0 * PI).toFloat()

        particles.forEachIndexed { idx, p ->
            val t = (phase * p.speed + p.offset) % 1f
            if (isRain) {
                val x = ((p.baseX - t * 0.14f) % 1f + 1f) % 1f * w
                val y = t * h
                drawLine(
                    color = Color(0xFFBBD6F5).copy(alpha = 0.24f),
                    start = Offset(x, y),
                    end = Offset(x - 6f, y + p.size),
                    strokeWidth = 1.6f
                )
            } else {
                val rising = isEmber || isMagic || isCandle || isSmokeScene
                val y = if (rising) (1f - t) * h else ((p.baseY + sin(t * twoPi + p.offset * 6f) * 0.04f) * h)
                val x = (p.baseX + cos(t * twoPi * 1.2f + p.offset * 8f) * p.drift) * w
                val pulse = 0.45f + 0.55f * ((sin(t * twoPi * 2f + p.offset * 10f) + 1f) * 0.5f)
                val fadeEdge = sin(t * PI.toFloat()).coerceIn(0f, 1f)
                val isSmokePuff = isSmokeScene && idx < 12
                val alpha = (if (isSmokePuff) 0.11f else if (isCandle) 0.34f else 0.52f) * pulse * fadeEdge

                val color = when {
                    isJethro1 -> when {
                        isSmokePuff -> if (idx % 2 == 0) Color(0xFF9EE8BA) else Color(0xFFDDE5DF)
                        idx % 3 == 0 -> Color(0xFFFFB84D)
                        else -> Color(0xFF6EF59E)
                    }
                    isJethro2 -> when {
                        isSmokePuff -> if (idx % 2 == 0) Color(0xFFC79BFF) else Color(0xFFE6DCF5)
                        idx % 3 == 0 -> Color(0xFFFF8833)
                        else -> Color(0xFFB26EFF)
                    }
                    isEmber -> if (idx % 3 == 0) Color(0xFFFFD166) else Color(0xFFFF7A2F)
                    isMagic -> when {
                        skinId == "rat_wizard_king" && idx % 2 == 0 -> Color(0xFF6EF5F2)
                        idx % 3 == 0 -> Color(0xFFE0B4FF)
                        else -> Color(0xFF9E5EFF)
                    }
                    isTimeStorm -> if (idx % 2 == 0) Color(0xFFD799FF) else Color(0xFFF6C65B)
                    isJamFirefly -> if (idx % 4 == 0) Color(0xFFFF6D8A) else Color(0xFFFFE57F)
                    isCandle -> Color(0xFFFFCA6A)
                    else -> Color(0xFFFFF1B8)
                }

                // Soft outer glow halo + crisp bright core (or wide billowing haze for smoke puffs)
                drawCircle(
                    color = color.copy(alpha = alpha * if (isSmokePuff) 0.6f else 0.35f),
                    radius = p.size * (if (isSmokePuff) 1.9f else 2.5f),
                    center = Offset(x, y)
                )
                drawCircle(
                    color = color.copy(alpha = alpha),
                    radius = p.size,
                    center = Offset(x, y)
                )
            }
        }
    }
}

