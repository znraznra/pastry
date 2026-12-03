package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class PatisserieColors(
    val boardSurface: Color,
    val boardBorder: Color,
    val coasterFill: Color,
    val coasterShadow: Color,
    val porcelainOuter: Color,
    val porcelainRim: Color,
    val porcelainWell: Color,
    val coinGold: Color,
    val coinGoldRim: Color,
    val targetHighlight: Color,
    val plateShadow: Color
)

private val LightPatisserieColors = PatisserieColors(
    boardSurface = OakBoardBg,
    boardBorder = OakBoardBorder,
    coasterFill = CoasterFill,
    coasterShadow = CoasterInnerShadow,
    porcelainOuter = PorcelainOuter,
    porcelainRim = PorcelainRim,
    porcelainWell = PorcelainWell,
    coinGold = CoinGold,
    coinGoldRim = CoinGoldRim,
    targetHighlight = StrawberryRose,
    plateShadow = Color(0x364A2C1D)
)

private val DarkPatisserieColors = PatisserieColors(
    boardSurface = WalnutBoardBg,
    boardBorder = WalnutBoardBorder,
    coasterFill = WalnutCoasterFill,
    coasterShadow = WalnutCoasterShadow,
    porcelainOuter = Color(0xFFF5ECE3),
    porcelainRim = Color(0xFFD8C9BC),
    porcelainWell = Color(0xFFEBE0D5),
    coinGold = CoinGold,
    coinGoldRim = CoinGoldRim,
    targetHighlight = SoftStrawberry,
    plateShadow = Color(0x55000000)
)

val LocalPatisserieColors = staticCompositionLocalOf { LightPatisserieColors }

private val LightColorScheme = lightColorScheme(
    primary = StrawberryRose,
    onPrimary = Color.White,
    primaryContainer = StrawberryContainer,
    onPrimaryContainer = OnStrawberryContainer,
    secondary = CaramelGold,
    onSecondary = Color.White,
    secondaryContainer = CaramelContainer,
    onSecondaryContainer = OnCaramelContainer,
    tertiary = MintLeaf,
    onTertiary = Color.White,
    tertiaryContainer = MintContainer,
    onTertiaryContainer = OnMintContainer,
    background = CreamCustard,
    onBackground = CocoaEspresso,
    surface = WarmVanillaCard,
    onSurface = CocoaEspresso,
    surfaceVariant = SoftBlushSurface,
    onSurfaceVariant = CocoaMuted,
    outline = OutlineWarm,
    error = Color(0xFFD6384B),
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = SoftStrawberry,
    onPrimary = Color(0xFF470D18),
    primaryContainer = DarkStrawberryContainer,
    onPrimaryContainer = Color(0xFFFFD9DF),
    secondary = WarmHoney,
    onSecondary = Color(0xFF3E2300),
    secondaryContainer = DarkCaramelContainer,
    onSecondaryContainer = Color(0xFFFFE6C2),
    tertiary = SoftMint,
    onTertiary = Color(0xFF063320),
    tertiaryContainer = DarkMintContainer,
    onTertiaryContainer = Color(0xFFD4F5E4),
    background = EspressoNight,
    onBackground = CreamText,
    surface = RoastCard,
    onSurface = CreamText,
    surfaceVariant = RoastElevated,
    onSurfaceVariant = CreamTextMuted,
    outline = OutlineDark,
    error = Color(0xFFFF7A8A),
    onError = Color(0xFF4A0A14)
)

val PatisserieShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

object PatisserieTheme {
    val colors: PatisserieColors
        @Composable get() = LocalPatisserieColors.current
}

@Composable
fun CakeSortTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val patisserieColors = if (darkTheme) DarkPatisserieColors else LightPatisserieColors

    CompositionLocalProvider(LocalPatisserieColors provides patisserieColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = PatisserieShapes,
            content = content
        )
    }
}
