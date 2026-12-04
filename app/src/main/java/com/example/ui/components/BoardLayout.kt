package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.game.ActiveBoosterMode
import com.example.game.GameStatus
import com.example.game.PlateState
import com.example.game.TableTheme
import com.example.ui.BoardUiState
import com.example.ui.theme.PatisserieColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin

fun computeCellGeometryInBoard(
    cellIndex: Int,
    size: IntSize,
    rows: Int,
    cols: Int
): Pair<Offset, Float> {
    val pad = min(size.width, size.height) * 0.052f
    val innerW = (size.width - pad * 2f).coerceAtLeast(1f)
    val innerH = (size.height - pad * 2f - 10f).coerceAtLeast(1f)
    val cellW = innerW / cols.coerceAtLeast(1)
    val cellH = innerH / rows.coerceAtLeast(1)
    val r = cellIndex / cols.coerceAtLeast(1)
    val c = cellIndex % cols.coerceAtLeast(1)
    val center = Offset(
        x = pad + c * cellW + cellW / 2f,
        y = pad + r * cellH + cellH / 2f
    )
    val radius = min(cellW, cellH / CakeCanvasDrawer.TILT_Y) * 0.44f
    return center to radius
}

/**
 * Tilted 3D-perspective grid of cake trays rendered inside a [Box] container
 * with CSS-like layered drop shadows, extruded 3D rounded tray lip, diagonal glossy
 * surface reflections, rounded inner bevel edges, and procedural drooping-icing animations.
 */
@Composable
fun BoardLayout(
    boardState: BoardUiState,
    tableTheme: TableTheme,
    patisserie: PatisserieColors,
    hoveredCellIndex: Int?,
    transferProgress: Float,
    burstProgress: Float,
    onBoardCoordsChanged: (LayoutCoordinates) -> Unit,
    onTapBoardCell: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var boardSizePx by remember { mutableStateOf(IntSize.Zero) }

    // Event-driven drooping icing + settle bounce animation on plate placement / slice merge
    val droopAnim = remember { Animatable(1f) }
    LaunchedEffect(boardState.droopAnimNonce) {
        if (boardState.droopAnimNonce > 0L) {
            droopAnim.snapTo(0.06f)
            droopAnim.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.50f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        } else {
            droopAnim.snapTo(1f)
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        val boardRatio = (boardState.cols.toFloat() / (boardState.rows.toFloat() * CakeCanvasDrawer.TILT_Y))
            .coerceIn(0.76f, 1.32f)
        val maxW = maxWidth
        val maxH = maxHeight
        val fittedWidth = if (maxW / maxH > boardRatio) maxH * boardRatio else maxW
        val fittedHeight = fittedWidth / boardRatio

        // Tilted 3D-perspective Box tray container
        Box(
            modifier = Modifier
                .size(width = fittedWidth, height = fittedHeight)
                .graphicsLayer {
                    rotationX = 11f
                    cameraDistance = 15f * density
                }
                .testTag("game_board_canvas")
                .onGloballyPositioned { coords ->
                    boardSizePx = coords.size
                    onBoardCoordsChanged(coords)
                }
                .drawWithCache {
                    val lipPx = 11.dp.toPx()
                    val cornerPx = 30.dp.toPx()
                    val corner = CornerRadius(cornerPx, cornerPx)
                    val faceH = (size.height - lipPx).coerceAtLeast(1f)

                    val trayClip = Path().apply {
                        addRoundRect(
                            RoundRect(
                                rect = Rect(0f, 0f, size.width, faceH),
                                cornerRadius = corner
                            )
                        )
                    }

                    val lipBrush = Brush.horizontalGradient(
                        colors = listOf(
                            lerp(tableTheme.trayLipColor, Color.Black, 0.14f),
                            lerp(tableTheme.trayLipColor, Color.White, 0.12f),
                            tableTheme.trayLipColor,
                            lerp(tableTheme.trayLipColor, Color.Black, 0.16f)
                        )
                    )

                    val faceBrush = Brush.linearGradient(
                        colors = listOf(
                            lerp(tableTheme.traySurfaceColor, Color.White, 0.22f),
                            tableTheme.traySurfaceColor,
                            lerp(tableTheme.traySurfaceColor, tableTheme.trayLipColor, 0.22f)
                        ),
                        start = Offset.Zero,
                        end = Offset(size.width, faceH)
                    )

                    val glossyReflectionBrush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.26f),
                            Color.White.copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        start = Offset(size.width * 0.08f, 0f),
                        end = Offset(size.width * 0.78f, faceH * 0.62f)
                    )

                    val rimBevelBrush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.85f),
                            tableTheme.trayBorderColor.copy(alpha = 0.72f),
                            tableTheme.trayLipColor.copy(alpha = 0.55f)
                        )
                    )

                    onDrawBehind {
                        // CSS-like multi-layered ambient drop shadow
                        drawRoundRect(
                            color = Color(0x1E180E32),
                            topLeft = Offset(-3.dp.toPx(), lipPx + 6.dp.toPx()),
                            size = Size(size.width + 6.dp.toPx(), faceH + 2.dp.toPx()),
                            cornerRadius = corner
                        )
                        drawRoundRect(
                            color = Color(0x341D1138),
                            topLeft = Offset(0f, lipPx + 3.dp.toPx()),
                            size = Size(size.width, faceH),
                            cornerRadius = corner
                        )

                        // Extruded 3D molded rounded bottom lip
                        drawRoundRect(
                            brush = lipBrush,
                            topLeft = Offset(0f, lipPx),
                            size = Size(size.width, faceH),
                            cornerRadius = corner
                        )

                        // Glossy tray face with clipped diagonal specular sheen + inner edge highlight
                        clipPath(trayClip) {
                            drawRect(brush = faceBrush, size = Size(size.width, faceH))
                            drawRect(brush = glossyReflectionBrush, size = Size(size.width, faceH))

                            // Soft upper-left inner glow highlight strip
                            drawRoundRect(
                                color = Color.White.copy(alpha = 0.42f),
                                topLeft = Offset(2.dp.toPx(), 2.dp.toPx()),
                                size = Size(size.width - 4.dp.toPx(), faceH - 4.dp.toPx()),
                                cornerRadius = corner,
                                style = Stroke(width = 3.dp.toPx())
                            )
                        }

                        // Rounded outer edge gradient stroke
                        drawRoundRect(
                            brush = rimBevelBrush,
                            topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                            size = Size(size.width - 2.dp.toPx(), faceH - 2.dp.toPx()),
                            cornerRadius = corner,
                            style = Stroke(width = 2.6.dp.toPx())
                        )
                    }
                }
                .pointerInput(
                    boardState.rows,
                    boardState.cols,
                    boardState.boosterMode,
                    boardState.selectedDockIndex
                ) {
                    detectTapGestures { tapOffset ->
                        if (boardSizePx.width <= 0) return@detectTapGestures
                        var nearestIdx: Int? = null
                        var nearestDist = Float.MAX_VALUE
                        for (idx in boardState.board.indices) {
                            val (c, r) = computeCellGeometryInBoard(
                                cellIndex = idx,
                                size = boardSizePx,
                                rows = boardState.rows,
                                cols = boardState.cols
                            )
                            val d = hypot(tapOffset.x - c.x, tapOffset.y - c.y)
                            if (d <= r * 1.18f && d < nearestDist) {
                                nearestDist = d
                                nearestIdx = idx
                            }
                        }
                        if (nearestIdx != null) {
                            onTapBoardCell(nearestIdx)
                        }
                    }
                }
        ) {
            // Dynamic board layer: molded wells, 3D plates with procedural drooping icing, swoosh trails, burst
            Canvas(modifier = Modifier.fillMaxSize()) {
                val intSize = IntSize(size.width.toInt(), size.height.toInt())
                val droopProgress = droopAnim.value

                for (i in boardState.board.indices) {
                    val (center, radius) = computeCellGeometryInBoard(
                        cellIndex = i,
                        size = intSize,
                        rows = boardState.rows,
                        cols = boardState.cols
                    )
                    val plate = boardState.board[i]
                    val isHoverTarget = hoveredCellIndex == i && plate == null
                    val isMoveDestHighlight =
                        boardState.boosterMode is ActiveBoosterMode.MoveSelectDest && plate == null
                    val isTapTargetHighlight =
                        boardState.selectedDockIndex != null && plate == null

                    with(CakeCanvasDrawer) {
                        drawEmptyCoaster(
                            center = center,
                            radius = radius,
                            colors = patisserie,
                            highlighted = isHoverTarget || isMoveDestHighlight || isTapTargetHighlight,
                            highlightColor = if (isHoverTarget) {
                                Color.White
                            } else {
                                Color.White.copy(alpha = 0.65f)
                            },
                            tableTheme = tableTheme
                        )

                        if (plate != null) {
                            val boosterRing = when (val b = boardState.boosterMode) {
                                is ActiveBoosterMode.HammerTarget -> Color(0xFFFF385C)
                                is ActiveBoosterMode.SuperHammerTarget -> Color(0xFFD32F2F)
                                is ActiveBoosterMode.PipingBagTarget -> Color(0xFF9C27B0)
                                is ActiveBoosterMode.OvenBlastTarget -> Color(0xFFF4511E)
                                is ActiveBoosterMode.RainbowGlazeTarget -> Color(0xFF00897B)
                                is ActiveBoosterMode.MoveSelectSource -> patisserie.coinGold
                                is ActiveBoosterMode.MoveSelectDest ->
                                    if (b.sourceCell == i) Color.White else null
                                ActiveBoosterMode.None -> null
                            }
                            val isDroopingCell = i in boardState.droopCells
                            val settleBounceScale = if (isDroopingCell && droopProgress < 0.99f) {
                                1f + 0.09f * sin(droopProgress * PI.toFloat()).coerceAtLeast(0f)
                            } else {
                                1f
                            }
                            drawPlateWithSlices(
                                center = center,
                                radius = radius,
                                plate = plate,
                                colors = patisserie,
                                boosterHighlight = boosterRing,
                                scale = settleBounceScale,
                                icingDroopProgress = if (isDroopingCell) droopProgress else 1f,
                                seedSalt = i
                            )
                        }
                    }
                }

                // Luminous White Swoosh + 4-Point Sparkle Trail + Hopping 3D Slice
                val t = transferProgress
                if (boardState.activeTransfers.isNotEmpty() && t > 0f) {
                    for (anim in boardState.activeTransfers) {
                        val (fromCenter, radius) = computeCellGeometryInBoard(
                            cellIndex = anim.fromCell,
                            size = intSize,
                            rows = boardState.rows,
                            cols = boardState.cols
                        )
                        val (toCenter, _) = computeCellGeometryInBoard(
                            cellIndex = anim.toCell,
                            size = intSize,
                            rows = boardState.rows,
                            cols = boardState.cols
                        )
                        val arcLift = (1f - (2f * t - 1f) * (2f * t - 1f)) * radius * 0.95f
                        val groundCenter = Offset(
                            x = fromCenter.x + (toCenter.x - fromCenter.x) * t,
                            y = fromCenter.y + (toCenter.y - fromCenter.y) * t
                        )
                        val currentCenter = groundCenter - Offset(0f, arcLift)

                        with(CakeCanvasDrawer) {
                            drawTransferMagicTrail(
                                fromCenter = fromCenter,
                                toCenter = toCenter,
                                progress = t,
                                radius = radius
                            )
                            draw3DCakeWedgePrism(
                                center = currentCenter,
                                cakeRx = radius * 0.76f,
                                wallHeight = radius * 0.34f,
                                startAngle = -115f + t * 50f,
                                sweepAngle = 57f,
                                flavor = anim.flavor,
                                icingDroopProgress = 0.85f,
                                seed = anim.fromCell + anim.toCell
                            )
                        }
                    }
                }

                // 6-Slice Cake Completion Star & Sparkle Burst
                val bt = burstProgress
                if (boardState.activeCompletions.isNotEmpty() && bt > 0f) {
                    for (event in boardState.activeCompletions) {
                        val (center, radius) = computeCellGeometryInBoard(
                            cellIndex = event.cellIndex,
                            size = intSize,
                            rows = boardState.rows,
                            cols = boardState.cols
                        )
                        val ringRx = radius * (0.85f + bt * 0.72f)
                        val ringRy = ringRx * CakeCanvasDrawer.TILT_Y
                        drawOval(
                            color = Color.White.copy(alpha = (1f - bt) * 0.92f),
                            topLeft = Offset(center.x - ringRx, center.y - ringRy),
                            size = Size(ringRx * 2f, ringRy * 2f),
                            style = Stroke(width = 6.dp.toPx() * (1f - bt * 0.6f))
                        )
                        for (p in 0 until 8) {
                            val angle = p * (PI / 4.0) + bt * 0.45
                            val dist = radius * (0.4f + bt * 0.98f)
                            val dotPos = Offset(
                                x = center.x + (cos(angle) * dist).toFloat(),
                                y = center.y + (sin(angle) * dist * CakeCanvasDrawer.TILT_Y).toFloat() - bt * 18.dp.toPx()
                            )
                            with(CakeCanvasDrawer) {
                                drawFourPointStar(
                                    center = dotPos,
                                    size = 7.dp.toPx() * (1f - bt * 0.45f),
                                    color = if (p % 2 == 0) Color.White else patisserie.coinGold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Sculpted 3D Patisserie Serving Tray for the 3 upcoming cake plates.
 * Features a tilted 3D porcelain-and-gold platter with CSS-like glossy reflections,
 * rounded beveled rim edges, recessed circular coasters, and drag-and-drop support.
 */
@Composable
fun CakeServingTray(
    dock: List<PlateState?>,
    selectedDockIndex: Int?,
    draggingDockIndex: Int?,
    isAnimatingCascade: Boolean,
    status: GameStatus,
    tableTheme: TableTheme,
    patisserie: PatisserieColors,
    onDockCoordsChanged: (Int, LayoutCoordinates) -> Unit,
    onTapDock: (Int) -> Unit,
    onDragStart: (Int, Offset) -> Unit,
    onDragDelta: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(114.dp)
            .graphicsLayer {
                rotationX = 7f
                cameraDistance = 14f * density
            }
            .drawWithCache {
                val lipPx = 9.dp.toPx()
                val faceH = (size.height - lipPx).coerceAtLeast(1f)
                val cornerPx = (faceH * 0.46f).coerceAtLeast(24.dp.toPx())
                val corner = CornerRadius(cornerPx, cornerPx)

                val platterClip = Path().apply {
                    addRoundRect(
                        RoundRect(
                            rect = Rect(0f, 0f, size.width, faceH),
                            cornerRadius = corner
                        )
                    )
                }

                val lipBrush = Brush.horizontalGradient(
                    colors = listOf(
                        lerp(tableTheme.counterEdgeColor, Color(0xFF4A250A), 0.35f),
                        lerp(tableTheme.servingTableShadow, tableTheme.counterHighlightColor, 0.28f),
                        lerp(tableTheme.counterEdgeColor, Color(0xFF4A250A), 0.30f)
                    )
                )

                val platterSurfaceBrush = Brush.linearGradient(
                    colors = listOf(
                        tableTheme.platterTopColor,
                        lerp(tableTheme.platterTopColor, tableTheme.platterBottomColor, 0.45f),
                        tableTheme.platterBottomColor
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(size.width * 0.85f, faceH)
                )

                val glossySheenBrush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.65f),
                        Color.White.copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    start = Offset(size.width * 0.12f, 0f),
                    end = Offset(size.width * 0.68f, faceH * 0.85f)
                )

                val rimGoldBrush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.95f),
                        tableTheme.counterHighlightColor.copy(alpha = 0.88f),
                        lerp(tableTheme.counterEdgeColor, Color.White, 0.15f)
                    )
                )

                onDrawBehind {
                    // Grounded ambient shadow on the golden wooden serving counter
                    drawRoundRect(
                        color = Color(0x362C1404),
                        topLeft = Offset(2.dp.toPx(), lipPx + 4.dp.toPx()),
                        size = Size(size.width - 4.dp.toPx(), faceH + 1.dp.toPx()),
                        cornerRadius = corner
                    )

                    // Sculpted 3D platter rim thickness
                    drawRoundRect(
                        brush = lipBrush,
                        topLeft = Offset(0f, lipPx),
                        size = Size(size.width, faceH),
                        cornerRadius = corner
                    )

                    // Glossy serving platter face matched to current stage theme
                    clipPath(platterClip) {
                        drawRect(brush = platterSurfaceBrush, size = Size(size.width, faceH))
                        drawRect(brush = glossySheenBrush, size = Size(size.width, faceH))

                        // Subtle inner recessed rim line framing all 3 coasters
                        drawRoundRect(
                            color = tableTheme.platterCoasterShadow.copy(alpha = 0.55f),
                            topLeft = Offset(6.dp.toPx(), 5.dp.toPx()),
                            size = Size(size.width - 12.dp.toPx(), faceH - 10.dp.toPx()),
                            cornerRadius = CornerRadius(cornerPx - 4.dp.toPx(), cornerPx - 4.dp.toPx()),
                            style = Stroke(width = 1.6.dp.toPx())
                        )
                    }

                    // Gold/accent-trimmed rounded outer platter border
                    drawRoundRect(
                        brush = rimGoldBrush,
                        topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                        size = Size(size.width - 2.dp.toPx(), faceH - 2.dp.toPx()),
                        cornerRadius = corner,
                        style = Stroke(width = 2.6.dp.toPx())
                    )
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp)
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (dockIdx in 0 until 3) {
                val dockPlate = dock.getOrNull(dockIdx)
                val isDraggingThis = draggingDockIndex == dockIdx
                val isSelected = selectedDockIndex == dockIdx
                val slotVerticalNudge = if (dockIdx == 1) (-3).dp else 1.dp

                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .offset(y = slotVerticalNudge)
                        .testTag("dock_slot_$dockIdx")
                        .onGloballyPositioned { coords ->
                            onDockCoordsChanged(dockIdx, coords)
                        }
                        .pointerInput(dockIdx, dockPlate, isAnimatingCascade, status) {
                            if (dockPlate == null || isAnimatingCascade) return@pointerInput
                            detectTapGestures {
                                onTapDock(dockIdx)
                            }
                        }
                        .pointerInput(dockIdx, dockPlate, isAnimatingCascade, status) {
                            if (dockPlate == null || isAnimatingCascade || status !is GameStatus.Playing) {
                                return@pointerInput
                            }
                            detectDragGestures(
                                onDragStart = { startOffset ->
                                    onDragStart(dockIdx, startOffset)
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    onDragDelta(dragAmount)
                                },
                                onDragEnd = onDragEnd,
                                onDragCancel = onDragCancel
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val r = min(size.width, size.height) * 0.44f
                        val center = Offset(size.width / 2f, size.height * 0.53f)
                        val wellRx = r * 0.94f
                        val wellRy = wellRx * CakeCanvasDrawer.TILT_Y

                        // Carved coaster recess on the serving platter
                        drawOval(
                            color = Color.White.copy(alpha = 0.85f),
                            topLeft = Offset(center.x - wellRx, center.y - wellRy + 2.dp.toPx()),
                            size = Size(wellRx * 2f, wellRy * 2f)
                        )
                        drawOval(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    lerp(tableTheme.platterTopColor, tableTheme.platterCoasterColor, 0.55f),
                                    tableTheme.platterCoasterColor,
                                    tableTheme.platterCoasterShadow
                                ),
                                center = Offset(center.x + r * 0.14f, center.y + r * 0.14f),
                                radius = wellRx * 1.15f
                            ),
                            topLeft = Offset(center.x - wellRx, center.y - wellRy),
                            size = Size(wellRx * 2f, wellRy * 2f)
                        )
                        drawOval(
                            color = tableTheme.platterCoasterShadow.copy(alpha = 0.65f),
                            topLeft = Offset(center.x - wellRx, center.y - wellRy),
                            size = Size(wellRx * 2f, wellRy * 2f),
                            style = Stroke(width = 1.5.dp.toPx())
                        )

                        if (dockPlate != null && !isDraggingThis) {
                            with(CakeCanvasDrawer) {
                                drawPlateWithSlices(
                                    center = center,
                                    radius = r,
                                    plate = dockPlate,
                                    colors = patisserie,
                                    selected = isSelected,
                                    scale = if (isSelected) 1.07f else 1f,
                                    icingDroopProgress = 1f,
                                    seedSalt = 41 + dockIdx
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
