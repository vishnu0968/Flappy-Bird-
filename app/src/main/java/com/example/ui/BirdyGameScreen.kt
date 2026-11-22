package com.example.ui

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.imageResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ads.UnityAdsManager
import com.example.ads.findActivity
import com.example.model.BirdSkins
import com.example.model.GameState
import com.example.ui.canvas.renderGameWorld
import com.example.ui.screens.AviaryShopDialog
import com.example.ui.screens.GameOverOverlay
import com.example.ui.screens.GetReadyOverlay
import com.example.ui.screens.InGameHud
import com.example.ui.screens.MissionsDialog
import com.example.ui.screens.PauseOverlay
import com.example.ui.screens.StartMenuOverlay

@Composable
fun BirdyGameScreen(viewModel: GameViewModel) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val haptics = LocalHapticFeedback.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val density = LocalDensity.current

    val gameState by viewModel.gameState.collectAsStateWithLifecycle()
    val currentGameState by rememberUpdatedState(gameState)
    val worldState = viewModel.world.collectAsStateWithLifecycle()
    val stats by viewModel.stats.collectAsStateWithLifecycle()
    val isRewardedAdReady by UnityAdsManager.isRewardedReady.collectAsStateWithLifecycle()
    val isRewardClaimed by viewModel.rewardClaimedThisRun.collectAsStateWithLifecycle()
    val equippedSkin = remember(stats.selectedSkinId) { BirdSkins.byId(stats.selectedSkinId) }
    val playerBitmap = ImageBitmap.imageResource(id = equippedSkin.drawableRes)

    // Only recompose HUD when discrete HUD values change, not every 60fps physics frame
    val hudWorldSnapshot by remember {
        derivedStateOf {
            val w = worldState.value
            w.copy(
                birdY = 0f,
                birdVelocity = 0f,
                birdRotation = 0f,
                wingPhase = 0f,
                squashFactor = 1f,
                blinkTimer = 0f,
                isBlinking = false,
                groundOffset = 0f,
                cityOffset = 0f,
                bushOffset = 0f,
                skyProgress = 0f,
                screenShake = 0f,
                flashAlpha = 0f,
                pipes = emptyList(),
                coins = emptyList(),
                powerUps = emptyList(),
                clouds = emptyList(),
                stars = emptyList(),
                particles = emptyList(),
                floatingTexts = emptyList(),
                slowMoRemaining = ((w.slowMoRemaining * 10f).toInt()) / 10f
            )
        }
    }

    var showAviary by remember { mutableStateOf(false) }
    var showMissions by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }

    // Auto-pause if app goes to background mid-flight
    LaunchedEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                viewModel.pauseGame()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
    }

    // Request keyboard focus for Spacebar / D-Pad support
    LaunchedEffect(Unit) {
        try {
            focusRequester.requestFocus()
        } catch (_: Exception) {
        }
    }

    // Listen for haptic cues
    LaunchedEffect(Unit) {
        viewModel.hapticCues.collect { cue ->
            when (cue) {
                HapticCue.FLAP -> haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                HapticCue.PICKUP -> haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                HapticCue.CRASH -> haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            }
        }
    }

    // Continuous 60fps+ frame-rate-independent loop
    LaunchedEffect(Unit) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos == 0L) {
                    lastNanos = frameNanos
                } else {
                    val dt = (frameNanos - lastNanos) / 1_000_000_000f
                    lastNanos = frameNanos
                    viewModel.tick(dt)
                }
            }
        }
    }

    // Handle Android system back button cleanly
    BackHandler(enabled = showAviary || showMissions || gameState != GameState.START) {
        when {
            showAviary -> showAviary = false
            showMissions -> showMissions = false
            gameState == GameState.PLAYING -> viewModel.pauseGame()
            gameState == GameState.PAUSED -> viewModel.resumeGame()
            gameState == GameState.GET_READY || gameState == GameState.GAME_OVER -> viewModel.returnHome()
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .focusRequester(focusRequester)
            .focusable()
            .onPreviewKeyEvent { keyEvent ->
                if (keyEvent.type == KeyEventType.KeyDown &&
                    (keyEvent.key == Key.Spacebar || keyEvent.key == Key.DirectionUp || keyEvent.key == Key.DirectionCenter)
                ) {
                    if (currentGameState == GameState.GET_READY || currentGameState == GameState.PLAYING) {
                        viewModel.onTapInput()
                        true
                    } else {
                        false
                    }
                } else {
                    false
                }
            }
            .testTag("game_screen_root")
    ) {
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }

        LaunchedEffect(widthPx, heightPx) {
            viewModel.updateViewportAspect(widthPx, heightPx)
        }

        // Live 60fps Scenic Game World Canvas (permanent pointerInput avoids drop on GET_READY -> PLAYING)
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            awaitFirstDown(requireUnconsumed = false)
                            if (currentGameState == GameState.GET_READY || currentGameState == GameState.PLAYING) {
                                viewModel.onTapInput()
                            }
                        }
                    }
                }
        ) {
            renderGameWorld(
                world = worldState.value,
                skin = equippedSkin,
                gameState = currentGameState,
                playerBitmap = playerBitmap
            )
        }

        val startVisibleState = remember { MutableTransitionState(false) }
        val gameOverSnapshot = remember { mutableStateOf(worldState.value) }
        LaunchedEffect(gameState) {
            startVisibleState.targetState = (gameState == GameState.START)
            if (gameState == GameState.GAME_OVER) {
                gameOverSnapshot.value = worldState.value
            }
        }

        // HUD & non-animated mid-game overlays
        when (gameState) {
            GameState.GET_READY -> {
                InGameHud(
                    world = hudWorldSnapshot,
                    isSoundEnabled = stats.isSoundEnabled,
                    onToggleSound = { viewModel.toggleSound() },
                    onPause = { viewModel.returnHome() }
                )
                GetReadyOverlay()
            }

            GameState.PLAYING -> {
                InGameHud(
                    world = hudWorldSnapshot,
                    isSoundEnabled = stats.isSoundEnabled,
                    onToggleSound = { viewModel.toggleSound() },
                    onPause = { viewModel.pauseGame() }
                )
            }

            GameState.PAUSED -> {
                InGameHud(
                    world = hudWorldSnapshot,
                    isSoundEnabled = stats.isSoundEnabled,
                    onToggleSound = { viewModel.toggleSound() },
                    onPause = { viewModel.resumeGame() }
                )
                PauseOverlay(
                    isSoundEnabled = stats.isSoundEnabled,
                    isHapticsEnabled = stats.isHapticsEnabled,
                    onToggleSound = { viewModel.toggleSound() },
                    onToggleHaptics = { viewModel.toggleHaptics() },
                    onResume = { viewModel.resumeGame() },
                    onRestart = { viewModel.enterGetReady() },
                    onHome = { viewModel.returnHome() }
                )
            }

            else -> Unit
        }

        // Smooth entrance and exit transition for Game Start overlay
        AnimatedVisibility(
            visibleState = startVisibleState,
            enter = fadeIn(animationSpec = tween(durationMillis = 240)),
            exit = fadeOut(animationSpec = tween(durationMillis = 190))
        ) {
            StartMenuOverlay(
                stats = stats,
                equippedSkin = equippedSkin,
                playerBitmap = playerBitmap,
                wingPhase = 0f,
                onPlayClick = {
                    if (currentGameState == GameState.START) viewModel.enterGetReady()
                },
                onOpenAviary = { showAviary = true },
                onOpenMissions = { showMissions = true },
                onToggleSound = { viewModel.toggleSound() }
            )
        }

        // Smooth entrance and exit transition for Game Over overlay
        AnimatedVisibility(
            visible = gameState == GameState.GAME_OVER,
            enter = fadeIn(animationSpec = tween(durationMillis = 240)),
            exit = fadeOut(animationSpec = tween(durationMillis = 190))
        ) {
            val finalWorld = if (gameState == GameState.GAME_OVER) worldState.value else gameOverSnapshot.value
            GameOverOverlay(
                world = finalWorld,
                stats = stats,
                isRewardedAdReady = isRewardedAdReady,
                isRewardClaimed = isRewardClaimed,
                onWatchRewardedAd = {
                    UnityAdsManager.showRewardedAd(
                        activity = activity,
                        onRewardEarned = { viewModel.grantRewardCoins(25) }
                    )
                },
                onRestart = {
                    if (currentGameState == GameState.GAME_OVER) {
                        UnityAdsManager.showInterstitialIfDue(activity) {
                            viewModel.enterGetReady()
                        }
                    }
                },
                onOpenAviary = { showAviary = true },
                onShare = {
                    val best = maxOf(stats.highScore, finalWorld.runScore)
                    val shareMsg = context.getString(R.string.share_score_text, finalWorld.runScore, best)
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, shareMsg)
                    }
                    context.startActivity(
                        Intent.createChooser(sendIntent, context.getString(R.string.share_chooser_title))
                    )
                },
                onHome = {
                    if (currentGameState == GameState.GAME_OVER) {
                        UnityAdsManager.showInterstitialIfDue(activity) {
                            viewModel.returnHome()
                        }
                    }
                }
            )
        }

        if (showAviary) {
            AviaryShopDialog(
                stats = stats,
                isRewardedAdReady = isRewardedAdReady,
                onWatchRewardedAd = {
                    UnityAdsManager.showRewardedAd(
                        activity = activity,
                        onRewardEarned = { viewModel.grantShopRewardCoins(25) }
                    )
                },
                onSelectOrPurchase = { skinId -> viewModel.selectOrPurchaseSkin(skinId) },
                onSelectOrPurchaseVoicePack = { packId -> viewModel.selectOrPurchaseVoicePack(packId) },
                onDismiss = { showAviary = false }
            )
        }

        if (showMissions) {
            MissionsDialog(
                stats = stats,
                onDismiss = { showMissions = false }
            )
        }
    }
}
