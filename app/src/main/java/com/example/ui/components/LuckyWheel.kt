package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import com.example.game.BoosterType
import com.example.ui.WheelPrize
import com.example.ui.theme.PatisserieTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Glossy 3D patisserie prize wheel rendered on Canvas with custom gradient wedges,
 * illuminated bezel bulbs, text-free radial sector emblems, porcelain star hub, and dynamic clapper.
 */
@Composable
fun LuckyWheel(
    prizes: List<WheelPrize>,
    rotationDegrees: Float,
    clapperTiltDegrees: Float,
    isSpinning: Boolean,
    modifier: Modifier = Modifier
) {
    val patisserie = PatisserieTheme.colors

    val wedgeColors = remember {
        listOf(
            Color(0xFFFF889E),
            Color(0xFFFFD458),
            Color(0xFF72D196),
            Color(0xFF7EA2F0),
            Color(0xFFFFAA64),
            Color(0xFFBA92F0),
            Color(0xFF5ECEC0),
            Color(0xFFFF96AC)
        )
    }

    val pointerPath = remember { Path() }
    val pointerHighlightPath = remember { Path() }

    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (prizes.isEmpty()) return@Canvas
            val minDim = min(size.width, size.height)
            val radius = minDim * 0.42f
            val center = Offset(size.width * 0.5f, size.height * 0.52f)
            val sweep = 360f / prizes.size
            val rimOuter = radius + 15.dp.toPx()
            val rimInner = radius + 3.dp.toPx()

            // 1. Grounded drop shadow beneath wheel
            drawCircle(
                color = Color(0x3828120A),
                radius = rimOuter + 3.dp.toPx(),
                center = center + Offset(0f, 8.dp.toPx())
            )

            // 2. Sculpted caramel-gold bezel
            drawCircle(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFE09F2E), Color(0xFFA96814)),
                    startY = center.y - rimOuter,
                    endY = center.y + rimOuter
                ),
                radius = rimOuter,
                center = center
            )
            drawCircle(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFE485), Color(0xFFF3B73F), Color(0xFFC8801C)),
                    startY = center.y - rimOuter,
                    endY = center.y + rimOuter
                ),
                radius = rimOuter - 3.dp.toPx(),
                center = center
            )
            // Inner recessed rim shadow
            drawCircle(
                color = Color(0xFF7B4812),
                radius = rimInner,
                center = center
            )

            // 3. Rotating pie sectors with custom radial gradients & emblems
            rotate(degrees = rotationDegrees, pivot = center) {
                val arcTopLeft = Offset(center.x - radius, center.y - radius)
                val arcSize = Size(radius * 2f, radius * 2f)

                for (i in prizes.indices) {
                    val startAngle = -90f - sweep * 0.5f + i * sweep
                    val baseColor = wedgeColors[i % wedgeColors.size]
                    val centerTint = lerp(baseColor, Color.White, 0.36f)
                    val edgeShade = lerp(baseColor, Color(0xFF33140D), 0.14f)

                    // Multi-stop radial wedge fill
                    drawArc(
                        brush = Brush.radialGradient(
                            colors = listOf(centerTint, baseColor, edgeShade),
                            center = center,
                            radius = radius
                        ),
                        startAngle = startAngle,
                        sweepAngle = sweep,
                        useCenter = true,
                        topLeft = arcTopLeft,
                        size = arcSize
                    )

                    // Glossy outer bevel crescent per sector
                    val sheenR = radius * 0.90f
                    drawArc(
                        color = Color.White.copy(alpha = 0.28f),
                        startAngle = startAngle + 3f,
                        sweepAngle = sweep - 6f,
                        useCenter = false,
                        topLeft = Offset(center.x - sheenR, center.y - sheenR),
                        size = Size(sheenR * 2f, sheenR * 2f),
                        style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                // Crisp divider spokes + brass rim pins
                for (i in prizes.indices) {
                    val boundaryDeg = -90f - sweep * 0.5f + i * sweep
                    val rad = boundaryDeg * (PI / 180.0)
                    val endOffset = Offset(
                        x = center.x + (cos(rad) * radius).toFloat(),
                        y = center.y + (sin(rad) * radius).toFloat()
                    )
                    drawLine(
                        color = Color(0x664A2312),
                        start = center,
                        end = endOffset,
                        strokeWidth = 3.5.dp.toPx()
                    )
                    drawLine(
                        color = Color(0xFFFFF8E8),
                        start = center,
                        end = endOffset,
                        strokeWidth = 1.8.dp.toPx()
                    )
                }

                // Radially rotated icon-only sector emblems (text-free wheel sectors)
                for (i in prizes.indices) {
                    val prize = prizes[i]
                    rotate(degrees = i * sweep, pivot = center) {
                        val emblemCenter = Offset(center.x, center.y - radius * 0.64f)
                        drawSectorEmblem(
                            prize = prize,
                            center = emblemCenter,
                            emblemRadius = radius * 0.145f,
                            coinGold = patisserie.coinGold,
                            coinRim = patisserie.coinGoldRim
                        )
                    }
                }
            }

            // Inner porcelain rim line framing the wedges
            drawCircle(
                color = Color.White.copy(alpha = 0.72f),
                radius = radius,
                center = center,
                style = Stroke(width = 2.5.dp.toPx())
            )

            // 4. Illuminated rim bulbs around bezel (16 bulbs)
            val bulbCount = prizes.size * 2
            val bulbOrbit = (rimOuter + rimInner) * 0.5f - 1.dp.toPx()
            val tickPhase = (((rotationDegrees % 360f) + 360f) % 360f / (360f / bulbCount)).toInt()
            for (b in 0 until bulbCount) {
                val ang = (-90f + b * (360f / bulbCount)) * (PI / 180.0)
                val bx = center.x + (cos(ang) * bulbOrbit).toFloat()
                val by = center.y + (sin(ang) * bulbOrbit).toFloat()
                val lit = if (isSpinning) (b + tickPhase) % 2 == 0 else b % 2 == 0
                drawCircle(
                    color = Color(0xFF7B4812),
                    radius = 4.6.dp.toPx(),
                    center = Offset(bx, by)
                )
                drawCircle(
                    color = if (lit) Color(0xFFFFFCE0) else Color(0xFFFFC95C),
                    radius = 3.2.dp.toPx(),
                    center = Offset(bx, by)
                )
            }

            // 5. Multi-layered 3D porcelain & gold center spinner hub
            val hubRadius = radius * 0.22f
            drawCircle(
                color = Color(0x3828120A),
                radius = hubRadius + 3.dp.toPx(),
                center = center + Offset(0f, 3.dp.toPx())
            )
            drawCircle(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFE58A), Color(0xFFD18A22))
                ),
                radius = hubRadius,
                center = center
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White, Color(0xFFFFF3E0), Color(0xFFE7CEB3)),
                    center = center - Offset(hubRadius * 0.2f, hubRadius * 0.2f),
                    radius = hubRadius * 1.1f
                ),
                radius = hubRadius * 0.78f,
                center = center
            )
            with(CakeCanvasDrawer) {
                drawFourPointStar(
                    center = center,
                    size = hubRadius * 0.44f,
                    color = patisserie.coinGold
                )
            }

            // 6. Contoured 3D top pointer clapper with peg-kick tilt
            val pivot = Offset(center.x, center.y - rimOuter + 2.dp.toPx())
            rotate(degrees = clapperTiltDegrees, pivot = pivot) {
                val ptrW = 16.dp.toPx()
                val ptrH = 32.dp.toPx()

                pointerPath.reset()
                pointerPath.moveTo(pivot.x, pivot.y + ptrH)
                pointerPath.lineTo(pivot.x - ptrW, pivot.y + 4.dp.toPx())
                pointerPath.quadraticTo(pivot.x, pivot.y - 10.dp.toPx(), pivot.x + ptrW, pivot.y + 4.dp.toPx())
                pointerPath.close()

                pointerHighlightPath.reset()
                pointerHighlightPath.moveTo(pivot.x, pivot.y + ptrH - 5.dp.toPx())
                pointerHighlightPath.lineTo(pivot.x - ptrW * 0.62f, pivot.y + 5.dp.toPx())
                pointerHighlightPath.quadraticTo(pivot.x, pivot.y - 4.dp.toPx(), pivot.x + ptrW * 0.62f, pivot.y + 5.dp.toPx())
                pointerHighlightPath.close()

                // Shadow
                drawPath(
                    path = pointerPath,
                    color = Color(0x4528120A),
                    style = Stroke(width = 6.dp.toPx(), join = StrokeJoin.Round)
                )
                // Glossy ruby fill + crisp cream border
                drawPath(
                    path = pointerPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFFF7A93), Color(0xFFD93052)),
                        startY = pivot.y - 6.dp.toPx(),
                        endY = pivot.y + ptrH
                    )
                )
                drawPath(
                    path = pointerPath,
                    color = Color.White,
                    style = Stroke(width = 2.2.dp.toPx(), join = StrokeJoin.Round)
                )
                drawPath(
                    path = pointerHighlightPath,
                    color = Color.White.copy(alpha = 0.25f)
                )
                // Brass pivot rivet
                drawCircle(
                    color = Color(0xFFFFE58A),
                    radius = 5.5.dp.toPx(),
                    center = pivot + Offset(0f, 4.dp.toPx())
                )
                drawCircle(
                    color = Color(0xFF8C5312),
                    radius = 5.5.dp.toPx(),
                    center = pivot + Offset(0f, 4.dp.toPx()),
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }
        }
    }
}

private fun DrawScope.drawSectorEmblem(
    prize: WheelPrize,
    center: Offset,
    emblemRadius: Float,
    coinGold: Color,
    coinRim: Color
) {
    when (prize.booster) {
        null -> {
            if (prize.coins >= 200) {
                // Triple-coin jackpot cluster
                val subR = emblemRadius * 0.74f
                val offsets = listOf(
                    Offset(-emblemRadius * 0.44f, emblemRadius * 0.24f),
                    Offset(emblemRadius * 0.44f, emblemRadius * 0.24f),
                    Offset(0f, -emblemRadius * 0.28f)
                )
                for (off in offsets) {
                    val c = center + off
                    drawCircle(
                        color = Color(0x36321808),
                        radius = subR,
                        center = c + Offset(0f, 1.8.dp.toPx())
                    )
                    drawCircle(color = coinRim, radius = subR, center = c)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFFFF8CA), coinGold, coinRim),
                            center = c - Offset(subR * 0.25f, subR * 0.25f),
                            radius = subR * 1.2f
                        ),
                        radius = subR * 0.82f,
                        center = c
                    )
                }
            } else {
                // Gleaming single gold coin medallion
                drawCircle(
                    color = Color(0x36321808),
                    radius = emblemRadius,
                    center = center + Offset(0f, 2.dp.toPx())
                )
                drawCircle(
                    color = coinRim,
                    radius = emblemRadius,
                    center = center
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFFF5BA), coinGold, coinRim),
                        center = center - Offset(emblemRadius * 0.25f, emblemRadius * 0.25f),
                        radius = emblemRadius * 1.2f
                    ),
                    radius = emblemRadius * 0.84f,
                    center = center
                )
                drawCircle(
                    color = Color(0xFFFFF7CC),
                    radius = emblemRadius * 0.52f,
                    center = center,
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }
        }
        BoosterType.HAMMER -> {
            drawBadgeBase(center, emblemRadius, Color(0xFFE96D82))
            // Mini hammer silhouette
            rotate(degrees = -35f, pivot = center) {
                drawLine(
                    color = Color.White,
                    start = Offset(center.x, center.y - emblemRadius * 0.1f),
                    end = Offset(center.x, center.y + emblemRadius * 0.58f),
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color.White,
                    start = Offset(center.x - emblemRadius * 0.42f, center.y - emblemRadius * 0.25f),
                    end = Offset(center.x + emblemRadius * 0.42f, center.y - emblemRadius * 0.25f),
                    strokeWidth = 5.5.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
        BoosterType.SHUFFLE -> {
            drawBadgeBase(center, emblemRadius, Color(0xFFE79B38))
            val dx = emblemRadius * 0.42f
            val dy = emblemRadius * 0.28f
            drawLine(
                color = Color.White,
                start = Offset(center.x - dx, center.y - dy),
                end = Offset(center.x + dx, center.y + dy),
                strokeWidth = 2.6.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color.White,
                start = Offset(center.x - dx, center.y + dy),
                end = Offset(center.x + dx, center.y - dy),
                strokeWidth = 2.6.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
        BoosterType.MOVE_PLATE -> {
            drawBadgeBase(center, emblemRadius, Color(0xFF5FA6E8))
            val arm = emblemRadius * 0.48f
            drawLine(
                color = Color.White,
                start = Offset(center.x - arm, center.y),
                end = Offset(center.x + arm, center.y),
                strokeWidth = 2.6.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color.White,
                start = Offset(center.x, center.y - arm),
                end = Offset(center.x, center.y + arm),
                strokeWidth = 2.6.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
        BoosterType.SUPER_HAMMER -> {
            drawBadgeBase(center, emblemRadius, Color(0xFFD32F2F))
            // Cross hammer icon
            val arm = emblemRadius * 0.46f
            drawLine(
                color = Color.White,
                start = Offset(center.x - arm, center.y),
                end = Offset(center.x + arm, center.y),
                strokeWidth = 4.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color.White,
                start = Offset(center.x, center.y - arm),
                end = Offset(center.x, center.y + arm),
                strokeWidth = 4.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawCircle(
                color = Color(0xFFFFD54F),
                radius = emblemRadius * 0.22f,
                center = center
            )
        }
        BoosterType.PIPING_BAG -> {
            drawBadgeBase(center, emblemRadius, Color(0xFF9C27B0))
            // Piping nozzle / icing swirl
            drawCircle(
                color = Color.White,
                radius = emblemRadius * 0.42f,
                center = center,
                style = Stroke(width = 2.4.dp.toPx())
            )
            drawCircle(
                color = Color(0xFFFF80AB),
                radius = emblemRadius * 0.22f,
                center = center
            )
        }
        BoosterType.OVEN_BLAST -> {
            drawBadgeBase(center, emblemRadius, Color(0xFFF4511E))
            // Flame blast line
            val w = emblemRadius * 0.48f
            drawLine(
                color = Color(0xFFFFEB3B),
                start = Offset(center.x - w, center.y),
                end = Offset(center.x + w, center.y),
                strokeWidth = 4.5.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawCircle(
                color = Color.White,
                radius = emblemRadius * 0.2f,
                center = center
            )
        }
        BoosterType.RAINBOW_GLAZE -> {
            drawBadgeBase(center, emblemRadius, Color(0xFF00897B))
            // 4-point star sparkle
            val s = emblemRadius * 0.5f
            val path = Path().apply {
                moveTo(center.x, center.y - s)
                quadraticTo(center.x, center.y, center.x + s, center.y)
                quadraticTo(center.x, center.y, center.x, center.y + s)
                quadraticTo(center.x, center.y, center.x - s, center.y)
                quadraticTo(center.x, center.y, center.x, center.y - s)
                close()
            }
            drawPath(path = path, color = Color(0xFFFFEE58))
        }
    }
}

private fun DrawScope.drawBadgeBase(
    center: Offset,
    radius: Float,
    fillColor: Color
) {
    drawCircle(
        color = Color(0x36321808),
        radius = radius,
        center = center + Offset(0f, 2.dp.toPx())
    )
    drawCircle(
        color = Color.White,
        radius = radius,
        center = center
    )
    drawCircle(
        color = fillColor,
        radius = radius * 0.84f,
        center = center
    )
}
