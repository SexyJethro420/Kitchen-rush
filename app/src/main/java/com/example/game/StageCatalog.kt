package com.example.game

/**
 * 25 unique landscape campaign maps across 5 story Acts (5 Stages each):
 * - Act 1: Stage 1–5  (Garden Picnic, "garden") — Stage 5 Boss (12 waves)
 * - Act 2: Stage 1–5  (Back Alley Rubbish with Sue, "rubbish") — Stage 5 Boss (12 waves)
 * - Act 3: Stage 1–5  (Dining Room, "dining") — Stage 5 Boss (12 waves)
 * - Act 4: Stage 1–5  (5-Star Kitchen with Sous Chef Sue, "kitchen") — Stage 5 Boss (12 waves)
 * - Act 5: Stage 1–5  (Age of Magik / Apocalypse, "apocalypse") — Stage 5 Final Boss (12 waves)
 *
 * Plus 3 giant Endless Mode maps (unlocked after beating Act 5: Stage 5) with much longer tracks
 * and 15–16 tower pads each!
 */
object StageCatalog {

    const val ACT_1 = "Act 1 • Garden Picnic"
    const val ACT_2 = "Act 2 • Back Alley Rubbish"
    const val ACT_3 = "Act 3 • Dining Room"
    const val ACT_4 = "Act 4 • 5-Star Kitchen"
    const val ACT_5 = "Act 5 • Age of Magik"
    const val ENDLESS_CHAPTER = "Endless Mode • Giant Maps"

    val allStages: List<StageDefinition> = listOf(
        // ==================== ACT 1: GARDEN / PICNIC (Stage 1–5) ====================
        makeStage(
            index = 1, id = "bug_pantry", name = "Act 1: Stage 1", subtitle = "Bug Pantry • Ants & Flies",
            themeId = "garden", chapter = ACT_1, archetype = StageThemeArchetype.BUGS, startGold = 290, hpMult = 0.95f, spdMult = 0.96f, cigWin = 20,
            rawPaths = listOf(listOf(Vec2(0.06f, 0.24f), Vec2(0.24f, 0.22f), Vec2(0.32f, 0.62f), Vec2(0.54f, 0.68f), Vec2(0.66f, 0.28f), Vec2(0.84f, 0.34f), Vec2(0.93f, 0.66f))),
            pads = listOf(Vec2(0.18f, 0.38f), Vec2(0.43f, 0.50f), Vec2(0.56f, 0.44f), Vec2(0.76f, 0.48f), Vec2(0.22f, 0.72f), Vec2(0.78f, 0.20f)),
            landmarks = listOf(MapLandmark(LandmarkKind.POND, Vec2(0.46f, 0.20f), 0.95f), MapLandmark(LandmarkKind.OAK_TREE, Vec2(0.10f, 0.74f), 0.95f), MapLandmark(LandmarkKind.FLOWER_PATCH, Vec2(0.90f, 0.20f), 0.9f))
        ),
        makeStage(
            index = 2, id = "hedge_meadow", name = "Act 1: Stage 2", subtitle = "Hedge Meadow • Mice & Bats",
            themeId = "garden", chapter = ACT_1, archetype = StageThemeArchetype.RODENTS, startGold = 310, hpMult = 1.04f, spdMult = 1.0f, cigWin = 24,
            rawPaths = listOf(listOf(Vec2(0.06f, 0.72f), Vec2(0.22f, 0.72f), Vec2(0.26f, 0.24f), Vec2(0.50f, 0.20f), Vec2(0.72f, 0.28f), Vec2(0.66f, 0.68f), Vec2(0.93f, 0.66f))),
            pads = listOf(Vec2(0.16f, 0.52f), Vec2(0.38f, 0.36f), Vec2(0.56f, 0.42f), Vec2(0.48f, 0.70f), Vec2(0.80f, 0.50f), Vec2(0.82f, 0.22f)),
            landmarks = listOf(MapLandmark(LandmarkKind.FLOWER_PATCH, Vec2(0.48f, 0.52f), 0.95f), MapLandmark(LandmarkKind.OAK_TREE, Vec2(0.12f, 0.22f), 0.95f))
        ),
        makeStage(
            index = 3, id = "bakery_blanket", name = "Act 1: Stage 3", subtitle = "Picnic Crossroads • Pastries",
            themeId = "garden", chapter = ACT_1, archetype = StageThemeArchetype.PASTRY, startGold = 340, hpMult = 1.10f, spdMult = 1.02f, cigWin = 28,
            rawPaths = listOf(
                listOf(Vec2(0.06f, 0.22f), Vec2(0.28f, 0.26f), Vec2(0.44f, 0.48f), Vec2(0.68f, 0.48f), Vec2(0.93f, 0.48f)),
                listOf(Vec2(0.06f, 0.76f), Vec2(0.28f, 0.70f), Vec2(0.44f, 0.48f), Vec2(0.68f, 0.48f), Vec2(0.93f, 0.48f))
            ),
            pads = listOf(Vec2(0.24f, 0.48f), Vec2(0.38f, 0.24f), Vec2(0.38f, 0.72f), Vec2(0.58f, 0.30f), Vec2(0.58f, 0.66f), Vec2(0.79f, 0.32f), Vec2(0.79f, 0.64f)),
            landmarks = listOf(MapLandmark(LandmarkKind.FLOWER_PATCH, Vec2(0.15f, 0.48f), 1.0f), MapLandmark(LandmarkKind.OAK_TREE, Vec2(0.86f, 0.20f), 0.9f))
        ),
        makeStage(
            index = 4, id = "herb_switchback", name = "Act 1: Stage 4", subtitle = "Herb Switchback • 3 Hairpins",
            themeId = "garden", chapter = ACT_1, archetype = StageThemeArchetype.BUGS, startGold = 365, hpMult = 1.16f, spdMult = 1.03f, cigWin = 30,
            rawPaths = listOf(listOf(
                Vec2(0.06f, 0.20f), Vec2(0.36f, 0.20f), Vec2(0.44f, 0.42f), Vec2(0.20f, 0.50f),
                Vec2(0.18f, 0.74f), Vec2(0.56f, 0.74f), Vec2(0.60f, 0.24f), Vec2(0.84f, 0.24f),
                Vec2(0.82f, 0.64f), Vec2(0.94f, 0.70f)
            )),
            pads = listOf(Vec2(0.28f, 0.34f), Vec2(0.34f, 0.60f), Vec2(0.50f, 0.56f), Vec2(0.49f, 0.26f), Vec2(0.72f, 0.39f), Vec2(0.71f, 0.62f), Vec2(0.90f, 0.42f)),
            landmarks = listOf(MapLandmark(LandmarkKind.POND, Vec2(0.12f, 0.38f), 0.85f), MapLandmark(LandmarkKind.STUMP_HERBS, Vec2(0.72f, 0.16f), 0.9f))
        ),
        makeStage(
            index = 5, id = "queens_picnic", name = "Act 1: Stage 5", subtitle = "BOSS • Queen's Picnic • 12 Waves",
            themeId = "garden", chapter = ACT_1, archetype = StageThemeArchetype.BOSS_GAUNTLET, startGold = 460, hpMult = 1.22f, spdMult = 1.04f, cigWin = 55, isBoss = true,
            rawPaths = listOf(listOf(
                Vec2(0.06f, 0.20f), Vec2(0.24f, 0.18f), Vec2(0.26f, 0.74f), Vec2(0.46f, 0.74f),
                Vec2(0.48f, 0.20f), Vec2(0.70f, 0.20f), Vec2(0.70f, 0.72f), Vec2(0.93f, 0.70f)
            )),
            pads = listOf(Vec2(0.15f, 0.46f), Vec2(0.36f, 0.48f), Vec2(0.36f, 0.26f), Vec2(0.59f, 0.44f), Vec2(0.59f, 0.66f), Vec2(0.81f, 0.48f), Vec2(0.84f, 0.24f)),
            landmarks = listOf(MapLandmark(LandmarkKind.POND, Vec2(0.12f, 0.74f), 0.85f), MapLandmark(LandmarkKind.OAK_TREE, Vec2(0.88f, 0.18f), 0.9f))
        ),

        // ==================== ACT 2: DOMESTIC RUBBISH AREA (Stage 1–5) ====================
        makeStage(
            index = 6, id = "bin_alley", name = "Act 2: Stage 1", subtitle = "Bin Alley • Sue's First Shift",
            themeId = "rubbish", chapter = ACT_2, archetype = StageThemeArchetype.RODENTS, startGold = 390, hpMult = 1.26f, spdMult = 1.05f, cigWin = 34,
            rawPaths = listOf(
                listOf(Vec2(0.06f, 0.48f), Vec2(0.24f, 0.48f), Vec2(0.36f, 0.22f), Vec2(0.58f, 0.34f), Vec2(0.74f, 0.18f), Vec2(0.93f, 0.24f)),
                listOf(Vec2(0.06f, 0.48f), Vec2(0.24f, 0.48f), Vec2(0.36f, 0.74f), Vec2(0.58f, 0.62f), Vec2(0.74f, 0.76f), Vec2(0.93f, 0.70f))
            ),
            pads = listOf(Vec2(0.18f, 0.30f), Vec2(0.18f, 0.66f), Vec2(0.46f, 0.48f), Vec2(0.62f, 0.18f), Vec2(0.62f, 0.78f), Vec2(0.76f, 0.48f), Vec2(0.86f, 0.38f)),
            landmarks = listOf(MapLandmark(LandmarkKind.CRATE_STACK, Vec2(0.34f, 0.48f), 0.9f), MapLandmark(LandmarkKind.PINE_TREE, Vec2(0.90f, 0.50f), 0.85f))
        ),
        makeStage(
            index = 7, id = "compost_maze", name = "Act 2: Stage 2", subtitle = "Compost Maze • Alley Bugs",
            themeId = "rubbish", chapter = ACT_2, archetype = StageThemeArchetype.BUGS, startGold = 405, hpMult = 1.30f, spdMult = 1.06f, cigWin = 36,
            rawPaths = listOf(listOf(
                Vec2(0.06f, 0.76f), Vec2(0.22f, 0.76f), Vec2(0.20f, 0.20f), Vec2(0.42f, 0.20f),
                Vec2(0.40f, 0.74f), Vec2(0.62f, 0.74f), Vec2(0.62f, 0.20f), Vec2(0.84f, 0.20f),
                Vec2(0.84f, 0.66f), Vec2(0.94f, 0.66f)
            )),
            pads = listOf(Vec2(0.11f, 0.48f), Vec2(0.31f, 0.46f), Vec2(0.51f, 0.46f), Vec2(0.73f, 0.46f), Vec2(0.30f, 0.72f), Vec2(0.73f, 0.26f), Vec2(0.89f, 0.42f)),
            landmarks = listOf(MapLandmark(LandmarkKind.CRATE_STACK, Vec2(0.50f, 0.22f), 0.9f), MapLandmark(LandmarkKind.STONE_WELL, Vec2(0.10f, 0.20f), 0.85f))
        ),
        makeStage(
            index = 8, id = "recycling_cross", name = "Act 2: Stage 3", subtitle = "Crate Crossing • 2x2 X-Lane",
            themeId = "rubbish", chapter = ACT_2, archetype = StageThemeArchetype.MIXED_RAID, startGold = 420, hpMult = 1.34f, spdMult = 1.07f, cigWin = 38,
            rawPaths = listOf(
                listOf(Vec2(0.06f, 0.20f), Vec2(0.28f, 0.22f), Vec2(0.48f, 0.48f), Vec2(0.72f, 0.72f), Vec2(0.93f, 0.72f)),
                listOf(Vec2(0.06f, 0.76f), Vec2(0.28f, 0.72f), Vec2(0.48f, 0.48f), Vec2(0.72f, 0.24f), Vec2(0.93f, 0.24f))
            ),
            pads = listOf(Vec2(0.30f, 0.48f), Vec2(0.48f, 0.26f), Vec2(0.48f, 0.70f), Vec2(0.66f, 0.48f), Vec2(0.20f, 0.34f), Vec2(0.20f, 0.62f), Vec2(0.82f, 0.38f), Vec2(0.82f, 0.60f)),
            landmarks = listOf(MapLandmark(LandmarkKind.WOOD_BRIDGE, Vec2(0.48f, 0.48f), 0.9f), MapLandmark(LandmarkKind.CRATE_STACK, Vec2(0.86f, 0.48f), 0.8f))
        ),
        makeStage(
            index = 9, id = "dumpster_spiral", name = "Act 2: Stage 4", subtitle = "Skip Spiral • Trash Bandits",
            themeId = "rubbish", chapter = ACT_2, archetype = StageThemeArchetype.RODENTS, startGold = 435, hpMult = 1.38f, spdMult = 1.08f, cigWin = 42,
            rawPaths = listOf(listOf(
                Vec2(0.06f, 0.18f), Vec2(0.86f, 0.18f), Vec2(0.88f, 0.76f), Vec2(0.18f, 0.76f),
                Vec2(0.18f, 0.34f), Vec2(0.68f, 0.34f), Vec2(0.68f, 0.58f), Vec2(0.38f, 0.58f),
                Vec2(0.46f, 0.46f), Vec2(0.94f, 0.46f)
            )),
            pads = listOf(Vec2(0.30f, 0.26f), Vec2(0.54f, 0.26f), Vec2(0.78f, 0.46f), Vec2(0.54f, 0.67f), Vec2(0.28f, 0.46f), Vec2(0.30f, 0.66f), Vec2(0.78f, 0.26f)),
            landmarks = listOf(MapLandmark(LandmarkKind.CRATE_STACK, Vec2(0.10f, 0.56f), 0.8f), MapLandmark(LandmarkKind.SIGNPOST, Vec2(0.82f, 0.66f), 0.85f))
        ),
        makeStage(
            index = 10, id = "rat_king_alley", name = "Act 2: Stage 5", subtitle = "BOSS • Rat King's Skip • 12 Waves",
            themeId = "rubbish", chapter = ACT_2, archetype = StageThemeArchetype.BOSS_GAUNTLET, startGold = 520, hpMult = 1.44f, spdMult = 1.09f, cigWin = 68, isBoss = true,
            rawPaths = listOf(
                listOf(Vec2(0.06f, 0.22f), Vec2(0.26f, 0.18f), Vec2(0.34f, 0.56f), Vec2(0.56f, 0.74f), Vec2(0.74f, 0.34f), Vec2(0.93f, 0.22f)),
                listOf(Vec2(0.06f, 0.74f), Vec2(0.26f, 0.76f), Vec2(0.38f, 0.34f), Vec2(0.58f, 0.20f), Vec2(0.76f, 0.64f), Vec2(0.93f, 0.72f))
            ),
            pads = listOf(Vec2(0.20f, 0.48f), Vec2(0.46f, 0.48f), Vec2(0.56f, 0.34f), Vec2(0.56f, 0.62f), Vec2(0.69f, 0.48f), Vec2(0.82f, 0.34f), Vec2(0.82f, 0.60f), Vec2(0.36f, 0.18f)),
            landmarks = listOf(MapLandmark(LandmarkKind.STONE_WELL, Vec2(0.14f, 0.48f), 0.75f), MapLandmark(LandmarkKind.CRATE_STACK, Vec2(0.90f, 0.48f), 0.85f))
        ),

        // ==================== ACT 3: DINING ROOM (Stage 1–5) ====================
        makeStage(
            index = 11, id = "booth_canyon", name = "Act 3: Stage 1", subtitle = "Table Four Run • M-Curve",
            themeId = "dining", chapter = ACT_3, archetype = StageThemeArchetype.BUGS, startGold = 455, hpMult = 1.48f, spdMult = 1.10f, cigWin = 44,
            rawPaths = listOf(listOf(
                Vec2(0.06f, 0.74f), Vec2(0.18f, 0.20f), Vec2(0.34f, 0.72f), Vec2(0.50f, 0.20f),
                Vec2(0.66f, 0.72f), Vec2(0.82f, 0.20f), Vec2(0.93f, 0.72f)
            )),
            pads = listOf(Vec2(0.19f, 0.48f), Vec2(0.34f, 0.44f), Vec2(0.50f, 0.48f), Vec2(0.66f, 0.44f), Vec2(0.81f, 0.48f), Vec2(0.34f, 0.22f), Vec2(0.66f, 0.22f)),
            landmarks = listOf(MapLandmark(LandmarkKind.CRATE_STACK, Vec2(0.50f, 0.76f), 0.8f), MapLandmark(LandmarkKind.SIGNPOST, Vec2(0.10f, 0.24f), 0.8f))
        ),
        makeStage(
            index = 12, id = "velvet_aisles", name = "Act 3: Stage 2", subtitle = "Velvet Aisles • Zig-Zag",
            themeId = "dining", chapter = ACT_3, archetype = StageThemeArchetype.PASTRY, startGold = 475, hpMult = 1.54f, spdMult = 1.11f, cigWin = 46,
            rawPaths = listOf(
                listOf(Vec2(0.06f, 0.20f), Vec2(0.32f, 0.20f), Vec2(0.32f, 0.42f), Vec2(0.66f, 0.42f), Vec2(0.76f, 0.26f), Vec2(0.93f, 0.48f)),
                listOf(Vec2(0.06f, 0.76f), Vec2(0.32f, 0.76f), Vec2(0.32f, 0.56f), Vec2(0.66f, 0.56f), Vec2(0.76f, 0.72f), Vec2(0.93f, 0.48f))
            ),
            pads = listOf(Vec2(0.20f, 0.34f), Vec2(0.20f, 0.64f), Vec2(0.46f, 0.28f), Vec2(0.46f, 0.68f), Vec2(0.62f, 0.28f), Vec2(0.62f, 0.68f), Vec2(0.80f, 0.48f)),
            landmarks = listOf(MapLandmark(LandmarkKind.CRATE_STACK, Vec2(0.50f, 0.48f), 0.7f), MapLandmark(LandmarkKind.FLOWER_PATCH, Vec2(0.90f, 0.22f), 0.8f))
        ),
        makeStage(
            index = 13, id = "chandelier_loop", name = "Act 3: Stage 3", subtitle = "Chandelier Loop • Heavy Tanks",
            themeId = "dining", chapter = ACT_3, archetype = StageThemeArchetype.MIXED_RAID, startGold = 495, hpMult = 1.58f, spdMult = 1.11f, cigWin = 48,
            rawPaths = listOf(listOf(
                Vec2(0.06f, 0.20f), Vec2(0.24f, 0.76f), Vec2(0.38f, 0.76f), Vec2(0.30f, 0.20f),
                Vec2(0.56f, 0.20f), Vec2(0.52f, 0.76f), Vec2(0.74f, 0.76f), Vec2(0.74f, 0.24f),
                Vec2(0.93f, 0.28f)
            )),
            pads = listOf(Vec2(0.16f, 0.48f), Vec2(0.43f, 0.46f), Vec2(0.63f, 0.48f), Vec2(0.84f, 0.48f), Vec2(0.42f, 0.28f), Vec2(0.63f, 0.66f), Vec2(0.22f, 0.22f)),
            landmarks = listOf(MapLandmark(LandmarkKind.FLOWER_PATCH, Vec2(0.12f, 0.74f), 0.8f), MapLandmark(LandmarkKind.CRATE_STACK, Vec2(0.88f, 0.72f), 0.8f))
        ),
        makeStage(
            index = 14, id = "buffet_doors", name = "Act 3: Stage 4", subtitle = "Twin Buffet • 2 Spawns & Doors",
            themeId = "dining", chapter = ACT_3, archetype = StageThemeArchetype.RODENTS, startGold = 515, hpMult = 1.62f, spdMult = 1.12f, cigWin = 52,
            rawPaths = listOf(
                listOf(Vec2(0.06f, 0.20f), Vec2(0.26f, 0.36f), Vec2(0.44f, 0.18f), Vec2(0.64f, 0.38f), Vec2(0.80f, 0.20f), Vec2(0.93f, 0.26f)),
                listOf(Vec2(0.06f, 0.74f), Vec2(0.26f, 0.58f), Vec2(0.44f, 0.76f), Vec2(0.64f, 0.56f), Vec2(0.80f, 0.74f), Vec2(0.93f, 0.68f))
            ),
            pads = listOf(Vec2(0.24f, 0.20f), Vec2(0.24f, 0.74f), Vec2(0.44f, 0.38f), Vec2(0.44f, 0.58f), Vec2(0.64f, 0.20f), Vec2(0.64f, 0.74f), Vec2(0.80f, 0.48f)),
            landmarks = listOf(MapLandmark(LandmarkKind.FLOWER_PATCH, Vec2(0.14f, 0.48f), 0.8f), MapLandmark(LandmarkKind.SIGNPOST, Vec2(0.54f, 0.48f), 0.7f))
        ),
        makeStage(
            index = 15, id = "banquet_siege", name = "Act 3: Stage 5", subtitle = "BOSS • Banquet Siege • 12 Waves",
            themeId = "dining", chapter = ACT_3, archetype = StageThemeArchetype.BOSS_GAUNTLET, startGold = 580, hpMult = 1.70f, spdMult = 1.13f, cigWin = 82, isBoss = true,
            rawPaths = listOf(
                listOf(Vec2(0.06f, 0.18f), Vec2(0.32f, 0.18f), Vec2(0.28f, 0.56f), Vec2(0.54f, 0.74f), Vec2(0.64f, 0.24f), Vec2(0.82f, 0.24f), Vec2(0.93f, 0.48f)),
                listOf(Vec2(0.06f, 0.76f), Vec2(0.32f, 0.76f), Vec2(0.42f, 0.36f), Vec2(0.58f, 0.20f), Vec2(0.74f, 0.72f), Vec2(0.86f, 0.66f), Vec2(0.93f, 0.48f))
            ),
            pads = listOf(Vec2(0.18f, 0.46f), Vec2(0.36f, 0.58f), Vec2(0.48f, 0.48f), Vec2(0.52f, 0.26f), Vec2(0.66f, 0.48f), Vec2(0.74f, 0.36f), Vec2(0.74f, 0.58f), Vec2(0.85f, 0.40f)),
            landmarks = listOf(MapLandmark(LandmarkKind.FLOWER_PATCH, Vec2(0.12f, 0.34f), 0.75f), MapLandmark(LandmarkKind.FLOWER_PATCH, Vec2(0.12f, 0.62f), 0.75f))
        ),

        // ==================== ACT 4: 5-STAR KITCHEN (Stage 1–5) ====================
        makeStage(
            index = 16, id = "marble_island", name = "Act 4: Stage 1", subtitle = "Marble Island • Twin Loop",
            themeId = "kitchen", chapter = ACT_4, archetype = StageThemeArchetype.MIXED_RAID, startGold = 560, hpMult = 1.76f, spdMult = 1.14f, cigWin = 58,
            rawPaths = listOf(
                listOf(Vec2(0.06f, 0.22f), Vec2(0.28f, 0.22f), Vec2(0.28f, 0.42f), Vec2(0.68f, 0.42f), Vec2(0.78f, 0.22f), Vec2(0.93f, 0.22f)),
                listOf(Vec2(0.06f, 0.74f), Vec2(0.28f, 0.74f), Vec2(0.28f, 0.56f), Vec2(0.68f, 0.56f), Vec2(0.78f, 0.74f), Vec2(0.93f, 0.74f))
            ),
            pads = listOf(Vec2(0.18f, 0.48f), Vec2(0.42f, 0.28f), Vec2(0.42f, 0.68f), Vec2(0.58f, 0.28f), Vec2(0.58f, 0.68f), Vec2(0.84f, 0.48f), Vec2(0.74f, 0.48f)),
            landmarks = listOf(MapLandmark(LandmarkKind.CRATE_STACK, Vec2(0.48f, 0.48f), 0.72f))
        ),
        makeStage(
            index = 17, id = "spice_vault", name = "Act 4: Stage 2", subtitle = "Spice Vault • Flying Serpent",
            themeId = "kitchen", chapter = ACT_4, archetype = StageThemeArchetype.BUGS, startGold = 580, hpMult = 1.82f, spdMult = 1.14f, cigWin = 62,
            rawPaths = listOf(listOf(
                Vec2(0.06f, 0.20f), Vec2(0.88f, 0.20f), Vec2(0.88f, 0.38f), Vec2(0.16f, 0.38f),
                Vec2(0.16f, 0.58f), Vec2(0.86f, 0.58f), Vec2(0.86f, 0.76f), Vec2(0.94f, 0.76f)
            )),
            pads = listOf(Vec2(0.30f, 0.29f), Vec2(0.56f, 0.29f), Vec2(0.74f, 0.29f), Vec2(0.32f, 0.48f), Vec2(0.58f, 0.48f), Vec2(0.72f, 0.67f), Vec2(0.42f, 0.67f)),
            landmarks = listOf(MapLandmark(LandmarkKind.STUMP_HERBS, Vec2(0.14f, 0.74f), 0.85f))
        ),
        makeStage(
            index = 18, id = "cutlery_cross", name = "Act 4: Stage 3", subtitle = "Cutlery Helix • 2x2 Helix",
            themeId = "kitchen", chapter = ACT_4, archetype = StageThemeArchetype.MIXED_RAID, startGold = 600, hpMult = 1.88f, spdMult = 1.15f, cigWin = 65,
            rawPaths = listOf(
                listOf(Vec2(0.06f, 0.20f), Vec2(0.22f, 0.74f), Vec2(0.38f, 0.20f), Vec2(0.54f, 0.74f), Vec2(0.70f, 0.20f), Vec2(0.86f, 0.72f), Vec2(0.94f, 0.70f)),
                listOf(Vec2(0.06f, 0.74f), Vec2(0.22f, 0.20f), Vec2(0.38f, 0.74f), Vec2(0.54f, 0.20f), Vec2(0.70f, 0.74f), Vec2(0.86f, 0.22f), Vec2(0.94f, 0.24f))
            ),
            pads = listOf(Vec2(0.14f, 0.46f), Vec2(0.30f, 0.46f), Vec2(0.46f, 0.46f), Vec2(0.62f, 0.46f), Vec2(0.78f, 0.46f), Vec2(0.54f, 0.30f), Vec2(0.54f, 0.62f), Vec2(0.88f, 0.46f)),
            landmarks = listOf(MapLandmark(LandmarkKind.CRATE_STACK, Vec2(0.30f, 0.20f), 0.7f), MapLandmark(LandmarkKind.CRATE_STACK, Vec2(0.70f, 0.76f), 0.7f))
        ),
        makeStage(
            index = 19, id = "copper_range", name = "Act 4: Stage 4", subtitle = "Copper Range • Tight Coils",
            themeId = "kitchen", chapter = ACT_4, archetype = StageThemeArchetype.PASTRY, startGold = 620, hpMult = 1.94f, spdMult = 1.15f, cigWin = 68,
            rawPaths = listOf(listOf(
                Vec2(0.06f, 0.74f), Vec2(0.20f, 0.20f), Vec2(0.36f, 0.20f), Vec2(0.36f, 0.76f),
                Vec2(0.54f, 0.76f), Vec2(0.54f, 0.20f), Vec2(0.72f, 0.20f), Vec2(0.72f, 0.76f),
                Vec2(0.93f, 0.62f)
            )),
            pads = listOf(Vec2(0.28f, 0.46f), Vec2(0.45f, 0.46f), Vec2(0.63f, 0.46f), Vec2(0.81f, 0.42f), Vec2(0.14f, 0.34f), Vec2(0.45f, 0.26f), Vec2(0.63f, 0.66f), Vec2(0.84f, 0.68f)),
            landmarks = listOf(MapLandmark(LandmarkKind.STONE_WELL, Vec2(0.14f, 0.78f), 0.65f))
        ),
        makeStage(
            index = 20, id = "five_star_showdown", name = "Act 4: Stage 5", subtitle = "BOSS • 5-Star Peak • 12 Waves",
            themeId = "kitchen", chapter = ACT_4, archetype = StageThemeArchetype.BOSS_GAUNTLET, startGold = 690, hpMult = 2.02f, spdMult = 1.16f, cigWin = 95, isBoss = true,
            rawPaths = listOf(
                listOf(Vec2(0.06f, 0.20f), Vec2(0.30f, 0.18f), Vec2(0.24f, 0.54f), Vec2(0.52f, 0.76f), Vec2(0.66f, 0.22f), Vec2(0.86f, 0.26f), Vec2(0.93f, 0.48f)),
                listOf(Vec2(0.06f, 0.74f), Vec2(0.30f, 0.76f), Vec2(0.40f, 0.34f), Vec2(0.60f, 0.18f), Vec2(0.76f, 0.74f), Vec2(0.88f, 0.64f), Vec2(0.93f, 0.48f))
            ),
            pads = listOf(Vec2(0.18f, 0.46f), Vec2(0.34f, 0.60f), Vec2(0.48f, 0.48f), Vec2(0.50f, 0.26f), Vec2(0.66f, 0.48f), Vec2(0.74f, 0.34f), Vec2(0.74f, 0.60f), Vec2(0.86f, 0.40f)),
            landmarks = listOf(MapLandmark(LandmarkKind.FLOWER_PATCH, Vec2(0.10f, 0.46f), 0.7f))
        ),

        // ==================== ACT 5: AGE OF MAGIK (Stage 1–5) ====================
        makeStage(
            index = 21, id = "sous_uprising", name = "Act 5: Stage 1", subtitle = "Dark Wizard • Sous Rift",
            themeId = "apocalypse", chapter = ACT_5, archetype = StageThemeArchetype.MIXED_RAID, startGold = 680, hpMult = 2.10f, spdMult = 1.17f, cigWin = 75,
            rawPaths = listOf(
                listOf(Vec2(0.06f, 0.22f), Vec2(0.28f, 0.66f), Vec2(0.50f, 0.22f), Vec2(0.72f, 0.66f), Vec2(0.93f, 0.48f)),
                listOf(Vec2(0.06f, 0.74f), Vec2(0.28f, 0.30f), Vec2(0.50f, 0.74f), Vec2(0.72f, 0.30f), Vec2(0.93f, 0.48f))
            ),
            pads = listOf(Vec2(0.18f, 0.48f), Vec2(0.39f, 0.48f), Vec2(0.61f, 0.48f), Vec2(0.81f, 0.48f), Vec2(0.39f, 0.24f), Vec2(0.61f, 0.72f), Vec2(0.76f, 0.22f), Vec2(0.24f, 0.72f)),
            landmarks = listOf(MapLandmark(LandmarkKind.EMBER_ROCK, Vec2(0.12f, 0.38f), 0.8f), MapLandmark(LandmarkKind.LAVA_POOL, Vec2(0.88f, 0.74f), 0.75f))
        ),
        makeStage(
            index = 22, id = "purple_rift", name = "Act 5: Stage 2", subtitle = "Purple Rift • Arcane Spiral",
            themeId = "apocalypse", chapter = ACT_5, archetype = StageThemeArchetype.BUGS, startGold = 700, hpMult = 2.18f, spdMult = 1.18f, cigWin = 78,
            rawPaths = listOf(listOf(
                Vec2(0.06f, 0.18f), Vec2(0.86f, 0.18f), Vec2(0.90f, 0.76f), Vec2(0.14f, 0.76f),
                Vec2(0.16f, 0.34f), Vec2(0.74f, 0.34f), Vec2(0.74f, 0.60f), Vec2(0.32f, 0.60f),
                Vec2(0.34f, 0.46f), Vec2(0.94f, 0.46f)
            )),
            pads = listOf(Vec2(0.28f, 0.26f), Vec2(0.54f, 0.26f), Vec2(0.80f, 0.46f), Vec2(0.54f, 0.68f), Vec2(0.24f, 0.46f), Vec2(0.26f, 0.68f), Vec2(0.80f, 0.26f), Vec2(0.60f, 0.48f)),
            landmarks = listOf(MapLandmark(LandmarkKind.EMBER_ROCK, Vec2(0.46f, 0.46f), 0.75f))
        ),
        makeStage(
            index = 23, id = "obsidian_pantry", name = "Act 5: Stage 3", subtitle = "Obsidian Pantry • Dark Run",
            themeId = "apocalypse", chapter = ACT_5, archetype = StageThemeArchetype.RODENTS, startGold = 720, hpMult = 2.26f, spdMult = 1.19f, cigWin = 82,
            rawPaths = listOf(
                listOf(Vec2(0.06f, 0.20f), Vec2(0.28f, 0.20f), Vec2(0.28f, 0.46f), Vec2(0.58f, 0.20f), Vec2(0.74f, 0.48f), Vec2(0.93f, 0.24f)),
                listOf(Vec2(0.06f, 0.76f), Vec2(0.28f, 0.76f), Vec2(0.28f, 0.50f), Vec2(0.58f, 0.76f), Vec2(0.74f, 0.48f), Vec2(0.93f, 0.72f))
            ),
            pads = listOf(Vec2(0.18f, 0.34f), Vec2(0.18f, 0.62f), Vec2(0.44f, 0.34f), Vec2(0.44f, 0.62f), Vec2(0.60f, 0.48f), Vec2(0.80f, 0.34f), Vec2(0.80f, 0.62f), Vec2(0.88f, 0.48f)),
            landmarks = listOf(MapLandmark(LandmarkKind.LAVA_POOL, Vec2(0.50f, 0.48f), 0.65f))
        ),
        makeStage(
            index = 24, id = "legion_gauntlet", name = "Act 5: Stage 4", subtitle = "Sous Legion Gate • Switchback",
            themeId = "apocalypse", chapter = ACT_5, archetype = StageThemeArchetype.PASTRY, startGold = 760, hpMult = 2.34f, spdMult = 1.20f, cigWin = 88,
            rawPaths = listOf(listOf(
                Vec2(0.06f, 0.76f), Vec2(0.20f, 0.20f), Vec2(0.32f, 0.20f), Vec2(0.26f, 0.76f),
                Vec2(0.46f, 0.76f), Vec2(0.44f, 0.20f), Vec2(0.64f, 0.20f), Vec2(0.60f, 0.76f),
                Vec2(0.80f, 0.76f), Vec2(0.80f, 0.24f), Vec2(0.94f, 0.48f)
            )),
            pads = listOf(Vec2(0.14f, 0.48f), Vec2(0.35f, 0.48f), Vec2(0.53f, 0.48f), Vec2(0.70f, 0.48f), Vec2(0.88f, 0.36f), Vec2(0.88f, 0.62f), Vec2(0.44f, 0.32f), Vec2(0.60f, 0.64f)),
            landmarks = listOf(MapLandmark(LandmarkKind.EMBER_ROCK, Vec2(0.14f, 0.22f), 0.75f), MapLandmark(LandmarkKind.LAVA_POOL, Vec2(0.74f, 0.22f), 0.7f))
        ),
        makeStage(
            index = 25, id = "chrono_mixer", name = "Act 5: Stage 5", subtitle = "FINAL BOSS • Chrono-Mixer • Sue!",
            themeId = "apocalypse", chapter = ACT_5, archetype = StageThemeArchetype.BOSS_GAUNTLET, startGold = 880, hpMult = 2.48f, spdMult = 1.21f, cigWin = 140, isBoss = true,
            rawPaths = listOf(
                listOf(Vec2(0.06f, 0.20f), Vec2(0.24f, 0.18f), Vec2(0.32f, 0.64f), Vec2(0.52f, 0.20f), Vec2(0.68f, 0.74f), Vec2(0.84f, 0.26f), Vec2(0.93f, 0.48f)),
                listOf(Vec2(0.06f, 0.76f), Vec2(0.24f, 0.76f), Vec2(0.32f, 0.30f), Vec2(0.52f, 0.74f), Vec2(0.68f, 0.20f), Vec2(0.84f, 0.70f), Vec2(0.93f, 0.48f))
            ),
            pads = listOf(Vec2(0.16f, 0.48f), Vec2(0.30f, 0.48f), Vec2(0.44f, 0.48f), Vec2(0.58f, 0.48f), Vec2(0.72f, 0.48f), Vec2(0.44f, 0.24f), Vec2(0.58f, 0.72f), Vec2(0.85f, 0.48f)),
            landmarks = listOf(MapLandmark(LandmarkKind.LAVA_POOL, Vec2(0.10f, 0.34f), 0.68f), MapLandmark(LandmarkKind.LAVA_POOL, Vec2(0.10f, 0.62f), 0.68f), MapLandmark(LandmarkKind.EMBER_ROCK, Vec2(0.86f, 0.18f), 0.75f))
        )
    )

    // ==================== 3 GIANT ENDLESS MODE MAPS (Post-Game Unlock!) ====================
    val endlessStages: List<StageDefinition> = listOf(
        // Giant Map 1: Grand Picnic Reserve — ultra-long 6-switchback meander + 15 tower pads!
        makeEndlessStage(
            index = 101,
            id = "endless_garden",
            name = "Endless: Picnic Reserve",
            subtitle = "Giant 6-Bend Track • 15 Plots",
            themeId = "garden",
            startGold = 650,
            rawPaths = listOf(listOf(
                Vec2(0.05f, 0.18f), Vec2(0.16f, 0.18f), Vec2(0.16f, 0.80f),
                Vec2(0.30f, 0.80f), Vec2(0.30f, 0.18f), Vec2(0.44f, 0.18f),
                Vec2(0.44f, 0.80f), Vec2(0.58f, 0.80f), Vec2(0.58f, 0.18f),
                Vec2(0.72f, 0.18f), Vec2(0.72f, 0.80f), Vec2(0.86f, 0.80f),
                Vec2(0.86f, 0.30f), Vec2(0.95f, 0.30f)
            )),
            pads = listOf(
                Vec2(0.09f, 0.36f), Vec2(0.09f, 0.62f),
                Vec2(0.23f, 0.32f), Vec2(0.23f, 0.50f), Vec2(0.23f, 0.68f),
                Vec2(0.37f, 0.32f), Vec2(0.37f, 0.50f), Vec2(0.37f, 0.68f),
                Vec2(0.51f, 0.32f), Vec2(0.51f, 0.50f), Vec2(0.51f, 0.68f),
                Vec2(0.65f, 0.36f), Vec2(0.65f, 0.64f),
                Vec2(0.79f, 0.40f), Vec2(0.79f, 0.66f)
            ),
            landmarks = listOf(
                MapLandmark(LandmarkKind.POND, Vec2(0.91f, 0.72f), 0.78f),
                MapLandmark(LandmarkKind.OAK_TREE, Vec2(0.91f, 0.15f), 0.72f),
                MapLandmark(LandmarkKind.FENCE_RUN, Vec2(0.44f, 0.08f), 0.9f)
            )
        ),
        // Giant Map 2: Metropolis Kitchen Maze — twin colossal criss-crossing serpentine + 16 tower pads!
        makeEndlessStage(
            index = 102,
            id = "endless_kitchen",
            name = "Endless: Grand Kitchen",
            subtitle = "Twin Giant Serpents • 16 Plots",
            themeId = "kitchen",
            startGold = 720,
            rawPaths = listOf(
                listOf(
                    Vec2(0.05f, 0.16f), Vec2(0.90f, 0.16f), Vec2(0.90f, 0.32f),
                    Vec2(0.14f, 0.32f), Vec2(0.14f, 0.48f), Vec2(0.84f, 0.48f),
                    Vec2(0.95f, 0.48f)
                ),
                listOf(
                    Vec2(0.05f, 0.84f), Vec2(0.90f, 0.84f), Vec2(0.90f, 0.66f),
                    Vec2(0.14f, 0.66f), Vec2(0.14f, 0.50f), Vec2(0.84f, 0.50f),
                    Vec2(0.95f, 0.50f)
                )
            ),
            pads = listOf(
                Vec2(0.24f, 0.24f), Vec2(0.40f, 0.24f), Vec2(0.56f, 0.24f), Vec2(0.74f, 0.24f),
                Vec2(0.26f, 0.40f), Vec2(0.44f, 0.40f), Vec2(0.62f, 0.40f), Vec2(0.78f, 0.40f),
                Vec2(0.26f, 0.58f), Vec2(0.44f, 0.58f), Vec2(0.62f, 0.58f), Vec2(0.78f, 0.58f),
                Vec2(0.24f, 0.75f), Vec2(0.40f, 0.75f), Vec2(0.56f, 0.75f), Vec2(0.74f, 0.75f)
            ),
            landmarks = listOf(
                MapLandmark(LandmarkKind.CRATE_STACK, Vec2(0.08f, 0.49f), 0.65f),
                MapLandmark(LandmarkKind.STUMP_HERBS, Vec2(0.93f, 0.24f), 0.65f)
            )
        ),
        // Giant Map 3: Eternal Rift Citadel — massive double spiral fortress + 16 tower pads!
        makeEndlessStage(
            index = 103,
            id = "endless_apocalypse",
            name = "Endless: Eternal Rift",
            subtitle = "Colossal Double Spiral • 16 Plots",
            themeId = "apocalypse",
            startGold = 800,
            rawPaths = listOf(
                listOf(
                    Vec2(0.05f, 0.14f), Vec2(0.92f, 0.14f), Vec2(0.92f, 0.84f),
                    Vec2(0.12f, 0.84f), Vec2(0.12f, 0.28f), Vec2(0.78f, 0.28f),
                    Vec2(0.78f, 0.70f), Vec2(0.26f, 0.70f), Vec2(0.26f, 0.48f),
                    Vec2(0.94f, 0.48f)
                )
            ),
            pads = listOf(
                Vec2(0.22f, 0.21f), Vec2(0.40f, 0.21f), Vec2(0.58f, 0.21f), Vec2(0.76f, 0.21f),
                Vec2(0.85f, 0.36f), Vec2(0.85f, 0.62f),
                Vec2(0.70f, 0.77f), Vec2(0.52f, 0.77f), Vec2(0.34f, 0.77f),
                Vec2(0.19f, 0.64f), Vec2(0.19f, 0.40f),
                Vec2(0.38f, 0.37f), Vec2(0.58f, 0.37f),
                Vec2(0.38f, 0.60f), Vec2(0.58f, 0.60f),
                Vec2(0.69f, 0.49f)
            ),
            landmarks = listOf(
                MapLandmark(LandmarkKind.LAVA_POOL, Vec2(0.07f, 0.48f), 0.62f),
                MapLandmark(LandmarkKind.EMBER_ROCK, Vec2(0.86f, 0.76f), 0.62f)
            )
        )
    )

    private fun makeStage(
        index: Int,
        id: String,
        name: String,
        subtitle: String,
        themeId: String,
        chapter: String,
        archetype: StageThemeArchetype,
        startGold: Int,
        hpMult: Float,
        spdMult: Float,
        cigWin: Int,
        rawPaths: List<List<Vec2>>,
        pads: List<Vec2>,
        landmarks: List<MapLandmark>,
        isBoss: Boolean = false
    ): StageDefinition {
        val smoothed = rawPaths.map { PathUtils.sampleSmoothPath(it, segmentsPerSpan = 8) }
        val waves = StageWaveBuilder.buildWaves(index, archetype, smoothed.size, smoothed, isBoss)
        return StageDefinition(
            id = id,
            index = index,
            name = name,
            subtitle = subtitle,
            themeId = themeId,
            startingGold = startGold,
            paths = smoothed,
            pads = pads.mapIndexed { i, p -> TowerPad(i, p) },
            waves = waves,
            landmarks = landmarks,
            hpMultiplier = hpMult,
            speedMultiplier = spdMult,
            cigWinReward = cigWin,
            isBossStage = isBoss,
            chapter = chapter
        )
    }

    private fun makeEndlessStage(
        index: Int,
        id: String,
        name: String,
        subtitle: String,
        themeId: String,
        startGold: Int,
        rawPaths: List<List<Vec2>>,
        pads: List<Vec2>,
        landmarks: List<MapLandmark>
    ): StageDefinition {
        val smoothed = rawPaths.map { PathUtils.sampleSmoothPath(it, segmentsPerSpan = 8) }
        val seedWaves = (1..3).map { w -> StageWaveBuilder.buildEndlessWave(w, smoothed.size, smoothed) }
        return StageDefinition(
            id = id,
            index = index,
            name = name,
            subtitle = subtitle,
            themeId = themeId,
            startingGold = startGold,
            paths = smoothed,
            pads = pads.mapIndexed { i, p -> TowerPad(i, p) },
            waves = seedWaves,
            landmarks = landmarks,
            hpMultiplier = 1.65f,
            speedMultiplier = 1.08f,
            cigWinReward = 40,
            isBossStage = false,
            chapter = ENDLESS_CHAPTER,
            isEndless = true
        )
    }
}
