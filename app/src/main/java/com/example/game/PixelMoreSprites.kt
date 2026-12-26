package com.example.game

import androidx.compose.ui.graphics.ImageBitmap

/**
 * Hand-authored Stardew-inspired pixel sprites for the new unlockable towers (Oven, Cheese, Kebabs,
 * Soup, Alcohol, Shellfish), Bug & Rodent themed enemies/bosses, and path-blocking Allies
 * (Gingerbread soldiers, Sous Chefs, Giant Lobster, Drunks, and Pub Mates).
 */
object PixelMoreSprites {

    private val cache = mutableMapOf<String, ImageBitmap>()

    fun newTowerSprite(type: TowerType, level: Int, branch: Level4Branch?): ImageBitmap {
        val key = "tw_${type.name}_${level}_${branch?.name}"
        return cache.getOrPut(key) {
            when (type) {
                TowerType.OVEN -> buildOven(level, branch)
                TowerType.CHEESE -> buildCheese(level, branch)
                TowerType.KEBABS -> buildKebab(level, branch)
                TowerType.SOUP -> buildSoup(level, branch)
                TowerType.ALCOHOL -> buildAlcohol(level, branch)
                TowerType.SHELLFISH -> buildShellfish(level, branch)
                else -> PixelSpriteCatalog.baseTowerSprite(type, level)
            }
        }
    }

    fun allySprite(kind: AllyKind, frame: Int): ImageBitmap {
        val key = "ally_${kind.name}_${frame % 2}"
        return cache.getOrPut(key) {
            when (kind) {
                AllyKind.GINGERBREAD -> buildGingerbread(armour = false, bow = false)
                AllyKind.GINGER_ARCHER -> buildGingerbread(armour = false, bow = true)
                AllyKind.GINGER_ARMOUR -> buildGingerbread(armour = true, bow = false)
                AllyKind.SOUS_CHEF -> buildSousChef()
                AllyKind.LOBSTER -> buildLobster(frame % 2)
                AllyKind.DRUNK_ENEMY -> buildDrunkAlly(isMate = false)
                AllyKind.MATE_ALLY -> buildDrunkAlly(isMate = true)
            }
        }
    }

    fun themedEnemySprite(type: EnemyType, frame: Int): ImageBitmap? {
        val key = "en_${type.name}_${frame % 2}"
        return cache.getOrPut(key) {
            when (type) {
                EnemyType.BUG_ANT -> buildAnt(frame % 2)
                EnemyType.BUG_BEETLE -> buildBeetle(frame % 2)
                EnemyType.BUG_FLY -> buildFly(frame % 2)
                EnemyType.BUG_WASP -> buildWasp(frame % 2)
                EnemyType.BOSS_QUEEN_MANTIS -> buildQueenMantis(frame % 2)
                EnemyType.RODENT_MOUSE -> buildMouse(frame % 2)
                EnemyType.RODENT_RAT -> buildRat(frame % 2)
                EnemyType.RODENT_BAT -> buildBat(frame % 2)
                EnemyType.RODENT_RACCOON -> buildRaccoon(frame % 2)
                EnemyType.BOSS_RAT_KING -> buildRatKing()
                else -> return null
            }
        }
    }

    // ---- TOWERS ----
    private fun buildOven(level: Int, branch: Level4Branch?): ImageBitmap {
        val pal = mapOf(
            'o' to argb(0xFF2B1810), 's' to argb(0xFFA89C92), 'd' to argb(0xFF6B5F58),
            'b' to argb(0xFF9C4E32), 'f' to argb(0xFFFF8C26), 'y' to argb(0xFFFFE566),
            'c' to argb(0xFFC97B42), 'w' to argb(0xFFFFFAF0), 'm' to argb(0xFF91A8C2),
            'g' to argb(0xFF5CE073)
        )
        val rows = when {
            branch == Level4Branch.OVEN_BOWS -> listOf(
                ".....oo..oo.....",
                "....osoooooso...",
                "...omsmccmsmo...",
                "..ooyyccccyyoo..",
                "..osssggggssso..",
                ".osssbbbbbbssso.",
                ".osbboooooobbso.",
                ".osbooffffoobso.",
                ".osbofyyyyfobso.",
                ".oddooffffooddo.",
                "..oddddddddddo..",
                "...oooooooooo..."
            )
            branch == Level4Branch.OVEN_ARMOUR -> listOf(
                "....oommmoo.....",
                "...ommmmmmmmo...",
                "..ommsosssommo..",
                ".oosssmmmmsssoo.",
                ".osssbbbbbbssso.",
                ".osbboooooobbso.",
                ".osbooffffoobso.",
                ".osbofyyyyfobso.",
                ".osbooffffoobso.",
                ".odddmmmmmmdduo.".replace('u', 'd'),
                ".odddmmmmmmdddo.",
                "..oooooooooooo.."
            )
            level >= 3 -> listOf(
                ".....ooccoo.....",
                "....ohccccoo....",
                "...osssyyssso...",
                "..osssbbbbssso..",
                ".osbbboooobbbso.",
                ".osbooffffoobso.",
                ".osbofyyyyfobso.",
                ".osbofyyyyfobso.",
                ".odddooffoodddo.",
                ".oddddyyyyddddo.",
                "..oooooooooooo.."
            )
            else -> listOf(
                ".....oooooo.....",
                "...oossssssoo...",
                "..ossbbbbbbsoo..",
                "..osbooooobsoo..",
                "..osbofffoobso..",
                "..osbofyyfobso..",
                "..oddooffooddo..",
                "..oddddddddddo..",
                "...oooooooooo..."
            )
        }
        return bakePixelGrid(rows, pal)
    }

    private fun buildCheese(level: Int, branch: Level4Branch?): ImageBitmap {
        val pal = mapOf(
            'o' to argb(0xFF3A240E), 'y' to argb(0xFFFFC936), 'h' to argb(0xFFFFF09E),
            'd' to argb(0xFFCC8B14), 'b' to argb(0xFF3A73A8), 'c' to argb(0xFF6BB5E0),
            'r' to argb(0xFFB83B35), 'w' to argb(0xFFBD8A54), 'g' to argb(0xFF4CA844)
        )
        val rows = when {
            branch == Level4Branch.CHEESE_BLUE_MOLD -> listOf(
                "......ooo.......",
                "....oohhhoo.....",
                "..oohbyyybhoo...",
                ".oyyycbccbyyyo..",
                ".oybbyyyyybbyo..",
                ".odyybybbyyddo..",
                ".odddcbccbdddo..",
                ".oowwwwwwwwwoo..",
                "..owdddddddwo...",
                "...ooooooooo...."
            )
            branch == Level4Branch.CHEESE_CHARCUTERIE -> listOf(
                "..gg..ooo..rr...",
                ".ggrrohhhorrgg..",
                ".oowwyhhhwywoo..",
                ".owwryyyyrywwwo.",
                ".owwryddyrywwwo.",
                ".odwrrdddrrwdwo.",
                "..ooddddddddoo..",
                "...oooooooooo..."
            )
            else -> listOf(
                "......ooo.......",
                "....oohhhoo.....",
                "..oohyyyyyhoo...",
                ".oyydyyyyydyyo..",
                ".oyyyydyyyyyyo..",
                ".odyyyyyydyddo..",
                ".odddyyyyddddo..",
                ".oowwwwwwwwwoo..",
                "...ooooooooo...."
            )
        }
        return bakePixelGrid(rows, pal)
    }

    private fun buildKebab(level: Int, branch: Level4Branch?): ImageBitmap {
        val pal = mapOf(
            'o' to argb(0xFF2E1610), 's' to argb(0xFFBCC4D1), 'd' to argb(0xFF6C7482),
            'm' to argb(0xFFA84C2C), 'g' to argb(0xFF4DA843), 'r' to argb(0xFFE03E26),
            'f' to argb(0xFFFF8824), 'y' to argb(0xFFFFEC6B), 'w' to argb(0xFF8C5A34)
        )
        val rows = when {
            branch == Level4Branch.KEBAB_SKEWER -> listOf(
                ".......ss.......",
                "......osso......",
                ".....oossoo.....",
                "....ommmmmmo....",
                "....oggggggo....",
                "....orrrrrro....",
                "....ommmmmmo....",
                "....ossyysoo....",
                "...oossssssoo...",
                "..owwwwwwwwwwo..",
                "...oooooooooo..."
            )
            branch == Level4Branch.KEBAB_FLAME_GRILL -> listOf(
                "..fy...ss...yf..",
                ".oyyo.osso.oyyo.",
                "..ofoommmmoofo..",
                "...ofrrrrrrfo...",
                "...omfyyyfmoo...",
                "..oossssssssoo..",
                "..osddddddddso..",
                "..ooofffffoooo..",
                "...oooooooooo..."
            )
            else -> listOf(
                "......osso......",
                ".....ommmmo.....",
                ".....oggggo.....",
                ".....orrrro.....",
                ".....ommmmo.....",
                "....oossssoo....",
                "...owwwwwwwwo...",
                "...oddddddddo...",
                "....oooooooo...."
            )
        }
        return bakePixelGrid(rows, pal)
    }

    private fun buildSoup(level: Int, branch: Level4Branch?): ImageBitmap {
        val pal = mapOf(
            'o' to argb(0xFF261E1C), 'k' to argb(0xFF4A4E59), 's' to argb(0xFF858C99),
            'b' to argb(0xFFFFA630), 'h' to argb(0xFFFFE585), 'w' to argb(0xFFFFFAF0),
            'g' to argb(0xFF56BF50), 'r' to argb(0xFFE04836), 'd' to argb(0xFFC96822)
        )
        val rows = when {
            branch == Level4Branch.SOUP_CHOWDER -> listOf(
                "...w...ww...w...",
                "..oooowwwwoooo..",
                ".oohwwwwwwwwhoo.",
                ".owwggwrrwggwwo.",
                ".okkkkkkkkkkkko.",
                ".ossshhhhhhssso.",
                ".okkksssssskkko.",
                "..okkkkkkkkkko..",
                "...ooooffoooo...",
                "....oooooooo...."
            )
            branch == Level4Branch.SOUP_SPILL -> listOf(
                "...w..w...w..w..",
                "..ooobbbbbbboo..",
                ".obbhrrrrrrhbbo.",
                ".obdrrrrrrrrdbo.",
                ".okkkkkkkkkkkko.",
                "oosssbbddbbsssoo",
                ".okkkbddddbkkko.",
                "..odbbddddbbdo..",
                "...oooooooooo..."
            )
            else -> listOf(
                "....w...ww......",
                "..ooobbbbbbboo..",
                ".obbhbbggbbhbbo.",
                ".obbbbrrrrbbbbo.",
                ".okkkkkkkkkkkko.",
                ".osssssssssssso.",
                ".okkkkkkkkkkkko.",
                "..okkkkkkkkkko..",
                "...oooooooooo..."
            )
        }
        return bakePixelGrid(rows, pal)
    }

    private fun buildAlcohol(level: Int, branch: Level4Branch?): ImageBitmap {
        val pal = mapOf(
            'o' to argb(0xFF361F10), 'w' to argb(0xFFFFFAF0), 'q' to argb(0xFFDCE4ED),
            'y' to argb(0xFFFFB829), 'd' to argb(0xFFC77810), 'h' to argb(0xFFFFE88A),
            'r' to argb(0xFFD93E25), 'b' to argb(0xFF8C5328), 'g' to argb(0xFF4CA844)
        )
        val rows = when {
            branch == Level4Branch.ALCOHOL_MATES -> listOf(
                "..oowwwwwwwoo...",
                ".owqwwwwwwwwqo..",
                ".oyhhhyyyhhhyoo.",
                ".oyyyyyyyyyyyoyo",
                ".oyggygggyggyo.o",
                ".odyyyyyyyyyyooo",
                "..oddddddddddo..",
                "..obbbbbbbbbbo..",
                "...oooooooooo..."
            )
            branch == Level4Branch.ALCOHOL_ALCOHOLISM -> listOf(
                "..oorwwrwwrroo..",
                ".owrrwwrrwwrrqo.",
                ".oyrrhhhhhhrryoo",
                ".oyyyyyyyyyyyoyo",
                ".orrrryyyrrrro.o",
                ".odyyyyyyyyyyooo",
                "..oddddddddddo..",
                "..obbbbbbbbbbo..",
                "...oooooooooo..."
            )
            else -> listOf(
                "...oowwwwwwoo...",
                "..owqwwwwwwqoo..",
                "..oyhhyyyyhyoyo.",
                "..oyyyyyyyyyo.o.",
                "..odyyyyyyyyooo.",
                "..odddddddddo...",
                "..obbbbbbbbbo...",
                "...ooooooooo...."
            )
        }
        return bakePixelGrid(rows, pal)
    }

    private fun buildShellfish(level: Int, branch: Level4Branch?): ImageBitmap {
        val pal = mapOf(
            'o' to argb(0xFF36151C), 'r' to argb(0xFFE03E2E), 'd' to argb(0xFF991E1E),
            'h' to argb(0xFFFF8C7A), 'p' to argb(0xFFF5B8E0), 'w' to argb(0xFFFFFAF0),
            'g' to argb(0xFF63BA4C), 's' to argb(0xFF8E9BB0), 'y' to argb(0xFFFFD659)
        )
        val rows = when {
            branch == Level4Branch.SHELLFISH_LOBSTER -> listOf(
                ".oo...oooo...oo.",
                "orho.ohhhho.ohro",
                "orro.orrrro.orro",
                ".oorooyyyyoooro.",
                "..oorrrrrrrroo..",
                "...orrrddrrro...",
                "..odssddddssdo..",
                "..oossssssssoo..",
                "...oooooooooo..."
            )
            branch == Level4Branch.SHELLFISH_ROTTEN -> listOf(
                "....ooggpggoo...",
                "...ogppggppggo..",
                "..ogggggggggggo.",
                "..osggwwggwwgso.",
                "..odssggggssddo.",
                "...oddddddddo...",
                "....oooooooo...."
            )
            else -> listOf(
                "....ooopppoo....",
                "...opphhhhppo...",
                "..osppwwwwppso..",
                "..osswwwwwwsso..",
                "..odssssssssdo..",
                "...oddddddddo...",
                "....oooooooo...."
            )
        }
        return bakePixelGrid(rows, pal)
    }

    // ---- ALLIES ----
    private fun buildGingerbread(armour: Boolean, bow: Boolean): ImageBitmap {
        val pal = mapOf(
            'o' to argb(0xFF361D10), 'c' to argb(0xFFC98142), 'd' to argb(0xFF945626),
            'w' to argb(0xFFFFFAF0), 'r' to argb(0xFFD93E25), 's' to argb(0xFF99A9BD),
            'g' to argb(0xFF56BF50), 'b' to argb(0xFF8C5328)
        )
        val rows = if (armour) listOf(
            "....osssso...",
            "...ossccsso..",
            "...oswccwso..",
            "..osssssssso.",
            "..ossrrssso..",
            "..osssssssso.",
            "...os.o.so...",
            "...oo...oo..."
        ) else if (bow) listOf(
            "....oggggo...",
            "...occcccco.b",
            "...owcwwcwo.b",
            "...occrccco.b",
            "..occcccccobb",
            "..occcrcccob.",
            "...oc...co...",
            "...oo...oo..."
        ) else listOf(
            "....oooooo...",
            "...occcccco..",
            "...owcwwcwo..",
            "...occrccco..",
            "..occcccccoo.",
            "...occrccco..",
            "...oc...co...",
            "...oo...oo..."
        )
        return bakePixelGrid(rows, pal)
    }

    private fun buildSousChef(): ImageBitmap {
        val pal = mapOf(
            'o' to argb(0xFF2B1810), 'w' to argb(0xFFFFFAF0), 's' to argb(0xFFF2BE92),
            'r' to argb(0xFFD93E25), 'b' to argb(0xFF3D6FA8), 'y' to argb(0xFFFFCA36)
        )
        return bakePixelGrid(
            listOf(
                "...owwwwo...",
                "...owwwwo...",
                "...osssso.yy",
                "...ososo..y.",
                "..obrrrbo.y.",
                "..obwwwbo...",
                "...ob.bo....",
                "...oo.oo...."
            ), pal
        )
    }

    private fun buildLobster(frame: Int): ImageBitmap {
        val pal = mapOf(
            'o' to argb(0xFF361212), 'r' to argb(0xFFE03E2E), 'd' to argb(0xFF9E1F1F),
            'h' to argb(0xFFFF8C7A), 'e' to argb(0xFF1A0A0A), 'y' to argb(0xFFFFD84D)
        )
        val rows = if (frame == 0) listOf(
            "ooo...oooo...ooo",
            "ohro.ohhhho.orho",
            "orro.oreroo.orro",
            ".oororrrrrroroo.",
            "..orrrrrrrrrro..",
            "..odrrddddrrdo..",
            ".oddddyyyyddddo.",
            ".ooo..oooo..ooo."
        ) else listOf(
            ".oo...oooo...oo.",
            "ohro.ohhhho.orho",
            "ohro.oreroo.orho",
            ".oororrrrrroroo.",
            "..orrrrrrrrrro..",
            ".odrrrddddrrrdo.",
            "..odddyyyydddo..",
            "..oo..oooo..oo.."
        )
        return bakePixelGrid(rows, pal)
    }

    private fun buildDrunkAlly(isMate: Boolean): ImageBitmap {
        val pal = mapOf(
            'o' to argb(0xFF2B1C12), 'y' to argb(0xFFFFC936), 'g' to argb(0xFF4CA844),
            's' to argb(0xFF7D93BD), 'w' to argb(0xFFFFFAF0), 'r' to argb(0xFFE04836)
        )
        val c = if (isMate) 'g' else 'y'
        return bakePixelGrid(
            listOf(
                "....oowwo...",
                "...o$c$c$c$c$c$c" + "o..",
                "...o$c" + "w$c$c" + "w$c" + "o..",
                "...o$c$c" + "rr$c$c" + "o..",
                "..osss$c$c" + "so.y",
                "..ossswsso.w",
                "...oo...oo..",
                "............"
            ), pal
        )
    }

    // ---- BUG & RODENT ENEMIES ----
    private fun buildAnt(frame: Int): ImageBitmap {
        val pal = mapOf('o' to argb(0xFF2E120E), 'r' to argb(0xFFC73628), 'h' to argb(0xFFFF7866), 'd' to argb(0xFF7D1A12))
        val rows = if (frame == 0) listOf(
            "..o..o..",
            ".ohro...",
            ".orrro..",
            "odrrdoro",
            ".oo.oo.."
        ) else listOf(
            ".o..o...",
            ".ohro...",
            "orrro...",
            ".drrdoor",
            "..oo..oo"
        )
        return bakePixelGrid(rows, pal)
    }

    private fun buildBeetle(frame: Int): ImageBitmap {
        val pal = mapOf('o' to argb(0xFF14242E), 'b' to argb(0xFF2C6E91), 'h' to argb(0xFF6BC2E8), 'd' to argb(0xFF1B445C), 'r' to argb(0xFFE04836))
        val rows = if (frame == 0) listOf(
            "...o..o...",
            "..obhhbo..",
            ".obhbbbbo.",
            ".obobobbo.",
            ".oddbdddo.",
            "o.oo..oo.o"
        ) else listOf(
            "...o..o...",
            "..obhhbo..",
            ".obhbbbbo.",
            ".obrbbrbo.",
            ".oddbdddo.",
            ".oo.oo.oo."
        )
        return bakePixelGrid(rows, pal)
    }

    private fun buildFly(frame: Int): ImageBitmap {
        val pal = mapOf('o' to argb(0xFF1C1C24), 'w' to argb(0xFFE6F4FA), 'b' to argb(0xFF424A5C), 'r' to argb(0xFFE84236))
        val rows = if (frame == 0) listOf(
            "ww.oo.ww",
            ".worbrow",
            "..obbo..",
            "...oo..."
        ) else listOf(
            "...oo...",
            ".worbrow",
            "ww.bb.ww",
            "...oo..."
        )
        return bakePixelGrid(rows, pal)
    }

    private fun buildWasp(frame: Int): ImageBitmap {
        val pal = mapOf('o' to argb(0xFF2B1C0E), 'y' to argb(0xFFFFCA36), 'w' to argb(0xFFFFF8E8), 'r' to argb(0xFFD93E25))
        val rows = if (frame == 0) listOf(
            "ww..oo..ww",
            ".woyoyyow.",
            "..oyoyro..",
            "...oyyo...",
            "....oo...."
        ) else listOf(
            "....oo....",
            ".woyoyyow.",
            "ww.yoyr.ww",
            "...oyyo...",
            "....oo...."
        )
        return bakePixelGrid(rows, pal)
    }

    private fun buildQueenMantis(frame: Int): ImageBitmap {
        val pal = mapOf(
            'o' to argb(0xFF152E18), 'g' to argb(0xFF5CE05C), 'd' to argb(0xFF2A8533),
            'h' to argb(0xFFC2FF94), 'y' to argb(0xFFFFD84D), 'e' to argb(0xFFFF365B)
        )
        val rows = listOf(
            "....oy..yo..yo....",
            "....oyyyyyyyyo....",
            "...oohhhhhhhhoo...",
            "..oggeggggggeggo..",
            ".ogggghggggghgggo.",
            "ohhooggddddggoohho",
            "oho.oggggggggo.oho",
            "oo..oddddddddo..oo",
            "....oggggggggo....",
            "...oddddddddddo...",
            "..oddd.oooo.dddo..",
            "..ooo........ooo.."
        )
        return bakePixelGrid(rows, pal)
    }

    private fun buildMouse(frame: Int): ImageBitmap {
        val pal = mapOf('o' to argb(0xFF33282C), 'g' to argb(0xFF9EA6B3), 'h' to argb(0xFFD6DDE6), 'p' to argb(0xFFFF9EC2), 'e' to argb(0xFF1E1418))
        val rows = if (frame == 0) listOf(
            ".oo..oo.",
            "opgoopgo",
            ".ohgggo.",
            ".ogeego.",
            ".oggppo.",
            "..o..o.."
        ) else listOf(
            ".oo..oo.",
            "opgoopgo",
            ".ohgggo.",
            ".ogeego.",
            ".oggppo.",
            ".o....o."
        )
        return bakePixelGrid(rows, pal)
    }

    private fun buildRat(frame: Int): ImageBitmap {
        val pal = mapOf('o' to argb(0xFF292124), 'g' to argb(0xFF6E6B73), 'h' to argb(0xFF9C98A3), 'd' to argb(0xFF47434D), 'p' to argb(0xFFE07D9C), 'r' to argb(0xFFE03E2E))
        val rows = listOf(
            ".oo...oo..",
            "opgo.ogpo.",
            ".ohggggho.",
            ".ogrggrgo.",
            ".ogggpggo.",
            "poddggddo.",
            "..oo..oo.."
        )
        return bakePixelGrid(rows, pal)
    }

    private fun buildBat(frame: Int): ImageBitmap {
        val pal = mapOf('o' to argb(0xFF1C1024), 'p' to argb(0xFF5D3478), 'h' to argb(0xFF9B64BA), 'r' to argb(0xFFFF596E))
        val rows = if (frame == 0) listOf(
            "oo..oo.oo..oo",
            "oppopphppoppo",
            ".oppprrppppo.",
            "..oopppppo...",
            "....oooo....."
        ) else listOf(
            "....oo.oo....",
            "..opphhpppo..",
            "opppprrpppppo",
            "oo.oopppoo.oo",
            ".....ooo....."
        )
        return bakePixelGrid(rows, pal)
    }

    private fun buildRaccoon(frame: Int): ImageBitmap {
        val pal = mapOf('o' to argb(0xFF242126), 'g' to argb(0xFF8C8C94), 'd' to argb(0xFF403E45), 'w' to argb(0xFFFFFAF0), 'r' to argb(0xFFD93E25))
        val rows = listOf(
            ".oo....oo.",
            "owgo..ogwo",
            ".oggggggo.",
            ".odowwodo.",
            ".owggggwo.",
            "ooorrrrooo",
            ".oddddddo.",
            ".odgddgdo.",
            "..oo..oo.."
        )
        return bakePixelGrid(rows, pal)
    }

    private fun buildRatKing(): ImageBitmap {
        val pal = mapOf(
            'o' to argb(0xFF24161D), 'g' to argb(0xFF706B78), 'h' to argb(0xFFAAA4B5),
            'd' to argb(0xFF47424F), 'y' to argb(0xFFFFD64D), 'p' to argb(0xFFFF8CB0),
            'r' to argb(0xFFE03E2E)
        )
        val rows = listOf(
            "....oy..yo..yo....",
            "....oyyyyyyyyo....",
            ".oo..ohhhhhho..oo.",
            "opgoohgggggghoogpo",
            ".ohggrggggggrggho.",
            ".oggggggggggggggo.",
            ".odggppooooopggdo.",
            "ooorrrrrrrrrrrrooo",
            ".odggggggggggggdo.",
            ".oddddddddddddddo.",
            "..odd..oooo..ddo..",
            "..ooo........ooo.."
        )
        return bakePixelGrid(rows, pal)
    }
}
