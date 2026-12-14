package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.game.CakeFlavor
import com.example.game.SignatureLook
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal object GlobalCakeSignatureRenderer50TopAmMena {
    private const val DEG_TO_RAD = (PI / 180.0).toFloat()

    fun DrawScope.drawGlobalCake50TopAmMena(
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
            // ==================== NORTH AMERICA, CARIBBEAN & LATIN AMERICA (10) ====================
            SignatureLook.GERMAN_CHOC_COCONUT_PECAN -> {
                for (i in 0..3) {
                    val s = pt(0.24f + i * 0.17f, if (i % 2 == 0) 0.42f else 0.74f)
                    rotate(degrees = midAngle + i * 35f, pivot = s) {
                        drawOval(Color(0xFFFEF3C7), topLeft = Offset(s.x - rx * 0.08f, s.y - rx * 0.03f), size = Size(rx * 0.16f, rx * 0.06f))
                    }
                }
                val pec = pt(0.50f, 0.54f)
                rotate(degrees = midAngle + 90f, pivot = pec) {
                    drawOval(Color(0xFF5C2808), topLeft = Offset(pec.x - rx * 0.15f, pec.y - rx * 0.09f), size = Size(rx * 0.30f, rx * 0.18f))
                    drawLine(Color(0xFFD99A4E), pec - Offset(rx * 0.09f, 0f), pec + Offset(rx * 0.09f, 0f), strokeWidth = 1.8f, cap = StrokeCap.Round)
                }
                return true
            }
            SignatureLook.HUMMINGBIRD_PINEAPPLE_SPICE -> {
                val p = pt(0.50f, 0.54f)
                for (k in 0..5) {
                    val a = k * 60f * DEG_TO_RAD
                    drawCircle(Color(0xFFFACC15), radius = rx * 0.068f, center = p + Offset(cos(a) * rx * 0.095f, sin(a) * rx * 0.095f))
                }
                drawCircle(Color(0xFF78350F), radius = rx * 0.062f, center = p)
                return true
            }
            SignatureLook.BOSTON_CREAM_GANACHE_CAKE -> {
                drawArc(Color(0xFF3E1C0B), startAngle + 7f, sweepAngle - 14f, false, Offset(center.x - rx * 0.70f, topCy - ry * 0.70f), Size(rx * 1.40f, ry * 1.40f), style = Stroke(width = (rx * 0.055f).coerceAtLeast(1.3f), cap = StrokeCap.Round))
                val c = pt(0.50f, 0.54f)
                drawCircle(Color(0xFFFEF3C7), radius = rx * 0.125f, center = c)
                rotate(degrees = midAngle + 35f, pivot = c) {
                    drawOval(Color(0xFF4A2518), topLeft = Offset(c.x - rx * 0.14f, c.y - rx * 0.04f), size = Size(rx * 0.28f, rx * 0.08f))
                }
                return true
            }
            SignatureLook.NANAIMO_CUSTARD_CHOC -> {
                val bar = pt(0.50f, 0.54f)
                rotate(degrees = midAngle + 25f, pivot = bar) {
                    drawRect(Color(0xFFFACC15), topLeft = bar - Offset(rx * 0.11f, rx * 0.05f), size = Size(rx * 0.22f, rx * 0.10f))
                    drawRect(Color(0xFF5A3022), topLeft = bar - Offset(rx * 0.09f, rx * 0.03f), size = Size(rx * 0.18f, rx * 0.06f))
                }
                return true
            }
            SignatureLook.KEY_WEST_LIME_COCONUT -> {
                for (i in 0..3) {
                    val s = pt(0.24f + i * 0.17f, if (i % 2 == 0) 0.40f else 0.74f)
                    rotate(degrees = midAngle + i * 38f, pivot = s) {
                        drawOval(Color.White, topLeft = Offset(s.x - rx * 0.085f, s.y - rx * 0.032f), size = Size(rx * 0.17f, rx * 0.064f))
                    }
                }
                val lime = pt(0.50f, 0.54f)
                drawCircle(Color(0xFF4D7C0F), radius = rx * 0.14f, center = lime)
                drawCircle(Color(0xFFBEF264), radius = rx * 0.105f, center = lime)
                return true
            }
            SignatureLook.BOLO_DE_ROLO_SPIRAL -> {
                for (rFrac in floatArrayOf(0.42f, 0.64f)) {
                    drawArc(Color.White.copy(alpha = 0.85f), startAngle + 5f, sweepAngle - 10f, false, Offset(center.x - rx * rFrac, topCy - ry * rFrac), Size(rx * 2f * rFrac, ry * 2f * rFrac), style = Stroke(width = (rx * 0.055f).coerceAtLeast(1.3f), cap = StrokeCap.Round))
                }
                drawCircle(Color(0xFFBE123C), radius = rx * 0.09f, center = pt(0.50f, 0.54f))
                return true
            }
            SignatureLook.CENOURA_CHOC_CRACKLE -> {
                for (i in 0..4) {
                    drawCircle(Color(0xFF4A1D0D), radius = rx * 0.048f, center = pt(0.24f + i * 0.13f, if (i % 2 == 0) 0.42f else 0.74f))
                }
                val f = pt(0.50f, 0.54f)
                drawCircle(Color(0xFF1A0A05), radius = rx * 0.13f, center = f)
                drawCircle(Color(0xFF6B3A1E), radius = rx * 0.06f, center = f - Offset(rx * 0.02f, rx * 0.02f))
                return true
            }
            SignatureLook.CHAJA_PEACH_CRUSH -> {
                for (i in 0..2) {
                    val m = pt(0.32f + i * 0.18f, if (i == 1) 0.42f else 0.66f)
                    drawCircle(Color.White, radius = rx * 0.11f, center = m)
                }
                val p = pt(0.50f, 0.56f)
                rotate(degrees = midAngle + 80f, pivot = p) {
                    drawOval(Color(0xFFEA580C), topLeft = Offset(p.x - rx * 0.14f, p.y - rx * 0.065f), size = Size(rx * 0.28f, rx * 0.13f))
                    drawOval(Color(0xFFFDBA74), topLeft = Offset(p.x - rx * 0.11f, p.y - rx * 0.045f), size = Size(rx * 0.22f, rx * 0.09f))
                }
                return true
            }
            SignatureLook.MILHOJAS_DULCE_TOWER -> {
                for (i in 0..3) {
                    drawCircle(Color(0xFF9A5218), radius = rx * 0.048f, center = pt(0.26f + i * 0.16f, if (i % 2 == 0) 0.42f else 0.74f))
                }
                drawCircle(Color(0xFF5C2808), radius = rx * 0.11f, center = pt(0.50f, 0.54f))
                return true
            }
            SignatureLook.CUBAN_CAPUCHINO_SYRUP -> {
                drawArc(Color(0xFF9A3412).copy(alpha = 0.85f), startAngle + 6f, sweepAngle - 12f, false, Offset(center.x - rx * 0.72f, topCy - ry * 0.72f), Size(rx * 1.44f, ry * 1.44f), style = Stroke(width = (rx * 0.06f).coerceAtLeast(1.4f), cap = StrokeCap.Round))
                val m = pt(0.50f, 0.54f)
                drawCircle(Color.White, radius = rx * 0.145f, center = m)
                drawCircle(Color(0xFFD97706).copy(alpha = 0.70f), radius = rx * 0.06f, center = m)
                return true
            }

            // ==================== MIDDLE EAST & AFRICA (8) ====================
            SignatureLook.REVANI_LEMON_SEMOLINA -> {
                val kaymak = pt(0.50f, 0.56f)
                drawCircle(Color(0xFFFFFBEB), radius = rx * 0.16f, center = kaymak)
                for (i in 0..2) {
                    drawCircle(Color(0xFF16A34A), radius = rx * 0.052f, center = pt(0.32f + i * 0.18f, if (i == 1) 0.44f else 0.74f))
                }
                return true
            }
            SignatureLook.MOZAIK_PASTA_CHOC -> {
                for (i in 0..3) {
                    val b = pt(0.28f + i * 0.15f, if (i % 2 == 0) 0.44f else 0.68f)
                    rotate(degrees = midAngle + i * 42f, pivot = b) {
                        drawRect(Color(0xFFFEF3C7), topLeft = b - Offset(rx * 0.055f, rx * 0.04f), size = Size(rx * 0.11f, rx * 0.08f))
                    }
                }
                drawCircle(Color(0xFF16A34A), radius = rx * 0.055f, center = pt(0.50f, 0.54f))
                return true
            }
            SignatureLook.MAAMOUL_ORANGE_DATE -> {
                for (rFrac in floatArrayOf(0.42f, 0.68f)) {
                    drawArc(Color(0xFF78350F).copy(alpha = 0.65f), startAngle + 5f, sweepAngle - 10f, false, Offset(center.x - rx * rFrac, topCy - ry * rFrac), Size(rx * 2f * rFrac, ry * 2f * rFrac), style = Stroke(width = (rx * 0.052f).coerceAtLeast(1.3f)))
                }
                val w = pt(0.50f, 0.54f)
                drawCircle(Color(0xFF3E1806), radius = rx * 0.115f, center = w)
                drawCircle(Color(0xFFD99A4E), radius = rx * 0.065f, center = w)
                return true
            }
            SignatureLook.KUNAFA_LOTUS_SPREAD -> {
                drawArc(Color(0xFFFFF8EB).copy(alpha = 0.88f), startAngle + 6f, sweepAngle - 12f, false, Offset(center.x - rx * 0.72f, topCy - ry * 0.72f), Size(rx * 1.44f, ry * 1.44f), style = Stroke(width = (rx * 0.06f).coerceAtLeast(1.4f), cap = StrokeCap.Round))
                val k = pt(0.50f, 0.56f)
                drawCircle(Color(0xFFFDE047), radius = rx * 0.12f, center = k)
                drawCircle(Color(0xFF9A3412), radius = rx * 0.06f, center = k)
                return true
            }
            SignatureLook.MAKROUDH_SESAME_DATE -> {
                for (i in 0..4) {
                    drawCircle(Color(0xFFFEF3C7), radius = rx * 0.036f, center = pt(0.24f + i * 0.13f, if (i % 2 == 0) 0.40f else 0.74f))
                }
                val o = pt(0.50f, 0.54f)
                rotate(degrees = midAngle + 25f, pivot = o) {
                    drawOval(Color(0xFFEA580C), topLeft = Offset(o.x - rx * 0.14f, o.y - rx * 0.055f), size = Size(rx * 0.28f, rx * 0.11f))
                }
                return true
            }
            SignatureLook.BOFROT_NUTMEG_GLAZE -> {
                for (i in 0..2) {
                    val p = pt(0.32f + i * 0.18f, if (i == 1) 0.44f else 0.66f)
                    drawCircle(Color(0xFF78350F), radius = rx * 0.088f, center = p)
                    drawCircle(Color(0xFFFEF3C7), radius = rx * 0.045f, center = p - Offset(rx * 0.015f, rx * 0.015f))
                }
                return true
            }
            SignatureLook.KENYAN_PASSION_MANGO -> {
                val m = pt(0.50f, 0.54f)
                drawCircle(Color(0xFFFACC15), radius = rx * 0.145f, center = m)
                drawCircle(Color(0xFFFB923C), radius = rx * 0.095f, center = m)
                for (i in 0..4) {
                    drawCircle(Color(0xFF1F0D04), radius = rx * 0.032f, center = pt(0.26f + i * 0.12f, if (i % 2 == 0) 0.40f else 0.74f))
                }
                return true
            }
            SignatureLook.KOEKSISTER_CINNAMON_BRAID -> {
                drawLine(Color.White.copy(alpha = 0.88f), pt(0.28f, 0.36f), pt(0.72f, 0.72f), strokeWidth = (rx * 0.068f).coerceAtLeast(1.5f), cap = StrokeCap.Round)
                drawLine(Color.White.copy(alpha = 0.88f), pt(0.72f, 0.36f), pt(0.28f, 0.72f), strokeWidth = (rx * 0.068f).coerceAtLeast(1.5f), cap = StrokeCap.Round)
                drawCircle(Color(0xFFC2410C), radius = rx * 0.08f, center = pt(0.50f, 0.54f))
                return true
            }
            else -> return false
        }
    }
}
