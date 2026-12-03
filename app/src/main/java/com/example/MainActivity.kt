package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.game.GameMode
import com.example.ui.GameBoardScreen
import com.example.ui.GameViewModel
import com.example.ui.HomeScreen
import com.example.ui.LuckyWheelScreen
import com.example.ui.RecipeBookScreen
import com.example.ui.theme.CakeSortTheme

object Routes {
    const val HOME = "home"
    const val GAME = "game/{mode}"
    const val RECIPES = "recipes"
    const val WHEEL = "wheel"

    fun gameRoute(mode: GameMode): String = "game/${mode.key}"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CakeSortTheme {
                val vm: GameViewModel = viewModel()
                val progress by vm.progress.collectAsStateWithLifecycle()
                val collection by vm.collection.collectAsStateWithLifecycle()
                val savedModes by vm.savedModeKeys.collectAsStateWithLifecycle()
                val boardState by vm.boardState.collectAsStateWithLifecycle()
                val hapticSignal by vm.hapticSignal.collectAsStateWithLifecycle()
                val wheelSpinning by vm.wheelSpinning.collectAsStateWithLifecycle()
                val lastWheelReward by vm.lastWheelReward.collectAsStateWithLifecycle()

                val lifecycleOwner = LocalLifecycleOwner.current
                DisposableEffect(lifecycleOwner, vm) {
                    val observer = LifecycleEventObserver { _, event ->
                        when (event) {
                            Lifecycle.Event.ON_RESUME -> vm.setAppForeground(true)
                            Lifecycle.Event.ON_PAUSE -> vm.setAppForeground(false)
                            else -> Unit
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose {
                        lifecycleOwner.lifecycle.removeObserver(observer)
                    }
                }

                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = Routes.HOME,
                    enterTransition = { fadeIn(tween(180)) },
                    exitTransition = { fadeOut(tween(140)) }
                ) {
                    composable(Routes.HOME) {
                        HomeScreen(
                            progress = progress,
                            collection = collection,
                            savedModeKeys = savedModes,
                            onStartMode = { mode ->
                                vm.startOrResumeMode(mode)
                                navController.navigate(Routes.gameRoute(mode))
                            },
                            onOpenRecipes = { navController.navigate(Routes.RECIPES) },
                            onOpenWheel = { navController.navigate(Routes.WHEEL) },
                            onSelectAutoTableTheme = vm::selectAutoTableTheme,
                            onSelectTableTheme = vm::selectOrUnlockTableTheme,
                            onToggleSound = vm::setSoundEnabled,
                            onToggleMusic = vm::setMusicEnabled,
                            onToggleHaptics = vm::setHapticsEnabled
                        )
                    }

                    composable(
                        route = Routes.GAME,
                        arguments = listOf(navArgument("mode") { type = NavType.StringType })
                    ) {
                        GameBoardScreen(
                            boardState = boardState,
                            progress = progress,
                            hapticSignal = hapticSignal,
                            onBack = { navController.popBackStack() },
                            onSelectDock = vm::selectDockPlate,
                            onPlaceDockPlate = vm::placeDockPlate,
                            onTapBoardCell = vm::onBoardCellTapped,
                            onActivateBooster = vm::activateBooster,
                            onCancelBooster = vm::cancelBooster,
                            onRetry = vm::retryCurrentMode,
                            onNextLevel = vm::advanceToNextClassicLevel
                        )
                    }

                    composable(Routes.RECIPES) {
                        RecipeBookScreen(
                            collection = collection,
                            selectedTableThemeId = progress.selectedTableThemeId,
                            classicLevel = progress.classicLevel,
                            onMarkRecipesSeen = vm::markRecipesSeen,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(Routes.WHEEL) {
                        LuckyWheelScreen(
                            progress = progress,
                            prizes = vm.wheelPrizes,
                            spinning = wheelSpinning,
                            lastReward = lastWheelReward,
                            soundEngine = vm.soundEngine,
                            onRequestSpin = vm::requestWheelSpin,
                            onSpinFinished = vm::finishWheelSpin,
                            onDismissReward = vm::dismissWheelReward,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
