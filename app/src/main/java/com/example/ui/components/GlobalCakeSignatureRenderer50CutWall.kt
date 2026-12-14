package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.game.CakeFlavor
import com.example.game.SignatureLook
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal object GlobalCakeSignatureRenderer50CutWall {
    private const val DEG_TO_RAD = (PI / 180.0).toFloat()

    fun DrawScope.drawGlobalCake50CutBand(
        cx: Float,
        topCy: Float,
        edgeX: Float,
        edgeY: Float,
        wallHeight: Float,
        flavor: CakeFlavor,
        fillPath: Path
    ): Boolean {
        when (flavor.signatureLook) {
            SignatureLook.MILLE_FEUILLE_FEATHER -> {
                // 3 puff pastry tiers + 2 thick yellow vanilla pastry cream layers
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.22f, 0.44f, Color(0xFFFEF08A), fillPath)
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.58f, 0.80f, Color(0xFFFEF08A), fillPath)
                return true
            }
            SignatureLook.PARIS_BREST_WHEEL -> {
                // Airy choux hollow + thick nutty praline mousseline center
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.30f, 0.70f, Color(0xFF9A5218), fillPath)
                return true
            }
            SignatureLook.MONT_BLANC_VERMICELLI -> {
                // White Chantilly & crisp cocoa meringue core inside chestnut outer coat
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.28f, 0.62f, Color.White, fillPath)
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.62f, 0.82f, Color(0xFF4E342E), fillPath)
                return true
            }
            SignatureLook.FRAISIER_BERRY_WALL -> {
                // Pistachio mousseline band + jewel ruby strawberry halves inside
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.24f, 0.74f, Color(0xFF86EFAC), fillPath)
                val mx = (cx + edgeX) * 0.52f
                val my = (topCy + edgeY) * 0.52f + wallHeight * 0.48f
                drawCircle(Color(0xFFE11D48), radius = (wallHeight * 0.17f).coerceAtLeast(2.2f), center = Offset(mx, my))
                return true
            }
            SignatureLook.BAUMKUCHEN_TREE_RINGS -> {
                // Signature thin vertical/horizontal tree-ring cake stripes
                for (layer in 0..5) {
                    val topF = 0.12f + layer * 0.14f
                    val col = if (layer % 2 == 0) Color(0xFFD97706) else Color(0xFFFEF08A)
                    drawStripe(cx, topCy, edgeX, edgeY, wallHeight, topF, topF + 0.06f, col, fillPath)
                }
                return true
            }
            SignatureLook.BIENENSTICH_ALMOND_CRUST -> {
                // Thick creamy Bavarian vanilla custard layer between yeast brioche
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.34f, 0.72f, Color(0xFFFFF8DB), fillPath)
                return true
            }
            SignatureLook.FRANKFURTER_KRANZ_BRITTLE -> {
                // Triple buttercream + redcurrant tart jam band
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.28f, 0.44f, Color(0xFFFFF8EB), fillPath)
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.58f, 0.74f, Color(0xFFBE123C), fillPath)
                return true
            }
            SignatureLook.ESTERHAZY_SPIDERWEB -> {
                // 5 alternating walnut meringue & spiced cognac cream stripes
                for (layer in 0..4) {
                    val topF = 0.14f + layer * 0.16f
                    val col = if (layer % 2 == 0) Color(0xFFD99A4E) else Color(0xFFFFFBEB)
                    drawStripe(cx, topCy, edgeX, edgeY, wallHeight, topF, topF + 0.08f, col, fillPath)
                }
                return true
            }
            SignatureLook.VICTORIA_SPONGE_JAM -> {
                // Snow-white clotted cream + vivid ruby raspberry jam twin center
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.34f, 0.52f, Color.White, fillPath)
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.52f, 0.68f, Color(0xFFE11D48), fillPath)
                return true
            }
            SignatureLook.BATTENBERG_CHECKER_GRID -> {
                // Signature 2x2 pink & gold checkerboard cut face
                val midX = (cx + edgeX) * 0.5f
                val midY = (topCy + edgeY) * 0.5f
                drawSubQuad(cx, topCy, midX, midY, wallHeight, 0.16f, 0.50f, Color(0xFFEC4899), fillPath)
                drawSubQuad(midX, midY, edgeX, edgeY, wallHeight, 0.16f, 0.50f, Color(0xFFFDE047), fillPath)
                drawSubQuad(cx, topCy, midX, midY, wallHeight, 0.50f, 0.84f, Color(0xFFFDE047), fillPath)
                drawSubQuad(midX, midY, edgeX, edgeY, wallHeight, 0.50f, 0.84f, Color(0xFFEC4899), fillPath)
                return true
            }
            SignatureLook.DUNDEE_ALMOND_RING -> {
                // Dark fruitcake crumb dotted with golden sultanas & orange marmalade band
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.44f, 0.56f, Color(0xFFD97706), fillPath)
                drawCircle(Color(0xFFFEF08A), radius = (wallHeight * 0.08f).coerceAtLeast(1.4f), center = Offset((cx + edgeX) * 0.45f, (topCy + edgeY) * 0.45f + wallHeight * 0.28f))
                drawCircle(Color(0xFF451A03), radius = (wallHeight * 0.08f).coerceAtLeast(1.4f), center = Offset((cx + edgeX) * 0.65f, (topCy + edgeY) * 0.65f + wallHeight * 0.72f))
                return true
            }
            SignatureLook.BARA_BRITH_TEA_GLAZE -> {
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.40f, 0.60f, Color(0xFF311020), fillPath)
                drawCircle(Color(0xFFEA580C), radius = (wallHeight * 0.07f).coerceAtLeast(1.3f), center = Offset((cx + edgeX) * 0.52f, (topCy + edgeY) * 0.52f + wallHeight * 0.30f))
                return true
            }
            SignatureLook.CASSATA_CANDIED_FRUITS -> {
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.28f, 0.74f, Color(0xFFFEF9C3), fillPath)
                drawCircle(Color(0xFF3E1C0B), radius = (wallHeight * 0.07f).coerceAtLeast(1.3f), center = Offset((cx + edgeX) * 0.42f, (topCy + edgeY) * 0.42f + wallHeight * 0.50f))
                drawCircle(Color(0xFFEF4444), radius = (wallHeight * 0.07f).coerceAtLeast(1.3f), center = Offset((cx + edgeX) * 0.66f, (topCy + edgeY) * 0.66f + wallHeight * 0.52f))
                return true
            }
            SignatureLook.CAPRESE_ALMOND_DUST -> {
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.42f, 0.62f, Color(0xFF5A2E1A), fillPath)
                return true
            }
            SignatureLook.POLVORON_CINNAMON_STAR -> {
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.40f, 0.60f, Color(0xFFB45309), fillPath)
                return true
            }
            SignatureLook.KLADDKAKA_GOOEY_CENTER -> {
                // Fudgy molten chocolate center core
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.28f, 0.74f, Color(0xFF140704), fillPath)
                return true
            }
            SignatureLook.KVAEFJORD_MERINGUE_ALMOND -> {
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.20f, 0.42f, Color(0xFFFAF0DC), fillPath)
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.50f, 0.74f, Color(0xFFFACC15), fillPath)
                return true
            }
            SignatureLook.MARLENKA_WALNUT_DRIP -> {
                for (layer in 0..4) {
                    val topF = 0.14f + layer * 0.16f
                    val col = if (layer % 2 == 0) Color(0xFFFEF3C7) else Color(0xFF78350F)
                    drawStripe(cx, topCy, edgeX, edgeY, wallHeight, topF, topF + 0.08f, col, fillPath)
                }
                return true
            }
            SignatureLook.HOKKAIDO_ICHIGO_CREPE -> {
                for (layer in 0..4) {
                    val topF = 0.14f + layer * 0.16f
                    val col = if (layer % 2 == 0) Color.White else Color(0xFFE11D48)
                    drawStripe(cx, topCy, edgeX, edgeY, wallHeight, topF, topF + 0.08f, col, fillPath)
                }
                return true
            }
            SignatureLook.KUROMAME_KINAKO_CAKE -> {
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.30f, 0.52f, Color(0xFFFFF8EB), fillPath)
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.60f, 0.78f, Color(0xFF26120B), fillPath)
                return true
            }
            SignatureLook.TAIWANESE_CHEESE_JIGGLE -> {
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.42f, 0.62f, Color(0xFFFB923C), fillPath)
                return true
            }
            SignatureLook.BOBA_BROWN_SUGAR_PEARL -> {
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.34f, 0.54f, Color(0xFF451A03), fillPath)
                drawCircle(Color(0xFF1F0D04), radius = (wallHeight * 0.09f).coerceAtLeast(1.5f), center = Offset((cx + edgeX) * 0.48f, (topCy + edgeY) * 0.48f + wallHeight * 0.76f))
                drawCircle(Color(0xFF1F0D04), radius = (wallHeight * 0.09f).coerceAtLeast(1.5f), center = Offset((cx + edgeX) * 0.68f, (topCy + edgeY) * 0.68f + wallHeight * 0.76f))
                return true
            }
            SignatureLook.BINGSU_INJEOLMI_MOCHI -> {
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.28f, 0.46f, Color.White, fillPath)
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.56f, 0.74f, Color(0xFF7F1D1D), fillPath)
                return true
            }
            SignatureLook.SANS_RIVAL_CASHEW -> {
                for (layer in 0..4) {
                    val topF = 0.14f + layer * 0.16f
                    val col = if (layer % 2 == 0) Color(0xFFFFFBEB) else Color(0xFFD97706)
                    drawStripe(cx, topCy, edgeX, edgeY, wallHeight, topF, topF + 0.08f, col, fillPath)
                }
                return true
            }
            SignatureLook.BRAZO_CUSTARD_MERINGUE -> {
                // Fluffy snow meringue wrapping thick bright golden egg-yolk yema core
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.30f, 0.70f, Color(0xFFFACC15), fillPath)
                return true
            }
            SignatureLook.ONDEH_GULA_MELAKA_CAKE -> {
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.34f, 0.62f, Color(0xFF5C2808), fillPath)
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.72f, 0.84f, Color.White, fillPath)
                return true
            }
            SignatureLook.BANH_BO_NUONG_HONEYCOMB -> {
                // Iconic emerald tapioca honeycomb texture dots along cut face
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.42f, 0.58f, Color(0xFF065F46), fillPath)
                for (i in 0..3) {
                    val mx = cx + (edgeX - cx) * (0.25f + i * 0.18f)
                    val my = topCy + (edgeY - topCy) * (0.25f + i * 0.18f) + wallHeight * (0.25f + (i % 2) * 0.45f)
                    drawCircle(Color(0xFF064E3B), radius = (wallHeight * 0.06f).coerceAtLeast(1.2f), center = Offset(mx, my))
                }
                return true
            }
            SignatureLook.CHA_YEN_CREPE_STACK -> {
                for (layer in 0..4) {
                    val topF = 0.14f + layer * 0.16f
                    val col = if (layer % 2 == 0) Color(0xFFFEF3C7) else Color(0xFFEA580C)
                    drawStripe(cx, topCy, edgeX, edgeY, wallHeight, topF, topF + 0.08f, col, fillPath)
                }
                return true
            }
            SignatureLook.SHAHI_TUKDA_SAFFRON -> {
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.32f, 0.64f, Color(0xFFFEF3C7), fillPath)
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.72f, 0.86f, Color(0xFF16A34A), fillPath)
                return true
            }
            SignatureLook.SRI_LANKAN_LOVE_SEMOLINA -> {
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.40f, 0.60f, Color(0xFF7C2D12), fillPath)
                drawCircle(Color(0xFFFDA4AF), radius = (wallHeight * 0.07f).coerceAtLeast(1.3f), center = Offset((cx + edgeX) * 0.52f, (topCy + edgeY) * 0.52f + wallHeight * 0.28f))
                return true
            }
            SignatureLook.LAMINGTON_COCONUT_CHOC -> {
                // White sponge + bright raspberry jam center + chocolate edge coat
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.42f, 0.60f, Color(0xFFE11D48), fillPath)
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.86f, 1.00f, Color(0xFF2B120E), fillPath)
                return true
            }
            SignatureLook.HOKEY_POKEY_HONEYCOMB -> {
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.36f, 0.64f, Color(0xFFB45309), fillPath)
                drawCircle(Color(0xFFFACC15), radius = (wallHeight * 0.08f).coerceAtLeast(1.4f), center = Offset((cx + edgeX) * 0.50f, (topCy + edgeY) * 0.50f + wallHeight * 0.50f))
                return true
            }
            SignatureLook.GERMAN_CHOC_COCONUT_PECAN -> {
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.30f, 0.46f, Color(0xFFD99A4E), fillPath)
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.60f, 0.76f, Color(0xFFD99A4E), fillPath)
                return true
            }
            SignatureLook.HUMMINGBIRD_PINEAPPLE_SPICE -> {
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.32f, 0.52f, Color(0xFFFFF8EB), fillPath)
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.62f, 0.78f, Color(0xFFFACC15), fillPath)
                return true
            }
            SignatureLook.BOSTON_CREAM_GANACHE_CAKE -> {
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.34f, 0.66f, Color(0xFFFDE047), fillPath)
                return true
            }
            SignatureLook.NANAIMO_CUSTARD_CHOC -> {
                // Iconic 3-layer Nanaimo bar: dark choc top, bright canary custard mid, wafer base
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.24f, 0.64f, Color(0xFFFACC15), fillPath)
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.64f, 1.00f, Color(0xFF2B1206), fillPath)
                return true
            }
            SignatureLook.KEY_WEST_LIME_COCONUT -> {
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.34f, 0.62f, Color(0xFF84CC16), fillPath)
                return true
            }
            SignatureLook.BOLO_DE_ROLO_SPIRAL -> {
                // Tight thin spiral stripes of guava & golden cake
                for (layer in 0..5) {
                    val topF = 0.12f + layer * 0.14f
                    val col = if (layer % 2 == 0) Color(0xFFE11D48) else Color(0xFFF3D59B)
                    drawStripe(cx, topCy, edgeX, edgeY, wallHeight, topF, topF + 0.06f, col, fillPath)
                }
                return true
            }
            SignatureLook.CENOURA_CHOC_CRACKLE -> {
                // Vivid orange carrot crumb + thick fudge layer
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.24f, 0.44f, Color(0xFF2B1206), fillPath)
                return true
            }
            SignatureLook.CHAJA_PEACH_CRUSH -> {
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.26f, 0.46f, Color(0xFFC2783B), fillPath)
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.58f, 0.76f, Color(0xFFFDBA74), fillPath)
                return true
            }
            SignatureLook.MILHOJAS_DULCE_TOWER -> {
                for (layer in 0..4) {
                    val topF = 0.14f + layer * 0.16f
                    val col = if (layer % 2 == 0) Color(0xFF78350F) else Color(0xFFF6D792)
                    drawStripe(cx, topCy, edgeX, edgeY, wallHeight, topF, topF + 0.08f, col, fillPath)
                }
                return true
            }
            SignatureLook.CUBAN_CAPUCHINO_SYRUP -> {
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.40f, 0.62f, Color(0xFFD97706), fillPath)
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.84f, 1.00f, Color(0xFF9A3412), fillPath)
                return true
            }
            SignatureLook.REVANI_LEMON_SEMOLINA -> {
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.26f, 0.48f, Color(0xFFFFFBEB), fillPath)
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.72f, 0.90f, Color(0xFFCA8A04), fillPath)
                return true
            }
            SignatureLook.MOZAIK_PASTA_CHOC -> {
                // Signature geometric pale biscuit chunks inside dark chocolate mosaic
                val m1 = Offset((cx + edgeX) * 0.36f, (topCy + edgeY) * 0.36f + wallHeight * 0.40f)
                val m2 = Offset((cx + edgeX) * 0.64f, (topCy + edgeY) * 0.64f + wallHeight * 0.62f)
                val r = (wallHeight * 0.14f).coerceAtLeast(2.0f)
                drawRect(Color(0xFFE5C487), topLeft = m1 - Offset(r, r * 0.7f), size = Size(r * 2f, r * 1.4f))
                drawRect(Color(0xFFFEF3C7), topLeft = m2 - Offset(r, r * 0.7f), size = Size(r * 2f, r * 1.4f))
                return true
            }
            SignatureLook.MAAMOUL_ORANGE_DATE -> {
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.36f, 0.64f, Color(0xFF3E1806), fillPath)
                return true
            }
            SignatureLook.KUNAFA_LOTUS_SPREAD -> {
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.28f, 0.56f, Color(0xFF9A3412), fillPath)
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.74f, 0.96f, Color(0xFFFDE047), fillPath)
                return true
            }
            SignatureLook.MAKROUDH_SESAME_DATE -> {
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.38f, 0.66f, Color(0xFF451A03), fillPath)
                return true
            }
            SignatureLook.BOFROT_NUTMEG_GLAZE -> {
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.42f, 0.60f, Color(0xFF92400E), fillPath)
                return true
            }
            SignatureLook.KENYAN_PASSION_MANGO -> {
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.30f, 0.50f, Color(0xFFFB923C), fillPath)
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.58f, 0.76f, Color(0xFF7E22CE), fillPath)
                return true
            }
            SignatureLook.KOEKSISTER_CINNAMON_BRAID -> {
                drawStripe(cx, topCy, edgeX, edgeY, wallHeight, 0.42f, 0.62f, Color(0xFFC2410C), fillPath)
                return true
            }
            else -> return false
        }
    }

    fun DrawScope.drawGlobalCake50OuterWall(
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
            SignatureLook.MILLE_FEUILLE_FEATHER,
            SignatureLook.MILHOJAS_DULCE_TOWER,
            SignatureLook.SANS_RIVAL_CASHEW -> {
                for (stripe in 1..4) {
                    val frac = stripe * 0.19f
                    val col = if (stripe % 2 == 1) flavor.fillingColor else flavor.sideColor
                    drawArc(col, startAngle + 1.5f, sweepAngle - 3f, false, Offset(center.x - cakeRx, topCy + wallHeight * frac - cakeRy), Size(cakeRx * 2f, cakeRy * 2f), style = Stroke(width = (wallHeight * 0.13f).coerceAtLeast(1.8f)))
                }
                return true
            }
            SignatureLook.FRAISIER_BERRY_WALL -> {
                drawPath(fillPath, color = Color(0xFF86EFAC))
                for (i in 0..3) {
                    val f = (i + 0.5f) / 4f
                    val ang = (startAngle + sweepAngle * f) * DEG_TO_RAD
                    val sx = center.x + cakeRx * 0.99f * cos(ang)
                    val sy = topCy + cakeRy * 0.99f * sin(ang) + wallHeight * 0.50f
                    drawCircle(Color(0xFFE11D48), radius = (cakeRx * 0.068f).coerceAtLeast(2.0f), center = Offset(sx, sy))
                    drawCircle(Color(0xFFFDA4AF), radius = (cakeRx * 0.03f).coerceAtLeast(1.0f), center = Offset(sx, sy))
                }
                return true
            }
            SignatureLook.BAUMKUCHEN_TREE_RINGS,
            SignatureLook.ESTERHAZY_SPIDERWEB,
            SignatureLook.MARLENKA_WALNUT_DRIP,
            SignatureLook.HOKKAIDO_ICHIGO_CREPE,
            SignatureLook.CHA_YEN_CREPE_STACK,
            SignatureLook.BOLO_DE_ROLO_SPIRAL -> {
                for (stripe in 1..5) {
                    val frac = stripe * 0.155f
                    val col = if (stripe % 2 == 1) flavor.fillingColor else flavor.sideColor
                    drawArc(col, startAngle + 1.5f, sweepAngle - 3f, false, Offset(center.x - cakeRx, topCy + wallHeight * frac - cakeRy), Size(cakeRx * 2f, cakeRy * 2f), style = Stroke(width = (wallHeight * 0.09f).coerceAtLeast(1.5f)))
                }
                return true
            }
            SignatureLook.NANAIMO_CUSTARD_CHOC -> {
                drawArc(Color(0xFFFACC15), startAngle + 1f, sweepAngle - 2f, false, Offset(center.x - cakeRx, topCy + wallHeight * 0.44f - cakeRy), Size(cakeRx * 2f, cakeRy * 2f), style = Stroke(width = (wallHeight * 0.36f).coerceAtLeast(2.4f)))
                drawArc(Color(0xFF2B1206), startAngle + 1f, sweepAngle - 2f, false, Offset(center.x - cakeRx, topCy + wallHeight * 0.80f - cakeRy), Size(cakeRx * 2f, cakeRy * 2f), style = Stroke(width = (wallHeight * 0.28f).coerceAtLeast(2.0f)))
                return true
            }
            SignatureLook.LAMINGTON_COCONUT_CHOC,
            SignatureLook.CHAJA_PEACH_CRUSH,
            SignatureLook.ONDEH_GULA_MELAKA_CAKE,
            SignatureLook.KEY_WEST_LIME_COCONUT -> {
                drawPath(fillPath, color = flavor.fillingColor)
                for (i in 0..5) {
                    val f = (i + 0.5f) / 6f
                    val ang = (startAngle + sweepAngle * f) * DEG_TO_RAD
                    val sx = center.x + cakeRx * 0.99f * cos(ang)
                    val sy = topCy + cakeRy * 0.99f * sin(ang) + wallHeight * (0.28f + (i % 3) * 0.24f)
                    drawCircle(Color.White, radius = (cakeRx * 0.042f).coerceAtLeast(1.5f), center = Offset(sx, sy))
                }
                return true
            }
            SignatureLook.KUNAFA_LOTUS_SPREAD -> {
                drawPath(fillPath, color = Color(0xFF9A3412))
                drawArc(Color(0xFFFDE047), startAngle + 1f, sweepAngle - 2f, false, Offset(center.x - cakeRx, topCy + wallHeight * 0.84f - cakeRy), Size(cakeRx * 2f, cakeRy * 2f), style = Stroke(width = (wallHeight * 0.20f).coerceAtLeast(2.0f)))
                return true
            }
            SignatureLook.MOZAIK_PASTA_CHOC -> {
                for (i in 0..4) {
                    val f = (i + 0.5f) / 5f
                    val ang = (startAngle + sweepAngle * f) * DEG_TO_RAD
                    val sx = center.x + cakeRx * 0.99f * cos(ang)
                    val sy = topCy + cakeRy * 0.99f * sin(ang) + wallHeight * (0.34f + (i % 2) * 0.30f)
                    drawRect(Color(0xFFFEF3C7), topLeft = Offset(sx - cakeRx * 0.04f, sy - cakeRx * 0.03f), size = Size(cakeRx * 0.08f, cakeRx * 0.06f))
                }
                return true
            }
            else -> return false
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

    private fun DrawScope.drawSubQuad(
        x1: Float,
        y1: Float,
        x2: Float,
        y2: Float,
        wallHeight: Float,
        topF: Float,
        botF: Float,
        color: Color,
        fillPath: Path
    ) {
        fillPath.reset()
        fillPath.moveTo(x1, y1 + wallHeight * topF)
        fillPath.lineTo(x2, y2 + wallHeight * topF)
        fillPath.lineTo(x2, y2 + wallHeight * botF)
        fillPath.lineTo(x1, y1 + wallHeight * botF)
        fillPath.close()
        drawPath(fillPath, color = color)
    }
}
