package com.example.ui.components

import androidx.compose.ui.geometry.Offset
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
import com.example.game.PieCrustStyle
import com.example.game.SignatureLook
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal enum class PieGeometryProfile(
    val heightScale: Float,
    val fillDropFrac: Float,
    val domeLiftFrac: Float,
    val usesCustomWallAndRim: Boolean,
    val customRimKind: CustomRimKind = CustomRimKind.STANDARD
) {
    TART_RECESSED(heightScale = 0.45f, fillDropFrac = 0.14f, domeLiftFrac = 0f, usesCustomWallAndRim = false),
    OPEN_PIE_SCALLOPED(heightScale = 0.49f, fillDropFrac = 0.12f, domeLiftFrac = 0f, usesCustomWallAndRim = false),
    DEEP_DISH_LATTICE(heightScale = 0.56f, fillDropFrac = 0.11f, domeLiftFrac = 0f, usesCustomWallAndRim = false),
    DOMED_DOUBLE_CRUST(heightScale = 0.52f, fillDropFrac = 0.18f, domeLiftFrac = 0.30f, usesCustomWallAndRim = false),
    MERINGUE_CROWN(heightScale = 0.49f, fillDropFrac = 0.10f, domeLiftFrac = 0.34f, usesCustomWallAndRim = false),
    PHYLLO_CRINKLE(heightScale = 0.54f, fillDropFrac = 0.08f, domeLiftFrac = 0.18f, usesCustomWallAndRim = true, customRimKind = CustomRimKind.PHYLLO_STACK),
    GRAHAM_OR_OREO_CRUMB(heightScale = 0.53f, fillDropFrac = 0.11f, domeLiftFrac = 0.24f, usesCustomWallAndRim = true, customRimKind = CustomRimKind.CRUMB_PRESSED),
    COOKIE_COLLAR(heightScale = 0.62f, fillDropFrac = 0.06f, domeLiftFrac = 0.16f, usesCustomWallAndRim = true, customRimKind = CustomRimKind.CALIPSO_BISCUITS),
    KATAIFI_NEST(heightScale = 0.56f, fillDropFrac = 0.10f, domeLiftFrac = 0.22f, usesCustomWallAndRim = true, customRimKind = CustomRimKind.SPUN_KATAIFI),
    LAYERED_FRIDGE(heightScale = 0.55f, fillDropFrac = 0.04f, domeLiftFrac = 0.16f, usesCustomWallAndRim = true, customRimKind = CustomRimKind.EXPOSED_BISCUIT_LAYERS),
    GIZZADA_PINCHED(heightScale = 0.50f, fillDropFrac = 0.10f, domeLiftFrac = 0.18f, usesCustomWallAndRim = true, customRimKind = CustomRimKind.HIGH_PINCHED_CRUST)
}

internal enum class CustomRimKind {
    STANDARD,
    PHYLLO_STACK,
    CRUMB_PRESSED,
    CALIPSO_BISCUITS,
    SPUN_KATAIFI,
    EXPOSED_BISCUIT_LAYERS,
    HIGH_PINCHED_CRUST
}

/**
 * Shared zero-allocation 3D sculptural Canvas primitives for recreating all 100 real-life pies
 * with genuine volume, recessed crust lips, multi-strata cuts, full-surface fruit shingling,
 * oat streusel cobbles, ruffled phyllo sheets, Mont Blanc piping, and torched meringue peaks.
 */
internal object PieSculptPrimitives {
    const val DEG_TO_RAD = (PI / 180.0).toFloat()

    fun profileFor(flavor: CakeFlavor): PieGeometryProfile = when (flavor.signatureLook) {
        // Custom architectural crusts & walls
        SignatureLook.TORTA_HOLANDESA_COLLAR -> PieGeometryProfile.COOKIE_COLLAR
        SignatureLook.KUNAFA_KATAIFI_MANGO -> PieGeometryProfile.KATAIFI_NEST
        SignatureLook.CARLOTA_MARIA_LIME,
        SignatureLook.PEPPERMINT_CRISP_FRIDGE,
        SignatureLook.DANISH_RASPBERRY_PEARLS -> PieGeometryProfile.LAYERED_FRIDGE
        SignatureLook.JAMAICAN_GIZZADA_SPICE -> PieGeometryProfile.GIZZADA_PINCHED

        // Flaky phyllo / brick / puff layered walls & tops
        SignatureLook.BAKLAVA_PHYLLO_DIAMONDS,
        SignatureLook.VIENNESE_STRUDEL_LAYERS,
        SignatureLook.GALAKTOBOUREKO_PHYLLO,
        SignatureLook.BOUGATSA_CINNAMON_DUST,
        SignatureLook.CUBAN_GUAVA_PUFF,
        SignatureLook.UMM_ALI_RAISIN_PUFF,
        SignatureLook.BASTILLA_CINNAMON_CROSS,
        SignatureLook.HK_EGG_CUSTARD_GLOSS -> PieGeometryProfile.PHYLLO_CRINKLE

        // Graham / Oreo / Cocoa / Biscuit pressed crumb crusts with deep mousse/fruit fillings
        SignatureLook.MISSISSIPPI_MUD_CRUNCH,
        SignatureLook.FRENCH_SILK_BARK,
        SignatureLook.KEY_LIME_ZEST_WHEEL,
        SignatureLook.BANOFFEE_BISCUIT_PIE,
        SignatureLook.BUCKEYE_PEANUT_SWIRL,
        SignatureLook.GUAYABA_LIME_CREAM,
        SignatureLook.PERUVIAN_LUCUMA_CURL -> PieGeometryProfile.GRAHAM_OR_OREO_CRUMB

        // Tall 3D sculpted meringue or whipped cream crowns
        SignatureLook.PUMPKIN_ROSETTE,
        SignatureLook.THAI_TEA_CLOUD,
        SignatureLook.YAM_TOASTED_MARSHMALLOW,
        SignatureLook.CHIRIMOYA_SEEDS_MERINGUE,
        SignatureLook.CAPRI_RICOTTA_CITRON,
        SignatureLook.LIMBURG_RICE_COCOA,
        SignatureLook.POLISH_SZARLOTKA_CLOUD,
        SignatureLook.BANANA_WAFER_MERINGUE,
        SignatureLook.COCONUT_SHAVINGS_DOME,
        SignatureLook.SUSPIRO_PORT_MERINGUE,
        SignatureLook.KYOTO_YUZU_FLAME -> PieGeometryProfile.MERINGUE_CROWN

        // Vaulted convex double-crust domes rising above crimped rim
        SignatureLook.APPLE_DOME_CARAMEL,
        SignatureLook.BUKO_COCONUT_DOME,
        SignatureLook.CALABAZA_PEPITA_BRAID,
        SignatureLook.KLEICHA_WOODEN_STAMP,
        SignatureLook.BANBURY_SUGAR_DOME,
        SignatureLook.TORTA_NONNA_PINENUT,
        SignatureLook.PASTICCIOTTO_AMARENA,
        SignatureLook.ENGADIN_WALNUT_STAMP,
        SignatureLook.SASKATOON_LEAF_DOME,
        SignatureLook.TRINIDAD_CURRANT_WEAVE,
        SignatureLook.NASTAR_PINEAPPLE_DOME,
        SignatureLook.BANH_PIA_DURIAN_SPIRAL,
        SignatureLook.FEIJOA_CRUMBLE_DOME,
        SignatureLook.ETHIOPIAN_DATE_SESAME -> PieGeometryProfile.DOMED_DOUBLE_CRUST

        // Deep-dish chunky fruit, cutout & lattice pies
        SignatureLook.CHERRY_COMPOTE_LATTICE,
        SignatureLook.NORDIC_BILBERRY_LATTICE,
        SignatureLook.TAMARIND_MANGO_LATTICE,
        SignatureLook.PASTA_FROLA_DIAMOND,
        SignatureLook.TREACLE_CRUMB_LATTICE,
        SignatureLook.RHUBARB_STRAWBERRY_WEAVE,
        SignatureLook.APRICOT_CROSTATA_BARS,
        SignatureLook.LINZER_HAZELNUT_WEAVE,
        SignatureLook.DUTCH_APPELTAART_GRID,
        SignatureLook.SWEDISH_SMULPAJ_CRUMBLE,
        SignatureLook.GEORGIA_PEACH_LATTICE,
        SignatureLook.MARIONBERRY_DEEP_WEAVE,
        SignatureLook.UBE_MACAPUNO_LATTICE,
        SignatureLook.PATAGONIAN_KUCHEN_BERRY,
        SignatureLook.NIGERIAN_HIBISCUS_WEAVE -> PieGeometryProfile.DEEP_DISH_LATTICE

        // Flat / fluted tarts & open custards
        else -> if (flavor.pieCrustStyle == PieCrustStyle.FLUTED_TART) {
            PieGeometryProfile.TART_RECESSED
        } else {
            PieGeometryProfile.OPEN_PIE_SCALLOPED
        }
    }

    fun pt(
        center: Offset,
        rx: Float,
        ry: Float,
        topCy: Float,
        startAngle: Float,
        sweepAngle: Float,
        angFrac: Float,
        radFrac: Float,
        yLift: Float = 0f
    ): Offset {
        val r = (startAngle + sweepAngle * angFrac) * DEG_TO_RAD
        return Offset(center.x + rx * radFrac * cos(r), topCy + ry * radFrac * sin(r) - yLift)
    }

    fun buildWedgeClip(
        clipPath: Path,
        center: Offset,
        rx: Float,
        ry: Float,
        topCy: Float,
        startAngle: Float,
        sweepAngle: Float,
        steps: Int = 10
    ) {
        clipPath.reset()
        clipPath.moveTo(center.x, topCy)
        for (s in 0..steps) {
            val f = s.toFloat() / steps
            val ang = (startAngle + sweepAngle * f) * DEG_TO_RAD
            clipPath.lineTo(center.x + rx * cos(ang), topCy + ry * sin(ang))
        }
        clipPath.close()
    }

    /**
     * Recessed 3D bowl depth: draws the inner crust wall rim ring dropping into the filling,
     * directional custard/glaze shading (top-left light, bottom-right depth), and specular crescent.
     */
    fun DrawScope.drawRecessedBowlLighting(
        center: Offset,
        innerRx: Float,
        innerRy: Float,
        fillCy: Float,
        startAngle: Float,
        sweepAngle: Float,
        fillColor: Color,
        crustDark: Color,
        glossAlpha: Float = 0.34f
    ) {
        // Subtle inner pastry wall rim depth shadow around outer perimeter of filling
        drawArc(
            color = crustDark.copy(alpha = 0.42f),
            startAngle = startAngle + 2f,
            sweepAngle = sweepAngle - 4f,
            useCenter = false,
            topLeft = Offset(center.x - innerRx * 0.96f, fillCy - innerRy * 0.96f),
            size = Size(innerRx * 1.92f, innerRy * 1.92f),
            style = Stroke(width = (innerRx * 0.085f).coerceAtLeast(1.8f))
        )
        // Curved radial light sheen across center of custard/ganache
        val midRad = (startAngle + sweepAngle * 0.5f) * DEG_TO_RAD
        val sheenCenter = Offset(
            center.x + innerRx * 0.46f * cos(midRad) - innerRx * 0.06f,
            fillCy + innerRy * 0.46f * sin(midRad) - innerRx * 0.06f
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = glossAlpha),
                    lerp(fillColor, Color.White, 0.18f).copy(alpha = glossAlpha * 0.45f),
                    Color.Transparent
                ),
                center = sheenCenter,
                radius = innerRx * 0.44f
            ),
            radius = innerRx * 0.44f,
            center = sheenCenter
        )
        // Specular glaze arc
        if (glossAlpha > 0.15f) {
            drawArc(
                color = Color.White.copy(alpha = glossAlpha * 0.85f),
                startAngle = startAngle + 10f,
                sweepAngle = sweepAngle * 0.42f,
                useCenter = false,
                topLeft = Offset(center.x - innerRx * 0.68f, fillCy - innerRy * 0.68f),
                size = Size(innerRx * 1.36f, innerRy * 1.36f),
                style = Stroke(width = (innerRx * 0.042f).coerceAtLeast(1.1f), cap = StrokeCap.Round)
            )
        }
    }

    /**
     * Sculpted convex dome shading + radial golden browning + subtle flaky pastry striations.
     */
    fun DrawScope.drawConvexDomeVolume(
        center: Offset,
        topRx: Float,
        topRy: Float,
        topCy: Float,
        domeLift: Float,
        startAngle: Float,
        sweepAngle: Float,
        domeColor: Color,
        crustWarm: Color,
        crustDark: Color,
        clipPath: Path
    ) {
        buildWedgeClip(clipPath, center, topRx * 0.96f, topRy * 0.96f, topCy, startAngle, sweepAngle)
        val midRad = (startAngle + sweepAngle * 0.5f) * DEG_TO_RAD
        val swellCenter = Offset(
            center.x + topRx * 0.48f * cos(midRad) - topRx * 0.05f,
            topCy + topRy * 0.48f * sin(midRad) - domeLift * 0.60f
        )
        clipPath(clipPath) {
            // Warm toasted golden gradient around lower perimeter
            drawArc(
                color = crustDark.copy(alpha = 0.28f),
                startAngle = startAngle + 2f,
                sweepAngle = sweepAngle - 4f,
                useCenter = false,
                topLeft = Offset(center.x - topRx * 0.88f, topCy - topRy * 0.88f),
                size = Size(topRx * 1.76f, topRy * 1.76f),
                style = Stroke(width = (topRx * 0.16f).coerceAtLeast(3f))
            )
            // Sculpted sunlit dome mound glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        lerp(domeColor, Color(0xFFFFF6D9), 0.52f).copy(alpha = 0.85f),
                        lerp(domeColor, crustWarm, 0.40f).copy(alpha = 0.42f),
                        Color.Transparent
                    ),
                    center = swellCenter,
                    radius = topRx * 0.46f
                ),
                radius = topRx * 0.46f,
                center = swellCenter
            )
        }
    }

    /**
     * Multi-strata radial cut cross-section helper (bottom crust cradle -> up to 3 layered fillings ->
     * optional elevated meringue or domed top silhouette along the cut edge).
     */
    fun DrawScope.drawCutStrata(
        cx: Float,
        topCy: Float,
        botCy: Float,
        topRx: Float,
        topRy: Float,
        botRx: Float,
        botRy: Float,
        cosA: Float,
        sinA: Float,
        fillTopDrop: Float,
        fillBotLift: Float,
        layers: List<Pair<Float, Color>>, // (weight, color) bottom-to-top or top-to-bottom? top-to-bottom!
        fillPath: Path,
        domeLift: Float = 0f
    ) {
        val xTop = cx + topRx * 0.87f * cosA
        val yTopBase = topCy + topRy * 0.87f * sinA + fillTopDrop
        val xBot = cx + botRx * 0.84f * cosA
        val yBot = botCy + botRy * 0.84f * sinA - fillBotLift
        val yTopCenter = topCy + fillTopDrop - domeLift * 0.65f
        val yTopEdge = yTopBase - domeLift * 0.22f
        val yBotCenter = botCy - fillBotLift

        val totalWeight = layers.sumOf { it.first.toDouble() }.toFloat().coerceAtLeast(0.01f)
        var acc = 0f
        for (idx in layers.indices) {
            val (w, col) = layers[idx]
            val f0 = acc / totalWeight
            acc += w
            val f1 = acc / totalWeight

            val yc0 = yTopCenter + (yBotCenter - yTopCenter) * f0
            val ye0 = yTopEdge + (yBot - yTopEdge) * f0
            val xc0 = cx + (xBot - cx) * (f0 * 0.05f)
            val xe0 = xTop + (xBot - xTop) * f0

            val yc1 = yTopCenter + (yBotCenter - yTopCenter) * f1
            val ye1 = yTopEdge + (yBot - yTopEdge) * f1
            val xc1 = cx + (xBot - cx) * (f1 * 0.05f)
            val xe1 = xTop + (xBot - xTop) * f1

            fillPath.reset()
            fillPath.moveTo(xc0, yc0)
            if (idx == 0 && domeLift > 0.5f) {
                fillPath.quadraticTo((xc0 + xe0) * 0.5f, (yc0 + ye0) * 0.5f - domeLift * 0.45f, xe0, ye0)
            } else {
                fillPath.lineTo(xe0, ye0)
            }
            fillPath.lineTo(xe1, ye1)
            fillPath.lineTo(xc1, yc1)
            fillPath.close()
            drawPath(fillPath, color = col)
        }
    }

    /**
     * Draws embedded 3D chunky fruit spheres/wedges or nuts inside a jelly/compote cut face.
     */
    fun DrawScope.drawCutFruitChunks(
        cx: Float,
        topCy: Float,
        botCy: Float,
        topRx: Float,
        topRy: Float,
        botRx: Float,
        botRy: Float,
        cosA: Float,
        sinA: Float,
        fillTopDrop: Float,
        fillBotLift: Float,
        chunkColor: Color,
        highlightColor: Color
    ) {
        val xTop = cx + topRx * 0.87f * cosA
        val yTop = topCy + topRy * 0.87f * sinA + fillTopDrop
        val xBot = cx + botRx * 0.84f * cosA
        val yBot = botCy + botRy * 0.84f * sinA - fillBotLift
        val rChunk = ((botCy - topCy) * 0.14f).coerceAtLeast(1.8f)

        val fracs = floatArrayOf(0.28f, 0.52f, 0.74f)
        val depths = floatArrayOf(0.45f, 0.58f, 0.40f)
        for (i in fracs.indices) {
            val f = fracs[i]
            val d = depths[i]
            val mx = cx + ((xTop + xBot) * 0.5f - cx) * f
            val topY = (topCy + fillTopDrop) + (yTop - (topCy + fillTopDrop)) * f
            val botY = (botCy - fillBotLift) + (yBot - (botCy - fillBotLift)) * f
            val cy = topY + (botY - topY) * d
            drawCircle(chunkColor, radius = rChunk, center = Offset(mx, cy))
            drawCircle(highlightColor.copy(alpha = 0.65f), radius = rChunk * 0.42f, center = Offset(mx - rChunk * 0.25f, cy - rChunk * 0.25f))
        }
    }

    /**
     * True woven lattice strips with alternating drop shadows + glossy egg-wash strip centers +
     * bubbling fruit chunks bulging inside the diamond windows.
     */
    fun DrawScope.drawTrueOverUnderLattice(
        center: Offset,
        rx: Float,
        ry: Float,
        topCy: Float,
        startAngle: Float,
        sweepAngle: Float,
        stripBase: Color,
        stripWarm: Color,
        stripDark: Color,
        fruitChunkColor: Color,
        fruitHighlight: Color,
        clipPath: Path,
        barScale: Float = 1.0f,
        sugarSparkle: Boolean = true
    ) {
        // Bubbling fruit chunks peeking out of diamond wells beneath the lattice
        val bubbleR = rx * 0.088f
        val bAngs = floatArrayOf(0.50f, 0.30f, 0.70f, 0.40f, 0.60f, 0.50f)
        val bRads = floatArrayOf(0.32f, 0.56f, 0.56f, 0.76f, 0.76f, 0.58f)
        for (i in bAngs.indices) {
            val c = pt(center, rx, ry, topCy, startAngle, sweepAngle, bAngs[i], bRads[i])
            drawCircle(lerp(fruitChunkColor, Color.Black, 0.25f), radius = bubbleR * 1.12f, center = c + Offset(0f, bubbleR * 0.14f))
            drawCircle(fruitChunkColor, radius = bubbleR, center = c)
            drawCircle(fruitHighlight.copy(alpha = 0.68f), radius = bubbleR * 0.36f, center = c - Offset(bubbleR * 0.26f, bubbleR * 0.26f))
        }

        buildWedgeClip(clipPath, center, rx, ry, topCy, startAngle, sweepAngle)
        val midRad = (startAngle + sweepAngle * 0.5f) * DEG_TO_RAD
        val dirX = cos(midRad)
        val dirY = sin(midRad)
        val stripW = (rx * 0.115f * barScale).coerceAtLeast(2.2f)

        clipPath(clipPath) {
            // Set A strips (+34 deg)
            val angA = midRad + 0.59f
            val ax = cos(angA)
            val ay = sin(angA)
            val pxA = -ay
            val pyA = ax
            for (i in -1..1) {
                val off = i * rx * 0.29f
                val cx = center.x + dirX * rx * 0.53f + pxA * off
                val cy = topCy + dirY * ry * 0.53f + pyA * off * CakeCanvasDrawer.TILT_Y
                val s = Offset(cx - ax * rx * 0.9f, cy - ay * ry * 0.9f)
                val e = Offset(cx + ax * rx * 0.9f, cy + ay * ry * 0.9f)
                drawLine(Color.Black.copy(alpha = 0.28f), s + Offset(0f, stripW * 0.22f), e + Offset(0f, stripW * 0.22f), strokeWidth = stripW * 1.24f)
                drawLine(stripDark, s, e, strokeWidth = stripW * 1.12f)
                drawLine(stripBase, s, e, strokeWidth = stripW)
                drawLine(stripWarm.copy(alpha = 0.85f), s, e, strokeWidth = stripW * 0.42f)
            }

            // Set B strips (-34 deg) casting drop shadow over Set A
            val angB = midRad - 0.59f
            val bx = cos(angB)
            val by = sin(angB)
            val pxB = -by
            val pyB = bx
            for (i in -1..1) {
                val off = i * rx * 0.29f
                val cx = center.x + dirX * rx * 0.53f + pxB * off
                val cy = topCy + dirY * ry * 0.53f + pyB * off * CakeCanvasDrawer.TILT_Y
                val s = Offset(cx - bx * rx * 0.9f, cy - by * ry * 0.9f)
                val e = Offset(cx + bx * rx * 0.9f, cy + by * ry * 0.9f)
                drawLine(Color.Black.copy(alpha = 0.30f), s + Offset(0f, stripW * 0.24f), e + Offset(0f, stripW * 0.24f), strokeWidth = stripW * 1.28f)
                drawLine(stripDark, s, e, strokeWidth = stripW * 1.10f)
                drawLine(lerp(stripBase, stripWarm, 0.38f), s, e, strokeWidth = stripW)
                drawLine(Color.White.copy(alpha = 0.30f), s, e, strokeWidth = stripW * 0.32f)
            }
        }

        if (sugarSparkle) {
            val sAngs = floatArrayOf(0.32f, 0.52f, 0.68f, 0.44f, 0.60f)
            val sRads = floatArrayOf(0.46f, 0.66f, 0.48f, 0.72f, 0.36f)
            for (i in sAngs.indices) {
                val sc = pt(center, rx, ry, topCy, startAngle, sweepAngle, sAngs[i], sRads[i])
                drawCircle(Color.White.copy(alpha = 0.88f), radius = (rx * 0.018f).coerceAtLeast(1f), center = sc)
            }
        }
    }

    /**
     * Full-surface dense shingled/fanned fruit slices (apples, banana coins, mirabelle plums, peach moons)
     * with overlapping shadows, toasted skin rim, and glistening apricot glaze.
     */
    fun DrawScope.draw3DShingledFruitPetals(
        center: Offset,
        rx: Float,
        ry: Float,
        topCy: Float,
        startAngle: Float,
        sweepAngle: Float,
        petalFill: Color,
        petalSkinEdge: Color,
        glazeSheen: Color,
        clipPath: Path,
        rows: Int = 2,
        elongated: Boolean = true
    ) {
        buildWedgeClip(clipPath, center, rx * 0.96f, ry * 0.96f, topCy, startAngle, sweepAngle)
        clipPath(clipPath) {
            for (r in 0 until rows) {
                val radFrac = if (rows == 1) 0.56f else if (r == 0) 0.72f else 0.42f
                val cols = if (r == 0) 6 else 4
                for (i in 0 until cols) {
                    val f = (i + 0.5f) / cols
                    val deg = startAngle + sweepAngle * f
                    val c = pt(center, rx, ry, topCy, startAngle, sweepAngle, f, radFrac)
                    val w = if (elongated) rx * 0.34f else rx * 0.21f
                    val h = if (elongated) rx * 0.145f else rx * 0.18f
                    rotate(degrees = deg + if (elongated) 72f else 90f, pivot = c) {
                        // Drop shadow onto previous slice
                        drawOval(
                            color = Color.Black.copy(alpha = 0.24f),
                            topLeft = Offset(c.x - w * 0.52f + 1.5f, c.y - h * 0.52f + 2f),
                            size = Size(w * 1.04f, h * 1.04f)
                        )
                        // Skin / caramelized rim
                        drawOval(
                            color = petalSkinEdge,
                            topLeft = Offset(c.x - w * 0.5f, c.y - h * 0.5f),
                            size = Size(w, h)
                        )
                        // Inner juicy fruit flesh
                        drawOval(
                            color = petalFill,
                            topLeft = Offset(c.x - w * 0.43f, c.y - h * 0.41f),
                            size = Size(w * 0.86f, h * 0.82f)
                        )
                        // Glazed highlight vein
                        drawLine(
                            color = glazeSheen.copy(alpha = 0.65f),
                            start = Offset(c.x - w * 0.28f, c.y - h * 0.12f),
                            end = Offset(c.x + w * 0.24f, c.y - h * 0.12f),
                            strokeWidth = (h * 0.18f).coerceAtLeast(1.1f),
                            cap = StrokeCap.Round
                        )
                    }
                }
            }
        }
    }

    /**
     * Dense irregular cobblestone oat-butter streusel blanket covering most of the wedge top
     * with juicy berry/fruit fissures glowing between clusters.
     */
    fun DrawScope.draw3DStreuselCobbles(
        center: Offset,
        rx: Float,
        ry: Float,
        topCy: Float,
        startAngle: Float,
        sweepAngle: Float,
        crumbBase: Color,
        crumbLight: Color,
        crumbDark: Color,
        lavaColor: Color,
        clipPath: Path
    ) {
        buildWedgeClip(clipPath, center, rx * 0.96f, ry * 0.96f, topCy, startAngle, sweepAngle)
        clipPath(clipPath) {
            // Bubbling jam pool glow peeking between crumb islands
            val lavaSpots = floatArrayOf(0.32f, 0.68f, 0.50f)
            val lavaRads = floatArrayOf(0.58f, 0.62f, 0.40f)
            for (i in lavaSpots.indices) {
                val lp = pt(center, rx, ry, topCy, startAngle, sweepAngle, lavaSpots[i], lavaRads[i])
                drawCircle(lavaColor, radius = rx * 0.14f, center = lp)
                drawCircle(Color.White.copy(alpha = 0.40f), radius = rx * 0.032f, center = lp - Offset(rx * 0.03f, rx * 0.03f))
            }

            // 13 irregular multi-layered crumb boulders blanketing the wedge
            val angs = floatArrayOf(0.20f, 0.36f, 0.54f, 0.72f, 0.86f, 0.28f, 0.48f, 0.68f, 0.82f, 0.42f, 0.62f, 0.50f, 0.34f)
            val rads = floatArrayOf(0.76f, 0.82f, 0.78f, 0.80f, 0.72f, 0.56f, 0.62f, 0.54f, 0.48f, 0.38f, 0.40f, 0.24f, 0.66f)
            val scales = floatArrayOf(0.11f, 0.135f, 0.125f, 0.115f, 0.105f, 0.14f, 0.13f, 0.14f, 0.11f, 0.11f, 0.115f, 0.095f, 0.12f)
            for (i in angs.indices) {
                val c = pt(center, rx, ry, topCy, startAngle, sweepAngle, angs[i], rads[i])
                val r = rx * scales[i]
                drawCircle(crumbDark.copy(alpha = 0.75f), radius = r * 1.06f, center = c + Offset(0f, r * 0.20f))
                drawCircle(crumbBase, radius = r, center = c)
                drawCircle(crumbLight, radius = r * 0.68f, center = c - Offset(r * 0.18f, r * 0.22f))
                if (i % 2 == 0) {
                    drawCircle(Color(0xFFFFFBEB).copy(alpha = 0.65f), radius = r * 0.26f, center = c - Offset(r * 0.28f, r * 0.30f))
                }
            }
        }
    }

    /**
     * Sculpted multi-lobe 3D meringue or Chantilly cream cloud rising above the filling,
     * with cast shadow undersides and optional torched caramel peak tips.
     */
    fun DrawScope.draw3DMeringueBillows(
        center: Offset,
        rx: Float,
        ry: Float,
        topCy: Float,
        startAngle: Float,
        sweepAngle: Float,
        creamLight: Color,
        creamShadow: Color,
        torchedColor: Color? = null,
        liftPx: Float = rx * 0.14f,
        denseCover: Boolean = true
    ) {
        val midAngle = startAngle + sweepAngle * 0.5f
        val lobeCount = if (denseCover) 5 else 3
        val angs = if (denseCover) floatArrayOf(0.28f, 0.72f, 0.42f, 0.60f, 0.50f) else floatArrayOf(0.32f, 0.68f, 0.50f)
        val rads = if (denseCover) floatArrayOf(0.68f, 0.68f, 0.46f, 0.46f, 0.62f) else floatArrayOf(0.64f, 0.64f, 0.44f)
        val radii = if (denseCover) floatArrayOf(0.18f, 0.18f, 0.17f, 0.17f, 0.22f) else floatArrayOf(0.15f, 0.15f, 0.18f)

        for (i in 0 until lobeCount) {
            val baseC = pt(center, rx, ry, topCy, startAngle, sweepAngle, angs[i], rads[i])
            val r = rx * radii[i]
            val lobeLift = if (i == lobeCount - 1) liftPx else liftPx * 0.62f
            val peakC = baseC - Offset(0f, lobeLift)

            // Shadow cast onto pie below
            drawOval(
                color = Color.Black.copy(alpha = 0.18f),
                topLeft = Offset(baseC.x - r * 1.05f, baseC.y - r * 0.48f),
                size = Size(r * 2.10f, r * 1.15f)
            )
            // Lower creamy volume
            drawCircle(creamShadow, radius = r, center = peakC + Offset(0f, r * 0.14f))
            // Sunlit meringue dome
            drawCircle(creamLight, radius = r * 0.94f, center = peakC)
            // Swirled ridge highlight
            rotate(degrees = midAngle + (i - 1.5f) * 28f, pivot = peakC) {
                drawOval(
                    color = lerp(creamLight, Color.White, 0.45f),
                    topLeft = Offset(peakC.x - r * 0.58f, peakC.y - r * 0.44f),
                    size = Size(r * 1.16f, r * 0.72f)
                )
            }
            // Torched amber caramel tip or whipped spiral point
            if (torchedColor != null) {
                drawCircle(
                    color = torchedColor.copy(alpha = 0.72f),
                    radius = r * 0.40f,
                    center = peakC - Offset(r * 0.12f, r * 0.24f)
                )
                drawCircle(
                    color = lerp(torchedColor, Color(0xFF451A03), 0.45f).copy(alpha = 0.68f),
                    radius = r * 0.19f,
                    center = peakC - Offset(r * 0.16f, r * 0.30f)
                )
            } else {
                drawCircle(Color.White.copy(alpha = 0.85f), radius = r * 0.26f, center = peakC - Offset(r * 0.16f, r * 0.22f))
            }
        }
    }

    /**
     * Undulating golden crispy ruffled phyllo waves spanning the whole wedge surface,
     * with crisp shadow valleys, honey gloss, or powdered sugar dusting.
     */
    fun DrawScope.draw3DPhylloCrinkles(
        center: Offset,
        rx: Float,
        ry: Float,
        topCy: Float,
        startAngle: Float,
        sweepAngle: Float,
        phylloLight: Color,
        phylloMid: Color,
        phylloShadow: Color,
        clipPath: Path,
        sugarDust: Boolean = false
    ) {
        buildWedgeClip(clipPath, center, rx * 0.96f, ry * 0.96f, topCy, startAngle, sweepAngle)
        clipPath(clipPath) {
            val pleats = 5
            for (i in 0 until pleats) {
                val rFrac = 0.26f + i * 0.145f
                val strokeW = (rx * 0.085f).coerceAtLeast(1.8f)
                drawArc(
                    color = phylloShadow.copy(alpha = 0.65f),
                    startAngle = startAngle + 2f,
                    sweepAngle = sweepAngle - 4f,
                    useCenter = false,
                    topLeft = Offset(center.x - rx * rFrac, topCy - ry * rFrac + rx * 0.025f),
                    size = Size(rx * 2f * rFrac, ry * 2f * rFrac),
                    style = Stroke(width = strokeW * 1.15f, cap = StrokeCap.Round)
                )
                drawArc(
                    color = if (i % 2 == 0) phylloLight else phylloMid,
                    startAngle = startAngle + 2f,
                    sweepAngle = sweepAngle - 4f,
                    useCenter = false,
                    topLeft = Offset(center.x - rx * rFrac, topCy - ry * rFrac),
                    size = Size(rx * 2f * rFrac, ry * 2f * rFrac),
                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                )
            }
            // Diagonal parchment crinkle folds
            val midRad = (startAngle + sweepAngle * 0.5f) * DEG_TO_RAD
            for (k in -1..1) {
                val f = 0.50f + k * 0.20f
                val p1 = pt(center, rx, ry, topCy, startAngle, sweepAngle, f, 0.24f)
                val p2 = pt(center, rx, ry, topCy, startAngle, sweepAngle, f + 0.08f, 0.88f)
                drawLine(phylloShadow.copy(alpha = 0.45f), p1, p2, strokeWidth = (rx * 0.045f).coerceAtLeast(1.3f))
                drawLine(
                    if (sugarDust) Color.White.copy(alpha = 0.72f) else phylloLight.copy(alpha = 0.78f),
                    p1 - Offset(cos(midRad) * 1.2f, sin(midRad) * 1.2f),
                    p2 - Offset(cos(midRad) * 1.2f, sin(midRad) * 1.2f),
                    strokeWidth = (rx * 0.028f).coerceAtLeast(1f)
                )
            }
        }
    }

    /**
     * Dense extruded S-curve Mont Blanc piped puree ribbons weaving cleanly across the tart cavity.
     */
    fun DrawScope.draw3DMontBlancRibbons(
        center: Offset,
        rx: Float,
        ry: Float,
        topCy: Float,
        startAngle: Float,
        sweepAngle: Float,
        noodleBase: Color,
        noodleLight: Color,
        noodleDark: Color,
        clipPath: Path
    ) {
        buildWedgeClip(clipPath, center, rx * 0.94f, ry * 0.94f, topCy, startAngle, sweepAngle)
        val noodleW = (rx * 0.095f).coerceAtLeast(2.2f)
        clipPath(clipPath) {
            for (row in 0..4) {
                val rFrac = 0.26f + row * 0.145f
                val pStart = pt(center, rx, ry, topCy, startAngle, sweepAngle, 0.10f, rFrac)
                val pMid1 = pt(center, rx, ry, topCy, startAngle, sweepAngle, 0.38f, rFrac - 0.07f)
                val pMid2 = pt(center, rx, ry, topCy, startAngle, sweepAngle, 0.62f, rFrac + 0.07f)
                val pEnd = pt(center, rx, ry, topCy, startAngle, sweepAngle, 0.90f, rFrac)
                drawArc(
                    color = noodleDark,
                    startAngle = startAngle + 4f,
                    sweepAngle = sweepAngle - 8f,
                    useCenter = false,
                    topLeft = Offset(center.x - rx * rFrac, topCy - ry * rFrac + noodleW * 0.28f),
                    size = Size(rx * 2f * rFrac, ry * 2f * rFrac),
                    style = Stroke(width = noodleW * 1.15f, cap = StrokeCap.Round)
                )
                drawArc(
                    color = noodleBase,
                    startAngle = startAngle + 4f,
                    sweepAngle = sweepAngle - 8f,
                    useCenter = false,
                    topLeft = Offset(center.x - rx * rFrac, topCy - ry * rFrac),
                    size = Size(rx * 2f * rFrac, ry * 2f * rFrac),
                    style = Stroke(width = noodleW, cap = StrokeCap.Round)
                )
                drawArc(
                    color = noodleLight.copy(alpha = 0.72f),
                    startAngle = startAngle + 7f,
                    sweepAngle = sweepAngle - 14f,
                    useCenter = false,
                    topLeft = Offset(center.x - rx * rFrac, topCy - ry * rFrac - noodleW * 0.14f),
                    size = Size(rx * 2f * rFrac, ry * 2f * rFrac),
                    style = Stroke(width = noodleW * 0.38f, cap = StrokeCap.Round)
                )
                // Cross-weave noodles
                drawLine(noodleDark.copy(alpha = 0.6f), pStart, pMid1, strokeWidth = noodleW * 0.85f, cap = StrokeCap.Round)
                drawLine(noodleBase, pMid1, pMid2, strokeWidth = noodleW * 0.85f, cap = StrokeCap.Round)
                drawLine(noodleLight.copy(alpha = 0.65f), pMid2, pEnd, strokeWidth = noodleW * 0.65f, cap = StrokeCap.Round)
            }
        }
    }

    /**
     * Embossed diagonal diamond puff-pastry scoring + coarse glistening pearl sugar crystals (Banbury, Pineapple).
     */
    fun DrawScope.drawDiamondPuffScoreAndSugar(
        center: Offset,
        rx: Float,
        ry: Float,
        topCy: Float,
        startAngle: Float,
        sweepAngle: Float,
        scoreDark: Color,
        scoreLight: Color,
        clipPath: Path,
        sugarCrystals: Boolean = true
    ) {
        buildWedgeClip(clipPath, center, rx * 0.94f, ry * 0.94f, topCy, startAngle, sweepAngle)
        val midRad = (startAngle + sweepAngle * 0.5f) * DEG_TO_RAD
        val dirX = cos(midRad)
        val dirY = sin(midRad)
        val scoreW = (rx * 0.036f).coerceAtLeast(1.1f)
        clipPath(clipPath) {
            for (sign in floatArrayOf(0.58f, -0.58f)) {
                val ang = midRad + sign
                val ax = cos(ang)
                val ay = sin(ang)
                val px = -ay
                val py = ax
                for (i in -2..2) {
                    val off = i * rx * 0.22f
                    val cx = center.x + dirX * rx * 0.54f + px * off
                    val cy = topCy + dirY * ry * 0.54f + py * off * CakeCanvasDrawer.TILT_Y
                    val s = Offset(cx - ax * rx * 0.85f, cy - ay * ry * 0.85f)
                    val e = Offset(cx + ax * rx * 0.85f, cy + ay * ry * 0.85f)
                    drawLine(scoreDark.copy(alpha = 0.55f), s, e, strokeWidth = scoreW)
                    drawLine(scoreLight.copy(alpha = 0.45f), s + Offset(0f, scoreW * 0.7f), e + Offset(0f, scoreW * 0.7f), strokeWidth = scoreW * 0.6f)
                }
            }
        }
        if (sugarCrystals) {
            val sAngs = floatArrayOf(0.28f, 0.46f, 0.64f, 0.38f, 0.56f, 0.74f, 0.50f)
            val sRads = floatArrayOf(0.52f, 0.42f, 0.54f, 0.72f, 0.76f, 0.66f, 0.60f)
            for (i in sAngs.indices) {
                val p = pt(center, rx, ry, topCy, startAngle, sweepAngle, sAngs[i], sRads[i])
                drawRect(Color.White.copy(alpha = 0.92f), topLeft = p - Offset(rx * 0.022f, rx * 0.022f), size = Size(rx * 0.044f, rx * 0.044f))
            }
        }
    }

    /**
     * Carved pastry leaves / medallion ring with juicy berry compote (Marionberry, Saskatoon).
     */
    fun DrawScope.drawLeafCutoutWreath(
        center: Offset,
        rx: Float,
        ry: Float,
        topCy: Float,
        startAngle: Float,
        sweepAngle: Float,
        crustBase: Color,
        crustWarm: Color,
        crustDark: Color,
        berryFill: Color,
        berryHighlight: Color
    ) {
        val midAngle = startAngle + sweepAngle * 0.5f
        // Glazed berry pool chunks
        val bAngs = floatArrayOf(0.30f, 0.70f, 0.48f, 0.62f, 0.38f)
        val bRads = floatArrayOf(0.54f, 0.54f, 0.76f, 0.38f, 0.38f)
        for (i in bAngs.indices) {
            val bc = pt(center, rx, ry, topCy, startAngle, sweepAngle, bAngs[i], bRads[i])
            drawCircle(berryFill, radius = rx * 0.088f, center = bc)
            drawCircle(berryHighlight.copy(alpha = 0.75f), radius = rx * 0.032f, center = bc - Offset(rx * 0.025f, rx * 0.025f))
        }
        // 3 sculpted golden pastry leaves + center braided medallion
        val leafAngs = floatArrayOf(0.24f, 0.76f, 0.50f)
        val leafRads = floatArrayOf(0.68f, 0.68f, 0.34f)
        for (i in leafAngs.indices) {
            val lp = pt(center, rx, ry, topCy, startAngle, sweepAngle, leafAngs[i], leafRads[i])
            rotate(degrees = startAngle + sweepAngle * leafAngs[i] + 90f, pivot = lp) {
                drawOval(crustDark, topLeft = Offset(lp.x - rx * 0.16f, lp.y - rx * 0.085f), size = Size(rx * 0.32f, rx * 0.17f))
                drawOval(crustWarm, topLeft = Offset(lp.x - rx * 0.14f, lp.y - rx * 0.068f), size = Size(rx * 0.28f, rx * 0.136f))
                drawLine(crustDark.copy(alpha = 0.65f), Offset(lp.x - rx * 0.10f, lp.y), Offset(lp.x + rx * 0.10f, lp.y), strokeWidth = (rx * 0.024f).coerceAtLeast(1f))
            }
        }
        val med = pt(center, rx, ry, topCy, startAngle, sweepAngle, 0.50f, 0.60f)
        drawCircle(crustDark, radius = rx * 0.14f, center = med)
        drawCircle(crustBase, radius = rx * 0.12f, center = med)
        drawCircle(berryFill, radius = rx * 0.055f, center = med)
    }

    /**
     * Chevron herringbone pastry ribbon weave (distinct from 3x3 cross lattice).
     */
    fun DrawScope.drawChevronLatticeStrips(
        center: Offset,
        rx: Float,
        ry: Float,
        topCy: Float,
        startAngle: Float,
        sweepAngle: Float,
        stripBase: Color,
        stripWarm: Color,
        stripDark: Color,
        clipPath: Path
    ) {
        buildWedgeClip(clipPath, center, rx, ry, topCy, startAngle, sweepAngle)
        val stripW = (rx * 0.115f).coerceAtLeast(2.2f)
        clipPath(clipPath) {
            for (row in 0..2) {
                val rBase = 0.32f + row * 0.24f
                val pLeft = pt(center, rx, ry, topCy, startAngle, sweepAngle, 0.05f, rBase - 0.10f)
                val pApex = pt(center, rx, ry, topCy, startAngle, sweepAngle, 0.50f, rBase + 0.12f)
                val pRight = pt(center, rx, ry, topCy, startAngle, sweepAngle, 0.95f, rBase - 0.10f)
                for (pair in arrayOf(pLeft to pApex, pApex to pRight)) {
                    drawLine(Color.Black.copy(alpha = 0.25f), pair.first + Offset(0f, stripW * 0.22f), pair.second + Offset(0f, stripW * 0.22f), strokeWidth = stripW * 1.2f, cap = StrokeCap.Round)
                    drawLine(stripDark, pair.first, pair.second, strokeWidth = stripW * 1.1f, cap = StrokeCap.Round)
                    drawLine(if (row % 2 == 0) stripWarm else stripBase, pair.first, pair.second, strokeWidth = stripW, cap = StrokeCap.Round)
                    drawLine(Color.White.copy(alpha = 0.28f), pair.first, pair.second, strokeWidth = stripW * 0.30f, cap = StrokeCap.Round)
                }
            }
        }
    }

    /**
     * Rolled pinwheel pastry + spiced fruit/currant rings visible in the radial cut face.
     */
    fun DrawScope.drawPinwheelSwirlCut(
        cx: Float,
        topCy: Float,
        botCy: Float,
        topRx: Float,
        topRy: Float,
        botRx: Float,
        botRy: Float,
        cosA: Float,
        sinA: Float,
        fillTopDrop: Float,
        fillBotLift: Float,
        doughColor: Color,
        jamColor: Color,
        fillPath: Path,
        domeLift: Float = 0f
    ) {
        drawCutStrata(
            cx, topCy, botCy, topRx, topRy, botRx, botRy, cosA, sinA,
            fillTopDrop, fillBotLift,
            listOf(0.24f to doughColor, 0.28f to jamColor, 0.22f to doughColor, 0.26f to jamColor),
            fillPath,
            domeLift = domeLift
        )
    }

    /**
     * Five-petal sculpted flaky pastry flowers + jewel fruit chunks (Nigerian jam tart).
     */
    fun DrawScope.drawFlowerCutoutJamTop(
        center: Offset,
        rx: Float,
        ry: Float,
        topCy: Float,
        startAngle: Float,
        sweepAngle: Float,
        petalLight: Color,
        petalDark: Color,
        jamJewel: Color,
        pineappleColor: Color
    ) {
        // Golden diced pineapple chunks embedded in jam
        for (i in 0..3) {
            val p = pt(center, rx, ry, topCy, startAngle, sweepAngle, 0.24f + i * 0.18f, if (i % 2 == 0) 0.42f else 0.76f)
            drawRect(pineappleColor, topLeft = p - Offset(rx * 0.055f, rx * 0.055f), size = Size(rx * 0.11f, rx * 0.11f))
        }
        // Sculpted 5-petal pastry flower blossom in center + side bud
        val flowerCenters = arrayOf(pt(center, rx, ry, topCy, startAngle, sweepAngle, 0.50f, 0.56f), pt(center, rx, ry, topCy, startAngle, sweepAngle, 0.30f, 0.68f))
        val scales = floatArrayOf(1.0f, 0.68f)
        for (fIdx in flowerCenters.indices) {
            val fc = flowerCenters[fIdx]
            val sc = scales[fIdx]
            for (k in 0..4) {
                val pa = k * 72f * DEG_TO_RAD
                val pc = fc + Offset(cos(pa) * rx * 0.095f * sc, sin(pa) * rx * 0.095f * sc)
                drawCircle(petalDark, radius = rx * 0.072f * sc, center = pc + Offset(0f, rx * 0.015f))
                drawCircle(petalLight, radius = rx * 0.064f * sc, center = pc)
            }
            drawCircle(jamJewel, radius = rx * 0.055f * sc, center = fc)
        }
    }

    /**
     * Snowy rolled sweet-cheese cylinders nestled in ruby rose syrup & emerald pistachios (Halawet El Jibn).
     */
    fun DrawScope.drawRolledCheeseCylinders(
        center: Offset,
        rx: Float,
        ry: Float,
        topCy: Float,
        startAngle: Float,
        sweepAngle: Float,
        cheeseWhite: Color,
        cheeseShadow: Color,
        syrupRose: Color,
        pistachioGreen: Color
    ) {
        val midAngle = startAngle + sweepAngle * 0.5f
        drawArc(
            color = syrupRose.copy(alpha = 0.85f),
            startAngle = startAngle + 8f,
            sweepAngle = sweepAngle - 16f,
            useCenter = true,
            topLeft = Offset(center.x - rx * 0.78f, topCy - ry * 0.78f),
            size = Size(rx * 1.56f, ry * 1.56f)
        )
        for (i in -1..1) {
            val c = pt(center, rx, ry, topCy, startAngle, sweepAngle, 0.50f + i * 0.16f, if (i == 0) 0.52f else 0.62f)
            rotate(degrees = midAngle + 90f, pivot = c) {
                drawOval(cheeseShadow, topLeft = Offset(c.x - rx * 0.18f, c.y - rx * 0.068f + 2f), size = Size(rx * 0.36f, rx * 0.136f))
                drawOval(cheeseWhite, topLeft = Offset(c.x - rx * 0.17f, c.y - rx * 0.062f), size = Size(rx * 0.34f, rx * 0.124f))
                drawCircle(pistachioGreen, radius = rx * 0.042f, center = Offset(c.x + rx * 0.13f, c.y))
            }
        }
    }
}

