package com.example.model

import androidx.annotation.DrawableRes
import androidx.annotation.RawRes
import androidx.compose.ui.graphics.Color
import com.example.R

object WorldConfig {
    const val WORLD_HEIGHT = 1000f
    const val GROUND_HEIGHT = 140f
    const val GROUND_Y = WORLD_HEIGHT - GROUND_HEIGHT
    const val BIRD_RADIUS = 25f
    const val HITBOX_FORGIVENESS = 3.5f
    const val GRAVITY = 2100f
    const val FLAP_VELOCITY = -680f
    const val MAX_FALL_VELOCITY = 980f
    const val BASE_PIPE_SPEED = 235f
    const val MAX_PIPE_SPEED = 335f
    const val PIPE_WIDTH = 92f
    const val PIPE_LIP_EXTRA = 10f
    const val PIPE_LIP_HEIGHT = 32f
    const val BASE_GAP_HEIGHT = 240f
    const val MIN_GAP_HEIGHT = 182f
    const val PIPE_SPAWN_SPACING = 325f
}

enum class GameState {
    START,
    GET_READY,
    PLAYING,
    PAUSED,
    GAME_OVER
}

enum class PowerUpType {
    SHIELD,
    SLOW_MO
}

enum class MedalTier(val minScore: Int, val label: String, val tierIndex: Int) {
    NONE(0, "None", 0),
    BRONZE(10, "Bronze", 1),
    SILVER(25, "Silver", 2),
    GOLD(50, "Gold", 3),
    PLATINUM(100, "Platinum", 4);

    companion object {
        fun fromScore(score: Int): MedalTier = when {
            score >= PLATINUM.minScore -> PLATINUM
            score >= GOLD.minScore -> GOLD
            score >= SILVER.minScore -> SILVER
            score >= BRONZE.minScore -> BRONZE
            else -> NONE
        }
    }
}

enum class BirdAccessory {
    CLASSIC_TUFT,
    CARDINAL_CREST,
    CYBER_VISOR,
    ROYAL_CROWN,
    NINJA_HEADBAND
}

data class BirdSkin(
    val id: String,
    val number: Int,
    val name: String,
    val lockedName: String,
    val tagline: String,
    val cost: Int,
    @DrawableRes val drawableRes: Int,
    val bodyLight: Color,
    val bodyDark: Color,
    val bellyColor: Color,
    val wingColor: Color,
    val beakColor: Color,
    val trailColor: Color,
    val accessory: BirdAccessory
)

object BirdSkins {
    const val DEFAULT_SKIN_ID = "sunny"

    val all = listOf(
        BirdSkin(
            id = DEFAULT_SKIN_ID,
            number = 0,
            name = "Original",
            lockedName = "Original",
            tagline = "Your classic starter flyer",
            cost = 0,
            drawableRes = R.drawable.img_player_face,
            bodyLight = Color(0xFFFFEE58),
            bodyDark = Color(0xFFF57F17),
            bellyColor = Color(0xFFFFF9C4),
            wingColor = Color(0xFFFDD835),
            beakColor = Color(0xFFFF5722),
            trailColor = Color(0xFFFFEB3B),
            accessory = BirdAccessory.CLASSIC_TUFT
        ),
        BirdSkin(
            id = "photo_1",
            number = 1,
            name = "Character #1",
            lockedName = "Mystery #1",
            tagline = "Unlocked playable flyer #1",
            cost = 25,
            drawableRes = R.drawable.img_skin_1,
            bodyLight = Color(0xFFFF5252),
            bodyDark = Color(0xFFB71C1C),
            bellyColor = Color(0xFFFFCDD2),
            wingColor = Color(0xFFE53935),
            beakColor = Color(0xFFFFB300),
            trailColor = Color(0xFFFF8A80),
            accessory = BirdAccessory.CARDINAL_CREST
        ),
        BirdSkin(
            id = "photo_2",
            number = 2,
            name = "Character #2",
            lockedName = "Mystery #2",
            tagline = "Unlocked playable flyer #2",
            cost = 50,
            drawableRes = R.drawable.img_skin_2,
            bodyLight = Color(0xFF00E5FF),
            bodyDark = Color(0xFF006064),
            bellyColor = Color(0xFFE0F7FA),
            wingColor = Color(0xFF00B8D4),
            beakColor = Color(0xFFFFD600),
            trailColor = Color(0xFF18FFFF),
            accessory = BirdAccessory.CYBER_VISOR
        ),
        BirdSkin(
            id = "photo_3",
            number = 3,
            name = "Character #3",
            lockedName = "Mystery #3",
            tagline = "Unlocked playable flyer #3",
            cost = 75,
            drawableRes = R.drawable.img_skin_3,
            bodyLight = Color(0xFFFFAB40),
            bodyDark = Color(0xFFD81B60),
            bellyColor = Color(0xFFFFE0B2),
            wingColor = Color(0xFFFF6D00),
            beakColor = Color(0xFFFFD740),
            trailColor = Color(0xFFFFAB00),
            accessory = BirdAccessory.ROYAL_CROWN
        ),
        BirdSkin(
            id = "photo_4",
            number = 4,
            name = "Character #4",
            lockedName = "Mystery #4",
            tagline = "Unlocked playable flyer #4",
            cost = 100,
            drawableRes = R.drawable.img_skin_4,
            bodyLight = Color(0xFFAB47BC),
            bodyDark = Color(0xFF4A148C),
            bellyColor = Color(0xFFE1BEE7),
            wingColor = Color(0xFF8E24AA),
            beakColor = Color(0xFFFFCA28),
            trailColor = Color(0xFFEA80FC),
            accessory = BirdAccessory.NINJA_HEADBAND
        ),
        BirdSkin(
            id = "photo_5",
            number = 5,
            name = "Character #5",
            lockedName = "Mystery #5",
            tagline = "Unlocked playable flyer #5",
            cost = 150,
            drawableRes = R.drawable.img_skin_5,
            bodyLight = Color(0xFF42A5F5),
            bodyDark = Color(0xFF0D47A1),
            bellyColor = Color(0xFFBBDEFB),
            wingColor = Color(0xFF1E88E5),
            beakColor = Color(0xFFFFCA28),
            trailColor = Color(0xFF80D8FF),
            accessory = BirdAccessory.CYBER_VISOR
        ),
        BirdSkin(
            id = "photo_6",
            number = 6,
            name = "Character #6",
            lockedName = "Mystery #6",
            tagline = "Unlocked playable flyer #6",
            cost = 200,
            drawableRes = R.drawable.img_skin_6,
            bodyLight = Color(0xFFFFCA28),
            bodyDark = Color(0xFFE65100),
            bellyColor = Color(0xFFFFF8E1),
            wingColor = Color(0xFFFFB300),
            beakColor = Color(0xFFFF7043),
            trailColor = Color(0xFFFFD740),
            accessory = BirdAccessory.ROYAL_CROWN
        ),
        BirdSkin(
            id = "photo_7",
            number = 7,
            name = "Character #7",
            lockedName = "Mystery #7",
            tagline = "Unlocked playable flyer #7",
            cost = 250,
            drawableRes = R.drawable.img_skin_7,
            bodyLight = Color(0xFF66BB6A),
            bodyDark = Color(0xFF1B5E20),
            bellyColor = Color(0xFFC8E6C9),
            wingColor = Color(0xFF43A047),
            beakColor = Color(0xFFFFCA28),
            trailColor = Color(0xFF69F0AE),
            accessory = BirdAccessory.CLASSIC_TUFT
        )
    )

    fun byId(id: String): BirdSkin = all.firstOrNull { it.id == id } ?: all.first()

    fun previousSkin(skinId: String): BirdSkin? {
        val index = all.indexOfFirst { it.id == skinId }
        return if (index > 0) all[index - 1] else null
    }

    fun isPrerequisiteMet(skinId: String, unlockedSkinIds: Set<String>): Boolean {
        val prev = previousSkin(skinId) ?: return true
        return prev.id in unlockedSkinIds
    }

    fun canPurchase(skinId: String, unlockedSkinIds: Set<String>, totalCoins: Int): Boolean {
        val skin = all.firstOrNull { it.id == skinId } ?: return false
        if (skin.id in unlockedSkinIds) return false
        return isPrerequisiteMet(skin.id, unlockedSkinIds) && totalCoins >= skin.cost
    }
}

data class VoicePack(
    val id: String,
    val number: Int,
    val name: String,
    val lockedName: String,
    val cost: Int,
    @RawRes val jumpResIds: List<Int>,
    @RawRes val crashResIds: List<Int>
)

object VoicePacks {
    const val DEFAULT_VOICE_PACK_ID = "vp_default"

    val all = listOf(
        VoicePack(
            id = DEFAULT_VOICE_PACK_ID,
            number = 0,
            name = "Original Voice",
            lockedName = "Original Voice",
            cost = 0,
            jumpResIds = listOf(R.raw.jump_sound_0003, R.raw.jump_sound_0004),
            crashResIds = listOf(
                R.raw.crash_sound_1,
                R.raw.crash_sound_2,
                R.raw.crash_sound_3,
                R.raw.crash_sound_4
            )
        ),
        VoicePack(
            id = "vp_1",
            number = 1,
            name = "Voice Pack #1",
            lockedName = "Mystery Voice #1",
            cost = 25,
            jumpResIds = listOf(R.raw.vp_1_jump),
            crashResIds = listOf(R.raw.vp_1_crash_1, R.raw.vp_1_crash_2)
        ),
        VoicePack(
            id = "vp_2",
            number = 2,
            name = "Voice Pack #2",
            lockedName = "Mystery Voice #2",
            cost = 50,
            jumpResIds = listOf(R.raw.vp_2_jump),
            crashResIds = listOf(R.raw.vp_2_crash_1, R.raw.vp_2_crash_2)
        ),
        VoicePack(
            id = "vp_3",
            number = 3,
            name = "Voice Pack #3",
            lockedName = "Mystery Voice #3",
            cost = 75,
            jumpResIds = listOf(R.raw.vp_3_jump),
            crashResIds = listOf(R.raw.vp_3_crash_1, R.raw.vp_3_crash_2)
        ),
        VoicePack(
            id = "vp_4",
            number = 4,
            name = "Voice Pack #4",
            lockedName = "Mystery Voice #4",
            cost = 100,
            jumpResIds = listOf(R.raw.vp_4_jump),
            crashResIds = listOf(R.raw.vp_4_crash_1, R.raw.vp_4_crash_2)
        ),
        VoicePack(
            id = "vp_5",
            number = 5,
            name = "Voice Pack #5",
            lockedName = "Mystery Voice #5",
            cost = 125,
            jumpResIds = listOf(R.raw.vp_5_jump),
            crashResIds = listOf(R.raw.vp_5_crash_1, R.raw.vp_5_crash_2)
        ),
        VoicePack(
            id = "vp_6",
            number = 6,
            name = "Voice Pack #6",
            lockedName = "Mystery Voice #6",
            cost = 150,
            jumpResIds = listOf(R.raw.vp_6_jump),
            crashResIds = listOf(R.raw.vp_6_crash_1, R.raw.vp_6_crash_2)
        ),
        VoicePack(
            id = "vp_7",
            number = 7,
            name = "Voice Pack #7",
            lockedName = "Mystery Voice #7",
            cost = 175,
            jumpResIds = listOf(R.raw.vp_7_jump),
            crashResIds = listOf(R.raw.vp_7_crash_1, R.raw.vp_7_crash_2)
        ),
        VoicePack(
            id = "vp_8",
            number = 8,
            name = "Voice Pack #8",
            lockedName = "Mystery Voice #8",
            cost = 200,
            jumpResIds = listOf(R.raw.vp_8_jump),
            crashResIds = listOf(R.raw.vp_8_crash_1, R.raw.vp_8_crash_2, R.raw.vp_8_crash_3)
        ),
        VoicePack(
            id = "vp_9",
            number = 9,
            name = "Voice Pack #9",
            lockedName = "Mystery Voice #9",
            cost = 225,
            jumpResIds = listOf(R.raw.vp_9_jump),
            crashResIds = listOf(R.raw.vp_9_crash_1, R.raw.vp_9_crash_2, R.raw.vp_9_crash_3)
        ),
        VoicePack(
            id = "vp_10",
            number = 10,
            name = "Voice Pack #10",
            lockedName = "Mystery Voice #10",
            cost = 250,
            jumpResIds = listOf(R.raw.vp_10_jump),
            crashResIds = listOf(R.raw.vp_10_crash_1, R.raw.vp_10_crash_2, R.raw.vp_10_crash_3)
        )
    )

    fun byId(id: String): VoicePack = all.firstOrNull { it.id == id } ?: all.first()

    fun previousPack(packId: String): VoicePack? {
        val index = all.indexOfFirst { it.id == packId }
        return if (index > 0) all[index - 1] else null
    }

    fun isPrerequisiteMet(packId: String, unlockedPackIds: Set<String>): Boolean {
        val prev = previousPack(packId) ?: return true
        return prev.id in unlockedPackIds
    }

    fun canPurchase(packId: String, unlockedPackIds: Set<String>, totalCoins: Int): Boolean {
        val pack = all.firstOrNull { it.id == packId } ?: return false
        if (pack.id in unlockedPackIds) return false
        return isPrerequisiteMet(pack.id, unlockedPackIds) && totalCoins >= pack.cost
    }
}

data class AchievementDef(
    val id: String,
    val title: String,
    val description: String,
    val rewardCoins: Int
)

object Achievements {
    val all = listOf(
        AchievementDef("first_flight", "First Wings", "Complete your first flight", 5),
        AchievementDef("bronze_wing", "Bronze Flyer", "Score 10+ in a single run", 10),
        AchievementDef("silver_ace", "Silver Ace", "Score 25+ in a single run", 20),
        AchievementDef("gold_legend", "Golden Legend", "Score 50+ in a single run", 40),
        AchievementDef("night_owl", "Night Flyer", "Reach the Night sky phase (20+)", 15),
        AchievementDef("coin_hunter", "Coin Hunter", "Collect 25+ total coins", 15),
        AchievementDef("shield_saver", "Clutch Save", "Survive a pipe hit with a Shield", 15),
        AchievementDef("sky_veteran", "Sky Veteran", "Clear 100 lifetime pipes", 25)
    )
}

data class PipeEntity(
    val id: Long,
    val x: Float,
    val baseGapCenterY: Float,
    val gapCenterY: Float,
    val gapHeight: Float,
    val width: Float = WorldConfig.PIPE_WIDTH,
    val scored: Boolean = false,
    val isMoving: Boolean = false,
    val oscillatePhase: Float = 0f,
    val oscillateSpeed: Float = 2.0f,
    val oscillateRange: Float = 45f
) {
    val topHeight: Float get() = (gapCenterY - gapHeight / 2f).coerceAtLeast(60f)
    val bottomTopY: Float get() = (gapCenterY + gapHeight / 2f).coerceAtMost(WorldConfig.GROUND_Y - 60f)
}

data class CoinEntity(
    val id: Long,
    val x: Float,
    val y: Float,
    val radius: Float = 17f,
    val spinPhase: Float = 0f,
    val collected: Boolean = false
)

data class PowerUpEntity(
    val id: Long,
    val x: Float,
    val y: Float,
    val type: PowerUpType,
    val radius: Float = 20f,
    val bobPhase: Float = 0f,
    val collected: Boolean = false
)

data class ParticleEntity(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val radius: Float,
    val color: Color,
    val alpha: Float = 1f,
    val life: Float = 0.6f,
    val maxLife: Float = 0.6f
)

data class FloatingTextEntity(
    val id: Long,
    val text: String,
    val x: Float,
    val y: Float,
    val color: Color,
    val life: Float = 0.85f,
    val maxLife: Float = 0.85f
)

data class CloudEntity(
    val x: Float,
    val y: Float,
    val speed: Float,
    val scale: Float,
    val alpha: Float
)

data class StarEntity(
    val xRatio: Float,
    val yRatio: Float,
    val size: Float,
    val twinkleOffset: Float
)

data class PersistentStats(
    val highScore: Int = 0,
    val totalCoins: Int = 0,
    val totalFlights: Int = 0,
    val totalPipesCleared: Int = 0,
    val bestMedalTier: Int = 0,
    val selectedSkinId: String = "sunny",
    val unlockedSkinIds: Set<String> = setOf("sunny"),
    val selectedVoicePackId: String = VoicePacks.DEFAULT_VOICE_PACK_ID,
    val unlockedVoicePackIds: Set<String> = setOf(VoicePacks.DEFAULT_VOICE_PACK_ID),
    val unlockedAchievementIds: Set<String> = emptySet(),
    val isSoundEnabled: Boolean = true,
    val isHapticsEnabled: Boolean = true
)

data class GameWorldSnapshot(
    val worldWidth: Float = 560f,
    val birdX: Float = 155f,
    val birdY: Float = 440f,
    val birdVelocity: Float = 0f,
    val birdRotation: Float = 0f,
    val wingPhase: Float = 0f,
    val squashFactor: Float = 1f,
    val blinkTimer: Float = 0f,
    val isBlinking: Boolean = false,
    val groundOffset: Float = 0f,
    val cityOffset: Float = 0f,
    val bushOffset: Float = 0f,
    val skyProgress: Float = 0f,
    val hasShield: Boolean = false,
    val slowMoRemaining: Float = 0f,
    val invulnTimer: Float = 0f,
    val screenShake: Float = 0f,
    val flashAlpha: Float = 0f,
    val runScore: Int = 0,
    val runCoins: Int = 0,
    val isNewBest: Boolean = false,
    val pipes: List<PipeEntity> = emptyList(),
    val coins: List<CoinEntity> = emptyList(),
    val powerUps: List<PowerUpEntity> = emptyList(),
    val particles: List<ParticleEntity> = emptyList(),
    val floatingTexts: List<FloatingTextEntity> = emptyList(),
    val clouds: List<CloudEntity> = emptyList(),
    val stars: List<StarEntity> = emptyList()
)
