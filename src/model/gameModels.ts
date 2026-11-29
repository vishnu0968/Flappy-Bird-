export const WORLD_CONFIG = {
  WORLD_HEIGHT: 1000,
  GROUND_HEIGHT: 140,
  GROUND_Y: 1000 - 140,
  BIRD_RADIUS: 25,
  HITBOX_FORGIVENESS: 3.5,
  GRAVITY: 2100,
  FLAP_VELOCITY: -680,
  MAX_FALL_VELOCITY: 980,
  BASE_PIPE_SPEED: 235,
  MAX_PIPE_SPEED: 335,
  PIPE_WIDTH: 92,
  PIPE_LIP_EXTRA: 10,
  PIPE_LIP_HEIGHT: 32,
  BASE_GAP_HEIGHT: 240,
  MIN_GAP_HEIGHT: 182,
  PIPE_SPAWN_SPACING: 325,
} as const;

export const THEME_COLORS = {
  SkyBluePrimary: '#0288D1',
  SkyBlueLight: '#4FC3F7',
  ArcadeOrange: '#FF6D00',
  ArcadeGold: '#FFC107',
  ArcadeGreen: '#43A047',
  ArcadeGreenDark: '#2E7D32',
  CreamCard: '#FFF8E1',
  CreamCardBorder: '#8D6E63',
  DarkInk: '#263238',
  CrimsonAlert: '#D32F2F',
  ShieldCyan: '#00E5FF',
  SlowMoViolet: '#7C4DFF',
  BronzeColor: '#CD7F32',
  SilverColor: '#E0E0E0',
  GoldColor: '#FFD700',
  PlatinumColor: '#80DEEA',
} as const;

export enum GameState {
  START = 'START',
  GET_READY = 'GET_READY',
  PLAYING = 'PLAYING',
  PAUSED = 'PAUSED',
  GAME_OVER = 'GAME_OVER',
}

export enum PowerUpType {
  SHIELD = 'SHIELD',
  SLOW_MO = 'SLOW_MO',
}

export interface MedalTierInfo {
  id: 'NONE' | 'BRONZE' | 'SILVER' | 'GOLD' | 'PLATINUM';
  minScore: number;
  label: string;
  tierIndex: number;
}

export const MEDAL_TIERS: MedalTierInfo[] = [
  { id: 'NONE', minScore: 0, label: 'None', tierIndex: 0 },
  { id: 'BRONZE', minScore: 10, label: 'Bronze', tierIndex: 1 },
  { id: 'SILVER', minScore: 25, label: 'Silver', tierIndex: 2 },
  { id: 'GOLD', minScore: 50, label: 'Gold', tierIndex: 3 },
  { id: 'PLATINUM', minScore: 100, label: 'Platinum', tierIndex: 4 },
];

export function medalFromScore(score: number): MedalTierInfo {
  if (score >= 100) return MEDAL_TIERS[4];
  if (score >= 50) return MEDAL_TIERS[3];
  if (score >= 25) return MEDAL_TIERS[2];
  if (score >= 10) return MEDAL_TIERS[1];
  return MEDAL_TIERS[0];
}

export function medalFromTierIndex(tierIndex: number): MedalTierInfo {
  return MEDAL_TIERS.find((m) => m.tierIndex === tierIndex) ?? MEDAL_TIERS[0];
}

export enum BirdAccessory {
  CLASSIC_TUFT = 'CLASSIC_TUFT',
  CARDINAL_CREST = 'CARDINAL_CREST',
  CYBER_VISOR = 'CYBER_VISOR',
  ROYAL_CROWN = 'ROYAL_CROWN',
  NINJA_HEADBAND = 'NINJA_HEADBAND',
}

export interface BirdSkin {
  id: string;
  number: number;
  name: string;
  lockedName: string;
  tagline: string;
  cost: number;
  imageSrc: string;
  bodyLight: string;
  bodyDark: string;
  bellyColor: string;
  wingColor: string;
  beakColor: string;
  trailColor: string;
  accessory: BirdAccessory;
}

export const DEFAULT_SKIN_ID = 'sunny';

export const BIRD_SKINS: BirdSkin[] = [
  {
    id: DEFAULT_SKIN_ID,
    number: 0,
    name: 'Original',
    lockedName: 'Original',
    tagline: 'Your classic starter flyer',
    cost: 0,
    imageSrc: '/assets/images/img_player_face.png',
    bodyLight: '#FFEE58',
    bodyDark: '#F57F17',
    bellyColor: '#FFF9C4',
    wingColor: '#FDD835',
    beakColor: '#FF5722',
    trailColor: '#FFEB3B',
    accessory: BirdAccessory.CLASSIC_TUFT,
  },
  {
    id: 'photo_1',
    number: 1,
    name: 'Character #1',
    lockedName: 'Mystery #1',
    tagline: 'Unlocked playable flyer #1',
    cost: 25,
    imageSrc: '/assets/images/img_skin_1.jpg',
    bodyLight: '#FF5252',
    bodyDark: '#B71C1C',
    bellyColor: '#FFCDD2',
    wingColor: '#E53935',
    beakColor: '#FFB300',
    trailColor: '#FF8A80',
    accessory: BirdAccessory.CARDINAL_CREST,
  },
  {
    id: 'photo_2',
    number: 2,
    name: 'Character #2',
    lockedName: 'Mystery #2',
    tagline: 'Unlocked playable flyer #2',
    cost: 50,
    imageSrc: '/assets/images/img_skin_2.jpg',
    bodyLight: '#00E5FF',
    bodyDark: '#006064',
    bellyColor: '#E0F7FA',
    wingColor: '#00B8D4',
    beakColor: '#FFD600',
    trailColor: '#18FFFF',
    accessory: BirdAccessory.CYBER_VISOR,
  },
  {
    id: 'photo_3',
    number: 3,
    name: 'Character #3',
    lockedName: 'Mystery #3',
    tagline: 'Unlocked playable flyer #3',
    cost: 75,
    imageSrc: '/assets/images/img_skin_3.jpg',
    bodyLight: '#FFAB40',
    bodyDark: '#D81B60',
    bellyColor: '#FFE0B2',
    wingColor: '#FF6D00',
    beakColor: '#FFD740',
    trailColor: '#FFAB00',
    accessory: BirdAccessory.ROYAL_CROWN,
  },
  {
    id: 'photo_4',
    number: 4,
    name: 'Character #4',
    lockedName: 'Mystery #4',
    tagline: 'Unlocked playable flyer #4',
    cost: 100,
    imageSrc: '/assets/images/img_skin_4.jpg',
    bodyLight: '#AB47BC',
    bodyDark: '#4A148C',
    bellyColor: '#E1BEE7',
    wingColor: '#8E24AA',
    beakColor: '#FFCA28',
    trailColor: '#EA80FC',
    accessory: BirdAccessory.NINJA_HEADBAND,
  },
  {
    id: 'photo_5',
    number: 5,
    name: 'Character #5',
    lockedName: 'Mystery #5',
    tagline: 'Unlocked playable flyer #5',
    cost: 150,
    imageSrc: '/assets/images/img_skin_5.jpg',
    bodyLight: '#42A5F5',
    bodyDark: '#0D47A1',
    bellyColor: '#BBDEFB',
    wingColor: '#1E88E5',
    beakColor: '#FFCA28',
    trailColor: '#80D8FF',
    accessory: BirdAccessory.CYBER_VISOR,
  },
  {
    id: 'photo_6',
    number: 6,
    name: 'Character #6',
    lockedName: 'Mystery #6',
    tagline: 'Unlocked playable flyer #6',
    cost: 200,
    imageSrc: '/assets/images/img_skin_6.jpg',
    bodyLight: '#FFCA28',
    bodyDark: '#E65100',
    bellyColor: '#FFF8E1',
    wingColor: '#FFB300',
    beakColor: '#FF7043',
    trailColor: '#FFD740',
    accessory: BirdAccessory.ROYAL_CROWN,
  },
  {
    id: 'photo_7',
    number: 7,
    name: 'Character #7',
    lockedName: 'Mystery #7',
    tagline: 'Unlocked playable flyer #7',
    cost: 250,
    imageSrc: '/assets/images/img_skin_7.jpg',
    bodyLight: '#66BB6A',
    bodyDark: '#1B5E20',
    bellyColor: '#C8E6C9',
    wingColor: '#43A047',
    beakColor: '#FFCA28',
    trailColor: '#69F0AE',
    accessory: BirdAccessory.CLASSIC_TUFT,
  },
];

export const BirdSkins = {
  DEFAULT_SKIN_ID,
  all: BIRD_SKINS,
  byId(id: string): BirdSkin {
    return BIRD_SKINS.find((s) => s.id === id) ?? BIRD_SKINS[0];
  },
  previousSkin(skinId: string): BirdSkin | null {
    const idx = BIRD_SKINS.findIndex((s) => s.id === skinId);
    return idx > 0 ? BIRD_SKINS[idx - 1] : null;
  },
  isPrerequisiteMet(skinId: string, unlockedSkinIds: Set<string>): boolean {
    const prev = this.previousSkin(skinId);
    if (!prev) return true;
    return unlockedSkinIds.has(prev.id);
  },
  canPurchase(skinId: string, unlockedSkinIds: Set<string>, totalCoins: number): boolean {
    const skin = BIRD_SKINS.find((s) => s.id === skinId);
    if (!skin) return false;
    if (unlockedSkinIds.has(skin.id)) return false;
    return this.isPrerequisiteMet(skin.id, unlockedSkinIds) && totalCoins >= skin.cost;
  },
};

export interface VoicePack {
  id: string;
  number: number;
  name: string;
  lockedName: string;
  cost: number;
  jumpAudioUrls: string[];
  crashAudioUrls: string[];
}

export const DEFAULT_VOICE_PACK_ID = 'vp_default';

export const VOICE_PACKS: VoicePack[] = [
  {
    id: DEFAULT_VOICE_PACK_ID,
    number: 0,
    name: 'Original Voice',
    lockedName: 'Original Voice',
    cost: 0,
    jumpAudioUrls: ['/assets/audio/jump_sound_0003.ogg', '/assets/audio/jump_sound_0004.ogg'],
    crashAudioUrls: [
      '/assets/audio/crash_sound_1.ogg',
      '/assets/audio/crash_sound_2.ogg',
      '/assets/audio/crash_sound_3.ogg',
      '/assets/audio/crash_sound_4.ogg',
    ],
  },
  {
    id: 'vp_1',
    number: 1,
    name: 'Voice Pack #1',
    lockedName: 'Mystery Voice #1',
    cost: 25,
    jumpAudioUrls: ['/assets/audio/vp_1_jump.ogg'],
    crashAudioUrls: ['/assets/audio/vp_1_crash_1.ogg', '/assets/audio/vp_1_crash_2.ogg'],
  },
  {
    id: 'vp_2',
    number: 2,
    name: 'Voice Pack #2',
    lockedName: 'Mystery Voice #2',
    cost: 50,
    jumpAudioUrls: ['/assets/audio/vp_2_jump.ogg'],
    crashAudioUrls: ['/assets/audio/vp_2_crash_1.ogg', '/assets/audio/vp_2_crash_2.ogg'],
  },
  {
    id: 'vp_3',
    number: 3,
    name: 'Voice Pack #3',
    lockedName: 'Mystery Voice #3',
    cost: 75,
    jumpAudioUrls: ['/assets/audio/vp_3_jump.ogg'],
    crashAudioUrls: ['/assets/audio/vp_3_crash_1.ogg', '/assets/audio/vp_3_crash_2.ogg'],
  },
  {
    id: 'vp_4',
    number: 4,
    name: 'Voice Pack #4',
    lockedName: 'Mystery Voice #4',
    cost: 100,
    jumpAudioUrls: ['/assets/audio/vp_4_jump.ogg'],
    crashAudioUrls: ['/assets/audio/vp_4_crash_1.ogg', '/assets/audio/vp_4_crash_2.ogg'],
  },
  {
    id: 'vp_5',
    number: 5,
    name: 'Voice Pack #5',
    lockedName: 'Mystery Voice #5',
    cost: 125,
    jumpAudioUrls: ['/assets/audio/vp_5_jump.ogg'],
    crashAudioUrls: ['/assets/audio/vp_5_crash_1.ogg', '/assets/audio/vp_5_crash_2.ogg'],
  },
  {
    id: 'vp_6',
    number: 6,
    name: 'Voice Pack #6',
    lockedName: 'Mystery Voice #6',
    cost: 150,
    jumpAudioUrls: ['/assets/audio/vp_6_jump.ogg'],
    crashAudioUrls: ['/assets/audio/vp_6_crash_1.ogg', '/assets/audio/vp_6_crash_2.ogg'],
  },
  {
    id: 'vp_7',
    number: 7,
    name: 'Voice Pack #7',
    lockedName: 'Mystery Voice #7',
    cost: 175,
    jumpAudioUrls: ['/assets/audio/vp_7_jump.ogg'],
    crashAudioUrls: ['/assets/audio/vp_7_crash_1.ogg', '/assets/audio/vp_7_crash_2.ogg'],
  },
  {
    id: 'vp_8',
    number: 8,
    name: 'Voice Pack #8',
    lockedName: 'Mystery Voice #8',
    cost: 200,
    jumpAudioUrls: ['/assets/audio/vp_8_jump.ogg'],
    crashAudioUrls: [
      '/assets/audio/vp_8_crash_1.ogg',
      '/assets/audio/vp_8_crash_2.ogg',
      '/assets/audio/vp_8_crash_3.ogg',
    ],
  },
  {
    id: 'vp_9',
    number: 9,
    name: 'Voice Pack #9',
    lockedName: 'Mystery Voice #9',
    cost: 225,
    jumpAudioUrls: ['/assets/audio/vp_9_jump.ogg'],
    crashAudioUrls: [
      '/assets/audio/vp_9_crash_1.ogg',
      '/assets/audio/vp_9_crash_2.ogg',
      '/assets/audio/vp_9_crash_3.ogg',
    ],
  },
  {
    id: 'vp_10',
    number: 10,
    name: 'Voice Pack #10',
    lockedName: 'Mystery Voice #10',
    cost: 250,
    jumpAudioUrls: ['/assets/audio/vp_10_jump.ogg'],
    crashAudioUrls: [
      '/assets/audio/vp_10_crash_1.ogg',
      '/assets/audio/vp_10_crash_2.ogg',
      '/assets/audio/vp_10_crash_3.ogg',
    ],
  },
];

export const VoicePacks = {
  DEFAULT_VOICE_PACK_ID,
  all: VOICE_PACKS,
  byId(id: string): VoicePack {
    return VOICE_PACKS.find((v) => v.id === id) ?? VOICE_PACKS[0];
  },
  previousPack(packId: string): VoicePack | null {
    const idx = VOICE_PACKS.findIndex((v) => v.id === packId);
    return idx > 0 ? VOICE_PACKS[idx - 1] : null;
  },
  isPrerequisiteMet(packId: string, unlockedPackIds: Set<string>): boolean {
    const prev = this.previousPack(packId);
    if (!prev) return true;
    return unlockedPackIds.has(prev.id);
  },
  canPurchase(packId: string, unlockedPackIds: Set<string>, totalCoins: number): boolean {
    const pack = VOICE_PACKS.find((v) => v.id === packId);
    if (!pack) return false;
    if (unlockedPackIds.has(pack.id)) return false;
    return this.isPrerequisiteMet(pack.id, unlockedPackIds) && totalCoins >= pack.cost;
  },
};

export interface AchievementDef {
  id: string;
  title: string;
  description: string;
  rewardCoins: number;
}

export const ACHIEVEMENTS: AchievementDef[] = [
  { id: 'first_flight', title: 'First Wings', description: 'Complete your first flight', rewardCoins: 5 },
  { id: 'bronze_wing', title: 'Bronze Flyer', description: 'Score 10+ in a single run', rewardCoins: 10 },
  { id: 'silver_ace', title: 'Silver Ace', description: 'Score 25+ in a single run', rewardCoins: 20 },
  { id: 'gold_legend', title: 'Golden Legend', description: 'Score 50+ in a single run', rewardCoins: 40 },
  { id: 'night_owl', title: 'Night Flyer', description: 'Reach the Night sky phase (20+)', rewardCoins: 15 },
  { id: 'coin_hunter', title: 'Coin Hunter', description: 'Collect 25+ total coins', rewardCoins: 15 },
  { id: 'shield_saver', title: 'Clutch Save', description: 'Survive a pipe hit with a Shield', rewardCoins: 15 },
  { id: 'sky_veteran', title: 'Sky Veteran', description: 'Clear 100 lifetime pipes', rewardCoins: 25 },
];

export interface PipeEntity {
  id: number;
  x: number;
  baseGapCenterY: number;
  gapCenterY: number;
  gapHeight: number;
  width: number;
  scored: boolean;
  isMoving: boolean;
  oscillatePhase: number;
  oscillateSpeed: number;
  oscillateRange: number;
}

export function getPipeTopHeight(pipe: PipeEntity): number {
  return Math.max(60, pipe.gapCenterY - pipe.gapHeight / 2);
}

export function getPipeBottomTopY(pipe: PipeEntity): number {
  return Math.min(WORLD_CONFIG.GROUND_Y - 60, pipe.gapCenterY + pipe.gapHeight / 2);
}

export interface CoinEntity {
  id: number;
  x: number;
  y: number;
  radius: number;
  spinPhase: number;
  collected: boolean;
}

export interface PowerUpEntity {
  id: number;
  x: number;
  y: number;
  type: PowerUpType;
  radius: number;
  bobPhase: number;
  collected: boolean;
}

export interface ParticleEntity {
  x: number;
  y: number;
  vx: number;
  vy: number;
  radius: number;
  color: string;
  alpha: number;
  life: number;
  maxLife: number;
}

export interface FloatingTextEntity {
  id: number;
  text: string;
  x: number;
  y: number;
  color: string;
  life: number;
  maxLife: number;
}

export interface CloudEntity {
  x: number;
  y: number;
  speed: number;
  scale: number;
  alpha: number;
}

export interface StarEntity {
  xRatio: number;
  yRatio: number;
  size: number;
  twinkleOffset: number;
}

export interface PersistentStats {
  highScore: number;
  totalCoins: number;
  totalFlights: number;
  totalPipesCleared: number;
  bestMedalTier: number;
  selectedSkinId: string;
  unlockedSkinIds: string[];
  selectedVoicePackId: string;
  unlockedVoicePackIds: string[];
  unlockedAchievementIds: string[];
  isSoundEnabled: boolean;
  isHapticsEnabled: boolean;
}

export interface GameWorldSnapshot {
  worldWidth: number;
  birdX: number;
  birdY: number;
  birdVelocity: number;
  birdRotation: number;
  wingPhase: number;
  squashFactor: number;
  blinkTimer: number;
  isBlinking: boolean;
  groundOffset: number;
  cityOffset: number;
  bushOffset: number;
  skyProgress: number;
  hasShield: boolean;
  slowMoRemaining: number;
  invulnTimer: number;
  screenShake: number;
  flashAlpha: number;
  runScore: number;
  runCoins: number;
  isNewBest: boolean;
  pipes: PipeEntity[];
  coins: CoinEntity[];
  powerUps: PowerUpEntity[];
  particles: ParticleEntity[];
  floatingTexts: FloatingTextEntity[];
  clouds: CloudEntity[];
  stars: StarEntity[];
}

export function createInitialWorld(): GameWorldSnapshot {
  const clouds: CloudEntity[] = Array.from({ length: 6 }, (_, idx) => ({
    x: idx * 140 + Math.random() * 60,
    y: 75 + Math.random() * 260,
    speed: 18 + Math.random() * 24,
    scale: 0.75 + Math.random() * 0.65,
    alpha: 0.65 + Math.random() * 0.25,
  }));

  const stars: StarEntity[] = Array.from({ length: 36 }, () => ({
    xRatio: Math.random(),
    yRatio: Math.random() * 0.52,
    size: 1.5 + Math.random() * 2.5,
    twinkleOffset: Math.random() * Math.PI * 2,
  }));

  return {
    worldWidth: 560,
    birdX: 155,
    birdY: 440,
    birdVelocity: 0,
    birdRotation: 0,
    wingPhase: 0,
    squashFactor: 1,
    blinkTimer: 0,
    isBlinking: false,
    groundOffset: 0,
    cityOffset: 0,
    bushOffset: 0,
    skyProgress: 0,
    hasShield: false,
    slowMoRemaining: 0,
    invulnTimer: 0,
    screenShake: 0,
    flashAlpha: 0,
    runScore: 0,
    runCoins: 0,
    isNewBest: false,
    pipes: [],
    coins: [],
    powerUps: [],
    particles: [],
    floatingTexts: [],
    clouds,
    stars,
  };
}
