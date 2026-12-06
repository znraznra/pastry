package com.example.ui

import android.os.Build
import kotlinx.coroutines.launch
import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.OpenWith
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.PlayerProgress
import com.example.game.ActiveBoosterMode
import com.example.game.BoosterType
import com.example.game.CakeFlavor
import com.example.game.GameMode
import com.example.game.GameStatus
import com.example.game.TableTheme
import com.example.ui.components.BoardLayout
import com.example.ui.components.CakeBadgeCanvas
import com.example.ui.components.CakeCanvasDrawer
import com.example.ui.components.CakeServingTray
import com.example.ui.components.CandyButton
import com.example.ui.components.CandyCircleIconButton
import com.example.ui.components.ScallopedLevelRibbon
import com.example.ui.components.TableclothBackdrop
import com.example.ui.components.candyTextStyle
import com.example.ui.components.computeCellGeometryInBoard
import com.example.ui.theme.PatisserieTheme
import kotlin.math.hypot

@Composable
fun GameBoardScreen(
    boardState: BoardUiState,
    progress: PlayerProgress,
    hapticSignal: HapticSignal?,
    onBack: () -> Unit,
    onSelectDock: (Int) -> Unit,
    onPlaceDockPlate: (Int, Int) -> Unit,
    onTapBoardCell: (Int) -> Unit,
    onActivateBooster: (BoosterType) -> Unit,
    onCancelBooster: () -> Unit,
    onRetry: () -> Unit,
    onNextLevel: () -> Unit
) {
    val view = LocalView.current
    LaunchedEffect(hapticSignal?.seq) {
        val signal = hapticSignal ?: return@LaunchedEffect
        if (!progress.hapticsEnabled) return@LaunchedEffect
        val constant = when (signal.type) {
            HapticEventType.PICK_UP -> HapticFeedbackConstants.CLOCK_TICK
            HapticEventType.PLACE -> HapticFeedbackConstants.CONTEXT_CLICK
            HapticEventType.SLICE_MERGE -> HapticFeedbackConstants.CLOCK_TICK
            HapticEventType.CAKE_COMPLETE ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    HapticFeedbackConstants.CONFIRM
                } else {
                    HapticFeedbackConstants.LONG_PRESS
                }
        }
        view.performHapticFeedback(constant)
    }

    val patisserie = PatisserieTheme.colors
    val activeTableTheme = TableTheme.forStage(
        selectedThemeId = progress.selectedTableThemeId,
        mode = boardState.mode,
        levelNumber = boardState.levelNumber,
        cakesCompleted = boardState.cakesCompleted,
        dailyDateIso = boardState.dailyDateIso
    )
    val density = LocalDensity.current
    val liftOffsetPx = with(density) { 48.dp.toPx() }

    var overlayCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var boardCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val dockCoordsMap = remember { mutableStateMapOf<Int, LayoutCoordinates>() }

    var draggingDockIndex by remember { mutableStateOf<Int?>(null) }
    var dragStartLocal by remember { mutableStateOf(Offset.Zero) }
    var dragAccumDelta by remember { mutableStateOf(Offset.Zero) }
    var dragFingerInWindow by remember { mutableStateOf(Offset.Zero) }
    var hoveredCellIndex by remember { mutableStateOf<Int?>(null) }

    val transferProgress = remember { Animatable(0f) }
    LaunchedEffect(boardState.activeTransfers) {
        if (boardState.activeTransfers.isNotEmpty()) {
            transferProgress.snapTo(0f)
            transferProgress.animateTo(1f, tween(durationMillis = 200, easing = FastOutSlowInEasing))
        } else {
            transferProgress.snapTo(0f)
        }
    }

    val burstProgress = remember { Animatable(0f) }
    LaunchedEffect(boardState.activeCompletions) {
        if (boardState.activeCompletions.isNotEmpty()) {
            burstProgress.snapTo(0f)
            burstProgress.animateTo(1f, tween(durationMillis = 300, easing = FastOutSlowInEasing))
        } else {
            burstProgress.snapTo(0f)
        }
    }

    fun findHoveredEmptyCell(fingerInWindow: Offset): Int? {
        val coords = boardCoords ?: return null
        if (!coords.isAttached || coords.size.width <= 0 || coords.size.height <= 0) return null
        val liftedInBoard = coords.windowToLocal(fingerInWindow - Offset(0f, liftOffsetPx))
        var bestIdx: Int? = null
        var bestDist = Float.MAX_VALUE
        for (i in boardState.board.indices) {
            if (boardState.board[i] != null) continue
            val (cellCenter, cellRadius) = computeCellGeometryInBoard(
                cellIndex = i,
                size = coords.size,
                rows = boardState.rows,
                cols = boardState.cols
            )
            val d = hypot(liftedInBoard.x - cellCenter.x, liftedInBoard.y - cellCenter.y)
            if (d <= cellRadius * 1.45f && d < bestDist) {
                bestDist = d
                bestIdx = i
            }
        }
        return bestIdx
    }

    TableclothBackdrop(
        theme = activeTableTheme,
        showCurvedServingCounter = true
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .onGloballyPositioned { coords -> overlayCoords = coords }
        ) {
            Scaffold(
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                containerColor = Color.Transparent,
                contentColor = MaterialTheme.colorScheme.onBackground
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .statusBarsPadding()
                        .navigationBarsPadding(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 580.dp)
                            .fillMaxSize()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // 1. Compact Floating Top HUD over Peach Wall
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                CandyCircleIconButton(
                                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = stringResource(R.string.action_back),
                                    containerColor = Color(0xFF9C7A68),
                                    lipColor = Color(0xFF725444),
                                    onClick = onBack,
                                    size = 44.dp,
                                    modifier = Modifier.testTag("board_back_button")
                                )

                                ScallopedLevelRibbon(
                                    title = when (boardState.mode) {
                                        GameMode.CLASSIC -> "Level ${boardState.levelNumber}"
                                        GameMode.ENDLESS -> stringResource(R.string.mode_endless)
                                        GameMode.DAILY -> stringResource(R.string.mode_daily)
                                    },
                                    subtitle = if (boardState.mode == GameMode.ENDLESS) {
                                        "Score ${boardState.score} • Best ${maxOf(progress.endlessBestScore, boardState.score)}"
                                    } else {
                                        "Score ${boardState.score}"
                                    },
                                    ribbonColor = MaterialTheme.colorScheme.primary,
                                    lipColor = Color(0xFFB3384B)
                                )

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    CoinPill(coins = progress.coins)
                                    CandyCircleIconButton(
                                        icon = Icons.Rounded.Refresh,
                                        contentDescription = stringResource(R.string.action_retry),
                                        containerColor = Color(0xFFE79B38),
                                        lipColor = Color(0xFFB97117),
                                        onClick = onRetry,
                                        size = 44.dp,
                                        modifier = Modifier.testTag("board_restart_button")
                                    )
                                }
                            }

                            // Target Progress Pill
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                                contentColor = MaterialTheme.colorScheme.onSurface,
                                tonalElevation = 2.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(
                                        1.5.dp,
                                        MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                                        CircleShape
                                    )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(modifier = Modifier.size(30.dp)) {
                                        CakeBadgeCanvas(
                                            flavor = boardState.activeFlavors.firstOrNull()
                                                ?: CakeFlavor.STRAWBERRY_SHORTCAKE,
                                            unlocked = true
                                        )
                                    }
                                    Text(
                                        text = if (boardState.mode == GameMode.ENDLESS) {
                                            "Cakes: ${boardState.cakesCompleted}"
                                        } else {
                                            "${boardState.cakesCompleted} / ${boardState.targetCakes}"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (boardState.mode != GameMode.ENDLESS) {
                                        val fraction = (boardState.cakesCompleted.toFloat() / boardState.targetCakes.coerceAtLeast(1))
                                            .coerceIn(0f, 1f)
                                        LinearProgressIndicator(
                                            progress = { fraction },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(10.dp)
                                                .clip(CircleShape),
                                            color = Color(0xFF48BC7C),
                                            trackColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                        )
                                        Icon(
                                            imageVector = Icons.Rounded.Star,
                                            contentDescription = null,
                                            tint = patisserie.coinGold,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    } else {
                                        Spacer(modifier = Modifier.weight(1f))
                                        Text(
                                            text = "Relaxed Mode",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.tertiary
                                        )
                                    }
                                }
                            }

                            val bannerText = when (boardState.boosterMode) {
                                is ActiveBoosterMode.HammerTarget -> "Tap any cake plate to clear it"
                                is ActiveBoosterMode.SuperHammerTarget -> "Tap any plate to smash a 3x3 cross area"
                                is ActiveBoosterMode.PipingBagTarget -> "Tap any incomplete cake to frost & complete it"
                                is ActiveBoosterMode.OvenBlastTarget -> "Tap any plate to vaporize the entire row"
                                is ActiveBoosterMode.RainbowGlazeTarget -> "Tap any plate to apply Wild Rainbow Glaze"
                                is ActiveBoosterMode.MoveSelectSource -> "Tap a plate on the board to relocate"
                                is ActiveBoosterMode.MoveSelectDest -> "Now tap an empty well to place it"
                                ActiveBoosterMode.None -> null
                            }
                            AnimatedVisibility(
                                visible = bannerText != null,
                                enter = fadeIn(tween(150)),
                                exit = fadeOut(tween(150))
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (boardState.boosterMode != ActiveBoosterMode.None) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.tertiaryContainer
                                    },
                                    contentColor = if (boardState.boosterMode != ActiveBoosterMode.None) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onTertiaryContainer
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = bannerText.orEmpty(),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (boardState.boosterMode != ActiveBoosterMode.None) {
                                                MaterialTheme.colorScheme.onPrimaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onTertiaryContainer
                                            },
                                            modifier = Modifier.weight(1f),
                                            textAlign = TextAlign.Center
                                        )
                                        if (boardState.boosterMode != ActiveBoosterMode.None) {
                                            IconButton(
                                                onClick = onCancelBooster,
                                                modifier = Modifier.size(26.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Close,
                                                    contentDescription = "Cancel booster",
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // 2. Tilted 3D-Perspective Grid of Molded Cake Trays (BoardLayout)
                        BoardLayout(
                            boardState = boardState,
                            tableTheme = activeTableTheme,
                            patisserie = patisserie,
                            hoveredCellIndex = hoveredCellIndex,
                            transferProgress = transferProgress.value,
                            burstProgress = burstProgress.value,
                            onBoardCoordsChanged = { coords -> boardCoords = coords },
                            onTapBoardCell = onTapBoardCell,
                            modifier = Modifier
                                .weight(1f, fill = true)
                                .fillMaxWidth()
                        )

                        // 3. Sculpted 3D Patisserie Serving Tray + Compact Counter Boosters
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CakeServingTray(
                                dock = boardState.dock,
                                selectedDockIndex = boardState.selectedDockIndex,
                                draggingDockIndex = draggingDockIndex,
                                isAnimatingCascade = boardState.isAnimatingCascade,
                                status = boardState.status,
                                tableTheme = activeTableTheme,
                                patisserie = patisserie,
                                onDockCoordsChanged = { idx, coords -> dockCoordsMap[idx] = coords },
                                onTapDock = onSelectDock,
                                onDragStart = { dockIdx, startOffset ->
                                    draggingDockIndex = dockIdx
                                    dragStartLocal = startOffset
                                    dragAccumDelta = Offset.Zero
                                    val slotCoords = dockCoordsMap[dockIdx]
                                    if (slotCoords != null && slotCoords.isAttached) {
                                        dragFingerInWindow = slotCoords.localToWindow(startOffset)
                                    }
                                    hoveredCellIndex = findHoveredEmptyCell(dragFingerInWindow)
                                    onSelectDock(dockIdx)
                                },
                                onDragDelta = { dragAmount ->
                                    val dockIdx = draggingDockIndex
                                    dragAccumDelta += dragAmount
                                    val slotCoords = dockIdx?.let { dockCoordsMap[it] }
                                    dragFingerInWindow = if (slotCoords != null && slotCoords.isAttached) {
                                        slotCoords.localToWindow(dragStartLocal + dragAccumDelta)
                                    } else {
                                        dragFingerInWindow + dragAmount
                                    }
                                    hoveredCellIndex = findHoveredEmptyCell(dragFingerInWindow)
                                },
                                onDragEnd = {
                                    val targetCell = hoveredCellIndex
                                    val releasedIdx = draggingDockIndex
                                    draggingDockIndex = null
                                    hoveredCellIndex = null
                                    if (releasedIdx != null && targetCell != null) {
                                        onPlaceDockPlate(releasedIdx, targetCell)
                                    }
                                },
                                onDragCancel = {
                                    draggingDockIndex = null
                                    hoveredCellIndex = null
                                }
                            )

                            // Compact Glossy Candy Boosters with Scroll Arrows & Clear Coin Cost Pill
                            val boosterScrollState = rememberScrollState()
                            val coroutineScope = rememberCoroutineScope()

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                // Left Scroll Button (<)
                                CandyCircleIconButton(
                                    icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                    contentDescription = "Scroll Left",
                                    containerColor = Color(0xFF8D6E63),
                                    lipColor = Color(0xFF5D4037),
                                    onClick = {
                                        coroutineScope.launch {
                                            boosterScrollState.animateScrollTo((boosterScrollState.value - 140).coerceAtLeast(0))
                                        }
                                    },
                                    size = 38.dp
                                )

                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .horizontalScroll(boosterScrollState)
                                        .padding(vertical = 2.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CandyBoosterButton(
                                        modifier = Modifier
                                            .width(104.dp)
                                            .testTag("booster_hammer"),
                                        icon = Icons.Rounded.Construction,
                                        label = stringResource(R.string.booster_hammer),
                                        count = progress.hammerCount,
                                        costCoins = BoosterType.HAMMER.costCoins,
                                        active = boardState.boosterMode is ActiveBoosterMode.HammerTarget,
                                        enabled = !boardState.isAnimatingCascade && boardState.board.any { it != null },
                                        containerColor = Color(0xFFE96D82),
                                        lipColor = Color(0xFFBD4358),
                                        onClick = { onActivateBooster(BoosterType.HAMMER) }
                                    )
                                    CandyBoosterButton(
                                        modifier = Modifier
                                            .width(116.dp)
                                            .testTag("booster_super_hammer"),
                                        icon = Icons.Rounded.Build,
                                        label = stringResource(R.string.booster_super_hammer),
                                        count = progress.superHammerCount,
                                        costCoins = BoosterType.SUPER_HAMMER.costCoins,
                                        active = boardState.boosterMode is ActiveBoosterMode.SuperHammerTarget,
                                        enabled = !boardState.isAnimatingCascade && boardState.board.any { it != null },
                                        containerColor = Color(0xFFD32F2F),
                                        lipColor = Color(0xFF9A0007),
                                        onClick = { onActivateBooster(BoosterType.SUPER_HAMMER) }
                                    )
                                    CandyBoosterButton(
                                        modifier = Modifier
                                            .width(110.dp)
                                            .testTag("booster_piping_bag"),
                                        icon = Icons.Rounded.Brush,
                                        label = stringResource(R.string.booster_piping_bag),
                                        count = progress.pipingBagCount,
                                        costCoins = BoosterType.PIPING_BAG.costCoins,
                                        active = boardState.boosterMode is ActiveBoosterMode.PipingBagTarget,
                                        enabled = !boardState.isAnimatingCascade && boardState.board.any { it != null && it.totalSlices < 6 },
                                        containerColor = Color(0xFF9C27B0),
                                        lipColor = Color(0xFF6A0080),
                                        onClick = { onActivateBooster(BoosterType.PIPING_BAG) }
                                    )
                                    CandyBoosterButton(
                                        modifier = Modifier
                                            .width(112.dp)
                                            .testTag("booster_oven_blast"),
                                        icon = Icons.Rounded.LocalFireDepartment,
                                        label = stringResource(R.string.booster_oven_blast),
                                        count = progress.ovenBlastCount,
                                        costCoins = BoosterType.OVEN_BLAST.costCoins,
                                        active = boardState.boosterMode is ActiveBoosterMode.OvenBlastTarget,
                                        enabled = !boardState.isAnimatingCascade && boardState.board.any { it != null },
                                        containerColor = Color(0xFFF4511E),
                                        lipColor = Color(0xFFB91400),
                                        onClick = { onActivateBooster(BoosterType.OVEN_BLAST) }
                                    )
                                    CandyBoosterButton(
                                        modifier = Modifier
                                            .width(120.dp)
                                            .testTag("booster_rainbow_glaze"),
                                        icon = Icons.Rounded.AutoAwesome,
                                        label = stringResource(R.string.booster_rainbow_glaze),
                                        count = progress.rainbowGlazeCount,
                                        costCoins = BoosterType.RAINBOW_GLAZE.costCoins,
                                        active = boardState.boosterMode is ActiveBoosterMode.RainbowGlazeTarget,
                                        enabled = !boardState.isAnimatingCascade && boardState.board.any { it != null },
                                        containerColor = Color(0xFF00897B),
                                        lipColor = Color(0xFF00564D),
                                        onClick = { onActivateBooster(BoosterType.RAINBOW_GLAZE) }
                                    )
                                    CandyBoosterButton(
                                        modifier = Modifier
                                            .width(104.dp)
                                            .testTag("booster_shuffle"),
                                        icon = Icons.Rounded.Shuffle,
                                        label = stringResource(R.string.booster_shuffle),
                                        count = progress.shuffleCount,
                                        costCoins = BoosterType.SHUFFLE.costCoins,
                                        active = false,
                                        enabled = !boardState.isAnimatingCascade && boardState.dock.any { it != null },
                                        containerColor = Color(0xFFE79B38),
                                        lipColor = Color(0xFFB97117),
                                        onClick = { onActivateBooster(BoosterType.SHUFFLE) }
                                    )
                                    CandyBoosterButton(
                                        modifier = Modifier
                                            .width(104.dp)
                                            .testTag("booster_move"),
                                        icon = Icons.Rounded.OpenWith,
                                        label = stringResource(R.string.booster_move),
                                        count = progress.moveCount,
                                        costCoins = BoosterType.MOVE_PLATE.costCoins,
                                        active = boardState.boosterMode is ActiveBoosterMode.MoveSelectSource ||
                                            boardState.boosterMode is ActiveBoosterMode.MoveSelectDest,
                                        enabled = !boardState.isAnimatingCascade &&
                                            boardState.board.any { it != null } &&
                                            boardState.board.any { it == null },
                                        containerColor = Color(0xFF5FA6E8),
                                        lipColor = Color(0xFF3478B8),
                                        onClick = { onActivateBooster(BoosterType.MOVE_PLATE) }
                                    )
                                }

                                // Right Scroll Button (>)
                                CandyCircleIconButton(
                                    icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = "Scroll Right",
                                    containerColor = Color(0xFF8D6E63),
                                    lipColor = Color(0xFF5D4037),
                                    onClick = {
                                        coroutineScope.launch {
                                            boosterScrollState.animateScrollTo((boosterScrollState.value + 140).coerceAtMost(boosterScrollState.maxValue))
                                        }
                                    },
                                    size = 38.dp
                                )
                            }
                        }
                    }
                }
            }

            // Elevated Floating 3D Plate during Drag-and-Drop
            val activeDragIdx = draggingDockIndex
            val activeDragPlate = activeDragIdx?.let { boardState.dock.getOrNull(it) }
            if (activeDragIdx != null && activeDragPlate != null) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val targetWindow = dragFingerInWindow - Offset(0f, liftOffsetPx)
                    val plateCenter = overlayCoords?.takeIf { it.isAttached }?.windowToLocal(targetWindow)
                        ?: targetWindow
                    val radius = 46.dp.toPx()
                    with(CakeCanvasDrawer) {
                        drawPlateWithSlices(
                            center = plateCenter,
                            radius = radius,
                            plate = activeDragPlate,
                            colors = patisserie,
                            selected = true,
                            scale = 1.08f,
                            seedSalt = 41 + activeDragIdx
                        )
                    }
                }
            }

            // Concept 3: Whimsical Floating Pastry Chef & Macaron Combo Popup Overlay (Non-intrusive, floating)
            val currentGainBanner = boardState.lastGainBanner
            AnimatedVisibility(
                visible = currentGainBanner != null,
                enter = fadeIn(tween(200)) + scaleIn(initialScale = 0.8f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)),
                exit = fadeOut(tween(300)) + scaleOut(targetScale = 0.9f),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 130.dp)
            ) {
                Surface(
                    shape = MaterialTheme.shapes.extraLarge,
                    color = Color(0xFFFFF8E1),
                    contentColor = Color(0xFF5D4037),
                    shadowElevation = 8.dp,
                    border = BorderStroke(2.dp, Color(0xFFFFB74D)),
                    modifier = Modifier.widthIn(max = 320.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFFFFCC80),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color(0xFFE65100),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Patisserie Special!",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFE65100),
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = currentGainBanner.orEmpty(),
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFF3E2723),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }

    when (val status = boardState.status) {
        is GameStatus.LevelWon -> {
            LevelWonDialog(
                mode = boardState.mode,
                levelNumber = boardState.levelNumber,
                score = boardState.score,
                status = status,
                onNextLevel = onNextLevel,
                onBackHome = onBack
            )
        }
        is GameStatus.OutOfSpace -> {
            if (boardState.boosterMode == ActiveBoosterMode.None) {
                OutOfSpaceDialog(
                    coins = progress.coins,
                    hammerCount = progress.hammerCount,
                    onUseHammer = { onActivateBooster(BoosterType.HAMMER) },
                    onRetry = onRetry,
                    onBackHome = onBack
                )
            }
        }
        GameStatus.Playing -> Unit
    }
}

@Composable
private fun CandyBoosterButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    count: Int,
    costCoins: Int,
    active: Boolean,
    enabled: Boolean,
    containerColor: Color,
    lipColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.height(50.dp)
    ) {
        CandyButton(
            onClick = onClick,
            enabled = enabled,
            containerColor = if (active) Color(0xFF48BC7C) else containerColor,
            lipColor = if (active) Color(0xFF288E56) else lipColor,
            cornerRadius = 18.dp,
            lipHeight = 4.dp,
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 5.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Column {
                    Text(
                        text = label,
                        style = candyTextStyle(MaterialTheme.typography.labelSmall),
                        color = Color.White
                    )
                    Text(
                        text = if (count > 0) "Have: $count" else "Free / Buy",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
        }

        // Top-left coin cost badge
        Surface(
            shape = CircleShape,
            color = Color(0xFFFFF176),
            contentColor = Color(0xFF5D4037),
            shadowElevation = 3.dp,
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = 2.dp, y = (-4).dp)
        ) {
            Text(
                text = "$costCoins c",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
            )
        }
    }
}

@Composable
private fun LevelWonDialog(
    mode: GameMode,
    levelNumber: Int,
    score: Int,
    status: GameStatus.LevelWon,
    onNextLevel: () -> Unit,
    onBackHome: () -> Unit
) {
    val patisserie = PatisserieTheme.colors
    Dialog(onDismissRequest = {}) {
        Card(
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (s in 1..3) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = if (s <= status.stars) patisserie.coinGold else MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(38.dp)
                        )
                    }
                }
                Text(
                    text = if (mode == GameMode.DAILY) "Daily Challenge Complete!" else "Level $levelNumber Complete!",
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Score: $score  •  +${status.bonusCoins} Bonus Coins",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.secondary
                )

                if (status.maxCombo > 1) {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = Color(0xFFFFF3E0),
                        border = BorderStroke(1.5.dp, Color(0xFFFFB74D)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "🔥 Max Combo: x${status.maxCombo}!",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFFE65100),
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Combo Bonus: +${status.comboBonusCoins} Coins  •  +${status.comboBonusScore} Pts",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFBF360C)
                            )
                        }
                    }
                }

                if (status.newlyUnlockedFlavor != null) {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(modifier = Modifier.size(56.dp)) {
                                CakeBadgeCanvas(flavor = status.newlyUnlockedFlavor, unlocked = true)
                            }
                            Column {
                                Text(
                                    text = "New ${status.newlyUnlockedFlavor.pastryType.label} Unlocked!",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "${status.newlyUnlockedFlavor.displayName} (${status.newlyUnlockedFlavor.originRegion})",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }
                    }
                }

                if (mode == GameMode.CLASSIC) {
                    CandyButton(
                        onClick = onNextLevel,
                        containerColor = Color(0xFF48BC7C),
                        lipColor = Color(0xFF288E56),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("next_level_button")
                    ) {
                        Text(
                            text = stringResource(R.string.action_next_level),
                            style = candyTextStyle(MaterialTheme.typography.titleLarge),
                            color = Color.White
                        )
                    }
                }
                OutlinedButton(
                    onClick = onBackHome,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("win_home_button"),
                    shape = MaterialTheme.shapes.large
                ) {
                    Text("Back to Bakery")
                }
            }
        }
    }
}

@Composable
private fun OutOfSpaceDialog(
    coins: Int,
    hammerCount: Int,
    onUseHammer: () -> Unit,
    onRetry: () -> Unit,
    onBackHome: () -> Unit
) {
    val canHammer = hammerCount > 0 || coins >= BoosterType.HAMMER.costCoins
    Dialog(onDismissRequest = {}) {
        Card(
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Tray Full!",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "No empty wells remain on the tray. Clear a plate with Hammer or start fresh.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                if (canHammer) {
                    CandyButton(
                        onClick = onUseHammer,
                        containerColor = Color(0xFFE96D82),
                        lipColor = Color(0xFFBD4358),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("rescue_hammer_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(imageVector = Icons.Rounded.Construction, contentDescription = null, tint = Color.White)
                            Text(
                                text = if (hammerCount > 0) "Use Hammer (x$hammerCount)" else "Use Hammer (${BoosterType.HAMMER.costCoins} Coins)",
                                style = candyTextStyle(MaterialTheme.typography.titleMedium),
                                color = Color.White
                            )
                        }
                    }
                }
                CandyButton(
                    onClick = onRetry,
                    containerColor = Color(0xFF5FA6E8),
                    lipColor = Color(0xFF3478B8),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("out_of_space_retry_button")
                ) {
                    Text(
                        text = stringResource(R.string.action_retry),
                        style = candyTextStyle(MaterialTheme.typography.titleMedium),
                        color = Color.White
                    )
                }
                OutlinedButton(
                    onClick = onBackHome,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = MaterialTheme.shapes.large
                ) {
                    Text("Back to Bakery")
                }
            }
        }
    }
}
