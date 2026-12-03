package com.example.game

import androidx.compose.ui.graphics.Color
import java.time.LocalDate

enum class TablePatternStyle {
    VERTICAL_WALL,
    GINGHAM,
    CHECKER_TILE,
    DIAMOND_WEAVE
}

enum class TableTheme(
    val id: Int,
    val displayName: String,
    val unlockLevel: Int,
    val coinCost: Int,
    val patternStyle: TablePatternStyle,
    val baseColor: Color,
    val stripeColorA: Color,
    val stripeColorB: Color,
    val intersectColor: Color,
    val traySurfaceColor: Color,
    val trayBorderColor: Color,
    val trayLipColor: Color,
    val wellFillColor: Color,
    val wellShadowColor: Color,
    val servingTableColor: Color,
    val servingTableShadow: Color,
    val counterEdgeColor: Color,
    val counterHighlightColor: Color,
    val platterTopColor: Color,
    val platterBottomColor: Color,
    val platterCoasterColor: Color,
    val platterCoasterShadow: Color
) {
    BLUSH_GINGHAM(
        id = 0,
        displayName = "Lavender & Peach",
        unlockLevel = 1,
        coinCost = 0,
        patternStyle = TablePatternStyle.VERTICAL_WALL,
        baseColor = Color(0xFFFFC7AF),
        stripeColorA = Color(0xFFFFB79B),
        stripeColorB = Color(0xFFFFD6C3),
        intersectColor = Color(0xFFFFC0A5),
        traySurfaceColor = Color(0xFFA79EE3),
        trayBorderColor = Color(0xFFC5BEF5),
        trayLipColor = Color(0xFF7B70BA),
        wellFillColor = Color(0xFF8379C2),
        wellShadowColor = Color(0xFF62579D),
        servingTableColor = Color(0xFFEDC182),
        servingTableShadow = Color(0xFFD6A35D),
        counterEdgeColor = Color(0xFFC86617),
        counterHighlightColor = Color(0xFFFAD141),
        platterTopColor = Color(0xFFFFFDF9),
        platterBottomColor = Color(0xFFF7DFBE),
        platterCoasterColor = Color(0xFFE7C79C),
        platterCoasterShadow = Color(0xFFD5AF7D)
    ),
    MINT_CAFE(
        id = 1,
        displayName = "Mint Cafe Tray",
        unlockLevel = 2,
        coinCost = 60,
        patternStyle = TablePatternStyle.CHECKER_TILE,
        baseColor = Color(0xFFF1FBF7),
        stripeColorA = Color(0xFFC7EFE0),
        stripeColorB = Color(0xFFE2F8EE),
        intersectColor = Color(0xFFAADEC7),
        traySurfaceColor = Color(0xFF7DCAB0),
        trayBorderColor = Color(0xFFB4EBD9),
        trayLipColor = Color(0xFF4F9D83),
        wellFillColor = Color(0xFF5EAA91),
        wellShadowColor = Color(0xFF3E816A),
        servingTableColor = Color(0xFFEED7AE),
        servingTableShadow = Color(0xFFD1B380),
        counterEdgeColor = Color(0xFFB56E2E),
        counterHighlightColor = Color(0xFFFFDF7A),
        platterTopColor = Color(0xFFF8FFFC),
        platterBottomColor = Color(0xFFD9F3E9),
        platterCoasterColor = Color(0xFFB9E2D2),
        platterCoasterShadow = Color(0xFF93C7B3)
    ),
    BERRY_CREAM(
        id = 2,
        displayName = "Blush Gingham",
        unlockLevel = 3,
        coinCost = 80,
        patternStyle = TablePatternStyle.GINGHAM,
        baseColor = Color(0xFFFFF3F5),
        stripeColorA = Color(0xFFFFD4DC),
        stripeColorB = Color(0xFFFFE6EB),
        intersectColor = Color(0xFFFBB8C5),
        traySurfaceColor = Color(0xFFF096AF),
        trayBorderColor = Color(0xFFFFC7D6),
        trayLipColor = Color(0xFFC66480),
        wellFillColor = Color(0xFFD2708B),
        wellShadowColor = Color(0xFFA64964),
        servingTableColor = Color(0xFFF3D5AE),
        servingTableShadow = Color(0xFFD5AE7D),
        counterEdgeColor = Color(0xFFC4632F),
        counterHighlightColor = Color(0xFFFFD86B),
        platterTopColor = Color(0xFFFFF9FA),
        platterBottomColor = Color(0xFFFCDDE5),
        platterCoasterColor = Color(0xFFF0BECC),
        platterCoasterShadow = Color(0xFFDA98AB)
    ),
    GOLDEN_BUTTERSCOTCH(
        id = 3,
        displayName = "Butterscotch Sky",
        unlockLevel = 4,
        coinCost = 100,
        patternStyle = TablePatternStyle.DIAMOND_WEAVE,
        baseColor = Color(0xFFFFFAF0),
        stripeColorA = Color(0xFFFFE2B0),
        stripeColorB = Color(0xFFFFF1D4),
        intersectColor = Color(0xFFF6C87F),
        traySurfaceColor = Color(0xFF8ABCE8),
        trayBorderColor = Color(0xFFC2E1FC),
        trayLipColor = Color(0xFF5B8EBE),
        wellFillColor = Color(0xFF699BCB),
        wellShadowColor = Color(0xFF4574A2),
        servingTableColor = Color(0xFFEAC28A),
        servingTableShadow = Color(0xFFCA9C60),
        counterEdgeColor = Color(0xFFB55D1C),
        counterHighlightColor = Color(0xFFF7CD4A),
        platterTopColor = Color(0xFFF8FBFF),
        platterBottomColor = Color(0xFFDCEBFA),
        platterCoasterColor = Color(0xFFC0D9F2),
        platterCoasterShadow = Color(0xFF9ABCE0)
    ),
    MATCHA_BAMBOO(
        id = 4,
        displayName = "Matcha & Bamboo",
        unlockLevel = 5,
        coinCost = 120,
        patternStyle = TablePatternStyle.VERTICAL_WALL,
        baseColor = Color(0xFFEAF6DF),
        stripeColorA = Color(0xFFD2E9BE),
        stripeColorB = Color(0xFFF2FAE9),
        intersectColor = Color(0xFFC3DFAB),
        traySurfaceColor = Color(0xFF6EBFA6),
        trayBorderColor = Color(0xFFA7E5D1),
        trayLipColor = Color(0xFF438D76),
        wellFillColor = Color(0xFF509F86),
        wellShadowColor = Color(0xFF337560),
        servingTableColor = Color(0xFFE4C98B),
        servingTableShadow = Color(0xFFC7A45C),
        counterEdgeColor = Color(0xFFA66B24),
        counterHighlightColor = Color(0xFFF3D56E),
        platterTopColor = Color(0xFFFCFDF6),
        platterBottomColor = Color(0xFFE8EED0),
        platterCoasterColor = Color(0xFFD1DDB0),
        platterCoasterShadow = Color(0xFFB3C38A)
    ),
    BLUEBERRY_BISTRO(
        id = 5,
        displayName = "Blueberry Bistro",
        unlockLevel = 7,
        coinCost = 140,
        patternStyle = TablePatternStyle.GINGHAM,
        baseColor = Color(0xFFF1F4FF),
        stripeColorA = Color(0xFFD3DCFA),
        stripeColorB = Color(0xFFE5EAFF),
        intersectColor = Color(0xFFB7C5F4),
        traySurfaceColor = Color(0xFFB995DF),
        trayBorderColor = Color(0xFFE0CAF7),
        trayLipColor = Color(0xFF8762B1),
        wellFillColor = Color(0xFF9670BF),
        wellShadowColor = Color(0xFF6E4B96),
        servingTableColor = Color(0xFFE6C29C),
        servingTableShadow = Color(0xFFC69B6E),
        counterEdgeColor = Color(0xFF8E4E2E),
        counterHighlightColor = Color(0xFFF4C56A),
        platterTopColor = Color(0xFFFAF9FF),
        platterBottomColor = Color(0xFFE7DDF8),
        platterCoasterColor = Color(0xFFD0C0EC),
        platterCoasterShadow = Color(0xFFB29CD7)
    ),
    CARAMEL_MACARON(
        id = 6,
        displayName = "Caramel Macaron",
        unlockLevel = 9,
        coinCost = 160,
        patternStyle = TablePatternStyle.CHECKER_TILE,
        baseColor = Color(0xFFFFF5EB),
        stripeColorA = Color(0xFFFBD5BA),
        stripeColorB = Color(0xFFFFEAD9),
        intersectColor = Color(0xFFF5BC96),
        traySurfaceColor = Color(0xFFE8987A),
        trayBorderColor = Color(0xFFFFCBB7),
        trayLipColor = Color(0xFFB9684B),
        wellFillColor = Color(0xFFC87558),
        wellShadowColor = Color(0xFF9C4F35),
        servingTableColor = Color(0xFFF0CB9A),
        servingTableShadow = Color(0xFFD2A46B),
        counterEdgeColor = Color(0xFF9E4B1B),
        counterHighlightColor = Color(0xFFF8CB54),
        platterTopColor = Color(0xFFFFFAF5),
        platterBottomColor = Color(0xFFF7E0CE),
        platterCoasterColor = Color(0xFFE7C1A7),
        platterCoasterShadow = Color(0xFFCFA082)
    ),
    LEMON_VERANDA(
        id = 7,
        displayName = "Lemon Veranda",
        unlockLevel = 11,
        coinCost = 180,
        patternStyle = TablePatternStyle.DIAMOND_WEAVE,
        baseColor = Color(0xFFFFFBE6),
        stripeColorA = Color(0xFFFFEBA8),
        stripeColorB = Color(0xFFFFF5CC),
        intersectColor = Color(0xFFF6D46B),
        traySurfaceColor = Color(0xFF7EC2D9),
        trayBorderColor = Color(0xFFB7E7F7),
        trayLipColor = Color(0xFF4F94AC),
        wellFillColor = Color(0xFF5CA3BC),
        wellShadowColor = Color(0xFF3C7C94),
        servingTableColor = Color(0xFFEBC992),
        servingTableShadow = Color(0xFFCCA160),
        counterEdgeColor = Color(0xFFBA6C1B),
        counterHighlightColor = Color(0xFFFFDF5E),
        platterTopColor = Color(0xFFFFFEF7),
        platterBottomColor = Color(0xFFF6ECC8),
        platterCoasterColor = Color(0xFFE7D69F),
        platterCoasterShadow = Color(0xFFCDB876)
    );

    companion object {
        const val AUTO_STAGE_THEME_ID = -1

        fun fromId(id: Int): TableTheme = entries.firstOrNull { it.id == id } ?: BLUSH_GINGHAM

        /**
         * Resolves the board tray & table look for the active stage:
         * - When [selectedThemeId] is [AUTO_STAGE_THEME_ID] (-1), automatically varies
         *   the tray, wall, and counter colors per level/stage, daily date, or endless milestone.
         * - Otherwise uses the player's pinned tablecloth theme.
         */
        fun forStage(
            selectedThemeId: Int,
            mode: GameMode,
            levelNumber: Int,
            cakesCompleted: Int,
            dailyDateIso: String?
        ): TableTheme {
            if (selectedThemeId >= 0) {
                return fromId(selectedThemeId)
            }
            val index = when (mode) {
                GameMode.CLASSIC -> (levelNumber - 1).coerceAtLeast(0) % entries.size
                GameMode.ENDLESS -> (cakesCompleted / 5).coerceAtLeast(0) % entries.size
                GameMode.DAILY -> {
                    val epochDay = runCatching {
                        dailyDateIso?.let { LocalDate.parse(it).toEpochDay() }
                    }.getOrNull() ?: LocalDate.now().toEpochDay()
                    ((epochDay % entries.size) + entries.size).toInt() % entries.size
                }
            }
            return entries[index]
        }
    }
}
