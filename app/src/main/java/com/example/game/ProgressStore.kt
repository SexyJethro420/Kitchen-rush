package com.example.game

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.kitchenDataStore by preferencesDataStore(name = "kitchen_rush_progress")

class ProgressStore(private val context: Context) {

    private object Keys {
        val totalStars = intPreferencesKey("total_stars")
        val spentStars = intPreferencesKey("spent_stars")
        val cigs = intPreferencesKey("cigs")
        val unlockedTowers = stringSetPreferencesKey("unlocked_towers")
        val unlockedPowers = stringSetPreferencesKey("unlocked_powers")
        val equippedPowers = stringPreferencesKey("equipped_powers")
        val discoveredEnemies = stringSetPreferencesKey("discovered_enemies")
        val stageStars = stringPreferencesKey("stage_stars")
        val perkLevels = stringPreferencesKey("perk_levels")
        val unlockedSkins = stringSetPreferencesKey("unlocked_skins")
        val selectedSkin = stringPreferencesKey("selected_skin")
        val selectedAbility = stringPreferencesKey("selected_ability")
        val completedDailies = stringSetPreferencesKey("completed_dailies")
        val bestScore = intPreferencesKey("best_score")
        val playerRuns = stringPreferencesKey("player_runs")
        val chefName = stringPreferencesKey("chef_name")
        val hasSeenIntro = booleanPreferencesKey("has_seen_intro")
        val hasSeenEnding = booleanPreferencesKey("has_seen_ending")
        val endlessBestWaves = stringPreferencesKey("endless_best_waves")
    }

    private fun readProgress(prefs: androidx.datastore.preferences.core.Preferences): PlayerProgress =
        PlayerProgress(
            totalStars = prefs[Keys.totalStars] ?: 4,
            spentStars = prefs[Keys.spentStars] ?: 0,
            cigs = prefs[Keys.cigs] ?: 25,
            unlockedTowers = prefs[Keys.unlockedTowers] ?: setOf("CHILI", "PIZZA", "ICE_CREAM", "OVEN"),
            unlockedPowers = prefs[Keys.unlockedPowers] ?: emptySet(),
            equippedPowers = (prefs[Keys.equippedPowers] ?: "").split(",").filter { it.isNotBlank() }.take(3),
            discoveredEnemies = prefs[Keys.discoveredEnemies] ?: setOf("BUG_ANT", "BUG_BEETLE", "BUG_FLY", "RODENT_MOUSE"),
            stageBestStars = decodeIntMap(prefs[Keys.stageStars]),
            perkLevels = decodeIntMap(prefs[Keys.perkLevels]),
            unlockedSkins = prefs[Keys.unlockedSkins] ?: setOf("act1_picnic", "classic_toque"),
            selectedSkinId = prefs[Keys.selectedSkin] ?: "act1_picnic",
            selectedAbilityId = prefs[Keys.selectedAbility] ?: "spatula_slam",
            completedDailyKeys = prefs[Keys.completedDailies] ?: emptySet(),
            bestScore = prefs[Keys.bestScore] ?: 0,
            playerRuns = decodeRuns(prefs[Keys.playerRuns]),
            chefName = prefs[Keys.chefName] ?: "Chef You",
            hasSeenIntro = prefs[Keys.hasSeenIntro] ?: false,
            hasSeenEnding = prefs[Keys.hasSeenEnding] ?: false,
            endlessBestWaves = decodeIntMap(prefs[Keys.endlessBestWaves])
        )

    val progressFlow: Flow<PlayerProgress> = context.kitchenDataStore.data.map { readProgress(it) }

    suspend fun saveProgress(transform: (PlayerProgress) -> PlayerProgress) {
        context.kitchenDataStore.edit { prefs ->
            val updated = transform(readProgress(prefs))
            prefs[Keys.totalStars] = updated.totalStars
            prefs[Keys.spentStars] = updated.spentStars
            prefs[Keys.cigs] = updated.cigs
            prefs[Keys.unlockedTowers] = updated.unlockedTowers
            prefs[Keys.unlockedPowers] = updated.unlockedPowers
            prefs[Keys.equippedPowers] = updated.equippedPowers.take(3).joinToString(",")
            prefs[Keys.discoveredEnemies] = updated.discoveredEnemies
            prefs[Keys.stageStars] = encodeIntMap(updated.stageBestStars)
            prefs[Keys.perkLevels] = encodeIntMap(updated.perkLevels)
            prefs[Keys.unlockedSkins] = updated.unlockedSkins
            prefs[Keys.selectedSkin] = updated.selectedSkinId
            prefs[Keys.selectedAbility] = updated.selectedAbilityId
            prefs[Keys.completedDailies] = updated.completedDailyKeys
            prefs[Keys.bestScore] = updated.bestScore
            prefs[Keys.playerRuns] = encodeRuns(updated.playerRuns)
            prefs[Keys.chefName] = updated.chefName
            prefs[Keys.hasSeenIntro] = updated.hasSeenIntro
            prefs[Keys.hasSeenEnding] = updated.hasSeenEnding
            prefs[Keys.endlessBestWaves] = encodeIntMap(updated.endlessBestWaves)
        }
    }

    private fun encodeIntMap(map: Map<String, Int>): String =
        map.entries.joinToString(",") { "${it.key}:${it.value}" }

    private fun decodeIntMap(raw: String?): Map<String, Int> {
        if (raw.isNullOrBlank()) return emptyMap()
        return raw.split(",").mapNotNull { entry ->
            val parts = entry.split(":")
            if (parts.size == 2) parts[1].toIntOrNull()?.let { parts[0] to it } else null
        }.toMap()
    }

    private fun encodeRuns(runs: List<LeaderboardEntry>): String =
        runs.take(8).joinToString(";") { entry ->
            "${entry.chefName.replace(";", "").replace("|", "")}|${entry.score}|${entry.stars}|${entry.stageLabel.replace(";", "").replace("|", "")}"
        }

    private fun decodeRuns(raw: String?): List<LeaderboardEntry> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.split(";").mapNotNull { token ->
            val parts = token.split("|")
            if (parts.size == 4) {
                val score = parts[1].toIntOrNull() ?: return@mapNotNull null
                val stars = parts[2].toIntOrNull() ?: 1
                LeaderboardEntry(0, parts[0], score, stars, parts[3], isPlayer = true)
            } else null
        }
    }
}
