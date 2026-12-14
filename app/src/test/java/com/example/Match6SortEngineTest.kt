package com.example

import com.example.game.BoardSnapshot
import com.example.game.CakeFlavor
import com.example.game.GameMode
import com.example.game.Match6SortEngine
import com.example.game.PastryType
import com.example.game.PieCrustStyle
import com.example.game.PlateState
import com.example.game.SignatureLook
import com.example.game.TopDecorPattern
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import kotlin.math.abs

class Match6SortEngineTest {

    @Test
    fun adjacentMatchingSlicesConsolidateAndCompleteAtSix() {
        val board = MutableList<PlateState?>(16) { null }
        board[0] = PlateState.fromMap(mapOf(CakeFlavor.STRAWBERRY_SHORTCAKE to 4))
        board[1] = PlateState.fromMap(
            mapOf(
                CakeFlavor.STRAWBERRY_SHORTCAKE to 2,
                CakeFlavor.LEMON_TART to 1
            )
        )

        val result = Match6SortEngine.resolveCascade(
            initialBoard = board,
            rows = 4,
            cols = 4,
            triggerCells = setOf(1)
        )

        assertEquals(1, result.totalCakesCompleted)
        assertNull(result.finalBoard[0])
        assertEquals(1, result.finalBoard[1]?.countOf(CakeFlavor.LEMON_TART))
        assertEquals(0, result.finalBoard[1]?.countOf(CakeFlavor.STRAWBERRY_SHORTCAKE))
    }

    @Test
    fun dailyChallengeIsDeterministicPerDate() {
        val date = LocalDate.of(2026, 12, 3)
        val a = Match6SortEngine.buildLevelSpec(GameMode.DAILY, 1, date)
        val b = Match6SortEngine.buildLevelSpec(GameMode.DAILY, 1, date)

        assertEquals(a.seed, b.seed)
        assertEquals(a.activeFlavors, b.activeFlavors)
        assertEquals(a.initialBoard, b.initialBoard)
    }

    @Test
    fun snapshotRoundTripPreservesBoardAndDock() {
        val board = MutableList<PlateState?>(12) { null }
        board[2] = PlateState.fromMap(mapOf(CakeFlavor.DARK_CHOC_GANACHE to 3, CakeFlavor.MATCHA_CREAM to 2))
        val dock = listOf(
            PlateState.fromMap(mapOf(CakeFlavor.LEMON_TART to 2)),
            null,
            PlateState.fromMap(mapOf(CakeFlavor.STRAWBERRY_SHORTCAKE to 4))
        )
        val snapshot = BoardSnapshot(
            mode = GameMode.CLASSIC,
            levelNumber = 2,
            rows = 3,
            cols = 4,
            targetCakes = 8,
            score = 340,
            cakesCompleted = 3,
            movesCount = 7,
            board = board,
            dock = dock,
            activeFlavorIds = listOf(0, 1, 2, 3),
            dailyDateIso = null
        )

        val decoded = BoardSnapshot.decode(snapshot.encode())
        assertNotNull(decoded)
        assertEquals(snapshot, decoded)
    }

    @Test
    fun outOfSpaceTriggersOnlyWhenBoardHasNoEmptySlots() {
        val fullBoard = List(12) { PlateState.fromMap(mapOf(CakeFlavor.STRAWBERRY_SHORTCAKE to 1)) }
        val dock = listOf(PlateState.fromMap(mapOf(CakeFlavor.LEMON_TART to 2)), null, null)
        assertTrue(Match6SortEngine.isOutOfSpace(fullBoard, dock))
    }

    @Test
    fun denseMixedNeighborsTerminateQuicklyWithoutOscillating() {
        // 2x2 cluster of nearly-full mixed plates that share multiple flavors
        val board = MutableList<PlateState?>(12) { null }
        board[0] = PlateState.fromMap(mapOf(CakeFlavor.STRAWBERRY_SHORTCAKE to 4, CakeFlavor.LEMON_TART to 2))
        board[1] = PlateState.fromMap(mapOf(CakeFlavor.STRAWBERRY_SHORTCAKE to 2, CakeFlavor.MATCHA_CREAM to 3))
        board[3] = PlateState.fromMap(mapOf(CakeFlavor.LEMON_TART to 3, CakeFlavor.DARK_CHOC_GANACHE to 2))
        board[4] = PlateState.fromMap(mapOf(CakeFlavor.MATCHA_CREAM to 2, CakeFlavor.DARK_CHOC_GANACHE to 3))

        val initialSlices = board.filterNotNull().sumOf { it.totalSlices }
        val result = Match6SortEngine.resolveCascade(
            initialBoard = board,
            rows = 4,
            cols = 3,
            triggerCells = setOf(1)
        )

        assertTrue("Cascade should converge cleanly, got ${result.waves.size} waves", result.waves.size <= 6)
        val remainingSlices = result.finalBoard.filterNotNull().sumOf { it.totalSlices }
        assertEquals(initialSlices, remainingSlices + result.totalCakesCompleted * 6)
    }

    @Test
    fun tableThemesVaryPerStageInAutoMode() {
        val stage1 = com.example.game.TableTheme.forStage(
            selectedThemeId = com.example.game.TableTheme.AUTO_STAGE_THEME_ID,
            mode = GameMode.CLASSIC,
            levelNumber = 1,
            cakesCompleted = 0,
            dailyDateIso = null
        )
        val stage2 = com.example.game.TableTheme.forStage(
            selectedThemeId = com.example.game.TableTheme.AUTO_STAGE_THEME_ID,
            mode = GameMode.CLASSIC,
            levelNumber = 2,
            cakesCompleted = 0,
            dailyDateIso = null
        )
        val pinned = com.example.game.TableTheme.forStage(
            selectedThemeId = com.example.game.TableTheme.BERRY_CREAM.id,
            mode = GameMode.CLASSIC,
            levelNumber = 1,
            cakesCompleted = 0,
            dailyDateIso = null
        )

        assertTrue(stage1 != stage2)
        assertEquals(com.example.game.TableTheme.BERRY_CREAM, pinned)
    }

    @Test
    fun diagonalOrLStepNeighborsMergeSuccessfully() {
        // Simulates the exact layout from reference image:
        // 3x3 or 4x3 grid where plate at (1, 0) and plate at (2, 1) are in an L / diagonal relationship
        val rows = 4
        val cols = 3
        val board = MutableList<PlateState?>(rows * cols) { null }

        // Cell (1, 0) = index 1 * 3 + 0 = 3 with 2 Watermelon slices
        board[3] = PlateState.fromMap(mapOf(CakeFlavor.RED_VELVET to 2))
        // Cell (2, 1) = index 2 * 3 + 1 = 7 with 4 Watermelon slices
        board[7] = PlateState.fromMap(mapOf(CakeFlavor.RED_VELVET to 4))

        val result = Match6SortEngine.resolveCascade(
            initialBoard = board,
            rows = rows,
            cols = cols,
            triggerCells = setOf(7)
        )

        assertEquals("Should complete 1 cake across the diagonal/L neighbor pair", 1, result.totalCakesCompleted)
        assertNull("Sender plate at cell 3 should be empty after transferring", result.finalBoard[3])
        assertNull("Receiver plate at cell 7 should complete and clear", result.finalBoard[7])
    }

    @Test
    fun lShapeCornerMergeConsolidatesMatchingPlates() {
        // Three plates forming an L shape at (0, 0), (0, 1), and (1, 0)
        val rows = 4
        val cols = 4
        val board = MutableList<PlateState?>(rows * cols) { null }

        board[0] = PlateState.fromMap(mapOf(CakeFlavor.STRAWBERRY_SHORTCAKE to 2)) // (0, 0)
        board[1] = PlateState.fromMap(mapOf(CakeFlavor.STRAWBERRY_SHORTCAKE to 2)) // (0, 1)
        board[4] = PlateState.fromMap(mapOf(CakeFlavor.STRAWBERRY_SHORTCAKE to 2)) // (1, 0)

        val result = Match6SortEngine.resolveCascade(
            initialBoard = board,
            rows = rows,
            cols = cols,
            triggerCells = setOf(0)
        )

        assertEquals("Should consolidate all 3 plates in the L-formation into 1 complete cake", 1, result.totalCakesCompleted)
        assertNull(result.finalBoard[0])
        assertNull(result.finalBoard[1])
        assertNull(result.finalBoard[4])
    }

    @Test
    fun consolidationTransfersSlicesIntoDominantPlateConsistently() {
        // Plate A has 3 slices, Plate B has 2 slices and 1 other slice.
        // Plate A should receive 2 slices to reach 5 slices.
        val rows = 3
        val cols = 3
        val board = MutableList<PlateState?>(rows * cols) { null }

        board[0] = PlateState.fromMap(mapOf(CakeFlavor.MATCHA_CREAM to 3)) // free space = 3
        board[1] = PlateState.fromMap(mapOf(CakeFlavor.MATCHA_CREAM to 2, CakeFlavor.LEMON_TART to 1)) // 2 Matcha

        val result = Match6SortEngine.resolveCascade(
            initialBoard = board,
            rows = rows,
            cols = cols,
            triggerCells = setOf(1)
        )

        assertEquals(0, result.totalCakesCompleted) // 5 slices, not yet complete
        assertEquals(5, result.finalBoard[0]?.countOf(CakeFlavor.MATCHA_CREAM))
        assertEquals(0, result.finalBoard[1]?.countOf(CakeFlavor.MATCHA_CREAM))
        assertEquals(1, result.finalBoard[1]?.countOf(CakeFlavor.LEMON_TART))
    }

    @Test
    fun consecutiveMultiCakeCascadeAwardsComboMultiplier() {
        val rows = 4
        val cols = 4
        val board = MutableList<PlateState?>(rows * cols) { null }

        // Pair 1: Strawberry 4 + 2
        board[0] = PlateState.fromMap(mapOf(CakeFlavor.STRAWBERRY_SHORTCAKE to 4))
        board[1] = PlateState.fromMap(mapOf(CakeFlavor.STRAWBERRY_SHORTCAKE to 2))

        // Pair 2: Lemon 3 + 3
        board[8] = PlateState.fromMap(mapOf(CakeFlavor.LEMON_TART to 3))
        board[9] = PlateState.fromMap(mapOf(CakeFlavor.LEMON_TART to 3))

        val result = Match6SortEngine.resolveCascade(
            initialBoard = board,
            rows = rows,
            cols = cols,
            triggerCells = setOf(1, 9)
        )

        assertEquals("Should complete 2 cakes in the cascade", 2, result.totalCakesCompleted)
        assertTrue("Max combo should be at least 2x", result.maxCombo >= 2)
        assertTrue("Total coins gained should reflect combo rewards", result.totalCoinsGained >= 13)
    }

    @Test
    fun catalogIntegrityCoversCakesAndArtisanalPies() {
        val cakes = CakeFlavor.entries.filter { it.pastryType == PastryType.CAKE }
        val pies = CakeFlavor.entries.filter { it.pastryType == PastryType.PIE }

        assertEquals("Should have 50 + 50 = 100 cakes", 100, cakes.size)
        assertEquals("Should have 25 + 75 = 100 artisanal pies", 100, pies.size)
        assertTrue("Every pie should have a real-life PieCrustStyle", pies.all { it.pieCrustStyle != PieCrustStyle.NONE })
        assertTrue("No cake should use a pie crust silhouette", cakes.all { it.pieCrustStyle == PieCrustStyle.NONE })
        assertEquals("All flavor IDs must be unique", CakeFlavor.entries.size, CakeFlavor.entries.map { it.id }.toSet().size)

        val unlockables = CakeFlavor.entries.filter { it.unlockLevel > 1 }
        assertEquals(
            "Every level from 2 to 197 should unlock a unique pastry",
            (2..197).toSet(),
            unlockables.map { it.unlockLevel }.toSet()
        )
    }

    @Test
    fun allPastriesAreVisuallyDistinct() {
        val entries = CakeFlavor.entries
        val signatures = entries.map {
            listOf(
                it.pastryType,
                it.pieCrustStyle,
                it.topDecorPattern,
                it.garnishStyle,
                it.signatureLook,
                it.topColor.value,
                it.sideColor.value,
                it.fillingColor.value
            )
        }
        assertEquals(
            "Every pastry must have a unique visual signature",
            entries.size,
            signatures.toSet().size
        )
        assertTrue(
            "Every pastry must have a bespoke SignatureLook (none left as STANDARD)",
            entries.none { it.signatureLook == SignatureLook.STANDARD }
        )
        assertEquals(
            "Every pastry must have a unique SignatureLook",
            entries.size,
            entries.map { it.signatureLook }.toSet().size
        )

        // Ensure no two flavors of the same silhouette look overly similar in color, and no cake & pie match palettes
        val closePairs = mutableListOf<String>()
        for (i in entries.indices) {
            for (j in i + 1 until entries.size) {
                val a = entries[i]
                val b = entries[j]
                val topDiff = colorDistance(a.topColor, b.topColor)
                val sideDiff = colorDistance(a.sideColor, b.sideColor)
                val fillDiff = colorDistance(a.fillingColor, b.fillingColor)
                val maxDiff = maxOf(topDiff, sideDiff, fillDiff)

                val sameSilhouetteAndDecor =
                    a.pastryType == b.pastryType &&
                        a.pieCrustStyle == b.pieCrustStyle &&
                        a.topDecorPattern == b.topDecorPattern &&
                        a.garnishStyle == b.garnishStyle
                if (sameSilhouetteAndDecor && maxDiff <= 0.14f) {
                    closePairs += "${a.name} & ${b.name} (same decor, maxDiff=$maxDiff)"
                }

                val sameSilhouetteAndPattern =
                    a.pastryType == b.pastryType &&
                        a.pieCrustStyle == b.pieCrustStyle &&
                        a.topDecorPattern == b.topDecorPattern
                if (sameSilhouetteAndPattern && topDiff < 0.08f && fillDiff < 0.08f) {
                    closePairs += "${a.name} & ${b.name} (same silhouette/pattern palette, topDiff=$topDiff, fillDiff=$fillDiff)"
                }

                if (a.pastryType != b.pastryType && topDiff < 0.07f && sideDiff < 0.07f && fillDiff < 0.07f) {
                    closePairs += "${a.name} & ${b.name} (cake/pie palette too close, maxDiff=$maxDiff)"
                }
            }
        }
        assertTrue(
            "Found visually similar pastry pairs:\n${closePairs.joinToString("\n")}",
            closePairs.isEmpty()
        )

        // Verify baked dome pies all differ in pattern, garnish, or color
        val domes = entries.filter { it.pieCrustStyle == PieCrustStyle.BAKED_DOME }
        assertTrue(domes.size >= 4)
        assertEquals(
            "All baked dome pies must have distinct visual signatures",
            domes.size,
            domes.map { Triple(it.topDecorPattern, it.garnishStyle, it.fillingColor.value) }.toSet().size
        )
    }

    private fun colorDistance(a: androidx.compose.ui.graphics.Color, b: androidx.compose.ui.graphics.Color): Float {
        return (abs(a.red - b.red) + abs(a.green - b.green) + abs(a.blue - b.blue)) / 3f
    }
}
