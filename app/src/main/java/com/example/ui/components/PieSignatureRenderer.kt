package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import com.example.game.CakeFlavor
import com.example.game.SignatureLook
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal object PieSignatureRenderer {
    private const val DEG_TO_RAD = (PI / 180.0).toFloat()

    fun DrawScope.drawSignaturePieCutFilling(
        center: Offset,
        topRx: Float,
        topRy: Float,
        botRx: Float,
        botRy: Float,
        topCy: Float,
        botCy: Float,
        cosA: Float,
        sinA: Float,
        fillTopDrop: Float,
        fillBotLift: Float,
        domeLift: Float = 0f,
        meringueLift: Float = 0f,
        flavor: CakeFlavor,
        fillPath: Path
    ) {
        val xTop = center.x + topRx * 0.87f * cosA
        val yTop = topCy + topRy * 0.87f * sinA + fillTopDrop
        val xBot = center.x + botRx * 0.84f * cosA
        val yBot = botCy + botRy * 0.84f * sinA - fillBotLift
        val midYCenter = ((topCy + fillTopDrop) + (botCy - fillBotLift)) * 0.5f
        val midYEdge = (yTop + yBot) * 0.5f

        when (flavor.signatureLook) {
            SignatureLook.AZUKI_MATCHA_DUAL -> {
                fillPath.reset()
                fillPath.moveTo(center.x, topCy + fillTopDrop)
                fillPath.lineTo(xTop, yTop)
                fillPath.lineTo((xTop + xBot) * 0.5f, midYEdge)
                fillPath.lineTo(center.x, midYCenter)
                fillPath.close()
                drawPath(fillPath, color = flavor.topColor)

                fillPath.reset()
                fillPath.moveTo(center.x, midYCenter)
                fillPath.lineTo((xTop + xBot) * 0.5f, midYEdge)
                fillPath.lineTo(xBot, yBot)
                fillPath.lineTo(center.x, botCy - fillBotLift)
                fillPath.close()
                drawPath(fillPath, color = flavor.fillingColor)
            }
            SignatureLook.ROMEO_JULIET_HEARTS -> {
                fillPath.reset()
                fillPath.moveTo(center.x, topCy + fillTopDrop)
                fillPath.lineTo(xTop, yTop)
                fillPath.lineTo((xTop + xBot) * 0.5f, midYEdge)
                fillPath.lineTo(center.x, midYCenter)
                fillPath.close()
                drawPath(fillPath, color = flavor.topColor)

                fillPath.reset()
                fillPath.moveTo(center.x, midYCenter)
                fillPath.lineTo((xTop + xBot) * 0.5f, midYEdge)
                fillPath.lineTo(xBot, yBot)
                fillPath.lineTo(center.x, botCy - fillBotLift)
                fillPath.close()
                drawPath(fillPath, color = Color.White)
            }
            else -> {
                val handled = with(GlobalPieSignatureRendererCutWall) {
                    drawGlobalPieCutFilling(
                        center, topRx, topRy, botRx, botRy, topCy, botCy, cosA, sinA,
                        fillTopDrop, fillBotLift, domeLift, meringueLift, flavor, fillPath
                    )
                }
                if (!handled) {
                    fillPath.reset()
                    fillPath.moveTo(center.x, topCy + fillTopDrop)
                    fillPath.lineTo(xTop, yTop)
                    fillPath.lineTo(xBot, yBot)
                    fillPath.lineTo(center.x, botCy - fillBotLift)
                    fillPath.close()
                    drawPath(fillPath, color = flavor.fillingColor)
                    drawPath(
                        fillPath,
                        color = lerp(flavor.fillingColor, Color.Black, 0.22f).copy(alpha = 0.45f),
                        style = Stroke(width = 1.1f)
                    )
                }
            }
        }
    }

    fun DrawScope.drawSignaturePieOuterWallDetail(
        center: Offset,
        topRx: Float,
        topRy: Float,
        botRx: Float,
        botRy: Float,
        topCy: Float,
        pieHeight: Float,
        startAngle: Float,
        sweepAngle: Float,
        crustWarm: Color,
        crustDark: Color,
        flavor: CakeFlavor
    ): Boolean {
        return when (flavor.signatureLook) {
            SignatureLook.PASTEL_DE_NATA_PUFF -> {
                for (ring in 1..2) {
                    val frac = ring * 0.34f
                    drawArc(
                        color = if (ring == 1) crustWarm.copy(alpha = 0.85f) else crustDark.copy(alpha = 0.45f),
                        startAngle = startAngle + 1.5f,
                        sweepAngle = sweepAngle - 3f,
                        useCenter = false,
                        topLeft = Offset(center.x - topRx * (1f - frac * 0.06f), topCy + pieHeight * frac - topRy),
                        size = Size(topRx * 2f * (1f - frac * 0.06f), topRy * 2f),
                        style = Stroke(width = (pieHeight * 0.16f).coerceAtLeast(1.4f), cap = StrokeCap.Round)
                    )
                }
                true
            }
            SignatureLook.BAKLAVA_PHYLLO_DIAMONDS -> {
                for (layer in 1..3) {
                    val frac = layer * 0.25f
                    drawArc(
                        color = if (layer % 2 == 1) Color(0xFFFEF08A).copy(alpha = 0.78f) else crustDark.copy(alpha = 0.52f),
                        startAngle = startAngle + 1.5f,
                        sweepAngle = sweepAngle - 3f,
                        useCenter = false,
                        topLeft = Offset(center.x - topRx * (1f - frac * 0.08f), topCy + pieHeight * frac - topRy),
                        size = Size(topRx * 2f * (1f - frac * 0.08f), topRy * 2f),
                        style = Stroke(width = (pieHeight * 0.11f).coerceAtLeast(1.2f))
                    )
                }
                true
            }
            SignatureLook.KEY_LIME_ZEST_WHEEL -> {
                for (i in 0..5) {
                    val f = (i + 0.5f) / 6f
                    val ang = (startAngle + sweepAngle * f) * DEG_TO_RAD
                    val gx = center.x + topRx * 0.94f * cos(ang)
                    val gy = topCy + topRy * 0.94f * sin(ang) + pieHeight * (0.35f + (i % 2) * 0.30f)
                    drawCircle(color = crustDark.copy(alpha = 0.65f), radius = (topRx * 0.028f).coerceAtLeast(1.2f), center = Offset(gx, gy))
                }
                false
            }
            else -> {
                with(GlobalPieSignatureRendererCutWall) {
                    drawGlobalPieOuterWallDetail(center, topRx, topRy, botRx, botRy, topCy, pieHeight, startAngle, sweepAngle, crustWarm, crustDark, flavor)
                }
            }
        }
    }

    fun DrawScope.drawPieSignatureTop(
        center: Offset,
        rx: Float,
        ry: Float,
        topCy: Float,
        startAngle: Float,
        sweepAngle: Float,
        flavor: CakeFlavor,
        crustBase: Color,
        crustWarm: Color,
        crustDark: Color,
        clipPathScratch: Path
    ) {
        val midAngle = startAngle + sweepAngle * 0.5f
        val midRad = midAngle * DEG_TO_RAD

        fun pt(angFrac: Float, radFrac: Float): Offset {
            val r = (startAngle + sweepAngle * angFrac) * DEG_TO_RAD
            return Offset(center.x + rx * radFrac * cos(r), topCy + ry * radFrac * sin(r))
        }

        when (flavor.signatureLook) {
            SignatureLook.SOUTHERN_PECAN_FAN -> {
                val pAngles = floatArrayOf(0.50f, 0.28f, 0.72f, 0.35f, 0.65f)
                val pRadii = floatArrayOf(0.32f, 0.56f, 0.56f, 0.80f, 0.80f)
                val nutW = rx * 0.25f
                val nutH = rx * 0.145f
                val nutHi = lerp(flavor.garnishColor, Color(0xFFE5A457), 0.42f)
                for (i in pAngles.indices) {
                    val deg = startAngle + sweepAngle * pAngles[i]
                    val c = pt(pAngles[i], pRadii[i])
                    rotate(degrees = deg + 90f, pivot = c) {
                        drawOval(Color(0xFF3E1804), topLeft = Offset(c.x - nutW * 0.54f, c.y - nutH * 0.54f), size = Size(nutW * 1.08f, nutH * 1.08f))
                        drawOval(flavor.garnishColor, topLeft = Offset(c.x - nutW * 0.5f, c.y - nutH * 0.5f), size = Size(nutW, nutH))
                        drawLine(nutHi, Offset(c.x - nutW * 0.32f, c.y), Offset(c.x + nutW * 0.32f, c.y), strokeWidth = (nutH * 0.24f).coerceAtLeast(1.3f), cap = StrokeCap.Round)
                    }
                }
            }

            SignatureLook.OAXACAN_CHOC_PECAN -> {
                for (i in 0..3) {
                    val c = pt(0.18f + i * 0.21f, 0.84f)
                    drawCircle(flavor.frostingColor, radius = rx * 0.085f, center = c)
                    drawCircle(Color(0xFFC2410C).copy(alpha = 0.55f), radius = rx * 0.04f, center = c)
                }
                for (i in 0..4) {
                    val c = pt(0.24f + i * 0.13f, if (i % 2 == 0) 0.45f else 0.62f)
                    drawCircle(Color(0xFF8B4513), radius = rx * 0.068f, center = c)
                    drawCircle(Color(0xFFD99A4E), radius = rx * 0.03f, center = c - Offset(rx * 0.015f, rx * 0.015f))
                }
                val q = pt(0.50f, 0.52f)
                rotate(degrees = midAngle + 35f, pivot = q) {
                    drawOval(Color(0xFF9A3412), topLeft = Offset(q.x - rx * 0.17f, q.y - rx * 0.055f), size = Size(rx * 0.34f, rx * 0.11f))
                    drawOval(Color(0xFFEA580C), topLeft = Offset(q.x - rx * 0.15f, q.y - rx * 0.032f), size = Size(rx * 0.30f, rx * 0.064f))
                }
            }

            SignatureLook.CHERRY_COMPOTE_LATTICE -> {
                val cAngles = floatArrayOf(0.50f, 0.30f, 0.70f, 0.42f, 0.60f)
                val cRadii = floatArrayOf(0.36f, 0.62f, 0.62f, 0.78f, 0.78f)
                for (i in cAngles.indices) {
                    val c = pt(cAngles[i], cRadii[i])
                    drawCircle(Color(0xFF450A0A), radius = rx * 0.092f, center = c)
                    drawCircle(Color(0xFF9F1239), radius = rx * 0.072f, center = c - Offset(rx * 0.01f, rx * 0.01f))
                    drawCircle(Color.White.copy(alpha = 0.55f), radius = rx * 0.022f, center = c - Offset(rx * 0.03f, rx * 0.03f))
                }
                with(CakeCanvasDrawer) {
                    drawWovenLatticeStrips(center, rx, ry, topCy, startAngle, sweepAngle, crustBase, crustWarm, crustDark)
                }
            }

            SignatureLook.PASTA_FROLA_DIAMOND -> {
                val cocAngles = floatArrayOf(0.50f, 0.25f, 0.75f, 0.40f, 0.60f)
                val cocRadii = floatArrayOf(0.40f, 0.64f, 0.64f, 0.78f, 0.78f)
                for (i in cocAngles.indices) {
                    val c = pt(cocAngles[i], cocRadii[i])
                    drawCircle(Color.White.copy(alpha = 0.92f), radius = rx * 0.045f, center = c)
                    drawCircle(Color.White.copy(alpha = 0.80f), radius = rx * 0.032f, center = c + Offset(rx * 0.04f, rx * 0.02f))
                }
                clipPathScratch.reset()
                clipPathScratch.moveTo(center.x, topCy)
                for (s in 0..8) {
                    val ang = (startAngle + sweepAngle * s / 8f) * DEG_TO_RAD
                    clipPathScratch.lineTo(center.x + rx * cos(ang), topCy + ry * sin(ang))
                }
                clipPathScratch.close()
                val dirX = cos(midRad)
                val dirY = sin(midRad)
                val barW = (rx * 0.165f).coerceAtLeast(3.2f)
                clipPath(clipPathScratch) {
                    val barCenter = Offset(center.x + dirX * rx * 0.55f, topCy + dirY * ry * 0.55f)
                    for (delta in floatArrayOf(0.58f, -0.58f)) {
                        val ang = midRad + delta
                        val ax = cos(ang)
                        val ay = sin(ang)
                        drawLine(crustDark.copy(alpha = 0.45f), barCenter - Offset(ax * rx, ay * ry), barCenter + Offset(ax * rx, ay * ry), strokeWidth = barW * 1.18f)
                        drawLine(crustWarm, barCenter - Offset(ax * rx, ay * ry), barCenter + Offset(ax * rx, ay * ry), strokeWidth = barW)
                    }
                }
            }

            SignatureLook.PUMPKIN_ROSETTE -> {
                for (i in 0..5) {
                    val c = pt(0.22f + i * 0.11f, 0.36f + (i % 2) * 0.24f)
                    drawCircle(Color(0xFF7C2D12).copy(alpha = 0.45f), radius = rx * 0.025f, center = c)
                }
                val rCenter = pt(0.50f, 0.62f)
                for (p in 0..5) {
                    val pa = p * 60f * DEG_TO_RAD
                    drawCircle(Color(0xFFF3E4CE), radius = rx * 0.105f, center = rCenter + Offset(cos(pa) * rx * 0.09f, sin(pa) * rx * 0.09f))
                }
                drawCircle(Color(0xFFFFFBF2), radius = rx * 0.15f, center = rCenter)
                drawCircle(Color.White, radius = rx * 0.07f, center = rCenter - Offset(rx * 0.02f, rx * 0.02f))
            }

            SignatureLook.THAI_TEA_CLOUD -> {
                val clouds = floatArrayOf(0.32f, 0.68f, 0.50f)
                val cRad = floatArrayOf(0.66f, 0.66f, 0.42f)
                for (i in clouds.indices) {
                    val c = pt(clouds[i], cRad[i])
                    drawCircle(Color(0xFFE7DFD5), radius = rx * 0.17f, center = c + Offset(0f, rx * 0.03f))
                    drawCircle(Color(0xFFFFFBF2), radius = rx * 0.16f, center = c)
                }
                for (rFrac in floatArrayOf(0.46f, 0.72f)) {
                    drawArc(
                        color = Color(0xFFEA580C),
                        startAngle = startAngle + 8f,
                        sweepAngle = sweepAngle - 16f,
                        useCenter = false,
                        topLeft = Offset(center.x - rx * rFrac, topCy - ry * rFrac),
                        size = Size(rx * 2f * rFrac, ry * 2f * rFrac),
                        style = Stroke(width = (rx * 0.055f).coerceAtLeast(1.4f), cap = StrokeCap.Round)
                    )
                }
                val boba = pt(0.50f, 0.62f)
                drawCircle(Color(0xFF431407), radius = rx * 0.065f, center = boba)
                drawCircle(Color(0xFFF97316), radius = rx * 0.03f, center = boba - Offset(rx * 0.015f, rx * 0.015f))
            }

            SignatureLook.YAM_TOASTED_MARSHMALLOW -> {
                val peaks = floatArrayOf(0.30f, 0.70f, 0.50f)
                val pRad = floatArrayOf(0.64f, 0.64f, 0.42f)
                for (i in peaks.indices) {
                    val c = pt(peaks[i], pRad[i])
                    val rPeak = rx * 0.15f
                    drawCircle(Color(0xFFB45309).copy(alpha = 0.45f), radius = rPeak * 1.05f, center = c + Offset(0f, rPeak * 0.14f))
                    drawCircle(Color(0xFFFFF8E6), radius = rPeak, center = c)
                    drawCircle(Color(0xFFD97706).copy(alpha = 0.85f), radius = rPeak * 0.52f, center = c - Offset(rPeak * 0.12f, rPeak * 0.15f))
                    drawCircle(Color(0xFF78350F).copy(alpha = 0.75f), radius = rPeak * 0.24f, center = c - Offset(rPeak * 0.15f, rPeak * 0.18f))
                }
            }

            SignatureLook.BANOFFEE_BISCUIT_PIE -> {
                for (rFrac in floatArrayOf(0.45f, 0.75f)) {
                    drawArc(
                        color = flavor.frostingColor,
                        startAngle = startAngle + 6f,
                        sweepAngle = sweepAngle - 12f,
                        useCenter = false,
                        topLeft = Offset(center.x - rx * rFrac, topCy - ry * rFrac),
                        size = Size(rx * 2f * rFrac, ry * 2f * rFrac),
                        style = Stroke(width = (rx * 0.058f).coerceAtLeast(1.4f), cap = StrokeCap.Round)
                    )
                }
                for (i in 0..1) {
                    val b = pt(0.35f + i * 0.30f, 0.58f)
                    drawCircle(Color(0xFF92400E), radius = rx * 0.125f, center = b)
                    drawCircle(Color(0xFFFEF08A), radius = rx * 0.095f, center = b)
                }
                for (i in 0..3) {
                    val sh = pt(0.24f + i * 0.17f, if (i % 2 == 0) 0.40f else 0.74f)
                    drawCircle(Color(0xFF2B140A), radius = rx * 0.042f, center = sh)
                }
            }

            SignatureLook.FRENCH_SILK_BARK -> {
                for (i in 0..1) {
                    val r = pt(0.32f + i * 0.36f, 0.66f)
                    drawCircle(Color(0xFFE7DFD5), radius = rx * 0.145f, center = r + Offset(0f, rx * 0.025f))
                    drawCircle(Color(0xFFFFFBF2), radius = rx * 0.138f, center = r)
                    drawCircle(Color.White, radius = rx * 0.06f, center = r - Offset(rx * 0.02f, rx * 0.02f))
                }
                val shardAngles = floatArrayOf(0.50f, 0.36f, 0.64f)
                val shardRadii = floatArrayOf(0.46f, 0.44f, 0.44f)
                for (i in shardAngles.indices) {
                    val s = pt(shardAngles[i], shardRadii[i])
                    rotate(degrees = midAngle + (i - 1) * 38f, pivot = s) {
                        drawOval(Color(0xFF1F0D04), topLeft = Offset(s.x - rx * 0.14f, s.y - rx * 0.055f), size = Size(rx * 0.28f, rx * 0.11f))
                        drawLine(Color(0xFF7C4425), Offset(s.x - rx * 0.10f, s.y - rx * 0.01f), Offset(s.x + rx * 0.10f, s.y - rx * 0.01f), strokeWidth = 1.6f, cap = StrokeCap.Round)
                    }
                }
            }

            SignatureLook.PAY_QUESO_MANGO_ROSE -> {
                val petals = floatArrayOf(0.26f, 0.44f, 0.62f, 0.78f, 0.50f)
                val pRadii = floatArrayOf(0.66f, 0.68f, 0.68f, 0.64f, 0.42f)
                for (i in petals.indices) {
                    val p = pt(petals[i], pRadii[i])
                    rotate(degrees = startAngle + sweepAngle * petals[i] + 90f, pivot = p) {
                        drawOval(Color(0xFFE85D04), topLeft = Offset(p.x - rx * 0.17f, p.y - rx * 0.085f), size = Size(rx * 0.34f, rx * 0.17f))
                        drawOval(Color(0xFFFFB703), topLeft = Offset(p.x - rx * 0.145f, p.y - rx * 0.065f), size = Size(rx * 0.29f, rx * 0.13f))
                    }
                }
            }

            SignatureLook.PASTEL_DE_NATA_PUFF -> {
                val bAngles = floatArrayOf(0.32f, 0.64f, 0.48f, 0.74f)
                val bRadii = floatArrayOf(0.56f, 0.62f, 0.36f, 0.42f)
                val bWidths = floatArrayOf(0.24f, 0.20f, 0.18f, 0.14f)
                val bHeights = floatArrayOf(0.15f, 0.12f, 0.11f, 0.09f)
                for (i in bAngles.indices) {
                    val b = pt(bAngles[i], bRadii[i])
                    rotate(degrees = startAngle + sweepAngle * bAngles[i] + i * 27f, pivot = b) {
                        drawOval(Color(0xFF451A03).copy(alpha = 0.85f), topLeft = Offset(b.x - rx * bWidths[i] * 0.5f, b.y - rx * bHeights[i] * 0.5f), size = Size(rx * bWidths[i], rx * bHeights[i]))
                        drawOval(Color(0xFF1F0D04).copy(alpha = 0.78f), topLeft = Offset(b.x - rx * bWidths[i] * 0.30f, b.y - rx * bHeights[i] * 0.28f), size = Size(rx * bWidths[i] * 0.60f, rx * bHeights[i] * 0.56f))
                    }
                }
            }

            SignatureLook.APPLE_DOME_CARAMEL -> {
                // Carved apple leaf steam vents + caramelized cinnamon apple slivers + sparkling sugar crystals
                val vents = floatArrayOf(0.34f, 0.66f)
                for (v in vents) {
                    val c = pt(v, 0.58f)
                    rotate(degrees = midAngle + 25f, pivot = c) {
                        drawOval(crustDark, topLeft = Offset(c.x - rx * 0.13f, c.y - rx * 0.055f), size = Size(rx * 0.26f, rx * 0.11f))
                        drawOval(Color(0xFFB91C1C), topLeft = Offset(c.x - rx * 0.10f, c.y - rx * 0.036f), size = Size(rx * 0.20f, rx * 0.072f))
                    }
                }
                for (i in 0..3) {
                    val s = pt(0.26f + i * 0.16f, if (i % 2 == 0) 0.40f else 0.74f)
                    drawCircle(Color(0xFFFFFBEB).copy(alpha = 0.90f), radius = rx * 0.025f, center = s)
                }
            }

            SignatureLook.KEY_LIME_ZEST_WHEEL -> {
                // Piped snowy whipped cream peaks along outer crust + twisted fresh green key-lime wheel slice
                for (i in 0..1) {
                    val w = pt(0.28f + i * 0.44f, 0.74f)
                    drawCircle(Color(0xFFF7FEE7), radius = rx * 0.125f, center = w)
                }
                val lime = pt(0.50f, 0.52f)
                drawCircle(Color(0xFF3F6212), radius = rx * 0.165f, center = lime)
                drawCircle(Color(0xFFBEF264), radius = rx * 0.13f, center = lime)
                drawCircle(Color.White, radius = rx * 0.035f, center = lime)
            }

            SignatureLook.NORDIC_BILBERRY_LATTICE -> {
                // Deep indigo wild bilberries bursting between golden lattice + vanilla custard pearls
                for (i in 0..4) {
                    val b = pt(0.26f + i * 0.12f, if (i % 2 == 0) 0.42f else 0.68f)
                    drawCircle(Color(0xFF1E1B4B), radius = rx * 0.08f, center = b)
                    drawCircle(Color(0xFF6366F1), radius = rx * 0.03f, center = b - Offset(rx * 0.02f, rx * 0.02f))
                }
                with(CakeCanvasDrawer) {
                    drawWovenLatticeStrips(center, rx, ry, topCy, startAngle, sweepAngle, crustBase, crustWarm, crustDark)
                }
                val v = pt(0.50f, 0.54f)
                drawCircle(Color(0xFFFEF3C7), radius = rx * 0.055f, center = v)
            }

            SignatureLook.BUKO_COCONUT_DOME -> {
                // Crisp eggwash-glazed vents revealing glossy white young coconut flesh strips + pandan leaf accent
                val vents = floatArrayOf(0.32f, 0.68f, 0.50f)
                val vRad = floatArrayOf(0.58f, 0.58f, 0.36f)
                for (i in vents.indices) {
                    val c = pt(vents[i], vRad[i])
                    rotate(degrees = startAngle + sweepAngle * vents[i] + 30f, pivot = c) {
                        drawOval(Color(0xFF7C4716).copy(alpha = 0.92f), topLeft = Offset(c.x - rx * 0.135f, c.y - rx * 0.058f), size = Size(rx * 0.27f, rx * 0.116f))
                        drawOval(Color.White, topLeft = Offset(c.x - rx * 0.10f, c.y - rx * 0.036f), size = Size(rx * 0.20f, rx * 0.072f))
                    }
                }
                val pandan = pt(0.50f, 0.78f)
                drawCircle(Color(0xFF15803D), radius = rx * 0.055f, center = pandan)
            }

            SignatureLook.HOKKAIDO_BAKED_MILK -> {
                // Iconic Hokkaido baked cheese-milk tart: caramelized golden-amber crust rim & toasted dome blister
                drawArc(
                    color = Color(0xFFD97706).copy(alpha = 0.80f),
                    startAngle = startAngle + 4f,
                    sweepAngle = sweepAngle - 8f,
                    useCenter = false,
                    topLeft = Offset(center.x - rx * 0.78f, topCy - ry * 0.78f),
                    size = Size(rx * 1.56f, ry * 1.56f),
                    style = Stroke(width = (rx * 0.10f).coerceAtLeast(2.0f))
                )
                val curl = pt(0.50f, 0.54f)
                drawCircle(Color(0xFFF59E0B), radius = rx * 0.15f, center = curl)
                drawCircle(Color(0xFFFDE68A), radius = rx * 0.11f, center = curl)
                drawCircle(Color(0xFF9A3412).copy(alpha = 0.68f), radius = rx * 0.052f, center = curl - Offset(rx * 0.03f, rx * 0.03f))
            }

            SignatureLook.AZUKI_MATCHA_DUAL -> {
                // Wavy zen matcha powder arc + 3 plump glossy sweet red azuki beans + mochi pearl
                drawArc(
                    color = Color(0xFFDCFCE7).copy(alpha = 0.75f),
                    startAngle = startAngle + 8f,
                    sweepAngle = sweepAngle - 16f,
                    useCenter = false,
                    topLeft = Offset(center.x - rx * 0.68f, topCy - ry * 0.68f),
                    size = Size(rx * 1.36f, ry * 1.36f),
                    style = Stroke(width = (rx * 0.055f).coerceAtLeast(1.4f), cap = StrokeCap.Round)
                )
                for (i in 0..2) {
                    val a = pt(0.32f + i * 0.18f, 0.60f)
                    drawCircle(Color(0xFF7F1D1D), radius = rx * 0.068f, center = a)
                    drawCircle(Color.White.copy(alpha = 0.55f), radius = rx * 0.02f, center = a - Offset(rx * 0.02f, rx * 0.02f))
                }
                val mochi = pt(0.50f, 0.38f)
                drawCircle(Color(0xFFBBF7D0), radius = rx * 0.085f, center = mochi)
            }

            SignatureLook.MELKTERT_CINNAMON_SPOKES -> {
                // Traditional radial cinnamon-sugar dusting spokes + whole cinnamon bark stick
                val pStart = pt(0.50f, 0.22f)
                val pEnd = pt(0.50f, 0.82f)
                drawLine(Color(0xFF8B4513).copy(alpha = 0.78f), pStart, pEnd, strokeWidth = (rx * 0.055f).coerceAtLeast(1.4f), cap = StrokeCap.Round)
                for (i in 0..5) {
                    val d = pt(0.24f + i * 0.105f, 0.42f + (i % 2) * 0.28f)
                    drawCircle(Color(0xFF9A4E1C).copy(alpha = 0.80f), radius = rx * 0.032f, center = d)
                }
                val stick = pt(0.50f, 0.56f)
                rotate(degrees = midAngle + 25f, pivot = stick) {
                    drawOval(Color(0xFF7C2D12), topLeft = Offset(stick.x - rx * 0.16f, stick.y - rx * 0.045f), size = Size(rx * 0.32f, rx * 0.09f))
                }
            }

            SignatureLook.TAMARIND_MANGO_LATTICE -> {
                // Dark glossy tamarind-caramel ribbons over golden lattice + fresh mango crescent
                with(CakeCanvasDrawer) {
                    drawWovenLatticeStrips(center, rx, ry, topCy, startAngle, sweepAngle, crustBase, crustWarm, crustDark)
                }
                drawArc(
                    color = Color(0xFF451A03).copy(alpha = 0.88f),
                    startAngle = startAngle + 8f,
                    sweepAngle = sweepAngle - 16f,
                    useCenter = false,
                    topLeft = Offset(center.x - rx * 0.62f, topCy - ry * 0.62f),
                    size = Size(rx * 1.24f, ry * 1.24f),
                    style = Stroke(width = (rx * 0.06f).coerceAtLeast(1.4f), cap = StrokeCap.Round)
                )
                val m = pt(0.50f, 0.56f)
                rotate(degrees = midAngle + 80f, pivot = m) {
                    drawOval(Color(0xFFFACC15), topLeft = Offset(m.x - rx * 0.14f, m.y - rx * 0.06f), size = Size(rx * 0.28f, rx * 0.12f))
                }
            }

            SignatureLook.CHIRIMOYA_SEEDS_MERINGUE -> {
                // Iconic glossy black teardrop chirimoya seeds + torched meringue kiss + lime zest
                val sAngles = floatArrayOf(0.32f, 0.68f, 0.42f, 0.58f)
                val sRadii = floatArrayOf(0.56f, 0.56f, 0.72f, 0.72f)
                for (i in sAngles.indices) {
                    val s = pt(sAngles[i], sRadii[i])
                    rotate(degrees = midAngle + (i - 1.5f) * 35f, pivot = s) {
                        drawOval(Color(0xFF1F0D04), topLeft = Offset(s.x - rx * 0.07f, s.y - rx * 0.042f), size = Size(rx * 0.14f, rx * 0.084f))
                        drawCircle(Color.White.copy(alpha = 0.6f), radius = rx * 0.015f, center = s - Offset(rx * 0.02f, 0f))
                    }
                }
                val m = pt(0.50f, 0.42f)
                drawCircle(Color(0xFFFFFBEB), radius = rx * 0.125f, center = m)
                drawCircle(Color(0xFFD97706).copy(alpha = 0.55f), radius = rx * 0.048f, center = m)
            }

            SignatureLook.ROMEO_JULIET_HEARTS -> {
                // Half white Minas cheese / half ruby guava swirl + sculpted red & white rosette
                drawArc(
                    color = Color.White.copy(alpha = 0.94f),
                    startAngle = startAngle + sweepAngle * 0.46f,
                    sweepAngle = sweepAngle * 0.48f,
                    useCenter = true,
                    topLeft = Offset(center.x - rx * 0.86f, topCy - ry * 0.86f),
                    size = Size(rx * 1.72f, ry * 1.72f)
                )
                val h = pt(0.50f, 0.56f)
                drawCircle(Color(0xFF9F1239), radius = rx * 0.135f, center = h)
                drawCircle(Color.White, radius = rx * 0.075f, center = h)
                drawCircle(Color(0xFFE11D48), radius = rx * 0.036f, center = h)
            }

            SignatureLook.CALABAZA_PEPITA_BRAID -> {
                // Piloncillo dark caramel slash vents + roasted green pepita pumpkin seeds
                for (i in 0..1) {
                    val v = pt(0.36f + i * 0.28f, 0.52f)
                    rotate(degrees = midAngle + 25f, pivot = v) {
                        drawOval(Color(0xFF451A03), topLeft = Offset(v.x - rx * 0.12f, v.y - rx * 0.042f), size = Size(rx * 0.24f, rx * 0.084f))
                        drawOval(Color(0xFFFF6B1A), topLeft = Offset(v.x - rx * 0.09f, v.y - rx * 0.026f), size = Size(rx * 0.18f, rx * 0.052f))
                    }
                }
                for (i in 0..2) {
                    val p = pt(0.30f + i * 0.20f, 0.72f)
                    rotate(degrees = midAngle + i * 40f, pivot = p) {
                        drawOval(Color(0xFF15803D), topLeft = Offset(p.x - rx * 0.075f, p.y - rx * 0.038f), size = Size(rx * 0.15f, rx * 0.076f))
                    }
                }
            }

            SignatureLook.BAKLAVA_PHYLLO_DIAMONDS -> {
                // Wide flat golden phyllo diamond bars + emerald Gaziantep pistachio & walnut heart
                clipPathScratch.reset()
                clipPathScratch.moveTo(center.x, topCy)
                for (s in 0..8) {
                    val ang = (startAngle + sweepAngle * s / 8f) * DEG_TO_RAD
                    clipPathScratch.lineTo(center.x + rx * cos(ang), topCy + ry * sin(ang))
                }
                clipPathScratch.close()
                val dirX = cos(midRad)
                val dirY = sin(midRad)
                val barW = (rx * 0.13f).coerceAtLeast(2.6f)
                clipPath(clipPathScratch) {
                    val bc = Offset(center.x + dirX * rx * 0.54f, topCy + dirY * ry * 0.54f)
                    for (delta in floatArrayOf(0.56f, -0.56f)) {
                        val ang = midRad + delta
                        val ax = cos(ang)
                        val ay = sin(ang)
                        drawLine(Color(0xFF9A5218), bc - Offset(ax * rx, ay * ry), bc + Offset(ax * rx, ay * ry), strokeWidth = barW * 1.15f)
                        drawLine(Color(0xFFFEF08A), bc - Offset(ax * rx, ay * ry), bc + Offset(ax * rx, ay * ry), strokeWidth = barW)
                    }
                }
                val pist = pt(0.50f, 0.54f)
                drawCircle(Color(0xFF15803D), radius = rx * 0.125f, center = pist)
                drawCircle(Color(0xFF22C55E), radius = rx * 0.08f, center = pist - Offset(rx * 0.02f, rx * 0.02f))
                drawCircle(Color(0xFF78350F), radius = rx * 0.045f, center = pist + Offset(rx * 0.05f, rx * 0.03f))
            }

            SignatureLook.ASHTA_FIG_ROSE_TART -> {
                // Creamy ivory Ashta peaks + halved fresh purple/ruby fig + bright pink rose petals + green pistachios
                val fig = pt(0.50f, 0.54f)
                drawCircle(Color(0xFF581C87), radius = rx * 0.14f, center = fig)
                drawCircle(Color(0xFFF43F5E), radius = rx * 0.098f, center = fig)
                drawCircle(Color(0xFFFDE68A), radius = rx * 0.036f, center = fig)
                for (i in 0..2) {
                    val p = pt(0.28f + i * 0.22f, 0.74f)
                    drawCircle(if (i % 2 == 0) Color(0xFF16A34A) else Color(0xFFF472B6), radius = rx * 0.055f, center = p)
                }
            }

            SignatureLook.KLEICHA_WOODEN_STAMP -> {
                // Embossed wooden-mold radial geometric stamp arcs + black & white sesame seed crown
                for (rFrac in floatArrayOf(0.42f, 0.66f)) {
                    drawArc(
                        color = crustDark.copy(alpha = 0.65f),
                        startAngle = startAngle + 5f,
                        sweepAngle = sweepAngle - 10f,
                        useCenter = false,
                        topLeft = Offset(center.x - rx * rFrac, topCy - ry * rFrac),
                        size = Size(rx * 2f * rFrac, ry * 2f * rFrac),
                        style = Stroke(width = (rx * 0.052f).coerceAtLeast(1.3f))
                    )
                }
                val s = pt(0.50f, 0.54f)
                drawCircle(Color(0xFF451A03), radius = rx * 0.095f, center = s)
                for (i in 0..4) {
                    val k = pt(0.26f + i * 0.12f, if (i % 2 == 0) 0.42f else 0.72f)
                    drawCircle(if (i % 2 == 0) Color(0xFFFFFAF0) else Color(0xFF290F02), radius = rx * 0.032f, center = k)
                }
            }

            else -> {
                val handledEuAm = with(GlobalPieSignatureRendererEuAm) {
                    drawGlobalPieTopEuAm(center, rx, ry, topCy, startAngle, sweepAngle, flavor, crustBase, crustWarm, crustDark, clipPathScratch)
                }
                if (!handledEuAm) {
                    with(GlobalPieSignatureRendererAsiaMena) {
                        drawGlobalPieTopAsiaMena(center, rx, ry, topCy, startAngle, sweepAngle, flavor, crustBase, crustWarm, crustDark, clipPathScratch)
                    }
                }
            }
        }
    }
}
