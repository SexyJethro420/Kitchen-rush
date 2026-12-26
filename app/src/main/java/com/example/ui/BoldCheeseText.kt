package com.example.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.EspressoDarkOutline
import kotlin.math.roundToInt

/**
 * Exact glyph metadata parsed from BoldCheese.lua (NicoBold bitmap font atlas, 250x306).
 */
data class BitmapGlyph(
    val x: Int,
    val y: Int,
    val width: Int,
    val height: Int,
    val xoffset: Int,
    val yoffset: Int,
    val xadvance: Int
)

object BoldCheeseFont {
    const val LINE_HEIGHT = 38

    val glyphs: Map<Char, BitmapGlyph> = mapOf(
        ' ' to BitmapGlyph(148, 286, 0, 0, 0, 30, 11),
        '!' to BitmapGlyph(114, 202, 12, 30, 2, 2, 11),
        '"' to BitmapGlyph(216, 262, 20, 16, 0, 2, 17),
        '#' to BitmapGlyph(176, 42, 30, 30, 2, 2, 29),
        '$' to BitmapGlyph(174, 2, 22, 32, 2, 2, 21),
        '%' to BitmapGlyph(74, 42, 32, 30, 2, 2, 31),
        '&' to BitmapGlyph(98, 74, 28, 30, 2, 2, 27),
        '\'' to BitmapGlyph(38, 286, 10, 16, 2, 2, 9),
        '(' to BitmapGlyph(72, 2, 16, 34, 0, 2, 13),
        ')' to BitmapGlyph(90, 2, 16, 34, 0, 2, 13),
        '*' to BitmapGlyph(2, 286, 20, 16, 0, 2, 17),
        '+' to BitmapGlyph(172, 262, 18, 18, 0, 6, 15),
        ',' to BitmapGlyph(24, 286, 12, 16, 2, 20, 11),
        '-' to BitmapGlyph(128, 286, 18, 10, 2, 12, 17),
        '.' to BitmapGlyph(76, 286, 12, 12, 2, 20, 11),
        '/' to BitmapGlyph(222, 2, 20, 32, 4, 2, 21),
        '0' to BitmapGlyph(198, 106, 24, 30, 2, 2, 23),
        '1' to BitmapGlyph(50, 202, 20, 30, 2, 2, 19),
        '2' to BitmapGlyph(28, 170, 22, 30, 2, 2, 21),
        '3' to BitmapGlyph(52, 170, 22, 30, 2, 2, 21),
        '4' to BitmapGlyph(2, 106, 26, 30, 0, 2, 23),
        '5' to BitmapGlyph(76, 170, 22, 30, 2, 2, 21),
        '6' to BitmapGlyph(100, 170, 22, 30, 2, 2, 21),
        '7' to BitmapGlyph(224, 106, 24, 30, 0, 2, 21),
        '8' to BitmapGlyph(124, 170, 22, 30, 2, 2, 21),
        '9' to BitmapGlyph(2, 138, 24, 30, 2, 2, 23),
        ':' to BitmapGlyph(158, 262, 12, 22, 2, 6, 11),
        ';' to BitmapGlyph(192, 202, 14, 28, 2, 10, 13),
        '<' to BitmapGlyph(208, 202, 24, 26, 0, 4, 21),
        '=' to BitmapGlyph(192, 262, 22, 16, 0, 10, 19),
        '>' to BitmapGlyph(2, 234, 24, 26, 2, 4, 23),
        '?' to BitmapGlyph(148, 170, 22, 30, 2, 2, 21),
        '@' to BitmapGlyph(208, 42, 30, 30, 2, 6, 29),
        'A' to BitmapGlyph(2, 74, 30, 30, 0, 2, 27),
        'B' to BitmapGlyph(28, 138, 24, 30, 2, 2, 23),
        'C' to BitmapGlyph(128, 74, 28, 30, 0, 2, 25),
        'D' to BitmapGlyph(158, 74, 28, 30, 2, 2, 27),
        'E' to BitmapGlyph(172, 170, 22, 30, 2, 2, 21),
        'F' to BitmapGlyph(196, 170, 22, 30, 2, 2, 21),
        'G' to BitmapGlyph(108, 42, 32, 30, 0, 2, 29),
        'H' to BitmapGlyph(30, 106, 26, 30, 2, 2, 25),
        'I' to BitmapGlyph(128, 202, 12, 30, 2, 2, 11),
        'J' to BitmapGlyph(220, 170, 22, 30, 0, 2, 19),
        'K' to BitmapGlyph(188, 74, 28, 30, 2, 2, 27),
        'L' to BitmapGlyph(72, 202, 20, 30, 2, 2, 19),
        'M' to BitmapGlyph(2, 42, 34, 30, 0, 2, 31),
        'N' to BitmapGlyph(34, 74, 30, 30, 2, 2, 29),
        'O' to BitmapGlyph(142, 42, 32, 30, 0, 2, 29),
        'P' to BitmapGlyph(54, 138, 24, 30, 2, 2, 23),
        'Q' to BitmapGlyph(140, 2, 32, 32, 0, 2, 29),
        'R' to BitmapGlyph(58, 106, 26, 30, 2, 2, 25),
        'S' to BitmapGlyph(2, 202, 22, 30, 2, 2, 21),
        'T' to BitmapGlyph(80, 138, 24, 30, 0, 2, 21),
        'U' to BitmapGlyph(86, 106, 26, 30, 2, 2, 25),
        'V' to BitmapGlyph(66, 74, 30, 30, 0, 2, 27),
        'W' to BitmapGlyph(38, 42, 34, 30, 0, 2, 31),
        'X' to BitmapGlyph(114, 106, 26, 30, 2, 2, 25),
        'Y' to BitmapGlyph(218, 74, 28, 30, 0, 2, 25),
        'Z' to BitmapGlyph(142, 106, 26, 30, 0, 2, 23),
        '[' to BitmapGlyph(108, 2, 14, 34, 2, 2, 13),
        '\\' to BitmapGlyph(198, 2, 22, 32, 0, 2, 19),
        ']' to BitmapGlyph(124, 2, 14, 34, 0, 2, 11),
        '^' to BitmapGlyph(28, 234, 28, 24, 2, 2, 27),
        '_' to BitmapGlyph(104, 286, 22, 10, 2, 26, 21),
        '`' to BitmapGlyph(90, 286, 12, 12, 0, 2, 9),
        'a' to BitmapGlyph(128, 234, 24, 22, 2, 10, 23),
        'b' to BitmapGlyph(106, 138, 24, 30, 2, 2, 23),
        'c' to BitmapGlyph(74, 262, 20, 22, 2, 10, 19),
        'd' to BitmapGlyph(132, 138, 24, 30, 2, 2, 23),
        'e' to BitmapGlyph(180, 234, 22, 22, 2, 10, 21),
        'f' to BitmapGlyph(94, 202, 18, 30, 0, 2, 15),
        'g' to BitmapGlyph(158, 138, 24, 30, 2, 10, 23),
        'h' to BitmapGlyph(26, 202, 22, 30, 2, 2, 21),
        'i' to BitmapGlyph(142, 202, 12, 30, 2, 2, 11),
        'j' to BitmapGlyph(2, 2, 16, 38, -2, 2, 11),
        'k' to BitmapGlyph(184, 138, 24, 30, 2, 2, 23),
        'l' to BitmapGlyph(156, 202, 12, 30, 2, 2, 11),
        'm' to BitmapGlyph(94, 234, 32, 22, 2, 10, 31),
        'n' to BitmapGlyph(204, 234, 22, 22, 2, 10, 21),
        'o' to BitmapGlyph(2, 262, 22, 22, 2, 10, 21),
        'p' to BitmapGlyph(210, 138, 24, 30, 2, 10, 23),
        'q' to BitmapGlyph(2, 170, 24, 30, 2, 10, 23),
        'r' to BitmapGlyph(118, 262, 18, 22, 2, 10, 17),
        's' to BitmapGlyph(138, 262, 18, 22, 2, 10, 17),
        't' to BitmapGlyph(170, 202, 20, 28, 0, 4, 17),
        'u' to BitmapGlyph(26, 262, 22, 22, 2, 10, 21),
        'v' to BitmapGlyph(154, 234, 24, 22, 0, 10, 21),
        'w' to BitmapGlyph(58, 234, 34, 22, 0, 10, 31),
        'x' to BitmapGlyph(50, 262, 22, 22, 2, 10, 21),
        'y' to BitmapGlyph(170, 106, 26, 30, 0, 10, 23),
        'z' to BitmapGlyph(96, 262, 20, 22, 2, 10, 19),
        '{' to BitmapGlyph(32, 2, 18, 34, -2, 2, 13),
        '|' to BitmapGlyph(20, 2, 10, 36, 2, 2, 9),
        '}' to BitmapGlyph(52, 2, 18, 34, 0, 2, 15),
        '~' to BitmapGlyph(50, 286, 24, 14, 0, 14, 21)
    )

    fun measureWidthUnits(text: String, letterSpacing: Int = 0): Int {
        var total = 0
        for (i in text.indices) {
            val g = glyphs[text[i]] ?: glyphs[' ']!!
            total += g.xadvance + if (i < text.lastIndex) letterSpacing else 0
        }
        return total.coerceAtLeast(1)
    }

    @Volatile
    private var cachedAtlas: ImageBitmap? = null

    fun loadAtlas(context: android.content.Context): ImageBitmap {
        cachedAtlas?.let { return it }
        synchronized(this) {
            cachedAtlas?.let { return it }
            val opts = BitmapFactory.Options().apply {
                inScaled = false
                inPreferredConfig = android.graphics.Bitmap.Config.ARGB_8888
            }
            val bmp = BitmapFactory.decodeResource(context.resources, R.drawable.font_bold_cheese, opts)
                ?: android.graphics.Bitmap.createBitmap(250, 306, android.graphics.Bitmap.Config.ARGB_8888)
            val img = bmp.asImageBitmap()
            cachedAtlas = img
            return img
        }
    }
}

@Composable
fun rememberBoldCheeseAtlas(): ImageBitmap {
    val context = LocalContext.current
    return remember(context) { BoldCheeseFont.loadAtlas(context) }
}

/**
 * Renders the user's attached golden pixel bitmap font "BoldCheese" with crisp nearest-neighbor
 * filtering and optional espresso pixel drop shadow.
 */
@Composable
fun BoldCheeseText(
    text: String,
    modifier: Modifier = Modifier,
    height: Dp = 28.dp,
    letterSpacing: Int = 0,
    shadowOffsetDp: Dp = 2.dp,
    shadowColor: Color = EspressoDarkOutline,
    tint: Color? = null
) {
    val atlas = rememberBoldCheeseAtlas()
    val density = LocalDensity.current
    val unitWidth = remember(text, letterSpacing) {
        BoldCheeseFont.measureWidthUnits(text, letterSpacing)
    }
    val scale = height.value / BoldCheeseFont.LINE_HEIGHT.toFloat()
    val widthDp = (unitWidth * scale).dp + shadowOffsetDp
    val heightDp = height + shadowOffsetDp
    val shadowPx = with(density) { shadowOffsetDp.toPx() }

    Canvas(
        modifier = modifier
            .width(widthDp)
            .height(heightDp)
    ) {
        val pxScale = (size.height - shadowPx) / BoldCheeseFont.LINE_HEIGHT.toFloat()
        drawBoldCheeseText(
            atlas = atlas,
            text = text,
            startX = 0f,
            startY = 0f,
            scale = pxScale,
            letterSpacing = letterSpacing,
            shadowPx = shadowPx,
            shadowColor = shadowColor,
            tint = tint
        )
    }
}

fun DrawScope.drawBoldCheeseText(
    atlas: ImageBitmap,
    text: String,
    startX: Float,
    startY: Float,
    scale: Float,
    letterSpacing: Int = 0,
    shadowPx: Float = 0f,
    shadowColor: Color = EspressoDarkOutline,
    tint: Color? = null,
    alpha: Float = 1f
) {
    var cursorX = startX
    val shadowFilter = ColorFilter.tint(shadowColor)
    val tintFilter = tint?.let { ColorFilter.tint(it) }

    for (i in text.indices) {
        val g = BoldCheeseFont.glyphs[text[i]] ?: BoldCheeseFont.glyphs[' ']!!
        if (g.width > 0 && g.height > 0) {
            val dx = (cursorX + g.xoffset * scale).roundToInt()
            val dy = (startY + g.yoffset * scale).roundToInt()
            val dw = (g.width * scale).roundToInt().coerceAtLeast(1)
            val dh = (g.height * scale).roundToInt().coerceAtLeast(1)
            val srcOffset = IntOffset(g.x, g.y)
            val srcSize = IntSize(g.width, g.height)
            if (shadowPx > 0.5f) {
                val s = shadowPx.roundToInt()
                drawImage(
                    image = atlas,
                    srcOffset = srcOffset,
                    srcSize = srcSize,
                    dstOffset = IntOffset(dx + s, dy + s),
                    dstSize = IntSize(dw, dh),
                    alpha = alpha * 0.9f,
                    colorFilter = shadowFilter,
                    filterQuality = FilterQuality.None
                )
            }
            drawImage(
                image = atlas,
                srcOffset = srcOffset,
                srcSize = srcSize,
                dstOffset = IntOffset(dx, dy),
                dstSize = IntSize(dw, dh),
                alpha = alpha,
                colorFilter = tintFilter,
                filterQuality = FilterQuality.None
            )
        }
        cursorX += (g.xadvance + letterSpacing) * scale
    }
}
