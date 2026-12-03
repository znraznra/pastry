package com.example.game

import androidx.compose.ui.graphics.Color

enum class GarnishStyle {
    STRAWBERRY,
    CHOC_CURL,
    CITRUS,
    BERRY,
    CREAM_SWIRL,
    MINT_LEAF,
    SPRINKLES,
    MACARON_DOT
}

enum class CakeFlavor(
    val id: Int,
    val displayName: String,
    val description: String,
    val unlockLevel: Int,
    val topColor: Color,
    val sideColor: Color,
    val frostingColor: Color,
    val fillingColor: Color,
    val garnishColor: Color,
    val garnishStyle: GarnishStyle
) {
    STRAWBERRY_SHORTCAKE(
        id = 0,
        displayName = "Strawberry Shortcake",
        description = "Fluffy vanilla sponge layered with whipped cream and ruby strawberries.",
        unlockLevel = 1,
        topColor = Color(0xFFFF7A93),
        sideColor = Color(0xFFF3C68F),
        frostingColor = Color(0xFFFFF5F7),
        fillingColor = Color(0xFFE84A69),
        garnishColor = Color(0xFFD62849),
        garnishStyle = GarnishStyle.STRAWBERRY
    ),
    DARK_CHOC_GANACHE(
        id = 1,
        displayName = "Chocolate Ganache",
        description = "Velvety Dutch cocoa sponge glazed with silky dark chocolate ganache.",
        unlockLevel = 1,
        topColor = Color(0xFF6B3E2E),
        sideColor = Color(0xFF4D2B1F),
        frostingColor = Color(0xFF9E644C),
        fillingColor = Color(0xFF3A1E15),
        garnishColor = Color(0xFF3E2016),
        garnishStyle = GarnishStyle.CHOC_CURL
    ),
    LEMON_TART(
        id = 2,
        displayName = "Lemon Meringue",
        description = "Zesty Meyer lemon curd over golden butter sponge and toasted meringue.",
        unlockLevel = 1,
        topColor = Color(0xFFFFD84D),
        sideColor = Color(0xFFF5CA7B),
        frostingColor = Color(0xFFFFFAEB),
        fillingColor = Color(0xFFF4B41A),
        garnishColor = Color(0xFFFFE566),
        garnishStyle = GarnishStyle.CITRUS
    ),
    MATCHA_CREAM(
        id = 3,
        displayName = "Uji Matcha Roll",
        description = "Stone-ground ceremonial matcha chiffon with light Hokkaido cream.",
        unlockLevel = 1,
        topColor = Color(0xFF7BC47F),
        sideColor = Color(0xFF5FA564),
        frostingColor = Color(0xFFEAF7E8),
        fillingColor = Color(0xFFFFFFFF),
        garnishColor = Color(0xFF3D7A42),
        garnishStyle = GarnishStyle.MINT_LEAF
    ),
    BLUEBERRY_CHEESECAKE(
        id = 4,
        displayName = "Blueberry Cheesecake",
        description = "Creamy baked cheesecake topped with wild blueberry compote.",
        unlockLevel = 2,
        topColor = Color(0xFF6B7FD7),
        sideColor = Color(0xFFF3E2C7),
        frostingColor = Color(0xFFDCE1FA),
        fillingColor = Color(0xFF4B5BB5),
        garnishColor = Color(0xFF344296),
        garnishStyle = GarnishStyle.BERRY
    ),
    RED_VELVET(
        id = 5,
        displayName = "Crimson Red Velvet",
        description = "Classic buttermilk cocoa crumb paired with tangy cream cheese icing.",
        unlockLevel = 4,
        topColor = Color(0xFFC83E4D),
        sideColor = Color(0xFF9F2837),
        frostingColor = Color(0xFFFFF8F2),
        fillingColor = Color(0xFFFFF1E6),
        garnishColor = Color(0xFFFFFBF7),
        garnishStyle = GarnishStyle.CREAM_SWIRL
    ),
    MANGO_MOUSSE(
        id = 6,
        displayName = "Alphonso Mango",
        description = "Silky tropical mango mousse over airy coconut genoise.",
        unlockLevel = 6,
        topColor = Color(0xFFFF9F43),
        sideColor = Color(0xFFF9D390),
        frostingColor = Color(0xFFFFF0D4),
        fillingColor = Color(0xFFE87A1E),
        garnishColor = Color(0xFFFF7A1A),
        garnishStyle = GarnishStyle.CITRUS
    ),
    TIRAMISU(
        id = 7,
        displayName = "Classic Tiramisu",
        description = "Espresso-soaked savoiardi layered with whipped mascarpone and cocoa.",
        unlockLevel = 8,
        topColor = Color(0xFFA67B5B),
        sideColor = Color(0xFFEBD6BA),
        frostingColor = Color(0xFFFFF5E8),
        fillingColor = Color(0xFF6F4E37),
        garnishColor = Color(0xFF5A3924),
        garnishStyle = GarnishStyle.CHOC_CURL
    ),
    LAVENDER_HONEY(
        id = 8,
        displayName = "Lavender Blackberry",
        description = "Delicate lavender honey sponge finished with blackberry glaze.",
        unlockLevel = 10,
        topColor = Color(0xFFB388EB),
        sideColor = Color(0xFFEEDCC5),
        frostingColor = Color(0xFFF5ECFF),
        fillingColor = Color(0xFF845EC2),
        garnishColor = Color(0xFF4A2574),
        garnishStyle = GarnishStyle.BERRY
    ),
    PISTACHIO_ROSE(
        id = 9,
        displayName = "Pistachio Rose",
        description = "Roasted Sicilian pistachio sponge crowned with rosewater buttercream.",
        unlockLevel = 13,
        topColor = Color(0xFF9ED5A5),
        sideColor = Color(0xFF7BB883),
        frostingColor = Color(0xFFFFDCE5),
        fillingColor = Color(0xFFF7A1B5),
        garnishColor = Color(0xFFFF88A4),
        garnishStyle = GarnishStyle.MACARON_DOT
    ),
    CARAMEL_CUSTARD(
        id = 10,
        displayName = "Salted Caramel",
        description = "Brown-butter caramel sponge drizzled with fleur de sel toffee.",
        unlockLevel = 16,
        topColor = Color(0xFFD98A2B),
        sideColor = Color(0xFFF0C98D),
        frostingColor = Color(0xFFFFF1D6),
        fillingColor = Color(0xFFA86114),
        garnishColor = Color(0xFF8A4B08),
        garnishStyle = GarnishStyle.CREAM_SWIRL
    ),
    PEACH_MELBA(
        id = 11,
        displayName = "Peach Melba",
        description = "Sun-ripened orchard peach gelée paired with raspberry Chantilly.",
        unlockLevel = 20,
        topColor = Color(0xFFFFAA96),
        sideColor = Color(0xFFF7D5A3),
        frostingColor = Color(0xFFFFF3EE),
        fillingColor = Color(0xFFE6675C),
        garnishColor = Color(0xFFFF6B57),
        garnishStyle = GarnishStyle.STRAWBERRY
    ),
    MINT_CHOC_CHIP(
        id = 12,
        displayName = "Peppermint Crisp",
        description = "Cool garden mint cream layered with crisp dark cocoa shavings.",
        unlockLevel = 25,
        topColor = Color(0xFF66D2C4),
        sideColor = Color(0xFF4B2D22),
        frostingColor = Color(0xFFE8FFFC),
        fillingColor = Color(0xFF3E2218),
        garnishColor = Color(0xFF2B8A7E),
        garnishStyle = GarnishStyle.MINT_LEAF
    ),
    CONFETTI_BIRTHDAY(
        id = 13,
        displayName = "Funfetti Celebration",
        description = "Whipped vanilla bean cake bursting with rainbow pastel sprinkles.",
        unlockLevel = 30,
        topColor = Color(0xFFFF8EC6),
        sideColor = Color(0xFFFFE4B5),
        frostingColor = Color(0xFFFFFFFF),
        fillingColor = Color(0xFF7AD7F0),
        garnishColor = Color(0xFFFFD166),
        garnishStyle = GarnishStyle.SPRINKLES
    );

    companion object {
        fun fromId(id: Int): CakeFlavor = entries.firstOrNull { it.id == id } ?: STRAWBERRY_SHORTCAKE

        fun unlockedAtLevel(level: Int): List<CakeFlavor> =
            entries.filter { it.unlockLevel <= level }
    }
}
