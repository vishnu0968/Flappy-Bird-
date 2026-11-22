package com.example

import com.example.model.BirdSkins
import com.example.model.GameState
import com.example.model.GameWorldSnapshot
import com.example.model.MedalTier
import com.example.model.PipeEntity
import com.example.model.VoicePacks
import com.example.model.WorldConfig
import com.example.physics.PhysicsEngine
import com.example.physics.PhysicsEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun medalTierThresholds_areAccurate() {
        assertEquals(MedalTier.NONE, MedalTier.fromScore(0))
        assertEquals(MedalTier.NONE, MedalTier.fromScore(9))
        assertEquals(MedalTier.BRONZE, MedalTier.fromScore(10))
        assertEquals(MedalTier.SILVER, MedalTier.fromScore(25))
        assertEquals(MedalTier.GOLD, MedalTier.fromScore(50))
        assertEquals(MedalTier.PLATINUM, MedalTier.fromScore(100))
    }

    @Test
    fun circleIntersectsRect_detectsHitAndMissFairly() {
        assertTrue(
            PhysicsEngine.circleIntersectsRect(
                cx = 100f, cy = 100f, r = 20f,
                left = 110f, top = 50f, right = 180f, bottom = 150f
            )
        )
        assertFalse(
            PhysicsEngine.circleIntersectsRect(
                cx = 85f, cy = 100f, r = 20f,
                left = 110f, top = 50f, right = 180f, bottom = 150f
            )
        )
    }

    @Test
    fun physicsEngine_appliesGravityAndFlapImpulse() {
        val engine = PhysicsEngine()
        val skin = BirdSkins.byId("sunny")
        val initial = GameWorldSnapshot(birdX = 150f, birdY = 400f, birdVelocity = 0f)

        val afterGravity = engine.step(initial, GameState.PLAYING, skin, highScore = 0, rawDtSeconds = 0.016f).world
        assertTrue(afterGravity.birdVelocity > 0f)
        assertTrue(afterGravity.birdY > initial.birdY)

        val afterFlap = engine.applyFlap(afterGravity, skin)
        assertEquals(WorldConfig.FLAP_VELOCITY, afterFlap.birdVelocity)
    }

    @Test
    fun physicsEngine_detectsPipeCollisionAndShieldSave() {
        val engine = PhysicsEngine()
        val skin = BirdSkins.byId("sunny")
        val blockingPipe = PipeEntity(
            id = 1L,
            x = 120f,
            baseGapCenterY = 700f,
            gapCenterY = 700f,
            gapHeight = 200f
        )

        val shieldedWorld = GameWorldSnapshot(
            birdX = 150f,
            birdY = 200f,
            hasShield = true,
            pipes = listOf(blockingPipe)
        )
        val shieldedStep = engine.step(shieldedWorld, GameState.PLAYING, skin, highScore = 0, rawDtSeconds = 0.016f)
        assertFalse(shieldedStep.crashed)
        assertFalse(shieldedStep.world.hasShield)
        assertTrue(PhysicsEvent.SHIELD_SAVED in shieldedStep.events)

        val unshieldedStep = engine.step(
            shieldedWorld.copy(hasShield = false),
            GameState.PLAYING,
            skin,
            highScore = 0,
            rawDtSeconds = 0.016f
        )
        assertTrue(unshieldedStep.crashed)
        assertTrue(PhysicsEvent.CRASHED in unshieldedStep.events)
    }

    @Test
    fun birdSkins_containsDefaultAndUniqueIds() {
        assertEquals("sunny", BirdSkins.byId("unknown").id)
        assertEquals(8, BirdSkins.all.map { it.id }.distinct().size)
        assertEquals((0..7).toList(), BirdSkins.all.map { it.number })
    }

    @Test
    fun birdSkins_enforcesSequentialPurchaseOrder() {
        val initialUnlocked = setOf(BirdSkins.DEFAULT_SKIN_ID)

        // Cannot skip directly to #2 or #5 even with abundant coins
        assertFalse(BirdSkins.canPurchase("photo_2", initialUnlocked, totalCoins = 1000))
        assertFalse(BirdSkins.canPurchase("photo_5", initialUnlocked, totalCoins = 1000))

        // Only #1 is eligible next once coins are sufficient
        assertFalse(BirdSkins.canPurchase("photo_1", initialUnlocked, totalCoins = 10))
        assertTrue(BirdSkins.canPurchase("photo_1", initialUnlocked, totalCoins = 25))

        // Unlocking #1..#4 allows #5
        val unlockedThroughFour = setOf("sunny", "photo_1", "photo_2", "photo_3", "photo_4")
        assertTrue(BirdSkins.canPurchase("photo_5", unlockedThroughFour, totalCoins = 150))
        assertFalse(BirdSkins.canPurchase("photo_6", unlockedThroughFour, totalCoins = 1000))
    }

    @Test
    fun voicePacks_containsDefaultAndTenSequentialPacks() {
        assertEquals(VoicePacks.DEFAULT_VOICE_PACK_ID, VoicePacks.byId("unknown").id)
        assertEquals(11, VoicePacks.all.map { it.id }.distinct().size)
        assertEquals((0..10).toList(), VoicePacks.all.map { it.number })

        val customPacks = VoicePacks.all.drop(1)
        assertEquals(10, customPacks.sumOf { it.jumpResIds.size })
        assertEquals(23, customPacks.sumOf { it.crashResIds.size })
        assertTrue(customPacks.all { it.crashResIds.size in 2..3 })
    }

    @Test
    fun voicePacks_enforcesSequentialPurchaseOrder() {
        val initialUnlocked = setOf(VoicePacks.DEFAULT_VOICE_PACK_ID)

        assertFalse(VoicePacks.canPurchase("vp_2", initialUnlocked, totalCoins = 1000))
        assertFalse(VoicePacks.canPurchase("vp_5", initialUnlocked, totalCoins = 1000))

        assertFalse(VoicePacks.canPurchase("vp_1", initialUnlocked, totalCoins = 10))
        assertTrue(VoicePacks.canPurchase("vp_1", initialUnlocked, totalCoins = 25))

        val unlockedThroughFour = setOf(
            VoicePacks.DEFAULT_VOICE_PACK_ID,
            "vp_1", "vp_2", "vp_3", "vp_4"
        )
        assertTrue(VoicePacks.canPurchase("vp_5", unlockedThroughFour, totalCoins = 125))
        assertFalse(VoicePacks.canPurchase("vp_6", unlockedThroughFour, totalCoins = 1000))
    }
}
