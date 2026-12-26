package com.example.game

import androidx.compose.ui.graphics.ImageBitmap

/**
 * Hand-authored pixel-art sprites for all 4 Food Towers (3 distinct upgrade levels each = 12 sprites),
 * all 8 Hungry Monster types (with 2-frame animations!), and 3 customizable Chef Hero skins
 * inspired by Stardew Valley's warm hue-shifted 16x16/16x20/24x24 chibi pixel art.
 */
object PixelSpriteCatalog {

    // ==========================
    // HERO SKINS (16x18 chibi)
    // ==========================
    fun heroSprite(skinId: String, frame: Int, facingRight: Boolean): ImageBitmap {
        val key = "${skinId}_${frame}_${facingRight}"
        return heroCache.getOrPut(key) { buildHeroSprite(skinId, frame, facingRight) }
    }

    private val heroCache = mutableMapOf<String, ImageBitmap>()

    private fun buildHeroSprite(skinId: String, frame: Int, facingRight: Boolean): ImageBitmap {
        val f = frame % 2
        val (rows, pal) = when (skinId) {
            // ACT 1: Young man in a sunny picnic outfit
            "act1_picnic" -> (if (f == 0) listOf(
                "....oooooo......",
                "...ohhhhhho.....",
                "..ohhhwwhhho.oo.",
                "...owwwwwwo.oggo",
                "...osssssso.okgo",
                "...osecesoo..oko",
                "...oscsssso..oko",
                "..ooobbbboo.oko.",
                ".oaaabbbbaao.oo.",
                ".oaawawawaao....",
                "..oaawawawao....",
                "..oawawawaao....",
                "...oaaaaaaao....",
                "...oopo.opoo....",
                "...opoo.oopo....",
                "...ooo...ooo...."
            ) else listOf(
                "....oooooo......",
                "...ohhhhhho.....",
                "..ohhhwwhhho....",
                "...owwwwwwo..oo.",
                "...osssssso.oggo",
                "...osecesoo.okgo",
                "...oscsssso..oko",
                "..ooobbbboo..oo.",
                ".oaaabbbbaao....",
                ".oaawawawaao....",
                "..oaawawawao....",
                "..oawawawaao....",
                "...oaaaaaaao....",
                "..oppo...opoo...",
                "..ooo.....ooo...",
                "................"
            )) to mapOf(
                'o' to argb(0xFF2B1810), 'h' to argb(0xFF8C522E), 'w' to argb(0xFFFFF4DC),
                's' to argb(0xFFF5C8A0), 'c' to argb(0xFFEB8A7A), 'e' to argb(0xFF244E82),
                'b' to argb(0xFFD93E25), 'a' to argb(0xFF4CA844), 'p' to argb(0xFF5C4028),
                'g' to argb(0xFFD99E4E), 'k' to argb(0xFF8C5B26)
            )

            // ACT 2: Slightly older, dirty, overworked low-tier kitchen staff
            "act2_dishie" -> (if (f == 0) listOf(
                "....oooooo......",
                "...oddddddo.....",
                "..owwwwwwwwwo...",
                "...ohhhhhho..oo.",
                "...osssssso.oggo",
                "...osegssgo.okgo",
                "...ossuussso.oko",
                "..o..obbbbo.oko.",
                ".oaaaggggaao.oo.",
                ".oaaggggggaao...",
                "..oaagwwggaao...",
                "..oaggssgggao...",
                "...ogggggggo....",
                "...oopo.opoo....",
                "...opoo.oopo....",
                "...ooo...ooo...."
            ) else listOf(
                "....oooooo......",
                "...oddddddo.....",
                "..owwwwwwwwwo...",
                "...ohhhhhho.....",
                "...osssssso..oo.",
                "...osegssgo.oggo",
                "...ossuussso.kgo",
                "..o..obbbbo..oko",
                ".oaaaggggaao.oo.",
                ".oaaggggggaao...",
                "..oaagwwggaao...",
                "..oaggssgggao...",
                "...ogggggggo....",
                "..oppo...opoo...",
                "..ooo.....ooo...",
                "................"
            )) to mapOf(
                'o' to argb(0xFF241A15), 'd' to argb(0xFF4A3D34), 'w' to argb(0xFF9E9489),
                'h' to argb(0xFF523828), 's' to argb(0xFFE8B890), 'g' to argb(0xFF7D746A),
                'u' to argb(0xFF6B503E), 'e' to argb(0xFF2B2420), 'b' to argb(0xFF6B4238),
                'a' to argb(0xFF6E786F), 'p' to argb(0xFF3E352F), 'k' to argb(0xFF5C4B3B)
            )

            // ACT 3: Older Waiter/Server with mustache, black vest & red bow tie
            "act3_server" -> (if (f == 0) listOf(
                "....oooooo......",
                "...ohhhhhho.....",
                "..ohhhdhhhho....",
                "...osssssso.oo..",
                "...osecseso.oggo",
                "...osssssso.kggo",
                "...ossmmssso.oo.",
                "..ooowwwwoo.oko.",
                ".oaaabwwbaao.o..",
                ".oaabbbbaaaao...",
                "..oaawwaaaaao...",
                "..oaawwaaaaao...",
                "...oaaaaaaao....",
                "...oopo.opoo....",
                "...opoo.oopo....",
                "...ooo...ooo...."
            ) else listOf(
                "....oooooo......",
                "...ohhhhhho.....",
                "..ohhhdhhhho....",
                "...osssssso.....",
                "...osecseso..oo.",
                "...osssssso.oggo",
                "...ossmmssso.kgo",
                "..ooowwwwoo..oo.",
                ".oaaabwwbaao....",
                ".oaabbbbaaaao...",
                "..oaawwaaaaao...",
                "..oaawwaaaaao...",
                "...oaaaaaaao....",
                "..oppo...opoo...",
                "..ooo.....ooo...",
                "................"
            )) to mapOf(
                'o' to argb(0xFF1A1921), 'h' to argb(0xFF47332A), 'd' to argb(0xFF70584B),
                's' to argb(0xFFEDBA93), 'c' to argb(0xFFD97E73), 'e' to argb(0xFF22222B),
                'm' to argb(0xFF3E2A20), 'w' to argb(0xFFFFFAF0), 'b' to argb(0xFFD93025),
                'a' to argb(0xFF2E3240), 'p' to argb(0xFF1C1F29), 'g' to argb(0xFFD9E1EB),
                'k' to argb(0xFF8C97A6)
            )

            // ACT 4: Seasoned 5-Star Head Chef with salt-and-pepper beard & tall golden toque
            "act4_head_chef" -> (if (f == 0) listOf(
                "...oohhhhoo.....",
                "..ohwwwwwwho....",
                "..oowwwwwwoo.oo.",
                "..oqwwwwwwqo.ggo",
                "..oyyyyyyyyo.ggo",
                "...osssssso..kko",
                "...osecseso..oko",
                "...ommmmmmo..oo.",
                "..o.obbbbo..oko.",
                ".owwbbwwbbwo.o..",
                ".owwwyyyywwwo...",
                ".owwywwwwywwo...",
                "...owwwwwwwwo...",
                "...oopo.opoo....",
                "...opoo.oopo....",
                "...ooo...ooo...."
            ) else listOf(
                "...oohhhhoo.....",
                "..ohwwwwwwho....",
                "..oowwwwwwoo....",
                "..oqwwwwwwqo.oo.",
                "..oyyyyyyyyo.ggo",
                "...osssssso..ggo",
                "...osecseso..kko",
                "...ommmmmmo..oo.",
                "..o.obbbbo......",
                ".owwbbwwbbwo....",
                ".owwwyyyywwwo...",
                ".owwywwwwywwo...",
                "...owwwwwwwwo...",
                "..oppo...opoo...",
                "..ooo.....ooo...",
                "................"
            )) to mapOf(
                'o' to argb(0xFF2B1A10), 'h' to argb(0xFFFFFFFF), 'w' to argb(0xFFFFFAF0),
                'q' to argb(0xFFD9CFC2), 'y' to argb(0xFFFFD84D), 's' to argb(0xFFEBBA90),
                'c' to argb(0xFFD98473), 'e' to argb(0xFF244E82), 'm' to argb(0xFF8A8E96),
                'b' to argb(0xFFB82B20), 'p' to argb(0xFF3A3532), 'g' to argb(0xFFE0E8F2),
                'k' to argb(0xFF7D8A99)
            )

            // ACT 5: Aged "Wizard of the Dark Culinary Arts" with long white beard & pointed rune hat
            "act5_dark_wizard" -> (if (f == 0) listOf(
                "......oo........",
                ".....oppo...ogg.",
                "....opggpo..oyo.",
                "...opppppo..oko.",
                ".ooppyypppoo.ko.",
                ".opppyyppppo.ko.",
                "...osssssso..ko.",
                "...osecseso..ko.",
                "...owwwwwwo..ko.",
                "..oowwwwwwwo.ko.",
                ".opppwwwwpppo...",
                ".opppypppyppo...",
                "..oppppppppo....",
                "...oopo.opoo....",
                "...opoo.oopo....",
                "...ooo...ooo...."
            ) else listOf(
                "......oo........",
                ".....oppo.......",
                "....opggpo..ogg.",
                "...opppppo..oyo.",
                ".ooppyypppoo.ko.",
                ".opppyyppppo.ko.",
                "...osssssso..ko.",
                "...osecseso..ko.",
                "...owwwwwwo..ko.",
                "..oowwwwwwwo.o..",
                ".opppwwwwpppo...",
                ".opppypppyppo...",
                "..oppppppppo....",
                "..oppo...opoo...",
                "..ooo.....ooo...",
                "................"
            )) to mapOf(
                'o' to argb(0xFF1A0D26), 'p' to argb(0xFF6B2FA0), 'g' to argb(0xFF48F0E5),
                'y' to argb(0xFFFFD84D), 's' to argb(0xFFE8BC96), 'c' to argb(0xFFD98494),
                'e' to argb(0xFF48F0E5), 'w' to argb(0xFFEDF0F5), 'k' to argb(0xFF6B3E26)
            )

            // POST-GAME 1: "Sous Chef Sue" — BLONDE FEMALE character!
            "post_sue_sous" -> (if (f == 0) listOf(
                "....oooooo......",
                "..ooyyyyyyoo....",
                ".oyyhyyyyhyyo...",
                ".oyyhsssshyyo...",
                "oyyosecssesoyo..",
                "oyyoscssscso.og.",
                ".oyyossosso.oggo",
                "..o.oobbboo..oko",
                ".oaabbwwbbaao.o.",
                ".oaaawwwwaaao...",
                "..oaawwwwaaao...",
                "..oaawwwwaaao...",
                "...oabbbbao.....",
                "...oopo.opoo....",
                "...opoo.oopo....",
                "...ooo...ooo...."
            ) else listOf(
                "....oooooo......",
                "..ooyyyyyyoo....",
                ".oyyhyyyyhyyo...",
                ".oyyhsssshyyo...",
                "oyyosecssesoyo..",
                "oyyoscssscso....",
                ".oyyossosso..og.",
                "..o.oobbboo.oggo",
                ".oaabbwwbbaao.ko",
                ".oaaawwwwaaao...",
                "..oaawwwwaaao...",
                "..oaawwwwaaao...",
                "...oabbbbao.....",
                "..oppo...opoo...",
                "..ooo.....ooo...",
                "................"
            )) to mapOf(
                'o' to argb(0xFF332010), 'y' to argb(0xFFFFD84D), 'h' to argb(0xFFFFF49E),
                's' to argb(0xFFF5C8A2), 'c' to argb(0xFFF28D9C), 'e' to argb(0xFF2E6B4F),
                'b' to argb(0xFF3E8C68), 'w' to argb(0xFFFFFAF0), 'a' to argb(0xFF4CA87A),
                'p' to argb(0xFF523522), 'g' to argb(0xFFFFE566), 'k' to argb(0xFFB87414)
            )

            // POST-GAME 2: "Evil Lord of the Pests" — BLONDE FEMALE villain in dark crown & cape!
            "post_sue_evil" -> (if (f == 0) listOf(
                "..og..gg..go....",
                "..oggggggggo....",
                "..ooyyyyyyoo.or.",
                ".oyyhyyyyhyyoro.",
                "oyyhsssssshyoko.",
                "oyyosecssesooko.",
                "oyyoscssscs.oko.",
                ".oyyobbbboo.oko.",
                ".oppprbbbrppoo..",
                "opppprrrrpppp...",
                "oppppyggpyppp...",
                "oppprrrrrrppp...",
                "..oppppppppo....",
                "...oopo.opoo....",
                "...opoo.oopo....",
                "...ooo...ooo...."
            ) else listOf(
                "..og..gg..go....",
                "..oggggggggo....",
                "..ooyyyyyyoo....",
                ".oyyhyyyyhyy.or.",
                "oyyhsssssshyoro.",
                "oyyosecssesooko.",
                "oyyoscssscs.oko.",
                ".oyyobbbboo.oko.",
                ".oppprbbbrppoo..",
                "opppprrrrpppp...",
                "oppppyggpyppp...",
                "oppprrrrrrppp...",
                "..oppppppppo....",
                "..oppo...opoo...",
                "..ooo.....ooo...",
                "................"
            )) to mapOf(
                'o' to argb(0xFF1A0A24), 'g' to argb(0xFFFFD84D), 'y' to argb(0xFFFFD95C),
                'h' to argb(0xFFFFF4A3), 's' to argb(0xFFF2C29E), 'c' to argb(0xFFE07D9C),
                'e' to argb(0xFFFF2E55), 'b' to argb(0xFF9C1E4D), 'p' to argb(0xFF421C66),
                'r' to argb(0xFFB8255F), 'k' to argb(0xFF48F0E5)
            )

            // POST-GAME 3: "Rat Sue" — grumpy royal blonde-furred rat in tilted chef toque & plum cape!
            "rat_sue" -> (if (f == 0) listOf(
                "..oo.ohhhho.oo..",
                ".opooowwwwooopo.",
                ".opsooggggoospo.",
                "..ooyyyyyyyyoo..",
                "..oyyessseeyyo..",
                "..oyysspsssyyo..",
                "..o.oobbboo..og.",
                ".opppbbwwbbppgo.",
                ".oppppwwwwpppyo.",
                "..opppwwwwpppo..",
                ".oopppwwwwpppo..",
                "op.ooppppppoo...",
                "o...oopo.opoo...",
                "....opoo.oopo...",
                "....ooo...ooo...",
                "................"
            ) else listOf(
                "..oo.ohhhho.oo..",
                ".opooowwwwooopo.",
                ".opsooggggoospo.",
                "..ooyyyyyyyyoo..",
                "..oyyessseeyyo..",
                "..oyysspsssyyo..",
                "..o.oobbboo.....",
                ".opppbbwwbbp.og.",
                ".oppppwwwwpppgo.",
                "..opppwwwwpppyo.",
                ".oopppwwwwpppo..",
                "op.ooppppppoo...",
                "o..oppo...opoo..",
                "...ooo.....ooo..",
                "................",
                "................"
            )) to mapOf(
                'o' to argb(0xFF24132B), 'p' to argb(0xFF5A2575), 's' to argb(0xFFF2B3BD),
                'h' to argb(0xFFFFFFFF), 'w' to argb(0xFFFFFAF0), 'g' to argb(0xFFFFD84D),
                'y' to argb(0xFFE8C87A), 'e' to argb(0xFF331126), 'b' to argb(0xFF9C1E4D)
            )

            // POST-GAME 4: "Rat Wizard King" — crowned white-bearded rat monarch in dark arcane chef robes!
            "rat_wizard_king" -> (if (f == 0) listOf(
                ".....oo..oo.....",
                "....opggggpo.oc.",
                "..oopppggpppooyo",
                ".oppggppppggo.ko",
                "..oo.oqqqqo..ko.",
                ".oqqoqeeeeqoq.ko",
                ".oqqoqpsspqoq.ko",
                "...oowwwwwwo..ko",
                "..oowwwwwwwo.ko.",
                ".opppwwwwpppo...",
                ".opppyccpyppo...",
                ".oopppppppppo...",
                "op.oopppppoo....",
                "o...oopo.opoo...",
                "....opoo.oopo...",
                "....ooo...ooo..."
            ) else listOf(
                ".....oo..oo.....",
                "....opggggpo....",
                "..oopppggpppo.oc",
                ".oppggppppggooyo",
                "..oo.oqqqqo..ko.",
                ".oqqoqeeeeqoq.ko",
                ".oqqoqpsspqoq.ko",
                "...oowwwwwwo..ko",
                "..oowwwwwwwo..o.",
                ".opppwwwwpppo...",
                ".opppyccpyppo...",
                ".oopppppppppo...",
                "op.oopppppoo....",
                "o..oppo...opoo..",
                "...ooo.....ooo..",
                "................"
            )) to mapOf(
                'o' to argb(0xFF1A0D26), 'p' to argb(0xFF5D2A8A), 'g' to argb(0xFFFFD84D),
                'c' to argb(0xFF48F0E5), 'y' to argb(0xFFFFE566), 'k' to argb(0xFF6B3E26),
                'q' to argb(0xFF999CA6), 'e' to argb(0xFF48F0E5), 's' to argb(0xFFF2A7B5),
                'w' to argb(0xFFF2F5FA)
            )

            // BONUS: "Jethro 1" — dark man-bun, tanned skin, red eyes, black tee, blue jeans, black half-apron, glass bong & beer pint
            "jethro_1" -> (if (f == 0) listOf(
                ".....ooo........",
                "....ohhhho..w...",
                "...ohhhhhho..w..",
                "...osssssso.ogo.",
                "...oserreso.ogo.",
                "...osshssso.oyo.",
                "oo.oobbbboo.oyo.",
                "owwobbbbbbbo.oo.",
                "oyoobbbbbbbo....",
                ".oobaaaaaaboo...",
                ".oobaaaaaaboo...",
                "..oaaaaaaaao....",
                "...oopp.ppoo....",
                "...opp...ppo....",
                "...ooo...ooo....",
                "................"
            ) else listOf(
                ".....ooo........",
                "....ohhhho...w..",
                "...ohhhhhho.w...",
                "...osssssso.ogo.",
                "...oserreso.ogo.",
                "...osshssso.oyo.",
                "oo.oobbbboo.oyo.",
                "owwobbbbbbbo.oo.",
                "oyoobbbbbbbo....",
                ".oobaaaaaaboo...",
                ".oobaaaaaaboo...",
                "..oaaaaaaaao....",
                "..opp...ppoo....",
                "..ooo...ooo.....",
                "................",
                "................"
            )) to mapOf(
                'o' to argb(0xFF1A1412), 'h' to argb(0xFF3E261A), 's' to argb(0xFFD69A6E),
                'e' to argb(0xFFE03838), 'r' to argb(0xFFFFD8D8), 'b' to argb(0xFF212226),
                'a' to argb(0xFF141518), 'p' to argb(0xFF2E5485), 'g' to argb(0xFF8BE8A2),
                'y' to argb(0xFFF5B82E), 'w' to argb(0xFFEFF7F2)
            )

            // BONUS: "Jethro2" — lanky blonde man-bun, shirtless 6-pack, red eyes, dual smoking joints
            "jethro_2" -> (if (f == 0) listOf(
                ".....ooo........",
                "....oyyyyo......",
                "...oyyyyyyo.....",
                "...osssssso.....",
                "...oserreso.....",
                "...osssssso.....",
                "w...osssso...w..",
                ".w.osdtssdo.w...",
                ".foossdsssdoof..",
                "...osdtssdo.....",
                "...osssssso.....",
                "...ooppppoo.....",
                "...opp..ppo.....",
                "...opp..ppo.....",
                "...ooo..ooo.....",
                "................"
            ) else listOf(
                ".....ooo........",
                "....oyyyyo......",
                "...oyyyyyyo.....",
                "...osssssso.....",
                "...oserreso.....",
                "...osssssso.....",
                ".w..osssso..w...",
                "w..osdtssdo..w..",
                ".foossdsssdoof..",
                "...osdtssdo.....",
                "...osssssso.....",
                "...ooppppoo.....",
                "..opp...ppoo....",
                "..ooo...ooo.....",
                "................",
                "................"
            )) to mapOf(
                'o' to argb(0xFF1B1624), 'y' to argb(0xFFE8C868), 's' to argb(0xFFEDC2A1),
                'd' to argb(0xFFC99370), 't' to argb(0xFFD9A782), 'e' to argb(0xFFE83A3A),
                'r' to argb(0xFFFFD8D8), 'p' to argb(0xFF393D47), 'w' to argb(0xFFEEE8F7),
                'f' to argb(0xFFFF7A26)
            )

            "golden_baker" -> (if (f == 0) defaultHeroFrame0 else defaultHeroFrame1) to mapOf(
                'o' to argb(0xFF3A220B), 'w' to argb(0xFFFFD859), 'q' to argb(0xFFD99616),
                'h' to argb(0xFFFFF6B3), 's' to argb(0xFFF2BE8F), 'c' to argb(0xFFE08C6B),
                'e' to argb(0xFF2C1810), 'a' to argb(0xFFFFB21A), 'b' to argb(0xFF9C301E),
                'p' to argb(0xFF6B3E1B), 'g' to argb(0xFFFFE566), 'k' to argb(0xFFB5720C)
            )
            "shadow_ramen" -> (if (f == 0) defaultHeroFrame0 else defaultHeroFrame1) to mapOf(
                'o' to argb(0xFF1F1129), 'w' to argb(0xFF6F359E), 'q' to argb(0xFF4C2170),
                'h' to argb(0xFFA06CD4), 's' to argb(0xFFF0BE97), 'c' to argb(0xFFE38B94),
                'e' to argb(0xFF2EF0DA), 'a' to argb(0xFF3B2452), 'b' to argb(0xFF2FD4C4),
                'p' to argb(0xFF22152E), 'g' to argb(0xFF7CF7E8), 'k' to argb(0xFF228C8C)
            )
            else -> (if (f == 0) defaultHeroFrame0 else defaultHeroFrame1) to mapOf(
                'o' to argb(0xFF2B1810), 'w' to argb(0xFFFFFAF0), 'q' to argb(0xFFD8D0C5),
                'h' to argb(0xFFFFFFFF), 's' to argb(0xFFF2BE92), 'c' to argb(0xFFE88274),
                'e' to argb(0xFF244E82), 'a' to argb(0xFF3D6FA8), 'b' to argb(0xFFD93E25),
                'p' to argb(0xFF523222), 'g' to argb(0xFFFFCA36), 'k' to argb(0xFFB87414)
            )
        }
        return bakePixelGrid(rows, pal, flipX = !facingRight)
    }

    private val defaultHeroFrame0 = listOf(
        "....ohhhho......",
        "...ohwwwwho..oo.",
        "..oqwwwwwwq.oggo",
        "...oqqwwqqo.okgo",
        "...obbbbbbo..oko",
        "...oosssoo...oko",
        "...osecesoo..oko",
        "...oscsssso.oko.",
        "..o.obbbbo..oko.",
        "..oaabbbbao.oo..",
        ".ooaaawwaaaoo...",
        ".o.aaawwaaao....",
        "...oaaaaaaao....",
        "...oopo.opoo....",
        "...opoo.oopo....",
        "...ooo...ooo...."
    )

    private val defaultHeroFrame1 = listOf(
        "....ohhhho......",
        "...ohwwwwho.....",
        "..oqwwwwwwq..oo.",
        "...oqqwwqqo.oggo",
        "...obbbbbbo.okgo",
        "...oosssoo...oko",
        "...osecesoo..oko",
        "...oscsssso.oko.",
        "..o.obbbbo..oo..",
        "..oaabbbbao.....",
        ".ooaaawwaaao....",
        ".o.aaawwaaao....",
        "...oaaaaaaao....",
        "..oppo...opoo...",
        "..ooo.....ooo...",
        "................"
    )

    // ==========================
    // FOOD TOWERS (4 x 3 levels = 12 distinct pixel sprites!)
    // ==========================
    private val towerCache = mutableMapOf<String, ImageBitmap>()

    fun towerSprite(type: TowerType, level: Int, branch: Level4Branch? = null): ImageBitmap =
        when (type) {
            TowerType.CHILI, TowerType.PIZZA, TowerType.ICE_CREAM -> baseTowerSprite(type, level, branch)
            else -> PixelMoreSprites.newTowerSprite(type, level, branch)
        }

    fun baseTowerSprite(type: TowerType, level: Int, branch: Level4Branch? = null): ImageBitmap {
        val key = "${type.name}_${level}_${branch?.name}"
        return towerCache.getOrPut(key) { buildTowerSprite(type, level) }
    }

    private fun buildTowerSprite(type: TowerType, level: Int): ImageBitmap = when (type) {
        TowerType.CHILI -> buildChiliTower(level)
        TowerType.PIZZA -> buildPizzaTower(level)
        TowerType.ICE_CREAM -> buildGelatoTower(level)
        else -> buildGarlicTower(level)
    }

    private fun buildChiliTower(level: Int): ImageBitmap {
        val pal = mapOf(
            'o' to argb(0xFF36130E),
            'r' to argb(0xFFE0321E), // bright chili red
            'd' to argb(0xFF9C1E14), // cool deep crimson shade
            'h' to argb(0xFFFF7A42), // glossy orange highlight
            'g' to argb(0xFF4BA83E), // pepper stem
            'l' to argb(0xFF8BE05C), // leaf highlight
            'w' to argb(0xFFA86A3B), // wood mount
            't' to argb(0xFF6B3D1F), // dark wood
            'y' to argb(0xFFFFCA36), // gold crown/trim
            'f' to argb(0xFFFFEE75), // flame core
            's' to argb(0xFF7D7B87)  // stone base
        )
        val rows = when (level) {
            1 -> listOf(
                "......glg.......",
                "......ogg.......",
                ".....ohrro......",
                "....ohrrrro.....",
                "....orrrrdo.....",
                "....ordrrdo.....",
                ".....orddo......",
                "...ooowwwooo....",
                "..owwwwwwwwwo...",
                "..owtwwwwwtwo...",
                "..ootttttttto...",
                "...oosssssoo....",
                "..ossshhhssso...",
                "..ossdddddsso...",
                "...ooooooooo...."
            )
            2 -> listOf(
                "...glg...glg....",
                "...ogg...ogg....",
                "..ohrro.ohrro...",
                "..orrrroorrrro..",
                "..ordddoordddo..",
                "...orrd.orrd....",
                "..oooyyyyyyooo..",
                ".owwwoyyyyowwwo.",
                ".owtwwyyyywwtwo.",
                ".oottwwyywwttoo.",
                "..oosshhhhsssoo.",
                ".osssddddddssso.",
                ".osddddddddddso.",
                "..oooooooooooo.."
            )
            else -> listOf(
                "..yf..glg..fy...",
                ".yffy.ogg.yffy..",
                ".ohffhrrrhffho..",
                ".orrrryyyrrrro..",
                ".ordrryfyrdddo..",
                "ooyyyyyyyyyyyoo.",
                "oyfyrryyyrrrfyo.",
                "owyyrrrfrryyywo.",
                ".owwyyyyyyywwwo.",
                ".oottwwyywwttoo.",
                "oosshhhhhhhhssso",
                "osssdyyyyyydssso",
                "osdddyyyyyydddso",
                ".oooooooooooooo."
            )
        }
        return bakePixelGrid(rows, pal)
    }

    private fun buildPizzaTower(level: Int): ImageBitmap {
        val pal = mapOf(
            'o' to argb(0xFF331810),
            'b' to argb(0xFFBA5334), // warm oven brick
            'd' to argb(0xFF82301E), // dark brick shade
            's' to argb(0xFFC4B3A0), // mortar/stone
            'c' to argb(0xFFFFC936), // melted cheese
            'h' to argb(0xFFFFF09E), // cheese highlight
            'p' to argb(0xFFD63222), // pepperoni
            'g' to argb(0xFF4CA844), // basil leaf
            'f' to argb(0xFFFF8824), // oven fire
            'y' to argb(0xFFFFEC6B), // fire core
            'w' to argb(0xFF9C6034)  // wood peel
        )
        val rows = when (level) {
            1 -> listOf(
                "....oocccco.....",
                "...ochhppchco...",
                "..occhccppccco..",
                "..ocpccgcccoco..",
                "...oocccccooo...",
                "..oooowwwwoooo..",
                ".osssbbbbbbssso.",
                ".osbbdbbbdbbso..",
                ".osbbbbbbbbbsso.",
                ".odddbbdbbbdddo.",
                "..odssddddssdo..",
                "...oooooooooo..."
            )
            2 -> listOf(
                "...ooccccccoo...",
                "..ochpccgppcco..",
                ".ocppcccccchcco.",
                ".occgccppccppco.",
                "..oooccccccooo..",
                ".ooossssssssooo.",
                "obbbbbbbbbbbbbo.",
                "obddbbbbbbdbddo.",
                "obbbboooooobbbo.",
                "obddooffffooddo.",
                "odddoofyfyooodo.",
                "oddddooffoodddo.",
                ".ooooooooooooo.."
            )
            else -> listOf(
                "......oocoo.....",
                ".....osfyfso....",
                "...oocchhhccoo..",
                "..ocppccpccppco.",
                ".occhgccpcgchcco",
                ".occppcccpcppcco",
                "oossssssssssssoo",
                "obbbcccccccccboo",
                "obdbboooooooobdo",
                "obdboofffffoobdo",
                "obdbofyyyyyfobdo",
                "odddoofffffooodo",
                "oddddoofffoodddo",
                ".oooooooooooooo."
            )
        }
        return bakePixelGrid(rows, pal)
    }

    private fun buildGelatoTower(level: Int): ImageBitmap {
        val pal = mapOf(
            'o' to argb(0xFF173842), // cool deep teal outline
            'm' to argb(0xFF47DBCC), // mint scoop
            'l' to argb(0xFFA8FFF5), // icy highlight
            'd' to argb(0xFF1F9BA3), // cool aqua shade
            'p' to argb(0xFFAB59D4), // berry scoop
            'q' to argb(0xFF6B2C94), // deep berry shade
            'r' to argb(0xFFE83A4E), // cherry crown
            'w' to argb(0xFFE3A666), // waffle cone
            't' to argb(0xFFB0723A), // waffle shadow
            'c' to argb(0xFFFFFAF0), // whipped cream
            'i' to argb(0xFFD6F9FF)  // ice crystal
        )
        val rows = when (level) {
            1 -> listOf(
                ".....oooloo.....",
                "....ollllllo....",
                "...olmmmmmmlo...",
                "...ommmmmddmo...",
                "...oddddddddo...",
                "...owwwwwwwwo...",
                "...owtwwwwtwo...",
                "....owwttwwo....",
                "....owtwwtwo....",
                ".....owttwo.....",
                ".....oowwoo.....",
                "......oooo......"
            )
            2 -> listOf(
                "...i...ooo..i...",
                "..ii.opppppoii..",
                "....opppqqppo...",
                "...ooolmmmmllo..",
                "..olmmmmmmmddmo.",
                "..oddddddddddoo.",
                "...owwwwwwwwo...",
                "...owtwwtwtwo...",
                "..i.owwttwwo.i..",
                "....owtwwtwo....",
                "...oossssssoo...",
                "...oooooooooo..."
            )
            else -> listOf(
                "...i...oroo..i..",
                "..iii.orrrroiii.",
                "....oocccccoo...",
                "...occccllccco..",
                "..opppppppqqppo.",
                ".ollmmmmmmmmddmo",
                ".ommdddddddddmmo",
                "iooiwwwwwwwwiooi",
                "..oowtwwwwtwoo..",
                "...owwtttwtwo...",
                "..oosssssssssoo.",
                ".osssddddddssso.",
                ".oooooooooooooo."
            )
        }
        return bakePixelGrid(rows, pal)
    }

    private fun buildGarlicTower(level: Int): ImageBitmap {
        val pal = mapOf(
            'o' to argb(0xFF3A281A),
            'w' to argb(0xFFFFF4D9), // warm garlic ivory
            'h' to argb(0xFFFFFFFF), // highlight
            'd' to argb(0xFFD9C096), // shaded clove
            'g' to argb(0xFF4CA844), // fresh herb crest
            'l' to argb(0xFF93E86B), // bright herb
            'y' to argb(0xFFFFC936), // golden butter aura
            'b' to argb(0xFFBD8244), // crust/toast wood
            't' to argb(0xFF875325), // dark crust
            's' to argb(0xFFB5A693)  // bastion stone
        )
        val rows = when (level) {
            1 -> listOf(
                "......lgl.......",
                ".....ooooo......",
                "....ohwwwho.....",
                "...ohwwwwwdo....",
                "...owwdwwddo....",
                "...odddwdddo....",
                "..ooobbbbbooo...",
                ".obbbhbbbhbbbo..",
                ".obttbbbbbttbo..",
                ".obbbbbbbbbbbo..",
                "..ottttttttto...",
                "...ooooooooo...."
            )
            2 -> listOf(
                "...glg...glg....",
                "...oo.ooo.oo....",
                "..oohwwhwwhoo...",
                ".ohwwwwwwwwwdo..",
                ".owwdwyyywddwo..",
                ".odddwyyywdduo..".replace('u', 'd'),
                "ooyyyyyyyyyyyoo.",
                "obbbhbbbbbhbbbo.",
                "obttbbbbbbbttbo.",
                "obbbbyyyyybbbbo.",
                "odtttttttttttdo.",
                ".oossssssssssoo.",
                "..oooooooooooo.."
            )
            else -> listOf(
                "..y..glglg..y...",
                ".yyy.ohhhho.yyy.",
                "ooyohwwwwwwhoyo.",
                "owwwwwyyyywwwwwo",
                "owwdwyyhhyywddwo",
                "odddwyyyyyywdddo",
                "ooyyyyyyyyyyyyoo",
                "ossshyyyyyyhssso",
                "osbbhyyyyyyhbbso",
                "obttyyyggyyyytbo",
                "obttbbyyyybbttbo",
                "odttttttttttttdo",
                ".oooooooooooooo."
            )
        }
        return bakePixelGrid(rows, pal)
    }

    // ==========================
    // HUNGRY MONSTERS (8 types x 2 frames!)
    // ==========================
    private val enemyCache = mutableMapOf<String, ImageBitmap>()

    fun enemySprite(type: EnemyType, frame: Int): ImageBitmap {
        PixelMoreSprites.themedEnemySprite(type, frame)?.let { return it }
        val key = "${type.name}_${frame % 2}"
        return enemyCache.getOrPut(key) { buildEnemySprite(type, frame % 2) }
    }

    private fun buildEnemySprite(type: EnemyType, frame: Int): ImageBitmap = when (type) {
        EnemyType.JELLY_NIBBLER -> {
            val pal = mapOf(
                'o' to argb(0xFF1A4726),
                'm' to argb(0xFF4CD66E),
                'd' to argb(0xFF2FA14E),
                'h' to argb(0xFFA8FFB5),
                'w' to argb(0xFFFFFFFF),
                'e' to argb(0xFF152E1A)
            )
            val rows = if (frame == 0) listOf(
                ".....oooooo.....",
                "...oomhhhhmoo...",
                "..omhwmmmmmmmo..",
                "..ommmmmmmmmmo..",
                ".ommemmmmmmemmo.",
                ".ommemmmmmmemmo.",
                ".ommmmmeemmmmmo.",
                "odmmmmmmmmmmmmdo",
                "odddmmmmmmmmdddo",
                ".oddddddddddddo.",
                "..oooooooooooo.."
            ) else listOf(
                "................",
                "...oooooooooo...",
                "..omhhhhhhhmmo..",
                ".omhwmmmmmmmmmo.",
                ".ommemmmmmmemmo.",
                ".ommemmmmmmemmo.",
                "ommmmmmeemmmmmmo",
                "odmmmmmmmmmmmmdo",
                "oddddddddddddddo",
                ".oooooooooooooo."
            )
            bakePixelGrid(rows, pal)
        }
        EnemyType.SUGAR_SPRINTER -> {
            val pal = mapOf(
                'o' to argb(0xFF4A1836),
                'p' to argb(0xFFFF6EB4),
                'h' to argb(0xFFFFC2E2),
                'd' to argb(0xFFCC3B81),
                's' to argb(0xFFFFE566),
                'c' to argb(0xFF48E5E2),
                'w' to argb(0xFFC98A52),
                'e' to argb(0xFF331126)
            )
            val rows = if (frame == 0) listOf(
                "......ooyo......",
                "....oohhhhoo....",
                "...ophhspphpo...",
                "..oppppcpcpppo..",
                "..oddddddddddo..",
                "...owewwwewwo...",
                "...oowwwwwwoo...",
                "...oowwwwwwoo...",
                "....od....do....",
                "....oo....oo...."
            ) else listOf(
                "......ooyo......",
                "....oohhhhoo....",
                "...ophhppchpo...",
                "..opsppppppppo..",
                "..oddddddddddo..",
                "...owewwwewwo...",
                "...oowwwwwwoo...",
                "...oowwwwwwoo...",
                "..oo........oo..",
                "................"
            )
            bakePixelGrid(rows, pal)
        }
        EnemyType.CROISSANT_FLYER -> {
            val pal = mapOf(
                'o' to argb(0xFF472510),
                'g' to argb(0xFFE8A343),
                'h' to argb(0xFFFFD885),
                'd' to argb(0xFFAD6824),
                'w' to argb(0xFFFFF8E5),
                'e' to argb(0xFF2B150A)
            )
            val rows = if (frame == 0) listOf(
                "oo............oo",
                "owwo..oooo..owwo",
                ".owwoghgggogwwo.",
                "..oghhghhggdgo..",
                "..oggeghhgeggo..",
                "..odggddddggdo..",
                "...ooddddddoo...",
                ".....oooooo....."
            ) else listOf(
                "......oooo......",
                "....oghgggdo....",
                "..oghhghhggdgo..",
                ".ooggeghhgeggoo.",
                "owwodggdddggowwo",
                "owwo.oddddd.owwo",
                ".oo...oooo...oo.",
                "................"
            )
            bakePixelGrid(rows, pal)
        }
        EnemyType.BURRITO_BRUTE -> {
            val pal = mapOf(
                'o' to argb(0xFF3A2315),
                't' to argb(0xFFE3B982),
                'd' to argb(0xFFBA8650),
                'h' to argb(0xFFF7DEC0),
                'g' to argb(0xFF4EA63E),
                'r' to argb(0xFFD93E25),
                'm' to argb(0xFF6B3E26),
                'e' to argb(0xFF24130A)
            )
            val rows = listOf(
                "....gg.gg.gg....",
                "...oooooooooo...",
                "..ohthhhhhhtho..",
                ".ohtttmmtttttho.",
                ".ottettttetttho.",
                ".otttmmmmtttddo.",
                "ooorrrrrrrrrrooo",
                "ohtttttttttttddo",
                "otttttttttttdddo",
                "oddddddddddddddo",
                "..oddo....oddo..",
                "..oooo....oooo.."
            )
            bakePixelGrid(rows, pal)
        }
        EnemyType.IRON_POT_KNIGHT -> {
            val pal = mapOf(
                'o' to argb(0xFF1D222B),
                's' to argb(0xFF6D7B8F),
                'h' to argb(0xFFA7B7CC),
                'd' to argb(0xFF444E5C),
                'r' to argb(0xFFFF4A2B),
                'y' to argb(0xFFFFD659)
            )
            val rows = listOf(
                "......ohho......",
                "...ooohhhhooo...",
                "..ossshhhhssso..",
                "..oddddddddddo..",
                "oosshhhhhhhhhsso",
                "odsssoooooossddo",
                "odssorssssrossdo",
                "odssshsssshsdddo",
                "odssdddddddsdddo",
                ".oddddyyyyddddo.",
                "..oddo....oddo..",
                "..oooo....oooo.."
            )
            bakePixelGrid(rows, pal)
        }
        EnemyType.BOSS_GLUTTON -> {
            val pal = mapOf(
                'o' to argb(0xFF2B1033),
                'p' to argb(0xFF8C39B8), // berry jelly body
                'd' to argb(0xFF541C73),
                'h' to argb(0xFFC978F0),
                'y' to argb(0xFFFFCA36), // golden crown & cheddar fists
                'f' to argb(0xFFFF7A26),
                'w' to argb(0xFFFFFAF0),
                'e' to argb(0xFF1E0A26)
            )
            val rows = listOf(
                ".....oy..yo..yo.....",
                ".....oyyyyyyyyo.....",
                "....oohhhhhhhhoo....",
                "..oohpppppphppphoo..",
                ".ohppppppppppppppdo.",
                ".opppweeppweeppdddo.",
                ".opppweppwwepppdddo.",
                "oopppppppppppppdddoo",
                "oyyopppooooooodpoyyo",
                "oyfyppowwwwwwooppffo",
                "oyyypppooooooopppyyo",
                ".odppppppppppppdddo.",
                ".oddddpppppppdddddo.",
                "..odddddddddddddd...",
                "...ooo..ooo..ooo...."
            )
            bakePixelGrid(rows, pal)
        }
        EnemyType.BOSS_DEEPFRYER -> {
            val pal = mapOf(
                'o' to argb(0xFF36140E),
                'r' to argb(0xFFD94126),
                'd' to argb(0xFF8A2216),
                'h' to argb(0xFFFF884D),
                'y' to argb(0xFFFFD84D), // golden oil crown
                's' to argb(0xFF9EA6B3), // riveted chrome
                'k' to argb(0xFF474E59),
                'e' to argb(0xFFFFF499)  // glowing eyes
            )
            val rows = listOf(
                "...oy..oyyyyo..yo...",
                "...oyyoyyyyyyoyyo...",
                "..oossssssssssssoo..",
                ".osshhhhhhhhhhhhhsso",
                ".osrrddddddddddrrsso",
                ".osrreerrrrrreerrsdo",
                "oosrrhhrrrrrrhhrrsdo",
                "oyyrrooooooooooorryo",
                "okkrroyyffyyffoorkko",
                "oskrrooooooooooorkso",
                ".odrrddddddddddrrdo.",
                ".oddddssssssssddddo.",
                "..odddkdkkdkkddddo..",
                "...ooo..oooo..ooo..."
            )
            bakePixelGrid(rows, pal)
        }
        else -> {
            val pal = mapOf(
                'o' to argb(0xFF3D1429),
                'p' to argb(0xFFFF59A6), // pink frosting glaze
                'h' to argb(0xFFFFA8D2),
                'd' to argb(0xFFCC2B76),
                'b' to argb(0xFFE0A458), // fried dough
                't' to argb(0xFFB07232),
                'y' to argb(0xFFFFD43B), // crown & sprinkle
                'c' to argb(0xFF48F0E5), // mint sprinkle
                'e' to argb(0xFF240817),
                'w' to argb(0xFFFFFAF0)
            )
            val rows = listOf(
                ".....oy..yo..yo.....",
                ".....oyyyyyyyyo.....",
                "...oohhhhhhhhhoo....",
                "..ophppcppyppphpo...",
                ".ophppppeoepppphpo..",
                ".oppweep...pweeppddo",
                ".oppppppooopppppdddo",
                "obddppppppppppppdbdo",
                "obbtttddppppddtttddo",
                "obbbtttoooooootttbdo",
                ".obbbttttttttttbbdo.",
                "..obbbttttttttbbdo..",
                "...oodddddddddooo...",
                "....ooo...ooo......."
            )
            bakePixelGrid(rows, pal)
        }
    }
}
