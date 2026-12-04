package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.PatisserieSoundEngine
import com.example.data.BakeryRepository
import com.example.data.CakeCollectionEntry
import com.example.data.PlayerProgress
import com.example.game.ActiveBoosterMode
import com.example.game.BoardSnapshot
import com.example.game.BoosterType
import com.example.game.CakeCompletionEvent
import com.example.game.CakeFlavor
import com.example.game.GameMode
import com.example.game.GameStatus
import com.example.game.Match6SortEngine
import com.example.game.PlateState
import com.example.game.SliceTransferAnim
import com.example.game.todayIsoDate
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import kotlin.random.Random

data class BoardUiState(
    val mode: GameMode = GameMode.CLASSIC,
    val levelNumber: Int = 1,
    val rows: Int = 3,
    val cols: Int = 4,
    val targetCakes: Int = 6,
    val score: Int = 0,
    val cakesCompleted: Int = 0,
    val movesCount: Int = 0,
    val board: List<PlateState?> = List(12) { null },
    val dock: List<PlateState?> = List(3) { null },
    val activeFlavors: List<CakeFlavor> = CakeFlavor.unlockedAtLevel(1),
    val selectedDockIndex: Int? = null,
    val boosterMode: ActiveBoosterMode = ActiveBoosterMode.None,
    val isAnimatingCascade: Boolean = false,
    val activeTransfers: List<SliceTransferAnim> = emptyList(),
    val activeCompletions: List<CakeCompletionEvent> = emptyList(),
    val status: GameStatus = GameStatus.Playing,
    val dailyDateIso: String? = null,
    val lastGainBanner: String? = null,
    val droopCells: Set<Int> = emptySet(),
    val droopAnimNonce: Long = 0L,
    val maxComboLevel: Int = 1
)

enum class HapticEventType {
    PICK_UP,
    PLACE,
    SLICE_MERGE,
    CAKE_COMPLETE
}

data class HapticSignal(
    val type: HapticEventType,
    val seq: Long
)

data class WheelPrize(
    val label: String,
    val coins: Int = 0,
    val booster: BoosterType? = null
)

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = BakeryRepository(application)
    val soundEngine = PatisserieSoundEngine()

    val progress: StateFlow<PlayerProgress> = repository.progressFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PlayerProgress()
    )

    val collection: StateFlow<List<CakeCollectionEntry>> = repository.collectionFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val savedModeKeys: StateFlow<Set<String>> = repository.savedModeKeysFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptySet()
    )

    private val _boardState = MutableStateFlow(BoardUiState())
    val boardState: StateFlow<BoardUiState> = _boardState.asStateFlow()

    private val _hapticSignal = MutableStateFlow<HapticSignal?>(null)
    val hapticSignal: StateFlow<HapticSignal?> = _hapticSignal.asStateFlow()
    private var hapticSeq = 0L

    val wheelPrizes = listOf(
        WheelPrize("+50", coins = 50),
        WheelPrize("Hammer", booster = BoosterType.HAMMER),
        WheelPrize("Piping Bag", booster = BoosterType.PIPING_BAG),
        WheelPrize("Shuffle", booster = BoosterType.SHUFFLE),
        WheelPrize("Super Hammer", booster = BoosterType.SUPER_HAMMER),
        WheelPrize("Move", booster = BoosterType.MOVE_PLATE),
        WheelPrize("Rainbow Glaze", booster = BoosterType.RAINBOW_GLAZE),
        WheelPrize("+250", coins = 250)
    )

    private val _wheelSpinning = MutableStateFlow(false)
    val wheelSpinning: StateFlow<Boolean> = _wheelSpinning.asStateFlow()

    private val _lastWheelReward = MutableStateFlow<WheelPrize?>(null)
    val lastWheelReward: StateFlow<WheelPrize?> = _lastWheelReward.asStateFlow()

    init {
        viewModelScope.launch {
            val initialProgress = repository.progressFlow.first()
            repository.ensureCollectionSeeded(initialProgress.classicLevel)
            repository.progressFlow.collect { p ->
                soundEngine.enabled = p.soundEnabled
                soundEngine.setMusicEnabled(p.musicEnabled)
            }
        }
    }

    fun startOrResumeMode(mode: GameMode, forceNew: Boolean = false) {
        viewModelScope.launch {
            val currentProgress = repository.progressFlow.first()
            val todayIso = todayIsoDate()
            if (!forceNew) {
                val saved = repository.loadBoardSnapshot(mode)
                if (saved != null && (mode != GameMode.DAILY || saved.dailyDateIso == todayIso)) {
                    val flavors = saved.activeFlavorIds.map { CakeFlavor.fromId(it) }
                    val outOfSpace = Match6SortEngine.isOutOfSpace(saved.board, saved.dock)
                    _boardState.value = BoardUiState(
                        mode = saved.mode,
                        levelNumber = saved.levelNumber,
                        rows = saved.rows,
                        cols = saved.cols,
                        targetCakes = saved.targetCakes,
                        score = saved.score,
                        cakesCompleted = saved.cakesCompleted,
                        movesCount = saved.movesCount,
                        board = saved.board,
                        dock = saved.dock,
                        activeFlavors = flavors.ifEmpty { CakeFlavor.unlockedAtLevel(saved.levelNumber) },
                        status = if (outOfSpace) GameStatus.OutOfSpace else GameStatus.Playing,
                        dailyDateIso = saved.dailyDateIso
                    )
                    return@launch
                }
            }

            val levelNumber = if (mode == GameMode.CLASSIC) currentProgress.classicLevel else 1
            val spec = Match6SortEngine.buildLevelSpec(mode, levelNumber, LocalDate.now())
            val rng = Random(spec.seed + System.nanoTime())
            val initialDock = Match6SortEngine.generateDockBatch(
                board = spec.initialBoard,
                activeFlavors = spec.activeFlavors,
                difficultyRank = levelNumber,
                random = rng
            )
            val newState = BoardUiState(
                mode = mode,
                levelNumber = levelNumber,
                rows = spec.rows,
                cols = spec.cols,
                targetCakes = spec.targetCakes,
                score = 0,
                cakesCompleted = 0,
                movesCount = 0,
                board = spec.initialBoard,
                dock = initialDock,
                activeFlavors = spec.activeFlavors,
                status = GameStatus.Playing,
                dailyDateIso = spec.dailyDateIso
            )
            _boardState.value = newState
            persistSnapshot(newState)
        }
    }

    fun selectDockPlate(dockIndex: Int) {
        val state = _boardState.value
        if (state.isAnimatingCascade || state.status !is GameStatus.Playing) return
        if (dockIndex !in state.dock.indices || state.dock[dockIndex] == null) return
        soundEngine.playPickUp()
        triggerHaptic(HapticEventType.PICK_UP)
        _boardState.update {
            it.copy(
                selectedDockIndex = if (it.selectedDockIndex == dockIndex) null else dockIndex,
                boosterMode = ActiveBoosterMode.None
            )
        }
    }

    fun onBoardCellTapped(cellIndex: Int) {
        val state = _boardState.value
        if (state.isAnimatingCascade) return
        if (state.status !is GameStatus.Playing && state.boosterMode == ActiveBoosterMode.None) return
        if (cellIndex !in state.board.indices) return

        when (val booster = state.boosterMode) {
            is ActiveBoosterMode.HammerTarget -> {
                if (state.board[cellIndex] != null) {
                    executeHammerOnCell(cellIndex)
                }
            }
            is ActiveBoosterMode.SuperHammerTarget -> {
                if (state.board[cellIndex] != null) {
                    executeSuperHammerOnCell(cellIndex)
                }
            }
            is ActiveBoosterMode.PipingBagTarget -> {
                if (state.board[cellIndex] != null) {
                    executePipingBagOnCell(cellIndex)
                }
            }
            is ActiveBoosterMode.OvenBlastTarget -> {
                if (state.board[cellIndex] != null) {
                    executeOvenBlastOnCell(cellIndex)
                }
            }
            is ActiveBoosterMode.RainbowGlazeTarget -> {
                if (state.board[cellIndex] != null) {
                    executeRainbowGlazeOnCell(cellIndex)
                }
            }
            is ActiveBoosterMode.MoveSelectSource -> {
                if (state.board[cellIndex] != null) {
                    soundEngine.playPickUp()
                    triggerHaptic(HapticEventType.PICK_UP)
                    _boardState.update {
                        it.copy(boosterMode = ActiveBoosterMode.MoveSelectDest(cellIndex))
                    }
                }
            }
            is ActiveBoosterMode.MoveSelectDest -> {
                if (cellIndex == booster.sourceCell) {
                    _boardState.update { it.copy(boosterMode = ActiveBoosterMode.MoveSelectSource) }
                } else if (state.board[cellIndex] == null) {
                    executeMovePlate(booster.sourceCell, cellIndex)
                }
            }
            ActiveBoosterMode.None -> {
                val dockIndex = state.selectedDockIndex
                if (dockIndex != null && state.board[cellIndex] == null) {
                    placeDockPlate(dockIndex, cellIndex)
                }
            }
        }
    }

    fun placeDockPlate(dockIndex: Int, cellIndex: Int) {
        val state = _boardState.value
        if (state.isAnimatingCascade) return
        if (state.status !is GameStatus.Playing && state.status !is GameStatus.OutOfSpace) return
        val plate = state.dock.getOrNull(dockIndex) ?: return
        if (cellIndex !in state.board.indices || state.board[cellIndex] != null) return

        soundEngine.playPlacePlate()
        triggerHaptic(HapticEventType.PLACE)

        val placedBoard = state.board.toMutableList().apply { this[cellIndex] = plate }
        val updatedDock = state.dock.toMutableList().apply { this[dockIndex] = null }

        _boardState.update {
            it.copy(
                board = placedBoard,
                dock = updatedDock,
                movesCount = it.movesCount + 1,
                selectedDockIndex = null,
                boosterMode = ActiveBoosterMode.None,
                isAnimatingCascade = true,
                lastGainBanner = null,
                droopCells = setOf(cellIndex),
                droopAnimNonce = it.droopAnimNonce + 1L
            )
        }

        runCascadeSequence(
            startingBoard = placedBoard,
            triggerCells = setOf(cellIndex),
            dockAfterMove = updatedDock
        )
    }

    private fun runCascadeSequence(
        startingBoard: List<PlateState?>,
        triggerCells: Set<Int>,
        dockAfterMove: List<PlateState?>
    ) {
        viewModelScope.launch {
            val state = _boardState.value
            val result = Match6SortEngine.resolveCascade(
                initialBoard = startingBoard,
                rows = state.rows,
                cols = state.cols,
                triggerCells = triggerCells
            )

            for (wave in result.waves) {
                if (wave.transfers.isNotEmpty()) {
                    _boardState.update { it.copy(activeTransfers = wave.transfers) }
                    soundEngine.playSliceJump()
                    triggerHaptic(HapticEventType.SLICE_MERGE)
                    delay(210L)
                    val destCells = wave.transfers.map { it.toCell }.toSet()
                    _boardState.update {
                        it.copy(
                            board = wave.boardAfterTransfers,
                            activeTransfers = emptyList(),
                            droopCells = destCells,
                            droopAnimNonce = it.droopAnimNonce + 1L
                        )
                    }
                    delay(75L)
                }
                if (wave.completions.isNotEmpty()) {
                    _boardState.update { it.copy(activeCompletions = wave.completions) }
                    soundEngine.playCakeComplete()
                    triggerHaptic(HapticEventType.CAKE_COMPLETE)
                    delay(320L)
                    _boardState.update {
                        it.copy(
                            board = wave.boardAfterCompletions,
                            activeCompletions = emptyList()
                        )
                    }
                    delay(70L)
                }
            }

            // Persist stats, coins, and collection updates
            if (result.totalCakesCompleted > 0) {
                repository.recordCompletedCakes(result.completedFlavors)
            }
            if (result.totalCoinsGained > 0) {
                repository.addCoins(result.totalCoinsGained)
            }

            val latest = _boardState.value
            val newScore = latest.score + result.totalScoreGained
            val newCakes = latest.cakesCompleted + result.totalCakesCompleted
            if (latest.mode == GameMode.ENDLESS) {
                repository.updateEndlessBest(newScore)
            }

            val finalDock = if (dockAfterMove.all { it == null }) {
                Match6SortEngine.generateDockBatch(
                    board = result.finalBoard,
                    activeFlavors = latest.activeFlavors,
                    difficultyRank = latest.levelNumber + newCakes / 4,
                    random = Random(System.nanoTime())
                )
            } else {
                dockAfterMove
            }

            val updatedMaxCombo = maxOf(latest.maxComboLevel, result.maxCombo)
            val won = latest.mode != GameMode.ENDLESS && newCakes >= latest.targetCakes
            val nextStatus: GameStatus = when {
                won -> {
                    soundEngine.playWinFanfare()
                    triggerHaptic(HapticEventType.CAKE_COMPLETE)
                    val emptySlots = result.finalBoard.count { it == null }
                    val stars = when {
                        emptySlots >= (latest.rows * latest.cols) / 2 -> 3
                        emptySlots >= 3 -> 2
                        else -> 1
                    }
                    val baseCoins = if (latest.mode == GameMode.DAILY) 60 else 25 + stars * 10
                    val comboBonusCoins = if (updatedMaxCombo > 1) updatedMaxCombo * 10 else 0
                    val comboBonusScore = if (updatedMaxCombo > 1) updatedMaxCombo * 150 else 0
                    val totalAwardedCoins = baseCoins + comboBonusCoins
                    repository.addCoins(totalAwardedCoins)
                    var unlockedFlavor: CakeFlavor? = null
                    if (latest.mode == GameMode.CLASSIC) {
                        unlockedFlavor = repository.advanceClassicLevel(latest.levelNumber + 1)
                    } else if (latest.mode == GameMode.DAILY) {
                        repository.markDailyCompleted(LocalDate.now())
                    }
                    repository.clearBoardSnapshot(latest.mode)
                    GameStatus.LevelWon(
                        stars = stars,
                        bonusCoins = totalAwardedCoins,
                        maxCombo = updatedMaxCombo,
                        comboBonusCoins = comboBonusCoins,
                        comboBonusScore = comboBonusScore,
                        newlyUnlockedFlavor = unlockedFlavor
                    )
                }
                Match6SortEngine.isOutOfSpace(result.finalBoard, finalDock) -> {
                    GameStatus.OutOfSpace
                }
                else -> GameStatus.Playing
            }

            val gainBanner = if (result.maxCombo > 1) {
                "🔥 ${result.maxCombo}x COMBO!  •  +${result.totalScoreGained} pts  •  +${result.totalCoinsGained} coins"
            } else if (result.totalCakesCompleted > 0) {
                "+${result.totalScoreGained} pts  •  +${result.totalCoinsGained} coins"
            } else null

            val updatedState = latest.copy(
                board = result.finalBoard,
                dock = finalDock,
                score = newScore + (if (won && updatedMaxCombo > 1) updatedMaxCombo * 150 else 0),
                cakesCompleted = newCakes,
                isAnimatingCascade = false,
                activeTransfers = emptyList(),
                activeCompletions = emptyList(),
                status = nextStatus,
                lastGainBanner = gainBanner,
                maxComboLevel = updatedMaxCombo
            )
            _boardState.value = updatedState
            if (nextStatus is GameStatus.Playing || nextStatus is GameStatus.OutOfSpace) {
                persistSnapshot(updatedState)
            }
        }
    }

    fun activateBooster(type: BoosterType) {
        val state = _boardState.value
        if (state.isAnimatingCascade) return
        if (state.status !is GameStatus.Playing && state.status !is GameStatus.OutOfSpace) return

        when (type) {
            BoosterType.SHUFFLE -> {
                if (state.dock.all { it == null }) return
                viewModelScope.launch {
                    if (!repository.consumeOrBuyBooster(BoosterType.SHUFFLE)) return@launch
                    soundEngine.playBooster()
                    triggerHaptic(HapticEventType.PICK_UP)
                    val fresh = Match6SortEngine.generateDockBatch(
                        board = state.board,
                        activeFlavors = state.activeFlavors,
                        difficultyRank = state.levelNumber + state.cakesCompleted / 4,
                        random = Random(System.nanoTime())
                    )
                    val nextDock = state.dock.mapIndexed { idx, old ->
                        if (old != null) fresh[idx] else null
                    }
                    val updated = state.copy(
                        dock = nextDock,
                        selectedDockIndex = null,
                        boosterMode = ActiveBoosterMode.None,
                        lastGainBanner = "Tray Refreshed!"
                    )
                    _boardState.value = updated
                    persistSnapshot(updated)
                }
            }
            BoosterType.HAMMER -> {
                if (state.board.none { it != null }) return
                val nextMode = if (state.boosterMode is ActiveBoosterMode.HammerTarget) {
                    ActiveBoosterMode.None
                } else {
                    ActiveBoosterMode.HammerTarget
                }
                _boardState.update { it.copy(boosterMode = nextMode, selectedDockIndex = null) }
            }
            BoosterType.MOVE_PLATE -> {
                if (state.board.none { it != null } || state.board.none { it == null }) return
                val nextMode = if (state.boosterMode is ActiveBoosterMode.MoveSelectSource ||
                    state.boosterMode is ActiveBoosterMode.MoveSelectDest
                ) {
                    ActiveBoosterMode.None
                } else {
                    ActiveBoosterMode.MoveSelectSource
                }
                _boardState.update { it.copy(boosterMode = nextMode, selectedDockIndex = null) }
            }
            BoosterType.SUPER_HAMMER -> {
                if (state.board.none { it != null }) return
                val nextMode = if (state.boosterMode is ActiveBoosterMode.SuperHammerTarget) {
                    ActiveBoosterMode.None
                } else {
                    ActiveBoosterMode.SuperHammerTarget
                }
                _boardState.update { it.copy(boosterMode = nextMode, selectedDockIndex = null) }
            }
            BoosterType.PIPING_BAG -> {
                if (state.board.none { it != null }) return
                val nextMode = if (state.boosterMode is ActiveBoosterMode.PipingBagTarget) {
                    ActiveBoosterMode.None
                } else {
                    ActiveBoosterMode.PipingBagTarget
                }
                _boardState.update { it.copy(boosterMode = nextMode, selectedDockIndex = null) }
            }
            BoosterType.OVEN_BLAST -> {
                if (state.board.none { it != null }) return
                val nextMode = if (state.boosterMode is ActiveBoosterMode.OvenBlastTarget) {
                    ActiveBoosterMode.None
                } else {
                    ActiveBoosterMode.OvenBlastTarget
                }
                _boardState.update { it.copy(boosterMode = nextMode, selectedDockIndex = null) }
            }
            BoosterType.RAINBOW_GLAZE -> {
                if (state.board.none { it != null }) return
                val nextMode = if (state.boosterMode is ActiveBoosterMode.RainbowGlazeTarget) {
                    ActiveBoosterMode.None
                } else {
                    ActiveBoosterMode.RainbowGlazeTarget
                }
                _boardState.update { it.copy(boosterMode = nextMode, selectedDockIndex = null) }
            }
        }
    }

    fun cancelBooster() {
        _boardState.update { it.copy(boosterMode = ActiveBoosterMode.None) }
    }

    private fun executeHammerOnCell(cellIndex: Int) {
        viewModelScope.launch {
            if (!repository.consumeOrBuyBooster(BoosterType.HAMMER)) {
                _boardState.update { it.copy(boosterMode = ActiveBoosterMode.None) }
                return@launch
            }
            soundEngine.playBooster()
            triggerHaptic(HapticEventType.CAKE_COMPLETE)
            val updatedBoard = _boardState.value.board.toMutableList().apply { this[cellIndex] = null }
            val updated = _boardState.value.copy(
                board = updatedBoard,
                boosterMode = ActiveBoosterMode.None,
                status = GameStatus.Playing,
                lastGainBanner = "Plate Cleared!"
            )
            _boardState.value = updated
            persistSnapshot(updated)
        }
    }

    private fun executeSuperHammerOnCell(cellIndex: Int) {
        viewModelScope.launch {
            if (!repository.consumeOrBuyBooster(BoosterType.SUPER_HAMMER)) {
                _boardState.update { it.copy(boosterMode = ActiveBoosterMode.None) }
                return@launch
            }
            soundEngine.playBooster()
            triggerHaptic(HapticEventType.CAKE_COMPLETE)
            val state = _boardState.value
            val rows = state.rows
            val cols = state.cols
            val r = cellIndex / cols
            val c = cellIndex % cols
            val targetCells = mutableSetOf(cellIndex)
            for ((dr, dc) in arrayOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)) {
                val nr = r + dr
                val nc = c + dc
                if (nr in 0 until rows && nc in 0 until cols) {
                    targetCells += nr * cols + nc
                }
            }
            val updatedBoard = state.board.toMutableList()
            var cleared = 0
            for (idx in targetCells) {
                if (updatedBoard[idx] != null) {
                    updatedBoard[idx] = null
                    cleared++
                }
            }
            val updated = state.copy(
                board = updatedBoard,
                boosterMode = ActiveBoosterMode.None,
                status = GameStatus.Playing,
                lastGainBanner = "Super Hammer Cleared $cleared Plates!"
            )
            _boardState.value = updated
            persistSnapshot(updated)
        }
    }

    private fun executePipingBagOnCell(cellIndex: Int) {
        viewModelScope.launch {
            val current = _boardState.value
            val targetPlate = current.board.getOrNull(cellIndex) ?: return@launch
            if (!repository.consumeOrBuyBooster(BoosterType.PIPING_BAG)) {
                _boardState.update { it.copy(boosterMode = ActiveBoosterMode.None) }
                return@launch
            }
            soundEngine.playBooster()
            triggerHaptic(HapticEventType.CAKE_COMPLETE)
            val dominantFlavor = targetPlate.groups.maxByOrNull { it.count }?.flavor ?: targetPlate.groups.first().flavor
            val filledPlate = PlateState.fromMap(mapOf(dominantFlavor to 6))
            val updatedBoard = current.board.toMutableList().apply {
                this[cellIndex] = filledPlate
            }
            _boardState.update {
                it.copy(
                    board = updatedBoard,
                    boosterMode = ActiveBoosterMode.None,
                    isAnimatingCascade = true,
                    status = GameStatus.Playing,
                    lastGainBanner = "Piped ${dominantFlavor.displayName} to Complete!"
                )
            }
            runCascadeSequence(
                startingBoard = updatedBoard,
                triggerCells = setOf(cellIndex),
                dockAfterMove = current.dock
            )
        }
    }

    private fun executeOvenBlastOnCell(cellIndex: Int) {
        viewModelScope.launch {
            if (!repository.consumeOrBuyBooster(BoosterType.OVEN_BLAST)) {
                _boardState.update { it.copy(boosterMode = ActiveBoosterMode.None) }
                return@launch
            }
            soundEngine.playBooster()
            triggerHaptic(HapticEventType.CAKE_COMPLETE)
            val state = _boardState.value
            val cols = state.cols
            val r = cellIndex / cols
            val updatedBoard = state.board.toMutableList()
            var cleared = 0
            for (c in 0 until cols) {
                val idx = r * cols + c
                if (updatedBoard[idx] != null) {
                    updatedBoard[idx] = null
                    cleared++
                }
            }
            val updated = state.copy(
                board = updatedBoard,
                boosterMode = ActiveBoosterMode.None,
                status = GameStatus.Playing,
                lastGainBanner = "Oven Blast Cleared Row ${r + 1} ($cleared Plates)!"
            )
            _boardState.value = updated
            persistSnapshot(updated)
        }
    }

    private fun executeRainbowGlazeOnCell(cellIndex: Int) {
        viewModelScope.launch {
            val current = _boardState.value
            val targetPlate = current.board.getOrNull(cellIndex) ?: return@launch
            if (!repository.consumeOrBuyBooster(BoosterType.RAINBOW_GLAZE)) {
                _boardState.update { it.copy(boosterMode = ActiveBoosterMode.None) }
                return@launch
            }
            soundEngine.playWinFanfare()
            triggerHaptic(HapticEventType.CAKE_COMPLETE)
            val neighbors = Match6SortEngine.boardNeighbors(cellIndex, current.rows, current.cols)
            val neighborFlavors = neighbors.mapNotNull { current.board[it] }.flatMap { it.flavors() }
            val chosenFlavor = neighborFlavors.firstOrNull()
                ?: targetPlate.groups.maxByOrNull { it.count }?.flavor
                ?: targetPlate.groups.first().flavor
            val wildPlate = PlateState.fromMap(mapOf(chosenFlavor to 6))
            val updatedBoard = current.board.toMutableList().apply {
                this[cellIndex] = wildPlate
            }
            _boardState.update {
                it.copy(
                    board = updatedBoard,
                    boosterMode = ActiveBoosterMode.None,
                    isAnimatingCascade = true,
                    status = GameStatus.Playing,
                    lastGainBanner = "Rainbow Glaze Wild Merge!"
                )
            }
            runCascadeSequence(
                startingBoard = updatedBoard,
                triggerCells = setOf(cellIndex),
                dockAfterMove = current.dock
            )
        }
    }

    private fun executeMovePlate(sourceCell: Int, destCell: Int) {
        viewModelScope.launch {
            if (!repository.consumeOrBuyBooster(BoosterType.MOVE_PLATE)) {
                _boardState.update { it.copy(boosterMode = ActiveBoosterMode.None) }
                return@launch
            }
            val current = _boardState.value
            val movingPlate = current.board[sourceCell] ?: return@launch
            soundEngine.playBooster()
            triggerHaptic(HapticEventType.PLACE)
            val updatedBoard = current.board.toMutableList().apply {
                this[sourceCell] = null
                this[destCell] = movingPlate
            }
            _boardState.update {
                it.copy(
                    board = updatedBoard,
                    boosterMode = ActiveBoosterMode.None,
                    isAnimatingCascade = true,
                    status = GameStatus.Playing,
                    droopCells = setOf(destCell),
                    droopAnimNonce = it.droopAnimNonce + 1L
                )
            }
            runCascadeSequence(
                startingBoard = updatedBoard,
                triggerCells = setOf(destCell),
                dockAfterMove = current.dock
            )
        }
    }

    fun advanceToNextClassicLevel() {
        startOrResumeMode(GameMode.CLASSIC, forceNew = true)
    }

    fun retryCurrentMode() {
        viewModelScope.launch {
            repository.clearBoardSnapshot(_boardState.value.mode)
            startOrResumeMode(_boardState.value.mode, forceNew = true)
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setSoundEnabled(enabled) }
    }

    fun setMusicEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setMusicEnabled(enabled) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setHapticsEnabled(enabled) }
    }

    fun setAppForeground(foreground: Boolean) {
        soundEngine.setForeground(foreground)
    }

    fun selectAutoTableTheme() {
        viewModelScope.launch {
            repository.selectTableTheme(com.example.game.TableTheme.AUTO_STAGE_THEME_ID)
            soundEngine.playPickUp()
            triggerHaptic(HapticEventType.PICK_UP)
        }
    }

    fun selectOrUnlockTableTheme(theme: com.example.game.TableTheme) {
        viewModelScope.launch {
            val current = repository.progressFlow.first()
            val unlocked = theme.id in current.unlockedTableThemeIds || current.classicLevel >= theme.unlockLevel
            if (unlocked) {
                repository.selectTableTheme(theme.id)
                soundEngine.playPickUp()
                triggerHaptic(HapticEventType.PICK_UP)
            } else if (repository.buyAndSelectTableTheme(theme.id, theme.coinCost)) {
                soundEngine.playWinFanfare()
                triggerHaptic(HapticEventType.CAKE_COMPLETE)
            }
        }
    }

    fun requestWheelSpin(onTargetPicked: (Int) -> Unit) {
        if (_wheelSpinning.value) return
        viewModelScope.launch {
            val current = repository.progressFlow.first()
            val today = todayIsoDate()
            val hasFreeDaily = current.lastFreeSpinDateIso != today
            val consumed = when {
                hasFreeDaily -> repository.consumeSpin(useFreeDaily = true)
                current.spinTokens > 0 -> repository.consumeSpin(useFreeDaily = false)
                else -> false
            }
            if (!consumed) return@launch
            _wheelSpinning.value = true
            _lastWheelReward.value = null
            val targetIdx = Random.nextInt(wheelPrizes.size)
            onTargetPicked(targetIdx)
        }
    }

    fun finishWheelSpin(prizeIndex: Int) {
        viewModelScope.launch {
            val prize = wheelPrizes[prizeIndex.coerceIn(wheelPrizes.indices)]
            if (prize.coins > 0) {
                repository.addCoins(prize.coins)
            }
            if (prize.booster != null) {
                repository.addBooster(prize.booster, 1)
            }
            soundEngine.playWinFanfare()
            triggerHaptic(HapticEventType.CAKE_COMPLETE)
            _lastWheelReward.value = prize
            _wheelSpinning.value = false
        }
    }

    fun dismissWheelReward() {
        _lastWheelReward.value = null
    }

    fun markRecipesSeen(flavorIds: Set<Int>) {
        if (flavorIds.isEmpty()) return
        viewModelScope.launch {
            repository.markRecipesSeen(flavorIds)
        }
    }

    private suspend fun persistSnapshot(state: BoardUiState) {
        repository.saveBoardSnapshot(
            BoardSnapshot(
                mode = state.mode,
                levelNumber = state.levelNumber,
                rows = state.rows,
                cols = state.cols,
                targetCakes = state.targetCakes,
                score = state.score,
                cakesCompleted = state.cakesCompleted,
                movesCount = state.movesCount,
                board = state.board,
                dock = state.dock,
                activeFlavorIds = state.activeFlavors.map { it.id },
                dailyDateIso = state.dailyDateIso
            )
        )
    }

    private fun triggerHaptic(type: HapticEventType) {
        if (progress.value.hapticsEnabled) {
            hapticSeq += 1L
            _hapticSignal.value = HapticSignal(type = type, seq = hapticSeq)
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundEngine.release()
    }
}
