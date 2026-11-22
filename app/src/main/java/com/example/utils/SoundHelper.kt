package com.example.utils

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.SoundPool
import com.example.model.VoicePacks
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

object SoundHelper {
    private const val SAMPLE_RATE = 44100
    private val audioExecutor = Executors.newFixedThreadPool(4)

    @Volatile
    private var appContext: Context? = null

    @Volatile
    private var isEnabled: Boolean = true

    @Volatile
    private var isInitialized: Boolean = false

    @Volatile
    private var activeVoicePackId: String = VoicePacks.DEFAULT_VOICE_PACK_ID

    private var crashSoundIds = IntArray(0)
    private var crashLoaded = BooleanArray(0)
    private var lastCrashIndex: Int = -1
    private var activeCrashStreamId: Int = 0
    private var crashSoundPool: SoundPool? = null
    private val crashLock = Any()

    private var jumpSoundPool: SoundPool? = null
    private var jumpSoundIds = IntArray(0)
    private var jumpLoaded = BooleanArray(0)
    private var jumpCycleIndex: Int = 0
    private var activeJumpStreamId: Int = 0
    private val jumpLock = Any()

    fun init(context: Context) {
        val ctx = context.applicationContext
        appContext = ctx
        if (isInitialized) return
        synchronized(this) {
            if (isInitialized) return
            isInitialized = true

            val mediaAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()

            // Dedicated 1-stream SoundPool for jump voice clips:
            // maxStreams=1 guarantees instantaneous cutover with zero audio merging.
            synchronized(jumpLock) {
                val jPool = SoundPool.Builder()
                    .setMaxStreams(1)
                    .setAudioAttributes(mediaAttributes)
                    .build()
                jPool.setOnLoadCompleteListener { _, sampleId, status ->
                    if (status == 0) {
                        synchronized(jumpLock) {
                            for (i in jumpSoundIds.indices) {
                                if (jumpSoundIds[i] == sampleId) {
                                    jumpLoaded[i] = true
                                    break
                                }
                            }
                        }
                    }
                }
                jumpSoundPool = jPool
            }

            // Dedicated 1-stream SoundPool for crash clips:
            // pre-decoded WAVs play immediately with zero MediaPlayer.prepare() UI lag.
            synchronized(crashLock) {
                val cPool = SoundPool.Builder()
                    .setMaxStreams(1)
                    .setAudioAttributes(mediaAttributes)
                    .build()
                cPool.setOnLoadCompleteListener { _, sampleId, status ->
                    if (status == 0) {
                        synchronized(crashLock) {
                            for (i in crashSoundIds.indices) {
                                if (crashSoundIds[i] == sampleId) {
                                    crashLoaded[i] = true
                                    break
                                }
                            }
                        }
                    }
                }
                crashSoundPool = cPool
            }

            loadVoicePackIntoPools(ctx, activeVoicePackId)

            // Pre-warm synthesized SFX buffers off the main thread
            audioExecutor.execute {
                flapBuffer.size
                scoreBuffer.size
                coinBuffer.size
                powerUpBuffer.size
                shieldBreakBuffer.size
                crashBuffer.size
                medalBuffer.size
            }
        }
    }

    fun setActiveVoicePack(packId: String) {
        val normalizedId = VoicePacks.byId(packId).id
        if (normalizedId == activeVoicePackId) return
        activeVoicePackId = normalizedId
        val ctx = appContext ?: return
        if (!isInitialized) return
        loadVoicePackIntoPools(ctx, normalizedId)
    }

    private fun loadVoicePackIntoPools(ctx: Context, packId: String) {
        val pack = VoicePacks.byId(packId)

        synchronized(jumpLock) {
            stopJumpLocked()
            val jPool = jumpSoundPool
            if (jPool != null) {
                for (oldId in jumpSoundIds) {
                    if (oldId != 0) runCatching { jPool.unload(oldId) }
                }
                jumpCycleIndex = 0
                val ids = IntArray(pack.jumpResIds.size)
                val loaded = BooleanArray(pack.jumpResIds.size)
                for (i in pack.jumpResIds.indices) {
                    ids[i] = jPool.load(ctx, pack.jumpResIds[i], 1)
                }
                jumpSoundIds = ids
                jumpLoaded = loaded
            }
        }

        synchronized(crashLock) {
            stopCrashLocked()
            val cPool = crashSoundPool
            if (cPool != null) {
                for (oldId in crashSoundIds) {
                    if (oldId != 0) runCatching { cPool.unload(oldId) }
                }
                lastCrashIndex = -1
                val ids = IntArray(pack.crashResIds.size)
                val loaded = BooleanArray(pack.crashResIds.size)
                for (i in pack.crashResIds.indices) {
                    ids[i] = cPool.load(ctx, pack.crashResIds[i], 1)
                }
                crashSoundIds = ids
                crashLoaded = loaded
            }
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        isEnabled = enabled
        if (!enabled) {
            stopCrash()
            stopJump()
        }
    }

    fun isSoundEnabled(): Boolean = isEnabled

    // Pre-synthesized PCM sound buffers for zero-latency playback
    private val flapBuffer: ByteArray by lazy {
        synthesize(durationMs = 95) { t, progress ->
            val freq = 340.0 + 480.0 * progress * progress
            val env = sin(PI * progress) * exp(-2.2 * progress)
            val noise = (Random.nextDouble() * 2.0 - 1.0) * 0.14 * (1.0 - progress)
            (sin(2.0 * PI * freq * t) * 0.72 + noise) * env
        }
    }

    private val scoreBuffer: ByteArray by lazy {
        synthesize(durationMs = 175) { t, progress ->
            val freq = if (progress < 0.42) 987.77 else 1318.51 // B5 -> E6 classic chime
            val localP = if (progress < 0.42) progress / 0.42 else (progress - 0.42) / 0.58
            val env = exp(-4.0 * localP) * (1.0 - exp(-40.0 * localP))
            (sin(2.0 * PI * freq * t) * 0.7 + sin(4.0 * PI * freq * t) * 0.15) * env
        }
    }

    private val coinBuffer: ByteArray by lazy {
        synthesize(durationMs = 190) { t, progress ->
            val freq = if (progress < 0.35) 1174.66 else 1760.0 // D6 -> A6
            val env = exp(-5.0 * progress)
            (sin(2.0 * PI * freq * t) * 0.65 + sin(3.0 * PI * freq * t) * 0.2) * env
        }
    }

    private val powerUpBuffer: ByteArray by lazy {
        synthesize(durationMs = 260) { t, progress ->
            val freq = 523.25 + 784.0 * progress
            val env = sin(PI * progress)
            (sin(2.0 * PI * freq * t) * 0.6 + sin(2.0 * PI * (freq * 1.5) * t) * 0.25) * env
        }
    }

    private val shieldBreakBuffer: ByteArray by lazy {
        synthesize(durationMs = 220) { t, progress ->
            val freq = 880.0 - 620.0 * progress
            val noise = (Random.nextDouble() * 2.0 - 1.0) * 0.45 * exp(-6.0 * progress)
            val tone = sin(2.0 * PI * freq * t) * 0.55 * exp(-4.5 * progress)
            tone + noise
        }
    }

    private val crashBuffer: ByteArray by lazy {
        synthesize(durationMs = 340) { t, progress ->
            val whistleFreq = 560.0 * exp(-2.1 * progress) + 90.0
            val thudFreq = 110.0 * (1.0 - 0.5 * progress)
            val whistle = sin(2.0 * PI * whistleFreq * t) * 0.5 * exp(-1.5 * progress)
            val thud = sin(2.0 * PI * thudFreq * t) * 0.6 * exp(-9.0 * progress)
            val crunch = (Random.nextDouble() * 2.0 - 1.0) * 0.35 * exp(-12.0 * progress)
            whistle + thud + crunch
        }
    }

    private val medalBuffer: ByteArray by lazy {
        synthesize(durationMs = 420) { t, progress ->
            val note = when {
                progress < 0.25 -> 523.25 // C5
                progress < 0.50 -> 659.25 // E5
                progress < 0.75 -> 783.99 // G5
                else -> 1046.50 // C6
            }
            val env = exp(-2.5 * (progress % 0.25) * 4.0) * (1.0 - progress * 0.3)
            (sin(2.0 * PI * note * t) * 0.65 + sin(4.0 * PI * note * t) * 0.2) * env
        }
    }

    fun resetJumpCycle() {
        synchronized(jumpLock) {
            jumpCycleIndex = 0
            stopJumpLocked()
        }
    }

    fun stopJump() {
        synchronized(jumpLock) {
            stopJumpLocked()
        }
    }

    private fun stopJumpLocked() {
        val streamId = activeJumpStreamId
        activeJumpStreamId = 0
        if (streamId != 0) {
            try {
                jumpSoundPool?.stop(streamId)
            } catch (_: Exception) {
            }
        }
    }

    fun playFlap() {
        if (!isEnabled) return
        synchronized(jumpLock) {
            val pool = jumpSoundPool
            if (pool != null && jumpSoundIds.isNotEmpty()) {
                val targetIdx = if (jumpSoundIds.size >= 2) {
                    val step = jumpCycleIndex % 5
                    jumpCycleIndex += 1
                    if (step < 2) 0 else 1 // 1st & 2nd -> 0003; 3rd, 4th & 5th -> 0004; then repeat
                } else {
                    0
                }
                val soundId = jumpSoundIds[targetIdx]
                val isLoaded = jumpLoaded[targetIdx]
                if (soundId != 0 && isLoaded) {
                    stopJumpLocked()
                    activeJumpStreamId = pool.play(soundId, 1.0f, 1.0f, 1, 0, 1.0f)
                    return
                }
            }
        }
        playBuffer(flapBuffer, volume = 0.95f)
    }

    fun playScore() = playBuffer(scoreBuffer, volume = 1.0f)
    fun playCoin() = playBuffer(coinBuffer, volume = 1.0f)
    fun playPowerUp() = playBuffer(powerUpBuffer, volume = 1.0f)
    fun playShieldBreak() = playBuffer(shieldBreakBuffer, volume = 1.0f)
    fun playMedal() = playBuffer(medalBuffer, volume = 1.0f)

    fun playCrash() {
        if (!isEnabled) return
        stopJump()
        synchronized(crashLock) {
            val pool = crashSoundPool
            if (pool != null && crashSoundIds.isNotEmpty()) {
                val index = pickNextCrashIndexLocked()
                if (index >= 0) {
                    val soundId = crashSoundIds[index]
                    if (soundId != 0 && crashLoaded[index]) {
                        stopCrashLocked()
                        activeCrashStreamId = pool.play(soundId, 1.0f, 1.0f, 1, 0, 1.0f)
                        return
                    }
                }
            }
        }
        playBuffer(crashBuffer, volume = 1.0f)
    }

    fun stopCrash() {
        synchronized(crashLock) {
            stopCrashLocked()
        }
    }

    private fun stopCrashLocked() {
        val streamId = activeCrashStreamId
        activeCrashStreamId = 0
        if (streamId != 0) {
            try {
                crashSoundPool?.stop(streamId)
            } catch (_: Exception) {
            }
        }
    }

    private fun pickNextCrashIndexLocked(): Int {
        if (crashSoundIds.isEmpty()) return -1
        if (crashSoundIds.size == 1) return 0
        val candidates = crashSoundIds.indices.filter { it != lastCrashIndex }
        val pickedIndex = candidates[Random.nextInt(candidates.size)]
        lastCrashIndex = pickedIndex
        return pickedIndex
    }

    private inline fun synthesize(
        durationMs: Int,
        sampleFn: (t: Double, progress: Double) -> Double
    ): ByteArray {
        val numSamples = (SAMPLE_RATE * durationMs) / 1000
        val buffer = ByteArray(numSamples * 2)
        for (i in 0 until numSamples) {
            val progress = i.toDouble() / numSamples
            val t = i.toDouble() / SAMPLE_RATE
            val clamped = sampleFn(t, progress).coerceIn(-1.0, 1.0)
            val pcm = (clamped * 32767.0).toInt().toShort()
            buffer[2 * i] = (pcm.toInt() and 0xFF).toByte()
            buffer[2 * i + 1] = ((pcm.toInt() shr 8) and 0xFF).toByte()
        }
        return buffer
    }

    private fun playBuffer(buffer: ByteArray, volume: Float) {
        if (!isEnabled) return
        audioExecutor.execute {
            var track: AudioTrack? = null
            try {
                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(buffer.size)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(buffer, 0, buffer.size)
                track.setVolume(volume)
                track.play()
                val durationMs = (buffer.size / 2) * 1000L / SAMPLE_RATE
                Thread.sleep(durationMs + 30L)
            } catch (_: Exception) {
            } finally {
                try {
                    track?.stop()
                    track?.release()
                } catch (_: Exception) {
                }
            }
        }
    }
}
