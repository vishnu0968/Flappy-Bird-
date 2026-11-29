import {
  BirdSkins,
  DEFAULT_SKIN_ID,
  DEFAULT_VOICE_PACK_ID,
  PersistentStats,
  VoicePacks,
} from '../model/gameModels';

const STORAGE_KEY = 'birdy_bird_prefs_v1';

// Matches GamePreferencesRepository.kt: flip to false to re-enable sequential coin purchases and mystery blur locks.
export const FREE_UNLOCK_ALL_FOR_TESTING = true;

interface StoredPrefs {
  highScore?: number;
  totalCoins?: number;
  totalFlights?: number;
  totalPipesCleared?: number;
  bestMedalTier?: number;
  selectedSkinId?: string;
  unlockedSkinIds?: string[];
  selectedVoicePackId?: string;
  unlockedVoicePackIds?: string[];
  unlockedAchievementIds?: string[];
  isSoundEnabled?: boolean;
  isHapticsEnabled?: boolean;
}

function readRawPrefs(): StoredPrefs {
  try {
    const raw = window.localStorage.getItem(STORAGE_KEY);
    if (!raw) return {};
    return JSON.parse(raw) as StoredPrefs;
  } catch {
    return {};
  }
}

function writeRawPrefs(prefs: StoredPrefs): void {
  try {
    window.localStorage.setItem(STORAGE_KEY, JSON.stringify(prefs));
  } catch {
    // Ignore storage quota errors
  }
}

export function loadPersistentStats(): PersistentStats {
  const prefs = readRawPrefs();
  const unlockedSkins = FREE_UNLOCK_ALL_FOR_TESTING
    ? BirdSkins.all.map((s) => s.id)
    : Array.from(new Set([...(prefs.unlockedSkinIds ?? []), DEFAULT_SKIN_ID]));

  const unlockedVoicePacks = FREE_UNLOCK_ALL_FOR_TESTING
    ? VoicePacks.all.map((v) => v.id)
    : Array.from(new Set([...(prefs.unlockedVoicePackIds ?? []), DEFAULT_VOICE_PACK_ID]));

  return {
    highScore: prefs.highScore ?? 0,
    totalCoins: prefs.totalCoins ?? 0,
    totalFlights: prefs.totalFlights ?? 0,
    totalPipesCleared: prefs.totalPipesCleared ?? 0,
    bestMedalTier: prefs.bestMedalTier ?? 0,
    selectedSkinId: BirdSkins.byId(prefs.selectedSkinId ?? DEFAULT_SKIN_ID).id,
    unlockedSkinIds: unlockedSkins,
    selectedVoicePackId: VoicePacks.byId(prefs.selectedVoicePackId ?? DEFAULT_VOICE_PACK_ID).id,
    unlockedVoicePackIds: unlockedVoicePacks,
    unlockedAchievementIds: prefs.unlockedAchievementIds ?? [],
    isSoundEnabled: prefs.isSoundEnabled ?? true,
    isHapticsEnabled: prefs.isHapticsEnabled ?? true,
  };
}

export function recordRunResult(
  runScore: number,
  runCoins: number,
  medalTierIndex: number,
): PersistentStats {
  const prefs = readRawPrefs();
  const currentHigh = prefs.highScore ?? 0;
  const currentMedal = prefs.bestMedalTier ?? 0;

  const updated: StoredPrefs = {
    ...prefs,
    highScore: runScore > currentHigh ? runScore : currentHigh,
    bestMedalTier: medalTierIndex > currentMedal ? medalTierIndex : currentMedal,
    totalCoins: (prefs.totalCoins ?? 0) + runCoins,
    totalFlights: (prefs.totalFlights ?? 0) + 1,
    totalPipesCleared: (prefs.totalPipesCleared ?? 0) + runScore,
  };
  writeRawPrefs(updated);
  return loadPersistentStats();
}

export function addBonusCoins(coins: number): PersistentStats {
  const prefs = readRawPrefs();
  writeRawPrefs({
    ...prefs,
    totalCoins: (prefs.totalCoins ?? 0) + coins,
  });
  return loadPersistentStats();
}

export function unlockAchievement(achievementId: string, rewardCoins: number): PersistentStats {
  const prefs = readRawPrefs();
  const current = new Set(prefs.unlockedAchievementIds ?? []);
  if (!current.has(achievementId)) {
    current.add(achievementId);
    writeRawPrefs({
      ...prefs,
      unlockedAchievementIds: Array.from(current),
      totalCoins: (prefs.totalCoins ?? 0) + rewardCoins,
    });
  }
  return loadPersistentStats();
}

export function unlockAndEquipSkin(skinId: string): { success: boolean; stats: PersistentStats } {
  const skin = BirdSkins.all.find((s) => s.id === skinId);
  if (!skin) return { success: false, stats: loadPersistentStats() };

  const prefs = readRawPrefs();
  const currentCoins = prefs.totalCoins ?? 0;
  const unlocked = new Set([...(prefs.unlockedSkinIds ?? []), DEFAULT_SKIN_ID]);

  if (FREE_UNLOCK_ALL_FOR_TESTING || unlocked.has(skinId)) {
    writeRawPrefs({ ...prefs, selectedSkinId: skinId });
    return { success: true, stats: loadPersistentStats() };
  }

  if (BirdSkins.isPrerequisiteMet(skinId, unlocked) && currentCoins >= skin.cost) {
    unlocked.add(skinId);
    writeRawPrefs({
      ...prefs,
      totalCoins: currentCoins - skin.cost,
      unlockedSkinIds: Array.from(unlocked),
      selectedSkinId: skinId,
    });
    return { success: true, stats: loadPersistentStats() };
  }

  return { success: false, stats: loadPersistentStats() };
}

export function equipSkin(skinId: string): PersistentStats {
  if (!BirdSkins.all.some((s) => s.id === skinId)) return loadPersistentStats();
  const prefs = readRawPrefs();
  const unlocked = new Set([...(prefs.unlockedSkinIds ?? []), DEFAULT_SKIN_ID]);
  if (FREE_UNLOCK_ALL_FOR_TESTING || unlocked.has(skinId)) {
    writeRawPrefs({ ...prefs, selectedSkinId: skinId });
  }
  return loadPersistentStats();
}

export function unlockAndEquipVoicePack(packId: string): {
  success: boolean;
  stats: PersistentStats;
} {
  const pack = VoicePacks.all.find((p) => p.id === packId);
  if (!pack) return { success: false, stats: loadPersistentStats() };

  const prefs = readRawPrefs();
  const currentCoins = prefs.totalCoins ?? 0;
  const unlocked = new Set([...(prefs.unlockedVoicePackIds ?? []), DEFAULT_VOICE_PACK_ID]);

  if (FREE_UNLOCK_ALL_FOR_TESTING || unlocked.has(packId)) {
    writeRawPrefs({ ...prefs, selectedVoicePackId: packId });
    return { success: true, stats: loadPersistentStats() };
  }

  if (VoicePacks.isPrerequisiteMet(packId, unlocked) && currentCoins >= pack.cost) {
    unlocked.add(packId);
    writeRawPrefs({
      ...prefs,
      totalCoins: currentCoins - pack.cost,
      unlockedVoicePackIds: Array.from(unlocked),
      selectedVoicePackId: packId,
    });
    return { success: true, stats: loadPersistentStats() };
  }

  return { success: false, stats: loadPersistentStats() };
}

export function equipVoicePack(packId: string): PersistentStats {
  if (!VoicePacks.all.some((p) => p.id === packId)) return loadPersistentStats();
  const prefs = readRawPrefs();
  const unlocked = new Set([...(prefs.unlockedVoicePackIds ?? []), DEFAULT_VOICE_PACK_ID]);
  if (FREE_UNLOCK_ALL_FOR_TESTING || unlocked.has(packId)) {
    writeRawPrefs({ ...prefs, selectedVoicePackId: packId });
  }
  return loadPersistentStats();
}

export function setSoundEnabledPref(enabled: boolean): PersistentStats {
  const prefs = readRawPrefs();
  writeRawPrefs({ ...prefs, isSoundEnabled: enabled });
  return loadPersistentStats();
}

export function setHapticsEnabledPref(enabled: boolean): PersistentStats {
  const prefs = readRawPrefs();
  writeRawPrefs({ ...prefs, isHapticsEnabled: enabled });
  return loadPersistentStats();
}
