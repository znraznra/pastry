package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.game.BoosterType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.playerPrefsStore: DataStore<Preferences> by preferencesDataStore(name = "cake_sort_prefs")

data class PlayerProgress(
    val coins: Int = 120,
    val classicLevel: Int = 1,
    val endlessBestScore: Int = 0,
    val dailyCompletedDateIso: String = "",
    val dailyStreak: Int = 0,
    val hammerCount: Int = 2,
    val shuffleCount: Int = 2,
    val moveCount: Int = 2,
    val superHammerCount: Int = 1,
    val pipingBagCount: Int = 1,
    val ovenBlastCount: Int = 1,
    val rainbowGlazeCount: Int = 1,
    val spinTokens: Int = 1,
    val lastFreeSpinDateIso: String = "",
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val selectedTableThemeId: Int = com.example.game.TableTheme.AUTO_STAGE_THEME_ID,
    val unlockedTableThemeIds: Set<Int> = setOf(0),
    val seenRecipeIds: Set<Int> = DEFAULT_SEEN_RECIPE_IDS
) {
    fun countFor(type: BoosterType): Int = when (type) {
        BoosterType.HAMMER -> hammerCount
        BoosterType.SHUFFLE -> shuffleCount
        BoosterType.MOVE_PLATE -> moveCount
        BoosterType.SUPER_HAMMER -> superHammerCount
        BoosterType.PIPING_BAG -> pipingBagCount
        BoosterType.OVEN_BLAST -> ovenBlastCount
        BoosterType.RAINBOW_GLAZE -> rainbowGlazeCount
    }

    companion object {
        val DEFAULT_SEEN_RECIPE_IDS: Set<Int> = setOf(0, 1, 2, 3)
    }
}

class PlayerPreferencesDataStore(private val context: Context) {

    private object Keys {
        val COINS = intPreferencesKey("coins")
        val CLASSIC_LEVEL = intPreferencesKey("classic_level")
        val ENDLESS_BEST = intPreferencesKey("endless_best")
        val DAILY_COMPLETED_DATE = stringPreferencesKey("daily_completed_date")
        val DAILY_STREAK = intPreferencesKey("daily_streak")
        val HAMMER_COUNT = intPreferencesKey("hammer_count")
        val SHUFFLE_COUNT = intPreferencesKey("shuffle_count")
        val MOVE_COUNT = intPreferencesKey("move_count")
        val SUPER_HAMMER_COUNT = intPreferencesKey("super_hammer_count")
        val PIPING_BAG_COUNT = intPreferencesKey("piping_bag_count")
        val OVEN_BLAST_COUNT = intPreferencesKey("oven_blast_count")
        val RAINBOW_GLAZE_COUNT = intPreferencesKey("rainbow_glaze_count")
        val SPIN_TOKENS = intPreferencesKey("spin_tokens")
        val LAST_FREE_SPIN_DATE = stringPreferencesKey("last_free_spin_date")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val SELECTED_TABLE_THEME = intPreferencesKey("selected_table_theme")
        val UNLOCKED_TABLE_THEMES = stringPreferencesKey("unlocked_table_themes")
        val SEEN_RECIPE_IDS = stringPreferencesKey("seen_recipe_ids")
    }

    val progressFlow: Flow<PlayerProgress> = context.playerPrefsStore.data.map { prefs ->
        val rawUnlocked = prefs[Keys.UNLOCKED_TABLE_THEMES] ?: "0"
        val unlockedSet = rawUnlocked.split(",")
            .mapNotNull { it.toIntOrNull() }
            .toSet()
            .ifEmpty { setOf(0) }
        val rawSeenRecipes = prefs[Keys.SEEN_RECIPE_IDS]
        val seenRecipes = if (rawSeenRecipes == null) {
            PlayerProgress.DEFAULT_SEEN_RECIPE_IDS
        } else {
            rawSeenRecipes.split(",")
                .mapNotNull { it.toIntOrNull() }
                .toSet() + PlayerProgress.DEFAULT_SEEN_RECIPE_IDS
        }
        PlayerProgress(
            coins = prefs[Keys.COINS] ?: 120,
            classicLevel = prefs[Keys.CLASSIC_LEVEL] ?: 1,
            endlessBestScore = prefs[Keys.ENDLESS_BEST] ?: 0,
            dailyCompletedDateIso = prefs[Keys.DAILY_COMPLETED_DATE] ?: "",
            dailyStreak = prefs[Keys.DAILY_STREAK] ?: 0,
            hammerCount = prefs[Keys.HAMMER_COUNT] ?: 2,
            shuffleCount = prefs[Keys.SHUFFLE_COUNT] ?: 2,
            moveCount = prefs[Keys.MOVE_COUNT] ?: 2,
            superHammerCount = prefs[Keys.SUPER_HAMMER_COUNT] ?: 1,
            pipingBagCount = prefs[Keys.PIPING_BAG_COUNT] ?: 1,
            ovenBlastCount = prefs[Keys.OVEN_BLAST_COUNT] ?: 1,
            rainbowGlazeCount = prefs[Keys.RAINBOW_GLAZE_COUNT] ?: 1,
            spinTokens = prefs[Keys.SPIN_TOKENS] ?: 1,
            lastFreeSpinDateIso = prefs[Keys.LAST_FREE_SPIN_DATE] ?: "",
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            musicEnabled = prefs[Keys.MUSIC_ENABLED] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            selectedTableThemeId = prefs[Keys.SELECTED_TABLE_THEME] ?: com.example.game.TableTheme.AUTO_STAGE_THEME_ID,
            unlockedTableThemeIds = unlockedSet,
            seenRecipeIds = seenRecipes
        )
    }

    suspend fun addCoins(delta: Int) {
        if (delta == 0) return
        context.playerPrefsStore.edit { prefs ->
            val current = prefs[Keys.COINS] ?: 120
            prefs[Keys.COINS] = (current + delta).coerceAtLeast(0)
        }
    }

    suspend fun trySpendCoins(amount: Int): Boolean {
        var success = false
        context.playerPrefsStore.edit { prefs ->
            val current = prefs[Keys.COINS] ?: 120
            if (current >= amount) {
                prefs[Keys.COINS] = current - amount
                success = true
            }
        }
        return success
    }

    suspend fun setClassicLevel(level: Int) {
        context.playerPrefsStore.edit { prefs ->
            val current = prefs[Keys.CLASSIC_LEVEL] ?: 1
            if (level > current) {
                prefs[Keys.CLASSIC_LEVEL] = level
            }
        }
    }

    suspend fun updateEndlessBest(score: Int) {
        context.playerPrefsStore.edit { prefs ->
            val current = prefs[Keys.ENDLESS_BEST] ?: 0
            if (score > current) {
                prefs[Keys.ENDLESS_BEST] = score
            }
        }
    }

    suspend fun markDailyCompleted(todayIso: String, yesterdayIso: String) {
        context.playerPrefsStore.edit { prefs ->
            val prevDate = prefs[Keys.DAILY_COMPLETED_DATE] ?: ""
            if (prevDate == todayIso) return@edit
            val currentStreak = prefs[Keys.DAILY_STREAK] ?: 0
            val nextStreak = if (prevDate == yesterdayIso) currentStreak + 1 else 1
            prefs[Keys.DAILY_COMPLETED_DATE] = todayIso
            prefs[Keys.DAILY_STREAK] = nextStreak
            val tokens = prefs[Keys.SPIN_TOKENS] ?: 1
            prefs[Keys.SPIN_TOKENS] = tokens + 1
        }
    }

    suspend fun consumeOrBuyBooster(type: BoosterType): Boolean {
        var consumed = false
        context.playerPrefsStore.edit { prefs ->
            val key = boosterKey(type)
            val count = prefs[key] ?: 2
            if (count > 0) {
                prefs[key] = count - 1
                consumed = true
            } else {
                val coins = prefs[Keys.COINS] ?: 120
                if (coins >= type.costCoins) {
                    prefs[Keys.COINS] = coins - type.costCoins
                    consumed = true
                }
            }
        }
        return consumed
    }

    suspend fun addBooster(type: BoosterType, amount: Int = 1) {
        context.playerPrefsStore.edit { prefs ->
            val key = boosterKey(type)
            prefs[key] = (prefs[key] ?: 2) + amount
        }
    }

    suspend fun addSpinTokens(amount: Int) {
        context.playerPrefsStore.edit { prefs ->
            prefs[Keys.SPIN_TOKENS] = ((prefs[Keys.SPIN_TOKENS] ?: 1) + amount).coerceAtLeast(0)
        }
    }

    suspend fun consumeSpin(todayIso: String, useFreeDaily: Boolean): Boolean {
        var ok = false
        context.playerPrefsStore.edit { prefs ->
            if (useFreeDaily) {
                val last = prefs[Keys.LAST_FREE_SPIN_DATE] ?: ""
                if (last != todayIso) {
                    prefs[Keys.LAST_FREE_SPIN_DATE] = todayIso
                    ok = true
                }
            } else {
                val tokens = prefs[Keys.SPIN_TOKENS] ?: 1
                if (tokens > 0) {
                    prefs[Keys.SPIN_TOKENS] = tokens - 1
                    ok = true
                }
            }
        }
        return ok
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.playerPrefsStore.edit { prefs ->
            prefs[Keys.SOUND_ENABLED] = enabled
        }
    }

    suspend fun setMusicEnabled(enabled: Boolean) {
        context.playerPrefsStore.edit { prefs ->
            prefs[Keys.MUSIC_ENABLED] = enabled
        }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.playerPrefsStore.edit { prefs ->
            prefs[Keys.HAPTICS_ENABLED] = enabled
        }
    }

    suspend fun selectTableTheme(themeId: Int) {
        context.playerPrefsStore.edit { prefs ->
            prefs[Keys.SELECTED_TABLE_THEME] = themeId
        }
    }

    suspend fun unlockTableThemeByLevel(level: Int) {
        context.playerPrefsStore.edit { prefs ->
            val current = (prefs[Keys.UNLOCKED_TABLE_THEMES] ?: "0")
                .split(",")
                .mapNotNull { it.toIntOrNull() }
                .toMutableSet()
            com.example.game.TableTheme.entries
                .filter { it.unlockLevel <= level }
                .forEach { current.add(it.id) }
            prefs[Keys.UNLOCKED_TABLE_THEMES] = current.sorted().joinToString(",")
        }
    }

    suspend fun buyAndSelectTableTheme(themeId: Int, coinCost: Int): Boolean {
        var success = false
        context.playerPrefsStore.edit { prefs ->
            val currentUnlocked = (prefs[Keys.UNLOCKED_TABLE_THEMES] ?: "0")
                .split(",")
                .mapNotNull { it.toIntOrNull() }
                .toMutableSet()
            if (themeId in currentUnlocked) {
                prefs[Keys.SELECTED_TABLE_THEME] = themeId
                success = true
            } else {
                val coins = prefs[Keys.COINS] ?: 120
                if (coins >= coinCost) {
                    prefs[Keys.COINS] = coins - coinCost
                    currentUnlocked.add(themeId)
                    prefs[Keys.UNLOCKED_TABLE_THEMES] = currentUnlocked.sorted().joinToString(",")
                    prefs[Keys.SELECTED_TABLE_THEME] = themeId
                    success = true
                }
            }
        }
        return success
    }

    suspend fun markRecipesSeen(flavorIds: Set<Int>) {
        if (flavorIds.isEmpty()) return
        context.playerPrefsStore.edit { prefs ->
            val current = (prefs[Keys.SEEN_RECIPE_IDS] ?: "0,1,2,3")
                .split(",")
                .mapNotNull { it.toIntOrNull() }
                .toMutableSet()
            current.addAll(PlayerProgress.DEFAULT_SEEN_RECIPE_IDS)
            current.addAll(flavorIds)
            prefs[Keys.SEEN_RECIPE_IDS] = current.sorted().joinToString(",")
        }
    }

    private fun boosterKey(type: BoosterType): Preferences.Key<Int> = when (type) {
        BoosterType.HAMMER -> Keys.HAMMER_COUNT
        BoosterType.SHUFFLE -> Keys.SHUFFLE_COUNT
        BoosterType.MOVE_PLATE -> Keys.MOVE_COUNT
        BoosterType.SUPER_HAMMER -> Keys.SUPER_HAMMER_COUNT
        BoosterType.PIPING_BAG -> Keys.PIPING_BAG_COUNT
        BoosterType.OVEN_BLAST -> Keys.OVEN_BLAST_COUNT
        BoosterType.RAINBOW_GLAZE -> Keys.RAINBOW_GLAZE_COUNT
    }
}
