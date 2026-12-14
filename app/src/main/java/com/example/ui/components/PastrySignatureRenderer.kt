package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import com.example.game.CakeFlavor
import com.example.game.SignatureLook
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal object PastrySignatureRenderer {
    private const val DEG_TO_RAD = (PI / 180.0).toFloat()

    fun DrawScope.drawSignatureCakeCutBand(
        cx: Float,
        topCy: Float,
        edgeX: Float,
        edgeY: Float,
        wallHeight: Float,
        flavor: CakeFlavor,
        fillPath: Path
    ) {
        when (flavor.signatureLook) {
            SignatureLook.CHOCOTORTA_LAYERS -> {
                for (layer in 0..2) {
                    val topF = 0.18f + layer * 0.26f
                    val botF = topF + 0.12f
                    drawCutStripe(cx, topCy, edgeX, edgeY, wallHeight, topF, botF, flavor.fillingColor, fillPath)
                }
            }
            SignatureLook.RASPBERRY_OPERA_LAYERS -> {
                // Almond joconde + raspberry jam + dark ganache layers
                drawCutStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.20f, 0.34f, flavor.fillingColor, fillPath)
                drawCutStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.48f, 0.62f, Color(0xFF2B140D), fillPath)
                drawCutStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.74f, 0.86f, flavor.fillingColor, fillPath)
            }
            SignatureLook.CLASSIC_TIRAMISU_PILLOW -> {
                // Two espresso-soaked ladyfinger bands
                drawCutStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.28f, 0.42f, Color(0xFF4A2B18), fillPath)
                drawCutStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.62f, 0.76f, Color(0xFF6F4E37), fillPath)
            }
            SignatureLook.RED_VELVET_ROYAL_CRUMB,
            SignatureLook.ETHIOPIAN_HONEYCOMB_DRIZZLE -> {
                drawCutStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.26f, 0.38f, flavor.fillingColor, fillPath)
                drawCutStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.58f, 0.70f, flavor.fillingColor, fillPath)
            }
            SignatureLook.MATCHA_SWISS_ROLL -> {
                // Swiss roll cream core band + inner rolled spiral ring on cut face
                drawCutStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.30f, 0.70f, Color.White, fillPath)
                val midX = (cx + edgeX) * 0.52f
                val midY = (topCy + edgeY) * 0.52f + wallHeight * 0.50f
                drawCircle(color = flavor.sideColor, radius = wallHeight * 0.24f, center = Offset(midX, midY), style = Stroke(width = (wallHeight * 0.08f).coerceAtLeast(1.4f)))
                drawCircle(color = Color.White, radius = wallHeight * 0.11f, center = Offset(midX, midY))
            }
            SignatureLook.BLUEBERRY_COMPOTE_SWIRL -> {
                // Graham cracker crust base + blueberry jam swirl
                drawCutStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.36f, 0.50f, flavor.fillingColor, fillPath)
                drawCutStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.82f, 1.00f, Color(0xFFA6733E), fillPath)
            }
            SignatureLook.BANOFFEE_LAYER_CAKE -> {
                drawCutStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.28f, 0.42f, Color(0xFFFFF3B0), fillPath)
                drawCutStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.58f, 0.72f, flavor.fillingColor, fillPath)
            }
            SignatureLook.GUAVA_QUESO_CUBES -> {
                drawCutStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.50f, 0.88f, flavor.fillingColor, fillPath)
            }
            SignatureLook.YUZU_CASTELLA_HONEYCOMB -> {
                // Signature dark-caramelized castella crust bottom & yuzu curd middle
                drawCutStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.44f, 0.56f, flavor.fillingColor, fillPath)
                drawCutStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.86f, 1.00f, Color(0xFF9A5218), fillPath)
            }
            else -> {
                val handled = with(GlobalCakeSignatureRenderer) {
                    drawGlobalCakeCutBand(cx, topCy, edgeX, edgeY, wallHeight, flavor, fillPath)
                }
                if (!handled) {
                    drawCutStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.42f, 0.64f, flavor.fillingColor, fillPath)
                }
            }
        }
    }

    private fun DrawScope.drawCutStripe(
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

    fun DrawScope.drawSignatureCakeOuterWall(
        center: Offset,
        cakeRx: Float,
        cakeRy: Float,
        topCy: Float,
        wallHeight: Float,
        startAngle: Float,
        sweepAngle: Float,
        flavor: CakeFlavor,
        fillPath: Path
    ) {
        when (flavor.signatureLook) {
            SignatureLook.CHOCOTORTA_LAYERS -> {
                for (stripe in 1..4) {
                    val frac = stripe * 0.19f
                    val stripeColor = if (stripe % 2 == 1) flavor.fillingColor else lerp(flavor.sideColor, Color.Black, 0.2f)
                    drawArc(
                        color = stripeColor,
                        startAngle = startAngle + 1.5f,
                        sweepAngle = sweepAngle - 3f,
                        useCenter = false,
                        topLeft = Offset(center.x - cakeRx, topCy + wallHeight * frac - cakeRy),
                        size = Size(cakeRx * 2f, cakeRy * 2f),
                        style = Stroke(width = (wallHeight * 0.11f).coerceAtLeast(1.8f))
                    )
                }
            }
            SignatureLook.RASPBERRY_OPERA_LAYERS -> {
                val colors = arrayOf(Color(0xFFF3D4A0), Color(0xFF2B140D), flavor.fillingColor, Color(0xFFF3D4A0))
                for (i in colors.indices) {
                    val frac = 0.20f + i * 0.19f
                    drawArc(
                        color = colors[i],
                        startAngle = startAngle + 1.5f,
                        sweepAngle = sweepAngle - 3f,
                        useCenter = false,
                        topLeft = Offset(center.x - cakeRx, topCy + wallHeight * frac - cakeRy),
                        size = Size(cakeRx * 2f, cakeRy * 2f),
                        style = Stroke(width = (wallHeight * 0.12f).coerceAtLeast(1.8f))
                    )
                }
            }
            SignatureLook.CLASSIC_TIRAMISU_PILLOW -> {
                drawArc(
                    color = Color(0xFF4A2B18),
                    startAngle = startAngle + 1.5f,
                    sweepAngle = sweepAngle - 3f,
                    useCenter = false,
                    topLeft = Offset(center.x - cakeRx, topCy + wallHeight * 0.35f - cakeRy),
                    size = Size(cakeRx * 2f, cakeRy * 2f),
                    style = Stroke(width = (wallHeight * 0.13f).coerceAtLeast(1.8f))
                )
                drawArc(
                    color = Color(0xFFFFF8ED),
                    startAngle = startAngle + 1.5f,
                    sweepAngle = sweepAngle - 3f,
                    useCenter = false,
                    topLeft = Offset(center.x - cakeRx, topCy + wallHeight * 0.62f - cakeRy),
                    size = Size(cakeRx * 2f, cakeRy * 2f),
                    style = Stroke(width = (wallHeight * 0.13f).coerceAtLeast(1.8f))
                )
            }
            else -> {
                val handled = with(GlobalCakeSignatureRenderer) {
                    drawGlobalCakeOuterWall(center, cakeRx, cakeRy, topCy, wallHeight, startAngle, sweepAngle, flavor, fillPath)
                }
                if (!handled) {
                    drawPath(fillPath, color = flavor.fillingColor)
                }
            }
        }

        when (flavor.signatureLook) {
            SignatureLook.BRIGADEIRO_TRUFFLES -> {
                for (i in 0..5) {
                    val f = (i + 0.5f) / 6f
                    val ang = (startAngle + sweepAngle * f) * DEG_TO_RAD
                    val sx = center.x + cakeRx * 0.99f * cos(ang)
                    val sy = topCy + cakeRy * 0.99f * sin(ang) + wallHeight * (0.35f + (i % 3) * 0.18f)
                    drawCircle(
                        color = if (i % 2 == 0) Color(0xFF2B1206) else Color(0xFFFFD166),
                        radius = (cakeRx * 0.036f).coerceAtLeast(1.3f),
                        center = Offset(sx, sy)
                    )
                }
            }
            SignatureLook.MANGO_STICKY_RICE_FAN -> {
                for (i in 0..5) {
                    val f = (i + 0.5f) / 6f
                    val ang = (startAngle + sweepAngle * f) * DEG_TO_RAD
                    val sx = center.x + cakeRx * 0.985f * cos(ang)
                    val sy = topCy + cakeRy * 0.985f * sin(ang) + wallHeight * 0.78f
                    drawCircle(color = Color(0xFFFEF3C7), radius = (cakeRx * 0.038f).coerceAtLeast(1.3f), center = Offset(sx, sy))
                }
            }
            SignatureLook.BLUEBERRY_COMPOTE_SWIRL -> {
                // Crunchy toasted graham-cracker crust base band
                drawArc(
                    color = Color(0xFFA6733E),
                    startAngle = startAngle + 1f,
                    sweepAngle = sweepAngle - 2f,
                    useCenter = false,
                    topLeft = Offset(center.x - cakeRx, topCy + wallHeight * 0.86f - cakeRy),
                    size = Size(cakeRx * 2f, cakeRy * 2f),
                    style = Stroke(width = (wallHeight * 0.18f).coerceAtLeast(2.2f))
                )
            }
            SignatureLook.FUNFETTI_PARTY_SPRINKLES -> {
                val confettiColors = arrayOf(Color(0xFFFF595E), Color(0xFF1982C4), Color(0xFFFFCA3A), Color(0xFF8AC926))
                for (i in 0..6) {
                    val f = (i + 0.5f) / 7f
                    val ang = (startAngle + sweepAngle * f) * DEG_TO_RAD
                    val sx = center.x + cakeRx * 0.99f * cos(ang)
                    val sy = topCy + cakeRy * 0.99f * sin(ang) + wallHeight * (0.30f + (i % 3) * 0.24f)
                    drawCircle(color = confettiColors[i % confettiColors.size], radius = (cakeRx * 0.038f).coerceAtLeast(1.4f), center = Offset(sx, sy))
                }
            }
            SignatureLook.GOGUMA_CRUMB_MOUND -> {
                // Fluffy golden yellow sweet-potato crumbs clinging to the cake wall
                for (i in 0..5) {
                    val f = (i + 0.5f) / 6f
                    val ang = (startAngle + sweepAngle * f) * DEG_TO_RAD
                    val sx = center.x + cakeRx * 0.99f * cos(ang)
                    val sy = topCy + cakeRy * 0.99f * sin(ang) + wallHeight * (0.38f + (i % 2) * 0.30f)
                    drawCircle(color = Color(0xFFFEF08A), radius = (cakeRx * 0.048f).coerceAtLeast(1.6f), center = Offset(sx, sy))
                }
            }
            SignatureLook.TRES_LECHES_CINNAMON_WAVE -> {
                // Creamy sweet milk puddle rim along the bottom edge
                drawArc(
                    color = Color(0xFFFFFBF2).copy(alpha = 0.88f),
                    startAngle = startAngle + 1f,
                    sweepAngle = sweepAngle - 2f,
                    useCenter = false,
                    topLeft = Offset(center.x - cakeRx * 1.01f, topCy + wallHeight * 0.90f - cakeRy * 1.01f),
                    size = Size(cakeRx * 2.02f, cakeRy * 2.02f),
                    style = Stroke(width = (wallHeight * 0.16f).coerceAtLeast(2.0f), cap = StrokeCap.Round)
                )
            }
            SignatureLook.YUZU_CASTELLA_HONEYCOMB -> {
                drawArc(
                    color = Color(0xFF9A5218),
                    startAngle = startAngle + 1f,
                    sweepAngle = sweepAngle - 2f,
                    useCenter = false,
                    topLeft = Offset(center.x - cakeRx, topCy + wallHeight * 0.88f - cakeRy),
                    size = Size(cakeRx * 2f, cakeRy * 2f),
                    style = Stroke(width = (wallHeight * 0.16f).coerceAtLeast(2.0f))
                )
            }
            else -> Unit
        }
    }

    fun DrawScope.drawCakeSignatureTop(
        center: Offset,
        rx: Float,
        ry: Float,
        topCy: Float,
        startAngle: Float,
        sweepAngle: Float,
        flavor: CakeFlavor
    ) {
        val midAngle = startAngle + sweepAngle * 0.5f

        fun pt(angFrac: Float, radFrac: Float): Offset {
            val r = (startAngle + sweepAngle * angFrac) * DEG_TO_RAD
            return Offset(center.x + rx * radFrac * cos(r), topCy + ry * radFrac * sin(r))
        }

        when (flavor.signatureLook) {
            SignatureLook.STRAWBERRY_SHORTCAKE_CROWN -> {
                // Piped Chantilly rosette + realistic pointed halved strawberry with 3-leaf green calyx
                val cream = pt(0.50f, 0.72f)
                drawCircle(Color(0xFFE7DFD5), radius = rx * 0.15f, center = cream + Offset(0f, rx * 0.02f))
                drawCircle(Color(0xFFFFF8F9), radius = rx * 0.145f, center = cream)
                val berry = pt(0.50f, 0.50f)
                rotate(degrees = midAngle + 90f, pivot = berry) {
                    drawOval(Color(0xFFB91C1C), topLeft = Offset(berry.x - rx * 0.15f, berry.y - rx * 0.11f), size = Size(rx * 0.30f, rx * 0.22f))
                    drawOval(Color(0xFFEF4444), topLeft = Offset(berry.x - rx * 0.12f, berry.y - rx * 0.08f), size = Size(rx * 0.24f, rx * 0.16f))
                    drawCircle(Color(0xFFFDE047), radius = rx * 0.018f, center = berry + Offset(rx * 0.04f, -rx * 0.02f))
                    drawCircle(Color(0xFFFDE047), radius = rx * 0.018f, center = berry + Offset(-rx * 0.04f, rx * 0.02f))
                    drawOval(Color(0xFF15803D), topLeft = Offset(berry.x - rx * 0.17f, berry.y - rx * 0.05f), size = Size(rx * 0.09f, rx * 0.10f))
                }
            }

            SignatureLook.BELGIAN_GANACHE_CIGARILLOS -> {
                // Glossy concentric mirror-ganache arcs + rolled Belgian chocolate cigarillo curl + gold cocoa nibs
                for (rFrac in floatArrayOf(0.42f, 0.74f)) {
                    drawArc(
                        color = Color(0xFF8C533D).copy(alpha = 0.78f),
                        startAngle = startAngle + 6f,
                        sweepAngle = sweepAngle - 12f,
                        useCenter = false,
                        topLeft = Offset(center.x - rx * rFrac, topCy - ry * rFrac),
                        size = Size(rx * 2f * rFrac, ry * 2f * rFrac),
                        style = Stroke(width = (rx * 0.058f).coerceAtLeast(1.4f), cap = StrokeCap.Round)
                    )
                }
                val c = pt(0.50f, 0.56f)
                rotate(degrees = midAngle + 35f, pivot = c) {
                    drawOval(Color(0xFF1C0C07), topLeft = Offset(c.x - rx * 0.22f, c.y - rx * 0.068f), size = Size(rx * 0.44f, rx * 0.136f))
                    drawOval(Color(0xFF5A3022), topLeft = Offset(c.x - rx * 0.18f, c.y - rx * 0.038f), size = Size(rx * 0.36f, rx * 0.076f))
                }
                val gold = pt(0.32f, 0.72f)
                drawCircle(Color(0xFFFACC15), radius = rx * 0.036f, center = gold)
            }

            SignatureLook.LEMON_MERINGUE_FLAME -> {
                // Sculpted flame-torched meringue peaks + translucent Meyer lemon half-wheel
                val peaks = floatArrayOf(0.32f, 0.68f)
                for (p in peaks) {
                    val c = pt(p, 0.64f)
                    drawCircle(Color(0xFFFFFAEB), radius = rx * 0.145f, center = c)
                    drawCircle(Color(0xFFD97706).copy(alpha = 0.75f), radius = rx * 0.06f, center = c - Offset(rx * 0.03f, rx * 0.03f))
                }
                val lim = pt(0.50f, 0.44f)
                rotate(degrees = midAngle + 90f, pivot = lim) {
                    drawArc(Color.White, 180f, 180f, true, Offset(lim.x - rx * 0.17f, lim.y - rx * 0.10f), Size(rx * 0.34f, rx * 0.28f))
                    drawArc(Color(0xFFFACC15), 180f, 180f, true, Offset(lim.x - rx * 0.135f, lim.y - rx * 0.07f), Size(rx * 0.27f, rx * 0.22f))
                }
            }

            SignatureLook.MATCHA_SWISS_ROLL -> {
                // Matcha dusting lines + snowy Hokkaido cream quenelle + 3 sweet dark adzuki red beans
                drawArc(
                    color = Color(0xFF166534).copy(alpha = 0.75f),
                    startAngle = startAngle + 7f,
                    sweepAngle = sweepAngle - 14f,
                    useCenter = false,
                    topLeft = Offset(center.x - rx * 0.72f, topCy - ry * 0.72f),
                    size = Size(rx * 1.44f, ry * 1.44f),
                    style = Stroke(width = (rx * 0.06f).coerceAtLeast(1.5f), cap = StrokeCap.Round)
                )
                val q = pt(0.50f, 0.56f)
                rotate(degrees = midAngle + 90f, pivot = q) {
                    drawOval(Color(0xFFF0FDF4), topLeft = Offset(q.x - rx * 0.18f, q.y - rx * 0.105f), size = Size(rx * 0.36f, rx * 0.21f))
                }
                for (i in 0..2) {
                    val b = pt(0.36f + i * 0.14f, 0.72f)
                    drawCircle(Color(0xFF7F1D1D), radius = rx * 0.052f, center = b)
                    drawCircle(Color.White.copy(alpha = 0.5f), radius = rx * 0.016f, center = b - Offset(rx * 0.015f, rx * 0.015f))
                }
            }

            SignatureLook.BLUEBERRY_COMPOTE_SWIRL -> {
                // Glossy violet compote puddle + 4 plump 3D wild blueberries with crowns
                drawArc(
                    color = Color(0xFF4338CA).copy(alpha = 0.65f),
                    startAngle = startAngle + 5f,
                    sweepAngle = sweepAngle - 10f,
                    useCenter = true,
                    topLeft = Offset(center.x - rx * 0.80f, topCy - ry * 0.80f),
                    size = Size(rx * 1.60f, ry * 1.60f)
                )
                val bAng = floatArrayOf(0.34f, 0.66f, 0.50f, 0.44f)
                val bRad = floatArrayOf(0.64f, 0.64f, 0.44f, 0.78f)
                for (i in bAng.indices) {
                    val c = pt(bAng[i], bRad[i])
                    drawCircle(Color(0xFF1E1B4B), radius = rx * 0.088f, center = c)
                    drawCircle(Color(0xFF4F46E5), radius = rx * 0.062f, center = c - Offset(rx * 0.01f, rx * 0.01f))
                    drawCircle(Color(0xFFC7D2FE), radius = rx * 0.022f, center = c - Offset(rx * 0.025f, rx * 0.025f))
                }
            }

            SignatureLook.RED_VELVET_ROYAL_CRUMB -> {
                // Piped cream cheese rosettes heavily showered with rich crimson velvet crumbs
                for (i in 0..1) {
                    val r = pt(0.34f + i * 0.32f, 0.66f)
                    drawCircle(Color(0xFFE7DFD5), radius = rx * 0.145f, center = r + Offset(0f, rx * 0.02f))
                    drawCircle(Color(0xFFFFFBF7), radius = rx * 0.138f, center = r)
                }
                val centerR = pt(0.50f, 0.42f)
                drawCircle(Color(0xFFFFFBF7), radius = rx * 0.135f, center = centerR)
                for (i in 0..6) {
                    val k = pt(0.22f + i * 0.095f, 0.36f + (i % 3) * 0.18f)
                    drawCircle(Color(0xFF9F1B2B), radius = rx * 0.044f, center = k)
                }
            }

            SignatureLook.ALPHONSO_MANGO_RIBBON -> {
                // Two-tone mango/cream swirl + fanned mango crescent curl + white coconut flakes
                drawArc(
                    color = flavor.frostingColor.copy(alpha = 0.86f),
                    startAngle = startAngle + sweepAngle * 0.48f,
                    sweepAngle = sweepAngle * 0.44f,
                    useCenter = true,
                    topLeft = Offset(center.x - rx * 0.84f, topCy - ry * 0.84f),
                    size = Size(rx * 1.68f, ry * 1.68f)
                )
                val m = pt(0.45f, 0.56f)
                rotate(degrees = midAngle + 70f, pivot = m) {
                    drawOval(Color(0xFFEA580C), topLeft = Offset(m.x - rx * 0.21f, m.y - rx * 0.09f), size = Size(rx * 0.42f, rx * 0.18f))
                    drawOval(Color(0xFFFFB703), topLeft = Offset(m.x - rx * 0.18f, m.y - rx * 0.068f), size = Size(rx * 0.36f, rx * 0.136f))
                }
                for (i in 0..3) {
                    val f = pt(0.28f + i * 0.15f, 0.76f)
                    drawOval(Color.White, topLeft = Offset(f.x - rx * 0.04f, f.y - rx * 0.02f), size = Size(rx * 0.08f, rx * 0.04f))
                }
            }

            SignatureLook.CLASSIC_TIRAMISU_PILLOW -> {
                // Row of piped round mascarpone kisses dusted on half with rich dark cocoa powder + coffee bean
                val kisses = floatArrayOf(0.32f, 0.68f, 0.50f)
                val kRad = floatArrayOf(0.66f, 0.66f, 0.42f)
                for (i in kisses.indices) {
                    val k = pt(kisses[i], kRad[i])
                    drawCircle(Color(0xFFE7DFD5), radius = rx * 0.14f, center = k + Offset(0f, rx * 0.02f))
                    drawCircle(Color(0xFFFFF8ED), radius = rx * 0.13f, center = k)
                    if (i != 1) {
                        drawCircle(Color(0xFF4A2B18).copy(alpha = 0.82f), radius = rx * 0.085f, center = k)
                    }
                }
                val bean = pt(0.68f, 0.66f)
                rotate(degrees = midAngle + 45f, pivot = bean) {
                    drawOval(Color(0xFF2B140D), topLeft = Offset(bean.x - rx * 0.065f, bean.y - rx * 0.042f), size = Size(rx * 0.13f, rx * 0.084f))
                }
            }

            SignatureLook.LAVENDER_BLACKBERRY_SPRIG -> {
                // Glossy dark blackberry cluster + twin violet lavender sprigs + golden honey drizzle
                drawArc(
                    color = Color(0xFFF59E0B).copy(alpha = 0.72f),
                    startAngle = startAngle + 8f,
                    sweepAngle = sweepAngle - 16f,
                    useCenter = false,
                    topLeft = Offset(center.x - rx * 0.68f, topCy - ry * 0.68f),
                    size = Size(rx * 1.36f, ry * 1.36f),
                    style = Stroke(width = (rx * 0.05f).coerceAtLeast(1.3f), cap = StrokeCap.Round)
                )
                val b = pt(0.46f, 0.58f)
                for (i in 0..3) {
                    val ba = i * 90f * DEG_TO_RAD
                    drawCircle(Color(0xFF2E1065), radius = rx * 0.065f, center = b + Offset(cos(ba) * rx * 0.055f, sin(ba) * rx * 0.055f))
                }
                drawCircle(Color(0xFF4C1D95), radius = rx * 0.068f, center = b)
                for (i in 0..3) {
                    val l = pt(0.66f, 0.42f + i * 0.11f)
                    drawCircle(Color(0xFFA855F7), radius = rx * 0.042f, center = l)
                }
            }

            SignatureLook.PERSIAN_PISTACHIO_ROSEBUD -> {
                // Sculpted pink rosewater buttercream petals + emerald crushed pistachios + dried rosebud
                val r = pt(0.50f, 0.56f)
                for (p in 0..4) {
                    val pa = p * 72f * DEG_TO_RAD
                    drawCircle(Color(0xFFF472B6), radius = rx * 0.095f, center = r + Offset(cos(pa) * rx * 0.095f, sin(pa) * rx * 0.095f))
                }
                drawCircle(Color(0xFFFFDCE5), radius = rx * 0.105f, center = r)
                drawCircle(Color(0xFFDB2777), radius = rx * 0.052f, center = r)
                for (i in 0..5) {
                    val p = pt(0.24f + i * 0.105f, if (i % 2 == 0) 0.40f else 0.78f)
                    drawCircle(Color(0xFF15803D), radius = rx * 0.042f, center = p)
                }
            }

            SignatureLook.SALTED_CARAMEL_SHARD -> {
                // Glossy amber toffee swirl + angled translucent caramel brittle shard + white sea salt crystals
                val c = pt(0.50f, 0.60f)
                drawCircle(Color(0xFF8A4B08), radius = rx * 0.135f, center = c)
                drawCircle(Color(0xFFFFF1D6), radius = rx * 0.075f, center = c)
                val sh = pt(0.48f, 0.44f)
                rotate(degrees = midAngle + 28f, pivot = sh) {
                    drawOval(Color(0xFFB45309), topLeft = Offset(sh.x - rx * 0.20f, sh.y - rx * 0.08f), size = Size(rx * 0.40f, rx * 0.16f))
                    drawOval(Color(0xFFF59E0B).copy(alpha = 0.85f), topLeft = Offset(sh.x - rx * 0.16f, sh.y - rx * 0.05f), size = Size(rx * 0.32f, rx * 0.10f))
                }
                for (i in 0..3) {
                    val s = pt(0.28f + i * 0.14f, 0.76f)
                    drawRect(Color.White, topLeft = s, size = Size(rx * 0.045f, rx * 0.045f))
                }
            }

            SignatureLook.PEACH_MELBA_FAN -> {
                // 3 fanned blushing peach crescents + vivid crimson Melba coulis swirl + plump raspberry
                drawArc(
                    color = Color(0xFFE11D48).copy(alpha = 0.88f),
                    startAngle = startAngle + 6f,
                    sweepAngle = sweepAngle - 12f,
                    useCenter = false,
                    topLeft = Offset(center.x - rx * 0.74f, topCy - ry * 0.74f),
                    size = Size(rx * 1.48f, ry * 1.48f),
                    style = Stroke(width = (rx * 0.06f).coerceAtLeast(1.4f), cap = StrokeCap.Round)
                )
                for (i in 0..2) {
                    val p = pt(0.32f + i * 0.18f, 0.56f)
                    rotate(degrees = startAngle + sweepAngle * (0.32f + i * 0.18f) + 80f, pivot = p) {
                        drawOval(Color(0xFFEA580C), topLeft = Offset(p.x - rx * 0.16f, p.y - rx * 0.065f), size = Size(rx * 0.32f, rx * 0.13f))
                        drawOval(Color(0xFFFDBA74), topLeft = Offset(p.x - rx * 0.13f, p.y - rx * 0.045f), size = Size(rx * 0.26f, rx * 0.09f))
                    }
                }
                val r = pt(0.50f, 0.74f)
                drawCircle(Color(0xFFBE123C), radius = rx * 0.082f, center = r)
            }

            SignatureLook.PEPPERMINT_CRISP_SHARDS -> {
                // Angular dark chocolate bark shards + green-white peppermint crackle + twin mint leaves
                val sh = pt(0.46f, 0.54f)
                for (i in 0..2) {
                    val s = pt(0.34f + i * 0.16f, if (i == 1) 0.44f else 0.60f)
                    rotate(degrees = midAngle + (i - 1) * 34f, pivot = s) {
                        drawRect(Color(0xFF1C0C07), topLeft = Offset(s.x - rx * 0.12f, s.y - rx * 0.05f), size = Size(rx * 0.24f, rx * 0.10f))
                    }
                }
                val leaf = pt(0.62f, 0.74f)
                rotate(degrees = midAngle - 20f, pivot = leaf) {
                    drawOval(Color(0xFF0F766E), topLeft = Offset(leaf.x - rx * 0.14f, leaf.y - rx * 0.06f), size = Size(rx * 0.28f, rx * 0.12f))
                }
                drawCircle(Color(0xFF5EEAD4), radius = rx * 0.04f, center = sh + Offset(0f, rx * 0.12f))
            }

            SignatureLook.FUNFETTI_PARTY_SPRINKLES -> {
                // Tall pastel rainbow buttercream rosette + bright jimmies & golden sugar star
                val r = pt(0.50f, 0.56f)
                drawCircle(Color(0xFFFF8EC6), radius = rx * 0.16f, center = r)
                drawCircle(Color(0xFF7AD7F0), radius = rx * 0.105f, center = r)
                drawCircle(Color(0xFFFFD166), radius = rx * 0.052f, center = r)
                val cols = arrayOf(Color(0xFFFF595E), Color(0xFF1982C4), Color(0xFFFFCA3A), Color(0xFF8AC926), Color(0xFFA855F7))
                for (i in cols.indices) {
                    val k = pt(0.24f + i * 0.13f, if (i % 2 == 0) 0.40f else 0.76f)
                    rotate(degrees = i * 40f, pivot = k) {
                        drawRect(cols[i], topLeft = Offset(k.x - rx * 0.05f, k.y - rx * 0.018f), size = Size(rx * 0.10f, rx * 0.036f))
                    }
                }
            }

            SignatureLook.RASPBERRY_OPERA_LAYERS -> {
                // Glossy mirror-glaze chocolate + fresh ruby raspberry + gold leaf fleck
                drawArc(
                    color = Color(0xFFFB7185).copy(alpha = 0.85f),
                    startAngle = startAngle + 7f,
                    sweepAngle = sweepAngle - 14f,
                    useCenter = false,
                    topLeft = Offset(center.x - rx * 0.74f, topCy - ry * 0.74f),
                    size = Size(rx * 1.48f, ry * 1.48f),
                    style = Stroke(width = (rx * 0.045f).coerceAtLeast(1.2f), cap = StrokeCap.Round)
                )
                val b = pt(0.50f, 0.54f)
                drawCircle(Color(0xFF9F1239), radius = rx * 0.115f, center = b)
                drawCircle(Color(0xFFF43F5E), radius = rx * 0.082f, center = b - Offset(rx * 0.01f, rx * 0.01f))
                val gold = pt(0.64f, 0.70f)
                drawRect(Color(0xFFFACC15), topLeft = gold, size = Size(rx * 0.075f, rx * 0.055f))
            }

            SignatureLook.BANOFFEE_LAYER_CAKE -> {
                drawArc(
                    color = flavor.frostingColor.copy(alpha = 0.90f),
                    startAngle = startAngle + sweepAngle * 0.46f,
                    sweepAngle = sweepAngle * 0.48f,
                    useCenter = true,
                    topLeft = Offset(center.x - rx * 0.86f, topCy - ry * 0.86f),
                    size = Size(rx * 1.72f, ry * 1.72f)
                )
                val bAngles = floatArrayOf(0.32f, 0.52f, 0.70f)
                val bRadii = floatArrayOf(0.64f, 0.54f, 0.66f)
                for (i in bAngles.indices) {
                    val b = pt(bAngles[i], bRadii[i])
                    drawCircle(Color(0xFF78350F), radius = rx * 0.125f, center = b)
                    drawCircle(Color(0xFFFEF08A), radius = rx * 0.098f, center = b)
                    drawCircle(Color(0xFFF59E0B), radius = rx * 0.034f, center = b)
                }
                val curl = pt(0.44f, 0.76f)
                drawCircle(Color(0xFF3E1C0B), radius = rx * 0.065f, center = curl, style = Stroke(width = (rx * 0.04f).coerceAtLeast(1.3f)))
            }

            SignatureLook.COCONUT_PASSION_SHELL -> {
                // Translucent passionfruit curd pool with crunchy black seeds + curled golden toasted coconut ribbons
                drawArc(
                    color = Color(0xFFFACC15).copy(alpha = 0.92f),
                    startAngle = startAngle + 5f,
                    sweepAngle = sweepAngle - 10f,
                    useCenter = true,
                    topLeft = Offset(center.x - rx * 0.76f, topCy - ry * 0.76f),
                    size = Size(rx * 1.52f, ry * 1.52f)
                )
                for (i in 0..4) {
                    val s = pt(0.28f + i * 0.11f, if (i % 2 == 0) 0.44f else 0.64f)
                    drawCircle(Color(0xFF1F0D04), radius = rx * 0.032f, center = s)
                }
                for (i in 0..1) {
                    val c = pt(0.35f + i * 0.30f, 0.74f)
                    rotate(degrees = midAngle + (i * 40f), pivot = c) {
                        drawOval(Color(0xFFD97706), topLeft = Offset(c.x - rx * 0.13f, c.y - rx * 0.045f), size = Size(rx * 0.26f, rx * 0.09f))
                        drawOval(Color.White, topLeft = Offset(c.x - rx * 0.10f, c.y - rx * 0.03f), size = Size(rx * 0.20f, rx * 0.06f))
                    }
                }
            }

            SignatureLook.PANDAN_KAYA_KNOT -> {
                // Glossy pale green-gold kaya swirl + folded dark-green pandan knot + coconut flakes
                drawArc(
                    color = Color(0xFFD9F99D).copy(alpha = 0.85f),
                    startAngle = startAngle + 6f,
                    sweepAngle = sweepAngle - 12f,
                    useCenter = false,
                    topLeft = Offset(center.x - rx * 0.66f, topCy - ry * 0.66f),
                    size = Size(rx * 1.32f, ry * 1.32f),
                    style = Stroke(width = (rx * 0.075f).coerceAtLeast(1.6f), cap = StrokeCap.Round)
                )
                val k = pt(0.50f, 0.56f)
                rotate(degrees = midAngle + 25f, pivot = k) {
                    drawOval(Color(0xFF065F46), topLeft = Offset(k.x - rx * 0.17f, k.y - rx * 0.08f), size = Size(rx * 0.34f, rx * 0.16f))
                    drawOval(Color(0xFF34D399), topLeft = Offset(k.x - rx * 0.11f, k.y - rx * 0.045f), size = Size(rx * 0.22f, rx * 0.09f))
                }
                for (i in 0..3) {
                    val c = pt(0.28f + i * 0.15f, 0.76f)
                    drawCircle(Color.White, radius = rx * 0.036f, center = c)
                }
            }

            SignatureLook.UBE_MACAPUNO_STRANDS -> {
                // Royal purple piped ube halaya rosettes + translucent snowy macapuno coconut strands
                for (i in 0..1) {
                    val u = pt(0.34f + i * 0.32f, 0.64f)
                    drawCircle(Color(0xFF581C87), radius = rx * 0.135f, center = u)
                    drawCircle(Color(0xFFA855F7), radius = rx * 0.095f, center = u)
                }
                for (i in 0..3) {
                    val s = pt(0.28f + i * 0.15f, if (i % 2 == 0) 0.42f else 0.76f)
                    rotate(degrees = midAngle + i * 28f, pivot = s) {
                        drawOval(Color.White, topLeft = Offset(s.x - rx * 0.11f, s.y - rx * 0.028f), size = Size(rx * 0.22f, rx * 0.056f))
                    }
                }
            }

            SignatureLook.YUZU_CASTELLA_HONEYCOMB -> {
                // Scored castella honey glaze + candied yuzu citrus zest strips
                drawArc(
                    color = Color(0xFFFACC15).copy(alpha = 0.85f),
                    startAngle = startAngle + 6f,
                    sweepAngle = sweepAngle - 12f,
                    useCenter = false,
                    topLeft = Offset(center.x - rx * 0.68f, topCy - ry * 0.68f),
                    size = Size(rx * 1.36f, ry * 1.36f),
                    style = Stroke(width = (rx * 0.06f).coerceAtLeast(1.4f), cap = StrokeCap.Round)
                )
                for (i in 0..2) {
                    val z = pt(0.34f + i * 0.16f, if (i == 1) 0.44f else 0.62f)
                    rotate(degrees = midAngle + (i - 1) * 35f, pivot = z) {
                        drawOval(Color(0xFFFEF08A), topLeft = Offset(z.x - rx * 0.13f, z.y - rx * 0.036f), size = Size(rx * 0.26f, rx * 0.072f))
                    }
                }
            }

            SignatureLook.BLACK_SESAME_TUILE -> {
                // Snowy Hokkaido cream crescent + crisp black-sesame lacy tuile wafer + black & white sesame seeds
                drawArc(
                    color = Color(0xFFF8FAFC).copy(alpha = 0.90f),
                    startAngle = startAngle + sweepAngle * 0.46f,
                    sweepAngle = sweepAngle * 0.46f,
                    useCenter = true,
                    topLeft = Offset(center.x - rx * 0.80f, topCy - ry * 0.80f),
                    size = Size(rx * 1.60f, ry * 1.60f)
                )
                val t = pt(0.46f, 0.52f)
                rotate(degrees = midAngle + 25f, pivot = t) {
                    drawOval(Color(0xFF0F172A), topLeft = Offset(t.x - rx * 0.18f, t.y - rx * 0.085f), size = Size(rx * 0.36f, rx * 0.17f))
                    drawCircle(Color(0xFF94A3B8), radius = rx * 0.025f, center = t + Offset(rx * 0.06f, 0f))
                    drawCircle(Color(0xFF94A3B8), radius = rx * 0.022f, center = t - Offset(rx * 0.06f, 0f))
                }
            }

            SignatureLook.MANGO_STICKY_RICE_FAN -> {
                drawArc(
                    color = Color(0xFFFFFBEB),
                    startAngle = startAngle + 2f,
                    sweepAngle = sweepAngle - 4f,
                    useCenter = true,
                    topLeft = Offset(center.x - rx * 0.96f, topCy - ry * 0.96f),
                    size = Size(rx * 1.92f, ry * 1.92f)
                )
                val mAngles = floatArrayOf(0.28f, 0.42f, 0.58f, 0.72f)
                for (i in mAngles.indices) {
                    val m = pt(mAngles[i], 0.56f)
                    rotate(degrees = startAngle + sweepAngle * mAngles[i] + 75f, pivot = m) {
                        drawOval(Color(0xFFEA580C), topLeft = Offset(m.x - rx * 0.21f, m.y - rx * 0.085f), size = Size(rx * 0.42f, rx * 0.17f))
                        drawOval(Color(0xFFFFB703), topLeft = Offset(m.x - rx * 0.19f, m.y - rx * 0.068f), size = Size(rx * 0.38f, rx * 0.136f))
                    }
                }
                val leaf = pt(0.50f, 0.78f)
                rotate(degrees = midAngle - 20f, pivot = leaf) {
                    drawOval(Color(0xFF15803D), topLeft = Offset(leaf.x - rx * 0.18f, leaf.y - rx * 0.065f), size = Size(rx * 0.36f, rx * 0.13f))
                }
            }

            SignatureLook.CARDAMOM_GULAB_SPHERE -> {
                // Rosewater icing web + glossy caramelized gulab jamun sphere + pistachios & saffron threads
                drawArc(
                    color = Color(0xFFFFDCE5).copy(alpha = 0.85f),
                    startAngle = startAngle + 7f,
                    sweepAngle = sweepAngle - 14f,
                    useCenter = false,
                    topLeft = Offset(center.x - rx * 0.70f, topCy - ry * 0.70f),
                    size = Size(rx * 1.40f, ry * 1.40f),
                    style = Stroke(width = (rx * 0.06f).coerceAtLeast(1.4f), cap = StrokeCap.Round)
                )
                val g = pt(0.50f, 0.54f)
                drawCircle(Color(0xFF78350F), radius = rx * 0.155f, center = g)
                drawCircle(Color(0xFFB45309), radius = rx * 0.125f, center = g - Offset(rx * 0.015f, rx * 0.015f))
                drawCircle(Color(0xFFFEF08A).copy(alpha = 0.6f), radius = rx * 0.035f, center = g - Offset(rx * 0.05f, rx * 0.05f))
                for (i in 0..3) {
                    val p = pt(0.28f + i * 0.14f, 0.76f)
                    drawCircle(Color(0xFF10B981), radius = rx * 0.042f, center = p)
                }
            }

            SignatureLook.GOGUMA_CRUMB_MOUND -> {
                // Heaped yellow goguma crumbs + piped purple sweet potato cream border + roasted sweet potato coin
                for (i in 0..3) {
                    val p = pt(0.20f + i * 0.20f, 0.80f)
                    drawCircle(Color(0xFF7E22CE), radius = rx * 0.085f, center = p)
                    drawCircle(Color(0xFFC084FC), radius = rx * 0.05f, center = p)
                }
                val c = pt(0.50f, 0.50f)
                drawCircle(Color(0xFFA855F7), radius = rx * 0.135f, center = c)
                drawCircle(Color(0xFFFEF08A), radius = rx * 0.095f, center = c)
            }

            SignatureLook.MALVA_APRICOT_SAUCE -> {
                // Creamy ivory vanilla butter-sauce puddle + glossy caramelized apricot half
                drawArc(
                    color = Color(0xFFFEF3C7).copy(alpha = 0.88f),
                    startAngle = startAngle + 8f,
                    sweepAngle = sweepAngle - 16f,
                    useCenter = true,
                    topLeft = Offset(center.x - rx * 0.72f, topCy - ry * 0.72f),
                    size = Size(rx * 1.44f, ry * 1.44f)
                )
                val a = pt(0.50f, 0.54f)
                drawCircle(Color(0xFFEA580C), radius = rx * 0.145f, center = a)
                drawCircle(Color(0xFFF59E0B), radius = rx * 0.095f, center = a)
                drawCircle(Color(0xFF7C2D12), radius = rx * 0.042f, center = a)
            }

            SignatureLook.HIBISCUS_PETAL_CROWN -> {
                // Sculpted 5-petal crimson hibiscus flower with golden stamen
                val h = pt(0.50f, 0.56f)
                for (p in 0..4) {
                    val pa = p * 72f * DEG_TO_RAD
                    drawCircle(Color(0xFFBE185D), radius = rx * 0.10f, center = h + Offset(cos(pa) * rx * 0.10f, sin(pa) * rx * 0.10f))
                }
                drawCircle(Color(0xFFFCE7F3), radius = rx * 0.052f, center = h)
                drawCircle(Color(0xFFFACC15), radius = rx * 0.032f, center = h)
            }

            SignatureLook.ETHIOPIAN_HONEYCOMB_DRIZZLE -> {
                // Golden honeycomb hexagon + wildflower honey drizzle + star-anise spice star
                drawArc(
                    color = Color(0xFFF59E0B).copy(alpha = 0.88f),
                    startAngle = startAngle + 6f,
                    sweepAngle = sweepAngle - 12f,
                    useCenter = false,
                    topLeft = Offset(center.x - rx * 0.72f, topCy - ry * 0.72f),
                    size = Size(rx * 1.44f, ry * 1.44f),
                    style = Stroke(width = (rx * 0.06f).coerceAtLeast(1.4f), cap = StrokeCap.Round)
                )
                val h = pt(0.50f, 0.54f)
                drawCircle(Color(0xFFFDE047), radius = rx * 0.145f, center = h)
                drawCircle(Color(0xFFCA8A04), radius = rx * 0.095f, center = h, style = Stroke(width = 2.0f))
                drawCircle(Color(0xFF422006), radius = rx * 0.045f, center = h)
            }

            SignatureLook.BASBOUSA_ALMOND_DIAMOND -> {
                // Scored semolina diamond border + radial syrup score line + whole blanched almond + coconut pearls
                drawArc(
                    color = Color(0xFF9A3412).copy(alpha = 0.72f),
                    startAngle = startAngle + 6f,
                    sweepAngle = sweepAngle - 12f,
                    useCenter = false,
                    topLeft = Offset(center.x - rx * 0.72f, topCy - ry * 0.72f),
                    size = Size(rx * 1.44f, ry * 1.44f),
                    style = Stroke(width = (rx * 0.055f).coerceAtLeast(1.3f))
                )
                drawLine(Color(0xFF9A3412).copy(alpha = 0.55f), pt(0.50f, 0.24f), pt(0.50f, 0.80f), strokeWidth = (rx * 0.036f).coerceAtLeast(1.2f), cap = StrokeCap.Round)
                val a = pt(0.50f, 0.54f)
                rotate(degrees = midAngle + 90f, pivot = a) {
                    drawOval(Color(0xFFB45309), topLeft = Offset(a.x - rx * 0.175f, a.y - rx * 0.10f), size = Size(rx * 0.35f, rx * 0.20f))
                    drawOval(Color(0xFFFFFAF0), topLeft = Offset(a.x - rx * 0.145f, a.y - rx * 0.075f), size = Size(rx * 0.29f, rx * 0.15f))
                }
                for (i in 0..1) {
                    val coc = pt(0.28f + i * 0.44f, 0.74f)
                    drawCircle(Color.White, radius = rx * 0.036f, center = coc)
                }
            }

            SignatureLook.BRIGADEIRO_TRUFFLES -> {
                val truffles = floatArrayOf(0.32f, 0.68f, 0.50f)
                val tRad = floatArrayOf(0.68f, 0.68f, 0.44f)
                for (i in truffles.indices) {
                    val t = pt(truffles[i], tRad[i])
                    val tr = rx * 0.145f
                    drawCircle(Color(0xFF1F0D04), radius = tr * 1.06f, center = t + Offset(0f, tr * 0.15f))
                    drawCircle(Color(0xFF3E1C0B), radius = tr, center = t)
                    drawCircle(Color(0xFF6B3A1E), radius = tr * 0.65f, center = t - Offset(tr * 0.18f, tr * 0.18f))
                    drawCircle(Color(0xFFFF6B8B), radius = tr * 0.20f, center = t + Offset(-tr * 0.38f, tr * 0.22f))
                    drawCircle(Color(0xFFFFD166), radius = tr * 0.20f, center = t + Offset(tr * 0.35f, -tr * 0.15f))
                    drawCircle(Color(0xFF56CFE1), radius = tr * 0.18f, center = t + Offset(0f, tr * 0.42f))
                }
            }

            SignatureLook.CHOCOTORTA_LAYERS -> {
                drawArc(
                    color = flavor.frostingColor.copy(alpha = 0.92f),
                    startAngle = startAngle + sweepAngle * 0.46f,
                    sweepAngle = sweepAngle * 0.48f,
                    useCenter = true,
                    topLeft = Offset(center.x - rx * 0.86f, topCy - ry * 0.86f),
                    size = Size(rx * 1.72f, ry * 1.72f)
                )
                val pAngles = floatArrayOf(0.30f, 0.70f, 0.50f)
                val pRadii = floatArrayOf(0.65f, 0.65f, 0.40f)
                for (i in pAngles.indices) {
                    val c = pt(pAngles[i], pRadii[i])
                    drawCircle(Color(0xFF78350F), radius = rx * 0.125f, center = c + Offset(0f, rx * 0.02f))
                    drawCircle(Color(0xFFD9904C), radius = rx * 0.115f, center = c)
                    drawCircle(Color(0xFFFDE68A), radius = rx * 0.048f, center = c - Offset(rx * 0.02f, rx * 0.02f))
                }
                for (i in 0..4) {
                    val k = pt(0.24f + i * 0.13f, 0.78f)
                    drawCircle(Color(0xFF140905), radius = rx * 0.032f, center = k)
                }
            }

            SignatureLook.MARACUJA_SEED_MERINGUE -> {
                // Snowy meringue billows along outer rim + glossy black passionfruit seeds on bright yellow curd
                for (i in 0..2) {
                    val m = pt(0.25f + i * 0.25f, 0.78f)
                    drawCircle(Color.White, radius = rx * 0.115f, center = m)
                    drawCircle(Color(0xFFD97706).copy(alpha = 0.45f), radius = rx * 0.045f, center = m)
                }
                for (i in 0..5) {
                    val s = pt(0.24f + i * 0.10f, if (i % 2 == 0) 0.40f else 0.56f)
                    drawCircle(Color(0xFF1F0D04), radius = rx * 0.034f, center = s)
                }
            }

            SignatureLook.GUAVA_QUESO_CUBES -> {
                for (rFrac in floatArrayOf(0.45f, 0.78f)) {
                    drawArc(
                        color = Color.White.copy(alpha = 0.85f),
                        startAngle = startAngle + 8f,
                        sweepAngle = sweepAngle - 16f,
                        useCenter = false,
                        topLeft = Offset(center.x - rx * rFrac, topCy - ry * rFrac),
                        size = Size(rx * 2f * rFrac, ry * 2f * rFrac),
                        style = Stroke(width = (rx * 0.05f).coerceAtLeast(1.3f), cap = StrokeCap.Round)
                    )
                }
                val cAngles = floatArrayOf(0.32f, 0.68f, 0.50f)
                val cRadii = floatArrayOf(0.62f, 0.62f, 0.40f)
                val box = rx * 0.17f
                for (i in cAngles.indices) {
                    val c = pt(cAngles[i], cRadii[i])
                    val isCheese = i != 2
                    val face = if (isCheese) Color(0xFFFFFBF2) else Color(0xFFBE123C)
                    val edge = if (isCheese) Color(0xFFE7D3B5) else Color(0xFF881337)
                    drawRect(edge, topLeft = Offset(c.x - box * 0.52f, c.y - box * 0.35f), size = Size(box * 1.04f, box * 0.92f))
                    drawRect(face, topLeft = Offset(c.x - box * 0.5f, c.y - box * 0.52f), size = Size(box, box * 0.78f))
                }
            }

            SignatureLook.TRES_LECHES_CINNAMON_WAVE -> {
                // Ruffled cinnamon-dusted Chantilly wave + whole plump glazed strawberry
                for (i in 0..2) {
                    val w = pt(0.28f + i * 0.22f, 0.70f)
                    drawCircle(Color(0xFFFFFBF2), radius = rx * 0.13f, center = w)
                    drawCircle(Color(0xFFC2783B).copy(alpha = 0.60f), radius = rx * 0.03f, center = w)
                }
                val st = pt(0.50f, 0.48f)
                drawCircle(Color(0xFFDC2626), radius = rx * 0.125f, center = st)
                drawCircle(Color(0xFF15803D), radius = rx * 0.045f, center = st - Offset(0f, rx * 0.08f))
            }

            SignatureLook.OAXACAN_CANELA_CAKE -> {
                for (rFrac in floatArrayOf(0.42f, 0.72f)) {
                    drawArc(
                        color = flavor.frostingColor,
                        startAngle = startAngle + 6f,
                        sweepAngle = sweepAngle - 12f,
                        useCenter = false,
                        topLeft = Offset(center.x - rx * rFrac, topCy - ry * rFrac),
                        size = Size(rx * 2f * rFrac, ry * 2f * rFrac),
                        style = Stroke(width = (rx * 0.062f).coerceAtLeast(1.5f), cap = StrokeCap.Round)
                    )
                }
                val q1 = pt(0.36f, 0.58f)
                rotate(degrees = midAngle + 40f, pivot = q1) {
                    drawOval(Color(0xFF9A3412), topLeft = Offset(q1.x - rx * 0.18f, q1.y - rx * 0.055f), size = Size(rx * 0.36f, rx * 0.11f))
                    drawOval(Color(0xFFC2410C), topLeft = Offset(q1.x - rx * 0.15f, q1.y - rx * 0.03f), size = Size(rx * 0.30f, rx * 0.06f))
                }
                val c = pt(0.64f, 0.58f)
                rotate(degrees = midAngle + 90f, pivot = c) {
                    drawArc(Color.White, 180f, 180f, true, Offset(c.x - rx * 0.15f, c.y - rx * 0.09f), Size(rx * 0.30f, rx * 0.26f))
                    drawArc(Color(0xFFFF6D00), 180f, 180f, true, Offset(c.x - rx * 0.12f, c.y - rx * 0.06f), Size(rx * 0.24f, rx * 0.20f))
                }
            }

            SignatureLook.CAJETA_PECAN_DRIP -> {
                // Burnt milk cajeta caramel ribbons + twin roasted pecan halves + crisp wafer curl
                drawArc(
                    color = Color(0xFF7A3B0E).copy(alpha = 0.75f),
                    startAngle = startAngle + 6f,
                    sweepAngle = sweepAngle - 12f,
                    useCenter = false,
                    topLeft = Offset(center.x - rx * 0.74f, topCy - ry * 0.74f),
                    size = Size(rx * 1.48f, ry * 1.48f),
                    style = Stroke(width = (rx * 0.06f).coerceAtLeast(1.4f), cap = StrokeCap.Round)
                )
                for (i in 0..1) {
                    val p = pt(0.34f + i * 0.32f, 0.62f)
                    rotate(degrees = midAngle + 90f, pivot = p) {
                        drawOval(Color(0xFF5C2E06), topLeft = Offset(p.x - rx * 0.13f, p.y - rx * 0.075f), size = Size(rx * 0.26f, rx * 0.15f))
                        drawLine(Color(0xFFD99A4E), Offset(p.x - rx * 0.08f, p.y), Offset(p.x + rx * 0.08f, p.y), strokeWidth = 1.6f)
                    }
                }
                val wafer = pt(0.50f, 0.40f)
                drawCircle(Color(0xFFFFF0D4), radius = rx * 0.09f, center = wafer)
            }

            SignatureLook.ELOTE_CORN_KERNELS -> {
                drawArc(
                    color = Color(0xFFFFFBF2).copy(alpha = 0.90f),
                    startAngle = startAngle + 6f,
                    sweepAngle = sweepAngle - 12f,
                    useCenter = false,
                    topLeft = Offset(center.x - rx * 0.58f, topCy - ry * 0.58f),
                    size = Size(rx * 1.16f, ry * 1.16f),
                    style = Stroke(width = (rx * 0.075f).coerceAtLeast(1.6f), cap = StrokeCap.Round)
                )
                val kAngles = floatArrayOf(0.25f, 0.50f, 0.75f, 0.35f, 0.65f, 0.42f, 0.58f)
                val kRadii = floatArrayOf(0.54f, 0.36f, 0.54f, 0.74f, 0.74f, 0.56f, 0.66f)
                for (i in kAngles.indices) {
                    val k = pt(kAngles[i], kRadii[i])
                    drawCircle(Color(0xFFD97706), radius = rx * 0.065f, center = k + Offset(0f, rx * 0.01f))
                    drawCircle(Color(0xFFFACC15), radius = rx * 0.056f, center = k)
                    drawCircle(Color(0xFFFEF9C3), radius = rx * 0.022f, center = k - Offset(rx * 0.018f, rx * 0.018f))
                }
            }

            SignatureLook.NAMOURA_PISTACHIO_DIAMOND -> {
                // Scored saffron semolina border + vibrant emerald Gaziantep pistachio mound + red saffron threads
                drawArc(
                    color = Color(0xFFB45309).copy(alpha = 0.65f),
                    startAngle = startAngle + 6f,
                    sweepAngle = sweepAngle - 12f,
                    useCenter = false,
                    topLeft = Offset(center.x - rx * 0.72f, topCy - ry * 0.72f),
                    size = Size(rx * 1.44f, ry * 1.44f),
                    style = Stroke(width = (rx * 0.048f).coerceAtLeast(1.2f))
                )
                val p = pt(0.50f, 0.54f)
                drawCircle(Color(0xFF15803D), radius = rx * 0.14f, center = p)
                drawCircle(Color(0xFF22C55E), radius = rx * 0.09f, center = p - Offset(rx * 0.03f, rx * 0.02f))
                drawCircle(Color(0xFFEF4444), radius = rx * 0.028f, center = p + Offset(rx * 0.03f, -rx * 0.03f))
            }

            SignatureLook.ANATOLIAN_FIG_QUARTERS -> {
                // Snowy mascarpone cream + 2 split fresh purple-and-crimson Turkish fig halves + walnut
                drawArc(
                    color = Color(0xFFFAF5FF).copy(alpha = 0.85f),
                    startAngle = startAngle + 6f,
                    sweepAngle = sweepAngle - 12f,
                    useCenter = false,
                    topLeft = Offset(center.x - rx * 0.74f, topCy - ry * 0.74f),
                    size = Size(rx * 1.48f, ry * 1.48f),
                    style = Stroke(width = (rx * 0.06f).coerceAtLeast(1.4f), cap = StrokeCap.Round)
                )
                for (i in 0..1) {
                    val fig = pt(0.35f + i * 0.30f, 0.58f)
                    drawCircle(Color(0xFF581C87), radius = rx * 0.13f, center = fig)
                    drawCircle(Color(0xFFF43F5E), radius = rx * 0.09f, center = fig)
                    drawCircle(Color(0xFFFDE68A), radius = rx * 0.032f, center = fig)
                }
                val w = pt(0.50f, 0.38f)
                drawCircle(Color(0xFF78350F), radius = rx * 0.075f, center = w)
            }

            SignatureLook.DATE_TAHINI_HALVA -> {
                drawArc(
                    color = Color(0xFFD9B277).copy(alpha = 0.75f),
                    startAngle = startAngle + 6f,
                    sweepAngle = sweepAngle - 12f,
                    useCenter = false,
                    topLeft = Offset(center.x - rx * 0.74f, topCy - ry * 0.74f),
                    size = Size(rx * 1.48f, ry * 1.48f),
                    style = Stroke(width = (rx * 0.07f).coerceAtLeast(1.6f))
                )
                for (i in 0..5) {
                    val s = pt(0.22f + i * 0.11f, 0.36f + (i % 2) * 0.38f)
                    drawCircle(if (i % 2 == 0) Color(0xFFFFFAF0) else Color(0xFF3E2212), radius = rx * 0.032f, center = s)
                }
                val d = pt(0.50f, 0.56f)
                rotate(degrees = midAngle + 90f, pivot = d) {
                    drawOval(Color(0xFF4A1E08), topLeft = Offset(d.x - rx * 0.18f, d.y - rx * 0.105f), size = Size(rx * 0.36f, rx * 0.21f))
                    drawOval(Color(0xFF92400E), topLeft = Offset(d.x - rx * 0.12f, d.y - rx * 0.065f), size = Size(rx * 0.24f, rx * 0.13f))
                    drawOval(Color(0xFFFDE68A), topLeft = Offset(d.x - rx * 0.06f, d.y - rx * 0.03f), size = Size(rx * 0.12f, rx * 0.06f))
                }
            }

            else -> {
                with(GlobalCakeSignatureRenderer) {
                    drawGlobalCakeSignatureTop(center, rx, ry, topCy, startAngle, sweepAngle, flavor)
                }
            }
        }
    }
}
