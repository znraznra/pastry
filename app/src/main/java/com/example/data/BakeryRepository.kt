package com.example.data

import android.content.Context
import com.example.game.BoardSnapshot
import com.example.game.BoosterType
import com.example.game.CakeFlavor
import com.example.game.GameMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalDate

data class CakeCollectionEntry(
    val flavor: CakeFlavor,
    val unlocked: Boolean,
    val bakedCount: Int,
    val newlyUnlocked: Boolean = false
)

class BakeryRepository(context: Context) {
    private val dao = BakeryDatabase.getInstance(context).bakeryDao()
    private val prefs = PlayerPreferencesDataStore(context)

    val progressFlow: Flow<PlayerProgress> = prefs.progressFlow

    val savedModeKeysFlow: Flow<Set<String>> = dao.observeSavedModeKeys().map { it.toSet() }

    val collectionFlow: Flow<List<CakeCollectionEntry>> = combine(
        dao.observeCollection(),
        prefs.progressFlow
    ) { rows, progress ->
        val map = rows.associateBy { it.flavorId }
        CakeFlavor.entries.map { flavor ->
            val entity = map[flavor.id]
            val unlocked = entity?.unlocked ?: (flavor.unlockLevel <= progress.classicLevel)
            CakeCollectionEntry(
                flavor = flavor,
                unlocked = unlocked,
                bakedCount = entity?.bakedCount ?: 0,
                newlyUnlocked = unlocked && (flavor.id !in progress.seenRecipeIds)
            )
        }
    }

    suspend fun ensureCollectionSeeded(classicLevel: Int) {
        val existingIds = dao.observeCollection().first().map { it.flavorId }.toSet()
        val missing = CakeFlavor.entries
            .filter { it.id !in existingIds }
            .map { flavor ->
                CakeCollectionEntity(
                    flavorId = flavor.id,
                    unlocked = flavor.unlockLevel <= classicLevel,
                    bakedCount = 0
                )
            }
        if (missing.isNotEmpty()) {
            dao.upsertCollection(missing)
        }
    }

    suspend fun recordCompletedCakes(completed: Map<CakeFlavor, Int>) {
        if (completed.isEmpty()) return
        for ((flavor, count) in completed) {
            val current = dao.getCake(flavor.id)
            dao.upsertCake(
                CakeCollectionEntity(
                    flavorId = flavor.id,
                    unlocked = true,
                    bakedCount = (current?.bakedCount ?: 0) + count
                )
            )
        }
    }

    suspend fun unlockFlavorsUpToLevel(level: Int): CakeFlavor? {
        var newlyUnlocked: CakeFlavor? = null
        for (flavor in CakeFlavor.unlockedAtLevel(level)) {
            val current = dao.getCake(flavor.id)
            if (current == null || !current.unlocked) {
                dao.upsertCake(
                    CakeCollectionEntity(
                        flavorId = flavor.id,
                        unlocked = true,
                        bakedCount = current?.bakedCount ?: 0
                    )
                )
                if (flavor.unlockLevel == level) {
                    newlyUnlocked = flavor
                }
            }
        }
        return newlyUnlocked
    }

    suspend fun addCoins(delta: Int) = prefs.addCoins(delta)

    suspend fun trySpendCoins(amount: Int): Boolean = prefs.trySpendCoins(amount)

    suspend fun advanceClassicLevel(nextLevel: Int): CakeFlavor? {
        prefs.setClassicLevel(nextLevel)
        prefs.unlockTableThemeByLevel(nextLevel)
        if (nextLevel % 3 == 0) {
            prefs.addSpinTokens(1)
        }
        return unlockFlavorsUpToLevel(nextLevel)
    }

    suspend fun updateEndlessBest(score: Int) = prefs.updateEndlessBest(score)

    suspend fun markDailyCompleted(date: LocalDate = LocalDate.now()) {
        prefs.markDailyCompleted(
            todayIso = date.toString(),
            yesterdayIso = date.minusDays(1).toString()
        )
    }

    suspend fun consumeOrBuyBooster(type: BoosterType): Boolean = prefs.consumeOrBuyBooster(type)

    suspend fun addBooster(type: BoosterType, amount: Int = 1) = prefs.addBooster(type, amount)

    suspend fun consumeSpin(useFreeDaily: Boolean, date: LocalDate = LocalDate.now()): Boolean =
        prefs.consumeSpin(todayIso = date.toString(), useFreeDaily = useFreeDaily)

    suspend fun setSoundEnabled(enabled: Boolean) = prefs.setSoundEnabled(enabled)

    suspend fun setMusicEnabled(enabled: Boolean) = prefs.setMusicEnabled(enabled)

    suspend fun setHapticsEnabled(enabled: Boolean) = prefs.setHapticsEnabled(enabled)

    suspend fun selectTableTheme(themeId: Int) = prefs.selectTableTheme(themeId)

    suspend fun buyAndSelectTableTheme(themeId: Int, coinCost: Int): Boolean =
        prefs.buyAndSelectTableTheme(themeId, coinCost)

    suspend fun markRecipesSeen(flavorIds: Set<Int>) = prefs.markRecipesSeen(flavorIds)

    suspend fun saveBoardSnapshot(snapshot: BoardSnapshot) {
        dao.saveBoard(
            BoardSaveEntity(
                modeKey = snapshot.mode.key,
                encodedSnapshot = snapshot.encode(),
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun loadBoardSnapshot(mode: GameMode): BoardSnapshot? {
        val entity = dao.getSavedBoard(mode.key) ?: return null
        return BoardSnapshot.decode(entity.encodedSnapshot)
    }

    suspend fun clearBoardSnapshot(mode: GameMode) {
        dao.clearSavedBoard(mode.key)
    }
}
