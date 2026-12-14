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

internal object GlobalPieSignatureRendererAsiaMena {
    private const val DEG_TO_RAD = (PI / 180.0).toFloat()

    fun DrawScope.drawGlobalPieTopAsiaMena(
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
    ): Boolean {
        val midAngle = startAngle + sweepAngle * 0.5f

        fun pt(angFrac: Float, radFrac: Float): Offset {
            val r = (startAngle + sweepAngle * angFrac) * DEG_TO_RAD
            return Offset(center.x + rx * radFrac * cos(r), topCy + ry * radFrac * sin(r))
        }

        when (flavor.signatureLook) {
            // Asia & Oceania (18)
            SignatureLook.HK_EGG_CUSTARD_GLOSS -> {
                // Iconic dim-sum silky mirror egg custard — clean luminous golden gloss with no extra blobs
                drawArc(
                    color = Color.White.copy(alpha = 0.72f),
                    startAngle = startAngle + 8f,
                    sweepAngle = sweepAngle * 0.55f,
                    useCenter = false,
                    topLeft = Offset(center.x - rx * 0.64f, topCy - ry * 0.64f),
                    size = Size(rx * 1.28f, ry * 1.28f),
                    style = Stroke(width = (rx * 0.068f).coerceAtLeast(1.6f), cap = StrokeCap.Round)
                )
                return true
            }
            SignatureLook.KUROGOMA_GOLD_TART -> {
                // Cool slate-gray black sesame marble in golden crust topped with crisp sesame tuile & gold leaf
                drawArc(
                    color = Color(0xFF94A3B8).copy(alpha = 0.65f),
                    startAngle = startAngle + 6f,
                    sweepAngle = sweepAngle - 12f,
                    useCenter = false,
                    topLeft = Offset(center.x - rx * 0.68f, topCy - ry * 0.68f),
                    size = Size(rx * 1.36f, ry * 1.36f),
                    style = Stroke(width = (rx * 0.07f).coerceAtLeast(1.6f), cap = StrokeCap.Round)
                )
                val tuile = pt(0.50f, 0.54f)
                rotate(degrees = midAngle + 25f, pivot = tuile) {
                    drawOval(Color(0xFF0F172A), topLeft = Offset(tuile.x - rx * 0.18f, tuile.y - rx * 0.09f), size = Size(rx * 0.36f, rx * 0.18f))
                    drawOval(Color(0xFFF8FAFC), topLeft = Offset(tuile.x - rx * 0.13f, tuile.y - rx * 0.055f), size = Size(rx * 0.26f, rx * 0.11f))
                }
                drawRect(Color(0xFFFACC15), topLeft = pt(0.58f, 0.44f), size = Size(rx * 0.08f, rx * 0.06f))
                return true
            }
            SignatureLook.KYOTO_YUZU_FLAME -> {
                // Bright yellow yuzu ring framing tall flame-torched meringue billows + fresh green yuzu slice
                drawArc(
                    color = Color(0xFFFACC15),
                    startAngle = startAngle + 4f,
                    sweepAngle = sweepAngle - 8f,
                    useCenter = false,
                    topLeft = Offset(center.x - rx * 0.84f, topCy - ry * 0.84f),
                    size = Size(rx * 1.68f, ry * 1.68f),
                    style = Stroke(width = (rx * 0.11f).coerceAtLeast(2.2f))
                )
                with(PieSculptPrimitives) {
                    draw3DMeringueBillows(
                        center, rx, ry, topCy, startAngle, sweepAngle,
                        Color(0xFFFFFBEB), Color(0xFFFEF3C7), torchedColor = Color(0xFFD97706), denseCover = true
                    )
                }
                val peel = pt(0.66f, 0.70f)
                rotate(degrees = midAngle + 25f, pivot = peel) {
                    drawOval(Color(0xFF65A30D), topLeft = Offset(peel.x - rx * 0.11f, peel.y - rx * 0.04f), size = Size(rx * 0.22f, rx * 0.08f))
                }
                return true
            }
            SignatureLook.OKINAWA_BENI_IMO_RIPPLE -> {
                // Dense Mont Blanc piped bright purple sweet potato noodles + candied gold yam cube
                with(PieSculptPrimitives) {
                    draw3DMontBlancRibbons(
                        center, rx, ry, topCy, startAngle, sweepAngle,
                        Color(0xFFA855F7), Color(0xFFE9D5FF), Color(0xFF581C87), clipPathScratch
                    )
                }
                drawRect(Color(0xFFFDE047), topLeft = pt(0.50f, 0.54f) - Offset(rx * 0.06f, rx * 0.06f), size = Size(rx * 0.12f, rx * 0.12f))
                return true
            }
            SignatureLook.TARO_COCONUT_CUBES -> {
                // Pastel lavender taro milk custard studded with diced purple taro cubes & coconut cream pearls
                for (i in 0..3) {
                    val c = pt(0.24f + i * 0.17f, if (i % 2 == 0) 0.44f else 0.68f)
                    drawRect(Color(0xFF6B21A8), topLeft = c - Offset(rx * 0.065f, rx * 0.065f), size = Size(rx * 0.13f, rx * 0.13f))
                }
                for (i in 0..2) {
                    drawCircle(Color.White, radius = rx * 0.055f, center = pt(0.32f + i * 0.18f, 0.78f))
                }
                return true
            }
            SignatureLook.NASTAR_PINEAPPLE_DOME -> {
                // Iconic Taiwanese golden shortcrust embossed with pineapple diamond grid + green crown accent
                with(PieSculptPrimitives) {
                    drawDiamondPuffScoreAndSugar(center, rx, ry, topCy, startAngle, sweepAngle, Color(0xFFB45309), Color(0xFFFEF08A), clipPathScratch, sugarCrystals = false)
                }
                val crown = pt(0.50f, 0.54f)
                drawCircle(Color(0xFF15803D), radius = rx * 0.065f, center = crown)
                return true
            }
            SignatureLook.YUJA_CITRON_JELLY -> {
                // Translucent amber honey-yuja jelly packed with curled glowing orange-gold citron peel ribbons
                drawArc(
                    color = Color.White.copy(alpha = 0.55f),
                    startAngle = startAngle + 8f,
                    sweepAngle = sweepAngle * 0.48f,
                    useCenter = false,
                    topLeft = Offset(center.x - rx * 0.72f, topCy - ry * 0.72f),
                    size = Size(rx * 1.44f, ry * 1.44f),
                    style = Stroke(width = (rx * 0.048f).coerceAtLeast(1.3f), cap = StrokeCap.Round)
                )
                for (i in 0..3) {
                    val z = pt(0.24f + i * 0.17f, if (i % 2 == 0) 0.46f else 0.68f)
                    rotate(degrees = midAngle + (i - 1.5f) * 35f, pivot = z) {
                        drawOval(Color(0xFFEA580C), topLeft = Offset(z.x - rx * 0.13f, z.y - rx * 0.036f), size = Size(rx * 0.26f, rx * 0.072f))
                        drawOval(Color(0xFFFEF08A), topLeft = Offset(z.x - rx * 0.09f, z.y - rx * 0.02f), size = Size(rx * 0.18f, rx * 0.04f))
                    }
                }
                return true
            }
            SignatureLook.INJEOLMI_SOYBEAN_ALMOND -> {
                // Velvety toasted ochre soybean powder mound crowned with 2x2 chewy dusted white mochi cubes
                for (r in 0..1) {
                    for (c in 0..1) {
                        val mc = pt(0.40f + c * 0.20f, 0.44f + r * 0.20f)
                        drawRect(Color(0xFFA86B28), topLeft = mc - Offset(rx * 0.068f, rx * 0.058f) + Offset(1.5f, 2f), size = Size(rx * 0.136f, rx * 0.116f))
                        drawRect(Color.White, topLeft = mc - Offset(rx * 0.064f, rx * 0.056f), size = Size(rx * 0.128f, rx * 0.112f))
                    }
                }
                for (i in 0..2) {
                    val al = pt(0.28f + i * 0.22f, 0.78f)
                    rotate(degrees = midAngle + i * 32f, pivot = al) {
                        drawOval(Color(0xFFFFFAF0), topLeft = Offset(al.x - rx * 0.07f, al.y - rx * 0.028f), size = Size(rx * 0.14f, rx * 0.056f))
                    }
                }
                return true
            }
            SignatureLook.FILIPINO_SOUFFLE_SKIN -> {
                // Signature blistered caramelized dark amber-brown soufflé skin with golden fissures
                val spots = floatArrayOf(0.30f, 0.68f, 0.50f, 0.42f, 0.58f)
                val rads = floatArrayOf(0.56f, 0.56f, 0.38f, 0.72f, 0.72f)
                for (i in spots.indices) {
                    val c = pt(spots[i], rads[i])
                    rotate(degrees = midAngle + i * 38f, pivot = c) {
                        drawOval(Color(0xFF451A03).copy(alpha = 0.75f), topLeft = Offset(c.x - rx * 0.14f, c.y - rx * 0.07f), size = Size(rx * 0.28f, rx * 0.14f))
                        drawOval(Color(0xFFD97706).copy(alpha = 0.55f), topLeft = Offset(c.x - rx * 0.08f, c.y - rx * 0.04f), size = Size(rx * 0.16f, rx * 0.08f))
                    }
                }
                return true
            }
            SignatureLook.UBE_MACAPUNO_LATTICE -> {
                // Golden chevron herringbone weave over vivid purple ube + translucent white macapuno ribbons
                with(PieSculptPrimitives) {
                    drawChevronLatticeStrips(center, rx, ry, topCy, startAngle, sweepAngle, crustBase, Color(0xFFFDE68A), Color(0xFF78350F), clipPathScratch)
                }
                for (i in 0..2) {
                    val m = pt(0.32f + i * 0.18f, if (i == 1) 0.42f else 0.70f)
                    rotate(degrees = midAngle + i * 42f, pivot = m) {
                        drawOval(Color.White, topLeft = Offset(m.x - rx * 0.11f, m.y - rx * 0.032f), size = Size(rx * 0.22f, rx * 0.064f))
                    }
                }
                return true
            }
            SignatureLook.PANDAN_KAYA_SHREDS -> {
                // Emerald pandan surface with brown gula melaka drizzle, snowy coconut shreds & knotted pandan leaf
                drawArc(
                    color = Color(0xFF78350F),
                    startAngle = startAngle + 8f,
                    sweepAngle = sweepAngle - 16f,
                    useCenter = false,
                    topLeft = Offset(center.x - rx * 0.66f, topCy - ry * 0.66f),
                    size = Size(rx * 1.32f, ry * 1.32f),
                    style = Stroke(width = (rx * 0.052f).coerceAtLeast(1.4f), cap = StrokeCap.Round)
                )
                for (i in 0..3) {
                    val s = pt(0.26f + i * 0.16f, if (i % 2 == 0) 0.44f else 0.72f)
                    rotate(degrees = midAngle + i * 35f, pivot = s) {
                        drawOval(Color.White, topLeft = Offset(s.x - rx * 0.10f, s.y - rx * 0.032f), size = Size(rx * 0.20f, rx * 0.064f))
                    }
                }
                drawCircle(Color(0xFF047857), radius = rx * 0.088f, center = pt(0.50f, 0.56f))
                return true
            }
            SignatureLook.BANH_PIA_DURIAN_SPIRAL -> {
                // Crisp ivory flaky dome embossed with traditional crimson octagonal Vietnamese bakery seal
                val seal = pt(0.50f, 0.54f)
                drawCircle(Color(0xFFDC2626), radius = rx * 0.155f, center = seal, style = Stroke(width = (rx * 0.042f).coerceAtLeast(1.2f)))
                drawCircle(Color(0xFFDC2626), radius = rx * 0.075f, center = seal)
                drawArc(
                    color = Color(0xFFD99E38).copy(alpha = 0.60f),
                    startAngle = startAngle + 6f,
                    sweepAngle = sweepAngle - 12f,
                    useCenter = false,
                    topLeft = Offset(center.x - rx * 0.74f, topCy - ry * 0.74f),
                    size = Size(rx * 1.48f, ry * 1.48f),
                    style = Stroke(width = (rx * 0.045f).coerceAtLeast(1.2f))
                )
                return true
            }
            SignatureLook.THAI_SHALLOT_CUSTARD -> {
                // Golden mung custard crowned with crispy fried dark-amber shallot ribbons + emerald pandan cream rosettes
                for (i in 0..4) {
                    val sh = pt(0.22f + i * 0.14f, if (i % 2 == 0) 0.42f else 0.70f)
                    rotate(degrees = midAngle + i * 38f, pivot = sh) {
                        drawOval(Color(0xFF92400E), topLeft = Offset(sh.x - rx * 0.11f, sh.y - rx * 0.030f), size = Size(rx * 0.22f, rx * 0.060f))
                    }
                }
                val p = pt(0.50f, 0.56f)
                drawCircle(Color(0xFF10B981), radius = rx * 0.115f, center = p)
                drawCircle(Color(0xFFD1FAE5), radius = rx * 0.048f, center = p)
                return true
            }
            SignatureLook.MASALA_CHAI_ANISE -> {
                // Spiced caramel Assam tea dusted with cinnamon ring, 8-point mahogany star anise & green cardamom
                val star = pt(0.50f, 0.54f)
                for (i in 0..7) {
                    val a = i * 45f * DEG_TO_RAD
                    drawLine(Color(0xFF451A03), star, star + Offset(cos(a) * rx * 0.16f, sin(a) * rx * 0.16f), strokeWidth = (rx * 0.052f).coerceAtLeast(1.4f), cap = StrokeCap.Round)
                }
                drawCircle(Color(0xFF78350F), radius = rx * 0.048f, center = star)
                drawCircle(Color(0xFF16A34A), radius = rx * 0.048f, center = pt(0.30f, 0.74f))
                drawCircle(Color(0xFF16A34A), radius = rx * 0.048f, center = pt(0.70f, 0.74f))
                return true
            }
            SignatureLook.SAFFRON_KULFI_VARK -> {
                // Gleaming silver vark leaf diamond + vivid orange saffron stigma threads + green pistachio crescent
                val foil = pt(0.50f, 0.50f)
                rotate(degrees = midAngle + 28f, pivot = foil) {
                    drawRect(Color(0xFFE2E8F0), topLeft = foil - Offset(rx * 0.13f, rx * 0.09f), size = Size(rx * 0.26f, rx * 0.18f))
                }
                for (i in 0..2) {
                    drawLine(Color(0xFFEA580C), pt(0.30f + i * 0.16f, 0.66f), pt(0.36f + i * 0.16f, 0.74f), strokeWidth = (rx * 0.025f).coerceAtLeast(1f), cap = StrokeCap.Round)
                    drawCircle(Color(0xFF16A34A), radius = rx * 0.046f, center = pt(0.28f + i * 0.22f, 0.78f))
                }
                return true
            }
            SignatureLook.ROSE_RASMALAI_PISTACHIO -> {
                // Soft milky-white rasmalai cheese disc floating on saffron-rose cream + pink petals & pistachios
                val disc = pt(0.50f, 0.54f)
                drawCircle(Color(0xFFFEF08A), radius = rx * 0.19f, center = disc)
                drawCircle(Color.White, radius = rx * 0.145f, center = disc)
                for (i in 0..3) {
                    drawCircle(if (i % 2 == 0) Color(0xFFF43F5E) else Color(0xFF15803D), radius = rx * 0.048f, center = pt(0.26f + i * 0.16f, 0.76f))
                }
                return true
            }
            SignatureLook.AUSSIE_PASSION_RIPPLE -> {
                // Dense glossy black passionfruit seeds & swirling ivory Chantilly ribbon over golden passion curd
                drawArc(
                    color = Color(0xFFFFFBEB).copy(alpha = 0.90f),
                    startAngle = startAngle + 8f,
                    sweepAngle = sweepAngle - 16f,
                    useCenter = false,
                    topLeft = Offset(center.x - rx * 0.62f, topCy - ry * 0.62f),
                    size = Size(rx * 1.24f, ry * 1.24f),
                    style = Stroke(width = (rx * 0.062f).coerceAtLeast(1.5f), cap = StrokeCap.Round)
                )
                for (i in 0..7) {
                    drawCircle(Color(0xFF1F0D04), radius = rx * 0.032f, center = pt(0.20f + (i % 4) * 0.19f, 0.40f + (i / 4) * 0.28f))
                }
                return true
            }
            SignatureLook.FEIJOA_CRUMBLE_DOME -> {
                // Spiced oat streusel cobbles over vibrant NZ green feijoa slice showing iconic star seed pulp
                with(PieSculptPrimitives) {
                    draw3DStreuselCobbles(
                        center, rx, ry, topCy, startAngle, sweepAngle,
                        Color(0xFFD9A25F), Color(0xFFFEF3C7), Color(0xFF78350F),
                        Color(0xFF15803D), clipPathScratch
                    )
                }
                val slice = pt(0.50f, 0.56f)
                rotate(degrees = midAngle + 25f, pivot = slice) {
                    drawOval(Color(0xFF15803D), topLeft = Offset(slice.x - rx * 0.14f, slice.y - rx * 0.095f), size = Size(rx * 0.28f, rx * 0.19f))
                    drawOval(Color(0xFFBEF264), topLeft = Offset(slice.x - rx * 0.105f, slice.y - rx * 0.068f), size = Size(rx * 0.21f, rx * 0.136f))
                }
                return true
            }

            // Middle East & Africa (12)
            SignatureLook.TAHINI_PEKMEZ_MARBLE -> {
                // Dramatic concentric feathered mahogany grape-pekmez & ivory-tahini marble arcs + sesame scatter
                for (rFrac in floatArrayOf(0.42f, 0.64f, 0.80f)) {
                    drawArc(
                        color = if (rFrac == 0.64f) Color(0xFF451A03) else Color(0xFF78350F),
                        startAngle = startAngle + 5f,
                        sweepAngle = sweepAngle - 10f,
                        useCenter = false,
                        topLeft = Offset(center.x - rx * rFrac, topCy - ry * rFrac),
                        size = Size(rx * 2f * rFrac, ry * 2f * rFrac),
                        style = Stroke(width = (rx * 0.072f).coerceAtLeast(1.6f), cap = StrokeCap.Round)
                    )
                }
                for (i in 0..3) {
                    drawCircle(if (i % 2 == 0) Color.White else Color(0xFF290F02), radius = rx * 0.032f, center = pt(0.28f + i * 0.15f, 0.76f))
                }
                return true
            }
            SignatureLook.KAYMAK_APRICOT_CROWN -> {
                // Plump honeyed golden-orange Malatya apricot halves filled with snowy kaymak & emerald pistachio
                for (i in 0..1) {
                    val ap = pt(0.35f + i * 0.30f, 0.56f)
                    drawCircle(Color(0xFFEA580C), radius = rx * 0.13f, center = ap)
                    drawCircle(Color(0xFFFFF8EB), radius = rx * 0.065f, center = ap)
                    drawCircle(Color(0xFF16A34A), radius = rx * 0.032f, center = ap)
                }
                return true
            }
            SignatureLook.HALAWET_QISHTA_PISTACHIO -> {
                // 3 snowy rolled sweet-cheese cylinders resting in ruby rosewater syrup & emerald pistachios
                with(PieSculptPrimitives) {
                    drawRolledCheeseCylinders(
                        center, rx, ry, topCy, startAngle, sweepAngle,
                        Color(0xFFFFFBF7), Color(0xFFE7DFD5), Color(0xFFF43F5E), Color(0xFF16A34A)
                    )
                }
                return true
            }
            SignatureLook.UMM_ALI_RAISIN_PUFF -> {
                // Golden toasted caramelized puff-pastry shards + emerald pistachio slivers + plump raisins
                with(PieSculptPrimitives) {
                    draw3DPhylloCrinkles(
                        center, rx, ry, topCy, startAngle, sweepAngle,
                        Color(0xFFFEF08A), Color(0xFFE3A857), Color(0xFF8C4A1C), clipPathScratch, sugarDust = false
                    )
                }
                for (i in 0..2) {
                    drawCircle(Color(0xFF78350F), radius = rx * 0.058f, center = pt(0.30f + i * 0.20f, 0.52f))
                    drawCircle(Color(0xFF16A34A), radius = rx * 0.042f, center = pt(0.28f + i * 0.22f, 0.74f))
                }
                return true
            }
            SignatureLook.KUNAFA_KATAIFI_MANGO -> {
                // Spun golden kataifi nest cradling whipped qishta cream & cubed orange Alphonso mango + pistachios
                drawCircle(Color(0xFFFFF8EB), radius = rx * 0.155f, center = pt(0.50f, 0.58f))
                for (i in 0..2) {
                    val m = pt(0.32f + i * 0.18f, if (i == 1) 0.42f else 0.62f)
                    drawRect(Color(0xFFEA580C), topLeft = m - Offset(rx * 0.068f, rx * 0.068f), size = Size(rx * 0.136f, rx * 0.136f))
                }
                drawCircle(Color(0xFF16A34A), radius = rx * 0.048f, center = pt(0.50f, 0.78f))
                return true
            }
            SignatureLook.BASTILLA_CINNAMON_CROSS -> {
                // Crisp toasted amber brick pastry covered by snowy sugar mandala + vertical/radial spice spokes + almonds (NO X!)
                with(PieSculptPrimitives) {
                    draw3DPhylloCrinkles(
                        center, rx, ry, topCy, startAngle, sweepAngle,
                        Color(0xFFF3C677), Color(0xFFD89A4B), Color(0xFF92400E), clipPathScratch, sugarDust = true
                    )
                }
                val mandala = pt(0.50f, 0.54f)
                drawCircle(Color.White.copy(alpha = 0.88f), radius = rx * 0.19f, center = mandala)
                for (k in 0..2) {
                    val ang = (midAngle + k * 60f) * DEG_TO_RAD
                    drawLine(
                        Color(0xFF9A3412),
                        mandala - Offset(cos(ang) * rx * 0.17f, sin(ang) * rx * 0.17f),
                        mandala + Offset(cos(ang) * rx * 0.17f, sin(ang) * rx * 0.17f),
                        strokeWidth = (rx * 0.042f).coerceAtLeast(1.2f),
                        cap = StrokeCap.Round
                    )
                }
                for (i in 0..2) {
                    val al = pt(0.28f + i * 0.22f, 0.78f)
                    rotate(degrees = midAngle + i * 32f, pivot = al) {
                        drawOval(Color(0xFFFEF3C7), topLeft = Offset(al.x - rx * 0.07f, al.y - rx * 0.03f), size = Size(rx * 0.14f, rx * 0.06f))
                    }
                }
                return true
            }
            SignatureLook.ATLAS_FIG_THYME -> {
                // Wildflower honey spiral + quartered purple-ruby figs + fresh green thyme leaves
                drawArc(
                    color = Color(0xFFD97706).copy(alpha = 0.78f),
                    startAngle = startAngle + 8f,
                    sweepAngle = sweepAngle - 16f,
                    useCenter = false,
                    topLeft = Offset(center.x - rx * 0.70f, topCy - ry * 0.70f),
                    size = Size(rx * 1.40f, ry * 1.40f),
                    style = Stroke(width = (rx * 0.052f).coerceAtLeast(1.3f), cap = StrokeCap.Round)
                )
                val fig = pt(0.46f, 0.54f)
                drawCircle(Color(0xFF581C87), radius = rx * 0.145f, center = fig)
                drawCircle(Color(0xFFBE185D), radius = rx * 0.098f, center = fig)
                drawCircle(Color(0xFFFDE68A), radius = rx * 0.034f, center = fig)
                val thyme = pt(0.68f, 0.68f)
                rotate(degrees = midAngle - 20f, pivot = thyme) {
                    drawOval(Color(0xFF15803D), topLeft = Offset(thyme.x - rx * 0.115f, thyme.y - rx * 0.036f), size = Size(rx * 0.23f, rx * 0.072f))
                }
                return true
            }
            SignatureLook.PEPPERMINT_CRISP_FRIDGE -> {
                // Snowy cream billows heavily speckled with sparkling aqua-turquoise peppermint crisp shards & dark cocoa
                with(PieSculptPrimitives) {
                    draw3DMeringueBillows(
                        center, rx, ry, topCy, startAngle, sweepAngle,
                        Color(0xFFFFF8EB), Color(0xFFE7DFD5), torchedColor = null, denseCover = false
                    )
                }
                for (i in 0..4) {
                    val m = pt(0.24f + i * 0.13f, if (i % 2 == 0) 0.42f else 0.70f)
                    drawRect(Color(0xFF2DD4BF), topLeft = m - Offset(rx * 0.052f, rx * 0.052f), size = Size(rx * 0.104f, rx * 0.104f))
                }
                return true
            }
            SignatureLook.NIGERIAN_HIBISCUS_WEAVE -> {
                // Sculpted 5-petal flaky pastry flowers + diced sunny pineapple cubes over deep hibiscus jam
                with(PieSculptPrimitives) {
                    drawFlowerCutoutJamTop(
                        center, rx, ry, topCy, startAngle, sweepAngle,
                        crustWarm, crustDark, Color(0xFFE11D48), Color(0xFFFEF08A)
                    )
                }
                return true
            }
            SignatureLook.ETHIOPIAN_DATE_SESAME -> {
                // Deep mahogany spiced teff-honey crust with sticky starburst date glaze & toasted white sesame rim
                val core = pt(0.50f, 0.54f)
                for (k in 0..2) {
                    val a = (midAngle + k * 60f) * DEG_TO_RAD
                    drawLine(
                        Color(0xFF3E1806),
                        core - Offset(cos(a) * rx * 0.20f, sin(a) * rx * 0.20f),
                        core + Offset(cos(a) * rx * 0.20f, sin(a) * rx * 0.20f),
                        strokeWidth = (rx * 0.075f).coerceAtLeast(1.8f),
                        cap = StrokeCap.Round
                    )
                }
                for (i in 0..4) {
                    drawCircle(Color(0xFFFEF3C7), radius = rx * 0.032f, center = pt(0.24f + i * 0.13f, 0.78f))
                }
                return true
            }
            SignatureLook.ZGOUGOU_HAZELNUT_CREAM -> {
                // Smoky taupe pine-nut pudding framing snowy vanilla custard dome + whole toasted hazelnuts
                drawCircle(Color(0xFFFFFBEB), radius = rx * 0.24f, center = pt(0.50f, 0.54f))
                for (i in 0..2) {
                    val h = pt(0.34f + i * 0.16f, if (i == 1) 0.44f else 0.64f)
                    drawCircle(Color(0xFF78350F), radius = rx * 0.078f, center = h)
                    drawCircle(Color(0xFFD99A4E), radius = rx * 0.042f, center = h - Offset(rx * 0.014f, rx * 0.014f))
                }
                return true
            }
            SignatureLook.SHIRIN_POMEGRANATE_ARILS -> {
                // Packed glistening jewel-ruby & crimson pomegranate arils blanketing golden saffron custard + pistachios
                val pAngs = floatArrayOf(0.26f, 0.50f, 0.74f, 0.36f, 0.64f, 0.44f, 0.58f, 0.50f)
                val pRads = floatArrayOf(0.56f, 0.36f, 0.56f, 0.72f, 0.72f, 0.54f, 0.56f, 0.74f)
                for (i in pAngs.indices) {
                    val a = pt(pAngs[i], pRads[i])
                    drawCircle(Color(0xFF881337), radius = rx * 0.088f, center = a)
                    drawCircle(Color(0xFFF43F5E), radius = rx * 0.056f, center = a - Offset(rx * 0.015f, rx * 0.015f))
                    drawCircle(Color.White.copy(alpha = 0.65f), radius = rx * 0.02f, center = a - Offset(rx * 0.03f, rx * 0.03f))
                }
                drawCircle(Color(0xFF16A34A), radius = rx * 0.052f, center = pt(0.50f, 0.62f))
                return true
            }
            else -> return false
        }
    }
}
