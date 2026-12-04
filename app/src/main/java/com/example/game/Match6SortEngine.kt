package com.example.game

import java.time.LocalDate
import kotlin.math.min
import kotlin.random.Random

/**
 * Pure Kotlin Match-6 Cake Sort engine.
 * Zero Android dependencies for instant deterministic evaluation and Robolectric/JVM testing.
 */
object Match6SortEngine {

    private val orthogonalOffsets = arrayOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)
    private val diagonalOffsets = arrayOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1)
    private val allNeighborOffsets = orthogonalOffsets + diagonalOffsets

    /**
     * Returns all adjacent cell indices on the board:
     * - Horizontal & Vertical (orthogonal)
     * - Diagonal & L-shape steps (dr=±1, dc=±1)
     *
     * Orthogonal offsets are listed first so direct edge neighbors are evaluated with natural priority.
     */
    fun boardNeighbors(cellIndex: Int, rows: Int, cols: Int): List<Int> {
        val r = cellIndex / cols
        val c = cellIndex % cols
        return buildList(8) {
            for ((dr, dc) in allNeighborOffsets) {
                val nr = r + dr
                val nc = c + dc
                if (nr in 0 until rows && nc in 0 until cols) {
                    add(nr * cols + nc)
                }
            }
        }
    }

    /**
     * Backward-compatible alias for existing call sites.
     * Evaluates all 8 adjacent directions (horizontal, vertical, and diagonal/L).
     */
    fun orthogonalNeighbors(cellIndex: Int, rows: Int, cols: Int): List<Int> =
        boardNeighbors(cellIndex, rows, cols)

    /**
     * Resolves all cascading merges across horizontal, vertical, and L/diagonal adjacent plates
     * starting from [triggerCells]. Produces animation waves so the UI smoothly flies slices
     * and celebrates complete 6-slice cakes.
     */
    fun resolveCascade(
        initialBoard: List<PlateState?>,
        rows: Int,
        cols: Int,
        triggerCells: Set<Int>
    ): CascadeResult {
        val working = initialBoard.toMutableList()
        val waves = mutableListOf<CascadeWave>()
        var totalCakes = 0
        var totalScore = 0
        var totalCoins = 0
        val completedFlavors = mutableMapOf<CakeFlavor, Int>()
        val activeFocus = triggerCells.toMutableSet()
        var comboMultiplier = 1

        var guard = 0
        while (guard < 32) {
            guard++
            val waveTransfers = mutableListOf<SliceTransferAnim>()
            val waveReceivers = mutableSetOf<Int>()
            val waveSenders = mutableSetOf<Int>()
            val touchedThisWave = mutableSetOf<Int>()

            // Scan focus cells first, then fall back to full board sweep if needed
            val candidateOrder = (activeFocus + (0 until working.size)).distinct()

            for (cellA in candidateOrder) {
                val plateA = working[cellA] ?: continue
                val neighbors = boardNeighbors(cellA, rows, cols)
                for (cellB in neighbors) {
                    val currentA = working[cellA] ?: break
                    val currentB = working[cellB] ?: continue
                    val sharedFlavors = currentA.flavors().intersect(currentB.flavors())
                    if (sharedFlavors.isEmpty()) continue

                    for (flavor in sharedFlavors.sortedBy { it.id }) {
                        val stateA = working[cellA] ?: break
                        val stateB = working[cellB] ?: break
                        val countA = stateA.countOf(flavor)
                        val countB = stateB.countOf(flavor)
                        if (countA == 0 || countB == 0) continue

                        val (receiverCell, senderCell) = chooseDirection(
                            cellA = cellA,
                            plateA = stateA,
                            countA = countA,
                            cellB = cellB,
                            plateB = stateB,
                            countB = countB
                        ) ?: continue

                        // Avoid chaining in the same wave: a cell that already received slices
                        // should not immediately send in the same wave (it can send in the next wave).
                        if (senderCell in waveReceivers || receiverCell in waveSenders) continue

                        val receiver = working[receiverCell] ?: continue
                        val sender = working[senderCell] ?: continue
                        val senderCount = sender.countOf(flavor)
                        val transferAmount = min(receiver.freeSpace, senderCount)
                        if (transferAmount <= 0) continue

                        working[receiverCell] = receiver.addSlices(flavor, transferAmount)
                        val updatedSender = sender.removeFlavor(flavor, transferAmount)
                        working[senderCell] = if (updatedSender.isEmpty) null else updatedSender

                        waveTransfers += SliceTransferAnim(
                            fromCell = senderCell,
                            toCell = receiverCell,
                            flavor = flavor,
                            count = transferAmount
                        )
                        waveReceivers += receiverCell
                        waveSenders += senderCell
                        touchedThisWave += receiverCell
                        if (working[senderCell] != null) {
                            touchedThisWave += senderCell
                        }
                    }
                }
            }

            // Also check if any pre-existing or newly updated plate became complete (6 identical slices)
            val boardAfterTransfers = working.toList()
            val completions = mutableListOf<CakeCompletionEvent>()
            for (idx in working.indices) {
                val plate = working[idx] ?: continue
                val completedFlavor = plate.completedFlavor ?: continue
                val points = 120 * comboMultiplier
                val coins = if (comboMultiplier > 1) 8 else 5
                completions += CakeCompletionEvent(
                    cellIndex = idx,
                    flavor = completedFlavor,
                    pointsAwarded = points,
                    coinsAwarded = coins
                )
                working[idx] = null
                totalCakes++
                totalScore += points
                totalCoins += coins
                completedFlavors[completedFlavor] = (completedFlavors[completedFlavor] ?: 0) + 1
                comboMultiplier++
            }

            if (waveTransfers.isEmpty() && completions.isEmpty()) {
                break
            }

            // Include slice transfer points for snappy feedback
            totalScore += waveTransfers.sumOf { it.count * 10 }

            waves += CascadeWave(
                transfers = waveTransfers,
                boardAfterTransfers = boardAfterTransfers,
                completions = completions,
                boardAfterCompletions = working.toList()
            )

            activeFocus.clear()
            activeFocus.addAll(touchedThisWave.filter { working[it] != null })
        }

        return CascadeResult(
            waves = waves,
            finalBoard = working.toList(),
            totalCakesCompleted = totalCakes,
            totalScoreGained = totalScore,
            totalCoinsGained = totalCoins,
            completedFlavors = completedFlavors,
            maxCombo = (comboMultiplier - 1).coerceAtLeast(1)
        )
    }

    private fun chooseDirection(
        cellA: Int,
        plateA: PlateState,
        countA: Int,
        cellB: Int,
        plateB: PlateState,
        countB: Int
    ): Pair<Int, Int>? {
        val aCanReceive = plateA.freeSpace > 0
        val bCanReceive = plateB.freeSpace > 0
        if (!aCanReceive && !bCanReceive) return null

        val aPure = plateA.groups.size == 1
        val bPure = plateB.groups.size == 1

        val aShouldReceive = when {
            // Case 1: Plate A has strictly more slices of this flavor than Plate B
            countA > countB -> {
                if (aCanReceive) {
                    true
                } else if (bCanReceive && !aPure && plateB.freeSpace >= countA) {
                    // Plate A is mixed and blocked; Plate B has enough capacity to evacuate all slices
                    false
                } else {
                    return null
                }
            }

            // Case 2: Plate B has strictly more slices of this flavor than Plate A
            countB > countA -> {
                if (bCanReceive) {
                    false
                } else if (aCanReceive && !bPure && plateA.freeSpace >= countB) {
                    // Plate B is mixed and blocked; Plate A has enough capacity to evacuate all slices
                    true
                } else {
                    return null
                }
            }

            // Case 3: Both plates have the exact same count of this flavor
            else -> {
                when {
                    !bCanReceive -> true
                    !aCanReceive -> false
                    aPure && !bPure -> true
                    bPure && !aPure -> false
                    plateA.groups.size != plateB.groups.size -> plateA.groups.size < plateB.groups.size
                    plateA.freeSpace != plateB.freeSpace -> plateA.freeSpace > plateB.freeSpace
                    plateA.totalSlices != plateB.totalSlices -> plateA.totalSlices > plateB.totalSlices
                    else -> cellA < cellB
                }
            }
        }

        return if (aShouldReceive) cellA to cellB else cellB to cellA
    }

    fun isOutOfSpace(board: List<PlateState?>, dock: List<PlateState?>): Boolean {
        val hasDockPlates = dock.any { it != null }
        val hasEmptyCell = board.any { it == null }
        return hasDockPlates && !hasEmptyCell
    }

    /**
     * Generates a 3-plate dock batch biased toward flavors present on the board so
     * puzzles remain tactically engaging and fair.
     */
    fun generateDockBatch(
        board: List<PlateState?>,
        activeFlavors: List<CakeFlavor>,
        difficultyRank: Int,
        random: Random
    ): List<PlateState> {
        val boardFlavorWeights = mutableMapOf<CakeFlavor, Int>()
        for (plate in board) {
            if (plate != null) {
                for (g in plate.groups) {
                    boardFlavorWeights[g.flavor] = (boardFlavorWeights[g.flavor] ?: 0) + g.count
                }
            }
        }

        return List(3) {
            generateSinglePlate(
                activeFlavors = activeFlavors,
                boardFlavorWeights = boardFlavorWeights,
                difficultyRank = difficultyRank,
                random = random
            )
        }
    }

    private fun generateSinglePlate(
        activeFlavors: List<CakeFlavor>,
        boardFlavorWeights: Map<CakeFlavor, Int>,
        difficultyRank: Int,
        random: Random
    ): PlateState {
        val maxDistinct = when {
            difficultyRank <= 2 -> 2
            difficultyRank <= 8 -> if (random.nextFloat() < 0.7f) 2 else 3
            else -> if (random.nextFloat() < 0.45f) 2 else 3
        }.coerceAtMost(activeFlavors.size)

        val minDistinct = if (difficultyRank <= 4 && random.nextFloat() < 0.45f) 1 else min(2, maxDistinct)
        val distinctCount = random.nextInt(minDistinct, maxDistinct + 1)

        // Weighted pick: prefer flavors already on board 65% of the time for satisfying combos
        val chosen = mutableListOf<CakeFlavor>()
        val pool = activeFlavors.toMutableList()
        repeat(distinctCount) {
            if (pool.isEmpty()) return@repeat
            val pick = if (boardFlavorWeights.isNotEmpty() && random.nextFloat() < 0.65f) {
                val onBoard = pool.filter { (boardFlavorWeights[it] ?: 0) > 0 }
                if (onBoard.isNotEmpty()) {
                    onBoard[random.nextInt(onBoard.size)]
                } else {
                    pool[random.nextInt(pool.size)]
                }
            } else {
                pool[random.nextInt(pool.size)]
            }
            pool.remove(pick)
            chosen += pick
        }

        val totalSlices = when {
            distinctCount == 1 -> random.nextInt(2, 4)
            difficultyRank <= 3 -> random.nextInt(2, 5)
            else -> random.nextInt(distinctCount, 6)
        }.coerceIn(distinctCount, 5)

        val map = chosen.associateWith { 1 }.toMutableMap()
        repeat(totalSlices - distinctCount) {
            val f = chosen[random.nextInt(chosen.size)]
            map[f] = (map[f] ?: 0) + 1
        }
        return PlateState.fromMap(map)
    }

    fun buildLevelSpec(mode: GameMode, levelNumber: Int, dailyDate: LocalDate = LocalDate.now()): LevelSpec {
        return when (mode) {
            GameMode.CLASSIC -> {
                val isStarter = levelNumber <= 4
                val rows = 4
                val cols = if (isStarter) 3 else 4
                val unlocked = CakeFlavor.unlockedAtLevel(levelNumber)
                val seed = 73_919L * levelNumber + 17L
                val rng = Random(seed)
                val flavorCap = (4 + (levelNumber - 1) / 2).coerceIn(4, min(9, unlocked.size))
                val activeFlavors = unlocked.shuffled(rng).take(flavorCap)
                val targetCakes = (4 + levelNumber * 2).coerceAtMost(24)

                val prefillCount = when {
                    levelNumber == 1 -> 2
                    levelNumber <= 4 -> 3
                    else -> 4
                }
                val initialBoard = createStarterBoard(rows * cols, prefillCount, activeFlavors, rng)
                LevelSpec(
                    mode = GameMode.CLASSIC,
                    levelNumber = levelNumber,
                    rows = rows,
                    cols = cols,
                    targetCakes = targetCakes,
                    activeFlavors = activeFlavors,
                    initialBoard = initialBoard,
                    seed = seed
                )
            }

            GameMode.ENDLESS -> {
                val unlocked = CakeFlavor.entries
                val seed = System.currentTimeMillis()
                val rng = Random(seed)
                val activeFlavors = unlocked.shuffled(rng).take(8)
                val initialBoard = createStarterBoard(16, 3, activeFlavors, rng)
                LevelSpec(
                    mode = GameMode.ENDLESS,
                    levelNumber = 1,
                    rows = 4,
                    cols = 4,
                    targetCakes = Int.MAX_VALUE,
                    activeFlavors = activeFlavors,
                    initialBoard = initialBoard,
                    seed = seed
                )
            }

            GameMode.DAILY -> {
                val epochDay = dailyDate.toEpochDay()
                val seed = epochDay * 49_999L + 313L
                val rng = Random(seed)
                val activeFlavors = CakeFlavor.entries.shuffled(rng).take(7)
                val initialBoard = createStarterBoard(16, 5, activeFlavors, rng)
                LevelSpec(
                    mode = GameMode.DAILY,
                    levelNumber = 1,
                    rows = 4,
                    cols = 4,
                    targetCakes = 12,
                    activeFlavors = activeFlavors,
                    initialBoard = initialBoard,
                    seed = seed,
                    dailyDateIso = dailyDate.toString()
                )
            }
        }
    }

    private fun createStarterBoard(
        totalCells: Int,
        prefillCount: Int,
        activeFlavors: List<CakeFlavor>,
        rng: Random
    ): List<PlateState?> {
        val board = MutableList<PlateState?>(totalCells) { null }
        val indices = (0 until totalCells).shuffled(rng).take(prefillCount)
        for (idx in indices) {
            val f1 = activeFlavors[rng.nextInt(activeFlavors.size)]
            val f2 = activeFlavors[rng.nextInt(activeFlavors.size)]
            val map = if (f1 == f2) {
                mapOf(f1 to rng.nextInt(2, 4))
            } else {
                mapOf(f1 to rng.nextInt(1, 3), f2 to rng.nextInt(1, 3))
            }
            board[idx] = PlateState.fromMap(map)
        }
        return board
    }
}
