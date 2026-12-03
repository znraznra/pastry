package com.example.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.TablePatternStyle
import com.example.game.TableTheme
import com.example.ui.theme.PacificoFontFamily
import kotlin.math.ceil

/**
 * Zero-allocation cached bakery wall/tablecloth backdrop.
 * When [showCurvedServingCounter] is true (on the game stage), renders the golden curved
 * wooden serving table and foreground amber counter edge matching the reference stage layout.
 */
@Composable
fun TableclothBackdrop(
    theme: TableTheme,
    modifier: Modifier = Modifier,
    showCurvedServingCounter: Boolean = false,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                val base = if (darkTheme) lerp(theme.baseColor, Color(0xFF1D1410), 0.72f) else theme.baseColor
                val stripeA = if (darkTheme) lerp(theme.stripeColorA, Color(0xFF281C16), 0.70f) else theme.stripeColorA
                val stripeB = if (darkTheme) lerp(theme.stripeColorB, Color(0xFF241914), 0.72f) else theme.stripeColorB
                val intersect = if (darkTheme) lerp(theme.intersectColor, Color(0xFF33221B), 0.65f) else theme.intersectColor

                val spotlight = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (darkTheme) 0.04f else 0.25f),
                        Color.Transparent,
                        Color.Black.copy(alpha = if (darkTheme) 0.28f else 0.06f)
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.35f),
                    radius = size.maxDimension * 0.8f
                )

                val tableTopBrush = Brush.verticalGradient(
                    colors = listOf(
                        if (darkTheme) lerp(theme.servingTableColor, Color(0xFF3A281A), 0.55f) else theme.servingTableColor,
                        if (darkTheme) lerp(theme.servingTableShadow, Color(0xFF2A1C12), 0.55f) else theme.servingTableShadow
                    ),
                    startY = size.height * 0.68f,
                    endY = size.height
                )

                val counterEdgeColor = if (darkTheme) lerp(theme.counterEdgeColor, Color(0xFF2B170A), 0.45f) else theme.counterEdgeColor
                val counterHighlight = if (darkTheme) lerp(theme.counterHighlightColor, Color(0xFF8C6B1D), 0.45f) else theme.counterHighlightColor

                val tilePx = 40.dp.toPx()
                val tableOvalTop = size.height * 0.70f
                val counterOvalTop = size.height * 0.875f

                onDrawBehind {
                    drawRect(color = base)
                    drawTablePattern(
                        style = theme.patternStyle,
                        tileSize = tilePx,
                        stripeA = stripeA,
                        stripeB = stripeB,
                        intersect = intersect
                    )
                    drawRect(brush = spotlight)

                    if (showCurvedServingCounter) {
                        // Curved golden wooden serving table arching behind the bottom of the tray
                        val tableW = size.width * 1.55f
                        val tableLeft = (size.width - tableW) * 0.5f
                        val tableH = size.height * 0.62f
                        drawOval(
                            color = Color(0x30291408),
                            topLeft = Offset(tableLeft, tableOvalTop - 4.dp.toPx()),
                            size = Size(tableW, tableH)
                        )
                        drawOval(
                            brush = tableTopBrush,
                            topLeft = Offset(tableLeft, tableOvalTop),
                            size = Size(tableW, tableH)
                        )
                        drawOval(
                            color = counterHighlight.copy(alpha = 0.55f),
                            topLeft = Offset(tableLeft, tableOvalTop),
                            size = Size(tableW, tableH),
                            style = Stroke(width = 2.dp.toPx())
                        )

                        // Curved foreground caramel-amber counter rim with bright gold highlight
                        val rimW = size.width * 1.38f
                        val rimLeft = (size.width - rimW) * 0.5f
                        val rimH = size.height * 0.38f
                        drawOval(
                            color = Color(0x45281205),
                            topLeft = Offset(rimLeft, counterOvalTop - 3.dp.toPx()),
                            size = Size(rimW, rimH)
                        )
                        drawOval(
                            color = counterEdgeColor,
                            topLeft = Offset(rimLeft, counterOvalTop),
                            size = Size(rimW, rimH)
                        )
                        drawOval(
                            color = counterHighlight,
                            topLeft = Offset(rimLeft, counterOvalTop + 1.dp.toPx()),
                            size = Size(rimW, rimH),
                            style = Stroke(width = 3.dp.toPx())
                        )
                    }
                }
            },
        content = content
    )
}

fun DrawScope.drawTablePattern(
    style: TablePatternStyle,
    tileSize: Float,
    stripeA: Color,
    stripeB: Color,
    intersect: Color
) {
    val cols = ceil(size.width / tileSize).toInt() + 1
    val rows = ceil(size.height / tileSize).toInt() + 1
    when (style) {
        TablePatternStyle.VERTICAL_WALL -> {
            // Soft peach vertical wall panels like the reference game backdrop
            val panelW = tileSize * 1.35f
            val panelCols = ceil(size.width / panelW).toInt() + 1
            for (c in 0 until panelCols) {
                val x = c * panelW
                if (c % 2 == 0) {
                    drawRect(
                        color = stripeB.copy(alpha = 0.45f),
                        topLeft = Offset(x, 0f),
                        size = Size(panelW, size.height)
                    )
                }
                drawLine(
                    color = stripeA.copy(alpha = 0.72f),
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 2.dp.toPx()
                )
            }
        }
        TablePatternStyle.GINGHAM -> {
            for (r in 0 until rows step 2) {
                drawRect(
                    color = stripeB,
                    topLeft = Offset(0f, r * tileSize),
                    size = Size(size.width, tileSize)
                )
            }
            for (c in 0 until cols step 2) {
                drawRect(
                    color = stripeA.copy(alpha = 0.62f),
                    topLeft = Offset(c * tileSize, 0f),
                    size = Size(tileSize, size.height)
                )
            }
            for (r in 0 until rows step 2) {
                for (c in 0 until cols step 2) {
                    drawRect(
                        color = intersect,
                        topLeft = Offset(c * tileSize, r * tileSize),
                        size = Size(tileSize, tileSize)
                    )
                }
            }
        }
        TablePatternStyle.CHECKER_TILE -> {
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    val checker = (r + c) % 2 == 0
                    drawRect(
                        color = if (checker) stripeA.copy(alpha = 0.7f) else stripeB.copy(alpha = 0.45f),
                        topLeft = Offset(c * tileSize, r * tileSize),
                        size = Size(tileSize, tileSize)
                    )
                }
            }
        }
        TablePatternStyle.DIAMOND_WEAVE -> {
            val path = Path()
            val half = tileSize * 0.5f
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    val cx = c * tileSize + half
                    val cy = r * tileSize + half
                    path.reset()
                    path.moveTo(cx, cy - half * 0.78f)
                    path.lineTo(cx + half * 0.78f, cy)
                    path.lineTo(cx, cy + half * 0.78f)
                    path.lineTo(cx - half * 0.78f, cy)
                    path.close()
                    drawPath(
                        path = path,
                        color = if ((r + c) % 2 == 0) stripeA.copy(alpha = 0.65f) else stripeB.copy(alpha = 0.75f)
                    )
                }
            }
        }
    }
}

@Composable
fun CandyButton(
    onClick: () -> Unit,
    containerColor: Color,
    lipColor: Color,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    cornerRadius: Dp = 26.dp,
    lipHeight: Dp = 5.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (pressed && enabled) lipHeight - 1.dp else 0.dp,
        animationSpec = tween(durationMillis = 70),
        label = "candy_press"
    )
    val effectiveContainer = if (enabled) containerColor else containerColor.copy(alpha = 0.45f)
    val effectiveLip = if (enabled) lipColor else lipColor.copy(alpha = 0.4f)
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(top = lipHeight)
                .clip(shape)
                .background(effectiveLip)
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(bottom = lipHeight)
                .offset(y = pressOffset)
                .clip(shape)
                .background(effectiveContainer)
                .border(1.5.dp, Color.White.copy(alpha = 0.45f), shape),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 3.dp)
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.28f))
            )
            Box(
                modifier = Modifier.padding(contentPadding),
                contentAlignment = Alignment.Center,
                content = content
            )
        }
    }
}

@Composable
fun CandyCircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    containerColor: Color,
    lipColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    badgeCount: Int = 0,
    iconTint: Color = Color.White,
    size: Dp = 54.dp
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier
    ) {
        BadgedBox(
            badge = {
                if (badgeCount > 0) {
                    Badge(containerColor = Color(0xFFE53955), contentColor = Color.White) {
                        Text(badgeCount.toString(), fontWeight = FontWeight.Bold)
                    }
                }
            }
        ) {
            CandyButton(
                onClick = onClick,
                containerColor = containerColor,
                lipColor = lipColor,
                cornerRadius = 20.dp,
                lipHeight = 4.dp,
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier.size(size)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = iconTint,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
        if (label != null) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                contentColor = MaterialTheme.colorScheme.onSurface,
                tonalElevation = 1.dp
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
    }
}

fun candyTextStyle(base: TextStyle): TextStyle = base.copy(
    shadow = Shadow(
        color = Color(0x522B140C),
        offset = Offset(0f, 3f),
        blurRadius = 3f
    )
)

@Composable
fun ScallopedLevelRibbon(
    title: String,
    subtitle: String,
    ribbonColor: Color,
    lipColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .padding(top = 4.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(lipColor)
                .padding(horizontal = 24.dp, vertical = 7.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = title, style = MaterialTheme.typography.titleLarge, color = Color.Transparent)
                Text(text = subtitle, style = MaterialTheme.typography.labelSmall, color = Color.Transparent)
            }
        }
        Box(
            modifier = Modifier
                .padding(bottom = 4.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(ribbonColor)
                .border(1.5.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                .padding(horizontal = 24.dp, vertical = 7.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = title,
                    style = candyTextStyle(MaterialTheme.typography.titleLarge),
                    color = Color.White
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.92f)
                )
            }
        }
    }
}

/**
 * Festive patisserie storefront awning canopy rendered along the top edge with zero idle CPU.
 */
@Composable
fun BakeryAwningBanner(
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(76.dp)
            .drawWithCache {
                val stripeCount = 9
                val stripeW = size.width / stripeCount
                val stripeColorA = lerp(accentColor, Color(0xFFF26C88), 0.55f)
                val stripeColorB = Color(0xFFFFF9F0)
                val shadeA = lerp(stripeColorA, Color.Black, 0.22f)
                val shadeB = Color(0xFFEBD9C3)
                val canopyBottom = size.height * 0.68f
                val scallopRadius = stripeW * 0.5f

                onDrawBehind {
                    for (i in 0 until stripeCount) {
                        val x = i * stripeW
                        val isEven = i % 2 == 0
                        val mainColor = if (isEven) stripeColorA else stripeColorB
                        val lipColor = if (isEven) shadeA else shadeB

                        // Soft drop shadow beneath each awning scallop
                        drawCircle(
                            color = Color(0x2836150E),
                            radius = scallopRadius,
                            center = Offset(x + scallopRadius, canopyBottom + 4.dp.toPx())
                        )
                        // 3D scallop lip
                        drawCircle(
                            color = lipColor,
                            radius = scallopRadius,
                            center = Offset(x + scallopRadius, canopyBottom + 2.dp.toPx())
                        )
                        // Awning stripe body
                        drawRect(
                            color = mainColor,
                            topLeft = Offset(x, 0f),
                            size = Size(stripeW + 0.5f, canopyBottom)
                        )
                        // Scallop cap
                        drawCircle(
                            color = mainColor,
                            radius = scallopRadius,
                            center = Offset(x + scallopRadius, canopyBottom - 1.dp.toPx())
                        )
                    }
                    // Diagonal specular awning sheen
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.22f),
                                Color.Transparent
                            ),
                            startY = 0f,
                            endY = canopyBottom
                        ),
                        size = Size(size.width, canopyBottom)
                    )
                }
            }
    )
}

/**
 * Ornate layered patisserie script title for "Pastry!" using bundled Pacifico script,
 * caramel-cocoa shadow, whipped-cream piping outline, berry-glaze gradient fill, and sparkle stars.
 */
@Composable
fun PastryFancyTitle(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .padding(horizontal = 12.dp)
        ) {
            // Decorative cream halo & 4-point sparkle accents
            Canvas(
                modifier = Modifier.matchParentSize()
            ) {
                val glow = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.58f),
                        Color(0xFFFFF0D4).copy(alpha = 0.25f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = size.maxDimension * 0.55f
                )
                drawRect(brush = glow)

                with(CakeCanvasDrawer) {
                    drawFourPointStar(
                        center = Offset(size.width * 0.08f, size.height * 0.28f),
                        size = 8.dp.toPx(),
                        color = Color(0xFFFFD84D)
                    )
                    drawFourPointStar(
                        center = Offset(size.width * 0.14f, size.height * 0.72f),
                        size = 5.dp.toPx(),
                        color = Color.White
                    )
                    drawFourPointStar(
                        center = Offset(size.width * 0.92f, size.height * 0.24f),
                        size = 9.dp.toPx(),
                        color = Color.White
                    )
                    drawFourPointStar(
                        center = Offset(size.width * 0.87f, size.height * 0.70f),
                        size = 6.dp.toPx(),
                        color = Color(0xFFFFD84D)
                    )
                }
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .graphicsLayer { rotationZ = -2.2f }
                    .padding(horizontal = 24.dp, vertical = 4.dp)
            ) {
                val baseStyle = TextStyle(
                    fontFamily = PacificoFontFamily,
                    fontSize = 48.sp,
                    lineHeight = 56.sp,
                    letterSpacing = 0.5.sp
                )
                // 1. Deep caramel-cocoa drop shadow
                Text(
                    text = title,
                    style = baseStyle.copy(
                        color = Color(0xFF6B2A1E),
                        drawStyle = Stroke(
                            width = 18f,
                            join = StrokeJoin.Round
                        )
                    ),
                    modifier = Modifier.offset(x = 1.dp, y = 5.dp)
                )
                // 2. Crisp whipped-cream piping border
                Text(
                    text = title,
                    style = baseStyle.copy(
                        color = Color(0xFFFFFCF6),
                        drawStyle = Stroke(
                            width = 15f,
                            join = StrokeJoin.Round
                        )
                    )
                )
                // 3. Glossy strawberry-rose glaze fill
                Text(
                    text = title,
                    style = baseStyle.copy(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFFFFA8BB),
                                Color(0xFFE94B6F),
                                Color(0xFFB82447)
                            )
                        )
                    )
                )
            }
        }

        // Gold-rimmed patisserie subtitle pill
        Surface(
            shape = CircleShape,
            color = Color(0xFF7B3F2E),
            shadowElevation = 3.dp
        ) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 1.8.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = Color(0xFFFFECC2),
                modifier = Modifier
                    .border(1.2.dp, Color(0xFFF6CB63), CircleShape)
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }
    }
}

