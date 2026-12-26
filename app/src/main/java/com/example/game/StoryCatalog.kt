package com.example.game

import androidx.compose.runtime.Immutable

import com.example.R

@Immutable
data class DialogueLine(
    val speaker: String,
    val portrait: PortraitId,
    val text: String,
    val moodTag: String = "",
    val fullScreenArtRes: Int? = null
)

object StoryCatalog {

    /**
     * Opening game cutscene:
     * Starts with an old, wise silhouetted figure in sorrow & despair ->
     * Suddenly REVEALS the Chef smiling gleefully as if he were never sad!
     */
    val gameIntro: List<DialogueLine> = listOf(
        DialogueLine(
            speaker = "???",
            portrait = PortraitId.SILHOUETTE,
            text = "Ever since I was young, they've always come... endless waves, stealing everything I ever cooked...",
            moodTag = "SORROW"
        ),
        DialogueLine(
            speaker = "Chef",
            portrait = PortraitId.CHEF_SMILE,
            text = "HA! Got you! Oh, don't look so glum—it's been a hilarious life fighting off hungry pests from my very first picnic!",
            moodTag = "REVEAL!"
        ),
        DialogueLine(
            speaker = "Young Chef",
            portrait = PortraitId.CHEF_YOUNG,
            text = "Pull up a blanket! Here's how I guarded my sandwiches in the garden... all the way to the wildest twist you'll ever taste.",
            moodTag = "ACT 1 • GARDEN"
        )
    )

    /**
     * One progressive Stardew-style story comment opening EVERY level (1–25).
     */
    fun levelIntro(stage: StageDefinition): List<DialogueLine> {
        if (stage.isEndless) {
            return listOf(
                DialogueLine("Chef", PortraitId.CHEF_SMILE, "Endless Mode! Giant track, extra plots, and pests that NEVER stop coming—how far can you go?", "ENDLESS ∞")
            )
        }
        if (stage.isDaily) {
            return listOf(
                DialogueLine("Chef", PortraitId.CHEF_SMILE, "A special daily order just arrived! ${stage.subtitle}", "DAILY")
            )
        }
        return when (stage.index) {
            // ACT 1: Garden / Picnic (Lv 1–5)
            1 -> listOf(DialogueLine("Young Chef", PortraitId.CHEF_YOUNG, "Ah, summer picnics! Just me, a checkered blanket, and... hey! Ants are marching for my jam sandwiches!"))
            2 -> listOf(DialogueLine("Young Chef", PortraitId.CHEF_YOUNG, "First ants, now cellar mice and bats from the hedge! Grandma said picnic food brings trouble."))
            3 -> listOf(DialogueLine("Young Chef", PortraitId.CHEF_YOUNG, "Two garden trails?! Those cheeky pastries must've smelled my cinnamon buns from down the block."))
            4 -> listOf(DialogueLine("Young Chef", PortraitId.CHEF_YOUNG, "The garden trail winds round the whole herb patch now. Good thing I packed extra spicy chili sauce!"))
            5 -> listOf(DialogueLine("Young Chef", PortraitId.CHEF_YOUNG, "A giant Queen Mantis on picnic day?! If I beat her, I might actually get hired at a real restaurant!", "BOSS"))

            // ACT 2: Domestic Rubbish Area with co-worker Sue (Lv 6–10)
            6 -> listOf(
                DialogueLine("Chef (Dishie)", PortraitId.CHEF_YOUNG, "Got my first restaurant job! Taking out the rubbish behind the house near the garden... wait, the pests followed me!"),
                DialogueLine("Sue", PortraitId.SUE_COWORKER, "Hey rookie! Name's Sue. Watch the alley bins—rats LOVE Tuesday dumpsters!")
            )
            7 -> listOf(DialogueLine("Sue", PortraitId.SUE_COWORKER, "You're quick with a spatula, kid. Help me keep the rodents out of the compost path!"))
            8 -> listOf(DialogueLine("Chef (Dishie)", PortraitId.CHEF_YOUNG, "Two alley gates crossed right behind the recycling crates. Sue says the boss fires anyone who feeds the raccoons."))
            9 -> listOf(DialogueLine("Sue", PortraitId.SUE_COWORKER, "Funny how these bugs act coordinated... almost like someone's scheduling them. Nah, must be the grease trap!"))
            10 -> listOf(DialogueLine("Chef (Dishie)", PortraitId.CHEF_YOUNG, "Something massive just crawled out of the skip bin! Back-to-back bosses—hold the alley with me, Sue!", "BOSS"))

            // ACT 3: Dining Room (Lv 11–15)
            11 -> listOf(DialogueLine("Server Chef", PortraitId.CHEF_SERVER, "Promoted to server! Now I'm weaving between fancy dining tables fighting pests away from guests' plates."))
            12 -> listOf(DialogueLine("Server Chef", PortraitId.CHEF_SERVER, "Keep it quiet! If table four sees a beetle nibbling their soufflé, my tips are toasted."))
            13 -> listOf(DialogueLine("Server Chef", PortraitId.CHEF_SERVER, "Who built a chandelier dining room with hairpin carpet turns?! At least the appetizers are safe... for now."))
            14 -> listOf(DialogueLine("Server Chef", PortraitId.CHEF_SERVER, "Twin buffet doors open at once! Don't drop the lobster—actually, let the lobster fight them!"))
            15 -> listOf(DialogueLine("Server Chef", PortraitId.CHEF_SERVER, "VIP critic night and the bosses crashed the banquet hall! Impress them and I get my own 5-star kitchen!", "BOSS"))

            // ACT 4: 5-Star Household Kitchen with Sous Chef Sue (Lv 16–20)
            16 -> listOf(
                DialogueLine("5-Star Chef", PortraitId.CHEF_5STAR, "I made it! Five gleaming stars, marble counters, and my loyal Sous Chef Sue right by my side."),
                DialogueLine("Sous Chef Sue", PortraitId.SUE_COWORKER, "Wouldn't miss it, Chef... even if the pests somehow broke into the penthouse kitchen.")
            )
            17 -> listOf(DialogueLine("5-Star Chef", PortraitId.CHEF_5STAR, "Not on my polished tile! Every recipe in this vault is worth a fortune."))
            18 -> listOf(DialogueLine("Sous Chef Sue", PortraitId.SUE_COWORKER, "Weird question: if you had to stop cooking forever, you wouldn't... fight back with weird magic, right?"))
            19 -> listOf(DialogueLine("5-Star Chef", PortraitId.CHEF_5STAR, "Magic? Haha, Sue, the only magic here is butter and garlic! Now guard those spice drawers."))
            20 -> listOf(DialogueLine("5-Star Chef", PortraitId.CHEF_5STAR, "Final inspection of the decade! Nothing could possibly ruin our golden career after tonight...", "BOSS"))

            // ACT 5: APOCALYPSE — 15 YEARS LATER, "AGE OF MAGIK" (Lv 21–25)
            21 -> listOf(
                DialogueLine("Old Man", PortraitId.CHEF_WIZARD, "15 years later... everything changed after the Age of Magik began. The Sous Legion conquered the kitchens!"),
                DialogueLine("Dark Wizard", PortraitId.CHEF_WIZARD, "I became a slave to the Sous... until I practiced magik in secret and rose as a Wizard of the Dark Culinary Arts!", "PLOT TWIST!"),
                DialogueLine("Dark Wizard", PortraitId.CHEF_WIZARD, "I heard Sue had died years ago trying to create a new and powerful dish to save the chefs. Instead of joining the Sous Legion to fight us, she tried stepping up to become one of us and fight back. I'm sorry I wasn't there to help you. I love you, Chef Sue, I always had.", "GRIEF")
            )
            22 -> listOf(DialogueLine("Dark Wizard", PortraitId.CHEF_WIZARD, "Their glowing purple portals warp the pantry itself. My enchanted chili beams burn straight through the rift!"))
            23 -> listOf(DialogueLine("Dark Wizard", PortraitId.CHEF_WIZARD, "I've traced the time-scent behind every ant, rat, and donut boss I've fought since childhood... it feels familiar."))
            24 -> listOf(DialogueLine("Dark Wizard", PortraitId.CHEF_WIZARD, "The Sous Legion's Grand Chrono-Mixer sits just ahead. One more battle before the truth spills out!"))
            25 -> listOf(
                DialogueLine("Dark Wizard", PortraitId.CHEF_WIZARD, "At last—the Final Machine! Wait... who's standing on the throne?!"),
                DialogueLine("Empress Sue", PortraitId.SUE_TIME_VILLAIN, "Surprise, Chef! It was ME all along—traveling through time sending every pest to stop you from ever becoming a chef!", "FINAL BOSS!")
            )
            else -> listOf(DialogueLine("Chef", PortraitId.CHEF_SMILE, "Ready the pans! Here they come!"))
        }
    }

    /**
     * Hilarious finale twist after conquering Level 25!
     */
    val finalTwistSequence: List<DialogueLine> = listOf(
        DialogueLine(
            speaker = "Empress Sue",
            portrait = PortraitId.SUE_TIME_VILLAIN,
            text = "You beat my army?! Fool! Only a true 5-Star Chef knows the Chrono-Mixer's secret... so I sent pests across time to stop you from ever picking up a pan!",
            moodTag = "CONFESSION"
        ),
        DialogueLine(
            speaker = "Empress Sue",
            portrait = PortraitId.SUE_TIME_VILLAIN,
            text = "When I crafted that new recipe I wasn't killed, I was consumed. But die? Never!!! But I did figure out the secrets to everything, for what I had baked was Eternity. A realm where time did not pass.",
            moodTag = "ETERNITY"
        ),
        DialogueLine(
            speaker = "Empress Sue",
            portrait = PortraitId.SUE_TIME_VILLAIN,
            text = "And with eternity, not aging or growing older, free from death... and life... I learned... I hated being a Sous. Bending to a chef's every will. But becoming a chef wasn't enough, I needed to kill them like their lobsters!",
            moodTag = "RESENTMENT"
        ),
        DialogueLine(
            speaker = "Empress Sue",
            portrait = PortraitId.SUE_TIME_VILLAIN,
            text = "For some reason, you were always the only one powerful enough to stop me. No matter how many times I went back, no matter how many pests I sent, you could defend your food.",
            moodTag = "DEFIANCE"
        ),
        DialogueLine(
            speaker = "Empress Sue",
            portrait = PortraitId.SUE_TIME_VILLAIN,
            text = "So I had to find a way around that, I had to use that to my advantage. All that food you saved, I went back and stole it myself and used it to power my machine!",
            moodTag = "THE TRAP"
        ),
        DialogueLine(
            speaker = "Dark Wizard",
            portrait = PortraitId.CHEF_WIZARD,
            text = "Wait a second... the secret isn't defeating the pests at all! To drain your magic power, I just have to let them EAT the food and purposefully fail the final machine!",
            moodTag = "BIG BRAIN"
        ),
        DialogueLine(
            speaker = "Empress Sue",
            portrait = PortraitId.SUE_TIME_VILLAIN,
            text = "NO! WAIT—DON'T LEAVE THE STOVE ON!! MY TIME MAGIC—*POOF*!!",
            moodTag = "NOOOO!"
        ),
        DialogueLine(
            speaker = "Chef",
            portrait = PortraitId.CHEF_SMILE,
            text = "And just like that... all her power vanished, the Age of Magik fizzled out, and the world popped right back to a normal sunny picnic! Pass the jam, Sue?",
            moodTag = "THE END!"
        ),
        DialogueLine(
            speaker = "Rat Sue",
            portrait = PortraitId.SUE_TIME_VILLAIN,
            text = "Sue—turned into a rat—lets out disgruntled rat sounds from within her little rat ball, sighs, and rolls into the jam jar, knocking it toward him. The Dark Wizard, now a young man again, laughs, smoking a cigarette and lighting a miniature rat cigarette for Rat Sue.",
            moodTag = "EPILOGUE",
            fullScreenArtRes = R.drawable.img_ending_rat_sue_1798216292866
        )
    )
}
