package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.sp
import com.example.game.AllyEntity
import com.example.game.AllyKind
import com.example.game.EffectEntity
import com.example.game.EffectKind
import com.example.game.EnemyEntity
import com.example.game.GameUiState
import com.example.game.GroundZone
import com.example.game.GroundZoneKind
import com.example.game.HeroEntity
import com.example.game.LandmarkKind
import com.example.game.Level4Branch
import com.example.game.MapLandmark
import com.example.game.PixelBiomeTiles
import com.example.game.PixelMoreSprites
import com.example.game.PixelSpriteCatalog
import com.example.game.PixelTilesAndProps
import com.example.game.ProjectileEntity
import com.example.game.TowerDefenseStats
import com.example.game.TowerEntity
import com.example.game.TowerPad
import com.example.game.TowerType
import com.example.game.Vec2
import com.example.ui.theme.BasilGreen
import com.example.ui.theme.BerryPlum
import com.example.ui.theme.CheddarGold
import com.example.ui.theme.ChiliRed
import com.example.ui.theme.ChiliRedDark
import com.example.ui.theme.CobbleBase
import com.example.ui.theme.CobbleEdge
import com.example.ui.theme.CobbleShadow
import com.example.ui.theme.EspressoDarkOutline
import com.example.ui.theme.FrostMint
import com.example.ui.theme.OvenGlow
import com.example.ui.theme.PixelBadgeFontFamily
import com.example.ui.theme.SauceSplashOrange
import com.example.ui.theme.WarmIvory
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun BattlefieldCanvas(
    state: GameUiState,
    onFieldTap: (Vec2) -> Unit,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val cheeseAtlas = rememberBoldCheeseAtlas()

    Canvas(
        modifier = modifier.pointerInput(Unit) {
            detectTapGestures { offset ->
                if (size.width > 0 && size.height > 0) {
                    val nx = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                    val ny = (offset.y / size.height.toFloat()).coerceIn(0f, 1f)
                    onFieldTap(Vec2(nx, ny))
                }
            }
        }
    ) {
        val w = size.width
        val h = size.height
        val unit = min(w, h)
        val mapScale = if (state.stage.isEndless) 0.72f else 1f
        val scaledUnit = unit * mapScale

        // 1. Stardew-style detailed 16x16 tiled pixel terrain
        drawPixelTerrain(state.stage.themeId, w, h, scaledUnit)

        // 2. Ground-level landmarks
        state.stage.landmarks.filter {
            it.kind == LandmarkKind.POND || it.kind == LandmarkKind.LAVA_POOL || it.kind == LandmarkKind.FLOWER_PATCH
        }.forEach { drawLandmark(it, w, h, scaledUnit) }

        // 3. Crisp pixelated cobblestone road grid (supports 1 or 2 spawns / 1 or 2 Kitchen doors!)
        drawPixelatedRoads(state.stage.paths, state.stage.themeId, w, h, scaledUnit)

        // Bridges over path
        state.stage.landmarks.filter { it.kind == LandmarkKind.WOOD_BRIDGE }.forEach {
            drawLandmark(it, w, h, scaledUnit)
        }

        // 4. Persistent ground zones (Hot Sauce, Triple Cheese, Melted Ice, Boiling Soup Spill)
        state.groundZones.forEach { drawGroundZone(it, w, h, unit) }

        // 5. Standing landmarks behind characters
        state.stage.landmarks.filter {
            it.kind != LandmarkKind.POND &&
                it.kind != LandmarkKind.LAVA_POOL &&
                it.kind != LandmarkKind.FLOWER_PATCH &&
                it.kind != LandmarkKind.WOOD_BRIDGE
        }.sortedBy { it.position.y }.forEach { drawLandmark(it, w, h, scaledUnit) }

        // 6. All unique Spawn Portals at top & all unique Kitchen Gates at bottom
        val uniqueSpawns = state.stage.paths.mapNotNull { it.firstOrNull() }.distinct()
        uniqueSpawns.forEach { drawSpawnPortal(it, w, h, scaledUnit) }

        val uniqueGates = state.stage.paths.mapNotNull { it.lastOrNull() }.distinct()
        uniqueGates.forEach {
            drawKitchenGate(it, state.kitchenHp, state.maxKitchenHp, state.shieldHp, w, h, scaledUnit, textMeasurer)
        }

        // 7. Tower pads & strict range circles
        val towerByPad = state.towers.associateBy { it.padId }
        state.stage.pads.forEach { pad ->
            val tower = towerByPad[pad.id]
            val selected = state.selectedPadId == pad.id
            if (tower == null) {
                drawEmptyPad(pad, selected, w, h, scaledUnit)
            } else if (selected || tower.branch == Level4Branch.ICE_FREEZER) {
                val stats = TowerDefenseStats.statsFor(tower.type, tower.level, tower.branch)
                if (selected) {
                    drawRangeCircle(tower.position, stats.range, tower.type, w, h, unit)
                } else {
                    drawCircle(
                        color = FrostMint.copy(alpha = 0.09f),
                        radius = stats.range * unit,
                        center = Offset(tower.position.x * w, tower.position.y * h)
                    )
                }
            }
        }

        // 8. Food Towers (all 9 types, 3 base tiers + Lv4 branches!)
        state.towers.sortedBy { it.position.y }.forEach { tower ->
            drawPixelTower(tower, state.selectedPadId == tower.padId, w, h, scaledUnit)
        }

        // 8b. Chili Ring continuous ramping beam
        val enemyById = state.enemies.associateBy { it.id }
        state.towers.filter { it.branch == Level4Branch.CHILI_RING && it.beamTargetId != null }.forEach { tower ->
            val target = enemyById[tower.beamTargetId]
            if (target != null && target.hp > 0f) {
                val start = Offset(tower.position.x * w, tower.position.y * h - scaledUnit * 0.03f)
                val end = Offset(target.position.x * w, target.position.y * h)
                val thick = 8f + tower.beamRampTime * 4.5f
                drawLine(color = ChiliRed.copy(alpha = 0.85f), start = start, end = end, strokeWidth = thick + 6f, cap = StrokeCap.Butt)
                drawLine(color = CheddarGold, start = start, end = end, strokeWidth = thick * 0.55f, cap = StrokeCap.Butt)
            }
        }

        // 9. Depth-sorted ground enemies, Allies, Hero, then flying enemies above
        state.allies.sortedBy { it.position.y }.forEach { drawPixelAlly(it, w, h, scaledUnit) }
        state.enemies.filter { !it.type.isFlying || it.groundedTimer > 0f }.sortedBy { it.position.y }.forEach {
            drawPixelEnemy(it, w, h, scaledUnit)
        }
        drawPixelHero(state.hero, state.isHeroSelected, w, h, scaledUnit)
        state.enemies.filter { it.type.isFlying && it.groundedTimer <= 0f }.sortedBy { it.position.y }.forEach {
            drawPixelEnemy(it, w, h, scaledUnit)
        }

        // 10. Projectiles (including 8 radial pizza shrapnel slices!)
        state.projectiles.forEach { drawProjectile(it, w, h, unit) }

        // 11. Foreground VFX + BoldCheese bitmap callouts
        state.effects.forEach { drawForegroundEffect(it, w, h, unit, cheeseAtlas) }

        // 12. Targeting mode border cue
        if (state.isTargetingHotSauce) {
            drawRect(color = ChiliRed.copy(alpha = 0.09f), size = size)
            drawRect(
                color = ChiliRed,
                style = Stroke(width = 8f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(24f, 16f)))
            )
        } else if (state.isHeroSelected) {
            drawRect(color = CheddarGold.copy(alpha = 0.08f), size = size)
            drawRect(
                color = CheddarGold,
                style = Stroke(width = 8f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(20f, 14f)))
            )
        }
    }
}

private fun DrawScope.drawPixelTerrain(themeId: String, w: Float, h: Float, unit: Float) {
    val tiles = PixelBiomeTiles.tilesFor(themeId)
    val tilePx = (unit / 9f).roundToInt().coerceAtLeast(36)
    val cols = (w / tilePx).toInt() + 1
    val rows = (h / tilePx).toInt() + 1

    for (r in 0..rows) {
        for (c in 0..cols) {
            val hash = ((c * 73856093) xor (r * 19349663)) and 0x7FFFFFFF
            val idx = if (hash % 11 == 0 && tiles.size > 2) 2
            else if (hash % 5 == 0 && tiles.size > 3) 3
            else hash % tiles.size.coerceAtMost(2)
            drawImage(
                image = tiles[idx],
                dstOffset = IntOffset(c * tilePx, r * tilePx),
                dstSize = IntSize(tilePx + 1, tilePx + 1),
                filterQuality = FilterQuality.None
            )
        }
    }
}

private fun DrawScope.drawPixelatedRoads(
    paths: List<List<Vec2>>,
    themeId: String,
    w: Float,
    h: Float,
    unit: Float
) {
    if (paths.isEmpty()) return
    // Crisp virtual pixel block size aligned with our Stardew 16x16 terrain tiles
    val cellPx = (unit / 42f).roundToInt().coerceIn(7, 15)
    val cols = (w / cellPx).toInt() + 1
    val rows = (h / cellPx).toInt() + 1

    // Rasterize all lane points onto a boolean grid for cohesive multi-lane junctions!
    val roadMask = BooleanArray(cols * rows)
    val coreMask = BooleanArray(cols * rows)
    val borderMask = BooleanArray(cols * rows)
    val radiusCore = 1
    val radiusRoad = 2

    fun markCircle(cx: Int, cy: Int, r: Int, target: BooleanArray) {
        for (dy in -r..r) {
            for (dx in -r..r) {
                if (dx * dx + dy * dy <= r * r + 1) {
                    val nx = cx + dx
                    val ny = cy + dy
                    if (nx in 0 until cols && ny in 0 until rows) {
                        target[ny * cols + nx] = true
                    }
                }
            }
        }
    }

    paths.forEach { lane ->
        for (i in lane.indices) {
            val a = lane[i]
            val b = if (i < lane.lastIndex) lane[i + 1] else a
            val steps = 4
            for (s in 0..steps) {
                val t = s.toFloat() / steps.toFloat()
                val px = ((a.x + (b.x - a.x) * t) * w / cellPx).roundToInt()
                val py = ((a.y + (b.y - a.y) * t) * h / cellPx).roundToInt()
                markCircle(px, py, radiusRoad, roadMask)
                markCircle(px, py, radiusCore, coreMask)
            }
        }
    }

    // Compute 1-pixel crisp border mask around the road
    for (r in 0 until rows) {
        for (c in 0 until cols) {
            val idx = r * cols + c
            if (roadMask[idx]) continue
            val adj = (c > 0 && roadMask[idx - 1]) ||
                (c + 1 < cols && roadMask[idx + 1]) ||
                (r > 0 && roadMask[idx - cols]) ||
                (r + 1 < rows && roadMask[idx + cols])
            if (adj) borderMask[idx] = true
        }
    }

    data class RoadPalette(
        val outline: Color,
        val curb: Color,
        val mid: Color,
        val inner: Color,
        val highlight: Color,
        val speck: Color
    )

    val (outlineCol, curbCol, midCol, innerCol, highlightCol, speckCol) = when (themeId) {
        "rubbish" -> RoadPalette(
            Color(0xFF232622), Color(0xFF474C45), Color(0xFF696F66),
            Color(0xFF8C9187), Color(0xFFB3B8AD), Color(0xFF3E453B)
        )
        "dining" -> RoadPalette(
            Color(0xFF3B120E), Color(0xFFD9A738), Color(0xFF8A1F1A),
            Color(0xFFB52D26), Color(0xFFE05248), Color(0xFF691612)
        )
        "kitchen" -> RoadPalette(
            Color(0xFF2D3338), Color(0xFF5A656E), Color(0xFF9AA5AE),
            Color(0xFFD4DCE0), Color(0xFFF5F8FA), Color(0xFF7B8894)
        )
        "apocalypse" -> RoadPalette(
            Color(0xFF14071F), Color(0xFF8F33D9), Color(0xFF341B4A),
            Color(0xFF4E2A6B), Color(0xFF58F2E2), Color(0xFF21102E)
        )
        "grill" -> RoadPalette(
            Color(0xFF2B120E), Color(0xFF542C22), Color(0xFF7D4B3D),
            Color(0xFFA06B56), Color(0xFFC28E74), Color(0xFF5C3126)
        )
        "courtyard" -> RoadPalette(
            Color(0xFF223026), Color(0xFF6B635B), Color(0xFF9C9184),
            Color(0xFFC2B7A8), Color(0xFFDFD5C6), Color(0xFF7A7066)
        )
        else -> RoadPalette(
            Color(0xFF33451E), Color(0xFF8C633B), CobbleEdge,
            CobbleBase, Color(0xFFEFD29E), CobbleShadow
        )
    }

    val cellSize = Size(cellPx.toFloat() + 0.5f, cellPx.toFloat() + 0.5f)
    for (r in 0 until rows) {
        for (c in 0 until cols) {
            val idx = r * cols + c
            val x = (c * cellPx).toFloat()
            val y = (r * cellPx).toFloat()
            val hash = ((c * 73856093) xor (r * 19349663)) and 0x7FFFFFFF

            when {
                borderMask[idx] -> {
                    drawRect(outlineCol, Offset(x, y), cellSize)
                }
                roadMask[idx] && !coreMask[idx] -> {
                    // Pixelated dirt/stone shoulder bevel
                    val col = if ((c + r) % 3 == 0) midCol else curbCol
                    drawRect(col, Offset(x, y), cellSize)
                }
                coreMask[idx] -> {
                    // Hand-dithered cobblestone interior with individual pixel bricks & highlights
                    val col = when {
                        hash % 13 == 0 -> highlightCol
                        hash % 9 == 0 -> speckCol
                        (c + r) % 2 == 0 -> innerCol
                        else -> midCol
                    }
                    drawRect(col, Offset(x, y), cellSize)
                    if (hash % 17 == 0) {
                        // Crisp dark cobble crack line inside pixel brick
                        drawRect(outlineCol.copy(alpha = 0.25f), Offset(x, y + cellPx * 0.7f), Size(cellPx.toFloat(), cellPx * 0.22f))
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawPixelBlob(
    cx: Float,
    cy: Float,
    radius: Float,
    color: Color
) {
    val px = (radius / 3f).coerceAtLeast(3f)
    // Stepped 3-tier pixel puddle/diamond so ground spills match pixel-art style
    drawRect(color, Offset(cx - px * 3f, cy - px * 1f), Size(px * 6f, px * 2f))
    drawRect(color, Offset(cx - px * 2f, cy - px * 2f), Size(px * 4f, px * 4f))
    drawRect(color, Offset(cx - px * 1f, cy - px * 3f), Size(px * 2f, px * 6f))
}

private fun DrawScope.drawGroundZone(z: GroundZone, w: Float, h: Float, unit: Float) {
    val progress = (z.elapsed / z.duration).coerceIn(0f, 1f)
    val alpha = (1f - progress * 0.55f).coerceIn(0.25f, 0.85f)
    val cx = z.position.x * w
    val cy = z.position.y * h
    val r = z.radius * unit
    when (z.kind) {
        GroundZoneKind.HOT_SAUCE -> {
            drawPixelBlob(cx, cy, r, ChiliRedDark.copy(alpha = alpha * 0.7f))
            drawPixelBlob(cx, cy, r * 0.74f, SauceSplashOrange.copy(alpha = alpha * 0.65f))
        }
        GroundZoneKind.TRIPLE_CHEESE -> {
            drawPixelBlob(cx, cy, r, Color(0xFFBA7B12).copy(alpha = alpha * 0.7f))
            drawPixelBlob(cx, cy, r * 0.76f, CheddarGold.copy(alpha = alpha * 0.72f))
        }
        GroundZoneKind.MELTED_ICE -> {
            drawPixelBlob(cx, cy, r, Color(0xFF1F9BA3).copy(alpha = alpha * 0.65f))
            drawPixelBlob(cx, cy, r * 0.75f, FrostMint.copy(alpha = alpha * 0.62f))
        }
        GroundZoneKind.SOUP_SPILL -> {
            drawPixelBlob(cx, cy, r, Color(0xFF9C3E18).copy(alpha = alpha * 0.72f))
            drawPixelBlob(cx, cy, r * 0.70f, OvenGlow.copy(alpha = alpha * 0.68f))
            val herb = (r * 0.22f).coerceAtLeast(4f)
            drawRect(BasilGreen.copy(alpha = alpha * 0.65f), Offset(cx + r * 0.18f, cy - r * 0.18f), Size(herb, herb))
        }
    }
}

private fun DrawScope.drawLandmark(lm: MapLandmark, w: Float, h: Float, unit: Float) {
    val cx = lm.position.x * w
    val cy = lm.position.y * h
    val s = lm.scale
    when (lm.kind) {
        LandmarkKind.OAK_TREE -> drawPixelSprite(PixelTilesAndProps.oakTree, cx, cy, unit * 0.14f * s, shadow = true)
        LandmarkKind.PINE_TREE -> drawPixelSprite(PixelTilesAndProps.pineTree, cx, cy, unit * 0.135f * s, shadow = true)
        LandmarkKind.STONE_WELL -> drawPixelSprite(PixelTilesAndProps.stoneWell, cx, cy, unit * 0.115f * s, shadow = true)
        LandmarkKind.STUMP_HERBS -> drawPixelSprite(PixelTilesAndProps.stumpHerbs, cx, cy, unit * 0.105f * s, shadow = true)
        LandmarkKind.CRATE_STACK -> drawPixelSprite(PixelTilesAndProps.crateStack, cx, cy, unit * 0.092f * s, shadow = true)
        LandmarkKind.SIGNPOST -> drawPixelSprite(PixelTilesAndProps.signpost, cx, cy, unit * 0.085f * s, shadow = true)
        LandmarkKind.FLOWER_PATCH -> drawPixelSprite(PixelTilesAndProps.flowerPatch, cx, cy, unit * 0.088f * s, shadow = false)
        LandmarkKind.EMBER_ROCK -> drawPixelSprite(PixelTilesAndProps.emberRock, cx, cy, unit * 0.115f * s, shadow = true)
        LandmarkKind.FENCE_RUN -> drawPixelSprite(PixelTilesAndProps.pixelFenceRun, cx, cy, unit * 0.15f * s, shadow = true)
        LandmarkKind.POND -> drawPixelSprite(PixelTilesAndProps.pixelPond, cx, cy, unit * 0.18f * s, shadow = false)
        LandmarkKind.LAVA_POOL -> drawPixelSprite(PixelTilesAndProps.pixelLavaPool, cx, cy, unit * 0.17f * s, shadow = false)
        LandmarkKind.WOOD_BRIDGE -> drawPixelSprite(PixelTilesAndProps.pixelWoodBridge, cx, cy, unit * 0.16f * s, shadow = false)
    }
}

private fun DrawScope.drawSpawnPortal(pos: Vec2, w: Float, h: Float, unit: Float) {
    val cx = pos.x * w
    val cy = pos.y * h
    drawPixelSprite(PixelTilesAndProps.spawnPortal, cx, cy, unit * 0.165f, shadow = true)
    // Crisp stepped pixel arrow cue pointing rightward
    val px = (unit * 0.0085f).coerceAtLeast(3f)
    val ax = cx + unit * 0.068f
    val ay = cy
    // Dark outline steps
    drawRect(EspressoDarkOutline, Offset(ax - px * 0.4f, ay - px * 2.4f), Size(px * 1.6f, px * 4.8f))
    drawRect(EspressoDarkOutline, Offset(ax + px * 0.8f, ay - px * 1.6f), Size(px * 1.6f, px * 3.2f))
    drawRect(EspressoDarkOutline, Offset(ax + px * 2.0f, ay - px * 0.9f), Size(px * 1.6f, px * 1.8f))
    // Chili red pixel arrow interior
    drawRect(ChiliRed, Offset(ax, ay - px * 1.9f), Size(px * 1.0f, px * 3.8f))
    drawRect(ChiliRed, Offset(ax + px * 1.0f, ay - px * 1.1f), Size(px * 1.0f, px * 2.2f))
    drawRect(ChiliRed, Offset(ax + px * 2.0f, ay - px * 0.5f), Size(px * 1.0f, px * 1.0f))
}

private fun DrawScope.drawKitchenGate(
    pos: Vec2,
    hp: Int,
    maxHp: Int,
    shieldHp: Int,
    w: Float,
    h: Float,
    unit: Float,
    textMeasurer: TextMeasurer
) {
    val cx = pos.x * w
    val cy = pos.y * h + unit * 0.012f
    val castleSize = unit * 0.25f
    drawPixelSprite(PixelTilesAndProps.kitchenCastle, cx, cy, castleSize, shadow = true)

    val ratio = (hp.toFloat() / maxHp.toFloat()).coerceIn(0f, 1f)
    val barW = castleSize * 0.88f
    val barH = unit * 0.026f
    val bx = cx - barW / 2f
    val by = cy - castleSize * 0.46f - barH
    // Crisp squared pixel-bordered HP bar
    drawRect(EspressoDarkOutline, Offset(bx - 3f, by - 3f), Size(barW + 6f, barH + 6f))
    drawRect(Color(0xFF421F18), Offset(bx, by), Size(barW, barH))
    val hpColor = when {
        ratio >= 0.7f -> BasilGreen
        ratio >= 0.35f -> CheddarGold
        else -> ChiliRed
    }
    drawRect(hpColor, Offset(bx, by), Size(barW * ratio, barH))
    val labelText = if (shieldHp > 0) "HP $hp+$shieldHp" else "HP $hp/$maxHp"
    val measured = textMeasurer.measure(
        text = labelText,
        style = TextStyle(fontFamily = PixelBadgeFontFamily, fontSize = 8.sp, fontWeight = FontWeight.Bold, color = WarmIvory)
    )
    drawText(measured, topLeft = Offset(cx - measured.size.width / 2f, by + (barH - measured.size.height) / 2f))
}

private fun DrawScope.drawEmptyPad(pad: TowerPad, selected: Boolean, w: Float, h: Float, unit: Float) {
    val cx = pad.position.x * w
    val cy = pad.position.y * h
    if (selected) {
        drawPixelBlob(cx, cy, unit * 0.072f, CheddarGold.copy(alpha = 0.50f))
    }
    drawPixelSprite(PixelTilesAndProps.woodPad, cx, cy, unit * 0.115f, shadow = true)
}

private fun DrawScope.drawRangeCircle(pos: Vec2, range: Float, type: TowerType, w: Float, h: Float, unit: Float) {
    val tint = when (type) {
        TowerType.CHILI -> ChiliRed
        TowerType.PIZZA -> CheddarGold
        TowerType.ICE_CREAM -> FrostMint
        TowerType.OVEN -> OvenGlow
        TowerType.CHEESE -> Color(0xFFFFCA36)
        TowerType.KEBABS -> Color(0xFFD9683A)
        TowerType.SOUP -> BasilGreen
        TowerType.ALCOHOL -> BerryPlum
        TowerType.SHELLFISH -> Color(0xFFE03E2E)
    }
    val center = Offset(pos.x * w, pos.y * h)
    drawCircle(tint.copy(alpha = 0.14f), range * unit, center)
    drawCircle(tint.copy(alpha = 0.85f), range * unit, center, style = Stroke(4f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f))))
}

private fun DrawScope.drawPixelTower(tower: TowerEntity, selected: Boolean, w: Float, h: Float, unit: Float) {
    val cx = tower.position.x * w
    val cy = tower.position.y * h
    val baseSize = unit * (0.128f + (tower.level.coerceAtMost(4) - 1) * 0.011f)
    val squash = tower.recoil * 0.08f
    if (selected) {
        drawPixelBlob(cx, cy + 4f, baseSize * 0.56f, CheddarGold.copy(alpha = 0.48f))
    }
    val sprite = PixelSpriteCatalog.towerSprite(tower.type, tower.level, tower.branch)
    drawPixelSprite(sprite, cx, cy - squash * baseSize * 0.25f, baseSize * (1f + squash), shadow = true)

    // Crisp pixel square star pips (up to 4; gold/crimson crown for Lv4 Branch!)
    val pipS = (unit * 0.017f).coerceAtLeast(6f)
    val gap = (pipS * 0.45f).coerceAtLeast(3f)
    val totalW = tower.level * pipS + (tower.level - 1) * gap
    val startX = cx - totalW / 2f
    val py = cy + baseSize * 0.41f
    for (i in 0 until tower.level) {
        val px = startX + i * (pipS + gap)
        drawRect(EspressoDarkOutline, Offset(px - 2f, py - 2f), Size(pipS + 4f, pipS + 4f))
        val col = if (tower.level == 4) ChiliRed else if (tower.level >= 3) CheddarGold else WarmIvory
        drawRect(col, Offset(px, py), Size(pipS, pipS))
    }
}

private fun DrawScope.drawPixelAlly(ally: AllyEntity, w: Float, h: Float, unit: Float) {
    val cx = ally.position.x * w
    val cy = ally.position.y * h
    val sizePx = unit * when (ally.kind) {
        AllyKind.LOBSTER -> 0.145f
        AllyKind.SOUS_CHEF -> 0.090f
        else -> 0.086f
    }
    val frame = if (ally.swingAnim > 0f) 1 else 0
    val sprite = PixelMoreSprites.allySprite(ally.kind, frame)
    drawPixelSprite(sprite, cx, cy, sizePx, shadow = true)

    val ratio = (ally.hp / ally.maxHp).coerceIn(0f, 1f)
    val bw = sizePx * 0.76f
    val bh = 5f
    val bx = cx - bw / 2f
    val by = cy - sizePx * 0.50f - bh
    drawRect(EspressoDarkOutline, Offset(bx - 1f, by - 1f), Size(bw + 2f, bh + 2f))
    drawRect(Color(0xFF1A3622), Offset(bx, by), Size(bw, bh))
    drawRect(if (ally.kind == AllyKind.LOBSTER) ChiliRed else FrostMint, Offset(bx, by), Size(bw * ratio, bh))
}

private fun DrawScope.drawPixelHero(hero: HeroEntity, isSelected: Boolean, w: Float, h: Float, unit: Float) {
    val cx = hero.position.x * w
    val cy = hero.position.y * h
    val heroSize = unit * if (hero.smokeBreakActive) 0.148f else 0.125f
    val frame = if (hero.walkPhase.toInt() % 2 == 0) 0 else 1

    if (hero.smokeBreakActive) {
        drawCircle(ChiliRed.copy(alpha = 0.25f), heroSize * 0.85f, Offset(cx, cy))
        drawCircle(CheddarGold, heroSize * 0.65f, Offset(cx, cy), style = Stroke(5f))
    } else if (hero.energyDrinkActive) {
        drawCircle(FrostMint.copy(alpha = 0.45f), heroSize * 0.55f, Offset(cx, cy + heroSize * 0.25f), style = Stroke(4f))
    }

    // Hero selected ring when user tapped Hero to move!
    drawCircle(
        color = if (isSelected) CheddarGold else if (hero.autoAttackEnabled) BasilGreen.copy(alpha = 0.8f) else WarmIvory.copy(alpha = 0.55f),
        radius = heroSize * (if (isSelected) 0.62f else 0.44f),
        center = Offset(cx, cy + heroSize * 0.26f),
        style = if (isSelected) Stroke(6f) else Stroke(3.5f, pathEffect = if (hero.autoAttackEnabled) null else PathEffect.dashPathEffect(floatArrayOf(8f, 6f)))
    )

    if (hero.swingAnim > 0f) {
        val dir = if (hero.facingRight) 1f else -1f
        drawCircle(CheddarGold.copy(alpha = hero.swingAnim * 1.4f), heroSize * 0.78f, Offset(cx + dir * heroSize * 0.28f, cy), style = Stroke(8f))
    }
    val sprite = PixelSpriteCatalog.heroSprite(hero.skinId, frame, hero.facingRight)
    drawPixelSprite(sprite, cx, cy, heroSize, shadow = true)
}

private fun DrawScope.drawPixelEnemy(enemy: EnemyEntity, w: Float, h: Float, unit: Float) {
    val flyingNow = enemy.type.isFlying && enemy.groundedTimer <= 0f
    val bob = sin(enemy.bobPhase) * (if (flyingNow) unit * 0.014f else unit * 0.005f)
    val cx = enemy.position.x * w
    val cy = enemy.position.y * h + bob
    val spriteSize = unit * (if (enemy.type.isBoss) 0.19f else enemy.type.radius * 3.8f)
    val frame = (enemy.bobPhase * 0.8f).toInt() % 2

    val sprite = PixelSpriteCatalog.enemySprite(enemy.type, frame)
    val tint = when {
        enemy.hitFlash > 0f -> ColorFilter.tint(WarmIvory)
        enemy.pacified -> ColorFilter.tint(Color(0xFF91D9A8).copy(alpha = 0.72f))
        enemy.slowTimer > 0f -> ColorFilter.tint(FrostMint.copy(alpha = 0.65f))
        else -> null
    }
    drawPixelSprite(sprite, cx, cy, spriteSize, shadow = true, colorFilter = tint, shadowYOffset = if (flyingNow) unit * 0.025f else 0f)

    if (enemy.burnTimer > 0f) {
        drawCircle(SauceSplashOrange, unit * 0.013f, Offset(cx + spriteSize * 0.28f, cy - spriteSize * 0.24f))
        drawCircle(CheddarGold, unit * 0.007f, Offset(cx + spriteSize * 0.28f, cy - spriteSize * 0.24f))
    }
    if (enemy.fearTimer > 0f) {
        drawCircle(BerryPlum, unit * 0.012f, Offset(cx - spriteSize * 0.28f, cy - spriteSize * 0.28f))
    }
    if (enemy.stunTimer > 0f) {
        drawCircle(CheddarGold, spriteSize * 0.34f, Offset(cx, cy - spriteSize * 0.34f), style = Stroke(3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))))
    }
    if (enemy.pacified) {
        drawCircle(BasilGreen, unit * 0.010f, Offset(cx, cy - spriteSize * 0.42f))
    }

    val ratio = (enemy.hp / enemy.maxHp).coerceIn(0f, 1f)
    val bw = spriteSize * (if (enemy.type.isBoss) 0.92f else 0.72f)
    val bh = if (enemy.type.isBoss) 10f else 6f
    val bx = cx - bw / 2f
    val by = cy - spriteSize * 0.50f - bh
    drawRect(EspressoDarkOutline, Offset(bx - 1.5f, by - 1.5f), Size(bw + 3f, bh + 3f))
    drawRect(Color(0xFF421F18), Offset(bx, by), Size(bw, bh))
    drawRect(if (enemy.type.isBoss) ChiliRed else if (enemy.pacified) FrostMint else BasilGreen, Offset(bx, by), Size(bw * ratio, bh))
}

private fun DrawScope.drawPixelSprite(
    sprite: ImageBitmap,
    cx: Float,
    cy: Float,
    targetW: Float,
    shadow: Boolean,
    colorFilter: ColorFilter? = null,
    shadowYOffset: Float = 0f
) {
    val aspect = sprite.height.toFloat() / sprite.width.toFloat().coerceAtLeast(1f)
    val dw = targetW.roundToInt().coerceAtLeast(4)
    val dh = (targetW * aspect).roundToInt().coerceAtLeast(4)
    if (shadow) {
        // Stepped 2-layer pixel shadow instead of smooth oval
        val sy = cy + dh * 0.32f + shadowYOffset
        drawRect(
            EspressoDarkOutline.copy(alpha = 0.26f),
            Offset(cx - dw * 0.34f, sy),
            Size(dw * 0.68f, dh * 0.14f)
        )
        drawRect(
            EspressoDarkOutline.copy(alpha = 0.18f),
            Offset(cx - dw * 0.24f, sy + dh * 0.12f),
            Size(dw * 0.48f, dh * 0.08f)
        )
    }
    drawImage(
        image = sprite,
        dstOffset = IntOffset((cx - dw / 2f).roundToInt(), (cy - dh / 2f).roundToInt()),
        dstSize = IntSize(dw, dh),
        colorFilter = colorFilter,
        filterQuality = FilterQuality.None
    )
}

private fun DrawScope.drawProjectile(p: ProjectileEntity, w: Float, h: Float, unit: Float) {
    val cx = p.position.x * w
    val cy = p.position.y * h
    val r = when {
        p.isShrapnel -> unit * 0.014f
        p.towerType == TowerType.PIZZA -> unit * 0.024f
        p.towerType == TowerType.ICE_CREAM -> unit * 0.017f
        else -> unit * 0.016f
    }
    val color = when (p.towerType) {
        TowerType.CHILI -> SauceSplashOrange
        TowerType.PIZZA -> CheddarGold
        TowerType.ICE_CREAM -> FrostMint
        TowerType.SOUP -> OvenGlow
        TowerType.CHEESE -> Color(0xFFFFD84D)
        else -> WarmIvory
    }
    drawRect(EspressoDarkOutline, Offset(cx - r - 2f, cy - r - 2f), Size((r + 2f) * 2f, (r + 2f) * 2f))
    drawRect(color, Offset(cx - r, cy - r), Size(r * 2f, r * 2f))
}

private fun DrawScope.drawForegroundEffect(
    e: EffectEntity,
    w: Float,
    h: Float,
    unit: Float,
    cheeseAtlas: ImageBitmap
) {
    val t = (e.elapsed / e.duration).coerceIn(0f, 1f)
    val cx = e.position.x * w
    val cy = e.position.y * h

    when (e.kind) {
        EffectKind.SPLASH_RING, EffectKind.GATE_DAMAGE, EffectKind.INSTAKILL_FLASH -> {
            val col = when (e.kind) {
                EffectKind.GATE_DAMAGE -> ChiliRed
                EffectKind.INSTAKILL_FLASH -> WarmIvory
                else -> SauceSplashOrange
            }
            drawCircle(col.copy(alpha = 1f - t), e.radius * unit * (0.4f + t * 0.9f), Offset(cx, cy), style = Stroke(8f * (1f - t * 0.6f)))
            if (e.text.isNotEmpty()) {
                val scale = (unit / 1000f).coerceAtLeast(0.42f)
                val tw = BoldCheeseFont.measureWidthUnits(e.text) * scale
                drawBoldCheeseText(cheeseAtlas, e.text, cx - tw / 2f, cy - t * 48f - 32f, scale, shadowPx = 3f, alpha = 1f - t * 0.6f)
            }
        }
        EffectKind.FROST_NOVA -> {
            drawCircle(FrostMint.copy(alpha = (1f - t) * 0.35f), e.radius * unit * t, Offset(cx, cy))
            drawCircle(WarmIvory.copy(alpha = 1f - t), e.radius * unit * t, Offset(cx, cy), style = Stroke(7f))
        }
        EffectKind.GARLIC_WAVE -> {
            drawCircle(CheddarGold.copy(alpha = 1f - t), e.radius * unit * t, Offset(cx, cy), style = Stroke(9f))
        }
        EffectKind.KEBAB_SPIKE -> {
            val hSpike = unit * 0.08f * (1f - t * 0.35f)
            drawLine(EspressoDarkOutline, Offset(cx, cy + 8f), Offset(cx, cy - hSpike), strokeWidth = 10f, cap = StrokeCap.Round)
            drawLine(Color(0xFFCED6E0), Offset(cx, cy + 6f), Offset(cx, cy - hSpike + 4f), strokeWidth = 5f, cap = StrokeCap.Round)
        }
        EffectKind.SKEWER_LINE -> {
            val len = e.radius * unit
            drawLine(ChiliRed.copy(alpha = 1f - t), Offset(cx - len, cy + len * 0.5f), Offset(cx + len, cy - len * 0.5f), strokeWidth = 16f, cap = StrokeCap.Round)
            drawLine(WarmIvory.copy(alpha = 1f - t), Offset(cx - len, cy + len * 0.5f), Offset(cx + len, cy - len * 0.5f), strokeWidth = 6f, cap = StrokeCap.Round)
        }
        EffectKind.DRAGON_BEAM -> {
            val len = e.radius * unit
            val ex = cx + cos(e.angle) * len
            val ey = cy + sin(e.angle) * len
            drawLine(ChiliRed.copy(alpha = 1f - t), Offset(cx, cy), Offset(ex, ey), strokeWidth = 28f * (1f - t * 0.5f), cap = StrokeCap.Round)
            drawLine(CheddarGold.copy(alpha = 1f - t), Offset(cx, cy), Offset(ex, ey), strokeWidth = 12f * (1f - t * 0.5f), cap = StrokeCap.Round)
        }
        EffectKind.HIT_SPARK -> {
            drawCircle(CheddarGold.copy(alpha = 1f - t), e.radius * unit * (0.4f + t), Offset(cx, cy), style = Stroke(5f))
        }
        EffectKind.FLOATING_TEXT -> {
            val scale = (unit / 1150f).coerceAtLeast(0.38f)
            val tw = BoldCheeseFont.measureWidthUnits(e.text) * scale
            drawBoldCheeseText(cheeseAtlas, e.text, cx - tw / 2f, cy - t * 44f - 22f, scale, shadowPx = 2.5f, alpha = 1f - t * 0.7f)
        }
    }
}
