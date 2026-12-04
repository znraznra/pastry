package com.example.game

import java.time.LocalDate

enum class GameMode(val key: String) {
    CLASSIC("classic"),
    ENDLESS("endless"),
    DAILY("daily");

    companion object {
        fun fromKey(key: String): GameMode = entries.firstOrNull { it.key == key } ?: CLASSIC
    }
}

enum class BoosterType(val costCoins: Int) {
    HAMMER(costCoins = 40),
    SHUFFLE(costCoins = 25),
    MOVE_PLATE(costCoins = 35),
    SUPER_HAMMER(costCoins = 70),
    PIPING_BAG(costCoins = 60),
    OVEN_BLAST(costCoins = 65),
    RAINBOW_GLAZE(costCoins = 75)
}

sealed interface ActiveBoosterMode {
    data object None : ActiveBoosterMode
    data object HammerTarget : ActiveBoosterMode
    data object SuperHammerTarget : ActiveBoosterMode
    data object PipingBagTarget : ActiveBoosterMode
    data object OvenBlastTarget : ActiveBoosterMode
    data object RainbowGlazeTarget : ActiveBoosterMode
    data object MoveSelectSource : ActiveBoosterMode
    data class MoveSelectDest(val sourceCell: Int) : ActiveBoosterMode
}

data class FlavorSliceGroup(
    val flavor: CakeFlavor,
    val count: Int
)

/**
 * Immutable plate holding 1..6 cake slices grouped by flavor.
 */
data class PlateState(
    val groups: List<FlavorSliceGroup>
) {
    val totalSlices: Int = groups.sumOf { it.count }
    val freeSpace: Int = (MAX_SLICES - totalSlices).coerceAtLeast(0)
    val isEmpty: Boolean = totalSlices == 0
    val isCompleteCake: Boolean = totalSlices == MAX_SLICES && groups.size == 1
    val completedFlavor: CakeFlavor? = if (isCompleteCake) groups.first().flavor else null

    fun countOf(flavor: CakeFlavor): Int = groups.firstOrNull { it.flavor == flavor }?.count ?: 0

    fun flavors(): Set<CakeFlavor> = groups.map { it.flavor }.toSet()

    fun addSlices(flavor: CakeFlavor, amount: Int): PlateState {
        if (amount <= 0) return this
        val mutable = groups.associate { it.flavor to it.count }.toMutableMap()
        mutable[flavor] = (mutable[flavor] ?: 0) + amount
        return fromMap(mutable)
    }

    fun removeFlavor(flavor: CakeFlavor, amount: Int): PlateState {
        if (amount <= 0) return this
        val mutable = groups.associate { it.flavor to it.count }.toMutableMap()
        val current = mutable[flavor] ?: return this
        val remaining = current - amount
        if (remaining <= 0) {
            mutable.remove(flavor)
        } else {
            mutable[flavor] = remaining
        }
        return fromMap(mutable)
    }

    fun toSliceList(): List<CakeFlavor> = buildList(totalSlices) {
        for (group in groups) {
            repeat(group.count) { add(group.flavor) }
        }
    }

    fun encode(): String = groups.joinToString(",") { "${it.flavor.id}:${it.count}" }

    companion object {
        const val MAX_SLICES = 6

        fun fromMap(map: Map<CakeFlavor, Int>): PlateState {
            val cleaned = map.entries
                .filter { it.value > 0 }
                .sortedWith(compareByDescending<Map.Entry<CakeFlavor, Int>> { it.value }.thenBy { it.key.id })
                .map { FlavorSliceGroup(it.key, it.value) }
            return PlateState(cleaned)
        }

        fun decode(encoded: String): PlateState? {
            if (encoded.isBlank() || encoded == "_") return null
            val groups = encoded.split(",").mapNotNull { token ->
                val parts = token.split(":")
                if (parts.size != 2) return@mapNotNull null
                val flavorId = parts[0].toIntOrNull() ?: return@mapNotNull null
                val count = parts[1].toIntOrNull() ?: return@mapNotNull null
                if (count <= 0) return@mapNotNull null
                FlavorSliceGroup(CakeFlavor.fromId(flavorId), count)
            }
            return if (groups.isEmpty()) null else PlateState(groups)
        }
    }
}

data class SliceTransferAnim(
    val fromCell: Int,
    val toCell: Int,
    val flavor: CakeFlavor,
    val count: Int
)

data class CakeCompletionEvent(
    val cellIndex: Int,
    val flavor: CakeFlavor,
    val pointsAwarded: Int,
    val coinsAwarded: Int
)

data class CascadeWave(
    val transfers: List<SliceTransferAnim>,
    val boardAfterTransfers: List<PlateState?>,
    val completions: List<CakeCompletionEvent>,
    val boardAfterCompletions: List<PlateState?>
)

data class CascadeResult(
    val waves: List<CascadeWave>,
    val finalBoard: List<PlateState?>,
    val totalCakesCompleted: Int,
    val totalScoreGained: Int,
    val totalCoinsGained: Int,
    val completedFlavors: Map<CakeFlavor, Int>,
    val maxCombo: Int = 1
)

data class LevelSpec(
    val mode: GameMode,
    val levelNumber: Int,
    val rows: Int,
    val cols: Int,
    val targetCakes: Int,
    val activeFlavors: List<CakeFlavor>,
    val initialBoard: List<PlateState?>,
    val seed: Long,
    val dailyDateIso: String? = null
)

sealed interface GameStatus {
    data object Playing : GameStatus
    data class LevelWon(
        val stars: Int,
        val bonusCoins: Int,
        val maxCombo: Int = 1,
        val comboBonusCoins: Int = 0,
        val comboBonusScore: Int = 0,
        val newlyUnlockedFlavor: CakeFlavor?
    ) : GameStatus
    data object OutOfSpace : GameStatus
}

data class BoardSnapshot(
    val mode: GameMode,
    val levelNumber: Int,
    val rows: Int,
    val cols: Int,
    val targetCakes: Int,
    val score: Int,
    val cakesCompleted: Int,
    val movesCount: Int,
    val board: List<PlateState?>,
    val dock: List<PlateState?>,
    val activeFlavorIds: List<Int>,
    val dailyDateIso: String?
) {
    fun encode(): String {
        val boardStr = board.joinToString("|") { it?.encode() ?: "_" }
        val dockStr = dock.joinToString("|") { it?.encode() ?: "_" }
        val flavorStr = activeFlavorIds.joinToString(",")
        return listOf(
            mode.key,
            levelNumber.toString(),
            rows.toString(),
            cols.toString(),
            targetCakes.toString(),
            score.toString(),
            cakesCompleted.toString(),
            movesCount.toString(),
            flavorStr,
            dailyDateIso ?: "",
            boardStr,
            dockStr
        ).joinToString(";")
    }

    companion object {
        fun decode(raw: String): BoardSnapshot? {
            val parts = raw.split(";")
            if (parts.size < 12) return null
            val mode = GameMode.fromKey(parts[0])
            val level = parts[1].toIntOrNull() ?: return null
            val rows = parts[2].toIntOrNull() ?: return null
            val cols = parts[3].toIntOrNull() ?: return null
            val target = parts[4].toIntOrNull() ?: return null
            val score = parts[5].toIntOrNull() ?: return null
            val cakes = parts[6].toIntOrNull() ?: return null
            val moves = parts[7].toIntOrNull() ?: return null
            val flavors = parts[8].split(",").mapNotNull { it.toIntOrNull() }
            val dailyIso = parts[9].ifBlank { null }
            val board = parts[10].split("|").map { PlateState.decode(it) }
            val dock = parts[11].split("|").map { PlateState.decode(it) }
            if (board.size != rows * cols || dock.size != 3) return null
            return BoardSnapshot(
                mode = mode,
                levelNumber = level,
                rows = rows,
                cols = cols,
                targetCakes = target,
                score = score,
                cakesCompleted = cakes,
                movesCount = moves,
                board = board,
                dock = dock,
                activeFlavorIds = flavors,
                dailyDateIso = dailyIso
            )
        }
    }
}

fun todayIsoDate(): String = LocalDate.now().toString()
