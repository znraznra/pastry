package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import com.example.game.CakeFlavor
import com.example.game.FlavorSliceGroup
import com.example.game.GarnishStyle
import com.example.game.PastryType
import com.example.game.PlateState
import com.example.game.TableTheme
import com.example.ui.theme.PatisserieColors
import com.example.ui.theme.PatisserieTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Zero-allocation Compose Canvas renderer styled after a glossy 3D patisserie puzzle:
 * - Molded tray wells with inner-shadow crescents and beveled outer lips
 * - Rounded glossy ice-blue & pearl-white porcelain plates with CSS-like gradient edges
 * - Tall 3D cake wedges with sponge + filling layers and an animated procedural drooping-icing layer
 * - Luminous white swoosh trails and 4-point sparkles on slice transfers
 */
object CakeCanvasDrawer {

    const val TILT_Y = 0.88f
    private const val DEG_TO_RAD = (PI / 180.0).toFloat()

    // Reused scratch Paths & sort buffers on UI thread -> 0 per-frame allocations
    private val scratchPath = Path()
    private val scratchFillPath = Path()
    private val scratchIcingPath = Path()
    private val scratchIcingShadowPath = Path()
    private val scratchClipPath = Path()
    private val scratchStarPath = Path()
    private val sortIndices = IntArray(6)
    private val sortDepths = FloatArray(6)

    private val PlateRimDarkShadow = Color(0xFF5D8CCC)
    private val PlateRimShadow = Color(0xFF75A3DF)
    private val PlateRimBlue = Color(0xFF9EC5F2)
    private val PlateRimBright = Color(0xFFD9EAFC)
    private val PlateRimHighlight = Color(0xFFF3F8FF)
    private val PlateWellWhite = Color(0xFFF9FCFF)
    private val PlateWellDepth = Color(0xFFE7F0FB)
    private val PlateInnerRing = Color(0xFFBFD7F5)

    fun DrawScope.drawEmptyCoaster(
        center: Offset,
        radius: Float,
        colors: PatisserieColors,
        highlighted: Boolean,
        highlightColor: Color = colors.targetHighlight,
        tableTheme: TableTheme? = null
    ) {
        val rx = radius * 0.98f
        val ry = rx * TILT_Y
        val wellFill = tableTheme?.wellFillColor ?: colors.coasterFill
        val wellShadow = tableTheme?.wellShadowColor ?: colors.coasterShadow
        val rimHighlight = tableTheme?.trayBorderColor ?: Color.White

        // Bottom-right outer rim bevel highlight (simulates carved recess catching top-left light)
        drawOval(
            color = rimHighlight.copy(alpha = 0.60f),
            topLeft = Offset(center.x - rx, center.y - ry + radius * 0.036f),
            size = Size(rx * 2f, ry * 2f)
        )

        // Carved circular depression clipped with CSS-like inner shadow crescent + soft floor gradient
        scratchClipPath.reset()
        scratchClipPath.addOval(
            Rect(
                left = center.x - rx,
                top = center.y - ry,
                right = center.x + rx,
                bottom = center.y + ry
            )
        )
        clipPath(scratchClipPath) {
            drawRect(
                color = wellShadow,
                topLeft = Offset(center.x - rx, center.y - ry),
                size = Size(rx * 2f, ry * 2f)
            )
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(
                        lerp(wellFill, Color.White, 0.08f),
                        wellFill,
                        wellShadow.copy(alpha = 0.85f)
                    ),
                    center = Offset(center.x + radius * 0.14f, center.y + radius * 0.16f),
                    radius = rx * 1.15f
                ),
                topLeft = Offset(center.x - rx + radius * 0.055f, center.y - ry + radius * 0.075f),
                size = Size(rx * 2f, ry * 2f)
            )
        }

        // Crisp subtle rim groove
        drawOval(
            color = wellShadow.copy(alpha = 0.45f),
            topLeft = Offset(center.x - rx, center.y - ry),
            size = Size(rx * 2f, ry * 2f),
            style = Stroke(width = (radius * 0.03f).coerceAtLeast(1.2f))
        )

        if (highlighted) {
            drawOval(
                color = highlightColor.copy(alpha = 0.28f),
                topLeft = Offset(center.x - rx * 1.04f, center.y - ry * 1.04f),
                size = Size(rx * 2.08f, ry * 2.08f)
            )
            drawOval(
                color = highlightColor,
                topLeft = Offset(center.x - rx * 1.04f, center.y - ry * 1.04f),
                size = Size(rx * 2.08f, ry * 2.08f),
                style = Stroke(width = (radius * 0.095f).coerceAtLeast(3f))
            )
        }
    }

    fun DrawScope.drawPlateWithSlices(
        center: Offset,
        radius: Float,
        plate: PlateState,
        colors: PatisserieColors,
        selected: Boolean = false,
        boosterHighlight: Color? = null,
        scale: Float = 1f,
        icingDroopProgress: Float = 1f,
        seedSalt: Int = 0
    ) {
        val r = radius * scale
        val ry = r * TILT_Y

        // 1. Multi-layer soft grounded ambient shadow beneath rounded plate edge
        drawOval(
            color = Color(0x2821143D),
            topLeft = Offset(center.x - r * 1.02f, center.y - ry * 0.94f + r * 0.16f),
            size = Size(r * 2.04f, ry * 1.90f)
        )
        drawOval(
            color = Color(0x4021143D),
            topLeft = Offset(center.x - r * 0.97f, center.y - ry * 0.92f + r * 0.11f),
            size = Size(r * 1.94f, ry * 1.84f)
        )

        // 2. Rounded 3D porcelain plate thickness lip with CSS-like horizontal sheen
        drawOval(
            brush = Brush.linearGradient(
                colors = listOf(PlateRimShadow, PlateRimDarkShadow, PlateRimShadow),
                start = Offset(center.x - r, center.y),
                end = Offset(center.x + r, center.y)
            ),
            topLeft = Offset(center.x - r, center.y - ry + r * 0.07f),
            size = Size(r * 2f, ry * 2f)
        )

        // 3. Outer rounded glossy ice-blue plate bevel
        drawOval(
            brush = Brush.linearGradient(
                colors = listOf(PlateRimHighlight, PlateRimBlue, PlateRimShadow),
                start = Offset(center.x - r * 0.7f, center.y - ry),
                end = Offset(center.x + r * 0.7f, center.y + ry)
            ),
            topLeft = Offset(center.x - r, center.y - ry),
            size = Size(r * 2f, ry * 2f)
        )

        // Inner rounded porcelain lip edge
        drawOval(
            brush = Brush.linearGradient(
                colors = listOf(Color.White, PlateRimBright, PlateRimBlue.copy(alpha = 0.78f)),
                start = Offset(center.x - r * 0.8f, center.y - ry * 0.8f),
                end = Offset(center.x + r * 0.8f, center.y + ry * 0.8f)
            ),
            topLeft = Offset(center.x - r * 0.925f, center.y - ry * 0.925f),
            size = Size(r * 1.85f, ry * 1.85f)
        )

        // 4. Concave pearl-white saucer well + subtle inner shadow & concentric rings
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(PlateWellWhite, PlateWellWhite, PlateWellDepth),
                center = Offset(center.x + r * 0.12f, center.y + ry * 0.12f),
                radius = r * 0.85f
            ),
            topLeft = Offset(center.x - r * 0.79f, center.y - ry * 0.79f + r * 0.014f),
            size = Size(r * 1.58f, ry * 1.58f)
        )
        drawOval(
            color = PlateInnerRing,
            topLeft = Offset(center.x - r * 0.79f, center.y - ry * 0.79f + r * 0.014f),
            size = Size(r * 1.58f, ry * 1.58f),
            style = Stroke(width = (r * 0.045f).coerceAtLeast(1.8f))
        )
        drawOval(
            color = PlateInnerRing.copy(alpha = 0.55f),
            topLeft = Offset(center.x - r * 0.45f, center.y - ry * 0.45f + r * 0.014f),
            size = Size(r * 0.90f, ry * 0.90f),
            style = Stroke(width = (r * 0.025f).coerceAtLeast(1.2f))
        )

        // 5. Painter's-algorithm sorted 3D cake wedges (back-to-front)
        val slices = plate.toSliceList()
        val count = slices.size.coerceAtMost(6)
        if (count > 0) {
            val cakeRx = r * 0.77f
            val wallHeight = cakeRx * 0.44f
            for (i in 0 until count) {
                sortIndices[i] = i
                val midRad = (-90f + i * 60f + 30f) * DEG_TO_RAD
                sortDepths[i] = sin(midRad)
            }
            for (i in 1 until count) {
                val keyIdx = sortIndices[i]
                val keyDepth = sortDepths[i]
                var j = i - 1
                while (j >= 0 && sortDepths[j] > keyDepth) {
                    sortIndices[j + 1] = sortIndices[j]
                    sortDepths[j + 1] = sortDepths[j]
                    j--
                }
                sortIndices[j + 1] = keyIdx
                sortDepths[j + 1] = keyDepth
            }

            for (k in 0 until count) {
                val slot = sortIndices[k]
                val flavor = slices[slot]
                val startAngle = -90f + slot * 60f + 1.4f
                draw3DCakeWedgePrism(
                    center = center,
                    cakeRx = cakeRx,
                    wallHeight = wallHeight,
                    startAngle = startAngle,
                    sweepAngle = 57.2f,
                    flavor = flavor,
                    icingDroopProgress = icingDroopProgress,
                    seed = seedSalt * 13 + slot * 7 + flavor.id * 31
                )
            }
        }

        // 6. Specular highlights along rounded upper-left and lower-right porcelain rim
        drawArc(
            color = Color.White.copy(alpha = 0.92f),
            startAngle = 194f,
            sweepAngle = 68f,
            useCenter = false,
            topLeft = Offset(center.x - r * 0.91f, center.y - ry * 0.91f),
            size = Size(r * 1.82f, ry * 1.82f),
            style = Stroke(width = (r * 0.055f).coerceAtLeast(2f), cap = StrokeCap.Round)
        )
        drawArc(
            color = Color.White.copy(alpha = 0.35f),
            startAngle = 28f,
            sweepAngle = 44f,
            useCenter = false,
            topLeft = Offset(center.x - r * 0.93f, center.y - ry * 0.93f),
            size = Size(r * 1.86f, ry * 1.86f),
            style = Stroke(width = (r * 0.032f).coerceAtLeast(1.4f), cap = StrokeCap.Round)
        )

        if (selected || boosterHighlight != null) {
            val ringColor = boosterHighlight ?: colors.targetHighlight
            drawOval(
                color = ringColor.copy(alpha = 0.25f),
                topLeft = Offset(center.x - r * 1.07f, center.y - ry * 1.07f),
                size = Size(r * 2.14f, ry * 2.14f)
            )
            drawOval(
                color = ringColor,
                topLeft = Offset(center.x - r * 1.05f, center.y - ry * 1.05f),
                size = Size(r * 2.10f, ry * 2.10f),
                style = Stroke(width = (r * 0.09f).coerceAtLeast(3.2f))
            )
        }
    }

    fun DrawScope.draw3DCakeWedgePrism(
        center: Offset,
        cakeRx: Float,
        wallHeight: Float,
        startAngle: Float,
        sweepAngle: Float,
        flavor: CakeFlavor,
        icingDroopProgress: Float = 1f,
        seed: Int = 0
    ) {
        val isPie = flavor.pastryType == PastryType.PIE
        val effectiveHeight = if (isPie) wallHeight * 0.72f else wallHeight
        val cakeRy = cakeRx * TILT_Y
        val botCy = center.y + wallHeight * 0.55f
        val topCy = botCy - effectiveHeight

        val a1Rad = startAngle * DEG_TO_RAD
        val a2Rad = (startAngle + sweepAngle) * DEG_TO_RAD

        val cos1 = cos(a1Rad)
        val sin1 = sin(a1Rad)
        val cos2 = cos(a2Rad)
        val sin2 = sin(a2Rad)

        val stX = center.x + cakeRx * cos1
        val stY = topCy + cakeRy * sin1
        val sbY = botCy + cakeRy * sin1

        val etX = center.x + cakeRx * cos2
        val etY = topCy + cakeRy * sin2
        val ebY = botCy + cakeRy * sin2

        val outlineColor = lerp(flavor.sideColor, Color.Black, 0.28f)

        // 1. Cut radial walls showing sponge/crust + filling
        val leftCutColor = lerp(flavor.sideColor, Color.Black, 0.14f)
        val rightCutColor = lerp(flavor.sideColor, Color.White, 0.10f)
        val fillTopFrac = if (isPie) 0.12f else 0.42f
        val fillBotFrac = if (isPie) 0.72f else 0.64f

        // Start-edge cut face
        scratchPath.reset()
        scratchPath.moveTo(center.x, topCy)
        scratchPath.lineTo(stX, stY)
        scratchPath.lineTo(stX, sbY)
        scratchPath.lineTo(center.x, botCy)
        scratchPath.close()
        drawPath(scratchPath, color = leftCutColor)

        scratchFillPath.reset()
        scratchFillPath.moveTo(center.x, topCy + effectiveHeight * fillTopFrac)
        scratchFillPath.lineTo(stX, stY + effectiveHeight * fillTopFrac)
        scratchFillPath.lineTo(stX, stY + effectiveHeight * fillBotFrac)
        scratchFillPath.lineTo(center.x, topCy + effectiveHeight * fillBotFrac)
        scratchFillPath.close()
        drawPath(scratchFillPath, color = flavor.fillingColor)

        // End-edge cut face
        scratchPath.reset()
        scratchPath.moveTo(center.x, topCy)
        scratchPath.lineTo(etX, etY)
        scratchPath.lineTo(etX, ebY)
        scratchPath.lineTo(center.x, botCy)
        scratchPath.close()
        drawPath(scratchPath, color = rightCutColor)

        scratchFillPath.reset()
        scratchFillPath.moveTo(center.x, topCy + effectiveHeight * fillTopFrac)
        scratchFillPath.lineTo(etX, etY + effectiveHeight * fillTopFrac)
        scratchFillPath.lineTo(etX, etY + effectiveHeight * fillBotFrac)
        scratchFillPath.lineTo(center.x, topCy + effectiveHeight * fillBotFrac)
        scratchFillPath.close()
        drawPath(scratchFillPath, color = flavor.fillingColor)

        // 2. Curved outer sponge or baked pie crust wall prism
        val steps = 8
        scratchPath.reset()
        scratchFillPath.reset()
        for (s in 0..steps) {
            val f = s.toFloat() / steps
            val ang = (startAngle + sweepAngle * f) * DEG_TO_RAD
            val px = center.x + cakeRx * cos(ang)
            val pyTop = topCy + cakeRy * sin(ang)
            if (s == 0) {
                scratchPath.moveTo(px, pyTop)
                scratchFillPath.moveTo(px, pyTop + effectiveHeight * fillTopFrac)
            } else {
                scratchPath.lineTo(px, pyTop)
                scratchFillPath.lineTo(px, pyTop + effectiveHeight * fillTopFrac)
            }
        }
        for (s in steps downTo 0) {
            val f = s.toFloat() / steps
            val ang = (startAngle + sweepAngle * f) * DEG_TO_RAD
            val px = center.x + cakeRx * cos(ang)
            val pyTop = topCy + cakeRy * sin(ang)
            val pyBot = botCy + cakeRy * sin(ang)
            scratchPath.lineTo(px, pyBot)
            scratchFillPath.lineTo(px, pyTop + effectiveHeight * fillBotFrac)
        }
        scratchPath.close()
        scratchFillPath.close()
        drawPath(scratchPath, color = flavor.sideColor)
        if (!isPie) {
            drawPath(scratchFillPath, color = flavor.fillingColor)
        }
        drawPath(scratchPath, color = outlineColor.copy(alpha = 0.50f), style = Stroke(width = 1.4f))

        // 3. Procedural drooping icing texture layer for cakes (pies use crimped golden crust rim below)
        if (!isPie) {
            drawProceduralDroopingIcing(
                center = center,
                cakeRx = cakeRx,
                cakeRy = cakeRy,
                topCy = topCy,
                wallHeight = effectiveHeight,
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                flavor = flavor,
                droopProgress = icingDroopProgress.coerceIn(0.05f, 1.25f),
                seed = seed
            )
        }

        // 4. Top elliptical frosting/filling wedge + crisp subtle contour
        drawArc(
            color = flavor.topColor,
            startAngle = startAngle,
            sweepAngle = sweepAngle,
            useCenter = true,
            topLeft = Offset(center.x - cakeRx, topCy - cakeRy),
            size = Size(cakeRx * 2f, cakeRy * 2f)
        )
        drawArc(
            color = outlineColor.copy(alpha = 0.42f),
            startAngle = startAngle,
            sweepAngle = sweepAngle,
            useCenter = true,
            topLeft = Offset(center.x - cakeRx, topCy - cakeRy),
            size = Size(cakeRx * 2f, cakeRy * 2f),
            style = Stroke(width = 1.5f)
        )

        if (isPie) {
            drawPieLatticeAndCrimpedRim(
                center = center,
                cakeRx = cakeRx,
                cakeRy = cakeRy,
                topCy = topCy,
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                flavor = flavor
            )
        } else {
            // 5. Glossy icing surface sheen arc
            val insetRx = cakeRx * 0.85f
            val insetRy = cakeRy * 0.85f
            drawArc(
                color = flavor.frostingColor.copy(alpha = 0.54f),
                startAngle = startAngle + 5f,
                sweepAngle = sweepAngle - 10f,
                useCenter = false,
                topLeft = Offset(center.x - insetRx, topCy - insetRy),
                size = Size(insetRx * 2f, insetRy * 2f),
                style = Stroke(width = (cakeRx * 0.085f).coerceAtLeast(1.7f), cap = StrokeCap.Round)
            )
        }

        // 6. 3D-positioned garnish
        val midAngle = startAngle + sweepAngle * 0.5f
        val midRad = midAngle * DEG_TO_RAD
        val garnishRadiusFactor = if (isPie) 0.48f else 0.55f
        val garnishCenter = Offset(
            x = center.x + cakeRx * garnishRadiusFactor * cos(midRad),
            y = topCy + cakeRy * garnishRadiusFactor * sin(midRad)
        )
        drawGarnish(
            center = garnishCenter,
            size = cakeRx * (if (isPie) 0.19f else 0.21f),
            angleDeg = midAngle + 90f,
            flavor = flavor
        )
    }

    private fun DrawScope.drawPieLatticeAndCrimpedRim(
        center: Offset,
        cakeRx: Float,
        cakeRy: Float,
        topCy: Float,
        startAngle: Float,
        sweepAngle: Float,
        flavor: CakeFlavor
    ) {
        val crustBase = flavor.sideColor
        val crustLight = lerp(crustBase, Color.White, 0.28f)
        val crustDark = lerp(crustBase, Color.Black, 0.22f)

        // Optional woven golden lattice pastry strips on fruit/nut/spiced pies
        val hasLattice = when (flavor.garnishStyle) {
            GarnishStyle.CITRUS,
            GarnishStyle.STRAWBERRY,
            GarnishStyle.BERRY,
            GarnishStyle.SPRINKLES,
            GarnishStyle.CHOC_CURL -> true
            GarnishStyle.CREAM_SWIRL,
            GarnishStyle.MINT_LEAF,
            GarnishStyle.MACARON_DOT -> false
        }

        if (hasLattice) {
            val stripW = (cakeRx * 0.075f).coerceAtLeast(1.6f)
            val rad1 = (startAngle + sweepAngle * 0.22f) * DEG_TO_RAD
            val rad2 = (startAngle + sweepAngle * 0.78f) * DEG_TO_RAD
            val radMid = (startAngle + sweepAngle * 0.50f) * DEG_TO_RAD

            // Inner curved pastry ribbon
            val innerR1 = cakeRx * 0.44f
            val innerRy1 = cakeRy * 0.44f
            drawArc(
                color = crustLight.copy(alpha = 0.86f),
                startAngle = startAngle + 5f,
                sweepAngle = sweepAngle - 10f,
                useCenter = false,
                topLeft = Offset(center.x - innerR1, topCy - innerRy1),
                size = Size(innerR1 * 2f, innerRy1 * 2f),
                style = Stroke(width = stripW, cap = StrokeCap.Round)
            )
            // Outer cross-ribbon
            val innerR2 = cakeRx * 0.68f
            val innerRy2 = cakeRy * 0.68f
            drawArc(
                color = crustBase.copy(alpha = 0.90f),
                startAngle = startAngle + 6f,
                sweepAngle = sweepAngle - 12f,
                useCenter = false,
                topLeft = Offset(center.x - innerR2, topCy - innerRy2),
                size = Size(innerR2 * 2f, innerRy2 * 2f),
                style = Stroke(width = stripW, cap = StrokeCap.Round)
            )
            // Radial lattice spokes
            drawLine(
                color = crustLight.copy(alpha = 0.88f),
                start = Offset(center.x + cakeRx * 0.20f * cos(rad1), topCy + cakeRy * 0.20f * sin(rad1)),
                end = Offset(center.x + cakeRx * 0.88f * cos(radMid), topCy + cakeRy * 0.88f * sin(radMid)),
                strokeWidth = stripW * 0.9f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = crustBase.copy(alpha = 0.90f),
                start = Offset(center.x + cakeRx * 0.20f * cos(rad2), topCy + cakeRy * 0.20f * sin(rad2)),
                end = Offset(center.x + cakeRx * 0.88f * cos(radMid), topCy + cakeRy * 0.88f * sin(radMid)),
                strokeWidth = stripW * 0.9f,
                cap = StrokeCap.Round
            )
        } else {
            // Glossy custard sheen arc inside crust rim
            val insetRx = cakeRx * 0.72f
            val insetRy = cakeRy * 0.72f
            drawArc(
                color = flavor.frostingColor.copy(alpha = 0.50f),
                startAngle = startAngle + 7f,
                sweepAngle = sweepAngle - 14f,
                useCenter = false,
                topLeft = Offset(center.x - insetRx, topCy - insetRy),
                size = Size(insetRx * 2f, insetRy * 2f),
                style = Stroke(width = (cakeRx * 0.08f).coerceAtLeast(1.5f), cap = StrokeCap.Round)
            )
        }

        // Scalloped / crimped golden pie crust rim along outer curved edge
        val rimRx = cakeRx * 0.95f
        val rimRy = cakeRy * 0.95f
        val crimpCount = 4
        val crimpRadius = (cakeRx * 0.115f).coerceAtLeast(2.2f)
        drawArc(
            color = crustDark.copy(alpha = 0.55f),
            startAngle = startAngle + 2f,
            sweepAngle = sweepAngle - 4f,
            useCenter = false,
            topLeft = Offset(center.x - rimRx, topCy - rimRy + cakeRx * 0.02f),
            size = Size(rimRx * 2f, rimRy * 2f),
            style = Stroke(width = crimpRadius * 1.45f, cap = StrokeCap.Round)
        )
        for (i in 0 until crimpCount) {
            val f = (i + 0.5f) / crimpCount
            val ang = (startAngle + sweepAngle * f) * DEG_TO_RAD
            val cx = center.x + rimRx * cos(ang)
            val cy = topCy + rimRy * sin(ang)
            drawCircle(
                color = crustBase,
                radius = crimpRadius,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = crustLight.copy(alpha = 0.75f),
                radius = crimpRadius * 0.58f,
                center = Offset(cx - crimpRadius * 0.18f, cy - crimpRadius * 0.18f)
            )
        }
    }

    /**
     * Renders a continuous, procedurally generated wavy Bézier drooping icing texture
     * along the cake's curved side wall and radial cut edges. When [droopProgress] animates
     * from 0 -> 1 upon plate placement, the glaze lobes visibly ooze down the side walls
     * with a glossy droplet highlight and subtle underside rim shadow.
     */
    private fun DrawScope.drawProceduralDroopingIcing(
        center: Offset,
        cakeRx: Float,
        cakeRy: Float,
        topCy: Float,
        wallHeight: Float,
        startAngle: Float,
        sweepAngle: Float,
        flavor: CakeFlavor,
        droopProgress: Float,
        seed: Int
    ) {
        val icingBase = flavor.topColor
        val icingDepth = lerp(flavor.topColor, Color.Black, 0.20f)
        val icingSheen = lerp(flavor.frostingColor, Color.White, 0.35f)
        val lobeCount = 3 + (kotlin.math.abs(seed) % 2) // 3 or 4 organic lobes per slice
        val phaseShift = ((kotlin.math.abs(seed) % 100) / 100f) * PI.toFloat() * 2f

        // A. Outer curved icing drip curtain (continuous smooth cubic wave)
        scratchIcingPath.reset()
        scratchIcingShadowPath.reset()

        val rimSteps = lobeCount * 4
        for (i in 0..rimSteps) {
            val f = i.toFloat() / rimSteps
            val ang = (startAngle + sweepAngle * f) * DEG_TO_RAD
            val px = center.x + cakeRx * cos(ang)
            val pyTop = topCy + cakeRy * sin(ang)
            if (i == 0) {
                scratchIcingPath.moveTo(px, pyTop)
                scratchIcingShadowPath.moveTo(px, pyTop + wallHeight * 0.04f)
            } else {
                scratchIcingPath.lineTo(px, pyTop)
                scratchIcingShadowPath.lineTo(px, pyTop + wallHeight * 0.04f)
            }
        }

        // Bottom wavy drooping curve from endAngle back to startAngle
        for (lobe in lobeCount - 1 downTo 0) {
            val fRight = (lobe + 1).toFloat() / lobeCount
            val fLeft = lobe.toFloat() / lobeCount
            val fMid = (fLeft + fRight) * 0.5f

            val angRight = (startAngle + sweepAngle * fRight) * DEG_TO_RAD
            val angMid = (startAngle + sweepAngle * fMid) * DEG_TO_RAD
            val angLeft = (startAngle + sweepAngle * fLeft) * DEG_TO_RAD

            // Deterministic harmonic depth per lobe so every slice looks handcrafted
            val harmonic = 0.5f + 0.5f * sin(phaseShift + lobe * 2.17f)
            val valleyFrac = (0.09f + 0.05f * sin(phaseShift + lobe * 1.3f)) * (0.35f + 0.65f * droopProgress)
            val peakFrac = (0.27f + 0.25f * harmonic) * droopProgress

            val xRight = center.x + cakeRx * cos(angRight)
            val yRight = topCy + cakeRy * sin(angRight) + wallHeight * valleyFrac

            val xMid = center.x + cakeRx * cos(angMid)
            val yMid = topCy + cakeRy * sin(angMid) + wallHeight * peakFrac

            val xLeft = center.x + cakeRx * cos(angLeft)
            val yLeft = topCy + cakeRy * sin(angLeft) + wallHeight * valleyFrac

            if (lobe == lobeCount - 1) {
                scratchIcingPath.lineTo(xRight, yRight)
                scratchIcingShadowPath.lineTo(xRight, yRight + wallHeight * 0.045f)
            }
            // Pinching quadratic curves create rounded bulging ganache tips
            val cpX1 = (xRight + xMid) * 0.5f
            val cpY1 = maxOf(yRight, yMid)
            scratchIcingPath.quadraticTo(cpX1, cpY1, xMid, yMid)
            scratchIcingShadowPath.quadraticTo(cpX1, cpY1 + wallHeight * 0.045f, xMid, yMid + wallHeight * 0.045f)

            val cpX2 = (xMid + xLeft) * 0.5f
            val cpY2 = maxOf(yMid, yLeft)
            scratchIcingPath.quadraticTo(cpX2, cpY2, xLeft, yLeft)
            scratchIcingShadowPath.quadraticTo(cpX2, cpY2 + wallHeight * 0.045f, xLeft, yLeft + wallHeight * 0.045f)
        }

        scratchIcingPath.close()
        scratchIcingShadowPath.close()

        drawPath(scratchIcingShadowPath, color = icingDepth.copy(alpha = 0.35f))
        drawPath(scratchIcingPath, color = icingBase)

        // Glossy teardrop specular sheen near each drooping bulge
        for (lobe in 0 until lobeCount) {
            val fMid = (lobe + 0.5f) / lobeCount
            val angMid = (startAngle + sweepAngle * fMid) * DEG_TO_RAD
            val harmonic = 0.5f + 0.5f * sin(phaseShift + lobe * 2.17f)
            val peakFrac = (0.27f + 0.25f * harmonic) * droopProgress
            val tipX = center.x + cakeRx * 0.99f * cos(angMid)
            val tipY = topCy + cakeRy * 0.99f * sin(angMid) + wallHeight * (peakFrac * 0.72f)
            drawCircle(
                color = icingSheen.copy(alpha = 0.45f),
                radius = (cakeRx * 0.042f).coerceAtLeast(1.4f),
                center = Offset(tipX, tipY)
            )
        }

        // B. Subtle drooping icing tongue on the visible cut radial side edges
        val cutDrop = wallHeight * (0.14f + 0.14f * (0.5f + 0.5f * cos(phaseShift))) * droopProgress
        val midStartX = (center.x + center.x + cakeRx * cos(startAngle * DEG_TO_RAD)) * 0.5f
        val midStartY = (topCy + topCy + cakeRy * sin(startAngle * DEG_TO_RAD)) * 0.5f
        scratchIcingPath.reset()
        scratchIcingPath.moveTo(center.x, topCy)
        scratchIcingPath.lineTo(center.x + cakeRx * cos(startAngle * DEG_TO_RAD), topCy + cakeRy * sin(startAngle * DEG_TO_RAD))
        scratchIcingPath.lineTo(
            center.x + cakeRx * cos(startAngle * DEG_TO_RAD),
            topCy + cakeRy * sin(startAngle * DEG_TO_RAD) + wallHeight * 0.10f * droopProgress
        )
        scratchIcingPath.quadraticTo(
            midStartX,
            midStartY + cutDrop,
            center.x,
            topCy + wallHeight * 0.11f * droopProgress
        )
        scratchIcingPath.close()
        drawPath(scratchIcingPath, color = lerp(icingBase, Color.Black, 0.08f))
    }

    /**
     * Draws a glowing white curved swoosh ribbon and 4-point sparkles trailing behind a jumping slice.
     */
    fun DrawScope.drawTransferMagicTrail(
        fromCenter: Offset,
        toCenter: Offset,
        progress: Float,
        radius: Float
    ) {
        val midX = (fromCenter.x + toCenter.x) * 0.5f
        val midY = (fromCenter.y + toCenter.y) * 0.5f - radius * 0.95f
        val curX = fromCenter.x + (toCenter.x - fromCenter.x) * progress
        val curY = fromCenter.y + (toCenter.y - fromCenter.y) * progress -
            (1f - (2f * progress - 1f) * (2f * progress - 1f)) * radius * 0.95f

        scratchPath.reset()
        scratchPath.moveTo(fromCenter.x, fromCenter.y)
        scratchPath.quadraticTo(midX, midY, curX, curY)

        drawPath(
            path = scratchPath,
            color = Color.White.copy(alpha = 0.35f),
            style = Stroke(width = radius * 0.42f, cap = StrokeCap.Round)
        )
        drawPath(
            path = scratchPath,
            color = Color.White.copy(alpha = 0.85f),
            style = Stroke(width = radius * 0.14f, cap = StrokeCap.Round)
        )

        // Crisp 4-point sparkles along trail
        for (i in 0..2) {
            val st = (progress - i * 0.18f).coerceIn(0.05f, 1f)
            val sx = fromCenter.x + (toCenter.x - fromCenter.x) * st + (if (i == 1) radius * 0.26f else -radius * 0.22f)
            val sy = fromCenter.y + (toCenter.y - fromCenter.y) * st -
                (1f - (2f * st - 1f) * (2f * st - 1f)) * radius * 0.95f + radius * 0.15f
            drawFourPointStar(
                center = Offset(sx, sy),
                size = radius * (0.17f - i * 0.03f),
                color = Color.White.copy(alpha = 0.92f)
            )
        }
    }

    fun DrawScope.drawFourPointStar(center: Offset, size: Float, color: Color) {
        val inner = size * 0.28f
        scratchStarPath.reset()
        scratchStarPath.moveTo(center.x, center.y - size)
        scratchStarPath.lineTo(center.x + inner, center.y - inner)
        scratchStarPath.lineTo(center.x + size, center.y)
        scratchStarPath.lineTo(center.x + inner, center.y + inner)
        scratchStarPath.lineTo(center.x, center.y + size)
        scratchStarPath.lineTo(center.x - inner, center.y + inner)
        scratchStarPath.lineTo(center.x - size, center.y)
        scratchStarPath.lineTo(center.x - inner, center.y - inner)
        scratchStarPath.close()
        drawPath(scratchStarPath, color = color)
    }

    private fun DrawScope.drawGarnish(
        center: Offset,
        size: Float,
        angleDeg: Float,
        flavor: CakeFlavor
    ) {
        when (flavor.garnishStyle) {
            GarnishStyle.STRAWBERRY -> {
                drawCircle(color = flavor.frostingColor, radius = size * 0.98f, center = center + Offset(0f, size * 0.14f))
                drawCircle(color = flavor.garnishColor, radius = size * 0.68f, center = center)
                drawCircle(
                    color = Color.White.copy(alpha = 0.7f),
                    radius = size * 0.20f,
                    center = center - Offset(size * 0.22f, size * 0.22f)
                )
            }
            GarnishStyle.CHOC_CURL -> {
                drawCircle(color = flavor.frostingColor.copy(alpha = 0.72f), radius = size * 0.88f, center = center)
                drawCircle(
                    color = flavor.garnishColor,
                    radius = size * 0.65f,
                    center = center,
                    style = Stroke(width = (size * 0.36f).coerceAtLeast(1.5f))
                )
            }
            GarnishStyle.CITRUS -> {
                rotate(degrees = angleDeg, pivot = center) {
                    drawArc(
                        color = Color.White,
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = true,
                        topLeft = Offset(center.x - size, center.y - size * 0.6f),
                        size = Size(size * 2f, size * 1.8f)
                    )
                    drawArc(
                        color = flavor.garnishColor,
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = true,
                        topLeft = Offset(center.x - size * 0.82f, center.y - size * 0.44f),
                        size = Size(size * 1.64f, size * 1.44f)
                    )
                }
            }
            GarnishStyle.BERRY -> {
                val r = size * 0.46f
                drawCircle(color = flavor.garnishColor, radius = r, center = center + Offset(-r * 0.7f, r * 0.4f))
                drawCircle(color = flavor.garnishColor, radius = r, center = center + Offset(r * 0.7f, r * 0.4f))
                drawCircle(color = flavor.fillingColor, radius = r, center = center + Offset(0f, -r * 0.65f))
            }
            GarnishStyle.CREAM_SWIRL -> {
                drawCircle(color = flavor.frostingColor, radius = size * 0.92f, center = center)
                drawCircle(
                    color = flavor.topColor.copy(alpha = 0.28f),
                    radius = size * 0.54f,
                    center = center,
                    style = Stroke(width = (size * 0.22f).coerceAtLeast(1f))
                )
                drawCircle(color = flavor.frostingColor, radius = size * 0.32f, center = center)
            }
            GarnishStyle.MINT_LEAF -> {
                rotate(degrees = angleDeg - 25f, pivot = center) {
                    drawOval(
                        color = flavor.garnishColor,
                        topLeft = Offset(center.x - size * 0.85f, center.y - size * 0.45f),
                        size = Size(size * 1.7f, size * 0.9f)
                    )
                }
                drawCircle(color = flavor.frostingColor, radius = size * 0.35f, center = center)
            }
            GarnishStyle.SPRINKLES -> {
                drawCircle(color = Color(0xFFFF6B8B), radius = size * 0.36f, center = center + Offset(-size * 0.5f, -size * 0.2f))
                drawCircle(color = Color(0xFF56CFE1), radius = size * 0.36f, center = center + Offset(size * 0.5f, -size * 0.1f))
                drawCircle(color = Color(0xFFFFD166), radius = size * 0.36f, center = center + Offset(0f, size * 0.52f))
            }
            GarnishStyle.MACARON_DOT -> {
                drawCircle(color = flavor.frostingColor, radius = size * 0.9f, center = center)
                drawCircle(color = flavor.garnishColor, radius = size * 0.62f, center = center)
            }
        }
    }
}

@Composable
fun CakeBadgeCanvas(
    flavor: CakeFlavor,
    unlocked: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = PatisserieTheme.colors
    Canvas(modifier = modifier.fillMaxSize()) {
        val radius = min(size.width, size.height) * 0.45f
        val center = Offset(size.width / 2f, size.height * 0.53f)
        if (unlocked) {
            val fullPlate = PlateState(listOf(FlavorSliceGroup(flavor, 6)))
            with(CakeCanvasDrawer) {
                drawPlateWithSlices(
                    center = center,
                    radius = radius,
                    plate = fullPlate,
                    colors = colors,
                    seedSalt = flavor.id
                )
            }
        } else {
            val rx = radius
            val ry = radius * CakeCanvasDrawer.TILT_Y
            drawOval(
                color = colors.coasterShadow.copy(alpha = 0.35f),
                topLeft = Offset(center.x - rx, center.y - ry),
                size = Size(rx * 2f, ry * 2f)
            )
            drawOval(
                color = colors.coasterFill.copy(alpha = 0.65f),
                topLeft = Offset(center.x - rx * 0.85f, center.y - ry * 0.85f),
                size = Size(rx * 1.7f, ry * 1.7f)
            )
        }
    }
}

@Composable
fun ShowcaseCakeStandCanvas(
    flavor: CakeFlavor,
    modifier: Modifier = Modifier
) {
    val colors = PatisserieTheme.colors
    Canvas(modifier = modifier.fillMaxSize()) {
        val r = min(size.width, size.height) * 0.42f
        val plateCenter = Offset(size.width / 2f, size.height * 0.44f)

        val footY = plateCenter.y + r * 0.86f
        drawOval(
            color = colors.plateShadow,
            topLeft = Offset(plateCenter.x - r * 0.62f, footY - r * 0.14f),
            size = Size(r * 1.24f, r * 0.36f)
        )
        drawOval(
            color = Color(0xFF9EC5F2),
            topLeft = Offset(plateCenter.x - r * 0.52f, footY - r * 0.16f),
            size = Size(r * 1.04f, r * 0.32f)
        )
        drawOval(
            color = Color(0xFFF6FAFF),
            topLeft = Offset(plateCenter.x - r * 0.48f, footY - r * 0.18f),
            size = Size(r * 0.96f, r * 0.28f)
        )
        val stemW = r * 0.28f
        drawRect(
            color = Color(0xFFCCE0F7),
            topLeft = Offset(plateCenter.x - stemW / 2f, plateCenter.y + r * 0.28f),
            size = Size(stemW, r * 0.56f)
        )

        val fullPlate = PlateState(listOf(FlavorSliceGroup(flavor, 6)))
        with(CakeCanvasDrawer) {
            drawPlateWithSlices(
                center = plateCenter,
                radius = r,
                plate = fullPlate,
                colors = colors,
                seedSalt = flavor.id
            )
        }
    }
}
