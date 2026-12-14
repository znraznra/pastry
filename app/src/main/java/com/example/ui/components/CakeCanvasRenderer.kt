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
import com.example.game.PieCrustStyle
import com.example.game.PlateState
import com.example.game.SignatureLook
import com.example.game.TableTheme
import com.example.game.TopDecorPattern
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
        if (flavor.pastryType == PastryType.PIE) {
            draw3DPieWedgePrism(
                center = center,
                cakeRx = cakeRx,
                wallHeight = wallHeight,
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                flavor = flavor
            )
            return
        }

        val cakeRy = cakeRx * TILT_Y
        val topCy = center.y - wallHeight * 0.45f
        val botCy = center.y + wallHeight * 0.55f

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

        // 1. Cut radial walls showing sponge + layered cream filling
        val leftCutColor = lerp(flavor.sideColor, Color.Black, 0.14f)
        val rightCutColor = lerp(flavor.sideColor, Color.White, 0.10f)

        // Start-edge cut face
        scratchPath.reset()
        scratchPath.moveTo(center.x, topCy)
        scratchPath.lineTo(stX, stY)
        scratchPath.lineTo(stX, sbY)
        scratchPath.lineTo(center.x, botCy)
        scratchPath.close()
        drawPath(scratchPath, color = leftCutColor)

        with(PastrySignatureRenderer) {
            drawSignatureCakeCutBand(center.x, topCy, stX, stY, wallHeight, flavor, scratchFillPath)
        }

        // End-edge cut face
        scratchPath.reset()
        scratchPath.moveTo(center.x, topCy)
        scratchPath.lineTo(etX, etY)
        scratchPath.lineTo(etX, ebY)
        scratchPath.lineTo(center.x, botCy)
        scratchPath.close()
        drawPath(scratchPath, color = rightCutColor)

        with(PastrySignatureRenderer) {
            drawSignatureCakeCutBand(center.x, topCy, etX, etY, wallHeight, flavor, scratchFillPath)
        }

        // 2. Curved outer sponge wall prism with cream/jam layer band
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
                scratchFillPath.moveTo(px, pyTop + wallHeight * 0.42f)
            } else {
                scratchPath.lineTo(px, pyTop)
                scratchFillPath.lineTo(px, pyTop + wallHeight * 0.42f)
            }
        }
        for (s in steps downTo 0) {
            val f = s.toFloat() / steps
            val ang = (startAngle + sweepAngle * f) * DEG_TO_RAD
            val px = center.x + cakeRx * cos(ang)
            val pyTop = topCy + cakeRy * sin(ang)
            val pyBot = botCy + cakeRy * sin(ang)
            scratchPath.lineTo(px, pyBot)
            scratchFillPath.lineTo(px, pyTop + wallHeight * 0.64f)
        }
        scratchPath.close()
        scratchFillPath.close()
        drawPath(scratchPath, color = flavor.sideColor)
        with(PastrySignatureRenderer) {
            drawSignatureCakeOuterWall(
                center = center,
                cakeRx = cakeRx,
                cakeRy = cakeRy,
                topCy = topCy,
                wallHeight = wallHeight,
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                flavor = flavor,
                fillPath = scratchFillPath
            )
        }
        drawPath(scratchPath, color = outlineColor.copy(alpha = 0.50f), style = Stroke(width = 1.4f))

        // 3. Procedural drooping icing texture layer along the curved & radial side walls
        drawProceduralDroopingIcing(
            center = center,
            cakeRx = cakeRx,
            cakeRy = cakeRy,
            topCy = topCy,
            wallHeight = wallHeight,
            startAngle = startAngle,
            sweepAngle = sweepAngle,
            flavor = flavor,
            droopProgress = icingDroopProgress.coerceIn(0.05f, 1.25f),
            seed = seed
        )

        // 4. Top elliptical frosting wedge + crisp subtle contour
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

        // 5. Signature recreation OR standard glaze + top decor pattern + garnish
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
        if (flavor.signatureLook != SignatureLook.STANDARD) {
            with(PastrySignatureRenderer) {
                drawCakeSignatureTop(
                    center = center,
                    rx = cakeRx * 0.92f,
                    ry = cakeRy * 0.92f,
                    topCy = topCy,
                    startAngle = startAngle,
                    sweepAngle = sweepAngle,
                    flavor = flavor
                )
            }
        } else {
            drawTopDecorPattern(
                center = center,
                rx = cakeRx * 0.92f,
                ry = cakeRy * 0.92f,
                topCy = topCy,
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                flavor = flavor
            )
            val midAngle = startAngle + sweepAngle * 0.5f
            val midRad = midAngle * DEG_TO_RAD
            val garnishCenter = Offset(
                x = center.x + cakeRx * 0.55f * cos(midRad),
                y = topCy + cakeRy * 0.55f * sin(midRad)
            )
            drawGarnish(
                center = garnishCenter,
                size = cakeRx * 0.21f,
                angleDeg = midAngle + 90f,
                flavor = flavor
            )
        }
    }

    /**
     * Renders an unmistakable 3D artisanal pie wedge with a shallow profile, tapered or fluted
     * pastry crust shell, U-shaped crust cross-section cradling thick filling, and style-accurate
     * real-life tops (scalloped lattice, open crimped custard/pecan, baked dome with steam vents,
     * or fluted French patisserie tart).
     */
    private fun DrawScope.draw3DPieWedgePrism(
        center: Offset,
        cakeRx: Float,
        wallHeight: Float,
        startAngle: Float,
        sweepAngle: Float,
        flavor: CakeFlavor
    ) {
        val crustStyle = if (flavor.pieCrustStyle == PieCrustStyle.NONE) {
            PieCrustStyle.SCALLOPED_OPEN
        } else {
            flavor.pieCrustStyle
        }
        val profile = PieSculptPrimitives.profileFor(flavor)
        val isFlutedTart = crustStyle == PieCrustStyle.FLUTED_TART
        val isDome = profile == PieGeometryProfile.DOMED_DOUBLE_CRUST ||
            (crustStyle == PieCrustStyle.BAKED_DOME && profile != PieGeometryProfile.PHYLLO_CRINKLE)
        val isMeringueCrown = profile == PieGeometryProfile.MERINGUE_CROWN

        val pieHeight = wallHeight * profile.heightScale
        val domeLift = if (isDome) pieHeight * profile.domeLiftFrac else 0f
        val meringueLift = if (isMeringueCrown) pieHeight * profile.domeLiftFrac else 0f
        val botCy = center.y + wallHeight * 0.55f
        val topCy = botCy - pieHeight

        val topRx = when {
            profile == PieGeometryProfile.COOKIE_COLLAR -> cakeRx * 0.98f
            isFlutedTart -> cakeRx * 0.99f
            else -> cakeRx * 1.03f
        }
        val topRy = topRx * TILT_Y
        val botRx = when {
            profile == PieGeometryProfile.COOKIE_COLLAR -> cakeRx * 0.96f
            profile == PieGeometryProfile.LAYERED_FRIDGE -> cakeRx * 0.93f
            isFlutedTart -> cakeRx * 0.91f
            else -> cakeRx * 0.79f
        }
        val botRy = botRx * TILT_Y

        val crustBase = flavor.sideColor
        val crustWarm = lerp(crustBase, Color(0xFFFFE0A3), 0.30f)
        val crustDark = lerp(crustBase, Color(0xFF4B2406), 0.34f)
        val outlineColor = lerp(crustBase, Color.Black, 0.36f)
        val leftCrustColor = lerp(crustBase, Color.Black, 0.14f)
        val rightCrustColor = lerp(crustBase, Color(0xFFFFE5B8), 0.14f)

        val a1Rad = startAngle * DEG_TO_RAD
        val a2Rad = (startAngle + sweepAngle) * DEG_TO_RAD
        val cos1 = cos(a1Rad)
        val sin1 = sin(a1Rad)
        val cos2 = cos(a2Rad)
        val sin2 = sin(a2Rad)

        val stX = center.x + topRx * cos1
        val stY = topCy + topRy * sin1
        val sbX = center.x + botRx * cos1
        val sbY = botCy + botRy * sin1

        val etX = center.x + topRx * cos2
        val etY = topCy + topRy * sin2
        val ebX = center.x + botRx * cos2
        val ebY = botCy + botRy * sin2

        val fillTopDrop = pieHeight * profile.fillDropFrac
        val fillBotLift = pieHeight * 0.20f

        // 1. Tapered radial cut faces with domed arches or tall meringue profiles
        fun drawRadialCutSide(
            cosA: Float,
            sinA: Float,
            xTopEdge: Float,
            yTopEdge: Float,
            xBotEdge: Float,
            yBotEdge: Float,
            sideCrustColor: Color
        ) {
            scratchPath.reset()
            if (isDome) {
                scratchPath.moveTo(center.x, topCy - domeLift)
                scratchPath.quadraticTo((center.x + xTopEdge) * 0.5f, (topCy + yTopEdge) * 0.5f - domeLift * 0.75f, xTopEdge, yTopEdge)
            } else {
                scratchPath.moveTo(center.x, topCy)
                scratchPath.lineTo(xTopEdge, yTopEdge)
            }
            scratchPath.lineTo(xBotEdge, yBotEdge)
            scratchPath.lineTo(center.x, botCy)
            scratchPath.close()
            drawPath(scratchPath, color = sideCrustColor)

            with(PieSignatureRenderer) {
                drawSignaturePieCutFilling(
                    center = center,
                    topRx = topRx,
                    topRy = topRy,
                    botRx = botRx,
                    botRy = botRy,
                    topCy = topCy,
                    botCy = botCy,
                    cosA = cosA,
                    sinA = sinA,
                    fillTopDrop = fillTopDrop,
                    fillBotLift = fillBotLift,
                    domeLift = domeLift,
                    meringueLift = meringueLift,
                    flavor = flavor,
                    fillPath = scratchFillPath
                )
            }
        }

        drawRadialCutSide(cos1, sin1, stX, stY, sbX, sbY, leftCrustColor)
        drawRadialCutSide(cos2, sin2, etX, etY, ebX, ebY, rightCrustColor)

        // 2. Curved outer tapered crust wall (plus bespoke biscuit/kataifi/crumb textures)
        val wallSteps = 10
        scratchPath.reset()
        for (s in 0..wallSteps) {
            val f = s.toFloat() / wallSteps
            val ang = (startAngle + sweepAngle * f) * DEG_TO_RAD
            val px = center.x + topRx * cos(ang)
            val py = topCy + topRy * sin(ang)
            if (s == 0) scratchPath.moveTo(px, py) else scratchPath.lineTo(px, py)
        }
        for (s in wallSteps downTo 0) {
            val f = s.toFloat() / wallSteps
            val ang = (startAngle + sweepAngle * f) * DEG_TO_RAD
            val px = center.x + botRx * cos(ang)
            val py = botCy + botRy * sin(ang)
            scratchPath.lineTo(px, py)
        }
        scratchPath.close()
        drawPath(scratchPath, color = crustBase)

        val customWallHandled = with(PieSignatureRenderer) {
            drawSignaturePieOuterWallDetail(center, topRx, topRy, botRx, botRy, topCy, pieHeight, startAngle, sweepAngle, crustWarm, crustDark, flavor)
        }
        if (!customWallHandled) {
            when (profile.customRimKind) {
                CustomRimKind.CRUMB_PRESSED -> {
                    // Granular graham / Oreo pressed crumb texture along outer wall
                    for (row in 0..1) {
                        for (i in 0..6) {
                            val f = (i + 0.35f + row * 0.25f) / 7f
                            val ang = (startAngle + sweepAngle * f) * DEG_TO_RAD
                            val rxMix = topRx * (1f - row * 0.08f)
                            val ryMix = topRy * (1f - row * 0.08f)
                            val gx = center.x + rxMix * cos(ang)
                            val gy = topCy + ryMix * sin(ang) + pieHeight * (0.30f + row * 0.42f)
                            drawCircle(
                                color = if ((i + row) % 2 == 0) crustDark.copy(alpha = 0.55f) else crustWarm.copy(alpha = 0.48f),
                                radius = (topRx * 0.028f).coerceAtLeast(1.2f),
                                center = Offset(gx, gy)
                            )
                        }
                    }
                }
                CustomRimKind.PHYLLO_STACK -> {
                    for (layer in 1..4) {
                        val frac = layer * 0.20f
                        drawArc(
                            color = if (layer % 2 == 1) Color(0xFFFEF08A).copy(alpha = 0.78f) else crustDark.copy(alpha = 0.52f),
                            startAngle = startAngle + 1.5f,
                            sweepAngle = sweepAngle - 3f,
                            useCenter = false,
                            topLeft = Offset(center.x - topRx * (1f - frac * 0.09f), topCy + pieHeight * frac - topRy),
                            size = Size(topRx * 2f * (1f - frac * 0.09f), topRy * 2f),
                            style = Stroke(width = (pieHeight * 0.095f).coerceAtLeast(1.1f))
                        )
                    }
                }
                else -> if (isFlutedTart) {
                    val fluteCount = 7
                    for (i in 0 until fluteCount) {
                        val f = (i + 0.5f) / fluteCount
                        val ang = (startAngle + sweepAngle * f) * DEG_TO_RAD
                        val xTop = center.x + topRx * 0.995f * cos(ang)
                        val yTop = topCy + topRy * 0.995f * sin(ang)
                        val xBot = center.x + botRx * 0.995f * cos(ang)
                        val yBot = botCy + botRy * 0.995f * sin(ang)
                        drawLine(
                            color = if (i % 2 == 0) crustWarm.copy(alpha = 0.68f) else crustDark.copy(alpha = 0.40f),
                            start = Offset(xTop, yTop),
                            end = Offset(xBot, yBot),
                            strokeWidth = (topRx * 0.08f).coerceAtLeast(1.7f),
                            cap = StrokeCap.Round
                        )
                    }
                } else {
                    drawArc(
                        color = crustDark.copy(alpha = 0.30f),
                        startAngle = startAngle + 2f,
                        sweepAngle = sweepAngle - 4f,
                        useCenter = false,
                        topLeft = Offset(center.x - botRx * 1.02f, botCy - botRy * 1.02f),
                        size = Size(botRx * 2.04f, botRy * 2.04f),
                        style = Stroke(width = (pieHeight * 0.30f).coerceAtLeast(2f), cap = StrokeCap.Round)
                    )
                }
            }
        }
        drawPath(scratchPath, color = outlineColor.copy(alpha = 0.52f), style = Stroke(width = 1.4f))

        // 3. Top face tailored to each real-life pie silhouette & depth
        val innerRx = topRx * 0.89f
        val innerRy = topRy * 0.89f
        val midAngle = startAngle + sweepAngle * 0.5f
        val midRad = midAngle * DEG_TO_RAD
        val fillCy = topCy + pieHeight * (profile.fillDropFrac * 0.40f)

        if (isDome) {
            // Convex sculpted upper pastry dome swelling toward the pie center
            scratchPath.reset()
            scratchPath.moveTo(center.x, topCy - domeLift * 0.92f)
            scratchPath.quadraticTo((center.x + stX) * 0.5f, (topCy + stY) * 0.5f - domeLift * 0.72f, stX, stY)
            for (s in 1..wallSteps) {
                val f = s.toFloat() / wallSteps
                val ang = (startAngle + sweepAngle * f) * DEG_TO_RAD
                scratchPath.lineTo(center.x + topRx * cos(ang), topCy + topRy * sin(ang))
            }
            scratchPath.quadraticTo((center.x + etX) * 0.5f, (topCy + etY) * 0.5f - domeLift * 0.72f, center.x, topCy - domeLift * 0.92f)
            scratchPath.close()
            drawPath(scratchPath, color = flavor.topColor)

            with(PieSculptPrimitives) {
                drawConvexDomeVolume(center, topRx, topRy, topCy, domeLift, startAngle, sweepAngle, flavor.topColor, crustWarm, crustDark, scratchClipPath)
            }
            drawPath(scratchPath, color = outlineColor.copy(alpha = 0.45f), style = Stroke(width = 1.3f))

            if (flavor.signatureLook != SignatureLook.STANDARD) {
                with(PieSignatureRenderer) {
                    drawPieSignatureTop(center, innerRx, innerRy, topCy - domeLift * 0.34f, startAngle, sweepAngle, flavor, crustBase, crustWarm, crustDark, scratchClipPath)
                }
            }
            drawCustomOrStandardPieRim(profile, center, topRx, topRy, topCy, startAngle, sweepAngle, crustBase, crustWarm, crustDark)
        } else {
            // Recessed inner crust wall lip around perimeter so filling looks genuinely nestled INSIDE the crust bowl
            drawArc(
                color = lerp(crustBase, crustDark, 0.25f),
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = true,
                topLeft = Offset(center.x - topRx * 0.96f, topCy - topRy * 0.96f),
                size = Size(topRx * 1.92f, topRy * 1.92f)
            )
            // Recessed glossy filling surface
            drawArc(
                color = flavor.topColor,
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = true,
                topLeft = Offset(center.x - innerRx, fillCy - innerRy),
                size = Size(innerRx * 2f, innerRy * 2f)
            )
            with(PieSculptPrimitives) {
                drawRecessedBowlLighting(
                    center = center,
                    innerRx = innerRx,
                    innerRy = innerRy,
                    fillCy = fillCy,
                    startAngle = startAngle,
                    sweepAngle = sweepAngle,
                    fillColor = flavor.topColor,
                    crustDark = crustDark,
                    glossAlpha = if (crustStyle == PieCrustStyle.FLUTED_TART) 0.42f else 0.28f
                )
            }
            if (flavor.signatureLook != SignatureLook.STANDARD) {
                with(PieSignatureRenderer) {
                    drawPieSignatureTop(center, innerRx, innerRy, fillCy, startAngle, sweepAngle, flavor, crustBase, crustWarm, crustDark, scratchClipPath)
                }
            } else if (crustStyle == PieCrustStyle.SCALLOPED_LATTICE) {
                drawWovenLatticeStrips(center, innerRx, innerRy, fillCy, startAngle, sweepAngle, crustBase, crustWarm, crustDark)
            }
            drawArc(
                color = outlineColor.copy(alpha = 0.38f),
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = true,
                topLeft = Offset(center.x - innerRx, fillCy - innerRy),
                size = Size(innerRx * 2f, innerRy * 2f),
                style = Stroke(width = 1.1f)
            )
            drawCustomOrStandardPieRim(profile, center, topRx, topRy, topCy, startAngle, sweepAngle, crustBase, crustWarm, crustDark)
        }
    }

    private fun DrawScope.drawCustomOrStandardPieRim(
        profile: PieGeometryProfile,
        center: Offset,
        topRx: Float,
        topRy: Float,
        topCy: Float,
        startAngle: Float,
        sweepAngle: Float,
        crustBase: Color,
        crustWarm: Color,
        crustDark: Color
    ) {
        val rimRx = topRx * 0.95f
        val rimRy = topRy * 0.95f
        when (profile.customRimKind) {
            CustomRimKind.CALIPSO_BISCUITS -> {
                // Upright round Calipso chocolate-edged biscuits circling top rim
                val count = 4
                val bR = (rimRx * 0.145f).coerceAtLeast(3.0f)
                for (i in 0 until count) {
                    val f = (i + 0.5f) / count
                    val ang = (startAngle + sweepAngle * f) * DEG_TO_RAD
                    val bx = center.x + rimRx * 0.98f * cos(ang)
                    val by = topCy + rimRy * 0.98f * sin(ang)
                    drawCircle(Color(0xFF1C0C07), radius = bR * 1.10f, center = Offset(bx, by))
                    drawCircle(Color(0xFFE5B576), radius = bR * 0.78f, center = Offset(bx, by))
                }
            }
            CustomRimKind.SPUN_KATAIFI -> {
                // Crisp tousled golden-amber shredded kataifi vermicelli nest rim
                val threads = 12
                for (i in 0 until threads) {
                    val f = (i + 0.35f) / threads
                    val deg = startAngle + sweepAngle * f
                    val rad = deg * DEG_TO_RAD
                    val kx = center.x + rimRx * (0.94f + (i % 3) * 0.03f) * cos(rad)
                    val ky = topCy + rimRy * (0.94f + (i % 3) * 0.03f) * sin(rad)
                    rotate(degrees = deg + (i % 2) * 55f - 25f, pivot = Offset(kx, ky)) {
                        drawLine(
                            color = if (i % 2 == 0) Color(0xFFFBBF24) else Color(0xFFB45309),
                            start = Offset(kx - rimRx * 0.09f, ky),
                            end = Offset(kx + rimRx * 0.09f, ky),
                            strokeWidth = (rimRx * 0.042f).coerceAtLeast(1.3f),
                            cap = StrokeCap.Round
                        )
                    }
                }
            }
            CustomRimKind.EXPOSED_BISCUIT_LAYERS -> {
                // Clean chilled layered edge — subtle thin cream/biscuit rim outline only
                drawArc(
                    color = crustWarm.copy(alpha = 0.85f),
                    startAngle = startAngle + 1.5f,
                    sweepAngle = sweepAngle - 3f,
                    useCenter = false,
                    topLeft = Offset(center.x - rimRx, topCy - rimRy),
                    size = Size(rimRx * 2f, rimRy * 2f),
                    style = Stroke(width = (rimRx * 0.055f).coerceAtLeast(1.4f), cap = StrokeCap.Round)
                )
            }
            CustomRimKind.HIGH_PINCHED_CRUST -> {
                // Iconic Jamaican Gizzada tall hand-pinched triangular peaks around perimeter
                drawArc(
                    color = crustBase,
                    startAngle = startAngle + 2f,
                    sweepAngle = sweepAngle - 4f,
                    useCenter = false,
                    topLeft = Offset(center.x - rimRx, topCy - rimRy),
                    size = Size(rimRx * 2f, rimRy * 2f),
                    style = Stroke(width = (rimRx * 0.11f).coerceAtLeast(2.2f), cap = StrokeCap.Round)
                )
                for (i in 0..4) {
                    val f = (i + 0.5f) / 5f
                    val deg = startAngle + sweepAngle * f
                    val rad = deg * DEG_TO_RAD
                    val px = center.x + rimRx * 1.02f * cos(rad)
                    val py = topCy + rimRy * 1.02f * sin(rad)
                    rotate(degrees = deg + 90f, pivot = Offset(px, py)) {
                        drawOval(crustDark, topLeft = Offset(px - rimRx * 0.055f, py - rimRx * 0.12f), size = Size(rimRx * 0.11f, rimRx * 0.24f))
                        drawOval(crustWarm, topLeft = Offset(px - rimRx * 0.036f, py - rimRx * 0.09f), size = Size(rimRx * 0.072f, rimRx * 0.18f))
                    }
                }
            }
            CustomRimKind.CRUMB_PRESSED -> {
                // Compact beveled cookie/graham crumb wall collar
                val w = (rimRx * 0.105f).coerceAtLeast(2.0f)
                drawArc(
                    color = crustDark.copy(alpha = 0.65f),
                    startAngle = startAngle + 1.5f,
                    sweepAngle = sweepAngle - 3f,
                    useCenter = false,
                    topLeft = Offset(center.x - rimRx, topCy - rimRy + w * 0.18f),
                    size = Size(rimRx * 2f, rimRy * 2f),
                    style = Stroke(width = w * 1.15f, cap = StrokeCap.Round)
                )
                drawArc(
                    color = crustBase,
                    startAngle = startAngle + 1.5f,
                    sweepAngle = sweepAngle - 3f,
                    useCenter = false,
                    topLeft = Offset(center.x - rimRx, topCy - rimRy),
                    size = Size(rimRx * 2f, rimRy * 2f),
                    style = Stroke(width = w, cap = StrokeCap.Round)
                )
            }
            CustomRimKind.PHYLLO_STACK -> {
                val w = (rimRx * 0.095f).coerceAtLeast(2.0f)
                drawArc(
                    color = crustDark,
                    startAngle = startAngle + 1.5f,
                    sweepAngle = sweepAngle - 3f,
                    useCenter = false,
                    topLeft = Offset(center.x - rimRx, topCy - rimRy + w * 0.16f),
                    size = Size(rimRx * 2f, rimRy * 2f),
                    style = Stroke(width = w * 1.2f, cap = StrokeCap.Round)
                )
                drawArc(
                    color = Color(0xFFFEF08A),
                    startAngle = startAngle + 1.5f,
                    sweepAngle = sweepAngle - 3f,
                    useCenter = false,
                    topLeft = Offset(center.x - rimRx, topCy - rimRy),
                    size = Size(rimRx * 2f, rimRy * 2f),
                    style = Stroke(width = w * 0.85f, cap = StrokeCap.Round)
                )
            }
            CustomRimKind.STANDARD -> when (profile) {
                PieGeometryProfile.DOMED_DOUBLE_CRUST -> drawBraidedPieRim(center, topRx * 0.94f, topRy * 0.94f, topCy, startAngle, sweepAngle, crustBase, crustWarm, crustDark)
                PieGeometryProfile.TART_RECESSED -> drawFlutedTartRim(center, topRx * 0.945f, topRy * 0.945f, topCy, startAngle, sweepAngle, crustBase, crustWarm, crustDark)
                else -> drawScallopedPieRim(center, rimRx, rimRy, topCy, startAngle, sweepAngle, crustBase, crustWarm, crustDark)
            }
        }
    }

    internal fun DrawScope.drawWovenLatticeStrips(
        center: Offset,
        innerRx: Float,
        innerRy: Float,
        topCy: Float,
        startAngle: Float,
        sweepAngle: Float,
        crustBase: Color,
        crustWarm: Color,
        crustDark: Color
    ) {
        scratchClipPath.reset()
        scratchClipPath.moveTo(center.x, topCy)
        val clipSteps = 8
        for (s in 0..clipSteps) {
            val f = s.toFloat() / clipSteps
            val ang = (startAngle + sweepAngle * f) * DEG_TO_RAD
            scratchClipPath.lineTo(center.x + innerRx * cos(ang), topCy + innerRy * sin(ang))
        }
        scratchClipPath.close()

        val midRad = (startAngle + sweepAngle * 0.5f) * DEG_TO_RAD
        val dirX = cos(midRad)
        val dirY = sin(midRad)
        val perpX = -dirY
        val perpY = dirX
        val stripWidth = (innerRx * 0.125f).coerceAtLeast(2.4f)

        clipPath(scratchClipPath) {
            // Diagonal Set A (+32 degrees across wedge)
            val angA = midRad + 0.56f
            val ax = cos(angA)
            val ay = sin(angA)
            val pxA = -ay
            val pyA = ax
            for (i in -1..1) {
                val offset = i * innerRx * 0.30f
                val cx = center.x + dirX * innerRx * 0.54f + pxA * offset
                val cy = topCy + dirY * innerRy * 0.54f + pyA * offset * TILT_Y
                val start = Offset(cx - ax * innerRx * 0.85f, cy - ay * innerRy * 0.85f)
                val end = Offset(cx + ax * innerRx * 0.85f, cy + ay * innerRy * 0.85f)
                drawLine(color = crustDark.copy(alpha = 0.65f), start = start, end = end, strokeWidth = stripWidth * 1.24f)
                drawLine(color = crustBase, start = start, end = end, strokeWidth = stripWidth)
                drawLine(color = crustWarm.copy(alpha = 0.85f), start = start, end = end, strokeWidth = stripWidth * 0.45f)
            }

            // Diagonal Set B (-32 degrees crossing Set A)
            val angB = midRad - 0.56f
            val bx = cos(angB)
            val by = sin(angB)
            val pxB = -by
            val pyB = bx
            for (i in -1..1) {
                val offset = i * innerRx * 0.30f
                val cx = center.x + dirX * innerRx * 0.54f + pxB * offset + perpX * innerRx * 0.02f
                val cy = topCy + dirY * innerRy * 0.54f + pyB * offset * TILT_Y + perpY * innerRy * 0.02f
                val start = Offset(cx - bx * innerRx * 0.85f, cy - by * innerRy * 0.85f)
                val end = Offset(cx + bx * innerRx * 0.85f, cy + by * innerRy * 0.85f)
                drawLine(color = crustDark.copy(alpha = 0.65f), start = start, end = end, strokeWidth = stripWidth * 1.24f)
                drawLine(color = crustWarm, start = start, end = end, strokeWidth = stripWidth)
                drawLine(color = Color.White.copy(alpha = 0.22f), start = start, end = end, strokeWidth = stripWidth * 0.35f)
            }
        }
    }

    private fun DrawScope.drawDomeSteamVents(
        center: Offset,
        topRx: Float,
        topRy: Float,
        topCy: Float,
        startAngle: Float,
        sweepAngle: Float,
        flavor: CakeFlavor,
        crustDark: Color
    ) {
        val midAngle = startAngle + sweepAngle * 0.5f
        val slashAngles = floatArrayOf(midAngle - 13f, midAngle + 11f)
        val slashRadii = floatArrayOf(0.58f, 0.46f)
        for (i in slashAngles.indices) {
            val ang = slashAngles[i]
            val rad = ang * DEG_TO_RAD
            val vx = center.x + topRx * slashRadii[i] * cos(rad)
            val vy = topCy + topRy * slashRadii[i] * sin(rad)
            val slashW = topRx * 0.19f
            val slashH = topRx * 0.085f
            rotate(degrees = ang + 18f, pivot = Offset(vx, vy)) {
                drawOval(
                    color = crustDark,
                    topLeft = Offset(vx - slashW * 0.58f, vy - slashH * 0.58f),
                    size = Size(slashW * 1.16f, slashH * 1.16f)
                )
                drawOval(
                    color = flavor.fillingColor,
                    topLeft = Offset(vx - slashW * 0.48f, vy - slashH * 0.45f),
                    size = Size(slashW * 0.96f, slashH * 0.90f)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.42f),
                    radius = slashH * 0.18f,
                    center = Offset(vx - slashW * 0.14f, vy - slashH * 0.10f)
                )
            }
        }
    }

    private fun DrawScope.drawScallopedPieRim(
        center: Offset,
        rimRx: Float,
        rimRy: Float,
        topCy: Float,
        startAngle: Float,
        sweepAngle: Float,
        crustBase: Color,
        crustWarm: Color,
        crustDark: Color
    ) {
        val crimpRadius = (rimRx * 0.125f).coerceAtLeast(2.3f)
        drawArc(
            color = crustDark.copy(alpha = 0.55f),
            startAngle = startAngle + 2f,
            sweepAngle = sweepAngle - 4f,
            useCenter = false,
            topLeft = Offset(center.x - rimRx, topCy - rimRy + rimRx * 0.025f),
            size = Size(rimRx * 2f, rimRy * 2f),
            style = Stroke(width = crimpRadius * 1.48f, cap = StrokeCap.Round)
        )
        drawArc(
            color = crustBase,
            startAngle = startAngle + 2f,
            sweepAngle = sweepAngle - 4f,
            useCenter = false,
            topLeft = Offset(center.x - rimRx, topCy - rimRy),
            size = Size(rimRx * 2f, rimRy * 2f),
            style = Stroke(width = crimpRadius * 1.22f, cap = StrokeCap.Round)
        )
        val crimpCount = 4
        for (i in 0 until crimpCount) {
            val f = (i + 0.5f) / crimpCount
            val ang = (startAngle + sweepAngle * f) * DEG_TO_RAD
            val cx = center.x + rimRx * 1.015f * cos(ang)
            val cy = topCy + rimRy * 1.015f * sin(ang)
            drawCircle(
                color = crustBase,
                radius = crimpRadius,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = crustWarm.copy(alpha = 0.85f),
                radius = crimpRadius * 0.58f,
                center = Offset(cx - crimpRadius * 0.16f, cy - crimpRadius * 0.16f)
            )
        }
    }

    private fun DrawScope.drawBraidedPieRim(
        center: Offset,
        rimRx: Float,
        rimRy: Float,
        topCy: Float,
        startAngle: Float,
        sweepAngle: Float,
        crustBase: Color,
        crustWarm: Color,
        crustDark: Color
    ) {
        val braidCount = 6
        val braidW = (rimRx * 0.22f).coerceAtLeast(4.2f)
        val braidH = (rimRx * 0.12f).coerceAtLeast(2.4f)
        drawArc(
            color = crustDark.copy(alpha = 0.58f),
            startAngle = startAngle + 2f,
            sweepAngle = sweepAngle - 4f,
            useCenter = false,
            topLeft = Offset(center.x - rimRx, topCy - rimRy + rimRx * 0.02f),
            size = Size(rimRx * 2f, rimRy * 2f),
            style = Stroke(width = braidH * 1.35f, cap = StrokeCap.Round)
        )
        for (i in 0 until braidCount) {
            val f = (i + 0.5f) / braidCount
            val deg = startAngle + sweepAngle * f
            val rad = deg * DEG_TO_RAD
            val cx = center.x + rimRx * cos(rad)
            val cy = topCy + rimRy * sin(rad)
            rotate(degrees = deg + 42f, pivot = Offset(cx, cy)) {
                drawOval(
                    color = crustDark.copy(alpha = 0.45f),
                    topLeft = Offset(cx - braidW * 0.54f, cy - braidH * 0.54f),
                    size = Size(braidW * 1.08f, braidH * 1.08f)
                )
                drawOval(
                    color = if (i % 2 == 0) crustBase else crustWarm,
                    topLeft = Offset(cx - braidW * 0.5f, cy - braidH * 0.5f),
                    size = Size(braidW, braidH)
                )
            }
        }
    }

    private fun DrawScope.drawFlutedTartRim(
        center: Offset,
        rimRx: Float,
        rimRy: Float,
        topCy: Float,
        startAngle: Float,
        sweepAngle: Float,
        crustBase: Color,
        crustWarm: Color,
        crustDark: Color
    ) {
        val collarW = (rimRx * 0.11f).coerceAtLeast(2.2f)
        drawArc(
            color = crustDark.copy(alpha = 0.50f),
            startAngle = startAngle + 1.5f,
            sweepAngle = sweepAngle - 3f,
            useCenter = false,
            topLeft = Offset(center.x - rimRx, topCy - rimRy),
            size = Size(rimRx * 2f, rimRy * 2f),
            style = Stroke(width = collarW * 1.3f, cap = StrokeCap.Round)
        )
        drawArc(
            color = crustBase,
            startAngle = startAngle + 1.5f,
            sweepAngle = sweepAngle - 3f,
            useCenter = false,
            topLeft = Offset(center.x - rimRx, topCy - rimRy),
            size = Size(rimRx * 2f, rimRy * 2f),
            style = Stroke(width = collarW, cap = StrokeCap.Round)
        )
        val flutes = 6
        val toothR = collarW * 0.52f
        for (i in 0 until flutes) {
            val f = (i + 0.5f) / flutes
            val ang = (startAngle + sweepAngle * f) * DEG_TO_RAD
            val fx = center.x + rimRx * 1.02f * cos(ang)
            val fy = topCy + rimRy * 1.02f * sin(ang)
            drawCircle(color = crustWarm, radius = toothR, center = Offset(fx, fy))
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
            GarnishStyle.WHOLE_NUT_ALMOND -> {
                rotate(degrees = angleDeg, pivot = center) {
                    drawOval(
                        color = lerp(flavor.garnishColor, Color.Black, 0.22f),
                        topLeft = Offset(center.x - size * 0.78f, center.y - size * 0.46f),
                        size = Size(size * 1.56f, size * 0.92f)
                    )
                    drawOval(
                        color = flavor.garnishColor,
                        topLeft = Offset(center.x - size * 0.68f, center.y - size * 0.38f),
                        size = Size(size * 1.36f, size * 0.76f)
                    )
                    drawLine(
                        color = Color.White.copy(alpha = 0.45f),
                        start = Offset(center.x - size * 0.35f, center.y - size * 0.08f),
                        end = Offset(center.x + size * 0.35f, center.y - size * 0.08f),
                        strokeWidth = (size * 0.14f).coerceAtLeast(1.1f),
                        cap = StrokeCap.Round
                    )
                }
            }
            GarnishStyle.PISTACHIO_MOUND -> {
                val r = size * 0.40f
                drawCircle(color = Color(0xFF15803D), radius = r * 1.15f, center = center + Offset(-r * 0.7f, r * 0.45f))
                drawCircle(color = Color(0xFF22C55E), radius = r, center = center + Offset(r * 0.72f, r * 0.40f))
                drawCircle(color = Color(0xFF86EFAC), radius = r * 0.95f, center = center + Offset(0f, -r * 0.55f))
                drawCircle(color = Color(0xFFFDE047), radius = r * 0.38f, center = center)
            }
            GarnishStyle.FIG_SLICE -> {
                drawCircle(color = Color(0xFF581C87), radius = size * 0.95f, center = center)
                drawCircle(color = Color(0xFFF43F5E), radius = size * 0.68f, center = center)
                drawCircle(color = Color(0xFFFDE68A), radius = size * 0.26f, center = center)
            }
            GarnishStyle.BANANA_CARAMEL_SLICE -> {
                drawCircle(color = Color(0xFF92400E), radius = size * 0.95f, center = center)
                drawCircle(color = Color(0xFFFEF08A), radius = size * 0.74f, center = center)
                drawCircle(color = Color(0xFFF59E0B), radius = size * 0.26f, center = center)
            }
        }
    }

    private fun DrawScope.drawTopDecorPattern(
        center: Offset,
        rx: Float,
        ry: Float,
        topCy: Float,
        startAngle: Float,
        sweepAngle: Float,
        flavor: CakeFlavor
    ) {
        when (flavor.topDecorPattern) {
            TopDecorPattern.CLASSIC_GLAZE -> Unit
            TopDecorPattern.DRIZZLE_RIBBONS -> {
                val strokeW = (rx * 0.068f).coerceAtLeast(1.5f)
                val radii = floatArrayOf(0.42f, 0.62f, 0.80f)
                for (rFrac in radii) {
                    drawArc(
                        color = flavor.frostingColor.copy(alpha = 0.86f),
                        startAngle = startAngle + 5f,
                        sweepAngle = sweepAngle - 10f,
                        useCenter = false,
                        topLeft = Offset(center.x - rx * rFrac, topCy - ry * rFrac),
                        size = Size(rx * 2f * rFrac, ry * 2f * rFrac),
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )
                }
            }
            TopDecorPattern.SPECKLED_CRUMB -> {
                val dotR = (rx * 0.042f).coerceAtLeast(1.3f)
                val fAngles = floatArrayOf(0.22f, 0.45f, 0.72f, 0.34f, 0.62f, 0.80f)
                val fRadii = floatArrayOf(0.38f, 0.74f, 0.44f, 0.60f, 0.78f, 0.64f)
                for (i in fAngles.indices) {
                    val ang = (startAngle + sweepAngle * fAngles[i]) * DEG_TO_RAD
                    drawCircle(
                        color = flavor.frostingColor.copy(alpha = 0.82f),
                        radius = dotR,
                        center = Offset(
                            center.x + rx * fRadii[i] * cos(ang),
                            topCy + ry * fRadii[i] * sin(ang)
                        )
                    )
                }
            }
            TopDecorPattern.CRUMB_JEWELS -> {
                val jewelR = (rx * 0.056f).coerceAtLeast(1.6f)
                val fAngles = floatArrayOf(0.26f, 0.52f, 0.76f, 0.40f, 0.68f)
                val fRadii = floatArrayOf(0.46f, 0.72f, 0.50f, 0.64f, 0.76f)
                for (i in fAngles.indices) {
                    val ang = (startAngle + sweepAngle * fAngles[i]) * DEG_TO_RAD
                    val c = when (i % 3) {
                        0 -> flavor.frostingColor
                        1 -> flavor.garnishColor
                        else -> lerp(flavor.frostingColor, Color.White, 0.4f)
                    }
                    drawCircle(
                        color = c.copy(alpha = 0.90f),
                        radius = jewelR,
                        center = Offset(
                            center.x + rx * fRadii[i] * cos(ang),
                            topCy + ry * fRadii[i] * sin(ang)
                        )
                    )
                }
            }
            TopDecorPattern.TWO_TONE_SWIRL -> {
                // Contrasting half-wedge swirl ribbon so two-tone pastries pop immediately
                drawArc(
                    color = flavor.frostingColor.copy(alpha = 0.88f),
                    startAngle = startAngle + sweepAngle * 0.46f,
                    sweepAngle = sweepAngle * 0.48f,
                    useCenter = true,
                    topLeft = Offset(center.x - rx * 0.84f, topCy - ry * 0.84f),
                    size = Size(rx * 1.68f, ry * 1.68f)
                )
            }
            TopDecorPattern.BLISTERED_CUSTARD -> {
                for (b in 0..2) {
                    val bAng = (startAngle + sweepAngle * (0.28f + b * 0.22f)) * DEG_TO_RAD
                    val bDist = if (b == 1) 0.48f else 0.66f
                    drawOval(
                        color = Color(0xFF5A2708).copy(alpha = 0.68f),
                        topLeft = Offset(
                            center.x + rx * bDist * cos(bAng) - rx * 0.08f,
                            topCy + ry * bDist * sin(bAng) - rx * 0.055f
                        ),
                        size = Size(rx * 0.16f, rx * 0.11f)
                    )
                }
            }
            TopDecorPattern.SESAME_STAMP -> {
                drawArc(
                    color = flavor.sideColor.copy(alpha = 0.75f),
                    startAngle = startAngle + 6f,
                    sweepAngle = sweepAngle - 12f,
                    useCenter = false,
                    topLeft = Offset(center.x - rx * 0.70f, topCy - ry * 0.70f),
                    size = Size(rx * 1.40f, ry * 1.40f),
                    style = Stroke(width = (rx * 0.05f).coerceAtLeast(1.2f))
                )
                val seedR = (rx * 0.036f).coerceAtLeast(1.2f)
                val fAngles = floatArrayOf(0.24f, 0.50f, 0.76f, 0.36f, 0.64f)
                val fRadii = floatArrayOf(0.42f, 0.76f, 0.42f, 0.62f, 0.62f)
                for (i in fAngles.indices) {
                    val ang = (startAngle + sweepAngle * fAngles[i]) * DEG_TO_RAD
                    drawCircle(
                        color = if (i % 2 == 0) Color(0xFFFFFAF0) else Color(0xFF3E2212),
                        radius = seedR,
                        center = Offset(
                            center.x + rx * fRadii[i] * cos(ang),
                            topCy + ry * fRadii[i] * sin(ang)
                        )
                    )
                }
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
