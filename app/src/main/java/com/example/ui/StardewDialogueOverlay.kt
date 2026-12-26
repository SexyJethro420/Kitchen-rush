package com.example.ui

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.game.DialogueLine
import com.example.game.PixelPortraits
import com.example.game.PortraitId
import com.example.ui.theme.BasilGreen
import com.example.ui.theme.BerryPlum
import com.example.ui.theme.CheddarGold
import com.example.ui.theme.ChiliRed
import com.example.ui.theme.EspressoInk
import com.example.ui.theme.WarmIvory

/**
 * Stardew-Valley-inspired wood-framed parchment dialogue box with crisp pixel portrait thumbnail.
 * Supports:
 * - Opening silhouette-to-smiling-Chef reveal
 * - Progressive per-level story intros
 * - Final Twist ending with the hilarious "LET PESTS EAT IT!" button
 */
@Composable
fun StardewDialogueOverlay(
    lines: List<DialogueLine>,
    finishLabel: String = "BEGIN!",
    isOpeningIntro: Boolean = false,
    isFinalTwist: Boolean = false,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (lines.isEmpty()) return
    var index by remember(lines) { mutableIntStateOf(0) }
    val safeIndex = index.coerceIn(0, lines.lastIndex)
    val line = lines[safeIndex]
    val isLast = safeIndex >= lines.lastIndex
    val isSilhouette = line.portrait == PortraitId.SILHOUETTE
    val isWizardOrVillain = line.portrait == PortraitId.CHEF_WIZARD || line.portrait == PortraitId.SUE_TIME_VILLAIN

    val frameBg = when {
        isSilhouette -> Brush.verticalGradient(listOf(Color(0xFF0E0B14).copy(alpha = 0.90f), Color(0xFF1F1629).copy(alpha = 0.94f)))
        isOpeningIntro -> Brush.verticalGradient(listOf(Color(0xFF2E1E12).copy(alpha = 0.72f), Color(0xFF1B120C).copy(alpha = 0.85f)))
        isFinalTwist -> Brush.verticalGradient(listOf(Color(0xFF230C33).copy(alpha = 0.78f), Color(0xFF14081F).copy(alpha = 0.88f)))
        else -> Brush.verticalGradient(listOf(EspressoInk.copy(alpha = 0.35f), EspressoInk.copy(alpha = 0.65f)))
    }

    val portraitBg = when {
        isSilhouette -> Color(0xFF09070F)
        line.portrait == PortraitId.CHEF_SMILE -> Color(0xFFFFE07D)
        isWizardOrVillain -> Color(0xFF3E1C5E)
        else -> Color(0xFFD9C39E)
    }

    val woodOuter = if (isWizardOrVillain) Color(0xFF3E1B52) else Color(0xFF6B3C1F)
    val woodInner = if (isWizardOrVillain) Color(0xFF9E5BD9) else Color(0xFFA86C3A)
    val parchment = if (isSilhouette) Color(0xFF221C2B) else Color(0xFFFFF4DE)
    val textColor = if (isSilhouette) WarmIvory else EspressoInk

    val fullArtRes = line.fullScreenArtRes
    val fullArtPreview = if (LocalInspectionMode.current && fullArtRes != null) painterResource(fullArtRes) else null

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(if (fullArtRes != null) EspressoInk else Color.Transparent)
            .clickable(enabled = true) {
                if (!isLast) index++ else onFinish()
            },
        contentAlignment = if (isOpeningIntro && fullArtRes == null) Alignment.Center else Alignment.BottomCenter
    ) {
        if (fullArtRes != null) {
            AsyncImage(
                model = fullArtRes,
                contentDescription = "${line.speaker} full screen scene",
                placeholder = fullArtPreview,
                error = fullArtPreview,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Transparent,
                            0.55f to Color.Transparent,
                            1.0f to EspressoInk.copy(alpha = 0.72f)
                        )
                    )
            )
        } else {
            Box(modifier = Modifier.fillMaxSize().background(frameBg))
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 12.dp),
            contentAlignment = if (isOpeningIntro && fullArtRes == null) Alignment.Center else Alignment.BottomCenter
        ) {
        Surface(
            color = woodOuter,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(3.dp, EspressoInk),
            shadowElevation = 14.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 760.dp)
                .testTag("stardew_dialogue_card")
        ) {
            Row(
                modifier = Modifier
                    .padding(7.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(parchment)
                    .border(2.5.dp, woodInner, RoundedCornerShape(13.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Pixel Portrait Thumbnail Box
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(92.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(portraitBg)
                            .border(3.dp, EspressoInk, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(80.dp)) {
                            val bmp = PixelPortraits.portrait(line.portrait)
                            drawImage(
                                image = bmp,
                                dstOffset = IntOffset.Zero,
                                dstSize = IntSize(size.width.toInt(), size.height.toInt()),
                                filterQuality = FilterQuality.None
                            )
                        }
                    }
                    Surface(
                        color = if (isSilhouette) Color(0xFF3E354D) else if (isWizardOrVillain) BerryPlum else ChiliRed,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.5.dp, EspressoInk)
                    ) {
                        Text(
                            text = line.speaker.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = WarmIvory,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }

                // Speech Copy + Controls
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (line.moodTag.isNotBlank()) {
                            Surface(
                                color = if (isSilhouette) Color(0xFF56476E) else CheddarGold,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.5.dp, EspressoInk)
                            ) {
                                Text(
                                    text = line.moodTag,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 10.sp,
                                    color = if (isSilhouette) WarmIvory else EspressoInk,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        Text(
                            text = "${safeIndex + 1}/${lines.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = textColor.copy(alpha = 0.65f)
                        )
                    }

                    Text(
                        text = line.text,
                        style = MaterialTheme.typography.bodyLarge,
                        color = textColor,
                        lineHeight = 20.sp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!isLast && !isFinalTwist) {
                            Surface(
                                color = Color.Transparent,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("dialogue_skip_button")
                                    .clickable(onClick = onFinish)
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "SKIP",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = textColor.copy(alpha = 0.72f)
                                    )
                                }
                            }
                            Spacer(Modifier.width(6.dp))
                        }

                        val isMachineClimax = isFinalTwist && line.moodTag == "BIG BRAIN"
                        val btnText = when {
                            isMachineClimax -> "LET PESTS EAT IT!"
                            !isLast -> "NEXT"
                            else -> finishLabel
                        }
                        Button(
                            onClick = { if (!isLast) index++ else onFinish() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isMachineClimax) ChiliRed else if (isLast) BasilGreen else CheddarGold,
                                contentColor = if (isMachineClimax || isLast) WarmIvory else EspressoInk
                            ),
                            border = BorderStroke(2.dp, EspressoInk),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag(if (isLast) "dialogue_finish_button" else "dialogue_next_button")
                        ) {
                            Text(btnText, style = MaterialTheme.typography.labelLarge)
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                imageVector = if (isMachineClimax) Icons.Default.Whatshot else Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
        }
    }
}
