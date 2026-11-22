package com.example.physics

import androidx.compose.ui.graphics.Color
import com.example.model.BirdSkin
import com.example.model.CloudEntity
import com.example.model.CoinEntity
import com.example.model.FloatingTextEntity
import com.example.model.GameState
import com.example.model.GameWorldSnapshot
import com.example.model.ParticleEntity
import com.example.model.PipeEntity
import com.example.model.PowerUpEntity
import com.example.model.PowerUpType
import com.example.model.WorldConfig
import com.example.ui.theme.ArcadeGold
import com.example.ui.theme.ShieldCyan
import com.example.ui.theme.SlowMoViolet
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

enum class PhysicsEvent {
    SCORED,
    COIN_PICKUP,
    POWER_UP_PICKUP,
    SHIELD_SAVED,
    CRASHED,
    NEW_BEST
}

data class PhysicsStepResult(
    val world: GameWorldSnapshot,
    val events: Set<PhysicsEvent> = emptySet(),
    val crashed: Boolean = false
)

/**
 * Pure Kotlin physics engine handling delta-time gravity, velocity integration,
 * obstacle kinematics, and collision detection for the Compose game loop.
 */
class PhysicsEngine(
    private val gravity: Float = WorldConfig.GRAVITY,
    private val flapVelocity: Float = WorldConfig.FLAP_VELOCITY,
    private val maxFallVelocity: Float = WorldConfig.MAX_FALL_VELOCITY,
    private val birdRadius: Float = WorldConfig.BIRD_RADIUS,
    private val hitboxForgiveness: Float = WorldConfig.HITBOX_FORGIVENESS,
    private val groundY: Float = WorldConfig.GROUND_Y
) {
    private var entityIdCounter = 1L
    private var distanceSinceLastPipe = WorldConfig.PIPE_SPAWN_SPACING * 0.55f
    private var totalElapsed = 0f

    fun resetRun() {
        distanceSinceLastPipe = WorldConfig.PIPE_SPAWN_SPACING * 0.55f
    }

    fun applyFlap(world: GameWorldSnapshot, skin: BirdSkin): GameWorldSnapshot {
        val flapParticles = List(6) {
            ParticleEntity(
                x = world.birdX - 10f + Random.nextFloat() * 12f,
                y = world.birdY + 6f + Random.nextFloat() * 10f,
                vx = -55f - Random.nextFloat() * 65f,
                vy = 40f + Random.nextFloat() * 85f,
                radius = 3.5f + Random.nextFloat() * 3.5f,
                color = if (it % 2 == 0) skin.trailColor else Color.White,
                life = 0.45f,
                maxLife = 0.45f
            )
        }
        return world.copy(
            birdVelocity = flapVelocity,
            birdRotation = -26f,
            squashFactor = 1.18f,
            particles = (world.particles + flapParticles).takeLast(70)
        )
    }

    fun step(
        world: GameWorldSnapshot,
        gameState: GameState,
        skin: BirdSkin,
        highScore: Int,
        rawDtSeconds: Float
    ): PhysicsStepResult {
        if (gameState == GameState.PAUSED) {
            return PhysicsStepResult(world = world)
        }

        val dt = rawDtSeconds.coerceIn(0.001f, 0.04f)
        totalElapsed += dt

        val updatedClouds = advanceClouds(world.clouds, world.worldWidth, dt)
        val nextBlinkTimer = world.blinkTimer + dt
        val blinking = (nextBlinkTimer % 3.6f) > 3.44f
        val decayedShake = (world.screenShake - dt * 36f).coerceAtLeast(0f)
        val decayedFlash = (world.flashAlpha - dt * 2.8f).coerceAtLeast(0f)
        val recoveredSquash = world.squashFactor + (1f - world.squashFactor) * (dt * 12f).coerceAtMost(1f)
        val updatedParticles = advanceParticles(world.particles, dt)
        val updatedTexts = advanceFloatingTexts(world.floatingTexts, dt)

        return when (gameState) {
            GameState.START, GameState.GET_READY -> {
                val bobY = groundY * 0.45f + sin(totalElapsed * 4.2f) * 14f
                val idleSpeed = WorldConfig.BASE_PIPE_SPEED * 0.45f
                val nextWorld = world.copy(
                    birdY = bobY,
                    birdRotation = sin(totalElapsed * 4.2f) * 5f,
                    wingPhase = world.wingPhase + dt * 11f,
                    squashFactor = recoveredSquash,
                    blinkTimer = nextBlinkTimer,
                    isBlinking = blinking,
                    groundOffset = (world.groundOffset + idleSpeed * dt) % 48f,
                    cityOffset = (world.cityOffset + idleSpeed * 0.16f * dt) % 320f,
                    bushOffset = (world.bushOffset + idleSpeed * 0.38f * dt) % 180f,
                    clouds = updatedClouds,
                    particles = updatedParticles,
                    floatingTexts = updatedTexts,
                    screenShake = decayedShake,
                    flashAlpha = decayedFlash
                )
                PhysicsStepResult(world = nextWorld)
            }

            GameState.GAME_OVER -> {
                var ny = world.birdY
                var nv = world.birdVelocity
                var nRot = world.birdRotation
                val floorY = groundY - birdRadius
                if (ny < floorY) {
                    nv = (nv + gravity * dt).coerceAtMost(maxFallVelocity)
                    ny = (ny + nv * dt).coerceAtMost(floorY)
                    nRot = (nRot + 340f * dt).coerceAtMost(90f)
                }
                val nextWorld = world.copy(
                    birdY = ny,
                    birdVelocity = nv,
                    birdRotation = nRot,
                    squashFactor = recoveredSquash,
                    blinkTimer = nextBlinkTimer,
                    isBlinking = false,
                    clouds = updatedClouds,
                    particles = updatedParticles,
                    floatingTexts = updatedTexts,
                    screenShake = decayedShake,
                    flashAlpha = decayedFlash
                )
                PhysicsStepResult(world = nextWorld)
            }

            GameState.PLAYING -> {
                stepPlaying(
                    dt = dt,
                    w = world,
                    skin = skin,
                    highScore = highScore,
                    updatedClouds = updatedClouds,
                    updatedParticles = updatedParticles,
                    updatedTexts = updatedTexts,
                    nextBlinkTimer = nextBlinkTimer,
                    blinking = blinking,
                    decayedShake = decayedShake,
                    decayedFlash = decayedFlash,
                    recoveredSquash = recoveredSquash
                )
            }

            GameState.PAUSED -> PhysicsStepResult(world = world)
        }
    }

    private fun stepPlaying(
        dt: Float,
        w: GameWorldSnapshot,
        skin: BirdSkin,
        highScore: Int,
        updatedClouds: List<CloudEntity>,
        updatedParticles: List<ParticleEntity>,
        updatedTexts: List<FloatingTextEntity>,
        nextBlinkTimer: Float,
        blinking: Boolean,
        decayedShake: Float,
        decayedFlash: Float,
        recoveredSquash: Float
    ): PhysicsStepResult {
        val events = mutableSetOf<PhysicsEvent>()
        val slowMoLeft = (w.slowMoRemaining - dt).coerceAtLeast(0f)
        val invulnLeft = (w.invulnTimer - dt).coerceAtLeast(0f)
        val speedMultiplier = if (slowMoLeft > 0f) 0.62f else 1f
        val pipeSpeed = (WorldConfig.BASE_PIPE_SPEED + w.runScore * 2.2f)
            .coerceAtMost(WorldConfig.MAX_PIPE_SPEED) * speedMultiplier

        // Gravity & velocity integration
        var newVelocity = (w.birdVelocity + gravity * dt).coerceAtMost(maxFallVelocity)
        var newBirdY = w.birdY + newVelocity * dt

        // Gentle ceiling clamp
        if (newBirdY < birdRadius) {
            newBirdY = birdRadius
            if (newVelocity < 0f) newVelocity = 0f
        }

        val targetRotation = if (newVelocity < 0f) {
            -26f
        } else {
            ((newVelocity / maxFallVelocity) * 115f - 15f).coerceIn(-22f, 90f)
        }
        val newRotation = w.birdRotation + (targetRotation - w.birdRotation) * (dt * 10f).coerceAtMost(1f)
        val wingRate = if (newVelocity < 80f) 20f else 10f

        var runScore = w.runScore
        var runCoins = w.runCoins
        var hasShield = w.hasShield
        var newSlowMo = slowMoLeft
        var newInvuln = invulnLeft
        var shake = decayedShake
        var flash = decayedFlash
        val extraParticles = mutableListOf<ParticleEntity>()
        val extraTexts = mutableListOf<FloatingTextEntity>()

        // Advance & spawn pipes
        distanceSinceLastPipe += pipeSpeed * dt
        val movedPipes = mutableListOf<PipeEntity>()
        for (pipe in w.pipes) {
            val nx = pipe.x - pipeSpeed * dt
            if (nx + pipe.width < -20f) continue

            val newPhase = pipe.oscillatePhase + pipe.oscillateSpeed * dt
            val nextGapY = if (pipe.isMoving) {
                (pipe.baseGapCenterY + sin(newPhase) * pipe.oscillateRange)
                    .coerceIn(180f, groundY - 180f)
            } else {
                pipe.gapCenterY
            }

            var isScored = pipe.scored
            if (!isScored && nx + pipe.width / 2f < w.birdX) {
                isScored = true
                runScore += 1
                events.add(PhysicsEvent.SCORED)
                extraTexts.add(
                    FloatingTextEntity(
                        id = entityIdCounter++,
                        text = "+1",
                        x = w.birdX + 18f,
                        y = newBirdY - 36f,
                        color = Color.White
                    )
                )
            }

            movedPipes.add(
                pipe.copy(
                    x = nx,
                    gapCenterY = nextGapY,
                    oscillatePhase = newPhase,
                    scored = isScored
                )
            )
        }

        val spawnedCoins = mutableListOf<CoinEntity>()
        val spawnedPowerUps = mutableListOf<PowerUpEntity>()

        if (distanceSinceLastPipe >= WorldConfig.PIPE_SPAWN_SPACING) {
            distanceSinceLastPipe = 0f
            val gapHeight = (WorldConfig.BASE_GAP_HEIGHT - runScore * 1.15f)
                .coerceAtLeast(WorldConfig.MIN_GAP_HEIGHT)
            val minCenter = gapHeight / 2f + 85f
            val maxCenter = groundY - gapHeight / 2f - 85f
            val centerY = minCenter + Random.nextFloat() * (maxCenter - minCenter)
            val spawnX = w.worldWidth + 30f
            val shouldMove = runScore >= 12 && Random.nextFloat() < 0.38f

            movedPipes.add(
                PipeEntity(
                    id = entityIdCounter++,
                    x = spawnX,
                    baseGapCenterY = centerY,
                    gapCenterY = centerY,
                    gapHeight = gapHeight,
                    isMoving = shouldMove,
                    oscillatePhase = Random.nextFloat() * 6.28f
                )
            )

            if (Random.nextFloat() < 0.68f) {
                spawnedCoins.add(
                    CoinEntity(
                        id = entityIdCounter++,
                        x = spawnX + WorldConfig.PIPE_WIDTH / 2f,
                        y = centerY + (Random.nextFloat() - 0.5f) * (gapHeight * 0.32f),
                        spinPhase = Random.nextFloat() * 6.28f
                    )
                )
            } else if (!hasShield && newSlowMo <= 0f && Random.nextFloat() < 0.35f) {
                val type = if (Random.nextBoolean()) PowerUpType.SHIELD else PowerUpType.SLOW_MO
                spawnedPowerUps.add(
                    PowerUpEntity(
                        id = entityIdCounter++,
                        x = spawnX + WorldConfig.PIPE_WIDTH / 2f + WorldConfig.PIPE_SPAWN_SPACING * 0.45f,
                        y = (centerY + (Random.nextFloat() - 0.5f) * 140f)
                            .coerceIn(160f, groundY - 160f),
                        type = type
                    )
                )
            }
        }

        // Coin pickup collision
        val hitboxR = birdRadius - hitboxForgiveness
        val movedCoins = (w.coins + spawnedCoins).mapNotNull { coin ->
            val nx = coin.x - pipeSpeed * dt
            if (nx < -40f || coin.collected) return@mapNotNull null
            if (circleIntersectsCircle(w.birdX, newBirdY, hitboxR, nx, coin.y, coin.radius + 4f)) {
                runCoins += 1
                events.add(PhysicsEvent.COIN_PICKUP)
                extraParticles.addAll(burstParticles(nx, coin.y, 8, 60f..150f, 4f, ArcadeGold, 0.5f))
                extraTexts.add(
                    FloatingTextEntity(
                        id = entityIdCounter++,
                        text = "+1 COIN",
                        x = nx,
                        y = coin.y - 24f,
                        color = ArcadeGold
                    )
                )
                null
            } else {
                coin.copy(x = nx, spinPhase = coin.spinPhase + dt * 5.5f)
            }
        }

        // Power-up pickup collision
        val movedPowerUps = (w.powerUps + spawnedPowerUps).mapNotNull { pu ->
            val nx = pu.x - pipeSpeed * dt
            if (nx < -40f || pu.collected) return@mapNotNull null
            val nBob = pu.bobPhase + dt * 4f
            val ny = pu.y + sin(nBob) * 10f * dt
            if (circleIntersectsCircle(w.birdX, newBirdY, hitboxR, nx, ny, pu.radius + 6f)) {
                events.add(PhysicsEvent.POWER_UP_PICKUP)
                val puColor = if (pu.type == PowerUpType.SHIELD) ShieldCyan else SlowMoViolet
                val puLabel = if (pu.type == PowerUpType.SHIELD) "SHIELD!" else "SLOW-MO!"
                if (pu.type == PowerUpType.SHIELD) hasShield = true else newSlowMo = 4.5f
                extraParticles.addAll(burstParticles(nx, ny, 12, 80f..190f, 4.5f, puColor, 0.55f))
                extraTexts.add(
                    FloatingTextEntity(
                        id = entityIdCounter++,
                        text = puLabel,
                        x = nx,
                        y = ny - 26f,
                        color = puColor
                    )
                )
                null
            } else {
                pu.copy(x = nx, y = ny, bobPhase = nBob)
            }
        }

        // Ground collision
        var crashed = newBirdY + hitboxR >= groundY
        if (crashed) {
            newBirdY = groundY - hitboxR
        }

        // Pipe collision (circle vs AABB)
        if (!crashed && newInvuln <= 0f) {
            for (pipe in movedPipes) {
                val hitTop = circleIntersectsRect(
                    cx = w.birdX,
                    cy = newBirdY,
                    r = hitboxR,
                    left = pipe.x,
                    top = 0f,
                    right = pipe.x + pipe.width,
                    bottom = pipe.topHeight
                )
                val hitBottom = circleIntersectsRect(
                    cx = w.birdX,
                    cy = newBirdY,
                    r = hitboxR,
                    left = pipe.x,
                    top = pipe.bottomTopY,
                    right = pipe.x + pipe.width,
                    bottom = groundY
                )
                if (hitTop || hitBottom) {
                    if (hasShield) {
                        hasShield = false
                        newInvuln = 1.15f
                        shake = 12f
                        newVelocity = flapVelocity * 0.65f
                        events.add(PhysicsEvent.SHIELD_SAVED)
                        extraParticles.addAll(
                            burstParticles(w.birdX, newBirdY, 16, 110f..270f, 5f, ShieldCyan, 0.6f)
                        )
                        extraTexts.add(
                            FloatingTextEntity(
                                id = entityIdCounter++,
                                text = "SHIELD SAVED!",
                                x = w.birdX + 20f,
                                y = newBirdY - 36f,
                                color = ShieldCyan
                            )
                        )
                    } else {
                        crashed = true
                    }
                    break
                }
            }
        }

        // Smooth sky phase transition
        val targetSky = (runScore / 10f) % 3f
        val skyDelta = targetSky - w.skyProgress
        val newSkyProgress = if (abs(skyDelta) > 1.5f) {
            targetSky
        } else {
            w.skyProgress + skyDelta * (dt * 1.4f).coerceAtMost(1f)
        }
        val isNewBest = runScore > highScore

        return if (crashed) {
            events.add(PhysicsEvent.CRASHED)
            if (isNewBest && runScore > 0) events.add(PhysicsEvent.NEW_BEST)
            val crashParticles = List(18) {
                val angle = Random.nextFloat() * 2f * PI.toFloat()
                val spd = 90f + Random.nextFloat() * 190f
                ParticleEntity(
                    x = w.birdX,
                    y = newBirdY,
                    vx = cos(angle) * spd,
                    vy = sin(angle) * spd,
                    radius = 4f + Random.nextFloat() * 4f,
                    color = if (it % 2 == 0) skin.bodyLight else Color.White,
                    life = 0.7f,
                    maxLife = 0.7f
                )
            }
            val finalWorld = w.copy(
                birdY = newBirdY,
                birdVelocity = 0f,
                birdRotation = newRotation,
                wingPhase = w.wingPhase + dt * wingRate,
                squashFactor = 0.82f,
                blinkTimer = nextBlinkTimer,
                isBlinking = false,
                skyProgress = newSkyProgress,
                hasShield = false,
                slowMoRemaining = 0f,
                invulnTimer = 0f,
                screenShake = 18f,
                flashAlpha = 0.75f,
                runScore = runScore,
                runCoins = runCoins,
                isNewBest = isNewBest,
                pipes = movedPipes,
                coins = movedCoins,
                powerUps = movedPowerUps,
                particles = (updatedParticles + extraParticles + crashParticles).takeLast(90),
                floatingTexts = (updatedTexts + extraTexts).takeLast(12),
                clouds = updatedClouds
            )
            PhysicsStepResult(world = finalWorld, events = events, crashed = true)
        } else {
            val nextWorld = w.copy(
                birdY = newBirdY,
                birdVelocity = newVelocity,
                birdRotation = newRotation,
                wingPhase = w.wingPhase + dt * wingRate,
                squashFactor = recoveredSquash,
                blinkTimer = nextBlinkTimer,
                isBlinking = blinking,
                groundOffset = (w.groundOffset + pipeSpeed * dt) % 48f,
                cityOffset = (w.cityOffset + pipeSpeed * 0.16f * dt) % 320f,
                bushOffset = (w.bushOffset + pipeSpeed * 0.38f * dt) % 180f,
                skyProgress = newSkyProgress,
                hasShield = hasShield,
                slowMoRemaining = newSlowMo,
                invulnTimer = newInvuln,
                screenShake = shake,
                flashAlpha = flash,
                runScore = runScore,
                runCoins = runCoins,
                isNewBest = isNewBest,
                pipes = movedPipes,
                coins = movedCoins,
                powerUps = movedPowerUps,
                particles = (updatedParticles + extraParticles).takeLast(80),
                floatingTexts = (updatedTexts + extraTexts).takeLast(12),
                clouds = updatedClouds
            )
            PhysicsStepResult(world = nextWorld, events = events, crashed = false)
        }
    }

    private fun advanceClouds(clouds: List<CloudEntity>, worldWidth: Float, dt: Float): List<CloudEntity> {
        return clouds.map { cloud ->
            val nx = cloud.x - cloud.speed * dt
            if (nx < -140f) cloud.copy(x = worldWidth + 140f) else cloud.copy(x = nx)
        }
    }

    private fun advanceParticles(list: List<ParticleEntity>, dt: Float): List<ParticleEntity> {
        return list.mapNotNull { p ->
            val nl = p.life - dt
            if (nl <= 0f) null
            else p.copy(
                x = p.x + p.vx * dt,
                y = p.y + p.vy * dt,
                vy = p.vy + 240f * dt,
                life = nl,
                alpha = (nl / p.maxLife).coerceIn(0f, 1f)
            )
        }
    }

    private fun advanceFloatingTexts(list: List<FloatingTextEntity>, dt: Float): List<FloatingTextEntity> {
        return list.mapNotNull { t ->
            val nl = t.life - dt
            if (nl <= 0f) null
            else t.copy(
                y = t.y - 46f * dt,
                life = nl
            )
        }
    }

    private fun burstParticles(
        x: Float,
        y: Float,
        count: Int,
        speedRange: ClosedFloatingPointRange<Float>,
        radius: Float,
        color: Color,
        life: Float
    ): List<ParticleEntity> {
        val span = speedRange.endInclusive - speedRange.start
        return List(count) {
            val angle = Random.nextFloat() * 2f * PI.toFloat()
            val spd = speedRange.start + Random.nextFloat() * span
            ParticleEntity(
                x = x,
                y = y,
                vx = cos(angle) * spd,
                vy = sin(angle) * spd,
                radius = radius,
                color = color,
                life = life,
                maxLife = life
            )
        }
    }

    companion object {
        fun circleIntersectsRect(
            cx: Float,
            cy: Float,
            r: Float,
            left: Float,
            top: Float,
            right: Float,
            bottom: Float
        ): Boolean {
            val closestX = cx.coerceIn(left, right)
            val closestY = cy.coerceIn(top, bottom)
            val dx = cx - closestX
            val dy = cy - closestY
            return (dx * dx + dy * dy) < (r * r)
        }

        fun circleIntersectsCircle(
            cx1: Float,
            cy1: Float,
            r1: Float,
            cx2: Float,
            cy2: Float,
            r2: Float
        ): Boolean {
            val dx = cx1 - cx2
            val dy = cy1 - cy2
            val sumR = r1 + r2
            return (dx * dx + dy * dy) <= (sumR * sumR)
        }
    }
}
