package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ads.UnityAdsManager
import com.example.data.GamePreferencesRepository
import com.example.model.Achievements
import com.example.model.BirdSkins
import com.example.model.CloudEntity
import com.example.model.GameState
import com.example.model.GameWorldSnapshot
import com.example.model.MedalTier
import com.example.model.PersistentStats
import com.example.model.StarEntity
import com.example.model.VoicePacks
import com.example.model.WorldConfig
import com.example.physics.PhysicsEngine
import com.example.physics.PhysicsEvent
import com.example.utils.SoundHelper
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.min
import kotlin.random.Random

enum class HapticCue {
    FLAP,
    PICKUP,
    CRASH
}

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GamePreferencesRepository(application.applicationContext)
    private val physicsEngine = PhysicsEngine()

    val stats: StateFlow<PersistentStats> = repository.statsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = PersistentStats()
    )

    private val _gameState = MutableStateFlow(GameState.START)
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()

    private val _world = MutableStateFlow(createInitialWorld())
    val world: StateFlow<GameWorldSnapshot> = _world.asStateFlow()

    private val _hapticCues = MutableSharedFlow<HapticCue>(extraBufferCapacity = 8)
    val hapticCues: SharedFlow<HapticCue> = _hapticCues.asSharedFlow()

    private val _rewardClaimedThisRun = MutableStateFlow(false)
    val rewardClaimedThisRun: StateFlow<Boolean> = _rewardClaimedThisRun.asStateFlow()

    private var shieldSavedThisRun = false

    init {
        SoundHelper.init(application.applicationContext)
        viewModelScope.launch {
            stats.collect { currentStats ->
                SoundHelper.setSoundEnabled(currentStats.isSoundEnabled)
                SoundHelper.setActiveVoicePack(currentStats.selectedVoicePackId)
            }
        }
    }

    private fun createInitialWorld(): GameWorldSnapshot {
        val clouds = List(6) { idx ->
            CloudEntity(
                x = idx * 140f + Random.nextFloat() * 60f,
                y = 75f + Random.nextFloat() * 260f,
                speed = 18f + Random.nextFloat() * 24f,
                scale = 0.75f + Random.nextFloat() * 0.65f,
                alpha = 0.65f + Random.nextFloat() * 0.25f
            )
        }
        val stars = List(36) {
            StarEntity(
                xRatio = Random.nextFloat(),
                yRatio = Random.nextFloat() * 0.52f,
                size = 1.5f + Random.nextFloat() * 2.5f,
                twinkleOffset = Random.nextFloat() * (2f * PI.toFloat())
            )
        }
        return GameWorldSnapshot(clouds = clouds, stars = stars)
    }

    fun updateViewportAspect(widthPx: Float, heightPx: Float) {
        if (widthPx <= 0f || heightPx <= 0f) return
        val worldWidth = (WorldConfig.WORLD_HEIGHT * (widthPx / heightPx)).coerceAtLeast(360f)
        val birdX = min(worldWidth * 0.28f, 210f)
        if (_world.value.worldWidth != worldWidth || _world.value.birdX != birdX) {
            _world.value = _world.value.copy(worldWidth = worldWidth, birdX = birdX)
        }
    }

    fun enterGetReady() {
        SoundHelper.stopCrash()
        SoundHelper.resetJumpCycle()
        physicsEngine.resetRun()
        shieldSavedThisRun = false
        _rewardClaimedThisRun.value = false
        _world.value = _world.value.copy(
            birdY = WorldConfig.GROUND_Y * 0.46f,
            birdVelocity = 0f,
            birdRotation = 0f,
            squashFactor = 1f,
            hasShield = false,
            slowMoRemaining = 0f,
            invulnTimer = 0f,
            screenShake = 0f,
            flashAlpha = 0f,
            runScore = 0,
            runCoins = 0,
            isNewBest = false,
            pipes = emptyList(),
            coins = emptyList(),
            powerUps = emptyList(),
            particles = emptyList(),
            floatingTexts = emptyList(),
            skyProgress = 0f
        )
        _gameState.value = GameState.GET_READY
    }

    fun onTapInput() {
        when (_gameState.value) {
            GameState.GET_READY -> {
                _gameState.value = GameState.PLAYING
                performFlap()
            }
            GameState.PLAYING -> {
                performFlap()
            }
            else -> Unit
        }
    }

    fun pauseGame() {
        if (_gameState.value == GameState.PLAYING) {
            _gameState.value = GameState.PAUSED
        }
    }

    fun resumeGame() {
        if (_gameState.value == GameState.PAUSED) {
            _gameState.value = GameState.PLAYING
        }
    }

    fun returnHome() {
        SoundHelper.stopCrash()
        SoundHelper.resetJumpCycle()
        physicsEngine.resetRun()
        _world.value = _world.value.copy(
            birdY = WorldConfig.GROUND_Y * 0.45f,
            birdVelocity = 0f,
            birdRotation = 0f,
            pipes = emptyList(),
            coins = emptyList(),
            powerUps = emptyList(),
            particles = emptyList(),
            floatingTexts = emptyList(),
            hasShield = false,
            slowMoRemaining = 0f,
            screenShake = 0f,
            flashAlpha = 0f,
            skyProgress = 0f
        )
        _gameState.value = GameState.START
    }

    private fun performFlap() {
        val skin = BirdSkins.byId(stats.value.selectedSkinId)
        _world.value = physicsEngine.applyFlap(_world.value, skin)
        SoundHelper.playFlap()
        emitHaptic(HapticCue.FLAP)
    }

    /**
     * Advances the PhysicsEngine one frame from the Compose withFrameNanos loop.
     */
    fun tick(rawDtSeconds: Float) {
        val skin = BirdSkins.byId(stats.value.selectedSkinId)
        val result = physicsEngine.step(
            world = _world.value,
            gameState = _gameState.value,
            skin = skin,
            highScore = stats.value.highScore,
            rawDtSeconds = rawDtSeconds
        )
        _world.value = result.world

        for (event in result.events) {
            when (event) {
                PhysicsEvent.SCORED -> SoundHelper.playScore()
                PhysicsEvent.COIN_PICKUP -> {
                    SoundHelper.playCoin()
                    emitHaptic(HapticCue.PICKUP)
                }
                PhysicsEvent.POWER_UP_PICKUP -> {
                    SoundHelper.playPowerUp()
                    emitHaptic(HapticCue.PICKUP)
                }
                PhysicsEvent.SHIELD_SAVED -> {
                    shieldSavedThisRun = true
                    SoundHelper.playShieldBreak()
                    emitHaptic(HapticCue.CRASH)
                }
                PhysicsEvent.CRASHED -> {
                    SoundHelper.playCrash()
                    emitHaptic(HapticCue.CRASH)
                }
                PhysicsEvent.NEW_BEST -> {
                    if (!result.crashed) {
                        SoundHelper.playMedal()
                    }
                }
            }
        }

        if (result.crashed) {
            _rewardClaimedThisRun.value = false
            _gameState.value = GameState.GAME_OVER
            UnityAdsManager.recordGameOver()
            persistRunAndAchievements(result.world.runScore, result.world.runCoins)
        }
    }

    fun grantRewardCoins(amount: Int = 25) {
        if (_rewardClaimedThisRun.value) return
        _rewardClaimedThisRun.value = true
        SoundHelper.playMedal()
        viewModelScope.launch {
            repository.addBonusCoins(amount)
        }
    }

    fun grantShopRewardCoins(amount: Int = 25) {
        SoundHelper.playMedal()
        viewModelScope.launch {
            repository.addBonusCoins(amount)
        }
    }

    private fun persistRunAndAchievements(runScore: Int, runCoins: Int) {
        val medal = MedalTier.fromScore(runScore)
        val snapshotStats = stats.value
        viewModelScope.launch {
            repository.recordRunResult(
                runScore = runScore,
                runCoins = runCoins,
                medalTierIndex = medal.tierIndex
            )
            val newTotalCoins = snapshotStats.totalCoins + runCoins
            val newTotalPipes = snapshotStats.totalPipesCleared + runScore
            val candidates = buildList {
                add("first_flight")
                if (runScore >= 10) add("bronze_wing")
                if (runScore >= 25) add("silver_ace")
                if (runScore >= 50) add("gold_legend")
                if (runScore >= 20) add("night_owl")
                if (newTotalCoins >= 25) add("coin_hunter")
                if (shieldSavedThisRun) add("shield_saver")
                if (newTotalPipes >= 100) add("sky_veteran")
            }
            for (achId in candidates) {
                if (achId !in snapshotStats.unlockedAchievementIds) {
                    val def = Achievements.all.firstOrNull { it.id == achId }
                    if (def != null) {
                        repository.unlockAchievement(def.id, def.rewardCoins)
                    }
                }
            }
        }
    }

    fun selectOrPurchaseSkin(skinId: String) {
        val currentStats = stats.value
        val unlocked = currentStats.unlockedSkinIds
        viewModelScope.launch {
            if (skinId in unlocked) {
                repository.equipSkin(skinId)
                SoundHelper.playCoin()
            } else if (BirdSkins.canPurchase(skinId, unlocked, currentStats.totalCoins)) {
                val purchased = repository.unlockAndEquipSkin(skinId)
                if (purchased) {
                    SoundHelper.playMedal()
                }
            }
        }
    }

    fun selectOrPurchaseVoicePack(packId: String) {
        val currentStats = stats.value
        val unlocked = currentStats.unlockedVoicePackIds
        viewModelScope.launch {
            if (packId in unlocked) {
                repository.equipVoicePack(packId)
                SoundHelper.setActiveVoicePack(packId)
                SoundHelper.playCoin()
            } else if (VoicePacks.canPurchase(packId, unlocked, currentStats.totalCoins)) {
                val purchased = repository.unlockAndEquipVoicePack(packId)
                if (purchased) {
                    SoundHelper.setActiveVoicePack(packId)
                    SoundHelper.playMedal()
                }
            }
        }
    }

    fun toggleSound() {
        val next = !stats.value.isSoundEnabled
        SoundHelper.setSoundEnabled(next)
        viewModelScope.launch {
            repository.setSoundEnabled(next)
        }
    }

    fun toggleHaptics() {
        val next = !stats.value.isHapticsEnabled
        viewModelScope.launch {
            repository.setHapticsEnabled(next)
        }
    }

    private fun emitHaptic(cue: HapticCue) {
        if (stats.value.isHapticsEnabled) {
            _hapticCues.tryEmit(cue)
        }
    }

    override fun onCleared() {
        SoundHelper.stopCrash()
        super.onCleared()
    }
}
