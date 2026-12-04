package com.example.ui

import android.view.HapticFeedbackConstants
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.OpenWith
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.PatisserieSoundEngine
import com.example.data.PlayerProgress
import com.example.game.BoosterType
import com.example.game.GameMode
import com.example.game.TableTheme
import com.example.game.todayIsoDate
import com.example.ui.components.CakeCanvasDrawer
import com.example.ui.components.CandyButton
import com.example.ui.components.CandyCircleIconButton
import com.example.ui.components.LuckyWheel
import com.example.ui.components.ScallopedLevelRibbon
import com.example.ui.components.TableclothBackdrop
import com.example.ui.components.candyTextStyle
import com.example.ui.theme.PatisserieTheme
import kotlinx.coroutines.launch

@Composable
fun LuckyWheelScreen(
    progress: PlayerProgress,
    prizes: List<WheelPrize>,
    spinning: Boolean,
    lastReward: WheelPrize?,
    soundEngine: PatisserieSoundEngine,
    onRequestSpin: ((Int) -> Unit) -> Unit,
    onSpinFinished: (Int) -> Unit,
    onDismissReward: () -> Unit,
    onBack: () -> Unit
) {
    val rotation = remember { Animatable(0f) }
    val clapperTilt = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val view = LocalView.current

    val todayIso = remember { todayIsoDate() }
    val activeTableTheme = TableTheme.forStage(
        selectedThemeId = progress.selectedTableThemeId,
        mode = GameMode.CLASSIC,
        levelNumber = progress.classicLevel,
        cakesCompleted = 0,
        dailyDateIso = todayIso
    )

    val freeSpinReady = progress.lastFreeSpinDateIso != todayIso
    val canSpin = !spinning && lastReward == null && (freeSpinReady || progress.spinTokens > 0)

    DisposableEffect(Unit) {
        onDispose {
            onDismissReward()
        }
    }

    BackHandler(enabled = lastReward != null || spinning) {
        if (lastReward != null && !spinning) {
            onDismissReward()
        }
    }

    TableclothBackdrop(theme = activeTableTheme, showCurvedServingCounter = true) {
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
                        .widthIn(max = 560.dp)
                        .fillMaxSize()
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        CandyCircleIconButton(
                            icon = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                            containerColor = Color(0xFF9C7A68),
                            lipColor = Color(0xFF725444),
                            onClick = { if (!spinning) onBack() },
                            size = 46.dp,
                            modifier = Modifier.testTag("wheel_back_button")
                        )

                        ScallopedLevelRibbon(
                            title = "Lucky Wheel",
                            subtitle = if (freeSpinReady) {
                                "Daily Free Spin!"
                            } else {
                                "Tickets: ${progress.spinTokens}"
                            },
                            ribbonColor = Color(0xFF9C7CE8),
                            lipColor = Color(0xFF6F4FC0)
                        )

                        CoinPill(coins = progress.coins)
                    }

                    // Canvas Wheel Component
                    LuckyWheel(
                        prizes = prizes,
                        rotationDegrees = rotation.value,
                        clapperTiltDegrees = clapperTilt.value,
                        isSpinning = spinning,
                        modifier = Modifier
                            .size(322.dp)
                            .testTag("lucky_wheel_canvas")
                    )

                    // Spin CTA + Info Pill
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            tonalElevation = 1.dp
                        ) {
                            Text(
                                text = "Win Coins, Hammer, Shuffle, or Move Boosters!",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }

                        CandyButton(
                            onClick = {
                                onRequestSpin { targetIdx ->
                                    scope.launch {
                                        val sweep = 360f / prizes.size
                                        val targetCenterOffset = -targetIdx * sweep
                                        val currentMod = rotation.value % 360f
                                        val deltaMod = ((targetCenterOffset - currentMod) % 360f + 360f) % 360f
                                        val targetAngle = rotation.value + 360f * 5 + deltaMod
                                        var prevSector = -1
                                        rotation.animateTo(
                                            targetValue = targetAngle,
                                            animationSpec = tween(
                                                durationMillis = 3400,
                                                easing = CubicBezierEasing(0.12f, 0.88f, 0.18f, 1f)
                                            )
                                        ) {
                                            val normalized = ((value + sweep * 0.5f) % 360f + 360f) % 360f
                                            val s = (normalized / sweep).toInt()
                                            if (s != prevSector) {
                                                prevSector = s
                                                soundEngine.playWheelTick()
                                                if (progress.hapticsEnabled) {
                                                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                                }
                                                scope.launch {
                                                    clapperTilt.snapTo(-18f)
                                                    clapperTilt.animateTo(
                                                        targetValue = 0f,
                                                        animationSpec = spring(
                                                            dampingRatio = 0.45f,
                                                            stiffness = Spring.StiffnessMedium
                                                        )
                                                    )
                                                }
                                            }
                                        }
                                        clapperTilt.snapTo(0f)
                                        onSpinFinished(targetIdx)
                                    }
                                }
                            },
                            enabled = canSpin,
                            containerColor = Color(0xFF48BC7C),
                            lipColor = Color(0xFF288E56),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(58.dp)
                                .testTag("spin_wheel_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(imageVector = Icons.Rounded.Casino, contentDescription = null, tint = Color.White)
                                Text(
                                    text = when {
                                        spinning -> "Spinning..."
                                        freeSpinReady -> "Spin Free Daily Wheel"
                                        progress.spinTokens > 0 -> "Use Spin Ticket (${progress.spinTokens})"
                                        else -> "Clear 3 Levels or Daily for Ticket"
                                    },
                                    style = candyTextStyle(MaterialTheme.typography.titleLarge),
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }

        // Result Feedback Overlay
        AnimatedVisibility(
            visible = lastReward != null,
            enter = fadeIn(tween(180)) + scaleIn(
                initialScale = 0.82f,
                animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow)
            ),
            exit = fadeOut(tween(140)) + scaleOut(targetScale = 0.9f)
        ) {
            lastReward?.let { reward ->
                WheelRewardOverlay(
                    reward = reward,
                    onCollect = onDismissReward
                )
            }
        }
    }
}

@Composable
private fun WheelRewardOverlay(
    reward: WheelPrize,
    onCollect: () -> Unit
) {
    val patisserie = PatisserieTheme.colors
    val scrimInteraction = remember { MutableInteractionSource() }

    val badgeColor = when (reward.booster) {
        BoosterType.HAMMER -> Color(0xFFE96D82)
        BoosterType.SHUFFLE -> Color(0xFFE79B38)
        BoosterType.MOVE_PLATE -> Color(0xFF5FA6E8)
        BoosterType.SUPER_HAMMER -> Color(0xFFD32F2F)
        BoosterType.PIPING_BAG -> Color(0xFF9C27B0)
        BoosterType.OVEN_BLAST -> Color(0xFFF4511E)
        BoosterType.RAINBOW_GLAZE -> Color(0xFF00897B)
        null -> patisserie.coinGold
    }
    val badgeIcon = when (reward.booster) {
        BoosterType.HAMMER -> Icons.Rounded.Construction
        BoosterType.SHUFFLE -> Icons.Rounded.Shuffle
        BoosterType.MOVE_PLATE -> Icons.Rounded.OpenWith
        BoosterType.SUPER_HAMMER -> Icons.Rounded.Build
        BoosterType.PIPING_BAG -> Icons.Rounded.Brush
        BoosterType.OVEN_BLAST -> Icons.Rounded.LocalFireDepartment
        BoosterType.RAINBOW_GLAZE -> Icons.Rounded.AutoAwesome
        null -> Icons.Rounded.MonetizationOn
    }
    val categoryTag = when {
        reward.booster != null -> "BOOSTER WON!"
        reward.coins >= 120 -> "JACKPOT!"
        else -> "COINS WON!"
    }
    val headlineText = when {
        reward.booster != null -> "+1 ${reward.label} Booster!"
        else -> "+${reward.coins} Coins!"
    }
    val subtitleText = when (reward.booster) {
        BoosterType.HAMMER -> "Ready to clear any single cake plate on the main tray."
        BoosterType.SHUFFLE -> "Refreshes your serving tray with a fresh set of plates."
        BoosterType.MOVE_PLATE -> "Move any plate on the main tray to another open slot."
        BoosterType.SUPER_HAMMER -> "Smashes a 3x3 cross area of cakes on the main tray."
        BoosterType.PIPING_BAG -> "Frosts and completes any chosen cake instantly."
        BoosterType.OVEN_BLAST -> "Vaporizes an entire horizontal row of cake plates."
        BoosterType.RAINBOW_GLAZE -> "Transforms a plate into an iridescent Wildcake."
        null -> "Added straight to your patisserie coin purse."
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xA622100A))
            .clickable(
                interactionSource = scrimInteraction,
                indication = null,
                onClick = onCollect
            )
            .padding(24.dp)
            .testTag("wheel_result_overlay"),
        contentAlignment = Alignment.Center
    ) {
        // Golden starburst aura behind reward card
        Canvas(modifier = Modifier.size(340.dp)) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFEE9C).copy(alpha = 0.55f),
                        Color(0xFFFFC947).copy(alpha = 0.18f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = size.minDimension * 0.5f
                ),
                radius = size.minDimension * 0.5f,
                center = center
            )
            with(CakeCanvasDrawer) {
                drawFourPointStar(
                    center = Offset(size.width * 0.14f, size.height * 0.18f),
                    size = 11.dp.toPx(),
                    color = Color(0xFFFFE57F)
                )
                drawFourPointStar(
                    center = Offset(size.width * 0.87f, size.height * 0.22f),
                    size = 13.dp.toPx(),
                    color = Color.White
                )
                drawFourPointStar(
                    center = Offset(size.width * 0.18f, size.height * 0.80f),
                    size = 9.dp.toPx(),
                    color = Color.White
                )
                drawFourPointStar(
                    center = Offset(size.width * 0.84f, size.height * 0.78f),
                    size = 10.dp.toPx(),
                    color = Color(0xFFFFE57F)
                )
            }
        }

        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
            modifier = Modifier
                .widthIn(max = 360.dp)
                .fillMaxWidth()
                .border(2.5.dp, patisserie.coinGold, RoundedCornerShape(28.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val pillFillColor = if (reward.booster != null) badgeColor else Color(0xFFD98A2B)
                Surface(
                    shape = CircleShape,
                    color = pillFillColor,
                    contentColor = Color.White
                ) {
                    Text(
                        text = categoryTag,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(badgeColor, badgeColor.copy(alpha = 0.85f))
                            ),
                            shape = CircleShape
                        )
                        .border(3.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = badgeIcon,
                        contentDescription = reward.label,
                        tint = Color.White,
                        modifier = Modifier.size(46.dp)
                    )
                }

                Text(
                    text = headlineText,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = subtitleText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                CandyButton(
                    onClick = onCollect,
                    containerColor = Color(0xFF48BC7C),
                    lipColor = Color(0xFF288E56),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("wheel_collect_button")
                ) {
                    Text(
                        text = "Collect",
                        style = candyTextStyle(MaterialTheme.typography.titleLarge),
                        color = Color.White
                    )
                }
            }
        }
    }
}
