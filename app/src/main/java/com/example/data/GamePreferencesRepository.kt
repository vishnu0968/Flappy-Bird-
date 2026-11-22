package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.BirdSkins
import com.example.model.PersistentStats
import com.example.model.VoicePacks
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.gameDataStore: DataStore<Preferences> by preferencesDataStore(name = "birdy_bird_prefs")

class GamePreferencesRepository(private val context: Context) {

    private object Keys {
        val HIGH_SCORE = intPreferencesKey("high_score")
        val TOTAL_COINS = intPreferencesKey("total_coins")
        val TOTAL_FLIGHTS = intPreferencesKey("total_flights")
        val TOTAL_PIPES = intPreferencesKey("total_pipes")
        val BEST_MEDAL = intPreferencesKey("best_medal")
        val SELECTED_SKIN = stringPreferencesKey("selected_skin")
        val UNLOCKED_SKINS = stringSetPreferencesKey("unlocked_skins")
        val SELECTED_VOICE_PACK = stringPreferencesKey("selected_voice_pack")
        val UNLOCKED_VOICE_PACKS = stringSetPreferencesKey("unlocked_voice_packs")
        val UNLOCKED_ACHIEVEMENTS = stringSetPreferencesKey("unlocked_achievements")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
    }

    companion object {
        // Flip back to false to re-enable sequential coin purchases and mystery blur locks.
        const val FREE_UNLOCK_ALL_FOR_TESTING = true
    }

    val statsFlow: Flow<PersistentStats> = context.gameDataStore.data.map { prefs ->
        val unlockedSkins = if (FREE_UNLOCK_ALL_FOR_TESTING) {
            BirdSkins.all.map { it.id }.toSet()
        } else {
            (prefs[Keys.UNLOCKED_SKINS] ?: emptySet()) + BirdSkins.DEFAULT_SKIN_ID
        }
        val unlockedVoicePacks = if (FREE_UNLOCK_ALL_FOR_TESTING) {
            VoicePacks.all.map { it.id }.toSet()
        } else {
            (prefs[Keys.UNLOCKED_VOICE_PACKS] ?: emptySet()) + VoicePacks.DEFAULT_VOICE_PACK_ID
        }
        PersistentStats(
            highScore = prefs[Keys.HIGH_SCORE] ?: 0,
            totalCoins = prefs[Keys.TOTAL_COINS] ?: 0,
            totalFlights = prefs[Keys.TOTAL_FLIGHTS] ?: 0,
            totalPipesCleared = prefs[Keys.TOTAL_PIPES] ?: 0,
            bestMedalTier = prefs[Keys.BEST_MEDAL] ?: 0,
            selectedSkinId = BirdSkins.byId(prefs[Keys.SELECTED_SKIN] ?: BirdSkins.DEFAULT_SKIN_ID).id,
            unlockedSkinIds = unlockedSkins,
            selectedVoicePackId = VoicePacks.byId(
                prefs[Keys.SELECTED_VOICE_PACK] ?: VoicePacks.DEFAULT_VOICE_PACK_ID
            ).id,
            unlockedVoicePackIds = unlockedVoicePacks,
            unlockedAchievementIds = prefs[Keys.UNLOCKED_ACHIEVEMENTS] ?: emptySet(),
            isSoundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            isHapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true
        )
    }

    suspend fun recordRunResult(
        runScore: Int,
        runCoins: Int,
        medalTierIndex: Int
    ) {
        context.gameDataStore.edit { prefs ->
            val currentHigh = prefs[Keys.HIGH_SCORE] ?: 0
            if (runScore > currentHigh) {
                prefs[Keys.HIGH_SCORE] = runScore
            }
            val currentMedal = prefs[Keys.BEST_MEDAL] ?: 0
            if (medalTierIndex > currentMedal) {
                prefs[Keys.BEST_MEDAL] = medalTierIndex
            }
            prefs[Keys.TOTAL_COINS] = (prefs[Keys.TOTAL_COINS] ?: 0) + runCoins
            prefs[Keys.TOTAL_FLIGHTS] = (prefs[Keys.TOTAL_FLIGHTS] ?: 0) + 1
            prefs[Keys.TOTAL_PIPES] = (prefs[Keys.TOTAL_PIPES] ?: 0) + runScore
        }
    }

    suspend fun addBonusCoins(coins: Int) {
        context.gameDataStore.edit { prefs ->
            prefs[Keys.TOTAL_COINS] = (prefs[Keys.TOTAL_COINS] ?: 0) + coins
        }
    }

    suspend fun unlockAchievement(achievementId: String, rewardCoins: Int) {
        context.gameDataStore.edit { prefs ->
            val current = prefs[Keys.UNLOCKED_ACHIEVEMENTS] ?: emptySet()
            if (achievementId !in current) {
                prefs[Keys.UNLOCKED_ACHIEVEMENTS] = current + achievementId
                prefs[Keys.TOTAL_COINS] = (prefs[Keys.TOTAL_COINS] ?: 0) + rewardCoins
            }
        }
    }

    suspend fun unlockAndEquipSkin(skinId: String): Boolean {
        val skin = BirdSkins.all.firstOrNull { it.id == skinId } ?: return false
        var success = false
        context.gameDataStore.edit { prefs ->
            val currentCoins = prefs[Keys.TOTAL_COINS] ?: 0
            val unlocked = (prefs[Keys.UNLOCKED_SKINS] ?: emptySet()) + BirdSkins.DEFAULT_SKIN_ID
            if (FREE_UNLOCK_ALL_FOR_TESTING || skinId in unlocked) {
                prefs[Keys.SELECTED_SKIN] = skinId
                success = true
            } else if (BirdSkins.isPrerequisiteMet(skinId, unlocked) && currentCoins >= skin.cost) {
                prefs[Keys.TOTAL_COINS] = currentCoins - skin.cost
                prefs[Keys.UNLOCKED_SKINS] = unlocked + skinId
                prefs[Keys.SELECTED_SKIN] = skinId
                success = true
            }
        }
        return success
    }

    suspend fun equipSkin(skinId: String) {
        if (BirdSkins.all.none { it.id == skinId }) return
        context.gameDataStore.edit { prefs ->
            val unlocked = (prefs[Keys.UNLOCKED_SKINS] ?: emptySet()) + BirdSkins.DEFAULT_SKIN_ID
            if (FREE_UNLOCK_ALL_FOR_TESTING || skinId in unlocked) {
                prefs[Keys.SELECTED_SKIN] = skinId
            }
        }
    }

    suspend fun unlockAndEquipVoicePack(packId: String): Boolean {
        val pack = VoicePacks.all.firstOrNull { it.id == packId } ?: return false
        var success = false
        context.gameDataStore.edit { prefs ->
            val currentCoins = prefs[Keys.TOTAL_COINS] ?: 0
            val unlocked = (prefs[Keys.UNLOCKED_VOICE_PACKS] ?: emptySet()) +
                VoicePacks.DEFAULT_VOICE_PACK_ID
            if (FREE_UNLOCK_ALL_FOR_TESTING || packId in unlocked) {
                prefs[Keys.SELECTED_VOICE_PACK] = packId
                success = true
            } else if (VoicePacks.isPrerequisiteMet(packId, unlocked) && currentCoins >= pack.cost) {
                prefs[Keys.TOTAL_COINS] = currentCoins - pack.cost
                prefs[Keys.UNLOCKED_VOICE_PACKS] = unlocked + packId
                prefs[Keys.SELECTED_VOICE_PACK] = packId
                success = true
            }
        }
        return success
    }

    suspend fun equipVoicePack(packId: String) {
        if (VoicePacks.all.none { it.id == packId }) return
        context.gameDataStore.edit { prefs ->
            val unlocked = (prefs[Keys.UNLOCKED_VOICE_PACKS] ?: emptySet()) +
                VoicePacks.DEFAULT_VOICE_PACK_ID
            if (FREE_UNLOCK_ALL_FOR_TESTING || packId in unlocked) {
                prefs[Keys.SELECTED_VOICE_PACK] = packId
            }
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.gameDataStore.edit { prefs ->
            prefs[Keys.SOUND_ENABLED] = enabled
        }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.gameDataStore.edit { prefs ->
            prefs[Keys.HAPTICS_ENABLED] = enabled
        }
    }
}
