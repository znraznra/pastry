package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CakeCollectionEntry
import com.example.game.PastryType
import com.example.ui.theme.PatisserieTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private enum class RecipeFilter(val label: String) {
    ALL("All"),
    CAKES("Cakes"),
    PIES("Pies"),
    UNLOCKED("Unlocked"),
    LOCKED("Locked")
}

/**
 * Scrollable patisserie recipe book grid tracking collected desserts with filter tabs
 * and event-driven reveal/unlock animations for newly unlocked entries.
 */
@Composable
fun RecipeBook(
    collection: List<CakeCollectionEntry>,
    newlyUnlockedIds: Set<Int>,
    onInspectEntry: (CakeCollectionEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeFilter by remember { mutableStateOf(RecipeFilter.ALL) }
    val unlockedCount = collection.count { it.unlocked }
    val cakesCount = collection.count { it.flavor.pastryType == PastryType.CAKE }
    val piesCount = collection.count { it.flavor.pastryType == PastryType.PIE }
    val totalBaked = collection.sumOf { it.bakedCount }
    val masteryFraction = if (collection.isNotEmpty()) {
        unlockedCount.toFloat() / collection.size
    } else {
        0f
    }

    val filteredEntries = remember(collection, activeFilter) {
        val base = when (activeFilter) {
            RecipeFilter.ALL -> collection
            RecipeFilter.CAKES -> collection.filter { it.flavor.pastryType == PastryType.CAKE }
            RecipeFilter.PIES -> collection.filter { it.flavor.pastryType == PastryType.PIE }
            RecipeFilter.UNLOCKED -> collection.filter { it.unlocked }
            RecipeFilter.LOCKED -> collection.filter { !it.unlocked }
        }
        base.sortedWith(compareBy<CakeCollectionEntry> { it.flavor.unlockLevel }.thenBy { it.flavor.id })
    }

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Collection Mastery Progress Card
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
            contentColor = MaterialTheme.colorScheme.onSurface,
            tonalElevation = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .border(
                    1.2.dp,
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                    RoundedCornerShape(20.dp)
                )
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Collection Progress: $unlockedCount / ${collection.size}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "$totalBaked Served",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }
                LinearProgressIndicator(
                    progress = { masteryFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(9.dp)
                        .clip(CircleShape),
                    color = Color(0xFF48BC7C),
                    trackColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                )
            }
        }

        // Filter Chips
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(RecipeFilter.entries) { filter ->
                val count = when (filter) {
                    RecipeFilter.ALL -> collection.size
                    RecipeFilter.CAKES -> cakesCount
                    RecipeFilter.PIES -> piesCount
                    RecipeFilter.UNLOCKED -> unlockedCount
                    RecipeFilter.LOCKED -> collection.size - unlockedCount
                }
                FilterChip(
                    selected = activeFilter == filter,
                    onClick = { activeFilter = filter },
                    label = {
                        Text(
                            text = "${filter.label} ($count)",
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        labelColor = MaterialTheme.colorScheme.onSurface,
                        selectedContainerColor = Color(0xFFD9435A),
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.testTag("recipe_filter_${filter.name.lowercase()}")
                )
            }
        }

        if (filteredEntries.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    tonalElevation = 2.dp
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF48BC7C),
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = "Every Pastry Unlocked!",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Your patisserie recipe collection is complete.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 152.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("recipe_book_grid")
            ) {
                itemsIndexed(
                    items = filteredEntries,
                    key = { _, item -> item.flavor.id }
                ) { index, entry ->
                    RecipeBookCard(
                        entry = entry,
                        index = index,
                        isNewlyUnlocked = entry.flavor.id in newlyUnlockedIds,
                        onClick = { onInspectEntry(entry) },
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
    }
}

@Composable
private fun RecipeBookCard(
    entry: CakeCollectionEntry,
    index: Int,
    isNewlyUnlocked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val patisserie = PatisserieTheme.colors
    val cardAlpha = remember { Animatable(0f) }
    val cardScale = remember { Animatable(0.92f) }
    val unlockBurst = remember { Animatable(0f) }
    val lockFade = remember { Animatable(if (entry.unlocked && !isNewlyUnlocked) 0f else 1f) }
    var previousUnlocked by remember { mutableStateOf(entry.unlocked) }

    // Staggered entrance animation
    LaunchedEffect(entry.flavor.id) {
        val staggerMs = (index.coerceAtMost(7) * 35L)
        if (staggerMs > 0L) delay(staggerMs)
        launch {
            cardAlpha.animateTo(1f, tween(durationMillis = 220, easing = FastOutSlowInEasing))
        }
        launch {
            cardScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow)
            )
        }
    }

    // Event-driven unlock animation when newly unlocked or transitioning locked -> unlocked
    LaunchedEffect(entry.unlocked, isNewlyUnlocked) {
        val transitionedToUnlocked = !previousUnlocked && entry.unlocked
        previousUnlocked = entry.unlocked
        if ((isNewlyUnlocked && entry.unlocked) || transitionedToUnlocked) {
            delay(180L)
            lockFade.snapTo(1f)
            cardScale.snapTo(0.80f)
            unlockBurst.snapTo(0f)
            launch {
                lockFade.animateTo(0f, tween(durationMillis = 280, easing = FastOutSlowInEasing))
            }
            launch {
                cardScale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(dampingRatio = 0.50f, stiffness = Spring.StiffnessMediumLow)
                )
            }
            launch {
                unlockBurst.animateTo(1f, tween(durationMillis = 760, easing = FastOutSlowInEasing))
            }
        } else if (entry.unlocked) {
            lockFade.snapTo(0f)
        } else {
            lockFade.snapTo(1f)
        }
    }

    val cardBorderColor = if (isNewlyUnlocked && entry.unlocked) {
        patisserie.coinGold
    } else {
        Color.Transparent
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = cardAlpha.value
                scaleX = cardScale.value
                scaleY = cardScale.value
            }
            .clip(MaterialTheme.shapes.large)
            .border(
                width = if (isNewlyUnlocked && entry.unlocked) 2.2.dp else 0.dp,
                color = cardBorderColor,
                shape = MaterialTheme.shapes.large
            )
            .clickable(onClick = onClick)
            .testTag("recipe_card_${entry.flavor.id}"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isNewlyUnlocked && entry.unlocked) 6.dp else 3.dp
        )
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier.size(96.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CakeBadgeCanvas(
                        flavor = entry.flavor,
                        unlocked = entry.unlocked
                    )

                    // Expanding sparkle ring during unlock reveal
                    val burst = unlockBurst.value
                    if (burst > 0f && burst < 1f) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val ringAlpha = (1f - burst).coerceIn(0f, 1f)
                            val ringR = size.minDimension * (0.28f + 0.34f * burst)
                            drawCircle(
                                color = patisserie.coinGold.copy(alpha = ringAlpha * 0.85f),
                                radius = ringR,
                                style = Stroke(width = 3.dp.toPx())
                            )
                            with(CakeCanvasDrawer) {
                                for (k in 0 until 6) {
                                    val ang = (k * 60f - 15f) * (PI / 180.0)
                                    val dist = size.minDimension * (0.24f + 0.30f * burst)
                                    val sx = center.x + (cos(ang) * dist).toFloat()
                                    val sy = center.y + (sin(ang) * dist).toFloat()
                                    drawFourPointStar(
                                        center = Offset(sx, sy),
                                        size = (7.dp.toPx() * (1f - burst * 0.45f)),
                                        color = patisserie.coinGold.copy(alpha = ringAlpha)
                                    )
                                }
                            }
                        }
                    }

                    // Lock overlay (remains visible when locked, or lifts & fades away when unlocked)
                    if (!entry.unlocked || lockFade.value > 0.02f) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = if (entry.unlocked) null else "Locked",
                            tint = if (entry.unlocked) patisserie.coinGold else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .size(28.dp)
                                .graphicsLayer {
                                    alpha = lockFade.value
                                    translationY = -(1f - lockFade.value) * 22.dp.toPx()
                                    scaleX = 1f + (1f - lockFade.value) * 0.35f
                                    scaleY = 1f + (1f - lockFade.value) * 0.35f
                                }
                        )
                    }
                }

                Text(
                    text = if (entry.unlocked) {
                        entry.flavor.displayName
                    } else if (entry.flavor.pastryType == PastryType.PIE) {
                        "Mystery Pie"
                    } else {
                        "Mystery Cake"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )

                Surface(
                    shape = CircleShape,
                    color = if (entry.unlocked) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    contentColor = if (entry.unlocked) {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                ) {
                    Text(
                        text = if (entry.unlocked) {
                            "${entry.flavor.originRegion} • ${entry.bakedCount}x"
                        } else {
                            "Unlock Lv ${entry.flavor.unlockLevel}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = if (entry.unlocked) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            if (entry.flavor.pastryType == PastryType.PIE) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFFF6E3C3),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .border(1.dp, Color(0xFFD19A56), CircleShape)
                ) {
                    Text(
                        text = "PIE",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF7A4414),
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }

            if (isNewlyUnlocked && entry.unlocked) {
                Surface(
                    shape = CircleShape,
                    color = patisserie.coinGold,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .border(1.dp, Color.White, CircleShape)
                        .testTag("recipe_new_badge_${entry.flavor.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = Color(0xFF4A280A),
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = "NEW",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF4A280A)
                        )
                    }
                }
            }
        }
    }
}
