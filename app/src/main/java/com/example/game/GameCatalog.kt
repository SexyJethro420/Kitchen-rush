package com.example.game

import java.util.Calendar

object GameCatalog {

    val kitchenPowers = listOf(
        KitchenPower(
            id = "extra_lives",
            name = "Extra Lives",
            description = "+5 Kitchen HP shield buffer at the start of battle.",
            cigCost = 15,
            isActiveSpell = false
        ),
        KitchenPower(
            id = "sous_chefs",
            name = "Sous Chefs",
            description = "Deploys 3 mini chef soldiers guarding each Kitchen gate!",
            cigCost = 25,
            isActiveSpell = false
        ),
        KitchenPower(
            id = "burnt_toast",
            name = "Burnt Toast",
            description = "Once per match: apply 3 Burn stacks to EVERY enemy on track.",
            cigCost = 30,
            isActiveSpell = true
        ),
        KitchenPower(
            id = "energy_drink",
            name = "Energy Drink",
            description = "Chef Hero gains +65% move speed & attack speed all match.",
            cigCost = 35,
            isActiveSpell = false
        ),
        KitchenPower(
            id = "smoke_break",
            name = "Smoke Break",
            description = "Once per match: Chef Hero goes INSANE (3x dmg, mega range, rapid haste!).",
            cigCost = 75,
            isActiveSpell = true
        )
    )

    val heroSkins = listOf(
        HeroSkin(
            id = "act1_picnic",
            name = "Picnic Youth",
            subtitle = "Act 1 • Young man in a sunny picnic outfit",
            starCost = 0,
            unlockLabel = "Act 1 Start"
        ),
        HeroSkin(
            id = "act2_dishie",
            name = "Overworked Dishie",
            subtitle = "Act 2 • Dirty, exhausted kitchen staff",
            starCost = 0,
            unlockStageId = "queens_picnic",
            unlockLabel = "Reach Act 2"
        ),
        HeroSkin(
            id = "act3_server",
            name = "Dining Server",
            subtitle = "Act 3 • Mustachioed waiter & bow tie",
            starCost = 0,
            unlockStageId = "rat_king_alley",
            unlockLabel = "Reach Act 3"
        ),
        HeroSkin(
            id = "act4_head_chef",
            name = "5-Star Head Chef",
            subtitle = "Act 4 • Seasoned chef, salt-and-pepper beard",
            starCost = 0,
            unlockStageId = "banquet_siege",
            unlockLabel = "Reach Act 4"
        ),
        HeroSkin(
            id = "act5_dark_wizard",
            name = "Dark Culinary Wizard",
            subtitle = "Act 5 • Aged Wizard of the Dark Culinary Arts",
            starCost = 0,
            unlockStageId = "five_star_showdown",
            unlockLabel = "Reach Act 5"
        ),
        HeroSkin(
            id = "post_sue_sous",
            name = "Sous Chef Sue",
            subtitle = "Post-Game • Blonde female Sous Chef",
            starCost = 0,
            unlockStageId = "chrono_mixer",
            unlockLabel = "Beat Act 5: Stage 5"
        ),
        HeroSkin(
            id = "post_sue_evil",
            name = "Evil Lord of the Pests",
            subtitle = "Post-Game • Blonde female Dark Sovereign",
            starCost = 0,
            unlockStageId = "chrono_mixer",
            unlockLabel = "Beat Act 5: Stage 5"
        ),
        HeroSkin(
            id = "rat_sue",
            name = "Rat Sue",
            subtitle = "Post-Game • Disgruntled crowned rat Sous Chef",
            starCost = 0,
            unlockStageId = "chrono_mixer",
            unlockLabel = "Beat Act 5: Stage 5"
        ),
        HeroSkin(
            id = "rat_wizard_king",
            name = "Rat Wizard King",
            subtitle = "Post-Game • Crowned arcane rat monarch",
            starCost = 0,
            unlockStageId = "chrono_mixer",
            unlockLabel = "Beat Act 5: Stage 5"
        ),
        HeroSkin("classic_toque", "Classic Toque", "Crisp white hat & chili cape", 0, unlockLabel = "Bonus"),
        HeroSkin("golden_baker", "Golden Baker", "Gilded crust armor & royal sash", 3, unlockLabel = "3★"),
        HeroSkin("shadow_ramen", "Shadow Ramen", "Plum shinobi hood & mint scarf", 6, unlockLabel = "6★"),
        HeroSkin(
            id = "jethro_1",
            name = "Jethro 1",
            subtitle = "Rock Lounge • Man-bun, half-apron, bong & pint",
            starCost = 0,
            unlockLabel = "Unlocked"
        ),
        HeroSkin(
            id = "jethro_2",
            name = "Jethro2",
            subtitle = "Pop-Rap Rooftop • Blonde man-bun, 6-pack & dual joints",
            starCost = 0,
            unlockLabel = "Unlocked"
        )
    )

    val heroAbilities = listOf(
        HeroAbility("spatula_slam", "Spatula Slam", "Shockwave stuns & damages monsters around your Chef.", 14f),
        HeroAbility("flame_flambe", "Flame Flambé", "Ignites monsters in a wide ring with sizzling burn.", 16f),
        HeroAbility("soup_shield", "Soup Shield", "Restores +2 Kitchen HP (up to 20) and blasts nearby foes.", 22f)
    )

    val perks = listOf(
        PerkItem("extra_garnish", "Extra Garnish", "+45 starting gold per level at match start.", 1, 2),
        PerkItem("spicy_recipe", "Spicy Recipe", "+25% Hot Sauce splash damage & wider puddle.", 2, 2),
        PerkItem("sharp_blades", "Master Blades", "+14% attack damage for all food towers.", 2, 2),
        PerkItem("turbo_whisk", "Turbo Whisk", "-18% cooldown on hero & spell abilities.", 2, 2),
        PerkItem("iron_pin", "Iron Rolling Pin", "+30% Chef Hero strike & skill power.", 1, 2),
        PerkItem("pantry_shield", "Brass Pantry Door", "+3 bonus shield HP before losing real 20HP.", 3, 1)
    )

    val rivalLeaderboard: List<LeaderboardEntry> = listOf(
        LeaderboardEntry(1, "Chef Blaze", 42450, 75, "Act 5: Stage 5"),
        LeaderboardEntry(2, "Nonna Crust", 35220, 62, "Act 5: Stage 3"),
        LeaderboardEntry(3, "Saffron Fox", 28180, 50, "Act 4: Stage 5"),
        LeaderboardEntry(4, "Wok Titan", 19890, 34, "Act 3: Stage 5"),
        LeaderboardEntry(5, "Basil Byte", 9740, 15, "Act 1: Stage 5")
    )

    val stages: List<StageDefinition> = StageCatalog.allStages
    val endlessStages: List<StageDefinition> = StageCatalog.endlessStages

    fun isEndlessUnlocked(progress: PlayerProgress): Boolean =
        progress.hasSeenEnding || (progress.stageBestStars["chrono_mixer"] ?: 0) >= 1

    fun isSkinUnlocked(skin: HeroSkin, progress: PlayerProgress): Boolean {
        if (skin.id == "jethro_1" || skin.id == "jethro_2") return true
        if (progress.unlockedSkins.contains(skin.id)) return true
        val reqStage = skin.unlockStageId ?: return false
        return (progress.stageBestStars[reqStage] ?: 0) >= 1 ||
            (reqStage == "chrono_mixer" && progress.hasSeenEnding)
    }

    fun unlockedActSkinsFor(progress: PlayerProgress): Set<String> =
        heroSkins.filter { it.unlockStageId != null && isSkinUnlocked(it, progress) }.map { it.id }.toSet()

    /**
     * Progression gating: Act 1: Stage 1 (and Daily Challenge) are always open.
     * Endless maps unlock after completing Act 5: Stage 5.
     * Every later campaign stage requires at least 1 star earned on the immediately previous stage.
     */
    fun isStageUnlocked(stage: StageDefinition, progress: PlayerProgress): Boolean {
        if (stage.isEndless) return isEndlessUnlocked(progress)
        if (stage.isDaily || stage.index <= 1) return true
        val prevStage = stages.firstOrNull { it.index == stage.index - 1 } ?: return true
        return (progress.stageBestStars[prevStage.id] ?: 0) >= 1
    }

    fun dailyChallengeForToday(): DailyChallengeInfo {
        val cal = Calendar.getInstance()
        val year = cal.get(Calendar.YEAR)
        val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
        val dateKey = "$year-$dayOfYear"
        val baseStage = stages[dayOfYear % stages.size]
        val titles = listOf(
            "Double Spice Rush",
            "Bug & Bat Blitz",
            "Boss Appetite Hour",
            "Turbo Kitchen Brawl"
        )
        val modifiers = listOf(
            "Monsters move 18% faster! +70 bonus gold & +20 Cigs.",
            "Extra flying swarms & speedy runners!",
            "Tougher armor (+20% HP) with bonus stars & Cigs.",
            "High gold turbo wave brawl!"
        )
        val pick = dayOfYear % titles.size
        val dailyStage = baseStage.copy(
            id = "daily_$dateKey",
            name = titles[pick],
            subtitle = "Daily • ${baseStage.name}",
            startingGold = baseStage.startingGold + 70,
            hpMultiplier = baseStage.hpMultiplier * if (pick == 2) 1.20f else 1.05f,
            speedMultiplier = baseStage.speedMultiplier * if (pick == 0) 1.18f else 1.06f,
            cigWinReward = baseStage.cigWinReward + 20,
            isDaily = true
        )
        return DailyChallengeInfo(dateKey, titles[pick], modifiers[pick], dailyStage, bonusStars = 2)
    }
}
