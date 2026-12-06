package com.example.ui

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CakeCollectionEntry
import com.example.game.GameMode
import com.example.game.TableTheme
import com.example.ui.components.CakeBadgeCanvas
import com.example.ui.components.CandyCircleIconButton
import com.example.ui.components.RecipeBook
import com.example.ui.components.ScallopedLevelRibbon
import com.example.ui.components.TableclothBackdrop

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeBookScreen(
    collection: List<CakeCollectionEntry>,
    selectedTableThemeId: Int,
    classicLevel: Int = 1,
    onMarkRecipesSeen: (Set<Int>) -> Unit = {},
    onBack: () -> Unit
) {
    var inspectedEntry by remember { mutableStateOf<CakeCollectionEntry?>(null) }
    val newlyUnlockedIdsThisVisit = remember {
        collection.filter { it.newlyUnlocked }.map { it.flavor.id }.toSet()
    }

    DisposableEffect(newlyUnlockedIdsThisVisit) {
        onDispose {
            if (newlyUnlockedIdsThisVisit.isNotEmpty()) {
                onMarkRecipesSeen(newlyUnlockedIdsThisVisit)
            }
        }
    }

    val unlockedCount = collection.count { it.unlocked }
    val totalBaked = collection.sumOf { it.bakedCount }
    val activeTableTheme = TableTheme.forStage(
        selectedThemeId = selectedTableThemeId,
        mode = GameMode.CLASSIC,
        levelNumber = classicLevel,
        cakesCompleted = 0,
        dailyDateIso = null
    )

    TableclothBackdrop(theme = activeTableTheme) {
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
                        .widthIn(max = 680.dp)
                        .fillMaxSize()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CandyCircleIconButton(
                            icon = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                            containerColor = Color(0xFF9C7A68),
                            lipColor = Color(0xFF725444),
                            onClick = onBack,
                            size = 46.dp,
                            modifier = Modifier.testTag("recipes_back_button")
                        )
                        ScallopedLevelRibbon(
                            title = "Recipe Book",
                            subtitle = "$unlockedCount/${collection.size} Unlocked • $totalBaked Served",
                            ribbonColor = MaterialTheme.colorScheme.primary,
                            lipColor = Color(0xFFB3384B),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    RecipeBook(
                        collection = collection,
                        newlyUnlockedIds = newlyUnlockedIdsThisVisit,
                        onInspectEntry = { inspectedEntry = it },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    inspectedEntry?.let { entry ->
        ModalBottomSheet(onDismissRequest = { inspectedEntry = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier.size(136.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CakeBadgeCanvas(flavor = entry.flavor, unlocked = entry.unlocked)
                    if (!entry.unlocked) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(36.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Text(
                    text = if (entry.unlocked) entry.flavor.displayName else "Mystery ${entry.flavor.pastryType.label}",
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center
                )
                if (entry.unlocked) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = "${entry.flavor.originRegion} ${entry.flavor.pastryType.label}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }
                Text(
                    text = if (entry.unlocked) {
                        entry.flavor.description
                    } else {
                        "Reach Classic Level ${entry.flavor.unlockLevel} to unlock this ${entry.flavor.originRegion} ${entry.flavor.pastryType.label.lowercase()} recipe."
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                if (entry.unlocked) {
                    val servedWord = if (entry.flavor.pastryType == com.example.game.PastryType.PIE) "Pies" else "Cakes"
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "Total Whole $servedWord Served: ${entry.bakedCount}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}
