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
import com.example.game.CakeFlavor
import com.example.game.SignatureLook
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal object GlobalPieSignatureRendererEuAm {
    private const val DEG_TO_RAD = (PI / 180.0).toFloat()

    fun DrawScope.drawGlobalPieTopEuAm(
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
        val midRad = midAngle * DEG_TO_RAD

        fun pt(angFrac: Float, radFrac: Float): Offset {
            val r = (startAngle + sweepAngle * angFrac) * DEG_TO_RAD
            return Offset(center.x + rx * radFrac * cos(r), topCy + ry * radFrac * sin(r))
        }

        when (flavor.signatureLook) {
            // Europe & British Isles (24)
            SignatureLook.TREACLE_CRUMB_LATTICE -> {
                // Toasted caramelized breadcrumb sparkle + delicate lacy pastry scroll + fresh lemon slice
                for (i in 0..8) {
                    val c = pt(0.18f + (i % 5) * 0.16f, 0.34f + (i / 5) * 0.32f + (i % 2) * 0.08f)
                    drawCircle(if (i % 2 == 0) Color(0xFFFEF3C7) else Color(0xFF92400E), radius = rx * 0.032f, center = c)
                }
                with(PieSculptPrimitives) {
                    buildWedgeClip(clipPathScratch, center, rx * 0.94f, ry * 0.94f, topCy, startAngle, sweepAngle)
                }
                val ribW = (rx * 0.055f).coerceAtLeast(1.4f)
                clipPath(clipPathScratch) {
                    val pA = pt(0.15f, 0.28f)
                    val pB = pt(0.85f, 0.82f)
                    val pC = pt(0.85f, 0.28f)
                    val pD = pt(0.15f, 0.82f)
                    drawLine(crustDark, pA, pB, strokeWidth = ribW * 1.25f, cap = StrokeCap.Round)
                    drawLine(crustWarm, pA, pB, strokeWidth = ribW, cap = StrokeCap.Round)
                    drawLine(crustDark, pC, pD, strokeWidth = ribW * 1.25f, cap = StrokeCap.Round)
                    drawLine(crustWarm, pC, pD, strokeWidth = ribW, cap = StrokeCap.Round)
                }
                val lemon = pt(0.50f, 0.54f)
                drawCircle(Color(0xFFFACC15), radius = rx * 0.13f, center = lemon)
                drawCircle(Color(0xFFFEF9C3), radius = rx * 0.095f, center = lemon)
                return true
            }
            SignatureLook.BAKEWELL_FONDANT_CHERRY -> {
                // Crisp snowy fondant with ruby feathered chevron strokes + toasted almond flakes + glacé cherry
                for (row in 0..2) {
                    val rF = 0.36f + row * 0.20f
                    val pL = pt(0.16f, rF - 0.06f)
                    val pM = pt(0.50f, rF + 0.06f)
                    val pR = pt(0.84f, rF - 0.06f)
                    val w = (rx * 0.038f).coerceAtLeast(1.2f)
                    drawLine(Color(0xFFBE123C), pL, pM, strokeWidth = w, cap = StrokeCap.Round)
                    drawLine(Color(0xFFBE123C), pM, pR, strokeWidth = w, cap = StrokeCap.Round)
                }
                for (i in 0..2) {
                    val al = pt(0.24f + i * 0.26f, 0.78f)
                    rotate(degrees = midAngle + i * 35f, pivot = al) {
                        drawOval(Color(0xFFF3D4A0), topLeft = Offset(al.x - rx * 0.08f, al.y - rx * 0.032f), size = Size(rx * 0.16f, rx * 0.064f))
                    }
                }
                val cherry = pt(0.50f, 0.56f)
                drawCircle(Color(0xFF9F1239), radius = rx * 0.135f, center = cherry)
                drawCircle(Color(0xFFEF4444), radius = rx * 0.095f, center = cherry - Offset(rx * 0.015f, rx * 0.015f))
                drawCircle(Color.White.copy(alpha = 0.7f), radius = rx * 0.025f, center = cherry - Offset(rx * 0.04f, rx * 0.04f))
                return true
            }
            SignatureLook.BANBURY_SUGAR_DOME -> {
                // Crisp diamond-scored flaky puff dome dusted in coarse glistening pearl sugar crystals
                with(PieSculptPrimitives) {
                    drawDiamondPuffScoreAndSugar(center, rx, ry, topCy, startAngle, sweepAngle, crustDark, crustWarm, clipPathScratch, sugarCrystals = true)
                }
                return true
            }
            SignatureLook.RHUBARB_STRAWBERRY_WEAVE -> {
                // Braided over-under wide golden strips framing plump halved ruby strawberries & pink rhubarb sticks
                with(PieSculptPrimitives) {
                    drawTrueOverUnderLattice(
                        center, rx, ry, topCy, startAngle, sweepAngle,
                        crustBase, crustWarm, crustDark,
                        Color(0xFFE11D48), Color(0xFFFFE4E6), clipPathScratch, barScale = 1.12f
                    )
                }
                val berry = pt(0.50f, 0.52f)
                drawCircle(Color(0xFF9F1239), radius = rx * 0.105f, center = berry)
                drawCircle(Color(0xFFFB7185), radius = rx * 0.065f, center = berry - Offset(rx * 0.015f, rx * 0.015f))
                return true
            }
            SignatureLook.TARTE_TATIN_SPIRAL -> {
                // Deep caramelized dark-amber apple rosettes + cool white crème fraîche quenelle
                with(PieSculptPrimitives) {
                    draw3DShingledFruitPetals(
                        center, rx, ry, topCy, startAngle, sweepAngle,
                        Color(0xFFB45309), Color(0xFF451A03), Color(0xFFFEF08A), clipPathScratch, rows = 2, elongated = true
                    )
                }
                val q = pt(0.50f, 0.56f)
                rotate(degrees = midAngle + 20f, pivot = q) {
                    drawOval(Color(0xFFE7DFD5), topLeft = Offset(q.x - rx * 0.15f, q.y - rx * 0.085f + 2f), size = Size(rx * 0.30f, rx * 0.17f))
                    drawOval(Color(0xFFFFFBEB), topLeft = Offset(q.x - rx * 0.14f, q.y - rx * 0.08f), size = Size(rx * 0.28f, rx * 0.16f))
                }
                return true
            }
            SignatureLook.NORMAN_APPLE_ROSETTE -> {
                // Dense fanned thin pale orchard apple crescents with rosy apple skin edge
                with(PieSculptPrimitives) {
                    draw3DShingledFruitPetals(
                        center, rx, ry, topCy, startAngle, sweepAngle,
                        Color(0xFFFEF3C7), Color(0xFFDC2626), Color.White, clipPathScratch, rows = 2, elongated = true
                    )
                }
                return true
            }
            SignatureLook.LYON_PINK_PRALINE -> {
                // Faceted glossy ruby-rose caramelized sugar praline jewel boulders blanketing carmine cream
                with(PieSculptPrimitives) {
                    draw3DStreuselCobbles(
                        center, rx, ry, topCy, startAngle, sweepAngle,
                        Color(0xFFFB7185), Color(0xFFFFF1F2), Color(0xFF881337),
                        Color(0xFFE11D48), clipPathScratch
                    )
                }
                return true
            }
            SignatureLook.MIRABELLE_PLUM_CROWN -> {
                // Rounded juicy golden mirabelle plum halves with sunny orange freckled blush
                with(PieSculptPrimitives) {
                    draw3DShingledFruitPetals(
                        center, rx, ry, topCy, startAngle, sweepAngle,
                        Color(0xFFFDE047), Color(0xFFEA580C), Color(0xFFFFFBEB), clipPathScratch, rows = 2, elongated = false
                    )
                }
                return true
            }
            SignatureLook.GANACHE_MALDON_GOLD -> {
                // Mirror Valrhona dark ganache + diagonal dark chocolate quenelle + asymmetric gold-leaf foil + diamond salt
                val q = pt(0.50f, 0.50f)
                rotate(degrees = midAngle + 28f, pivot = q) {
                    drawOval(Color(0xFF3E2218), topLeft = Offset(q.x - rx * 0.20f, q.y - rx * 0.075f), size = Size(rx * 0.40f, rx * 0.15f))
                    drawLine(Color(0xFF6B3A26), Offset(q.x - rx * 0.14f, q.y - rx * 0.02f), Offset(q.x + rx * 0.14f, q.y - rx * 0.02f), strokeWidth = 1.6f, cap = StrokeCap.Round)
                }
                val gold = pt(0.36f, 0.66f)
                rotate(degrees = midAngle - 18f, pivot = gold) {
                    drawRect(Color(0xFFFACC15), topLeft = gold - Offset(rx * 0.08f, rx * 0.035f), size = Size(rx * 0.16f, rx * 0.07f))
                }
                for (i in 0..3) {
                    val s = pt(0.32f + i * 0.14f, if (i % 2 == 0) 0.72f else 0.34f)
                    drawRect(Color.White.copy(alpha = 0.9f), topLeft = s, size = Size(rx * 0.036f, rx * 0.036f))
                }
                return true
            }
            SignatureLook.TORTA_NONNA_PINENUT -> {
                // Golden eggwashed dome blanketed in toasted pine nuts + snowy powdered sugar rim ring
                drawArc(
                    color = Color.White.copy(alpha = 0.88f),
                    startAngle = startAngle + 5f,
                    sweepAngle = sweepAngle - 10f,
                    useCenter = false,
                    topLeft = Offset(center.x - rx * 0.78f, topCy - ry * 0.78f),
                    size = Size(rx * 1.56f, ry * 1.56f),
                    style = Stroke(width = (rx * 0.095f).coerceAtLeast(2.0f), cap = StrokeCap.Round)
                )
                val pAngles = floatArrayOf(0.50f, 0.28f, 0.72f, 0.38f, 0.62f, 0.44f, 0.58f)
                val pRadii = floatArrayOf(0.38f, 0.56f, 0.56f, 0.72f, 0.72f, 0.54f, 0.62f)
                for (i in pAngles.indices) {
                    val p = pt(pAngles[i], pRadii[i])
                    rotate(degrees = midAngle + (i - 3) * 28f, pivot = p) {
                        drawOval(Color(0xFFB45309), topLeft = Offset(p.x - rx * 0.09f, p.y - rx * 0.042f), size = Size(rx * 0.18f, rx * 0.084f))
                        drawOval(Color(0xFFFEF9C3), topLeft = Offset(p.x - rx * 0.075f, p.y - rx * 0.030f), size = Size(rx * 0.15f, rx * 0.060f))
                    }
                }
                return true
            }
            SignatureLook.APRICOT_CROSTATA_BARS -> {
                // Glossy halved orange apricots + 3 sculpted wavy Tuscan crostata ribbon bars
                with(PieSculptPrimitives) {
                    draw3DShingledFruitPetals(
                        center, rx, ry, topCy, startAngle, sweepAngle,
                        Color(0xFFFB923C), Color(0xFFC2410C), Color(0xFFFFEDD5), clipPathScratch, rows = 1, elongated = false
                    )
                    drawChevronLatticeStrips(center, rx, ry, topCy, startAngle, sweepAngle, crustBase, crustWarm, crustDark, clipPathScratch)
                }
                return true
            }
            SignatureLook.PASTICCIOTTO_AMARENA -> {
                // Glossy rich mahogany eggwashed Pugliese dome with radial brush shine + embossed Lecce crest + rim sugar
                drawArc(
                    color = Color(0xFFFEF9C3).copy(alpha = 0.62f),
                    startAngle = startAngle + 8f,
                    sweepAngle = sweepAngle * 0.50f,
                    useCenter = false,
                    topLeft = Offset(center.x - rx * 0.74f, topCy - ry * 0.74f),
                    size = Size(rx * 1.48f, ry * 1.48f),
                    style = Stroke(width = (rx * 0.065f).coerceAtLeast(1.5f), cap = StrokeCap.Round)
                )
                val seal = pt(0.50f, 0.54f)
                rotate(degrees = midAngle + 90f, pivot = seal) {
                    drawOval(Color(0xFF78350F), topLeft = Offset(seal.x - rx * 0.16f, seal.y - rx * 0.10f), size = Size(rx * 0.32f, rx * 0.20f))
                    drawOval(Color(0xFFE5A952), topLeft = Offset(seal.x - rx * 0.12f, seal.y - rx * 0.07f), size = Size(rx * 0.24f, rx * 0.14f))
                }
                return true
            }
            SignatureLook.CAPRI_RICOTTA_CITRON -> {
                // Sculpted golden baked ricotta peaks + vivid green-and-yellow candied Amalfi citron curls
                with(PieSculptPrimitives) {
                    draw3DMeringueBillows(
                        center, rx, ry, topCy, startAngle, sweepAngle,
                        Color(0xFFFFFBEB), Color(0xFFE5C158), torchedColor = Color(0xFFD97706), denseCover = false
                    )
                }
                val cit = pt(0.50f, 0.62f)
                drawCircle(Color(0xFF65A30D), radius = rx * 0.12f, center = cit)
                drawCircle(Color(0xFFFACC15), radius = rx * 0.088f, center = cit)
                return true
            }
            SignatureLook.SANTIAGO_CROSS_ALMOND -> {
                // Crisp Cross of Santiago silhouette stenciled onto snowy sugar + roasted Marcona almond rim
                val crossC = pt(0.50f, 0.52f)
                drawLine(Color(0xFFD97706), crossC - Offset(0f, rx * 0.19f), crossC + Offset(0f, rx * 0.19f), strokeWidth = (rx * 0.072f).coerceAtLeast(1.9f), cap = StrokeCap.Round)
                drawLine(Color(0xFFD97706), crossC - Offset(rx * 0.14f, rx * 0.05f), crossC + Offset(rx * 0.14f, -rx * 0.05f), strokeWidth = (rx * 0.072f).coerceAtLeast(1.9f), cap = StrokeCap.Round)
                for (i in 0..3) {
                    val a = pt(0.22f + i * 0.185f, 0.78f)
                    rotate(degrees = midAngle + i * 32f, pivot = a) {
                        drawOval(Color(0xFFC2823D), topLeft = Offset(a.x - rx * 0.075f, a.y - rx * 0.036f), size = Size(rx * 0.15f, rx * 0.072f))
                    }
                }
                return true
            }
            SignatureLook.LINZER_HAZELNUT_WEAVE -> {
                // Dark spiced hazelnut fine 45° lattice over deep redcurrant preserves + blanched almond slices & snow rim
                with(PieSculptPrimitives) {
                    drawTrueOverUnderLattice(
                        center, rx, ry, topCy, startAngle, sweepAngle,
                        Color(0xFF8D5524), Color(0xFFB4783A), Color(0xFF451A03),
                        Color(0xFF701A32), Color(0xFFFDA4AF), clipPathScratch, barScale = 0.78f, sugarSparkle = false
                    )
                }
                for (i in 0..2) {
                    val al = pt(0.28f + i * 0.22f, 0.78f)
                    rotate(degrees = midAngle + i * 35f, pivot = al) {
                        drawOval(Color(0xFFFEF3C7), topLeft = Offset(al.x - rx * 0.072f, al.y - rx * 0.030f), size = Size(rx * 0.144f, rx * 0.060f))
                    }
                }
                return true
            }
            SignatureLook.VIENNESE_STRUDEL_LAYERS -> {
                // Rolled crispy golden phyllo-strudel pastry pleats + snowy powdered sugar drift + rum-soaked raisins
                with(PieSculptPrimitives) {
                    draw3DPhylloCrinkles(
                        center, rx, ry, topCy, startAngle, sweepAngle,
                        Color(0xFFE5AC5D), Color(0xFFC88236), Color(0xFF78350F), clipPathScratch, sugarDust = true
                    )
                }
                for (i in 0..2) {
                    drawCircle(Color(0xFF451A03), radius = rx * 0.055f, center = pt(0.32f + i * 0.18f, 0.56f))
                }
                return true
            }
            SignatureLook.ENGADIN_WALNUT_STAMP -> {
                // Dark Alpine Swiss crust with radial flower stamp & sculpted toasted caramelized walnut cluster
                for (rFrac in floatArrayOf(0.40f, 0.64f, 0.82f)) {
                    drawArc(
                        color = Color(0xFF451A03).copy(alpha = 0.65f),
                        startAngle = startAngle + 5f,
                        sweepAngle = sweepAngle - 10f,
                        useCenter = false,
                        topLeft = Offset(center.x - rx * rFrac, topCy - ry * rFrac),
                        size = Size(rx * 2f * rFrac, ry * 2f * rFrac),
                        style = Stroke(width = (rx * 0.038f).coerceAtLeast(1.1f))
                    )
                }
                val w = pt(0.50f, 0.54f)
                for (k in 0..1) {
                    val off = if (k == 0) -rx * 0.06f else rx * 0.06f
                    drawOval(Color(0xFF3E1804), topLeft = Offset(w.x + off - rx * 0.09f, w.y - rx * 0.10f), size = Size(rx * 0.18f, rx * 0.20f))
                    drawOval(Color(0xFFD99A4E), topLeft = Offset(w.x + off - rx * 0.06f, w.y - rx * 0.07f), size = Size(rx * 0.12f, rx * 0.14f))
                }
                return true
            }
            SignatureLook.DUTCH_APPELTAART_GRID -> {
                // Thick rustic Dutch lattice bars framing chunky cinnamon apples & a tall snowy Chantilly cream crown
                with(PieSculptPrimitives) {
                    drawTrueOverUnderLattice(
                        center, rx, ry, topCy, startAngle, sweepAngle,
                        crustBase, crustWarm, crustDark,
                        Color(0xFFC2410C), Color(0xFFFEF3C7), clipPathScratch, barScale = 1.25f
                    )
                    draw3DMeringueBillows(
                        center, rx, ry, topCy, startAngle, sweepAngle,
                        Color(0xFFFFFBF2), Color(0xFFE7DFD5), torchedColor = null, denseCover = false
                    )
                }
                return true
            }
            SignatureLook.LIMBURG_RICE_COCOA -> {
                // Grainy vanilla rice-pudding dome with caramelized perimeter + piped white cream pearls & curved chocolate shard
                for (i in 0..6) {
                    drawCircle(Color.White.copy(alpha = 0.90f), radius = rx * 0.032f, center = pt(0.24f + (i % 4) * 0.16f, 0.36f + (i / 4) * 0.26f))
                }
                drawCircle(Color(0xFFFFFBF2), radius = rx * 0.14f, center = pt(0.50f, 0.56f))
                val curl = pt(0.50f, 0.52f)
                rotate(degrees = midAngle + 35f, pivot = curl) {
                    drawOval(Color(0xFF3E1C0B), topLeft = Offset(curl.x - rx * 0.15f, curl.y - rx * 0.048f), size = Size(rx * 0.30f, rx * 0.096f))
                }
                return true
            }
            SignatureLook.SWEDISH_SMULPAJ_CRUMBLE -> {
                // Dense chunky toasted golden oat-butter streusel cobbles over bubbling indigo Arctic bilberries
                with(PieSculptPrimitives) {
                    draw3DStreuselCobbles(
                        center, rx, ry, topCy, startAngle, sweepAngle,
                        Color(0xFFD9A25F), Color(0xFFFEF3C7), Color(0xFF78350F),
                        Color(0xFF312E81), clipPathScratch
                    )
                }
                return true
            }
            SignatureLook.DANISH_RASPBERRY_PEARLS -> {
                // Glossy bubblegum-pink royal icing blanketed with rainbow nonpareils & red raspberry centerpiece
                val cols = arrayOf(Color.White, Color(0xFFF43F5E), Color(0xFF38BDF8), Color(0xFFFACC15), Color(0xFF4ADE80), Color.White, Color(0xFFA855F7))
                for (i in cols.indices) {
                    drawCircle(cols[i], radius = rx * 0.038f, center = pt(0.20f + i * 0.10f, if (i % 2 == 0) 0.38f else 0.72f))
                }
                val r = pt(0.50f, 0.56f)
                drawCircle(Color(0xFF9F1239), radius = rx * 0.115f, center = r)
                drawCircle(Color(0xFFF43F5E), radius = rx * 0.075f, center = r)
                return true
            }
            SignatureLook.POLISH_SZARLOTKA_CLOUD -> {
                // Tall sculpted snowy meringue billows studded with baked golden shortcrust crumble chunks
                with(PieSculptPrimitives) {
                    draw3DMeringueBillows(
                        center, rx, ry, topCy, startAngle, sweepAngle,
                        Color.White, Color(0xFFE7DFD5), torchedColor = null, denseCover = true
                    )
                }
                for (i in 0..3) {
                    drawCircle(Color(0xFFD99A4E), radius = rx * 0.068f, center = pt(0.26f + i * 0.16f, if (i % 2 == 0) 0.42f else 0.74f))
                }
                return true
            }
            SignatureLook.GALAKTOBOUREKO_PHYLLO -> {
                // Crispy lemon-honey glazed layered phyllo waves + emerald crushed pistachios
                with(PieSculptPrimitives) {
                    draw3DPhylloCrinkles(
                        center, rx, ry, topCy, startAngle, sweepAngle,
                        Color(0xFFFEF08A), Color(0xFFFBBF24), Color(0xFFB45309), clipPathScratch, sugarDust = false
                    )
                }
                for (i in 0..2) {
                    drawCircle(Color(0xFF15803D), radius = rx * 0.065f, center = pt(0.32f + i * 0.18f, 0.64f))
                }
                return true
            }
            SignatureLook.BOUGATSA_CINNAMON_DUST -> {
                // Flaky buttered phyllo pleats dusted half in snowy sugar + 3 vertical cinnamon stripes (no X!)
                with(PieSculptPrimitives) {
                    draw3DPhylloCrinkles(
                        center, rx, ry, topCy, startAngle, sweepAngle,
                        Color(0xFFFEF3C7), Color(0xFFE5B576), Color(0xFFB4783A), clipPathScratch, sugarDust = true
                    )
                }
                val ribW = (rx * 0.065f).coerceAtLeast(1.6f)
                for (i in -1..1) {
                    val f = 0.50f + i * 0.16f
                    drawLine(Color(0xFF9A3412).copy(alpha = 0.88f), pt(f, 0.28f), pt(f, 0.82f), strokeWidth = ribW, cap = StrokeCap.Round)
                }
                return true
            }

            // North America, Caribbean & Latin America (21)
            SignatureLook.GEORGIA_PEACH_LATTICE -> {
                // Lush blushed 3D peach moons peeking beneath bold golden chevron herringbone pastry strips
                with(PieSculptPrimitives) {
                    draw3DShingledFruitPetals(
                        center, rx, ry, topCy, startAngle, sweepAngle,
                        Color(0xFFFDBA74), Color(0xFFEA580C), Color(0xFFFFEDD5), clipPathScratch, rows = 1, elongated = true
                    )
                    drawChevronLatticeStrips(center, rx, ry, topCy, startAngle, sweepAngle, crustBase, crustWarm, crustDark, clipPathScratch)
                }
                return true
            }
            SignatureLook.MARIONBERRY_DEEP_WEAVE -> {
                // Deep purple-black marionberries framed by sculpted pastry leaves & central medallion wreath
                with(PieSculptPrimitives) {
                    drawLeafCutoutWreath(
                        center, rx, ry, topCy, startAngle, sweepAngle,
                        crustBase, crustWarm, crustDark, Color(0xFF2E1065), Color(0xFFC084FC)
                    )
                }
                return true
            }
            SignatureLook.BOSTON_CUSTARD_MIRROR -> {
                // Bright yellow pastry-cream rim halo with glossy dark chocolate ganache dripping inward + cream pearl
                drawArc(
                    color = Color(0xFF2B140D),
                    startAngle = startAngle + 3f,
                    sweepAngle = sweepAngle - 6f,
                    useCenter = true,
                    topLeft = Offset(center.x - rx * 0.68f, topCy - ry * 0.68f),
                    size = Size(rx * 1.36f, ry * 1.36f)
                )
                for (i in 0..2) {
                    drawCircle(Color(0xFF2B140D), radius = rx * 0.08f, center = pt(0.30f + i * 0.20f, 0.72f))
                }
                drawCircle(Color(0xFFFEF3C7), radius = rx * 0.11f, center = pt(0.50f, 0.50f))
                return true
            }
            SignatureLook.MISSISSIPPI_MUD_CRUNCH -> {
                // Deep espresso fudge pie crowned with billowing marshmallow cream & dark Oreo cookie rubble
                with(PieSculptPrimitives) {
                    draw3DMeringueBillows(
                        center, rx, ry, topCy, startAngle, sweepAngle,
                        Color(0xFFFFFBEB), Color(0xFFE7DFD5), torchedColor = null, denseCover = false
                    )
                }
                for (i in 0..4) {
                    drawRect(Color(0xFF0F0705), topLeft = pt(0.22f + i * 0.14f, if (i % 2 == 0) 0.40f else 0.76f) - Offset(rx * 0.04f, rx * 0.04f), size = Size(rx * 0.08f, rx * 0.08f))
                }
                return true
            }
            SignatureLook.BANANA_WAFER_MERINGUE -> {
                // Shingled yellow banana coin rings circling tall snowy meringue peaks & golden wafer crumble
                with(PieSculptPrimitives) {
                    draw3DShingledFruitPetals(
                        center, rx, ry, topCy, startAngle, sweepAngle,
                        Color(0xFFFEF08A), Color(0xFFCA8A04), Color.White, clipPathScratch, rows = 1, elongated = false
                    )
                    draw3DMeringueBillows(
                        center, rx, ry, topCy, startAngle, sweepAngle,
                        Color.White, Color(0xFFF3E5AB), torchedColor = Color(0xFFD97706), denseCover = false
                    )
                }
                return true
            }
            SignatureLook.COCONUT_SHAVINGS_DOME -> {
                // Towering coconut cream bellows covered in tangled crispy brown & snowy toasted coconut shreds
                with(PieSculptPrimitives) {
                    draw3DMeringueBillows(
                        center, rx, ry, topCy, startAngle, sweepAngle,
                        Color.White, Color(0xFFF5ECE0), torchedColor = null, denseCover = true
                    )
                }
                for (i in 0..5) {
                    val s = pt(0.22f + i * 0.115f, if (i % 2 == 0) 0.42f else 0.72f)
                    rotate(degrees = midAngle + i * 38f, pivot = s) {
                        drawOval(Color(0xFFB45309), topLeft = Offset(s.x - rx * 0.105f, s.y - rx * 0.032f), size = Size(rx * 0.21f, rx * 0.064f))
                    }
                }
                return true
            }
            SignatureLook.BUCKEYE_PEANUT_SWIRL -> {
                // Smooth tan peanut-butter mousse half-dipped in glossy dark fudge crescent + split roasted peanuts
                drawArc(
                    color = Color(0xFF1F0D04),
                    startAngle = startAngle + 4f,
                    sweepAngle = sweepAngle - 8f,
                    useCenter = false,
                    topLeft = Offset(center.x - rx * 0.78f, topCy - ry * 0.78f),
                    size = Size(rx * 1.56f, ry * 1.56f),
                    style = Stroke(width = (rx * 0.18f).coerceAtLeast(3.8f), cap = StrokeCap.Round)
                )
                for (i in 0..2) {
                    val pn = pt(0.32f + i * 0.18f, if (i == 1) 0.44f else 0.58f)
                    rotate(degrees = midAngle + i * 32f, pivot = pn) {
                        drawOval(Color(0xFFB46924), topLeft = Offset(pn.x - rx * 0.085f, pn.y - rx * 0.048f), size = Size(rx * 0.17f, rx * 0.096f))
                        drawOval(Color(0xFFFDE68A), topLeft = Offset(pn.x - rx * 0.062f, pn.y - rx * 0.030f), size = Size(rx * 0.124f, rx * 0.060f))
                    }
                }
                return true
            }
            SignatureLook.PRAIRIE_RHUBARB_CUSTARD -> {
                // Pale baked prairie custard inlaid with diagonal pink-to-celery-green rhubarb batons
                for (i in 0..3) {
                    val r = pt(0.24f + i * 0.17f, 0.56f)
                    rotate(degrees = startAngle + sweepAngle * (0.24f + i * 0.17f) + 75f, pivot = r) {
                        drawOval(Color(0xFF65A30D), topLeft = Offset(r.x - rx * 0.18f, r.y - rx * 0.055f), size = Size(rx * 0.36f, rx * 0.11f))
                        drawOval(Color(0xFFE11D48), topLeft = Offset(r.x - rx * 0.12f, r.y - rx * 0.045f), size = Size(rx * 0.24f, rx * 0.09f))
                    }
                }
                return true
            }
            SignatureLook.QUEBEC_MAPLE_CRACKLE -> {
                // Dark caramelized maple cream with crisp sugar-crackle veins & amber maple caramel shard
                drawLine(Color(0xFF451A03).copy(alpha = 0.72f), pt(0.26f, 0.36f), pt(0.74f, 0.74f), strokeWidth = (rx * 0.036f).coerceAtLeast(1.1f))
                drawLine(Color(0xFFFEF3C7).copy(alpha = 0.65f), pt(0.68f, 0.34f), pt(0.32f, 0.76f), strokeWidth = (rx * 0.028f).coerceAtLeast(1f))
                val shard = pt(0.50f, 0.54f)
                rotate(degrees = midAngle + 25f, pivot = shard) {
                    drawRect(Color(0xFFD97706), topLeft = shard - Offset(rx * 0.12f, rx * 0.09f), size = Size(rx * 0.24f, rx * 0.18f))
                    drawRect(Color(0xFFFEF3C7).copy(alpha = 0.65f), topLeft = shard - Offset(rx * 0.08f, rx * 0.05f), size = Size(rx * 0.10f, rx * 0.06f))
                }
                return true
            }
            SignatureLook.SASKATOON_LEAF_DOME -> {
                // Roasted deep-gold dome crust with sculpted pastry berry leaves & royal purple Saskatoon compote
                with(PieSculptPrimitives) {
                    drawLeafCutoutWreath(
                        center, rx, ry, topCy, startAngle, sweepAngle,
                        crustBase, crustWarm, crustDark, Color(0xFF581C87), Color(0xFFE9D5FF)
                    )
                }
                return true
            }
            SignatureLook.MEXICAN_ELOTE_GOLD -> {
                // Radial rows of plump glistening yellow sweet-corn kernels + smoky charred grill marks + crema arc
                drawArc(
                    color = Color(0xFFFFFBEB).copy(alpha = 0.88f),
                    startAngle = startAngle + 8f,
                    sweepAngle = sweepAngle - 16f,
                    useCenter = false,
                    topLeft = Offset(center.x - rx * 0.72f, topCy - ry * 0.72f),
                    size = Size(rx * 1.44f, ry * 1.44f),
                    style = Stroke(width = (rx * 0.052f).coerceAtLeast(1.4f), cap = StrokeCap.Round)
                )
                for (row in 0..1) {
                    for (col in 0..3) {
                        val k = pt(0.24f + col * 0.17f, 0.42f + row * 0.24f)
                        drawCircle(Color(0xFF9A3412), radius = rx * 0.062f, center = k)
                        drawCircle(Color(0xFFFEF08A), radius = rx * 0.048f, center = k - Offset(0f, rx * 0.01f))
                    }
                }
                return true
            }
            SignatureLook.GUAYABA_LIME_CREAM -> {
                // Pastel blush guava mousse in graham crust + sliced green-skinned pink guavas
                for (i in 0..2) {
                    val g = pt(0.28f + i * 0.22f, if (i == 1) 0.44f else 0.68f)
                    drawCircle(Color(0xFF4D7C0F), radius = rx * 0.115f, center = g)
                    drawCircle(Color(0xFFFB7185), radius = rx * 0.088f, center = g)
                    drawCircle(Color(0xFFFEF08A), radius = rx * 0.025f, center = g)
                }
                return true
            }
            SignatureLook.CARLOTA_MARIA_LIME -> {
                // Overlapping thin translucent fresh green lime wheels + crushed Maria biscuit crumbs
                for (i in 0..2) {
                    val l = pt(0.32f + i * 0.18f, if (i == 1) 0.44f else 0.64f)
                    drawCircle(Color(0xFF3F6212), radius = rx * 0.115f, center = l)
                    drawCircle(Color(0xFFBEF264), radius = rx * 0.085f, center = l)
                }
                for (i in 0..3) {
                    drawCircle(Color(0xFFE5C487), radius = rx * 0.040f, center = pt(0.24f + i * 0.17f, 0.78f))
                }
                return true
            }
            SignatureLook.CUBAN_GUAVA_PUFF -> {
                // Flaky caramelized puff pastry split diagonally wide to expose twin ruby guava & white cream cheese halves
                with(PieSculptPrimitives) {
                    buildWedgeClip(clipPathScratch, center, rx * 0.90f, ry * 0.90f, topCy, startAngle, sweepAngle)
                }
                clipPath(clipPathScratch) {
                    drawArc(
                        color = Color(0xFFE11D48),
                        startAngle = startAngle + 8f,
                        sweepAngle = sweepAngle * 0.44f,
                        useCenter = true,
                        topLeft = Offset(center.x - rx * 0.72f, topCy - ry * 0.72f),
                        size = Size(rx * 1.44f, ry * 1.44f)
                    )
                    drawArc(
                        color = Color.White,
                        startAngle = startAngle + sweepAngle * 0.50f,
                        sweepAngle = sweepAngle * 0.42f,
                        useCenter = true,
                        topLeft = Offset(center.x - rx * 0.72f, topCy - ry * 0.72f),
                        size = Size(rx * 1.44f, ry * 1.44f)
                    )
                }
                return true
            }
            SignatureLook.JAMAICAN_GIZZADA_SPICE -> {
                // Hand-pinched high crust filled with deeply spiced brown-sugar nutmeg grated coconut clusters
                with(PieSculptPrimitives) {
                    draw3DStreuselCobbles(
                        center, rx, ry, topCy, startAngle, sweepAngle,
                        Color(0xFFB45309), Color(0xFFFDE68A), Color(0xFF451A03),
                        Color(0xFF78350F), clipPathScratch
                    )
                }
                return true
            }
            SignatureLook.COCO_FLAN_CARAMEL -> {
                // Dark glossy burnt-sugar caramel mirror pool topped with long crisp snowy coconut shreds
                drawArc(
                    color = Color(0xFFD97706).copy(alpha = 0.55f),
                    startAngle = startAngle + 8f,
                    sweepAngle = sweepAngle * 0.55f,
                    useCenter = false,
                    topLeft = Offset(center.x - rx * 0.68f, topCy - ry * 0.68f),
                    size = Size(rx * 1.36f, ry * 1.36f),
                    style = Stroke(width = (rx * 0.055f).coerceAtLeast(1.4f), cap = StrokeCap.Round)
                )
                for (i in 0..4) {
                    val c = pt(0.22f + i * 0.14f, if (i % 2 == 0) 0.44f else 0.70f)
                    rotate(degrees = midAngle + i * 36f, pivot = c) {
                        drawOval(Color.White, topLeft = Offset(c.x - rx * 0.12f, c.y - rx * 0.032f), size = Size(rx * 0.24f, rx * 0.064f))
                    }
                }
                return true
            }
            SignatureLook.TRINIDAD_CURRANT_WEAVE -> {
                // Flaky golden concentric pinwheel pastry roll packed with spiced dark molasses currants
                for (rFrac in floatArrayOf(0.42f, 0.66f, 0.84f)) {
                    drawArc(
                        color = Color(0xFF2D0A18),
                        startAngle = startAngle + 5f,
                        sweepAngle = sweepAngle - 10f,
                        useCenter = false,
                        topLeft = Offset(center.x - rx * rFrac, topCy - ry * rFrac),
                        size = Size(rx * 2f * rFrac, ry * 2f * rFrac),
                        style = Stroke(width = (rx * 0.065f).coerceAtLeast(1.6f), cap = StrokeCap.Round)
                    )
                }
                for (i in 0..3) {
                    drawCircle(Color(0xFF701A75), radius = rx * 0.055f, center = pt(0.28f + i * 0.15f, if (i % 2 == 0) 0.52f else 0.72f))
                }
                return true
            }
            SignatureLook.PERUVIAN_LUCUMA_CURL -> {
                // Velvety maple-gold lúcuma mousse striped with fine dark chocolate filigree + curled cocoa bark
                drawArc(
                    color = Color(0xFF260D06),
                    startAngle = startAngle + 6f,
                    sweepAngle = sweepAngle - 12f,
                    useCenter = false,
                    topLeft = Offset(center.x - rx * 0.68f, topCy - ry * 0.68f),
                    size = Size(rx * 1.36f, ry * 1.36f),
                    style = Stroke(width = (rx * 0.048f).coerceAtLeast(1.3f), cap = StrokeCap.Round)
                )
                val curl = pt(0.50f, 0.54f)
                rotate(degrees = midAngle + 35f, pivot = curl) {
                    drawOval(Color(0xFF260D06), topLeft = Offset(curl.x - rx * 0.20f, curl.y - rx * 0.068f), size = Size(rx * 0.40f, rx * 0.136f))
                    drawOval(Color(0xFF6B3A1E), topLeft = Offset(curl.x - rx * 0.15f, curl.y - rx * 0.036f), size = Size(rx * 0.30f, rx * 0.072f))
                }
                return true
            }
            SignatureLook.SUSPIRO_PORT_MERINGUE -> {
                // Tall blush-rose Port Italian meringue billows ringed by caramel & ruby port-wine drizzle
                drawArc(
                    color = Color(0xFF9A5218),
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
                        Color(0xFFFCE7F3), Color(0xFFF9A8D4), torchedColor = Color(0xFF881337), denseCover = true
                    )
                }
                return true
            }
            SignatureLook.PATAGONIAN_KUCHEN_BERRY -> {
                // Concentric rings of crimson Patagonian raspberries pressed into golden streusel rim
                val rAngles = floatArrayOf(0.50f, 0.28f, 0.72f, 0.40f, 0.60f)
                val rRadii = floatArrayOf(0.40f, 0.58f, 0.58f, 0.76f, 0.76f)
                for (i in rAngles.indices) {
                    val b = pt(rAngles[i], rRadii[i])
                    drawCircle(Color(0xFF9F1239), radius = rx * 0.092f, center = b)
                    drawCircle(Color(0xFFF43F5E), radius = rx * 0.055f, center = b - Offset(rx * 0.015f, rx * 0.015f))
                }
                for (i in 0..3) {
                    drawCircle(Color(0xFFFDE68A), radius = rx * 0.062f, center = pt(0.24f + i * 0.17f, 0.78f))
                }
                return true
            }
            SignatureLook.TORTA_HOLANDESA_COLLAR -> {
                // Thick dark ganache mirror collared by Calipso biscuits + snowy cream puff & miniature Calipso biscuit
                drawCircle(Color(0xFFFFFBEB), radius = rx * 0.145f, center = pt(0.50f, 0.52f))
                val disc = pt(0.50f, 0.52f)
                drawCircle(Color(0xFF1C0C07), radius = rx * 0.095f, center = disc)
                drawCircle(Color(0xFFE5B576), radius = rx * 0.065f, center = disc)
                return true
            }
            else -> return false
        }
    }
}
