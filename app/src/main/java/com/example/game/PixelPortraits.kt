package com.example.game

import androidx.compose.ui.graphics.ImageBitmap

enum class PortraitId {
    SILHOUETTE,
    CHEF_SMILE,
    CHEF_YOUNG,
    CHEF_SERVER,
    CHEF_5STAR,
    CHEF_WIZARD,
    SUE_COWORKER,
    SUE_TIME_VILLAIN
}

/**
 * Hand-authored Stardew-Valley-inspired 16x16 character portrait thumbnails with warm
 * hue-shifted shading, crisp dark outlines, and distinct silhouettes for every story arc!
 */
object PixelPortraits {

    private val cache = mutableMapOf<PortraitId, ImageBitmap>()

    fun portrait(id: PortraitId): ImageBitmap = cache.getOrPut(id) { build(id) }

    private fun build(id: PortraitId): ImageBitmap {
        val rowsHead = listOf(
            "....oooooooo....",
            "...ohwwwwwwho...",
            "..oowwwwwwwwoo..",
            "..oqqwwwwwwqqo..",
            "...obbbbbbbbo...",
            "...osssssssso...",
            "..osessssessoo..",
            "..oscsssscssso..",
            "..osssooosssso..",
            "...osssssssso...",
            "..ooaawwaaaooo..",
            ".oaaaabbbbaaaao.",
            ".oaaabwwbbaaao..",
            ".oaaaaaaaaaaao..",
            "..ooooooooooo...",
            "................"
        )
        val rowsSmile = listOf(
            "....oooooooo....",
            "...ohwwwwwwho...",
            "..oowwwwwwwwoo..",
            "..oqqwwwwwwqqo..",
            "...obbbbbbbbo...",
            "...osssssssso...",
            "..osessssessoo..",
            "..oscsoooscsso..",
            "..osshwwwhssso..",
            "...osssosssso...",
            "..ooaawwaaaooo..",
            ".oaaaabbbbaaaao.",
            ".oaaabwwbbaaao..",
            ".oaaaaaaaaaaao..",
            "..ooooooooooo...",
            "................"
        )
        val rowsWizard = listOf(
            ".......oo.......",
            "......oppo......",
            ".....opsspo.....",
            "....opppsppo....",
            "..oopppyypppoo..",
            ".opppyyyyyypppo.",
            "..ooossssssooo..",
            "..osessssessoo..",
            "..oscsssscssso..",
            "...owwwwwwwwo...",
            "..owwqwwwwqwwo..",
            "..owwwqwwqwwwo..",
            "..opppyyyypppo..",
            ".oppppppppppppo.",
            "..oooooooooooo..",
            "................"
        )
        val rowsSue = listOf(
            "....oooooooo....",
            "...orrrrrrrro...",
            "..orrrhhhhrrro..",
            "..orrssssssrro..",
            "..orsesssesrro..",
            "..orscssscsrro..",
            "..orsssoossrro..",
            "...orssssssro...",
            "...oowwwwwwoo...",
            "..oaawwwwwwaao..",
            ".oaaabbbbbbaaao.",
            ".oaaabbbbbbaaao.",
            "..oaaaaaaaaaao..",
            "...oooooooooo...",
            "................",
            "................"
        )
        val rowsSueVillain = listOf(
            "...oy..yy..yo...",
            "...oyyyyyyyyo...",
            "..ooorrrrrrroo..",
            "..opprhhhhrrppo.",
            "..oppssssssppo..",
            "..opseessseppo..",
            "..opscsooscppo..",
            "..opssywwysspo..",
            "...ooppppppoo...",
            "..oppwwwwwwppo..",
            ".opppypppppyppo.",
            ".opppyyyyyypppo.",
            "..oppppppppppo..",
            "...oooooooooo...",
            "................",
            "................"
        )

        return when (id) {
            PortraitId.SILHOUETTE -> bakePixelGrid(
                rowsHead,
                mapOf(
                    'o' to argb(0xFF0A090F), 'h' to argb(0xFF1E1B29), 'w' to argb(0xFF161420),
                    'q' to argb(0xFF12101A), 'b' to argb(0xFF0F0D16), 's' to argb(0xFF12101B),
                    'e' to argb(0xFFFFD84D), 'c' to argb(0xFF12101B), 'a' to argb(0xFF15121F)
                )
            )
            PortraitId.CHEF_SMILE -> bakePixelGrid(
                rowsSmile,
                mapOf(
                    'o' to argb(0xFF2B1810), 'h' to argb(0xFFFFFFFF), 'w' to argb(0xFFFFFAF0),
                    'q' to argb(0xFFD9CFC2), 'b' to argb(0xFFD93E25), 's' to argb(0xFFF2BE92),
                    'e' to argb(0xFF2B1810), 'c' to argb(0xFFE87E72), 'a' to argb(0xFF3D6FA8)
                )
            )
            PortraitId.CHEF_YOUNG -> bakePixelGrid(
                rowsSmile,
                mapOf(
                    'o' to argb(0xFF2B1810), 'h' to argb(0xFF8BE05C), 'w' to argb(0xFF4CA844),
                    'q' to argb(0xFF33782E), 'b' to argb(0xFFFFCA36), 's' to argb(0xFFF5C69C),
                    'e' to argb(0xFF244E82), 'c' to argb(0xFFEB8A7E), 'a' to argb(0xFFD9643A)
                )
            )
            PortraitId.CHEF_SERVER -> bakePixelGrid(
                rowsHead,
                mapOf(
                    'o' to argb(0xFF2B1810), 'h' to argb(0xFF4F3424), 'w' to argb(0xFF6B4630),
                    'q' to argb(0xFF3B2418), 'b' to argb(0xFFD93E25), 's' to argb(0xFFF2BE92),
                    'e' to argb(0xFF2B1810), 'c' to argb(0xFFE88274), 'a' to argb(0xFF262A36)
                )
            )
            PortraitId.CHEF_5STAR -> bakePixelGrid(
                rowsSmile,
                mapOf(
                    'o' to argb(0xFF2E1A0C), 'h' to argb(0xFFFFF6B3), 'w' to argb(0xFFFFFAF0),
                    'q' to argb(0xFFFFD859), 'b' to argb(0xFFB8301E), 's' to argb(0xFFF2BE92),
                    'e' to argb(0xFF244E82), 'c' to argb(0xFFE08C6B), 'a' to argb(0xFFFFB829)
                )
            )
            PortraitId.CHEF_WIZARD -> bakePixelGrid(
                rowsWizard,
                mapOf(
                    'o' to argb(0xFF1A0D26), 'p' to argb(0xFF6B2FA0), 's' to argb(0xFFA96BE3),
                    'y' to argb(0xFFFFD84D), 'e' to argb(0xFF48F0E5), 'c' to argb(0xFFE38B94),
                    'w' to argb(0xFFEDF0F5), 'q' to argb(0xFFBFC6D4)
                )
            )
            PortraitId.SUE_COWORKER -> bakePixelGrid(
                rowsSue,
                mapOf(
                    'o' to argb(0xFF2E1810), 'r' to argb(0xFFBA4E2E), 'h' to argb(0xFFE88154),
                    's' to argb(0xFFF2C29B), 'e' to argb(0xFF2E6B4F), 'c' to argb(0xFFEB8A8A),
                    'w' to argb(0xFFFFFAF0), 'a' to argb(0xFF3E8C68), 'b' to argb(0xFFFFCA36)
                )
            )
            PortraitId.SUE_TIME_VILLAIN -> bakePixelGrid(
                rowsSueVillain,
                mapOf(
                    'o' to argb(0xFF1C0C26), 'y' to argb(0xFFFFD84D), 'r' to argb(0xFF8C244D),
                    'h' to argb(0xFFD94C7E), 'p' to argb(0xFF5D268A), 's' to argb(0xFFF0BE97),
                    'e' to argb(0xFFFF365B), 'c' to argb(0xFFE07D9C), 'w' to argb(0xFF48F0E5)
                )
            )
        }
    }
}
