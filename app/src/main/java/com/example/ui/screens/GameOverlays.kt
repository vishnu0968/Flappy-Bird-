package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.BirdSkin
import com.example.model.GameWorldSnapshot
import com.example.model.MedalTier
import com.example.model.PersistentStats
import com.example.ui.canvas.drawBirdCharacter
import com.example.ui.components.ArcadeButton
import com.example.ui.components.CoinIconBadge
import com.example.ui.components.GameIcons
import com.example.ui.components.MedalBadge
import com.example.ui.components.OutlinedArcadeText
import com.example.ui.components.StatPill
import com.example.ui.components.UnityBannerAd
import com.example.ui.theme.ArcadeGold
import com.example.ui.theme.ArcadeGreen
import com.example.ui.theme.ArcadeGreenDark
import com.example.ui.theme.ArcadeOrange
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamCardBorder
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.DarkInk
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.ShieldCyan
import com.example.ui.theme.SlowMoViolet
import kotlin.math.sin

@Composable
fun InGameHud(
    world: GameWorldSnapshot,
    isSoundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onPause: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        // Left: Run Coin Counter + Active PowerUp Badges
        Column(
            modifier = Modifier.align(Alignment.TopStart),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.Black.copy(alpha = 0.42f),
                border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CoinIconBadge(size = 18.dp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${world.runCoins}",
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color.White,
                        modifier = Modifier.testTag("hud_coins_text")
                    )
                }
            }

            if (world.hasShield) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = ShieldCyan.copy(alpha = 0.25f),
                    border = BorderStroke(1.5.dp, ShieldCyan)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = GameIcons.Shield,
                            contentDescription = stringResource(R.string.shield_active),
                            tint = ShieldCyan,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.shield_active),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                }
            }

            if (world.slowMoRemaining > 0f) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = SlowMoViolet.copy(alpha = 0.35f),
                    border = BorderStroke(1.5.dp, Color(0xFFB388FF))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = GameIcons.Speed,
                            contentDescription = stringResource(R.string.slow_mo_active),
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${String.format("%.1f", world.slowMoRemaining)}s",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // Center: Large Outlined Score
        OutlinedArcadeText(
            text = "${world.runScore}",
            fontSize = 56.sp,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 6.dp)
                .testTag("score_text")
        )

        // Right: Mute + Pause buttons (>= 48.dp touch target)
        Row(
            modifier = Modifier.align(Alignment.TopEnd),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = onToggleSound,
                modifier = Modifier
                    .size(48.dp)
                    .background(Color.Black.copy(alpha = 0.38f), CircleShape)
                    .border(1.5.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                    .testTag("mute_button")
            ) {
                Icon(
                    imageVector = if (isSoundEnabled) GameIcons.VolumeUp else GameIcons.VolumeOff,
                    contentDescription = stringResource(R.string.cd_mute),
                    tint = Color.White
                )
            }
            IconButton(
                onClick = onPause,
                modifier = Modifier
                    .size(48.dp)
                    .background(Color.Black.copy(alpha = 0.38f), CircleShape)
                    .border(1.5.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                    .testTag("pause_button")
            ) {
                Icon(
                    imageVector = GameIcons.Pause,
                    contentDescription = stringResource(R.string.cd_pause),
                    tint = Color.White
                )
            }
        }
    }
}

@Composable
fun GetReadyOverlay() {
    val infiniteTransition = rememberInfiniteTransition(label = "ready_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 74.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OutlinedArcadeText(
                text = stringResource(R.string.get_ready),
                fontSize = 38.sp,
                fillColor = ArcadeGold,
                outlineColor = Color(0xFF4E342E)
            )
        }

        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 110.dp)
                .scale(pulseScale),
            shape = RoundedCornerShape(50),
            color = Color.Black.copy(alpha = 0.45f),
            border = BorderStroke(2.dp, Color.White.copy(alpha = 0.65f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = GameIcons.TouchApp,
                    contentDescription = null,
                    tint = ArcadeGold,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.tap_to_flap),
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun AnimatedVisibilityScope.StartMenuOverlay(
    stats: PersistentStats,
    equippedSkin: BirdSkin,
    playerBitmap: ImageBitmap,
    wingPhase: Float,
    onPlayClick: () -> Unit,
    onOpenAviary: () -> Unit,
    onOpenMissions: () -> Unit,
    onToggleSound: () -> Unit
) {
    val idleTransition = rememberInfiniteTransition(label = "start_hero_bob")
    val idlePhase by idleTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * kotlin.math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1700, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "start_hero_phase"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.25f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(20.dp)
    ) {
        // Top Bar: Stats + Mute
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .animateEnterExit(
                    enter = fadeIn(tween(220)) + slideInVertically(tween(240, easing = FastOutSlowInEasing)) { -it / 3 },
                    exit = fadeOut(tween(160)) + slideOutVertically(tween(180)) { -it / 3 }
                ),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatPill(
                    label = stringResource(R.string.best_label),
                    value = "${stats.highScore}",
                    accentColor = ArcadeGold,
                    icon = GameIcons.EmojiEvents
                )
                StatPill(
                    label = stringResource(R.string.coins_label),
                    value = "${stats.totalCoins}",
                    accentColor = ArcadeGold,
                    icon = GameIcons.MonetizationOn
                )
            }

            IconButton(
                onClick = onToggleSound,
                modifier = Modifier
                    .size(48.dp)
                    .background(Color.Black.copy(alpha = 0.4f), CircleShape)
                    .border(1.5.dp, Color.White.copy(alpha = 0.4f), CircleShape)
                    .testTag("start_mute_button")
            ) {
                Icon(
                    imageVector = if (stats.isSoundEnabled) GameIcons.VolumeUp else GameIcons.VolumeOff,
                    contentDescription = stringResource(R.string.cd_mute),
                    tint = Color.White
                )
            }
        }

        // Center Hero Menu Card
        Card(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 58.dp)
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .animateEnterExit(
                    enter = fadeIn(tween(240)) +
                        scaleIn(
                            initialScale = 0.92f,
                            animationSpec = spring(
                                dampingRatio = 0.78f,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        ) +
                        slideInVertically(tween(250, easing = FastOutSlowInEasing)) { it / 10 },
                    exit = fadeOut(tween(160)) +
                        scaleOut(targetScale = 0.94f, animationSpec = tween(180)) +
                        slideOutVertically(tween(180)) { it / 14 }
                )
                .verticalScroll(rememberScrollState()),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = CreamCard.copy(alpha = 0.96f)),
            border = BorderStroke(3.dp, CreamCardBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 14.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Title
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedArcadeText(
                        text = stringResource(R.string.title_birdy),
                        fontSize = 38.sp,
                        fillColor = ArcadeOrange,
                        outlineColor = Color(0xFF4E342E)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedArcadeText(
                        text = stringResource(R.string.title_bird),
                        fontSize = 38.sp,
                        fillColor = ArcadeGold,
                        outlineColor = Color(0xFF4E342E)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Live Animated Hero Showcase featuring the Player's Photo
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(165.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .border(2.dp, CreamCardBorder.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0xFF1E88E5), Color(0xFF81D4FA))
                            )
                        )
                        // Mini clouds
                        drawCircle(Color.White.copy(alpha = 0.75f), 26f, Offset(size.width * 0.2f, size.height * 0.28f))
                        drawCircle(Color.White.copy(alpha = 0.75f), 20f, Offset(size.width * 0.25f, size.height * 0.32f))
                        drawCircle(Color.White.copy(alpha = 0.75f), 28f, Offset(size.width * 0.8f, size.height * 0.26f))
                        drawCircle(Color.White.copy(alpha = 0.75f), 20f, Offset(size.width * 0.75f, size.height * 0.3f))
                        // Mini grass ground strip
                        drawRect(
                            color = Color(0xFF66BB6A),
                            topLeft = Offset(0f, size.height * 0.84f),
                            size = Size(size.width, size.height * 0.16f)
                        )
                        // Animated player photo character bobbing in the center
                        val bobOffset = sin(if (wingPhase != 0f) wingPhase * 0.4f else idlePhase) * 8f
                        drawBirdCharacter(
                            centerX = size.width * 0.5f,
                            centerY = size.height * 0.46f + bobOffset,
                            radius = size.minDimension * 0.26f,
                            skin = equippedSkin,
                            playerBitmap = playerBitmap,
                            rotation = -6f,
                            wingPhase = wingPhase,
                            hasShield = false
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.subtitle_arcade),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = DarkInk.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Play CTA
                ArcadeButton(
                    text = stringResource(R.string.btn_play),
                    onClick = onPlayClick,
                    containerColor = ArcadeGreen,
                    shadowColor = ArcadeGreenDark,
                    icon = Icons.Default.PlayArrow,
                    fontSize = 24.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("start_button")
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Secondary Action Row: Aviary & Missions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ArcadeButton(
                        text = stringResource(R.string.btn_aviary),
                        onClick = onOpenAviary,
                        containerColor = ArcadeOrange,
                        shadowColor = Color(0xFFBF360C),
                        icon = GameIcons.Palette,
                        fontSize = 16.sp,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("aviary_button")
                    )
                    ArcadeButton(
                        text = stringResource(R.string.btn_missions),
                        onClick = onOpenMissions,
                        containerColor = Color(0xFF0288D1),
                        shadowColor = Color(0xFF01579B),
                        icon = GameIcons.EmojiEvents,
                        fontSize = 16.sp,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("missions_button")
                    )
                }
            }
        }

        UnityBannerAd(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .testTag("start_banner_ad")
        )
    }
}

@Composable
fun PauseOverlay(
    isSoundEnabled: Boolean,
    isHapticsEnabled: Boolean,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onHome: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = CreamCard),
            border = BorderStroke(3.dp, CreamCardBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 14.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                OutlinedArcadeText(
                    text = stringResource(R.string.paused_title),
                    fontSize = 32.sp,
                    fillColor = ArcadeOrange,
                    outlineColor = Color(0xFF4E342E)
                )
                Spacer(modifier = Modifier.height(18.dp))

                // Settings toggles
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(GameIcons.VolumeUp, contentDescription = null, tint = DarkInk)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.sound_fx),
                            style = MaterialTheme.typography.titleMedium,
                            color = DarkInk
                        )
                    }
                    Switch(checked = isSoundEnabled, onCheckedChange = { onToggleSound() })
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(GameIcons.Vibration, contentDescription = null, tint = DarkInk)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.haptic_feedback),
                            style = MaterialTheme.typography.titleMedium,
                            color = DarkInk
                        )
                    }
                    Switch(checked = isHapticsEnabled, onCheckedChange = { onToggleHaptics() })
                }

                Spacer(modifier = Modifier.height(20.dp))

                ArcadeButton(
                    text = stringResource(R.string.btn_resume),
                    onClick = onResume,
                    containerColor = ArcadeGreen,
                    shadowColor = ArcadeGreenDark,
                    icon = Icons.Default.PlayArrow,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("resume_button")
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ArcadeButton(
                        text = stringResource(R.string.btn_restart),
                        onClick = onRestart,
                        containerColor = ArcadeOrange,
                        shadowColor = Color(0xFFBF360C),
                        icon = Icons.Default.Refresh,
                        fontSize = 15.sp,
                        modifier = Modifier.weight(1f)
                    )
                    ArcadeButton(
                        text = stringResource(R.string.btn_home),
                        onClick = onHome,
                        containerColor = Color(0xFF607D8B),
                        shadowColor = Color(0xFF37474F),
                        icon = Icons.Default.Home,
                        fontSize = 15.sp,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun AnimatedVisibilityScope.GameOverOverlay(
    world: GameWorldSnapshot,
    stats: PersistentStats,
    isRewardedAdReady: Boolean,
    isRewardClaimed: Boolean,
    onWatchRewardedAd: () -> Unit,
    onRestart: () -> Unit,
    onOpenAviary: () -> Unit,
    onShare: () -> Unit,
    onHome: () -> Unit
) {
    var targetScore by remember { mutableIntStateOf(0) }
    LaunchedEffect(world.runScore) {
        targetScore = world.runScore
    }
    val animatedScore by animateIntAsState(
        targetValue = targetScore,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "score_countup"
    )

    val displayBest = maxOf(stats.highScore, world.runScore)
    val medal = MedalTier.fromScore(world.runScore)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .padding(bottom = 58.dp)
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.animateEnterExit(
                    enter = fadeIn(tween(220)) +
                        scaleIn(
                            initialScale = 0.86f,
                            animationSpec = spring(
                                dampingRatio = 0.72f,
                                stiffness = Spring.StiffnessMedium
                            )
                        ) +
                        slideInVertically(tween(240, easing = FastOutSlowInEasing)) { -it / 2 },
                    exit = fadeOut(tween(160)) +
                        slideOutVertically(tween(180)) { -it / 3 }
                )
            ) {
                OutlinedArcadeText(
                    text = stringResource(R.string.game_over),
                    fontSize = 40.sp,
                    fillColor = Color(0xFFFF7043),
                    outlineColor = Color(0xFF4A148C)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Classic Scoreboard Card + Actions animated together smoothly
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateEnterExit(
                        enter = fadeIn(tween(250)) +
                            scaleIn(
                                initialScale = 0.94f,
                                animationSpec = spring(
                                    dampingRatio = 0.80f,
                                    stiffness = Spring.StiffnessMediumLow
                                )
                            ) +
                            slideInVertically(tween(260, easing = FastOutSlowInEasing)) { it / 6 },
                        exit = fadeOut(tween(170)) +
                            scaleOut(targetScale = 0.95f, animationSpec = tween(180)) +
                            slideOutVertically(tween(180)) { it / 10 }
                    )
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = CreamCard),
                    border = BorderStroke(3.dp, CreamCardBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 14.dp)
                ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left: Medal Showcase
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = stringResource(R.string.medal_label),
                                style = MaterialTheme.typography.labelSmall,
                                color = CreamCardBorder
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            MedalBadge(medalTier = medal, size = 72.dp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = medal.label,
                                fontFamily = FredokaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = DarkInk
                            )
                        }

                        // Right: Score & Best
                        Column(
                            horizontalAlignment = Alignment.End,
                            modifier = Modifier.weight(1.2f)
                        ) {
                            Text(
                                text = stringResource(R.string.score_label),
                                style = MaterialTheme.typography.labelSmall,
                                color = CreamCardBorder
                            )
                            Text(
                                text = "$animatedScore",
                                fontFamily = FredokaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 36.sp,
                                color = DarkInk,
                                modifier = Modifier.testTag("final_score_text")
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (world.isNewBest && world.runScore > 0) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = CrimsonAlert,
                                        modifier = Modifier.padding(end = 6.dp)
                                    ) {
                                        Text(
                                            text = stringResource(R.string.new_best_badge),
                                            color = Color.White,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = stringResource(R.string.best_label),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CreamCardBorder
                                )
                            }
                            Text(
                                text = "$displayBest",
                                fontFamily = FredokaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 28.sp,
                                color = ArcadeOrange,
                                modifier = Modifier.testTag("high_score_text")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Coins earned strip
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFFFECB3),
                        border = BorderStroke(1.5.dp, Color(0xFFFFCA28))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CoinIconBadge(size = 20.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Run Coins: +${world.runCoins}",
                                    fontFamily = FredokaFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkInk
                                )
                            }
                            Text(
                                text = "Total: ${stats.totalCoins}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF795548)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            ArcadeButton(
                text = stringResource(R.string.btn_play_again),
                onClick = onRestart,
                containerColor = ArcadeGreen,
                shadowColor = ArcadeGreenDark,
                icon = Icons.Default.Refresh,
                fontSize = 22.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("restart_button")
            )

            Spacer(modifier = Modifier.height(10.dp))

            ArcadeButton(
                text = when {
                    isRewardClaimed -> stringResource(R.string.ad_reward_claimed)
                    isRewardedAdReady -> stringResource(R.string.btn_watch_ad_coins)
                    else -> stringResource(R.string.ad_loading)
                },
                onClick = onWatchRewardedAd,
                containerColor = ArcadeGold,
                shadowColor = Color(0xFFF57F17),
                contentColor = DarkInk,
                icon = GameIcons.PlayCircle,
                fontSize = 16.sp,
                enabled = isRewardedAdReady && !isRewardClaimed,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("rewarded_ad_button")
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ArcadeButton(
                    text = stringResource(R.string.btn_aviary),
                    onClick = onOpenAviary,
                    containerColor = ArcadeOrange,
                    shadowColor = Color(0xFFBF360C),
                    icon = GameIcons.Palette,
                    fontSize = 14.sp,
                    modifier = Modifier.weight(1f)
                )
                ArcadeButton(
                    text = stringResource(R.string.btn_share),
                    onClick = onShare,
                    containerColor = Color(0xFF0288D1),
                    shadowColor = Color(0xFF01579B),
                    icon = Icons.Default.Share,
                    fontSize = 14.sp,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("share_button")
                )
                ArcadeButton(
                    text = stringResource(R.string.btn_home),
                    onClick = onHome,
                    containerColor = Color(0xFF607D8B),
                    shadowColor = Color(0xFF37474F),
                    icon = Icons.Default.Home,
                    fontSize = 14.sp,
                        modifier = Modifier.weight(0.9f)
                    )
                }
            }
        }

        UnityBannerAd(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .testTag("gameover_banner_ad")
        )
    }
}
