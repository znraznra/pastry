package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.game.CakeFlavor
import com.example.game.SignatureLook
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal object GlobalCakeSignatureRenderer {
    private const val DEG_TO_RAD = (PI / 180.0).toFloat()

    fun DrawScope.drawGlobalCakeCutBand(
        cx: Float,
        topCy: Float,
        edgeX: Float,
        edgeY: Float,
        wallHeight: Float,
        flavor: CakeFlavor,
        fillPath: Path
    ): Boolean {
        when (flavor.signatureLook) {
            SignatureLook.BLACK_FOREST_CHERRY_CURL -> {
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.24f, 0.40f, Color(0xFFFFFBFB), fillPath)
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.58f, 0.74f, Color(0xFF991B1B), fillPath)
                return true
            }
            SignatureLook.SACHER_APRICOT_SEAL -> {
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.45f, 0.56f, Color(0xFFF59E0B), fillPath)
                return true
            }
            SignatureLook.PRINCESS_MARZIPAN_ROSE -> {
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.28f, 0.48f, Color(0xFFFDE047), fillPath)
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.68f, 0.82f, Color(0xFFE11D48), fillPath)
                return true
            }
            SignatureLook.DOBOS_CARAMEL_FAN -> {
                for (layer in 0..4) {
                    val topF = 0.14f + layer * 0.16f
                    val col = if (layer % 2 == 0) Color(0xFF451A03) else Color(0xFFF59E0B)
                    drawStripe(cx, topCy, edgeX, edgeY, wallHeight, topF, topF + 0.08f, col, fillPath)
                }
                return true
            }
            SignatureLook.LAPIS_LEGIT_BANDS -> {
                for (layer in 0..5) {
                    val topF = 0.12f + layer * 0.135f
                    val col = if (layer % 2 == 0) Color(0xFF78350F) else Color(0xFFFDE047)
                    drawStripe(cx, topCy, edgeX, edgeY, wallHeight, topF, topF + 0.065f, col, fillPath)
                }
                return true
            }
            SignatureLook.MILO_DINOSAUR_CRUMBLE -> {
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.36f, 0.62f, Color(0xFFFFF8E1), fillPath)
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.62f, 0.72f, Color(0xFF3E2723), fillPath)
                return true
            }
            SignatureLook.HOJICHA_KINAKO_SWIRL -> {
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.30f, 0.46f, Color(0xFFFAF0E6), fillPath)
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.62f, 0.74f, Color(0xFF3B2114), fillPath)
                return true
            }
            SignatureLook.BLACK_CAKE_RUM_FRUIT -> {
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.44f, 0.56f, Color(0xFF701A75), fillPath)
                val mx = (cx + edgeX) * 0.5f
                val my = (topCy + edgeY) * 0.5f + wallHeight * 0.28f
                drawCircle(Color(0xFFE11D48), radius = (wallHeight * 0.07f).coerceAtLeast(1.4f), center = Offset(mx, my))
                drawCircle(Color(0xFFF59E0B), radius = (wallHeight * 0.06f).coerceAtLeast(1.2f), center = Offset((cx + edgeX) * 0.32f, (topCy + edgeY) * 0.32f + wallHeight * 0.72f))
                return true
            }
            SignatureLook.PAVLOVA_KIWI_CROWN -> {
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.20f, 0.80f, Color(0xFFFFFFFF), fillPath)
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.44f, 0.58f, Color(0xFFFACC15), fillPath)
                return true
            }
            SignatureLook.MEDOVIK_HONEY_STRIPES -> {
                for (layer in 0..4) {
                    val topF = 0.14f + layer * 0.16f
                    val col = if (layer % 2 == 0) Color(0xFFFFFBEB) else Color(0xFF92400E)
                    drawStripe(cx, topCy, edgeX, edgeY, wallHeight, topF, topF + 0.085f, col, fillPath)
                }
                return true
            }
            SignatureLook.SEVILLIAN_ORANGE_ALMOND -> {
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.42f, 0.60f, Color(0xFFEA580C), fillPath)
                return true
            }
            else -> return with(GlobalCakeSignatureRenderer50CutWall) {
                drawGlobalCake50CutBand(cx, topCy, edgeX, edgeY, wallHeight, flavor, fillPath)
            }
        }
    }

    fun DrawScope.drawGlobalCakeOuterWall(
        center: Offset,
        cakeRx: Float,
        cakeRy: Float,
        topCy: Float,
        wallHeight: Float,
        startAngle: Float,
        sweepAngle: Float,
        flavor: CakeFlavor,
        fillPath: Path
    ): Boolean {
        when (flavor.signatureLook) {
            SignatureLook.BLACK_FOREST_CHERRY_CURL -> {
                drawPath(fillPath, color = Color(0xFF991B1B))
                for (i in 0..5) {
                    val f = (i + 0.5f) / 6f
                    val ang = (startAngle + sweepAngle * f) * DEG_TO_RAD
                    val sx = center.x + cakeRx * 0.99f * cos(ang)
                    val sy = topCy + cakeRy * 0.99f * sin(ang) + wallHeight * (0.28f + (i % 3) * 0.24f)
                    drawCircle(if (i % 2 == 0) Color(0xFF3E1C0B) else Color(0xFFFFFBFB), radius = (cakeRx * 0.036f).coerceAtLeast(1.3f), center = Offset(sx, sy))
                }
                return true
            }
            SignatureLook.SACHER_APRICOT_SEAL -> {
                drawArc(
                    color = Color(0xFF3E1E16),
                    startAngle = startAngle + 2f,
                    sweepAngle = sweepAngle - 4f,
                    useCenter = false,
                    topLeft = Offset(center.x - cakeRx, topCy + wallHeight * 0.30f - cakeRy),
                    size = Size(cakeRx * 2f, cakeRy * 2f),
                    style = Stroke(width = (wallHeight * 0.14f).coerceAtLeast(1.8f))
                )
                return true
            }
            SignatureLook.PRINCESS_MARZIPAN_ROSE -> {
                drawArc(
                    color = Color(0xFF86EFAC),
                    startAngle = startAngle + 1f,
                    sweepAngle = sweepAngle - 2f,
                    useCenter = false,
                    topLeft = Offset(center.x - cakeRx, topCy + wallHeight * 0.85f - cakeRy),
                    size = Size(cakeRx * 2f, cakeRy * 2f),
                    style = Stroke(width = (wallHeight * 0.18f).coerceAtLeast(2.0f))
                )
                return true
            }
            SignatureLook.DOBOS_CARAMEL_FAN -> {
                for (stripe in 1..4) {
                    val frac = stripe * 0.18f
                    val col = if (stripe % 2 == 1) Color(0xFF451A03) else Color(0xFFFDE68A)
                    drawArc(
                        color = col,
                        startAngle = startAngle + 1.5f,
                        sweepAngle = sweepAngle - 3f,
                        useCenter = false,
                        topLeft = Offset(center.x - cakeRx, topCy + wallHeight * frac - cakeRy),
                        size = Size(cakeRx * 2f, cakeRy * 2f),
                        style = Stroke(width = (wallHeight * 0.10f).coerceAtLeast(1.6f))
                    )
                }
                return true
            }
            SignatureLook.LAPIS_LEGIT_BANDS -> {
                for (stripe in 1..5) {
                    val frac = stripe * 0.155f
                    val col = if (stripe % 2 == 1) Color(0xFF78350F) else Color(0xFFFCD34D)
                    drawArc(
                        color = col,
                        startAngle = startAngle + 1.5f,
                        sweepAngle = sweepAngle - 3f,
                        useCenter = false,
                        topLeft = Offset(center.x - cakeRx, topCy + wallHeight * frac - cakeRy),
                        size = Size(cakeRx * 2f, cakeRy * 2f),
                        style = Stroke(width = (wallHeight * 0.08f).coerceAtLeast(1.4f))
                    )
                }
                return true
            }
            SignatureLook.MILO_DINOSAUR_CRUMBLE -> {
                drawPath(fillPath, color = Color(0xFFFFF8E1))
                for (i in 0..5) {
                    val f = (i + 0.5f) / 6f
                    val ang = (startAngle + sweepAngle * f) * DEG_TO_RAD
                    val sx = center.x + cakeRx * 0.99f * cos(ang)
                    val sy = topCy + cakeRy * 0.99f * sin(ang) + wallHeight * (0.34f + (i % 2) * 0.34f)
                    drawCircle(Color(0xFF3E2723), radius = (cakeRx * 0.042f).coerceAtLeast(1.5f), center = Offset(sx, sy))
                }
                return true
            }
            SignatureLook.HOJICHA_KINAKO_SWIRL -> {
                drawPath(fillPath, color = Color(0xFF3B2114))
                drawArc(
                    color = Color(0xFFFAF0E6),
                    startAngle = startAngle + 1.5f,
                    sweepAngle = sweepAngle - 3f,
                    useCenter = false,
                    topLeft = Offset(center.x - cakeRx, topCy + wallHeight * 0.36f - cakeRy),
                    size = Size(cakeRx * 2f, cakeRy * 2f),
                    style = Stroke(width = (wallHeight * 0.14f).coerceAtLeast(1.8f))
                )
                return true
            }
            SignatureLook.BLACK_CAKE_RUM_FRUIT -> {
                drawPath(fillPath, color = Color(0xFF701A75))
                for (i in 0..4) {
                    val f = (i + 0.5f) / 5f
                    val ang = (startAngle + sweepAngle * f) * DEG_TO_RAD
                    val sx = center.x + cakeRx * 0.99f * cos(ang)
                    val sy = topCy + cakeRy * 0.99f * sin(ang) + wallHeight * 0.84f
                    drawCircle(Color(0xFFFFF7ED), radius = (cakeRx * 0.042f).coerceAtLeast(1.5f), center = Offset(sx, sy))
                }
                return true
            }
            SignatureLook.PAVLOVA_KIWI_CROWN -> {
                for (i in 0..4) {
                    val f = (i + 0.5f) / 5f
                    val ang = (startAngle + sweepAngle * f) * DEG_TO_RAD
                    val tx = center.x + cakeRx * 0.99f * cos(ang)
                    val ty = topCy + cakeRy * 0.99f * sin(ang)
                    drawLine(
                        color = Color(0xFFFFFBEB),
                        start = Offset(tx, ty + wallHeight * 0.14f),
                        end = Offset(tx, ty + wallHeight * 0.90f),
                        strokeWidth = (cakeRx * 0.075f).coerceAtLeast(1.7f),
                        cap = StrokeCap.Round
                    )
                }
                return true
            }
            SignatureLook.MEDOVIK_HONEY_STRIPES -> {
                for (stripe in 1..4) {
                    val frac = stripe * 0.19f
                    val col = if (stripe % 2 == 1) Color(0xFFFFFBEB) else Color(0xFF92400E)
                    drawArc(
                        color = col,
                        startAngle = startAngle + 1.5f,
                        sweepAngle = sweepAngle - 3f,
                        useCenter = false,
                        topLeft = Offset(center.x - cakeRx, topCy + wallHeight * frac - cakeRy),
                        size = Size(cakeRx * 2f, cakeRy * 2f),
                        style = Stroke(width = (wallHeight * 0.11f).coerceAtLeast(1.7f))
                    )
                }
                return true
            }
            SignatureLook.SEVILLIAN_ORANGE_ALMOND -> {
                drawPath(fillPath, color = flavor.fillingColor)
                for (i in 0..4) {
                    val f = (i + 0.5f) / 5f
                    val ang = (startAngle + sweepAngle * f) * DEG_TO_RAD
                    val sx = center.x + cakeRx * 0.99f * cos(ang)
                    val sy = topCy + cakeRy * 0.99f * sin(ang) + wallHeight * (0.35f + (i % 2) * 0.30f)
                    drawCircle(Color(0xFFFFF7ED), radius = (cakeRx * 0.038f).coerceAtLeast(1.3f), center = Offset(sx, sy))
                }
                return true
            }
            else -> return with(GlobalCakeSignatureRenderer50CutWall) {
                drawGlobalCake50OuterWall(center, cakeRx, cakeRy, topCy, wallHeight, startAngle, sweepAngle, flavor, fillPath)
            }
        }
    }

    fun DrawScope.drawGlobalCakeSignatureTop(
        center: Offset,
        rx: Float,
        ry: Float,
        topCy: Float,
        startAngle: Float,
        sweepAngle: Float,
        flavor: CakeFlavor
    ): Boolean {
        val midAngle = startAngle + sweepAngle * 0.5f

        fun pt(angFrac: Float, radFrac: Float): Offset {
            val r = (startAngle + sweepAngle * angFrac) * DEG_TO_RAD
            return Offset(center.x + rx * radFrac * cos(r), topCy + ry * radFrac * sin(r))
        }

        when (flavor.signatureLook) {
            SignatureLook.BLACK_FOREST_CHERRY_CURL -> {
                // Dark chocolate curls + piped snow-white Chantilly cream cloud + whole kirsch cherry with stem
                for (i in 0..3) {
                    val c = pt(0.24f + i * 0.17f, if (i % 2 == 0) 0.42f else 0.74f)
                    rotate(degrees = midAngle + i * 38f, pivot = c) {
                        drawOval(Color(0xFF4A2511), topLeft = Offset(c.x - rx * 0.10f, c.y - rx * 0.036f), size = Size(rx * 0.20f, rx * 0.072f))
                    }
                }
                val cream = pt(0.50f, 0.62f)
                drawCircle(Color(0xFFE7DFD5), radius = rx * 0.155f, center = cream + Offset(0f, rx * 0.02f))
                drawCircle(Color(0xFFFFFBFB), radius = rx * 0.145f, center = cream)
                val cherry = pt(0.50f, 0.56f)
                drawCircle(Color(0xFF7F1D1D), radius = rx * 0.105f, center = cherry)
                drawCircle(Color(0xFFDC2626), radius = rx * 0.078f, center = cherry - Offset(rx * 0.015f, rx * 0.015f))
                drawCircle(Color.White.copy(alpha = 0.65f), radius = rx * 0.024f, center = cherry - Offset(rx * 0.035f, rx * 0.035f))
                drawLine(Color(0xFF3F6212), cherry - Offset(0f, rx * 0.08f), cherry + Offset(rx * 0.08f, -rx * 0.18f), strokeWidth = 1.6f, cap = StrokeCap.Round)
                return true
            }

            SignatureLook.SACHER_APRICOT_SEAL -> {
                // Glossy apricot gleam ring + iconic circular Viennese dark-chocolate Sacher wax seal
                drawArc(
                    color = Color(0xFFF59E0B).copy(alpha = 0.85f),
                    startAngle = startAngle + 7f,
                    sweepAngle = sweepAngle - 14f,
                    useCenter = false,
                    topLeft = Offset(center.x - rx * 0.76f, topCy - ry * 0.76f),
                    size = Size(rx * 1.52f, ry * 1.52f),
                    style = Stroke(width = (rx * 0.045f).coerceAtLeast(1.2f), cap = StrokeCap.Round)
                )
                val seal = pt(0.50f, 0.54f)
                drawCircle(Color(0xFFCA8A04), radius = rx * 0.17f, center = seal)
                drawCircle(Color(0xFF1F0D04), radius = rx * 0.145f, center = seal)
                drawCircle(Color(0xFFFACC15), radius = rx * 0.10f, center = seal, style = Stroke(width = 1.6f))
                drawCircle(Color(0xFFFACC15), radius = rx * 0.035f, center = seal)
                return true
            }

            SignatureLook.PRINCESS_MARZIPAN_ROSE -> {
                // Powdered sugar ring + lush sculpted pink marzipan rosebud + twin vivid green marzipan leaves
                drawArc(
                    color = Color.White.copy(alpha = 0.72f),
                    startAngle = startAngle + 8f,
                    sweepAngle = sweepAngle - 16f,
                    useCenter = false,
                    topLeft = Offset(center.x - rx * 0.74f, topCy - ry * 0.74f),
                    size = Size(rx * 1.48f, ry * 1.48f),
                    style = Stroke(width = (rx * 0.055f).coerceAtLeast(1.4f), cap = StrokeCap.Round)
                )
                val r = pt(0.50f, 0.54f)
                for (i in 0..1) {
                    val lf = r + Offset(if (i == 0) -rx * 0.13f else rx * 0.13f, rx * 0.06f)
                    rotate(degrees = if (i == 0) -25f else 25f, pivot = lf) {
                        drawOval(Color(0xFF15803D), topLeft = Offset(lf.x - rx * 0.10f, lf.y - rx * 0.045f), size = Size(rx * 0.20f, rx * 0.09f))
                    }
                }
                for (p in 0..4) {
                    val pa = p * 72f * DEG_TO_RAD
                    drawCircle(Color(0xFFFB7185), radius = rx * 0.088f, center = r + Offset(cos(pa) * rx * 0.075f, sin(pa) * rx * 0.075f))
                }
                drawCircle(Color(0xFFF43F5E), radius = rx * 0.095f, center = r)
                drawCircle(Color(0xFFFFE4E6), radius = rx * 0.045f, center = r - Offset(rx * 0.02f, rx * 0.02f))
                return true
            }

            SignatureLook.DOBOS_CARAMEL_FAN -> {
                // Piped dark chocolate rosette + translucent golden hard-crack caramel fan wedge
                val ch = pt(0.36f, 0.64f)
                drawCircle(Color(0xFF3E1C0B), radius = rx * 0.125f, center = ch)
                drawCircle(Color(0xFF6B3A1E), radius = rx * 0.072f, center = ch)
                val fan = pt(0.56f, 0.52f)
                rotate(degrees = midAngle + 28f, pivot = fan) {
                    drawOval(Color(0xFF92400E), topLeft = Offset(fan.x - rx * 0.21f, fan.y - rx * 0.10f), size = Size(rx * 0.42f, rx * 0.20f))
                    drawOval(Color(0xFFF59E0B), topLeft = Offset(fan.x - rx * 0.175f, fan.y - rx * 0.072f), size = Size(rx * 0.35f, rx * 0.144f))
                    drawOval(Color(0xFFFEF08A).copy(alpha = 0.72f), topLeft = Offset(fan.x - rx * 0.11f, fan.y - rx * 0.04f), size = Size(rx * 0.22f, rx * 0.08f))
                }
                return true
            }

            SignatureLook.LAPIS_LEGIT_BANDS -> {
                // Concentric toasted spice rings + golden butter glaze diamond + whole clove/star spice dots
                for (rFrac in floatArrayOf(0.42f, 0.66f)) {
                    drawArc(
                        color = Color(0xFFFDE047).copy(alpha = 0.85f),
                        startAngle = startAngle + 5f,
                        sweepAngle = sweepAngle - 10f,
                        useCenter = false,
                        topLeft = Offset(center.x - rx * rFrac, topCy - ry * rFrac),
                        size = Size(rx * 2f * rFrac, ry * 2f * rFrac),
                        style = Stroke(width = (rx * 0.055f).coerceAtLeast(1.4f))
                    )
                }
                val spice = pt(0.50f, 0.54f)
                drawCircle(Color(0xFF78350F), radius = rx * 0.12f, center = spice)
                drawCircle(Color(0xFFFCD34D), radius = rx * 0.068f, center = spice)
                for (i in 0..3) {
                    val pa = i * 90f * DEG_TO_RAD
                    drawCircle(Color(0xFF451A03), radius = rx * 0.028f, center = spice + Offset(cos(pa) * rx * 0.11f, sin(pa) * rx * 0.11f))
                }
                return true
            }

            SignatureLook.MILO_DINOSAUR_CRUMBLE -> {
                // Condensed milk cream puddle + heaped malted Milo powder mound & crunch nuggets
                drawArc(
                    color = Color(0xFFFFF8E1).copy(alpha = 0.90f),
                    startAngle = startAngle + 7f,
                    sweepAngle = sweepAngle - 14f,
                    useCenter = true,
                    topLeft = Offset(center.x - rx * 0.76f, topCy - ry * 0.76f),
                    size = Size(rx * 1.52f, ry * 1.52f)
                )
                val mound = pt(0.50f, 0.56f)
                drawCircle(Color(0xFF3E2723), radius = rx * 0.175f, center = mound)
                drawCircle(Color(0xFF5D4037), radius = rx * 0.125f, center = mound - Offset(rx * 0.02f, rx * 0.02f))
                for (i in 0..5) {
                    val k = pt(0.24f + i * 0.105f, if (i % 2 == 0) 0.42f else 0.76f)
                    drawCircle(Color(0xFF3E2723), radius = rx * 0.044f, center = k)
                }
                return true
            }

            SignatureLook.HOJICHA_KINAKO_SWIRL -> {
                // Half roasted kinako cream, dark kuromitsu syrup drop + matcha green tea leaf
                drawArc(
                    color = Color(0xFFFAF0E6).copy(alpha = 0.90f),
                    startAngle = startAngle + sweepAngle * 0.48f,
                    sweepAngle = sweepAngle * 0.44f,
                    useCenter = true,
                    topLeft = Offset(center.x - rx * 0.82f, topCy - ry * 0.82f),
                    size = Size(rx * 1.64f, ry * 1.64f)
                )
                val drop = pt(0.46f, 0.54f)
                drawCircle(Color(0xFF3B2114), radius = rx * 0.135f, center = drop)
                drawCircle(Color(0xFFC29B61), radius = rx * 0.075f, center = drop)
                val leaf = pt(0.64f, 0.68f)
                rotate(degrees = midAngle - 20f, pivot = leaf) {
                    drawOval(Color(0xFF15803D), topLeft = Offset(leaf.x - rx * 0.13f, leaf.y - rx * 0.055f), size = Size(rx * 0.26f, rx * 0.11f))
                }
                return true
            }

            SignatureLook.BLACK_CAKE_RUM_FRUIT -> {
                // Snowy Caribbean royal-icing lattice ring + rum-macerated red cherry & dark currants
                drawArc(
                    color = Color(0xFFFFF7ED).copy(alpha = 0.90f),
                    startAngle = startAngle + 5f,
                    sweepAngle = sweepAngle - 10f,
                    useCenter = false,
                    topLeft = Offset(center.x - rx * 0.74f, topCy - ry * 0.74f),
                    size = Size(rx * 1.48f, ry * 1.48f),
                    style = Stroke(width = (rx * 0.068f).coerceAtLeast(1.5f), cap = StrokeCap.Round)
                )
                val c = pt(0.50f, 0.54f)
                drawCircle(Color(0xFFE11D48), radius = rx * 0.125f, center = c)
                drawCircle(Color(0xFFFFE4E6).copy(alpha = 0.55f), radius = rx * 0.032f, center = c - Offset(rx * 0.04f, rx * 0.04f))
                for (i in 0..3) {
                    val r = pt(0.28f + i * 0.15f, if (i % 2 == 0) 0.40f else 0.74f)
                    drawCircle(Color(0xFF701A75), radius = rx * 0.048f, center = r)
                }
                return true
            }

            SignatureLook.PAVLOVA_KIWI_CROWN -> {
                // Fluffy white whipped cream base + bright green kiwi half-moon with pale center & seeds + red berry
                val cream = pt(0.50f, 0.62f)
                drawCircle(Color.White, radius = rx * 0.17f, center = cream)
                val kiwi = pt(0.44f, 0.50f)
                rotate(degrees = midAngle + 90f, pivot = kiwi) {
                    drawOval(Color(0xFF15803D), topLeft = Offset(kiwi.x - rx * 0.19f, kiwi.y - rx * 0.12f), size = Size(rx * 0.38f, rx * 0.24f))
                    drawOval(Color(0xFF4ADE80), topLeft = Offset(kiwi.x - rx * 0.16f, kiwi.y - rx * 0.095f), size = Size(rx * 0.32f, rx * 0.19f))
                    drawOval(Color(0xFFDCFCE7), topLeft = Offset(kiwi.x - rx * 0.07f, kiwi.y - rx * 0.04f), size = Size(rx * 0.14f, rx * 0.08f))
                    for (s in 0..3) {
                        val sa = s * 90f * DEG_TO_RAD
                        drawCircle(Color(0xFF0F172A), radius = rx * 0.018f, center = kiwi + Offset(cos(sa) * rx * 0.095f, sin(sa) * rx * 0.06f))
                    }
                }
                val berry = pt(0.66f, 0.66f)
                drawCircle(Color(0xFFDC2626), radius = rx * 0.085f, center = berry)
                return true
            }

            SignatureLook.MEDOVIK_HONEY_STRIPES -> {
                // Toasted honey biscuit crumb pearls + central sour-cream rosette + golden honey drip
                for (i in 0..4) {
                    val d = pt(0.24f + i * 0.13f, if (i % 2 == 0) 0.40f else 0.76f)
                    drawCircle(Color(0xFF92400E), radius = rx * 0.044f, center = d)
                }
                val ros = pt(0.50f, 0.54f)
                drawCircle(Color(0xFFFFFBEB), radius = rx * 0.155f, center = ros)
                drawCircle(Color(0xFFF59E0B), radius = rx * 0.082f, center = ros)
                drawCircle(Color(0xFFFEF08A), radius = rx * 0.036f, center = ros - Offset(rx * 0.02f, rx * 0.02f))
                return true
            }

            SignatureLook.SEVILLIAN_ORANGE_ALMOND -> {
                // Translucent candied Seville orange wheel + toasted white almond petals
                val wheel = pt(0.50f, 0.54f)
                drawCircle(Color(0xFFC2410C), radius = rx * 0.165f, center = wheel)
                drawCircle(Color(0xFFFB923C), radius = rx * 0.135f, center = wheel)
                drawCircle(Color(0xFFFFF7ED), radius = rx * 0.035f, center = wheel)
                for (s in 0..5) {
                    val sa = s * 60f * DEG_TO_RAD
                    drawLine(Color(0xFFFFF7ED), wheel, wheel + Offset(cos(sa) * rx * 0.12f, sin(sa) * rx * 0.12f), strokeWidth = 1.3f)
                }
                for (i in 0..2) {
                    val a = pt(0.28f + i * 0.22f, 0.76f)
                    rotate(degrees = midAngle + (i - 1) * 35f, pivot = a) {
                        drawOval(Color(0xFFFFFAF0), topLeft = Offset(a.x - rx * 0.075f, a.y - rx * 0.035f), size = Size(rx * 0.15f, rx * 0.07f))
                    }
                }
                return true
            }

            else -> {
                val handledEuAs = with(GlobalCakeSignatureRenderer50TopEuAs) {
                    drawGlobalCake50TopEuAs(center, rx, ry, topCy, startAngle, sweepAngle, flavor)
                }
                if (handledEuAs) return true
                return with(GlobalCakeSignatureRenderer50TopAmMena) {
                    drawGlobalCake50TopAmMena(center, rx, ry, topCy, startAngle, sweepAngle, flavor)
                }
            }
        }
    }

    private fun DrawScope.drawStripe(
        cx: Float,
        topCy: Float,
        edgeX: Float,
        edgeY: Float,
        wallHeight: Float,
        topF: Float,
        botF: Float,
        color: Color,
        fillPath: Path
    ) {
        fillPath.reset()
        fillPath.moveTo(cx, topCy + wallHeight * topF)
        fillPath.lineTo(edgeX, edgeY + wallHeight * topF)
        fillPath.lineTo(edgeX, edgeY + wallHeight * botF)
        fillPath.lineTo(cx, topCy + wallHeight * botF)
        fillPath.close()
        drawPath(fillPath, color = color)
    }
}
