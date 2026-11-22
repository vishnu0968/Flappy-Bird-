package com.example.ui.canvas

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.model.BirdAccessory
import com.example.model.BirdSkin
import com.example.model.GameState
import com.example.model.GameWorldSnapshot
import com.example.model.PipeEntity
import com.example.model.PowerUpType
import com.example.model.WorldConfig
import com.example.ui.theme.ArcadeGold
import com.example.ui.theme.ShieldCyan
import com.example.ui.theme.SlowMoViolet
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

private val popupTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    textSize = 26f
    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    textAlign = Paint.Align.CENTER
}

private val popupStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    textSize = 26f
    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    textAlign = Paint.Align.CENTER
    style = Paint.Style.STROKE
    strokeWidth = 5f
    color = android.graphics.Color.BLACK
}

private val reusablePath = Path()
private val pipeOutlineStroke = Stroke(width = 2.5f)
private val coinOutlineStroke = Stroke(width = 2.2f)
private val shieldOutlineStroke = Stroke(width = 2.5f)
private val skylineHeights = floatArrayOf(95f, 145f, 75f, 165f, 115f, 130f, 85f, 150f)

private val pipeShaftBrush = Brush.horizontalGradient(
    colors = listOf(
        Color(0xFF1B5E20),
        Color(0xFF4CAF50),
        Color(0xFFA5D6A7),
        Color(0xFF43A047),
        Color(0xFF1B5E20)
    ),
    startX = 0f,
    endX = WorldConfig.PIPE_WIDTH
)

private val pipeLipWidth = WorldConfig.PIPE_WIDTH + WorldConfig.PIPE_LIP_EXTRA
private val pipeLipOffset = -WorldConfig.PIPE_LIP_EXTRA / 2f
private val pipeLipBrush = Brush.horizontalGradient(
    colors = listOf(
        Color(0xFF144A18),
        Color(0xFF66BB6A),
        Color(0xFFC8E6C9),
        Color(0xFF388E3C),
        Color(0xFF144A18)
    ),
    startX = pipeLipOffset,
    endX = pipeLipOffset + pipeLipWidth
)
private val pipeLipCorner = CornerRadius(6f, 6f)
private val coinHighlightCorner = CornerRadius(2f, 2f)
private val shieldAuraCorner = CornerRadius(12f, 12f)

fun DrawScope.renderGameWorld(
    world: GameWorldSnapshot,
    skin: BirdSkin,
    gameState: GameState,
    playerBitmap: ImageBitmap
) {
    val scaleFactor = size.height / WorldConfig.WORLD_HEIGHT
    val shakeX = if (world.screenShake > 0.2f) (Random.nextFloat() - 0.5f) * world.screenShake else 0f
    val shakeY = if (world.screenShake > 0.2f) (Random.nextFloat() - 0.5f) * world.screenShake else 0f

    scale(scaleX = scaleFactor, scaleY = scaleFactor, pivot = Offset.Zero) {
        translate(left = shakeX, top = shakeY) {
            // 1. Dynamic Sky Gradient (Day -> Sunset -> Night)
            val (topSky, bottomSky, nightAlpha) = computeSkyPalette(world.skyProgress)
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(topSky, bottomSky),
                    startY = 0f,
                    endY = WorldConfig.GROUND_Y
                ),
                topLeft = Offset(-30f, -30f),
                size = Size(world.worldWidth + 60f, WorldConfig.GROUND_Y + 40f)
            )

            // 2. Twinkling Stars (Sunset/Night)
            if (nightAlpha > 0.05f) {
                for (star in world.stars) {
                    val twinkle = 0.45f + 0.55f * sin(world.blinkTimer * 2.5f + star.twinkleOffset)
                    drawCircle(
                        color = Color.White.copy(alpha = (nightAlpha * twinkle).coerceIn(0f, 1f)),
                        radius = star.size,
                        center = Offset(star.xRatio * world.worldWidth, star.yRatio * WorldConfig.GROUND_Y)
                    )
                }
            }

            // 3. Sun / Moon Celestial Orb
            drawCelestialOrb(world.worldWidth, world.skyProgress, nightAlpha)

            // 4. Slow-Mo atmospheric tint
            if (world.slowMoRemaining > 0f) {
                drawRect(
                    color = SlowMoViolet.copy(alpha = 0.14f),
                    topLeft = Offset.Zero,
                    size = Size(world.worldWidth, WorldConfig.GROUND_Y)
                )
            }

            // 5. Distant Puffy Clouds
            for (cloud in world.clouds) {
                val cloudTint = lerp(Color.White, Color(0xFF90A4AE), nightAlpha * 0.75f)
                val r = 28f * cloud.scale
                drawCircle(
                    color = cloudTint.copy(alpha = cloud.alpha),
                    radius = r,
                    center = Offset(cloud.x, cloud.y)
                )
                drawCircle(
                    color = cloudTint.copy(alpha = cloud.alpha),
                    radius = r * 0.78f,
                    center = Offset(cloud.x - r * 0.72f, cloud.y + r * 0.18f)
                )
                drawCircle(
                    color = cloudTint.copy(alpha = cloud.alpha),
                    radius = r * 0.72f,
                    center = Offset(cloud.x + r * 0.72f, cloud.y + r * 0.22f)
                )
            }

            // 6. Parallax City Skyline
            drawParallaxSkyline(world.worldWidth, world.cityOffset, nightAlpha)

            // 7. Parallax Bushes / Rolling Hills
            drawParallaxBushes(world.worldWidth, world.bushOffset, nightAlpha)

            // 8. 3D Shaded Pipes
            for (pipe in world.pipes) {
                drawVolumetricPipe(pipe)
            }

            // 9. Spinning 3D Coins
            for (coin in world.coins) {
                drawSpinningCoin(coin.x, coin.y, coin.radius, coin.spinPhase)
            }

            // 10. Power-Ups
            for (pu in world.powerUps) {
                drawPowerUpOrb(pu.x, pu.y, pu.radius, pu.type, world.blinkTimer)
            }

            // 11. Scrolling Ground Track
            drawScrollingGround(world.worldWidth, world.groundOffset, nightAlpha)

            // 12. Particles
            for (p in world.particles) {
                drawCircle(
                    color = p.color.copy(alpha = p.alpha),
                    radius = p.radius,
                    center = Offset(p.x, p.y)
                )
            }

            // 13. Player Character (with invulnerability blink if shielded recently)
            val showBird = world.invulnTimer <= 0f || ((world.invulnTimer * 16f).toInt() % 2 == 0)
            if (showBird) {
                drawBirdCharacter(
                    centerX = world.birdX,
                    centerY = world.birdY,
                    radius = WorldConfig.BIRD_RADIUS * 1.18f,
                    skin = skin,
                    playerBitmap = playerBitmap,
                    rotation = world.birdRotation,
                    wingPhase = world.wingPhase,
                    squashFactor = world.squashFactor,
                    isShocked = gameState == GameState.GAME_OVER,
                    hasShield = world.hasShield,
                    pulseTime = world.blinkTimer
                )
            }

            // 14. Floating Score / Pickup Popups
            for (ft in world.floatingTexts) {
                val alpha = (ft.life / ft.maxLife).coerceIn(0f, 1f)
                popupStrokePaint.alpha = (alpha * 220).toInt()
                popupTextPaint.color = ft.color.toArgb()
                popupTextPaint.alpha = (alpha * 255).toInt()
                drawContext.canvas.nativeCanvas.drawText(ft.text, ft.x, ft.y, popupStrokePaint)
                drawContext.canvas.nativeCanvas.drawText(ft.text, ft.x, ft.y, popupTextPaint)
            }
        }

        // 15. Impact Flash Overlay
        if (world.flashAlpha > 0.01f) {
            drawRect(
                color = Color.White.copy(alpha = world.flashAlpha.coerceIn(0f, 0.85f)),
                topLeft = Offset.Zero,
                size = Size(world.worldWidth, WorldConfig.WORLD_HEIGHT)
            )
        }
    }
}

private fun computeSkyPalette(skyProgress: Float): Triple<Color, Color, Float> {
    val dayTop = Color(0xFF1E88E5)
    val dayBottom = Color(0xFF90CAF9)
    val sunsetTop = Color(0xFF6A1B9A)
    val sunsetBottom = Color(0xFFFF8A65)
    val nightTop = Color(0xFF0A1424)
    val nightBottom = Color(0xFF1D3557)

    val phase = skyProgress % 3f
    return when {
        phase < 1f -> {
            val t = phase
            Triple(lerp(dayTop, sunsetTop, t), lerp(dayBottom, sunsetBottom, t), t * 0.25f)
        }
        phase < 2f -> {
            val t = phase - 1f
            Triple(lerp(sunsetTop, nightTop, t), lerp(sunsetBottom, nightBottom, t), 0.25f + t * 0.75f)
        }
        else -> {
            val t = phase - 2f
            Triple(lerp(nightTop, dayTop, t), lerp(nightBottom, dayBottom, t), 1f - t)
        }
    }
}

private fun DrawScope.drawCelestialOrb(worldWidth: Float, skyProgress: Float, nightAlpha: Float) {
    val cx = worldWidth * 0.78f
    val cy = 155f + sin((skyProgress % 3f) * 1.05f) * 55f
    val orbColor = lerp(Color(0xFFFFF176), Color(0xFFE0F7FA), nightAlpha)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(orbColor.copy(alpha = 0.45f), Color.Transparent),
            center = Offset(cx, cy),
            radius = 78f
        ),
        radius = 78f,
        center = Offset(cx, cy)
    )
    drawCircle(
        color = orbColor,
        radius = 30f,
        center = Offset(cx, cy)
    )
    if (nightAlpha > 0.55f) {
        drawCircle(
            color = Color(0xFF0D1B2A).copy(alpha = nightAlpha * 0.9f),
            radius = 24f,
            center = Offset(cx + 12f, cy - 8f)
        )
    }
}

private fun DrawScope.drawParallaxSkyline(worldWidth: Float, cityOffset: Float, nightAlpha: Float) {
    val baseY = WorldConfig.GROUND_Y - 35f
    val buildingColor = lerp(Color(0xFF78B7D8), Color(0xFF1A2A3A), nightAlpha * 0.85f)
    val tileWidth = 320f
    val startX = -cityOffset
    val repeats = (worldWidth / tileWidth).toInt() + 3

    for (tile in 0 until repeats) {
        val originX = startX + tile * tileWidth
        for (i in skylineHeights.indices) {
            val bw = 40f
            val bx = originX + i * bw
            val bh = skylineHeights[i]
            drawRect(
                color = buildingColor,
                topLeft = Offset(bx, baseY - bh),
                size = Size(bw - 3f, bh + 40f)
            )
            if (nightAlpha > 0.35f) {
                val winAlpha = ((nightAlpha - 0.35f) / 0.65f).coerceIn(0f, 1f) * 0.75f
                for (wy in 12 until bh.toInt() - 14 step 20) {
                    if ((i + wy) % 3 != 0) {
                        drawRect(
                            color = Color(0xFFFFD54F).copy(alpha = winAlpha),
                            topLeft = Offset(bx + 8f, baseY - bh + wy),
                            size = Size(7f, 9f)
                        )
                    }
                    if ((i + wy) % 2 == 0) {
                        drawRect(
                            color = Color(0xFFFFD54F).copy(alpha = winAlpha),
                            topLeft = Offset(bx + 21f, baseY - bh + wy),
                            size = Size(7f, 9f)
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawParallaxBushes(worldWidth: Float, bushOffset: Float, nightAlpha: Float) {
    val baseY = WorldConfig.GROUND_Y
    val bushBack = lerp(Color(0xFF66BB6A), Color(0xFF1B5E20), nightAlpha * 0.7f)
    val bushFront = lerp(Color(0xFF81C784), Color(0xFF2E7D32), nightAlpha * 0.7f)
    val tileWidth = 180f
    val repeats = (worldWidth / tileWidth).toInt() + 3
    val startX = -bushOffset

    for (tile in 0 until repeats) {
        val ox = startX + tile * tileWidth
        drawCircle(color = bushBack, radius = 48f, center = Offset(ox + 45f, baseY - 10f))
        drawCircle(color = bushBack, radius = 38f, center = Offset(ox + 125f, baseY - 6f))
        drawCircle(color = bushFront, radius = 34f, center = Offset(ox + 15f, baseY + 2f))
        drawCircle(color = bushFront, radius = 40f, center = Offset(ox + 85f, baseY - 2f))
        drawCircle(color = bushFront, radius = 32f, center = Offset(ox + 155f, baseY + 4f))
    }
}

private fun DrawScope.drawVolumetricPipe(pipe: PipeEntity) {
    val outlineColor = if (pipe.isMoving) Color(0xFFFFD54F) else Color(0xFF103813)
    val topShaftH = max(0f, pipe.topHeight - WorldConfig.PIPE_LIP_HEIGHT)
    val botLipY = pipe.bottomTopY
    val botShaftY = botLipY + WorldConfig.PIPE_LIP_HEIGHT
    val botShaftH = max(0f, WorldConfig.GROUND_Y - botShaftY)

    translate(left = pipe.x, top = 0f) {
        // Top pipe shaft
        drawRect(
            brush = pipeShaftBrush,
            topLeft = Offset(0f, -20f),
            size = Size(pipe.width, topShaftH + 20f)
        )
        drawRect(
            color = outlineColor,
            topLeft = Offset(0f, -20f),
            size = Size(pipe.width, topShaftH + 20f),
            style = pipeOutlineStroke
        )
        // Top pipe collar
        drawRoundRect(
            brush = pipeLipBrush,
            topLeft = Offset(pipeLipOffset, pipe.topHeight - WorldConfig.PIPE_LIP_HEIGHT),
            size = Size(pipeLipWidth, WorldConfig.PIPE_LIP_HEIGHT),
            cornerRadius = pipeLipCorner
        )
        drawRoundRect(
            color = outlineColor,
            topLeft = Offset(pipeLipOffset, pipe.topHeight - WorldConfig.PIPE_LIP_HEIGHT),
            size = Size(pipeLipWidth, WorldConfig.PIPE_LIP_HEIGHT),
            cornerRadius = pipeLipCorner,
            style = pipeOutlineStroke
        )

        // Bottom pipe shaft
        drawRect(
            brush = pipeShaftBrush,
            topLeft = Offset(0f, botShaftY),
            size = Size(pipe.width, botShaftH)
        )
        drawRect(
            color = outlineColor,
            topLeft = Offset(0f, botShaftY),
            size = Size(pipe.width, botShaftH),
            style = pipeOutlineStroke
        )
        // Bottom pipe collar
        drawRoundRect(
            brush = pipeLipBrush,
            topLeft = Offset(pipeLipOffset, botLipY),
            size = Size(pipeLipWidth, WorldConfig.PIPE_LIP_HEIGHT),
            cornerRadius = pipeLipCorner
        )
        drawRoundRect(
            color = outlineColor,
            topLeft = Offset(pipeLipOffset, botLipY),
            size = Size(pipeLipWidth, WorldConfig.PIPE_LIP_HEIGHT),
            cornerRadius = pipeLipCorner,
            style = pipeOutlineStroke
        )
    }
}

private fun DrawScope.drawSpinningCoin(x: Float, y: Float, radius: Float, spinPhase: Float) {
    val spinWidthFactor = abs(cos(spinPhase)).coerceAtLeast(0.22f)
    drawCircle(
        color = ArcadeGold.copy(alpha = 0.25f),
        radius = radius * 1.45f,
        center = Offset(x, y)
    )
    scale(scaleX = spinWidthFactor, scaleY = 1f, pivot = Offset(x, y)) {
        drawCircle(
            color = Color(0xFFFFC107),
            radius = radius,
            center = Offset(x, y)
        )
        drawCircle(
            color = Color(0xFFFFF59D),
            radius = radius * 0.58f,
            center = Offset(x - radius * 0.16f, y - radius * 0.16f)
        )
        drawCircle(
            color = Color(0xFFBF360C),
            radius = radius,
            center = Offset(x, y),
            style = coinOutlineStroke
        )
        drawRoundRect(
            color = Color(0xFFFFF59D),
            topLeft = Offset(x - 2.5f, y - radius * 0.45f),
            size = Size(5f, radius * 0.9f),
            cornerRadius = coinHighlightCorner
        )
    }
}

private fun DrawScope.drawPowerUpOrb(
    x: Float,
    y: Float,
    radius: Float,
    type: PowerUpType,
    pulseTime: Float
) {
    val coreColor = if (type == PowerUpType.SHIELD) ShieldCyan else SlowMoViolet
    val pulse = 1f + 0.14f * sin(pulseTime * 6f)
    drawCircle(
        color = coreColor.copy(alpha = 0.28f),
        radius = radius * 1.45f * pulse,
        center = Offset(x, y)
    )
    drawCircle(
        color = coreColor,
        radius = radius,
        center = Offset(x, y)
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.45f),
        radius = radius * 0.42f,
        center = Offset(x - radius * 0.26f, y - radius * 0.26f)
    )
    drawCircle(
        color = Color.White,
        radius = radius,
        center = Offset(x, y),
        style = shieldOutlineStroke
    )
    if (type == PowerUpType.SHIELD) {
        reusablePath.reset()
        reusablePath.moveTo(x, y - 9f)
        reusablePath.lineTo(x + 8f, y - 5f)
        reusablePath.lineTo(x + 6f, y + 4f)
        reusablePath.lineTo(x, y + 10f)
        reusablePath.lineTo(x - 6f, y + 4f)
        reusablePath.lineTo(x - 8f, y - 5f)
        reusablePath.close()
        drawPath(reusablePath, color = Color.White, style = shieldOutlineStroke)
    } else {
        drawCircle(color = Color.White, radius = 9f, center = Offset(x, y), style = coinOutlineStroke)
        drawLine(Color.White, Offset(x, y), Offset(x, y - 5.5f), strokeWidth = 2.2f, cap = StrokeCap.Round)
        drawLine(Color.White, Offset(x, y), Offset(x + 4.5f, y + 1.5f), strokeWidth = 2.2f, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawScrollingGround(worldWidth: Float, groundOffset: Float, nightAlpha: Float) {
    val groundY = WorldConfig.GROUND_Y
    val grassTop = lerp(Color(0xFF7CB342), Color(0xFF33691E), nightAlpha * 0.6f)
    val grassStripe = lerp(Color(0xFF9CCC65), Color(0xFF558B2F), nightAlpha * 0.6f)
    val dirtLight = lerp(Color(0xFFD7B98E), Color(0xFF5D4037), nightAlpha * 0.65f)
    val dirtDark = lerp(Color(0xFFB38B59), Color(0xFF3E2723), nightAlpha * 0.65f)

    // Dirt base
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(dirtLight, dirtDark),
            startY = groundY + 28f,
            endY = WorldConfig.WORLD_HEIGHT + 30f
        ),
        topLeft = Offset(-20f, groundY + 28f),
        size = Size(worldWidth + 40f, WorldConfig.GROUND_HEIGHT + 30f)
    )

    // Grass turf top bar
    drawRect(
        color = grassTop,
        topLeft = Offset(-20f, groundY),
        size = Size(worldWidth + 40f, 28f)
    )

    // Diagonal scrolling stripes on grass turf (reuse single Path across all stripes)
    val stripeSpacing = 48f
    var sx = -groundOffset - stripeSpacing
    reusablePath.reset()
    while (sx < worldWidth + stripeSpacing) {
        reusablePath.moveTo(sx, groundY + 26f)
        reusablePath.lineTo(sx + 16f, groundY + 2f)
        reusablePath.lineTo(sx + 34f, groundY + 2f)
        reusablePath.lineTo(sx + 18f, groundY + 26f)
        reusablePath.close()
        sx += stripeSpacing
    }
    drawPath(reusablePath, color = grassStripe)

    // Crisp turf borders
    drawLine(
        color = Color(0xFF1B5E20),
        start = Offset(-20f, groundY),
        end = Offset(worldWidth + 20f, groundY),
        strokeWidth = 3f
    )
    drawLine(
        color = Color(0xFF4E342E),
        start = Offset(-20f, groundY + 28f),
        end = Offset(worldWidth + 20f, groundY + 28f),
        strokeWidth = 3f
    )
}

fun DrawScope.drawBirdCharacter(
    centerX: Float,
    centerY: Float,
    radius: Float,
    skin: BirdSkin,
    playerBitmap: ImageBitmap,
    rotation: Float,
    wingPhase: Float,
    squashFactor: Float = 1f,
    isShocked: Boolean = false,
    hasShield: Boolean = false,
    pulseTime: Float = 0f
) {
    val aspect = playerBitmap.width.toFloat() / playerBitmap.height.toFloat().coerceAtLeast(1f)
    val halfH = radius * 1.18f
    val halfW = halfH * aspect

    // Shield bubble aura (only shown when Shield power-up is active in-game)
    if (hasShield) {
        val pulse = 1.24f + 0.06f * sin(pulseTime * 7f)
        val auraW = halfW * pulse
        val auraH = halfH * pulse
        drawRoundRect(
            color = ShieldCyan.copy(alpha = 0.35f),
            topLeft = Offset(centerX - auraW, centerY - auraH),
            size = Size(auraW * 2f, auraH * 2f),
            cornerRadius = shieldAuraCorner
        )
        drawRoundRect(
            color = Color.White.copy(alpha = 0.85f),
            topLeft = Offset(centerX - auraW, centerY - auraH),
            size = Size(auraW * 2f, auraH * 2f),
            cornerRadius = shieldAuraCorner,
            style = shieldOutlineStroke
        )
    }

    rotate(degrees = rotation, pivot = Offset(centerX, centerY)) {
        scale(scaleX = 1f / squashFactor, scaleY = squashFactor, pivot = Offset(centerX, centerY)) {
            val leftInt = (centerX - halfW).roundToInt()
            val topInt = (centerY - halfH).roundToInt()
            val widthInt = (halfW * 2f).roundToInt().coerceAtLeast(1)
            val heightInt = (halfH * 2f).roundToInt().coerceAtLeast(1)
            drawImage(
                image = playerBitmap,
                dstOffset = IntOffset(leftInt, topInt),
                dstSize = IntSize(widthInt, heightInt)
            )
            if (isShocked) {
                drawRect(
                    color = Color.Red.copy(alpha = 0.22f),
                    topLeft = Offset(centerX - halfW, centerY - halfH),
                    size = Size(halfW * 2f, halfH * 2f)
                )
            }
        }
    }
}
