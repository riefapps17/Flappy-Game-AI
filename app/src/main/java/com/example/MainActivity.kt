package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.GameViewModel
import com.example.model.GameScreen
import com.example.ui.AchievementsModal
import com.example.ui.EnvironmentModal
import com.example.ui.ExitConfirmModal
import com.example.ui.GameCanvas
import com.example.ui.GameOverModal
import com.example.ui.GameplayHudOverlay
import com.example.ui.GuideModal
import com.example.ui.IntroCinematicOverlay
import com.example.ui.LeaderboardModal
import com.example.ui.MainMenuOverlay
import com.example.ui.NarrativeOverlay
import com.example.ui.PauseModal
import com.example.ui.ProfilesOverlay
import com.example.ui.SettingsModal
import com.example.ui.ShopModal
import com.example.ui.SplashOverlay
import com.example.ui.theme.BurungFlappyTheme
import com.example.ui.theme.GameBoyPalettes
import com.example.ui.theme.LocalGameBoyPalette

private enum class ActiveModal {
    NONE,
    ENVIRONMENT,
    SHOP,
    LEADERBOARD,
    BADGES,
    SETTINGS,
    GUIDE,
    EXIT_CONFIRM
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BurungFlappyApp()
        }
    }
}

@Composable
fun BurungFlappyApp(
    viewModel: GameViewModel = viewModel()
) {
    val hud by viewModel.hudState.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val profiles by viewModel.profiles.collectAsStateWithLifecycle()
    val activeProfileIndex by viewModel.activeProfileIndex.collectAsStateWithLifecycle()
    val shopInventory by viewModel.shopInventory.collectAsStateWithLifecycle()
    val unlockedBadges by viewModel.unlockedAchievements.collectAsStateWithLifecycle()
    val leaderboard by viewModel.leaderboard.collectAsStateWithLifecycle()
    val leaderboardLoading by viewModel.leaderboardLoading.collectAsStateWithLifecycle()
    val leaderboardStatus by viewModel.leaderboardStatus.collectAsStateWithLifecycle()
    val isScoreSubmitting by viewModel.isScoreSubmitting.collectAsStateWithLifecycle()
    val scoreSubmitted by viewModel.scoreSubmitted.collectAsStateWithLifecycle()
    val scoreSubmitStatus by viewModel.scoreSubmitStatus.collectAsStateWithLifecycle()

    var activeModal by remember { mutableStateOf(ActiveModal.NONE) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> viewModel.onAppPause()
                Lifecycle.Event.ON_RESUME -> viewModel.onAppResume()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val palette = GameBoyPalettes.byId(settings.paletteId)

    BurungFlappyTheme(palette = palette) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Edge-to-edge 60fps retro Canvas
            GameCanvas(viewModel = viewModel, modifier = Modifier.fillMaxSize())

            // Safe-area container for all HUD, screens & modals
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                when (hud.screen) {
                    GameScreen.SPLASH -> {
                        SplashOverlay(
                            hud = hud,
                            onSkip = { viewModel.skipSplash() }
                        )
                    }
                    GameScreen.NARRATIVE -> {
                        NarrativeOverlay(
                            hud = hud,
                            onSkip = { viewModel.skipNarrative() }
                        )
                    }
                    GameScreen.INTRO_CINEMATIC -> {
                        IntroCinematicOverlay(
                            hud = hud,
                            onFinish = { viewModel.finishIntroToProfilesOrMenu() }
                        )
                    }
                    GameScreen.PROFILES -> {
                        ProfilesOverlay(
                            hud = hud,
                            profiles = profiles,
                            activeIndex = activeProfileIndex,
                            onSelectProfile = { viewModel.selectProfile(it) },
                            onAddProfile = { viewModel.addProfile(it) },
                            onDeleteProfile = { viewModel.deleteProfile(it) },
                            onBackToMenu = { viewModel.goToMenu() }
                        )
                    }
                    GameScreen.MENU -> {
                        MainMenuOverlay(
                            hud = hud,
                            birdSkinId = settings.birdSkin,
                            onStartGame = {
                                activeModal = ActiveModal.NONE
                                viewModel.startGame()
                            },
                            onSelectMode = { viewModel.selectMode(it) },
                            onChangeStage = { viewModel.changeStartingStage(it) },
                            onOpenEnvironment = { activeModal = ActiveModal.ENVIRONMENT },
                            onOpenShop = { activeModal = ActiveModal.SHOP },
                            onOpenGuide = { activeModal = ActiveModal.GUIDE },
                            onOpenSettings = { activeModal = ActiveModal.SETTINGS },
                            onOpenLeaderboard = {
                                activeModal = ActiveModal.LEADERBOARD
                                viewModel.fetchLeaderboard()
                            },
                            onOpenBadges = { activeModal = ActiveModal.BADGES },
                            onOpenProfiles = { viewModel.openProfiles() }
                        )
                    }
                    GameScreen.PLAYING, GameScreen.DYING -> {
                        BackHandler(enabled = hud.screen == GameScreen.PLAYING && !hud.isPaused && activeModal == ActiveModal.NONE) {
                            viewModel.pauseGame()
                        }
                        GameplayHudOverlay(
                            hud = hud,
                            onDashClick = { viewModel.triggerDashButton() },
                            onFireClick = { viewModel.fireCupcakeBolt() },
                            onResumeStageClick = { viewModel.resumeAfterStageTransition() },
                            onPauseClick = { viewModel.pauseGame() }
                        )
                        if (hud.screen == GameScreen.PLAYING && hud.isPaused) {
                            PauseModal(
                                hud = hud,
                                settings = settings,
                                viewModel = viewModel,
                                onResume = { viewModel.resumeGame() },
                                onRestart = { viewModel.restartRun() },
                                onExitToMenu = { viewModel.returnToMainMenu() }
                            )
                        }
                    }
                    GameScreen.GAMEOVER -> {
                        BackHandler {
                            viewModel.returnToMainMenu()
                        }
                        GameOverModal(
                            hud = hud,
                            isSubmitting = isScoreSubmitting,
                            submitted = scoreSubmitted,
                            submitStatus = scoreSubmitStatus,
                            onSubmitScore = { viewModel.submitScore() },
                            onPlayAgain = { viewModel.startGame() },
                            onMainMenu = { viewModel.returnToMainMenu() }
                        )
                    }
                }

                // Active Modals
                when (activeModal) {
                    ActiveModal.NONE -> Unit
                    ActiveModal.ENVIRONMENT -> EnvironmentModal(
                        hud = hud,
                        viewModel = viewModel,
                        onClose = { activeModal = ActiveModal.NONE }
                    )
                    ActiveModal.SHOP -> ShopModal(
                        hud = hud,
                        inventory = shopInventory,
                        onBuy = { viewModel.buyShopItem(it) },
                        onClose = { activeModal = ActiveModal.NONE }
                    )
                    ActiveModal.LEADERBOARD -> LeaderboardModal(
                        entries = leaderboard,
                        isLoading = leaderboardLoading,
                        status = leaderboardStatus,
                        onRefresh = { viewModel.fetchLeaderboard() },
                        onClose = { activeModal = ActiveModal.NONE }
                    )
                    ActiveModal.BADGES -> AchievementsModal(
                        unlockedIds = unlockedBadges,
                        onClose = { activeModal = ActiveModal.NONE }
                    )
                    ActiveModal.SETTINGS -> SettingsModal(
                        settings = settings,
                        viewModel = viewModel,
                        onClose = { activeModal = ActiveModal.NONE }
                    )
                    ActiveModal.GUIDE -> GuideModal(
                        onClose = { activeModal = ActiveModal.NONE }
                    )
                    ActiveModal.EXIT_CONFIRM -> ExitConfirmModal(
                        onConfirmExit = {
                            activeModal = ActiveModal.NONE
                            viewModel.returnToMainMenu()
                        },
                        onCancel = { activeModal = ActiveModal.NONE }
                    )
                }

                // Retro Ultimate Boot Flash Overlay
                AnimatedVisibility(
                    visible = hud.bootFlashActive,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    RetroBootFlashOverlay()
                }
            }
        }
    }
}

@Composable
private fun RetroBootFlashOverlay() {
    val pal = LocalGameBoyPalette.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(pal.bg)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .border(4.dp, pal.black)
                .background(pal.light)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "GAME BOY DMG-01",
                style = MaterialTheme.typography.titleLarge,
                color = pal.black,
                textAlign = TextAlign.Center
            )
            Text(
                text = "RETRO ULTIMATE MODE ON",
                style = MaterialTheme.typography.labelLarge,
                color = pal.dark,
                textAlign = TextAlign.Center
            )
        }
    }
}
