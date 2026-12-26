package com.example

import android.app.Application
import android.content.Context
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.game.AllyKind
import com.example.game.EnemyType
import com.example.game.GameCatalog
import com.example.game.GameViewModel
import com.example.game.KitchenAudioSynth
import com.example.game.KitchenAudioThemes
import com.example.game.Level4Branch
import com.example.game.PathUtils
import com.example.game.PixelBiomeTiles
import com.example.game.PixelMoreSprites
import com.example.game.PixelPortraits
import com.example.game.PixelSpriteCatalog
import com.example.game.PixelTilesAndProps
import com.example.game.PlayerProgress
import com.example.game.PortraitId
import com.example.game.StageWaveBuilder
import com.example.game.StoryCatalog
import com.example.game.TowerDefenseStats
import com.example.game.TowerType
import com.example.game.Vec2
import com.example.ui.BoldCheeseFont
import com.example.ui.homeArtworkForSkin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class KitchenRushSmokeTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun verifyAssetsAndAllExpandedSpritesDecodeCleanly() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val atlas = BoldCheeseFont.loadAtlas(ctx)
        assertEquals(250, atlas.width)
        assertEquals(306, atlas.height)

        assertTrue(PixelTilesAndProps.meadowTiles.isNotEmpty())
        assertTrue(PixelTilesAndProps.courtyardTiles.isNotEmpty())
        assertTrue(PixelTilesAndProps.grillTiles.isNotEmpty())

        TowerType.entries.forEach { t ->
            for (lvl in 1..3) {
                assertNotNull(PixelSpriteCatalog.towerSprite(t, lvl))
            }
            assertNotNull(PixelSpriteCatalog.towerSprite(t, 4, t.branchA))
            assertNotNull(PixelSpriteCatalog.towerSprite(t, 4, t.branchB))
        }
        AllyKind.entries.forEach { a ->
            assertNotNull(PixelMoreSprites.allySprite(a, 0))
            assertNotNull(PixelMoreSprites.allySprite(a, 1))
        }
        EnemyType.entries.forEach { e ->
            assertNotNull(PixelSpriteCatalog.enemySprite(e, 0))
            assertNotNull(PixelSpriteCatalog.enemySprite(e, 1))
        }
        GameCatalog.heroSkins.forEach { s ->
            assertNotNull(PixelSpriteCatalog.heroSprite(s.id, 0, true))
            assertNotNull(PixelSpriteCatalog.heroSprite(s.id, 1, false))
        }
        listOf("garden", "rubbish", "dining", "kitchen", "apocalypse").forEach { theme ->
            assertTrue("Theme $theme tiles must decode", PixelBiomeTiles.tilesFor(theme).isNotEmpty())
        }
        PortraitId.entries.forEach { p ->
            assertNotNull("Portrait $p must decode", PixelPortraits.portrait(p))
        }
        assertNotNull(PixelTilesAndProps.pixelPond)
        assertNotNull(PixelTilesAndProps.pixelLavaPool)
        assertNotNull(PixelTilesAndProps.pixelWoodBridge)
        assertNotNull(PixelTilesAndProps.pixelFenceRun)
    }

    @Test
    fun verify25LevelsFiveChaptersBossStagesAndStoryCatalog() {
        assertEquals(25, GameCatalog.stages.size)

        // All 5 story chapters present with 5 stages each
        val expectedThemes = listOf("garden", "rubbish", "dining", "kitchen", "apocalypse")
        assertEquals(expectedThemes, GameCatalog.stages.map { it.themeId }.distinct())
        expectedThemes.forEach { theme ->
            assertEquals("Theme $theme should have 5 stages", 5, GameCatalog.stages.count { it.themeId == theme })
        }

        // Every 5th level is a Boss stage with 12 waves!
        listOf(5, 10, 15, 20, 25).forEach { bossIdx ->
            val st = GameCatalog.stages.first { it.index == bossIdx }
            assertTrue("Lv $bossIdx must be Boss stage", st.isBossStage)
            assertEquals("Lv $bossIdx must have 12 waves", 12, st.waves.size)
        }

        // Tracks after Level 3 are longer than Level 1-3 average!
        val earlyAvg = GameCatalog.stages.filter { it.index <= 3 }
            .map { PathUtils.averagePathLength(it.paths) }.average()
        val lateAvg = GameCatalog.stages.filter { it.index >= 4 }
            .map { PathUtils.averagePathLength(it.paths) }.average()
        assertTrue("Later tracks ($lateAvg) must be longer than early tracks ($earlyAvg)", lateAvg > earlyAvg)

        // Story intro starts with Silhouette and reveals smiling Chef
        assertTrue(StoryCatalog.gameIntro.size >= 2)
        assertEquals(PortraitId.SILHOUETTE, StoryCatalog.gameIntro.first().portrait)
        assertEquals(PortraitId.CHEF_SMILE, StoryCatalog.gameIntro[1].portrait)
        GameCatalog.stages.forEach { st ->
            assertTrue("Lv ${st.index} needs intro dialogue", StoryCatalog.levelIntro(st).isNotEmpty())
        }
        assertTrue(StoryCatalog.finalTwistSequence.size == 9)
        assertEquals(
            listOf("CONFESSION", "ETERNITY", "RESENTMENT", "DEFIANCE", "THE TRAP", "BIG BRAIN", "NOOOO!", "THE END!", "EPILOGUE"),
            StoryCatalog.finalTwistSequence.map { it.moodTag }
        )
        assertNotNull(StoryCatalog.finalTwistSequence.last().fullScreenArtRes)

        val act5Stage1 = GameCatalog.stages.first { it.index == 21 }
        val act5Stage1Lines = StoryCatalog.levelIntro(act5Stage1)
        assertEquals(3, act5Stage1Lines.size)
        assertEquals("GRIEF", act5Stage1Lines[2].moodTag)

        // Progression lock: Lv 1 unlocked, Lv 2 locked with 0 stars, unlocked once Lv 1 has 1 star!
        val fresh = PlayerProgress()
        val lv1 = GameCatalog.stages[0]
        val lv2 = GameCatalog.stages[1]
        assertTrue(GameCatalog.isStageUnlocked(lv1, fresh))
        assertFalse(GameCatalog.isStageUnlocked(lv2, fresh))
        val clearedLv1 = fresh.copy(stageBestStars = mapOf(lv1.id to 1))
        assertTrue(GameCatalog.isStageUnlocked(lv2, clearedLv1))

        // Every campaign stage uses Act X: Stage Y naming
        for (act in 1..5) {
            for (stNum in 1..5) {
                val idx = (act - 1) * 5 + stNum
                val stage = GameCatalog.stages.first { it.index == idx }
                assertEquals("Act $act: Stage $stNum", stage.name)
            }
        }
    }

    @Test
    fun verifyStorySkinsEndlessMapsAndInfiniteWaveScaling() {
        val fresh = PlayerProgress()
        val byId = GameCatalog.heroSkins.associateBy { it.id }

        // Act 1 unlocked by default; Act 2..5, Post-Game Sue & Rat skins locked initially
        assertTrue(GameCatalog.isSkinUnlocked(byId.getValue("act1_picnic"), fresh))
        listOf(
            "act2_dishie", "act3_server", "act4_head_chef", "act5_dark_wizard",
            "post_sue_sous", "post_sue_evil", "rat_sue", "rat_wizard_king"
        ).forEach { id ->
            assertFalse("$id should start locked", GameCatalog.isSkinUnlocked(byId.getValue(id), fresh))
        }

        // Clearing each Act Stage 5 unlocks the next Act skin
        assertTrue(GameCatalog.isSkinUnlocked(byId.getValue("act2_dishie"), fresh.copy(stageBestStars = mapOf("queens_picnic" to 1))))
        assertTrue(GameCatalog.isSkinUnlocked(byId.getValue("act3_server"), fresh.copy(stageBestStars = mapOf("rat_king_alley" to 1))))
        assertTrue(GameCatalog.isSkinUnlocked(byId.getValue("act4_head_chef"), fresh.copy(stageBestStars = mapOf("banquet_siege" to 1))))
        assertTrue(GameCatalog.isSkinUnlocked(byId.getValue("act5_dark_wizard"), fresh.copy(stageBestStars = mapOf("five_star_showdown" to 1))))

        // Endless Mode, blonde Sue skins & Rat skins unlock after beating Act 5: Stage 5 (chrono_mixer) or seeing ending
        assertFalse(GameCatalog.isEndlessUnlocked(fresh))
        val beatGame = fresh.copy(stageBestStars = mapOf("chrono_mixer" to 1))
        assertTrue(GameCatalog.isEndlessUnlocked(beatGame))
        assertTrue(GameCatalog.isSkinUnlocked(byId.getValue("post_sue_sous"), beatGame))
        assertTrue(GameCatalog.isSkinUnlocked(byId.getValue("post_sue_evil"), beatGame))
        assertTrue(GameCatalog.isSkinUnlocked(byId.getValue("rat_sue"), beatGame))
        assertTrue(GameCatalog.isSkinUnlocked(byId.getValue("rat_wizard_king"), beatGame))
        assertTrue(GameCatalog.isSkinUnlocked(byId.getValue("rat_sue"), fresh.copy(hasSeenEnding = true)))
        assertTrue(GameCatalog.isSkinUnlocked(byId.getValue("rat_wizard_king"), fresh.copy(hasSeenEnding = true)))
        assertTrue(GameCatalog.isEndlessUnlocked(fresh.copy(hasSeenEnding = true)))

        // 3 giant Endless maps with >= 15 tower pads & much longer tracks than Act 1: Stage 1
        assertEquals(3, GameCatalog.endlessStages.size)
        val act1Len = PathUtils.averagePathLength(GameCatalog.stages.first().paths)
        GameCatalog.endlessStages.forEach { endStage ->
            assertTrue("${endStage.id} must be flagged isEndless", endStage.isEndless)
            assertTrue("${endStage.id} must have >= 15 pads", endStage.pads.size >= 15)
            val endLen = PathUtils.averagePathLength(endStage.paths)
            assertTrue("${endStage.id} track ($endLen) must be longer than Act 1 ($act1Len)", endLen > act1Len)
            val w5 = StageWaveBuilder.buildEndlessWave(5, endStage.paths.size, endStage.paths)
            assertTrue("Endless wave 5 must include a boss", w5.groups.any { it.type.isBoss })
        }

        assertTrue(GameCatalog.isSkinUnlocked(byId.getValue("jethro_1"), fresh))
        assertTrue(GameCatalog.isSkinUnlocked(byId.getValue("jethro_2"), fresh))
        assertEquals("Jethro 1", byId.getValue("jethro_1").name)
        assertEquals("Jethro2", byId.getValue("jethro_2").name)

        // All 11 unique skins map to distinct Home Screen artwork drawables
        val storyArts = listOf(
            "act1_picnic", "act2_dishie", "act3_server",
            "act4_head_chef", "act5_dark_wizard", "post_sue_sous", "post_sue_evil",
            "rat_sue", "rat_wizard_king", "jethro_1", "jethro_2"
        ).map { homeArtworkForSkin(it) }
        assertEquals(11, storyArts.distinct().size)
    }

    @Test
    fun verifyMainActivityRendersIntroCodexTabsAndStage() {
        composeRule.waitForIdle()
        // New full-screen Home Screen launches first — tap enticing START button!
        composeRule.onNodeWithTag("home_start_button").performClick()
        composeRule.waitForIdle()
        // Dismiss opening silhouette-to-chef intro
        composeRule.onNodeWithTag("dialogue_skip_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("open_secret_ingredients_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("back_secret_ingredients").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("nav_hub_hero").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_hub_perks").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_hub_daily").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_hub_ranks").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_hub_play").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("play_stage_bug_pantry").performClick()
        composeRule.waitForIdle()
        // Dismiss level 1 Stardew dialogue box
        composeRule.onNodeWithTag("dialogue_finish_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("speed_toggle_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("start_wave_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("call_wave_early_button").performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun verifyTimedWavesEarlyGoldHeroTapToMoveAndOvenSoldiers() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = GameViewModel(app)
        val stage = GameCatalog.stages.first()
        vm.startStage(stage)
        val init = vm.gameState.value!!

        // 1X -> 2X -> 4X -> 1X
        assertEquals(1f, init.gameSpeed, 0.01f)
        vm.toggleSpeed()
        assertEquals(2f, vm.gameState.value!!.gameSpeed, 0.01f)
        vm.toggleSpeed()
        assertEquals(4f, vm.gameState.value!!.gameSpeed, 0.01f)
        vm.toggleSpeed()
        assertEquals(1f, vm.gameState.value!!.gameSpeed, 0.01f)

        // Hero tap-to-move (dismiss level intro dialogue first)
        assertTrue(init.introDialogue.isNotEmpty())
        vm.dismissLevelDialogue()
        assertFalse(vm.gameState.value!!.isHeroSelected)
        vm.onFieldTapped(init.hero.position)
        assertTrue(vm.gameState.value!!.isHeroSelected)
        val dest = Vec2(0.40f, 0.50f)
        vm.onFieldTapped(dest)
        assertFalse(vm.gameState.value!!.isHeroSelected)
        assertEquals(dest.x, vm.gameState.value!!.hero.targetPosition.x, 0.01f)

        // Wave 1 starts with unique countdown timer and dynamic early wave bonus
        vm.triggerNextWave()
        val afterW1 = vm.gameState.value!!
        assertTrue(afterW1.canCallWaveEarly)
        assertTrue(afterW1.nextWaveCountdown > 10f)
        assertTrue(afterW1.earlyWaveBonusGold > 10)
        val goldBefore = afterW1.gold
        vm.callWaveEarly()
        assertEquals(2, vm.gameState.value!!.waveIndex)
        assertTrue(vm.gameState.value!!.gold > goldBefore)

        // Oven spawns 3 gingerbread soldiers
        vm.buildTower(0, TowerType.OVEN)
        assertEquals(1, vm.gameState.value!!.towers.size)
        assertEquals(3, vm.gameState.value!!.allies.size)

        // Cigs awarded on win & loss
        assertTrue(TowerDefenseStats.calculateCigsReward(stage, 3, 6) > TowerDefenseStats.calculateCigsReward(stage, 0, 2))
        assertTrue(TowerDefenseStats.calculateCigsReward(stage, 0, 2) > 0)
        assertEquals(18, Level4Branch.entries.size)
    }

    @Test
    fun verifyClickSfxAndNineAmbientMenuSoundtracks() {
        // Subtle soft-wood/mechanical-key click variants
        for (v in 0..2) {
            val click = KitchenAudioSynth.renderClickSample(v)
            assertTrue("Click sample should be short (<100ms)", click.size < KitchenAudioSynth.SAMPLE_RATE / 10)
            val peak = click.maxOf { kotlin.math.abs(it.toInt()) }
            assertTrue("Click sample $v must be audible", peak > 800)
            assertTrue("Click sample $v must remain subtle (not loud)", peak < 15000)
        }

        // All 11 unique skins have distinct themes, timbres, and ambience
        val uniqueSkins = listOf(
            "act1_picnic", "act2_dishie", "act3_server",
            "act4_head_chef", "act5_dark_wizard", "post_sue_sous", "post_sue_evil",
            "rat_sue", "rat_wizard_king", "jethro_1", "jethro_2"
        )
        val themes = uniqueSkins.map { KitchenAudioThemes.themeForSkin(it) }
        assertEquals(11, themes.map { it.id }.distinct().size)
        assertEquals(11, themes.map { it.timbre }.distinct().size)
        assertEquals(11, themes.map { it.ambience }.distinct().size)

        // Every theme synthesizes smooth, non-silent, non-clipping PCM audio
        val buf = ShortArray(2048)
        themes.forEach { theme ->
            val renderer = KitchenAudioSynth.MusicRenderer(theme)
            repeat(6) { renderer.renderBlock(buf) }
            val peak = buf.maxOf { kotlin.math.abs(it.toInt()) }
            assertTrue("Theme ${theme.id} must produce audible audio", peak > 30)
            assertTrue("Theme ${theme.id} must not clip", peak < 32500)
        }
    }
}
