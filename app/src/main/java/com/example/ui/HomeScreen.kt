package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CakeCollectionEntry
import com.example.data.PlayerProgress
import com.example.game.CakeFlavor
import com.example.game.GameMode
import com.example.game.TableTheme
import com.example.game.todayIsoDate
import com.example.ui.components.BakeryAwningBanner
import com.example.ui.components.CakeCanvasDrawer
import com.example.ui.components.CandyButton
import com.example.ui.components.CandyCircleIconButton
import com.example.ui.components.PastryFancyTitle
import com.example.ui.components.ShowcaseCakeStandCanvas
import com.example.ui.components.TableclothBackdrop
import com.example.ui.components.candyTextStyle
import com.example.ui.components.drawTablePattern
import com.example.ui.theme.PatisserieTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    progress: PlayerProgress,
    collection: List<CakeCollectionEntry>,
    savedModeKeys: Set<String>,
    onStartMode: (GameMode) -> Unit,
    onOpenRecipes: () -> Unit,
    onOpenWheel: () -> Unit,
    onSelectAutoTableTheme: () -> Unit,
    onSelectTableTheme: (TableTheme) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit
) {
    var showSettings by remember { mutableStateOf(false) }
    var showTablecloths by remember { mutableStateOf(false) }

    val todayIso = remember { todayIsoDate() }
    val dailyDone = progress.dailyCompletedDateIso == todayIso
    val freeSpinReady = progress.lastFreeSpinDateIso != todayIso
    val totalWheelBadges = progress.spinTokens + if (freeSpinReady) 1 else 0
    val unlockedCount = collection.count { it.unlocked }.coerceAtLeast(4)
    val showcaseFlavor = collection.lastOrNull { it.unlocked }?.flavor ?: CakeFlavor.STRAWBERRY_SHORTCAKE
    val activeTableTheme = TableTheme.forStage(
        selectedThemeId = progress.selectedTableThemeId,
        mode = GameMode.CLASSIC,
        levelNumber = progress.classicLevel,
        cakesCompleted = 0,
        dailyDateIso = todayIso
    )

    TableclothBackdrop(theme = activeTableTheme, showCurvedServingCounter = true) {
        // Festive scalloped bakery awning canopy along top edge
        BakeryAwningBanner(
            accentColor = activeTableTheme.traySurfaceColor,
            modifier = Modifier.align(Alignment.TopCenter)
        )

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .statusBarsPadding()
                    .navigationBarsPadding(),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 580.dp)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // 1. Top Glossy HUD Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CoinPill(coins = progress.coins)
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                                contentColor = MaterialTheme.colorScheme.onSurface,
                                tonalElevation = 2.dp
                            ) {
                                Row(
                                    modifier = Modifier
                                        .border(
                                            1.dp,
                                            MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                            CircleShape
                                        )
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "${progress.dailyStreak}d",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        CandyCircleIconButton(
                            icon = Icons.Rounded.Settings,
                            contentDescription = stringResource(R.string.nav_settings),
                            containerColor = Color(0xFF9C7A68),
                            lipColor = Color(0xFF725444),
                            onClick = { showSettings = true },
                            size = 48.dp,
                            modifier = Modifier.testTag("settings_button")
                        )
                    }

                    // 2. Fancy Patisserie Script Logo + Decorated Bakery Showcase Pedestal
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        PastryFancyTitle(
                            title = stringResource(R.string.app_name),
                            subtitle = "PATISSERIE PUZZLE"
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Left Floating Badges: Recipes + Trays/Tables
                            Column(
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                val unseenRecipesCount = collection.count { it.newlyUnlocked }
                                CandyCircleIconButton(
                                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                                    contentDescription = stringResource(R.string.nav_recipes),
                                    containerColor = Color(0xFFE96D82),
                                    lipColor = Color(0xFFBD4358),
                                    label = "$unlockedCount/${CakeFlavor.entries.size}",
                                    badgeCount = unseenRecipesCount,
                                    onClick = onOpenRecipes,
                                    modifier = Modifier.testTag("open_recipes_card")
                                )
                                CandyCircleIconButton(
                                    icon = Icons.Rounded.Palette,
                                    contentDescription = "Trays & Tables",
                                    containerColor = Color(0xFFE79B38),
                                    lipColor = Color(0xFFB97117),
                                    label = "Themes",
                                    onClick = { showTablecloths = true },
                                    modifier = Modifier.testTag("open_tablecloths_button")
                                )
                            }

                            // Centerpiece 3D Pedestal Cake Stand with Golden Showcase Halo & Sparkles
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(204.dp)
                                        .drawWithCache {
                                            val haloBrush = Brush.radialGradient(
                                                colors = listOf(
                                                    Color.White.copy(alpha = 0.72f),
                                                    Color(0xFFFFECC0).copy(alpha = 0.42f),
                                                    Color.Transparent
                                                ),
                                                center = Offset(size.width * 0.5f, size.height * 0.46f),
                                                radius = size.minDimension * 0.52f
                                            )
                                            onDrawBehind {
                                                drawCircle(
                                                    brush = haloBrush,
                                                    radius = size.minDimension * 0.52f,
                                                    center = Offset(size.width * 0.5f, size.height * 0.46f)
                                                )
                                                with(CakeCanvasDrawer) {
                                                    drawFourPointStar(
                                                        center = Offset(size.width * 0.14f, size.height * 0.25f),
                                                        size = 7.dp.toPx(),
                                                        color = Color.White
                                                    )
                                                    drawFourPointStar(
                                                        center = Offset(size.width * 0.85f, size.height * 0.22f),
                                                        size = 8.dp.toPx(),
                                                        color = Color(0xFFFFD84D)
                                                    )
                                                    drawFourPointStar(
                                                        center = Offset(size.width * 0.88f, size.height * 0.65f),
                                                        size = 5.5.dp.toPx(),
                                                        color = Color.White
                                                    )
                                                }
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    ShowcaseCakeStandCanvas(flavor = showcaseFlavor)
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                    tonalElevation = 2.dp,
                                    shadowElevation = 2.dp
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .border(
                                                1.2.dp,
                                                MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                                CircleShape
                                            )
                                            .padding(horizontal = 14.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Star,
                                            contentDescription = null,
                                            tint = PatisserieTheme.colors.coinGold,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = showcaseFlavor.displayName,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                                    contentColor = MaterialTheme.colorScheme.onSurface
                                ) {
                                    Text(
                                        text = "Stage ${progress.classicLevel} • ${activeTableTheme.displayName}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            // Right Floating Badges: Lucky Wheel + Daily
                            Column(
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                CandyCircleIconButton(
                                    icon = Icons.Rounded.Casino,
                                    contentDescription = stringResource(R.string.nav_wheel),
                                    containerColor = Color(0xFF9C7CE8),
                                    lipColor = Color(0xFF6F4FC0),
                                    label = if (freeSpinReady) "Free!" else "Wheel",
                                    badgeCount = totalWheelBadges,
                                    onClick = onOpenWheel,
                                    modifier = Modifier.testTag("open_wheel_card")
                                )
                                CandyCircleIconButton(
                                    icon = if (dailyDone) Icons.Rounded.CheckCircle else Icons.Rounded.CalendarToday,
                                    contentDescription = stringResource(R.string.mode_daily),
                                    containerColor = Color(0xFF4BB5AB),
                                    lipColor = Color(0xFF2B887F),
                                    label = if (dailyDone) "Done" else "Daily",
                                    onClick = { onStartMode(GameMode.DAILY) },
                                    modifier = Modifier.testTag("quick_daily_badge")
                                )
                            }
                        }
                    }

                    // 3. Bottom Chunky Candy Action Deck
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val hasSavedClassic = GameMode.CLASSIC.key in savedModeKeys
                        CandyButton(
                            onClick = { onStartMode(GameMode.CLASSIC) },
                            containerColor = Color(0xFF48BC7C),
                            lipColor = Color(0xFF288E56),
                            cornerRadius = 28.dp,
                            lipHeight = 6.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp)
                                .testTag("play_classic_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(30.dp)
                                )
                                Text(
                                    text = if (hasSavedClassic) {
                                        "CONTINUE LEVEL ${progress.classicLevel}"
                                    } else {
                                        "PLAY LEVEL ${progress.classicLevel}"
                                    },
                                    style = candyTextStyle(MaterialTheme.typography.headlineSmall),
                                    color = Color.White
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CandyButton(
                                onClick = { onStartMode(GameMode.ENDLESS) },
                                containerColor = Color(0xFF5FA6E8),
                                lipColor = Color(0xFF3478B8),
                                cornerRadius = 22.dp,
                                lipHeight = 5.dp,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(68.dp)
                                    .testTag("play_endless_card")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AllInclusive,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "Endless",
                                            style = candyTextStyle(MaterialTheme.typography.titleMedium),
                                            color = Color.White
                                        )
                                        Text(
                                            text = if (progress.endlessBestScore > 0) {
                                                "Best ${progress.endlessBestScore}"
                                            } else {
                                                "Relaxed"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.92f)
                                        )
                                    }
                                }
                            }

                            CandyButton(
                                onClick = { onStartMode(GameMode.DAILY) },
                                containerColor = Color(0xFFF08A5D),
                                lipColor = Color(0xFFC45C2F),
                                cornerRadius = 22.dp,
                                lipHeight = 5.dp,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(68.dp)
                                    .testTag("play_daily_card")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (dailyDone) Icons.Rounded.CheckCircle else Icons.Rounded.CalendarToday,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "Daily",
                                            style = candyTextStyle(MaterialTheme.typography.titleMedium),
                                            color = Color.White
                                        )
                                        Text(
                                            text = if (dailyDone) "Completed" else "12 Cakes",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.92f)
                                        )
                                    }
                                }
                            }
                        }

                        // Compact offline & privacy pill
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Shield,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.setting_privacy_note),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showTablecloths) {
        ModalBottomSheet(onDismissRequest = { showTablecloths = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 22.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Bakery Trays & Tables",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "Auto mode varies trays, walls, and serving platters every stage, or pin your favorite theme.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                val isAuto = progress.selectedTableThemeId == TableTheme.AUTO_STAGE_THEME_ID
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onSelectAutoTableTheme() }
                        .border(
                            width = if (isAuto) 2.5.dp else 1.dp,
                            color = if (isAuto) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(18.dp)
                        )
                        .testTag("table_theme_auto"),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Palette,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Auto by Stage",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Fresh tray & table look every level",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (isAuto) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Selected",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
                for (theme in TableTheme.entries) {
                    val unlocked = theme.id in progress.unlockedTableThemeIds ||
                        progress.classicLevel >= theme.unlockLevel
                    val selected = progress.selectedTableThemeId == theme.id
                    TableclothOptionRow(
                        theme = theme,
                        unlocked = unlocked,
                        selected = selected,
                        canAfford = progress.coins >= theme.coinCost,
                        onClick = { onSelectTableTheme(theme) }
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    if (showSettings) {
        ModalBottomSheet(onDismissRequest = { showSettings = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = stringResource(R.string.nav_settings),
                    style = MaterialTheme.typography.headlineMedium
                )
                SettingToggleRow(
                    icon = Icons.Rounded.VolumeUp,
                    title = stringResource(R.string.setting_sound),
                    subtitle = "Soft procedural patisserie chimes",
                    checked = progress.soundEnabled,
                    onCheckedChange = onToggleSound,
                    testTag = "sound_toggle"
                )
                SettingToggleRow(
                    icon = Icons.Rounded.MusicNote,
                    title = stringResource(R.string.setting_music),
                    subtitle = "Gentle bakery music-box waltz",
                    checked = progress.musicEnabled,
                    onCheckedChange = onToggleMusic,
                    testTag = "music_toggle"
                )
                SettingToggleRow(
                    icon = Icons.Rounded.Vibration,
                    title = stringResource(R.string.setting_haptics),
                    subtitle = "Gentle tactile plate feedback",
                    checked = progress.hapticsEnabled,
                    onCheckedChange = onToggleHaptics,
                    testTag = "haptics_toggle"
                )
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = "Pastry! runs completely offline on your device with zero ads, zero telemetry, and zero Android permissions.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(14.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun TableclothOptionRow(
    theme: TableTheme,
    unlocked: Boolean,
    selected: Boolean,
    canAfford: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(enabled = unlocked || canAfford, onClick = onClick)
            .border(
                width = if (selected) 2.5.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                shape = RoundedCornerShape(18.dp)
            )
            .testTag("table_theme_${theme.id}"),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(color = theme.baseColor)
                    drawTablePattern(
                        style = theme.patternStyle,
                        tileSize = 14.dp.toPx(),
                        stripeA = theme.stripeColorA,
                        stripeB = theme.stripeColorB,
                        intersect = theme.intersectColor
                    )
                }
                if (!unlocked) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Locked",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = theme.displayName,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = when {
                        selected -> "Active Tablecloth"
                        unlocked -> "Unlocked"
                        else -> "Unlocks at Level ${theme.unlockLevel} or ${theme.coinCost} coins"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Selected",
                    tint = MaterialTheme.colorScheme.primary
                )
            } else if (!unlocked) {
                Surface(
                    shape = CircleShape,
                    color = if (canAfford) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = "${theme.coinCost} c",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun CoinPill(coins: Int, modifier: Modifier = Modifier) {
    val patisserie = PatisserieTheme.colors
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .border(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), CircleShape)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.MonetizationOn,
                contentDescription = stringResource(R.string.label_coins),
                tint = patisserie.coinGold,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = coins.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun SettingToggleRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Column {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}
