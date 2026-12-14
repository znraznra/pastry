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

internal object GlobalCakeSignatureRenderer50TopEuAs {
    private const val DEG_TO_RAD = (PI / 180.0).toFloat()

    fun DrawScope.drawGlobalCake50TopEuAs(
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
            // ==================== EUROPE (18) ====================
            SignatureLook.MILLE_FEUILLE_FEATHER -> {
                for (rFrac in floatArrayOf(0.40f, 0.58f, 0.76f)) {
                    drawArc(Color(0xFF3E1C0B), startAngle + 6f, sweepAngle - 12f, false, Offset(center.x - rx * rFrac, topCy - ry * rFrac), Size(rx * 2f * rFrac, ry * 2f * rFrac), style = Stroke(width = (rx * 0.052f).coerceAtLeast(1.3f), cap = StrokeCap.Round))
                }
                drawLine(Color(0xFF78350F), pt(0.50f, 0.28f), pt(0.50f, 0.84f), strokeWidth = (rx * 0.048f).coerceAtLeast(1.3f), cap = StrokeCap.Round)
                return true
            }
            SignatureLook.PARIS_BREST_WHEEL -> {
                drawArc(Color.White.copy(alpha = 0.85f), startAngle + 5f, sweepAngle - 10f, false, Offset(center.x - rx * 0.72f, topCy - ry * 0.72f), Size(rx * 1.44f, ry * 1.44f), style = Stroke(width = (rx * 0.065f).coerceAtLeast(1.5f), cap = StrokeCap.Round))
                for (i in 0..3) {
                    val a = pt(0.24f + i * 0.17f, if (i % 2 == 0) 0.44f else 0.74f)
                    rotate(degrees = midAngle + i * 32f, pivot = a) {
                        drawOval(Color(0xFFFEF3C7), topLeft = Offset(a.x - rx * 0.08f, a.y - rx * 0.036f), size = Size(rx * 0.16f, rx * 0.072f))
                    }
                }
                drawCircle(Color(0xFF78350F), radius = rx * 0.085f, center = pt(0.50f, 0.54f))
                return true
            }
            SignatureLook.MONT_BLANC_VERMICELLI -> {
                for (rFrac in floatArrayOf(0.38f, 0.56f, 0.74f)) {
                    drawArc(Color(0xFF4E342E).copy(alpha = 0.75f), startAngle + 5f, sweepAngle - 10f, false, Offset(center.x - rx * rFrac, topCy - ry * rFrac), Size(rx * 2f * rFrac, ry * 2f * rFrac), style = Stroke(width = (rx * 0.048f).coerceAtLeast(1.3f), cap = StrokeCap.Round))
                }
                val snow = pt(0.50f, 0.54f)
                drawCircle(Color(0xFFFFFBF7), radius = rx * 0.145f, center = snow)
                drawCircle(Color(0xFF4E342E), radius = rx * 0.065f, center = snow - Offset(0f, rx * 0.03f))
                return true
            }
            SignatureLook.FRAISIER_BERRY_WALL -> {
                drawArc(Color(0xFF86EFAC).copy(alpha = 0.85f), startAngle + 6f, sweepAngle - 12f, false, Offset(center.x - rx * 0.76f, topCy - ry * 0.76f), Size(rx * 1.52f, ry * 1.52f), style = Stroke(width = (rx * 0.06f).coerceAtLeast(1.4f), cap = StrokeCap.Round))
                val berry = pt(0.50f, 0.54f)
                drawCircle(Color(0xFF9F1239), radius = rx * 0.125f, center = berry)
                drawCircle(Color(0xFFEF4444), radius = rx * 0.08f, center = berry)
                drawCircle(Color(0xFF16A34A), radius = rx * 0.045f, center = pt(0.62f, 0.70f))
                return true
            }
            SignatureLook.BAUMKUCHEN_TREE_RINGS -> {
                for (rFrac in floatArrayOf(0.42f, 0.66f)) {
                    drawArc(Color(0xFFFEF08A).copy(alpha = 0.72f), startAngle + 6f, sweepAngle - 12f, false, Offset(center.x - rx * rFrac, topCy - ry * rFrac), Size(rx * 2f * rFrac, ry * 2f * rFrac), style = Stroke(width = (rx * 0.055f).coerceAtLeast(1.3f)))
                }
                val g = pt(0.50f, 0.54f)
                rotate(degrees = midAngle + 28f, pivot = g) {
                    drawOval(Color(0xFFD97706), topLeft = Offset(g.x - rx * 0.17f, g.y - rx * 0.055f), size = Size(rx * 0.34f, rx * 0.11f))
                }
                return true
            }
            SignatureLook.BIENENSTICH_ALMOND_CRUST -> {
                val pts = floatArrayOf(0.50f, 0.30f, 0.70f, 0.40f, 0.60f)
                val rads = floatArrayOf(0.42f, 0.60f, 0.60f, 0.76f, 0.76f)
                for (i in pts.indices) {
                    val a = pt(pts[i], rads[i])
                    rotate(degrees = midAngle + (i - 2) * 32f, pivot = a) {
                        drawOval(Color(0xFF92400E), topLeft = Offset(a.x - rx * 0.105f, a.y - rx * 0.05f), size = Size(rx * 0.21f, rx * 0.10f))
                        drawOval(Color(0xFFFEF9C3), topLeft = Offset(a.x - rx * 0.09f, a.y - rx * 0.04f), size = Size(rx * 0.18f, rx * 0.08f))
                    }
                }
                return true
            }
            SignatureLook.FRANKFURTER_KRANZ_BRITTLE -> {
                for (i in 0..4) {
                    drawCircle(Color(0xFF9A5218), radius = rx * 0.048f, center = pt(0.24f + i * 0.13f, if (i % 2 == 0) 0.40f else 0.76f))
                }
                val cream = pt(0.50f, 0.56f)
                drawCircle(Color(0xFFFFF8EB), radius = rx * 0.145f, center = cream)
                drawCircle(Color(0xFFDC2626), radius = rx * 0.075f, center = cream)
                return true
            }
            SignatureLook.ESTERHAZY_SPIDERWEB -> {
                for (rFrac in floatArrayOf(0.42f, 0.68f)) {
                    drawArc(Color(0xFF3E1C0B), startAngle + 5f, sweepAngle - 10f, false, Offset(center.x - rx * rFrac, topCy - ry * rFrac), Size(rx * 2f * rFrac, ry * 2f * rFrac), style = Stroke(width = (rx * 0.052f).coerceAtLeast(1.3f)))
                }
                drawLine(Color(0xFF5C2808), pt(0.50f, 0.22f), pt(0.50f, 0.84f), strokeWidth = (rx * 0.05f).coerceAtLeast(1.3f), cap = StrokeCap.Round)
                return true
            }
            SignatureLook.VICTORIA_SPONGE_JAM -> {
                drawCircle(Color.White.copy(alpha = 0.88f), radius = rx * 0.165f, center = pt(0.50f, 0.58f))
                val r = pt(0.50f, 0.52f)
                drawCircle(Color(0xFFBE123C), radius = rx * 0.105f, center = r)
                drawCircle(Color(0xFFFB7185), radius = rx * 0.05f, center = r - Offset(rx * 0.02f, rx * 0.02f))
                return true
            }
            SignatureLook.BATTENBERG_CHECKER_GRID -> {
                drawLine(Color(0xFFF59E0B), pt(0.28f, 0.56f), pt(0.72f, 0.56f), strokeWidth = (rx * 0.07f).coerceAtLeast(1.6f), cap = StrokeCap.Round)
                drawCircle(Color(0xFFEC4899), radius = rx * 0.088f, center = pt(0.36f, 0.42f))
                drawCircle(Color(0xFFFACC15), radius = rx * 0.088f, center = pt(0.64f, 0.70f))
                return true
            }
            SignatureLook.DUNDEE_ALMOND_RING -> {
                for (i in 0..3) {
                    val f = 0.24f + i * 0.17f
                    val a = pt(f, 0.64f)
                    rotate(degrees = startAngle + sweepAngle * f + 90f, pivot = a) {
                        drawOval(Color(0xFFFFFAF0), topLeft = Offset(a.x - rx * 0.095f, a.y - rx * 0.048f), size = Size(rx * 0.19f, rx * 0.096f))
                    }
                }
                val ca = pt(0.50f, 0.42f)
                rotate(degrees = midAngle + 90f, pivot = ca) {
                    drawOval(Color(0xFFF3C677), topLeft = Offset(ca.x - rx * 0.10f, ca.y - rx * 0.052f), size = Size(rx * 0.20f, rx * 0.104f))
                }
                return true
            }
            SignatureLook.BARA_BRITH_TEA_GLAZE -> {
                for (i in 0..2) {
                    drawCircle(Color(0xFF311020), radius = rx * 0.062f, center = pt(0.32f + i * 0.18f, if (i == 1) 0.42f else 0.66f))
                }
                val peel = pt(0.50f, 0.56f)
                rotate(degrees = midAngle + 30f, pivot = peel) {
                    drawOval(Color(0xFFEA580C), topLeft = Offset(peel.x - rx * 0.15f, peel.y - rx * 0.05f), size = Size(rx * 0.30f, rx * 0.10f))
                }
                return true
            }
            SignatureLook.CASSATA_CANDIED_FRUITS -> {
                drawArc(Color(0xFF16A34A), startAngle + 5f, sweepAngle - 10f, false, Offset(center.x - rx * 0.78f, topCy - ry * 0.78f), Size(rx * 1.56f, ry * 1.56f), style = Stroke(width = (rx * 0.075f).coerceAtLeast(1.6f)))
                drawCircle(Color(0xFFEF4444), radius = rx * 0.105f, center = pt(0.50f, 0.52f))
                val cit = pt(0.34f, 0.72f)
                rotate(degrees = midAngle + 20f, pivot = cit) {
                    drawOval(Color(0xFFF97316), topLeft = Offset(cit.x - rx * 0.10f, cit.y - rx * 0.042f), size = Size(rx * 0.20f, rx * 0.084f))
                }
                drawCircle(Color(0xFF22C55E), radius = rx * 0.055f, center = pt(0.66f, 0.72f))
                return true
            }
            SignatureLook.CAPRESE_ALMOND_DUST -> {
                drawArc(Color.White.copy(alpha = 0.85f), startAngle + 6f, sweepAngle - 12f, false, Offset(center.x - rx * 0.72f, topCy - ry * 0.72f), Size(rx * 1.44f, ry * 1.44f), style = Stroke(width = (rx * 0.075f).coerceAtLeast(1.6f), cap = StrokeCap.Round))
                for (i in 0..2) {
                    val a = pt(0.32f + i * 0.18f, if (i == 1) 0.44f else 0.64f)
                    rotate(degrees = midAngle + i * 35f, pivot = a) {
                        drawOval(Color(0xFFD9B277), topLeft = Offset(a.x - rx * 0.09f, a.y - rx * 0.04f), size = Size(rx * 0.18f, rx * 0.08f))
                    }
                }
                return true
            }
            SignatureLook.POLVORON_CINNAMON_STAR -> {
                val c = pt(0.50f, 0.54f)
                for (i in 0..2) {
                    val ang = (i * 60f) * DEG_TO_RAD
                    drawLine(Color(0xFF9A3412), c - Offset(cos(ang) * rx * 0.16f, sin(ang) * rx * 0.16f), c + Offset(cos(ang) * rx * 0.16f, sin(ang) * rx * 0.16f), strokeWidth = (rx * 0.05f).coerceAtLeast(1.3f), cap = StrokeCap.Round)
                }
                drawCircle(Color(0xFFFFFAF0), radius = rx * 0.065f, center = c)
                return true
            }
            SignatureLook.KLADDKAKA_GOOEY_CENTER -> {
                val cr = pt(0.46f, 0.54f)
                drawCircle(Color(0xFFFFF8F2), radius = rx * 0.155f, center = cr)
                for (i in 0..2) {
                    drawCircle(Color(0xFFDC2626), radius = rx * 0.055f, center = pt(0.56f + i * 0.08f, 0.64f + (i % 2) * 0.10f))
                }
                return true
            }
            SignatureLook.KVAEFJORD_MERINGUE_ALMOND -> {
                for (i in 0..2) {
                    drawCircle(Color.White, radius = rx * 0.12f, center = pt(0.32f + i * 0.18f, if (i == 1) 0.44f else 0.64f))
                }
                for (i in 0..3) {
                    val a = pt(0.24f + i * 0.17f, 0.74f)
                    rotate(degrees = midAngle + i * 30f, pivot = a) {
                        drawOval(Color(0xFFB45309), topLeft = Offset(a.x - rx * 0.07f, a.y - rx * 0.032f), size = Size(rx * 0.14f, rx * 0.064f))
                    }
                }
                return true
            }
            SignatureLook.MARLENKA_WALNUT_DRIP -> {
                drawLine(Color(0xFF3E1C0B), pt(0.26f, 0.36f), pt(0.74f, 0.72f), strokeWidth = (rx * 0.068f).coerceAtLeast(1.5f), cap = StrokeCap.Round)
                drawLine(Color(0xFF3E1C0B), pt(0.26f, 0.60f), pt(0.68f, 0.84f), strokeWidth = (rx * 0.068f).coerceAtLeast(1.5f), cap = StrokeCap.Round)
                val w = pt(0.50f, 0.54f)
                drawCircle(Color(0xFF5C2808), radius = rx * 0.10f, center = w)
                drawCircle(Color(0xFFD99A4E), radius = rx * 0.055f, center = w)
                return true
            }

            // ==================== ASIA & OCEANIA (14) ====================
            SignatureLook.HOKKAIDO_ICHIGO_CREPE -> {
                val cr = pt(0.50f, 0.58f)
                drawCircle(Color.White, radius = rx * 0.15f, center = cr)
                val s = pt(0.50f, 0.50f)
                rotate(degrees = midAngle + 90f, pivot = s) {
                    drawOval(Color(0xFFE11D48), topLeft = Offset(s.x - rx * 0.12f, s.y - rx * 0.085f), size = Size(rx * 0.24f, rx * 0.17f))
                    drawOval(Color(0xFF15803D), topLeft = Offset(s.x - rx * 0.14f, s.y - rx * 0.04f), size = Size(rx * 0.07f, rx * 0.08f))
                }
                return true
            }
            SignatureLook.KUROMAME_KINAKO_CAKE -> {
                for (i in 0..2) {
                    val b = pt(0.32f + i * 0.18f, if (i == 1) 0.44f else 0.66f)
                    drawCircle(Color(0xFF0F172A), radius = rx * 0.085f, center = b)
                    drawCircle(Color.White.copy(alpha = 0.65f), radius = rx * 0.022f, center = b - Offset(rx * 0.025f, rx * 0.025f))
                }
                drawRect(Color(0xFFFACC15), topLeft = pt(0.46f, 0.56f), size = Size(rx * 0.09f, rx * 0.06f))
                return true
            }
            SignatureLook.TAIWANESE_CHEESE_JIGGLE -> {
                drawCircle(Color(0xFF78350F).copy(alpha = 0.78f), radius = rx * 0.125f, center = pt(0.50f, 0.52f), style = Stroke(width = 1.8f))
                val c = pt(0.54f, 0.66f)
                drawRect(Color(0xFFFACC15), topLeft = c - Offset(rx * 0.07f, rx * 0.07f), size = Size(rx * 0.14f, rx * 0.14f))
                return true
            }
            SignatureLook.BOBA_BROWN_SUGAR_PEARL -> {
                drawArc(Color(0xFF78350F), startAngle + 6f, sweepAngle - 12f, false, Offset(center.x - rx * 0.72f, topCy - ry * 0.72f), Size(rx * 1.44f, ry * 1.44f), style = Stroke(width = (rx * 0.065f).coerceAtLeast(1.5f), cap = StrokeCap.Round))
                val pAngles = floatArrayOf(0.50f, 0.34f, 0.66f, 0.44f, 0.58f)
                val pRadii = floatArrayOf(0.44f, 0.62f, 0.62f, 0.76f, 0.76f)
                for (i in pAngles.indices) {
                    val b = pt(pAngles[i], pRadii[i])
                    drawCircle(Color(0xFF1F0D04), radius = rx * 0.072f, center = b)
                    drawCircle(Color.White.copy(alpha = 0.55f), radius = rx * 0.018f, center = b - Offset(rx * 0.02f, rx * 0.02f))
                }
                return true
            }
            SignatureLook.BINGSU_INJEOLMI_MOCHI -> {
                for (i in 0..2) {
                    val m = pt(0.32f + i * 0.18f, if (i == 1) 0.44f else 0.66f)
                    drawRect(Color.White, topLeft = m - Offset(rx * 0.075f, rx * 0.075f), size = Size(rx * 0.15f, rx * 0.15f))
                }
                drawCircle(Color(0xFF7F1D1D), radius = rx * 0.065f, center = pt(0.50f, 0.78f))
                return true
            }
            SignatureLook.SANS_RIVAL_CASHEW -> {
                for (i in 0..3) {
                    val c = pt(0.24f + i * 0.17f, if (i % 2 == 0) 0.44f else 0.70f)
                    rotate(degrees = midAngle + i * 40f, pivot = c) {
                        drawOval(Color(0xFF92400E), topLeft = Offset(c.x - rx * 0.095f, c.y - rx * 0.048f), size = Size(rx * 0.19f, rx * 0.096f))
                        drawOval(Color(0xFFFEF3C7), topLeft = Offset(c.x - rx * 0.075f, c.y - rx * 0.032f), size = Size(rx * 0.15f, rx * 0.064f))
                    }
                }
                return true
            }
            SignatureLook.BRAZO_CUSTARD_MERINGUE -> {
                val yema = pt(0.50f, 0.54f)
                drawCircle(Color(0xFFD97706), radius = rx * 0.155f, center = yema)
                drawCircle(Color(0xFFFACC15), radius = rx * 0.115f, center = yema)
                drawCircle(Color.White.copy(alpha = 0.6f), radius = rx * 0.032f, center = yema - Offset(rx * 0.03f, rx * 0.03f))
                return true
            }
            SignatureLook.ONDEH_GULA_MELAKA_CAKE -> {
                val ball = pt(0.50f, 0.54f)
                drawCircle(Color.White, radius = rx * 0.135f, center = ball)
                drawCircle(Color(0xFF15803D), radius = rx * 0.095f, center = ball)
                for (i in 0..3) {
                    drawCircle(Color(0xFF5C2808), radius = rx * 0.042f, center = pt(0.26f + i * 0.16f, if (i % 2 == 0) 0.40f else 0.74f))
                }
                return true
            }
            SignatureLook.BANH_BO_NUONG_HONEYCOMB -> {
                for (i in 0..4) {
                    drawCircle(Color(0xFF064E3B), radius = rx * 0.042f, center = pt(0.24f + i * 0.13f, if (i % 2 == 0) 0.42f else 0.72f))
                }
                drawCircle(Color(0xFFFFFBEB), radius = rx * 0.125f, center = pt(0.50f, 0.56f))
                return true
            }
            SignatureLook.CHA_YEN_CREPE_STACK -> {
                drawArc(Color(0xFFFFF8EB).copy(alpha = 0.90f), startAngle + 6f, sweepAngle - 12f, false, Offset(center.x - rx * 0.70f, topCy - ry * 0.70f), Size(rx * 1.40f, ry * 1.40f), style = Stroke(width = (rx * 0.068f).coerceAtLeast(1.5f), cap = StrokeCap.Round))
                val s = pt(0.50f, 0.54f)
                for (i in 0..5) {
                    val a = (i * 60f) * DEG_TO_RAD
                    drawLine(Color(0xFF451A03), s, s + Offset(cos(a) * rx * 0.13f, sin(a) * rx * 0.13f), strokeWidth = (rx * 0.045f).coerceAtLeast(1.3f), cap = StrokeCap.Round)
                }
                return true
            }
            SignatureLook.SHAHI_TUKDA_SAFFRON -> {
                val vark = pt(0.48f, 0.52f)
                rotate(degrees = midAngle + 25f, pivot = vark) {
                    drawRect(Color(0xFFE2E8F0), topLeft = vark - Offset(rx * 0.12f, rx * 0.07f), size = Size(rx * 0.24f, rx * 0.14f))
                }
                drawCircle(Color(0xFF16A34A), radius = rx * 0.055f, center = pt(0.32f, 0.74f))
                drawCircle(Color(0xFFF43F5E), radius = rx * 0.055f, center = pt(0.68f, 0.74f))
                return true
            }
            SignatureLook.SRI_LANKAN_LOVE_SEMOLINA -> {
                for (i in 0..2) {
                    drawCircle(Color(0xFFFDA4AF), radius = rx * 0.075f, center = pt(0.32f + i * 0.18f, if (i == 1) 0.42f else 0.64f))
                }
                val c = pt(0.50f, 0.74f)
                rotate(degrees = midAngle + 20f, pivot = c) {
                    drawOval(Color(0xFFFDE047), topLeft = Offset(c.x - rx * 0.10f, c.y - rx * 0.042f), size = Size(rx * 0.20f, rx * 0.084f))
                }
                return true
            }
            SignatureLook.LAMINGTON_COCONUT_CHOC -> {
                for (i in 0..5) {
                    drawCircle(Color.White, radius = rx * 0.046f, center = pt(0.22f + i * 0.11f, if (i % 2 == 0) 0.42f else 0.74f))
                }
                val r = pt(0.50f, 0.56f)
                drawCircle(Color.White, radius = rx * 0.135f, center = r)
                drawCircle(Color(0xFFE11D48), radius = rx * 0.068f, center = r)
                return true
            }
            SignatureLook.HOKEY_POKEY_HONEYCOMB -> {
                for (i in 0..3) {
                    val h = pt(0.26f + i * 0.16f, if (i % 2 == 0) 0.44f else 0.72f)
                    drawRect(Color(0xFFB45309), topLeft = h - Offset(rx * 0.058f, rx * 0.058f), size = Size(rx * 0.116f, rx * 0.116f))
                    drawRect(Color(0xFFFDE047), topLeft = h - Offset(rx * 0.036f, rx * 0.036f), size = Size(rx * 0.072f, rx * 0.072f))
                }
                return true
            }
            else -> return false
        }
    }
}
