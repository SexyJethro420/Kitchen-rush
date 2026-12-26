package com.example.game

import androidx.compose.ui.graphics.ImageBitmap

/**
 * 16x16 Stardew-style tiled terrains for all 5 story chapters:
 * garden (Picnic), rubbish (Back Alley), dining (Dining Room),
 * kitchen (5-Star Kitchen), and apocalypse (Age of Magik).
 */
object PixelBiomeTiles {

    fun tilesFor(themeId: String): List<ImageBitmap> = when (themeId) {
        "rubbish" -> rubbishTiles
        "dining" -> diningTiles
        "kitchen" -> kitchenTiles
        "apocalypse" -> apocalypseTiles
        "courtyard" -> PixelTilesAndProps.courtyardTiles
        "grill" -> PixelTilesAndProps.grillTiles
        else -> PixelTilesAndProps.meadowTiles
    }

    val rubbishTiles: List<ImageBitmap> by lazy {
        val pal = mapOf(
            'a' to argb(0xFF6B7069), 'b' to argb(0xFF5A5F59), 'c' to argb(0xFF7D827A),
            'm' to argb(0xFF4D6B44), 'd' to argb(0xFF3E423D), 'p' to argb(0xFF8F7E6A)
        )
        listOf(
            bakeTile(pal, "aaaabaaacaaaaaaa", "aaabaaabaaabaaaa", "acaaaaabaaaabaaa", "aaamabaaaaabaaaa", "aammmbaaaacaaaaa", "aaaabaaabaaabaaa", "aaaaaaadabaaaaaa", "aabaaacaaaaabaaa", "aaaaabaaaaabaaaa", "aaabaaabaaacaaaa", "acaaaaabaaaaaapa", "aaabaaaaabaaappa", "aaaaabaaabaaaaaa", "aabaaaaacaaabaaa", "aaaabaaabaaabaaa", "aaaaaaabaaaaaaaa"),
            bakeTile(pal, "bbbbabbbbbabbbbb", "bbaaaabbbbaaaabb", "bbabbbabbbbabbbb", "bbbbbdbbbbbabbbb", "bbaaaabbbbaaaabb", "bbabbbmbbbmabbbb", "bbbbbbmmmmmbbbbb", "bbbaaaabbbbaaaab", "bbbabbbbabbbabbb", "bbbaaaabbbbaaaab", "bbabbbdbbbbbabbb", "bbbaaaabbbbaaaab", "bbbappabbbbaaaab", "bbabbbabbbbabbbb", "bbbaaaabbbbaaaab", "bbbbabbbbbabbbbb")
        )
    }

    val diningTiles: List<ImageBitmap> by lazy {
        val pal = mapOf(
            'w' to argb(0xFFA86C3E), 'd' to argb(0xFF8C532B), 'h' to argb(0xFFC98B56),
            'o' to argb(0xFF5E341A), 'r' to argb(0xFFB5362E), 'g' to argb(0xFFFFD859)
        )
        listOf(
            bakeTile(pal, "oooooooooooooooo", "hwwwwwwwwwwwwwwd", "hwwdwwwwdwwwwwwd", "hwwwwwwwwwwwwwwd", "oooooooooooooooo", "hwwwwdwwwwwwdwwd", "hwwwwwwwwwwwwwwd", "hwwwwwwwwwwdwwwd", "oooooooooooooooo", "hwdwwwwwwwwwdwwd", "hwwwwwwwwwwwwwwd", "hwwwwdwwwwwwwwww", "oooooooooooooooo", "hwwwwwwdwwwwdwwd", "hwwwwwwwwwwwwwwd", "dddddddddddddddd"),
            bakeTile(pal, "oooooooooooooooo", "hwwwwwwwwwwwwwwd", "hwwwrrrrrrrwwwwd", "hwwrrgggggrrwwwd", "hwwrgwrrrwgrwwwd", "hwwrrgggggrrwwwd", "hwwwrrrrrrrwwwwd", "hwwwwwwwwwwwwwwd", "oooooooooooooooo", "hwwdwwwwwwwwwwdd", "hwwwwwwwwwwdwwwd", "hwwwwdwwwwwwwwwd", "oooooooooooooooo", "hwwwwwwdwwwwdwwd", "hwwwwwwwwwwwwwwd", "dddddddddddddddd")
        )
    }

    val kitchenTiles: List<ImageBitmap> by lazy {
        val pal = mapOf(
            'w' to argb(0xFFF2ECE1), 'q' to argb(0xFFDCD3C5), 's' to argb(0xFF7B8E9C),
            'd' to argb(0xFF5C6E7A), 'h' to argb(0xFFFFFFFF), 'o' to argb(0xFF474E54)
        )
        listOf(
            bakeTile(pal, "hwwwwwwwohhhhhhh", "wwwwwwwwosssssss", "wwwwwwwwosssddss", "wwwwwwwwosssssss", "wwwqqwwwosssssss", "wwwwwwwwosssssss", "wwwwwwwwosssddss", "ooooooooosssssss", "ssssssssowwwwwwq", "sssddsssowwwwwww", "ssssssssowwwwwww", "ssssssssowwqqwww", "ssssssssowwwwwww", "ssssssssowwwwwww", "ssssssssowwwwwww", "oooooooooooooooo"),
            bakeTile(pal, "ssssssssowwwwwww", "ssssssssowwhhwww", "sssddsssowwwwwww", "ssssssssowwwwwww", "ssssssssowwqqwww", "ssssssssowwwwwww", "ssssssssowwwwwww", "oooooooooooooooo", "hwwwwwwwosssssss", "wwwwwwwwosssssss", "wwwqqwwwosssddss", "wwwwwwwwosssssss", "wwwwwwwwosssssss", "wwwwwwwwosssssss", "wwwwwwwwosssddss", "oooooooooooooooo")
        )
    }

    val apocalypseTiles: List<ImageBitmap> by lazy {
        val pal = mapOf(
            'a' to argb(0xFF3A2847), 'b' to argb(0xFF2B1C36), 'c' to argb(0xFF4D355E),
            'r' to argb(0xFF9C36D9), 'g' to argb(0xFF5AF2E0), 'o' to argb(0xFF1A0F24)
        )
        listOf(
            bakeTile(pal, "aaaabaaacaaaaaaa", "aaabaaabaaabaaaa", "acaaaaabaaaabaaa", "aaaoabaaaaabaaaa", "aaaoobaaaacaaaaa", "aaaabaaabaaabaaa", "aaaaaaarrrraaaaa", "aabaaacaaaraabaa", "aaaaabaaaarbaaaa", "aaabaaabaaacaaaa", "acaaaaabaaaaagaa", "aaabaaaaabaaagga", "aaaaabaaabaaaaaa", "aabaaaaacaaabaaa", "aaaabaaabaaabaaa", "aaaaaaabaaaaaaaa"),
            bakeTile(pal, "bbbbabbbbbabbbbb", "bbaaaabbbbaaaabb", "bbabbbabbbbabbbb", "bbbbbobbbrbabbbb", "bbaaaabbbrraaabb", "bbabbbabbbrabbbb", "bbbbbbabrrbbbbbb", "bbbaaaabbbbaaaab", "bbbabbbbabbbabbb", "bbbaaaabbbbaaaab", "bbabbbobbbbbabbb", "bbbaaaabbbbaaaab", "bbbarrrbbbbaaaab", "bbabbbabbbbabbbb", "bbbaaaabbbbaaaab", "bbbbabbbbbabbbbb")
        )
    }

    private fun bakeTile(pal: Map<Char, Int>, vararg rows: String): ImageBitmap =
        bakePixelGrid(rows.toList(), pal)
}
