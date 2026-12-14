package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import com.example.game.CakeFlavor
import com.example.game.SignatureLook
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Multi-strata radial cut cross-sections and bespoke 3D outer wall textures
 * for all 75 global artisanal pies (#75-#149).
 */
internal object GlobalPieSignatureRendererCutWall {
    private const val DEG_TO_RAD = (PI / 180.0).toFloat()

    fun DrawScope.drawGlobalPieCutFilling(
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
        domeLift: Float,
        meringueLift: Float,
        flavor: CakeFlavor,
        fillPath: Path
    ): Boolean {
        val effLift = if (domeLift > 0.5f) domeLift else meringueLift * 0.65f
        fun strata(vararg layers: Pair<Float, Color>) {
            with(PieSculptPrimitives) {
                drawCutStrata(
                    center.x, topCy, botCy, topRx, topRy, botRx, botRy, cosA, sinA,
                    fillTopDrop, fillBotLift, layers.toList(), fillPath, domeLift = effLift
                )
            }
        }
        fun fruitChunks(chunkColor: Color, hiColor: Color) {
            with(PieSculptPrimitives) {
                drawCutFruitChunks(
                    center.x, topCy, botCy, topRx, topRy, botRx, botRy, cosA, sinA,
                    fillTopDrop, fillBotLift, chunkColor, hiColor
                )
            }
        }

        return when (flavor.signatureLook) {
            // Europe & British Isles (#75..#98)
            SignatureLook.TREACLE_CRUMB_LATTICE -> {
                strata(0.45f to Color(0xFFD97706), 0.55f to Color(0xFF78350F))
                true
            }
            SignatureLook.BAKEWELL_FONDANT_CHERRY -> {
                strata(0.22f to Color(0xFFFFFBF8), 0.48f to Color(0xFFF3D4A0), 0.30f to Color(0xFFBE123C))
                true
            }
            SignatureLook.BANBURY_SUGAR_DOME -> {
                strata(0.28f to Color(0xFFF3D598), 0.54f to Color(0xFF3F1D2B), 0.18f to Color(0xFFC8873D))
                true
            }
            SignatureLook.RHUBARB_STRAWBERRY_WEAVE -> {
                strata(0.50f to Color(0xFFFB7185), 0.50f to Color(0xFFBE123C))
                fruitChunks(Color(0xFF9F1239), Color(0xFFFFE4E6))
                true
            }
            SignatureLook.TARTE_TATIN_SPIRAL -> {
                strata(0.55f to Color(0xFF8C3B0C), 0.45f to Color(0xFF6B2808))
                fruitChunks(Color(0xFFD97706), Color(0xFFFEF08A))
                true
            }
            SignatureLook.NORMAN_APPLE_ROSETTE -> {
                strata(0.40f to Color(0xFFFEF3C7), 0.60f to Color(0xFFD99A4E))
                fruitChunks(Color(0xFFFDE68A), Color.White)
                true
            }
            SignatureLook.LYON_PINK_PRALINE -> {
                strata(0.45f to Color(0xFFE11D48), 0.55f to Color(0xFF9F1239))
                fruitChunks(Color(0xFFFB7185), Color(0xFFFFF1F2))
                true
            }
            SignatureLook.MIRABELLE_PLUM_CROWN -> {
                strata(0.50f to Color(0xFFFACC15), 0.50f to Color(0xFFFEF3C7))
                fruitChunks(Color(0xFFEA580C), Color(0xFFFEF08A))
                true
            }
            SignatureLook.GANACHE_MALDON_GOLD -> {
                strata(0.65f to Color(0xFF1A0D0A), 0.35f to Color(0xFF3E2218))
                true
            }
            SignatureLook.TORTA_NONNA_PINENUT -> {
                strata(0.24f to Color(0xFFE5B26B), 0.56f to Color(0xFFFDE047), 0.20f to Color(0xFFC2823D))
                true
            }
            SignatureLook.APRICOT_CROSTATA_BARS -> {
                strata(0.60f to Color(0xFFF97316), 0.40f to Color(0xFFEA580C))
                fruitChunks(Color(0xFFC2410C), Color(0xFFFFEDD5))
                true
            }
            SignatureLook.PASTICCIOTTO_AMARENA -> {
                strata(0.25f to Color(0xFFC97828), 0.55f to Color(0xFFFEF9C3), 0.20f to Color(0xFFA65B1A))
                fruitChunks(Color(0xFF881337), Color(0xFFFDA4AF))
                true
            }
            SignatureLook.CAPRI_RICOTTA_CITRON -> {
                strata(0.55f to Color(0xFFFFFBEB), 0.45f to Color(0xFFFEF08A))
                true
            }
            SignatureLook.SANTIAGO_CROSS_ALMOND -> {
                strata(0.18f to Color(0xFFFFFBEB), 0.82f to Color(0xFFE5A952))
                true
            }
            SignatureLook.LINZER_HAZELNUT_WEAVE -> {
                strata(0.55f to Color(0xFF9F1239), 0.45f to Color(0xFF8D5524))
                true
            }
            SignatureLook.VIENNESE_STRUDEL_LAYERS -> {
                with(PieSculptPrimitives) {
                    drawPinwheelSwirlCut(
                        center.x, topCy, botCy, topRx, topRy, botRx, botRy, cosA, sinA,
                        fillTopDrop, fillBotLift, Color(0xFFC88236), Color(0xFF9A3412), fillPath, domeLift = effLift
                    )
                }
                true
            }
            SignatureLook.ENGADIN_WALNUT_STAMP -> {
                strata(0.25f to Color(0xFFC98232), 0.55f to Color(0xFF6B2D0B), 0.20f to Color(0xFF9C5E1A))
                fruitChunks(Color(0xFF92400E), Color(0xFFFDE68A))
                true
            }
            SignatureLook.DUTCH_APPELTAART_GRID -> {
                strata(0.55f to Color(0xFFC2410C), 0.45f to Color(0xFF7C2D12))
                fruitChunks(Color(0xFFFDE68A), Color(0xFFFFEDD5))
                true
            }
            SignatureLook.LIMBURG_RICE_COCOA -> {
                strata(0.32f to Color.White, 0.68f to Color(0xFFFAF5E8))
                true
            }
            SignatureLook.SWEDISH_SMULPAJ_CRUMBLE -> {
                strata(0.30f to Color(0xFFFDE68A), 0.70f to Color(0xFF312E81))
                fruitChunks(Color(0xFF1E1B4B), Color(0xFFA5B4FC))
                true
            }
            SignatureLook.DANISH_RASPBERRY_PEARLS -> {
                strata(0.20f to Color(0xFFF472B6), 0.28f to Color(0xFFE2AD65), 0.26f to Color(0xFFE11D48), 0.26f to Color(0xFFE2AD65))
                true
            }
            SignatureLook.POLISH_SZARLOTKA_CLOUD -> {
                strata(0.34f to Color.White, 0.48f to Color(0xFFD97706), 0.18f to Color(0xFFCA8C45))
                fruitChunks(Color(0xFFF59E0B), Color(0xFFFFF8EB))
                true
            }
            SignatureLook.GALAKTOBOUREKO_PHYLLO -> {
                strata(0.30f to Color(0xFFFBBF24), 0.55f to Color(0xFFFEF3C7), 0.15f to Color(0xFFD97706))
                true
            }
            SignatureLook.BOUGATSA_CINNAMON_DUST -> {
                strata(0.28f to Color(0xFFF3D598), 0.54f to Color(0xFFFDE68A), 0.18f to Color(0xFFC8873D))
                true
            }

            // Americas & Caribbean (#99..#119)
            SignatureLook.GEORGIA_PEACH_LATTICE -> {
                strata(0.50f to Color(0xFFFDBA74), 0.50f to Color(0xFFC2410C))
                fruitChunks(Color(0xFFEA580C), Color(0xFFFFEDD5))
                true
            }
            SignatureLook.MARIONBERRY_DEEP_WEAVE -> {
                strata(0.55f to Color(0xFF2E1065), 0.45f to Color(0xFF0F051E))
                fruitChunks(Color(0xFF581C87), Color(0xFFD8B4FE))
                true
            }
            SignatureLook.BOSTON_CUSTARD_MIRROR -> {
                strata(0.34f to Color(0xFF2B140D), 0.66f to Color(0xFFFDE047))
                true
            }
            SignatureLook.MISSISSIPPI_MUD_CRUNCH -> {
                strata(0.26f to Color(0xFFFFFBEB), 0.40f to Color(0xFF3E2218), 0.34f to Color(0xFF120907))
                true
            }
            SignatureLook.BANANA_WAFER_MERINGUE -> {
                strata(0.34f to Color.White, 0.42f to Color(0xFFFEF08A), 0.24f to Color(0xFFD49A56))
                true
            }
            SignatureLook.COCONUT_SHAVINGS_DOME -> {
                strata(0.36f to Color(0xFFFDFBF7), 0.64f to Color(0xFFFEF9C3))
                true
            }
            SignatureLook.BUCKEYE_PEANUT_SWIRL -> {
                strata(0.32f to Color(0xFF1F0D04), 0.68f to Color(0xFFD99A4E))
                true
            }
            SignatureLook.PRAIRIE_RHUBARB_CUSTARD -> {
                strata(0.45f to Color(0xFFFFF1F2), 0.55f to Color(0xFFE11D48))
                fruitChunks(Color(0xFFBE123C), Color(0xFFFDA4AF))
                true
            }
            SignatureLook.QUEBEC_MAPLE_CRACKLE -> {
                strata(0.45f to Color(0xFF9A5218), 0.55f to Color(0xFF78350F))
                true
            }
            SignatureLook.SASKATOON_LEAF_DOME -> {
                strata(0.25f to Color(0xFFC98B44), 0.55f to Color(0xFF581C87), 0.20f to Color(0xFF3B0764))
                fruitChunks(Color(0xFF3B0764), Color(0xFFE9D5FF))
                true
            }
            SignatureLook.MEXICAN_ELOTE_GOLD -> {
                strata(0.25f to Color(0xFFFDE047), 0.75f to Color(0xFFCA8A04))
                true
            }
            SignatureLook.GUAYABA_LIME_CREAM -> {
                strata(0.52f to Color(0xFFFBCFE8), 0.48f to Color(0xFFDB2777))
                true
            }
            SignatureLook.CARLOTA_MARIA_LIME -> {
                strata(0.26f to Color(0xFFD9F99D), 0.24f to Color(0xFFE5C487), 0.26f to Color(0xFFECFCCB), 0.24f to Color(0xFFE5C487))
                true
            }
            SignatureLook.CUBAN_GUAVA_PUFF -> {
                strata(0.20f to Color(0xFFE7B36E), 0.42f to Color(0xFFE11D48), 0.38f to Color.White)
                true
            }
            SignatureLook.JAMAICAN_GIZZADA_SPICE -> {
                strata(0.50f to Color(0xFF78350F), 0.50f to Color(0xFF451A03))
                true
            }
            SignatureLook.COCO_FLAN_CARAMEL -> {
                strata(0.26f to Color(0xFF78350F), 0.74f to Color(0xFFFFFBEB))
                true
            }
            SignatureLook.TRINIDAD_CURRANT_WEAVE -> {
                with(PieSculptPrimitives) {
                    drawPinwheelSwirlCut(
                        center.x, topCy, botCy, topRx, topRy, botRx, botRy, cosA, sinA,
                        fillTopDrop, fillBotLift, Color(0xFFB46B2A), Color(0xFF2D0A18), fillPath, domeLift = effLift
                    )
                }
                true
            }
            SignatureLook.PERUVIAN_LUCUMA_CURL -> {
                strata(0.65f to Color(0xFFE07A22), 0.35f to Color(0xFF38160B))
                true
            }
            SignatureLook.SUSPIRO_PORT_MERINGUE -> {
                strata(0.40f to Color(0xFFFCE7F3), 0.60f to Color(0xFF9A5218))
                true
            }
            SignatureLook.PATAGONIAN_KUCHEN_BERRY -> {
                strata(0.45f to Color(0xFFE11D48), 0.55f to Color(0xFFFEF3C7))
                fruitChunks(Color(0xFF9F1239), Color(0xFFFDA4AF))
                true
            }
            SignatureLook.TORTA_HOLANDESA_COLLAR -> {
                strata(0.28f to Color(0xFF2B140D), 0.72f to Color(0xFFFEF3C7))
                true
            }

            // Asia, Oceania & MENA (#120..#149)
            SignatureLook.HK_EGG_CUSTARD_GLOSS -> {
                strata(0.32f to Color(0xFFFFE57F), 0.68f to Color(0xFFFBBF24))
                true
            }
            SignatureLook.KUROGOMA_GOLD_TART -> {
                strata(0.58f to Color(0xFF475569), 0.42f to Color(0xFF1E293B))
                true
            }
            SignatureLook.KYOTO_YUZU_FLAME -> {
                strata(0.38f to Color(0xFFFFFBEB), 0.62f to Color(0xFFFACC15))
                true
            }
            SignatureLook.OKINAWA_BENI_IMO_RIPPLE -> {
                strata(0.55f to Color(0xFF9333EA), 0.45f to Color(0xFF6B21A8))
                true
            }
            SignatureLook.TARO_COCONUT_CUBES -> {
                strata(0.55f to Color(0xFFDDD6FE), 0.45f to Color(0xFF7C3AED))
                true
            }
            SignatureLook.NASTAR_PINEAPPLE_DOME -> {
                strata(0.28f to Color(0xFFF5D061), 0.52f to Color(0xFFD97706), 0.20f to Color(0xFFD99A36))
                true
            }
            SignatureLook.YUJA_CITRON_JELLY -> {
                strata(0.36f to Color(0xFFFFCC33), 0.64f to Color(0xFFFFFBF7))
                true
            }
            SignatureLook.INJEOLMI_SOYBEAN_ALMOND -> {
                strata(0.22f to Color(0xFFC99A5B), 0.44f to Color.White, 0.34f to Color(0xFF7F1D1D))
                true
            }
            SignatureLook.FILIPINO_SOUFFLE_SKIN -> {
                strata(0.26f to Color(0xFF7C320B), 0.74f to Color(0xFFFEF08A))
                true
            }
            SignatureLook.UBE_MACAPUNO_LATTICE -> {
                strata(0.45f to Color(0xFF7E22CE), 0.55f to Color(0xFF581C87))
                fruitChunks(Color.White, Color(0xFFE9D5FF))
                true
            }
            SignatureLook.PANDAN_KAYA_SHREDS -> {
                strata(0.55f to Color(0xFF10B981), 0.45f to Color(0xFF047857))
                true
            }
            SignatureLook.BANH_PIA_DURIAN_SPIRAL -> {
                strata(0.24f to Color(0xFFFDF3DC), 0.48f to Color(0xFFFDE047), 0.28f to Color(0xFFEA580C))
                val xTop = center.x + topRx * 0.87f * cosA
                val yMid = ((topCy + fillTopDrop) + (botCy - fillBotLift)) * 0.5f
                drawCircle(Color(0xFFDC2626), radius = ((botCy - topCy) * 0.16f).coerceAtLeast(1.8f), center = Offset((center.x + xTop) * 0.5f, yMid))
                true
            }
            SignatureLook.THAI_SHALLOT_CUSTARD -> {
                strata(0.55f to Color(0xFFF5D061), 0.45f to Color(0xFF7E22CE))
                true
            }
            SignatureLook.MASALA_CHAI_ANISE -> {
                strata(0.50f to Color(0xFFC68346), 0.50f to Color(0xFF78350F))
                true
            }
            SignatureLook.SAFFRON_KULFI_VARK -> {
                strata(0.58f to Color(0xFFFBBF24), 0.42f to Color(0xFF16A34A))
                true
            }
            SignatureLook.ROSE_RASMALAI_PISTACHIO -> {
                strata(0.32f to Color(0xFFFFF1F2), 0.68f to Color(0xFFFDE047))
                true
            }
            SignatureLook.AUSSIE_PASSION_RIPPLE -> {
                strata(0.38f to Color(0xFFFACC15), 0.62f to Color(0xFFEA580C))
                true
            }
            SignatureLook.FEIJOA_CRUMBLE_DOME -> {
                strata(0.28f to Color(0xFFB4783A), 0.54f to Color(0xFF15803D), 0.18f to Color(0xFF94A85B))
                true
            }
            SignatureLook.TAHINI_PEKMEZ_MARBLE -> {
                strata(0.45f to Color(0xFFE7D3A8), 0.55f to Color(0xFF78350F))
                true
            }
            SignatureLook.KAYMAK_APRICOT_CROWN -> {
                strata(0.52f to Color(0xFFFFF8EB), 0.48f to Color(0xFFF59E0B))
                true
            }
            SignatureLook.HALAWET_QISHTA_PISTACHIO -> {
                strata(0.50f to Color(0xFFFFFBF7), 0.50f to Color(0xFFF43F5E))
                true
            }
            SignatureLook.UMM_ALI_RAISIN_PUFF -> {
                strata(0.30f to Color(0xFFE3A857), 0.55f to Color(0xFFFEF9C3), 0.15f to Color(0xFF8C4A1C))
                fruitChunks(Color(0xFF78350F), Color(0xFFFEF08A))
                true
            }
            SignatureLook.KUNAFA_KATAIFI_MANGO -> {
                strata(0.45f to Color(0xFFFFF8EB), 0.55f to Color(0xFFFB923C))
                fruitChunks(Color(0xFFEA580C), Color(0xFFFDE047))
                true
            }
            SignatureLook.BASTILLA_CINNAMON_CROSS -> {
                strata(0.28f to Color(0xFFF3C677), 0.54f to Color(0xFFFB923C), 0.18f to Color(0xFFB46E1E))
                true
            }
            SignatureLook.ATLAS_FIG_THYME -> {
                strata(0.50f to Color(0xFFFEF3C7), 0.50f to Color(0xFFBE185D))
                fruitChunks(Color(0xFF581C87), Color(0xFFF43F5E))
                true
            }
            SignatureLook.PEPPERMINT_CRISP_FRIDGE -> {
                strata(0.28f to Color(0xFF2DD4BF), 0.36f to Color(0xFFD97706), 0.36f to Color(0xFFC2823D))
                true
            }
            SignatureLook.NIGERIAN_HIBISCUS_WEAVE -> {
                strata(0.50f to Color(0xFF9F1239), 0.50f to Color(0xFFE11D48))
                fruitChunks(Color(0xFFFEF08A), Color.White)
                true
            }
            SignatureLook.ETHIOPIAN_DATE_SESAME -> {
                strata(0.26f to Color(0xFF4A1809), 0.54f to Color(0xFF1F0803), 0.20f to Color(0xFFC27A3A))
                true
            }
            SignatureLook.ZGOUGOU_HAZELNUT_CREAM -> {
                strata(0.42f to Color(0xFFFFFBEB), 0.58f to Color(0xFF6B6257))
                true
            }
            SignatureLook.SHIRIN_POMEGRANATE_ARILS -> {
                strata(0.32f to Color(0xFF9F1239), 0.68f to Color(0xFFFEF08A))
                true
            }
            else -> false
        }
    }

    fun DrawScope.drawGlobalPieOuterWallDetail(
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
            SignatureLook.VIENNESE_STRUDEL_LAYERS,
            SignatureLook.GALAKTOBOUREKO_PHYLLO,
            SignatureLook.BOUGATSA_CINNAMON_DUST,
            SignatureLook.BANH_PIA_DURIAN_SPIRAL,
            SignatureLook.CUBAN_GUAVA_PUFF,
            SignatureLook.UMM_ALI_RAISIN_PUFF,
            SignatureLook.BASTILLA_CINNAMON_CROSS,
            SignatureLook.HK_EGG_CUSTARD_GLOSS -> {
                for (layer in 1..4) {
                    val frac = layer * 0.20f
                    drawArc(
                        color = if (layer % 2 == 1) Color(0xFFFEF08A).copy(alpha = 0.78f) else crustDark.copy(alpha = 0.50f),
                        startAngle = startAngle + 1.5f,
                        sweepAngle = sweepAngle - 3f,
                        useCenter = false,
                        topLeft = Offset(center.x - topRx * (1f - frac * 0.08f), topCy + pieHeight * frac - topRy),
                        size = Size(topRx * 2f * (1f - frac * 0.08f), topRy * 2f),
                        style = Stroke(width = (pieHeight * 0.10f).coerceAtLeast(1.1f))
                    )
                }
                true
            }
            SignatureLook.CARLOTA_MARIA_LIME,
            SignatureLook.PEPPERMINT_CRISP_FRIDGE,
            SignatureLook.DANISH_RASPBERRY_PEARLS -> {
                val biscuitColor = if (flavor.signatureLook == SignatureLook.PEPPERMINT_CRISP_FRIDGE) Color(0xFFC2823D) else Color(0xFFE5C487)
                val bandColor = when (flavor.signatureLook) {
                    SignatureLook.DANISH_RASPBERRY_PEARLS -> Color(0xFFE11D48)
                    SignatureLook.PEPPERMINT_CRISP_FRIDGE -> Color(0xFF2DD4BF)
                    else -> Color(0xFFD9F99D)
                }
                for (layer in 1..3) {
                    val frac = layer * 0.26f
                    drawArc(
                        color = if (layer % 2 == 1) biscuitColor else bandColor,
                        startAngle = startAngle + 1.2f,
                        sweepAngle = sweepAngle - 2.4f,
                        useCenter = false,
                        topLeft = Offset(center.x - topRx * (1f - frac * 0.04f), topCy + pieHeight * frac - topRy),
                        size = Size(topRx * 2f * (1f - frac * 0.04f), topRy * 2f),
                        style = Stroke(width = (pieHeight * 0.16f).coerceAtLeast(1.4f))
                    )
                }
                true
            }
            SignatureLook.TORTA_HOLANDESA_COLLAR -> {
                for (i in 0..3) {
                    val f = (i + 0.5f) / 4f
                    val ang = (startAngle + sweepAngle * f) * DEG_TO_RAD
                    val bx = center.x + (topRx + botRx) * 0.49f * cos(ang)
                    val by = topCy + (topRy + botRy) * 0.49f * sin(ang) + pieHeight * 0.52f
                    drawCircle(Color(0xFF1C0C07), radius = (topRx * 0.095f).coerceAtLeast(2.2f), center = Offset(bx, by))
                    drawCircle(Color(0xFFE5B576), radius = (topRx * 0.062f).coerceAtLeast(1.5f), center = Offset(bx, by))
                }
                true
            }
            SignatureLook.KUNAFA_KATAIFI_MANGO -> {
                for (i in 0..6) {
                    val f = (i + 0.35f) / 7f
                    val ang = (startAngle + sweepAngle * f) * DEG_TO_RAD
                    val kx = center.x + topRx * 0.97f * cos(ang)
                    val ky = topCy + topRy * 0.97f * sin(ang)
                    drawLine(
                        color = if (i % 2 == 0) Color(0xFFFDE047) else Color(0xFFB45309),
                        start = Offset(kx, ky + pieHeight * 0.12f),
                        end = Offset(kx + topRx * 0.055f, ky + pieHeight * 0.86f),
                        strokeWidth = (topRx * 0.045f).coerceAtLeast(1.3f),
                        cap = StrokeCap.Round
                    )
                }
                true
            }
            else -> false
        }
    }
}
