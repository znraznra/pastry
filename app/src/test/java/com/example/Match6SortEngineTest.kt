package com.example

import com.example.game.BoardSnapshot
import com.example.game.CakeFlavor
import com.example.game.GameMode
import com.example.game.Match6SortEngine
import com.example.game.PlateState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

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
}
