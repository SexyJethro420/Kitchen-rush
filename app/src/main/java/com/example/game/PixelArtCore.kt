package com.example.game

import android.graphics.Bitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap

/**
 * Compiles crisp hand-authored pixel art character grids into nearest-neighbor ARGB_8888 ImageBitmaps.
 * Palettes use ConcernedApe-inspired hue-shifted shadows and colored outlines (never muddy black/gray).
 */
fun bakePixelGrid(
    rows: List<String>,
    palette: Map<Char, Int>,
    flipX: Boolean = false
): ImageBitmap {
    val h = rows.size
    val w = rows.maxOfOrNull { it.length } ?: 1
    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    for (y in 0 until h) {
        val row = rows[y]
        for (x in 0 until row.length) {
            val ch = row[x]
            val argb = palette[ch] ?: 0
            if (argb != 0) {
                val dx = if (flipX) (w - 1 - x) else x
                bmp.setPixel(dx, y, argb)
            }
        }
    }
    return bmp.asImageBitmap()
}

fun argb(hex: Long): Int = hex.toInt()

object PixelTilesAndProps {

    // --- 16x16 Meadow Grass Tiles (Stardew-inspired warm sunlit green + cool blue-green shadows) ---
    private val meadowPal = mapOf(
        'a' to argb(0xFF7BC94B), // sunlit base grass
        'b' to argb(0xFF6AB53F), // mid grass cluster
        'c' to argb(0xFF539634), // cool shaded blade
        'd' to argb(0xFF9BE060), // warm yellow-green highlight tip
        'w' to argb(0xFFFFF8E1), // daisy petal
        'y' to argb(0xFFFFC936), // flower center
        'r' to argb(0xFFE85A4F), // tiny wild poppy
        's' to argb(0xFFB5A98A), // pebble
        'k' to argb(0xFF3E6E2D)  // deep clover shadow
    )

    val meadowTiles: List<ImageBitmap> by lazy {
        listOf(
            // Variant 0: soft cluster weave
            bakePixelGrid(
                listOf(
                    "aaaaabbaaabbaaaa",
                    "aaaabaaabaaabaaa",
                    "aabaaabbaaaabaaa",
                    "aaaaaabaaaaaabaa",
                    "aaadbaaaaabaaaaa",
                    "aaacaaabbaaaabaa",
                    "aabaaaaabaaabaaa",
                    "aaaaabaaaaaabaaa",
                    "aaabaaaadaabaaaa",
                    "aaaaabacaaaabaaa",
                    "aabaaaaabaaaabaa",
                    "aaaaabaaaaabbaaa",
                    "aaabaabaaaaabaaa",
                    "aaaaaaabaaabaaaa",
                    "abaaabaaaaaaaaba",
                    "aaaabaaaabbaaaaa"
                ),
                meadowPal
            ),
            // Variant 1: clover & blades
            bakePixelGrid(
                listOf(
                    "aaabaaaaaabaaaba",
                    "aadaaaabaaaaabaa",
                    "aacaabbaaaaadaaa",
                    "aakaaaaaabaacaaa",
                    "aaaaabaaaabakaaa",
                    "abaaaaabaaaaabaa",
                    "aaaabaaaabbaaaaa",
                    "aaabaaadaaaabaaa",
                    "aaaaabacaaaaabaa",
                    "aabaaaakabaaaaaa",
                    "aaabaaaaaabaaaba",
                    "aaaaabaaaaaabaaa",
                    "aaadaaaabbaaaaba",
                    "aaacbaaaaaabaaba",
                    "abakaaabaaaaabaa",
                    "aaaabaaaaabaaaaa"
                ),
                meadowPal
            ),
            // Variant 2: wild daisies & pebbles
            bakePixelGrid(
                listOf(
                    "aaaaabbaaaaabaaa",
                    "aaabaaawaaaaabaa",
                    "abaaaaawywaaaaaa",
                    "aaaabaaawaaabaaa",
                    "aabaaaaaaabaaaaa",
                    "aaaaabaaaaaabaaa",
                    "aaabaaaabbaaaaaa",
                    "aaaaaabaaaaasbaa",
                    "aabaaaaabaaacaaa",
                    "aaaaabaaaaaabaaa",
                    "aaraaabaaabaaaaa",
                    "aakaaabaaaaaabaa",
                    "aaaabaaaaabbaaaa",
                    "aabaaaadaaaabaaa",
                    "aaaaabacaaaaabaa",
                    "aaabaaaaaabaaaaa"
                ),
                meadowPal
            ),
            // Variant 3: sunny tufted grass
            bakePixelGrid(
                listOf(
                    "aabaaaaabaaaabaa",
                    "aaaabaaaaaabaaaa",
                    "aabaaabbaaaaaaba",
                    "aaaaabaaaaabaaaa",
                    "aaabaaaaabaaadaa",
                    "abaaaabaaaaaacaa",
                    "aaaaaabaaabbakaa",
                    "aaabaaaaabaaaaaa",
                    "aabaaadaaaabaaaa",
                    "aaaaabacaaaaabaa",
                    "aaabaaaabaaabaaa",
                    "aaaaabaaabbaaaaa",
                    "aabaaaaabaaaaaba",
                    "aaaaabaaaaabaaaa",
                    "aaabaaaaabaaabaa",
                    "abaaaabaaaaabaaa"
                ),
                meadowPal
            )
        )
    }

    // --- 16x16 Herb Courtyard Tiles (cool sage grass + mossy flagstone flecks) ---
    private val courtyardPal = mapOf(
        'a' to argb(0xFF6AA86A),
        'b' to argb(0xFF5A965E),
        'c' to argb(0xFF45794E),
        'd' to argb(0xFF88C478),
        'p' to argb(0xFFB5A99B),
        'q' to argb(0xFF918377),
        'm' to argb(0xFF3E6548),
        'f' to argb(0xFFA97AD6), // lavender herb sprig
        'w' to argb(0xFFF6F2DC)
    )

    val courtyardTiles: List<ImageBitmap> by lazy {
        listOf(
            bakePixelGrid(
                listOf(
                    "aaaabbaaaaabbaaa",
                    "aabaaaaabaaaaaba",
                    "aaaabaaaabbaaaaa",
                    "aabaaabaaaaaabaa",
                    "aaaaabaaadaaabaa",
                    "aaabaaaaacaaaaaa",
                    "abaaaabaaabaaaba",
                    "aaaabaaaaaabaaaa",
                    "aabaaaabbaaaaaba",
                    "aaaaabaaaaabaaaa",
                    "aaabaaaaabaaabaa",
                    "abaaaabaaaaabaaa",
                    "aaaabaaabbaaaaaa",
                    "aabaaaaabaaaabaa",
                    "aaaaabaaaaabaaaa",
                    "aaabaaaaaabaaaba"
                ),
                courtyardPal
            ),
            bakePixelGrid(
                listOf(
                    "aabaaaaabaaabaaa",
                    "aaaaabaaaffaaaba",
                    "aaabaaaaaccabaaa",
                    "abaaaabaaaaabaaa",
                    "aaaabaaappqaaaba",
                    "aabaaaaaqppbaaaa",
                    "aaaaabaaaaabaaaa",
                    "aaabaaaaabbaaaaa",
                    "aabaaadaaaaabaaa",
                    "aaaaabacaaaabaaa",
                    "aaabaaamabaaaaaa",
                    "aaaaabaaaaaabaaa",
                    "aabaaaabbaaaaaba",
                    "aaaaabaaaaabaaaa",
                    "aaabaaaaabaaabaa",
                    "abaaaabaaaaabaaa"
                ),
                courtyardPal
            ),
            bakePixelGrid(
                listOf(
                    "aaaaabbaaaaabaaa",
                    "aabaaadaaabaaaaa",
                    "aaaabacaaaaabaaa",
                    "abaaamabaaaabaaa",
                    "aaaabaaaaabbaaaa",
                    "aabaaaaabaaaaaba",
                    "aaaaabaaaaabaaaa",
                    "aaabaaaawaaaabaa",
                    "abaaaaawfwabaaaa",
                    "aaaabaaacaaabaaa",
                    "aabaaaaabaaaaaba",
                    "aaaaabaaaaabbaaa",
                    "aaabaaaaabaaabaa",
                    "aaaaabaaaaabaaaa",
                    "aabaaaabbaaaaaba",
                    "aaaabaaaaabaaaba"
                ),
                courtyardPal
            )
        )
    }

    // --- 16x16 Volcano Grill Tiles (warm roasted stone, basalt cracks & ember flecks) ---
    private val grillPal = mapOf(
        'a' to argb(0xFF9F6644), // warm roasted clay
        'b' to argb(0xFF8C5336), // shaded sienna
        'c' to argb(0xFF6B3A26), // cool burnt umber crack
        'd' to argb(0xFFBC8058), // sunlit highlight
        'e' to argb(0xFFFF7A26), // glowing ember speck
        'g' to argb(0xFFFFD14D), // ember core
        'k' to argb(0xFF47251A)  // deep basalt crevice
    )

    val grillTiles: List<ImageBitmap> by lazy {
        listOf(
            bakePixelGrid(
                listOf(
                    "dddddaaaabbbbbaa",
                    "daaabaabbbbbccba",
                    "abaaabbaabbbabaa",
                    "abbbaaaabbbabbba",
                    "abccaaadbbabbbca",
                    "abkbaadddaabbbka",
                    "aaaaaabaaaaaabaa",
                    "aabaaaaabaaaaaba",
                    "aaabaaabbaaaabaa",
                    "bbbaaaaabbbabbba",
                    "bdddaaaabdbbbbba",
                    "dbabaaaabbbaccca",
                    "aaaaabbbbbbakkba",
                    "abaaabbbbaabaaaa",
                    "abbbaaaabbbbbbaa",
                    "bbbbbbbbbbbaaaaa"
                ),
                grillPal
            ),
            bakePixelGrid(
                listOf(
                    "aaabbbbaaddddaaa",
                    "abbbbaabddaaabaa",
                    "abccaaabaaabbaaa",
                    "abkbaaabbbbaaaba",
                    "aaaaaaabccaaabaa",
                    "aabaaaabkbaaabaa",
                    "aaabaegaaaaaabaa",
                    "bbbabccaaabbbbaa",
                    "bbbaaaabdbbbaaba",
                    "abbbbaadddaabbaa",
                    "abaaabaaabaaaaba",
                    "aaabbbbaaaabbbba",
                    "abccaaabbbbaccca",
                    "abkbaaabbbbakbba",
                    "aaaaabbbbbbaaaaa",
                    "aabbbbaaabbbbaaa"
                ),
                grillPal
            ),
            bakePixelGrid(
                listOf(
                    "dddbaaaaabbbbaaa",
                    "daabaaaabbbbaaba",
                    "aaaaabbaaaaabbaa",
                    "abbbbaaaabccaaaa",
                    "abbbbaaaabkbaaba",
                    "abccaaaabaaaaaba",
                    "abkbaabbbbaabbaa",
                    "aaaaaaabbdbbbbba",
                    "aabaabaaadddbbaa",
                    "aaabbbbaaabaaaaa",
                    "bbbbaaaaabbbbaaa",
                    "bccaaabbbbaaabaa",
                    "bkbaabbbbbbaegaa",
                    "aaaaabaaaaabccaa",
                    "aabbbbbbbbaabbaa",
                    "abaaaabbbbbbaaaa"
                ),
                grillPal
            )
        )
    }

    // --- Landmarks & Environmental Props ---
    val oakTree: ImageBitmap by lazy {
        val pal = mapOf(
            'o' to argb(0xFF1F381E), // dark forest outline
            'd' to argb(0xFF2E5C2A), // cool shadow leaf
            'm' to argb(0xFF4F9A3B), // mid leaf
            'l' to argb(0xFF83C94A), // warm sunlit leaf
            'h' to argb(0xFFB8E86A), // top highlight
            'r' to argb(0xFFE04836), // cute red apple
            't' to argb(0xFF6B4226), // trunk
            's' to argb(0xFF4D2B19)  // trunk shadow
        )
        bakePixelGrid(
            listOf(
                ".....oooooo.....",
                "...oomllhhmoo...",
                "..omlhhhhhhlmo..",
                ".oollhlllhllmoo.",
                ".olllmmrmmlllmo.",
                "oolmllmmmmlllmoo",
                "ommmmmmlllmmrrmo",
                "ommddmmmmmllmdmo",
                "odddmmrrmmdddddo",
                ".oddddmmmdddddo.",
                "..oooddddddooo..",
                "....oosttsoo....",
                ".....osttso.....",
                ".....osttso.....",
                "....ossttsoo....",
                "...oooooooooo..."
            ),
            pal
        )
    }

    val pineTree: ImageBitmap by lazy {
        val pal = mapOf(
            'o' to argb(0xFF18302A),
            'd' to argb(0xFF245247),
            'm' to argb(0xFF397C5E),
            'l' to argb(0xFF5EAA72),
            'h' to argb(0xFF8ECF88),
            't' to argb(0xFF6B4226),
            's' to argb(0xFF4D2B19)
        )
        bakePixelGrid(
            listOf(
                ".......oo.......",
                "......ohho......",
                ".....ohlhmo.....",
                "....omlhhmmo....",
                ".....omddmo.....",
                "...oohlhhmmoo...",
                "..omllhmmddmmo..",
                ".ommmlhmmddddmo.",
                "..ooddmmmmddoo..",
                "..ollhhmmddmmo..",
                ".omllhmmmddddmo.",
                "ommmmmmdddddddmo",
                "oddddddddddddddo",
                "..ooosstttsooo..",
                ".....osttso.....",
                "....oooooooo...."
            ),
            pal
        )
    }

    val stoneWell: ImageBitmap by lazy {
        val pal = mapOf(
            'o' to argb(0xFF2E221E),
            'r' to argb(0xFF9C412A),
            'l' to argb(0xFFC9603B),
            's' to argb(0xFF9EA2AB),
            'd' to argb(0xFF6D727D),
            'h' to argb(0xFFC9CFD8),
            'w' to argb(0xFF3E8EB5),
            'b' to argb(0xFF265D80),
            't' to argb(0xFF6B4226)
        )
        bakePixelGrid(
            listOf(
                "...oooooooooo...",
                "..orllllllllro..",
                ".orrrllrrllrrro.",
                "ooorrrrrrrrrrooo",
                "..ot........to..",
                "..ot.oooooo.to..",
                "..ooohhhhhhooo..",
                ".oshhwwwwwwhhso.",
                ".osswwbbbbwwsso.",
                ".ossswwwwwwssso.",
                ".odsddssssddsdo.",
                ".odssddssddssdo.",
                "..oddddddddddo..",
                "...oooooooooo..."
            ),
            pal
        )
    }

    val stumpHerbs: ImageBitmap by lazy {
        val pal = mapOf(
            'o' to argb(0xFF301E16),
            't' to argb(0xFF8C5A34),
            'd' to argb(0xFF5E3920),
            'r' to argb(0xFFD6A873),
            'g' to argb(0xFF4CA646),
            'l' to argb(0xFF8CE062),
            'p' to argb(0xFFC27CE8)
        )
        bakePixelGrid(
            listOf(
                ".....gl..pg.....",
                "....ggl.ppg.....",
                "...oooooooooo...",
                "..orrrrrrrrrro..",
                ".ortttrrrtttrio.",
                ".ottrrrrrrrttto.",
                ".odrrrrrrrrrrdo.",
                ".odtddddddddtdo.",
                ".odtddddddddtdo.",
                "oodttddddddttdoo",
                ".odttddddttdddo.",
                "..oooddddddooo.."
            ),
            pal
        )
    }

    val crateStack: ImageBitmap by lazy {
        val pal = mapOf(
            'o' to argb(0xFF341E14),
            'w' to argb(0xFFB57C44),
            'd' to argb(0xFF825228),
            'h' to argb(0xFFD9A66B),
            'r' to argb(0xFFE04836),
            'y' to argb(0xFFFFCA3A),
            'g' to argb(0xFF4DA843)
        )
        bakePixelGrid(
            listOf(
                "....gg..rryy....",
                "...ooooooorro...",
                "..ohhhhhhhhhho..",
                "..owwwwwwwwwwo..",
                "..owddwddwddwo..",
                "ooooooowwwwwwo..",
                "ohhhhoooddddwo..",
                "owwwwoowwwwwwo..",
                "owdwdoowdwddwo..",
                "owdwdoowddddwo..",
                "oddddoooddddoo..",
                "oooooooooooooo.."
            ),
            pal
        )
    }

    val signpost: ImageBitmap by lazy {
        val pal = mapOf(
            'o' to argb(0xFF301C12),
            'w' to argb(0xFFBC854C),
            'd' to argb(0xFF825228),
            'h' to argb(0xFFE3B781),
            'r' to argb(0xFFD94126)
        )
        bakePixelGrid(
            listOf(
                ".....oooooo.....",
                ".oooooooooooo...",
                "ohhhhhhhhhhhho..",
                "owwwwwwwrwwwwoo.",
                "owwwwwwrrrwwwwwo",
                "odddddddrddddoo.",
                ".oooooooooooo...",
                ".....odwwo......",
                ".....odwwo......",
                ".....odwwo......",
                ".....odddo......",
                "....ooooooo....."
            ),
            pal
        )
    }

    val flowerPatch: ImageBitmap by lazy {
        val pal = mapOf(
            'g' to argb(0xFF4E9E36),
            'l' to argb(0xFF8CE062),
            'w' to argb(0xFFFFF8E1),
            'y' to argb(0xFFFFC936),
            'r' to argb(0xFFE85A4F),
            'p' to argb(0xFFD978F0)
        )
        bakePixelGrid(
            listOf(
                "..w...l....p..",
                ".wyw..g...pyp.",
                "..w...g....p..",
                "..g......g....",
                ".....r..lgl...",
                "l...ryr..g..w.",
                "g....r..g..wyw",
                ".g..g.......w."
            ),
            pal
        )
    }

    val emberRock: ImageBitmap by lazy {
        val pal = mapOf(
            'o' to argb(0xFF2B1412),
            'd' to argb(0xFF4D2B28),
            'm' to argb(0xFF70423B),
            'h' to argb(0xFF9C6658),
            'e' to argb(0xFFFF7A26),
            'g' to argb(0xFFFFDF59)
        )
        bakePixelGrid(
            listOf(
                ".....oooooo.....",
                "...oomhhhhmoo...",
                "..omhhhmmhhmmo..",
                ".ommmmmeegmmmdo.",
                ".omdddmegmddmdo.",
                "odddddmmddddmdoo",
                "odmdmdddddmddmdo",
                "oddddmegmddddmdo",
                ".odddmmegmmmddo.",
                "..ooodddddddoo..",
                "...oooooooooo..."
            ),
            pal
        )
    }

    val woodPad: ImageBitmap by lazy {
        val pal = mapOf(
            'o' to argb(0xFF331D12),
            'd' to argb(0xFF7A4B2A),
            'm' to argb(0xFFA86D3E),
            'h' to argb(0xFFD49D64),
            'p' to argb(0xFFFFE599),
            's' to argb(0xFF523019)
        )
        bakePixelGrid(
            listOf(
                "....oooooooo....",
                "..oohhhhhhhhoo..",
                ".ohmmmmmmmmmmho.",
                ".omddddddddddmo.",
                "ohmmmmmppmmmmmho",
                "ommmmmmppmmmmmmo",
                "omddmmmmmmmmddmo",
                "ommppppppppppmmmo".take(16),
                "ommppppppppppmmmo".take(16),
                "omddmmmmmmmmddmo",
                "odmmmmmppmmmmmmo",
                "odmmmmmppmmmmmmo",
                ".oddddddddddddo.",
                ".osddddddddddso.",
                "..oossssssssoo..",
                "....oooooooo...."
            ),
            pal
        )
    }

    // --- Iconic 24x20 Pixel Kitchen Fortress Gate ---
    val kitchenCastle: ImageBitmap by lazy {
        val pal = mapOf(
            'o' to argb(0xFF2C1812), // warm espresso outline
            'r' to argb(0xFFC73A26), // terracotta awning red
            'w' to argb(0xFFFFF5DF), // cream stripe
            's' to argb(0xFFAE9C8A), // warm stone wall
            'd' to argb(0xFF7D6B5D), // shaded stone
            'h' to argb(0xFFD9C9B6), // sunlit stone
            'b' to argb(0xFF9C4B2C), // oven brick
            'f' to argb(0xFFFF8C26), // glowing oven fire
            'y' to argb(0xFFFFE059), // warm oven core
            't' to argb(0xFF6B3E23), // wood trim
            'c' to argb(0xFFD9A66B)  // chimney cap
        )
        bakePixelGrid(
            listOf(
                "....oooo........oooo....",
                "...ohccho......ohccho...",
                "...osddso......osddso...",
                "..oooooooooooooooooooo..",
                ".orrrwwwrrrwwwrrrwwwrro.",
                ".orrrwwwrrrwwwrrrwwwrro.",
                "oorrrwwwrrrwwwrrrwwwrroo",
                "otttttttttttttttttttttto",
                ".ohsddshshshshshsddshso.",
                ".osddsshsooooooshssddso.",
                ".oshhdshobbbbbbohshhdso.",
                ".osddsshooffffoohssddso.",
                ".oshhdshofyyyyfohshhdso.",
                ".osddsshoofyyfoohssddso.",
                ".osddsshooffffoohssddso.",
                ".odddddtoffffffotdddddo.",
                ".odddddtoooooooootddddo.",
                ".oooooooooooooooooooooo."
            ),
            pal
        )
    }

    // --- Monster Spawn Portal Arch (18x14) ---
    val spawnPortal: ImageBitmap by lazy {
        val pal = mapOf(
            'o' to argb(0xFF24132C),
            's' to argb(0xFF7D6885),
            'h' to argb(0xFFA890B0),
            'd' to argb(0xFF4B3754),
            'p' to argb(0xFF993DC2),
            'g' to argb(0xFFE075FF),
            'k' to argb(0xFF170B1E)
        )
        bakePixelGrid(
            listOf(
                "....oooooooooo....",
                "..oohhhhhhhhhooo..",
                ".oshhsssssssshhso.",
                ".ossddooooooossso.",
                "ossddoggggggodddso",
                "osddogppppppgoddso",
                "osddopkkkkkkpoddso",
                "osddopkkkkkkpoddso",
                "osddopkkkkkkpoddso",
                "oddsoopkkkkpoossdo",
                "odddooppppppoossdo",
                "oooooooooooooooooo"
            ),
            pal
        )
    }

    // --- 24x16 Pixelated Garden Pond (stepped shoreline, lily pads & pixel ripples — zero ovals!) ---
    val pixelPond: ImageBitmap by lazy {
        val pal = mapOf(
            'o' to argb(0xFF284733), // mossy shoreline outline
            's' to argb(0xFF8C7554), // dirt/stone bank
            'd' to argb(0xFF1F638A), // deep water edge
            'm' to argb(0xFF2E8EB8), // mid pond blue
            'l' to argb(0xFF69C9E8), // pixel ripple highlight
            'w' to argb(0xFFC2F5FF), // water glint
            'g' to argb(0xFF4CA844), // lily pad
            'h' to argb(0xFF8FE060), // lily pad highlight
            'p' to argb(0xFFFF9EC7), // lotus blossom
            'r' to argb(0xFF3E6E2D)  // reed tip
        )
        bakePixelGrid(
            listOf(
                "......oooooooooooo......",
                "....oossddddddddssoo....",
                "...osddmmmmmmmmmmddso...",
                "..osdmllmmmmmmmmmmdmso..",
                ".osdmwwmmdmmmmggmmmdmso.",
                ".osmmmmmmmmmmghhgmmmdso.",
                "osddmmmmmmlmmmgpgmmdmdso",
                "osdmggmmmmmwmmmmmmmmlmso",
                "osdmghgmmmmmmmmmmmmmmdso",
                ".osmmmmmmllmmmmmmmmmdso.",
                ".osdmwwmmmmmmmmmmllmdso.",
                "..osdmmmmmmmggmmmmddso..",
                "...osddmmmmghhgmmddso...",
                "....oossddddmmddssro....",
                "......ooossssssroo......",
                "..........oooo..r......."
            ),
            pal
        )
    }

    // --- 24x16 Jagged Pixelated Lava Pool (no smooth ovals!) ---
    val pixelLavaPool: ImageBitmap by lazy {
        val pal = mapOf(
            'o' to argb(0xFF240D0B), // basalt outline
            'k' to argb(0xFF472520), // dark cooled rock
            'r' to argb(0xFFB8291A), // deep crimson lava edge
            'f' to argb(0xFFFF6D1F), // molten orange
            'y' to argb(0xFFFFD84D), // hot yellow core
            'w' to argb(0xFFFFF8B0)  // bubble pop
        )
        bakePixelGrid(
            listOf(
                ".....ooooo...oooo.......",
                "...ookkkkokookkkkoo.....",
                "..okkrffffrrrrffkkko....",
                ".okkrffyfffffffyffrko...",
                ".okrffywffffffffyffrko..",
                "okkrffffffyfffffffkrrko.",
                "okrrfffyffffffffffyfrko.",
                "okrfffywwfffyyfffffrrko.",
                "okrffffyfffywwyffffrkko.",
                ".okrfffffffyfffrffrrko..",
                ".okkrfffrrffffyfffrko...",
                "..okkrrrrffffffrrkko....",
                "...ookkkrffrfrkkkko.....",
                ".....ooookkkkkoooo......",
                ".........ooooo.........."
            ),
            pal
        )
    }

    // --- 20x14 Pixelated Wooden Plank Bridge ---
    val pixelWoodBridge: ImageBitmap by lazy {
        val pal = mapOf(
            'o' to argb(0xFF2B180F),
            'd' to argb(0xFF6B3E23),
            'm' to argb(0xFF9C6034),
            'h' to argb(0xFFC98B56),
            'n' to argb(0xFF423836)
        )
        bakePixelGrid(
            listOf(
                "oooooooooooooooooooo",
                "ohddddddddddddddddho",
                "onmmmmmmmmmmmmmmmmno",
                "ohddddhddddhddddhdho",
                "ommmmmommmmommmmommo",
                "omhhhnomhhhnomhhhnmo",
                "ommmmmommmmommmmommo",
                "omdddnomdddnomdddnmo",
                "ommmmmommmmommmmommo",
                "omhhhnomhhhnomhhhnmo",
                "ohddddhddddhddddhdho",
                "onmmmmmmmmmmmmmmmmno",
                "oddddddddddddddddddo",
                "oooooooooooooooooooo"
            ),
            pal
        )
    }

    // --- 20x10 Pixelated Wooden Fence Run ---
    val pixelFenceRun: ImageBitmap by lazy {
        val pal = mapOf(
            'o' to argb(0xFF2B180F),
            'd' to argb(0xFF6B3E23),
            'm' to argb(0xFF9C6034),
            'h' to argb(0xFFC98B56),
            'g' to argb(0xFF4E9E36)
        )
        bakePixelGrid(
            listOf(
                "..oo.....oo.....oo..",
                ".ohho...ohho...ohho.",
                "oohhhoooohhhoooohhho",
                "ommmmmoommmmmoommmmo",
                ".oddo...oddo...oddo.",
                "oohhhoooohhhoooohhho",
                "oddddoooddddoooddddo",
                ".oddo...oddo...oddo.",
                "goddogo.oddogo.oddgg",
                ".oooo...oooo...oooo."
            ),
            pal
        )
    }
}
