import { useCallback, useEffect, useRef, useState } from 'react';
import { AdManager } from './ads/adManager';
import { renderGameWorld } from './canvas/gameWorldRenderer';
import {
  GameOverOverlay,
  GetReadyOverlay,
  InGameHud,
  PauseOverlay,
  StartMenuOverlay,
} from './components/GameOverlays';
import { AviaryShopDialog, MissionsDialog } from './components/ShopAndMissionsDialogs';
import {
  addBonusCoins,
  equipSkin,
  equipVoicePack,
  loadPersistentStats,
  recordRunResult,
  setHapticsEnabledPref,
  setSoundEnabledPref,
  unlockAchievement,
  unlockAndEquipSkin,
  unlockAndEquipVoicePack,
} from './data/gamePreferences';
import {
  ACHIEVEMENTS,
  BirdSkins,
  createInitialWorld,
  GameState,
  GameWorldSnapshot,
  medalFromScore,
  PersistentStats,
  VoicePacks,
  WORLD_CONFIG,
} from './model/gameModels';
import { PhysicsEngine, PhysicsEvent } from './physics/physicsEngine';
import { SoundHelper } from './utils/soundHelper';

interface HudSnapshot {
  runScore: number;
  runCoins: number;
  hasShield: boolean;
  slowMoRemaining: number;
}

function triggerHaptic(enabled: boolean, cue: 'flap' | 'pickup' | 'crash'): void {
  if (!enabled || typeof navigator === 'undefined' || !navigator.vibrate) return;
  try {
    if (cue === 'flap') navigator.vibrate(10);
    else if (cue === 'pickup') navigator.vibrate(20);
    else navigator.vibrate([35, 25, 45]);
  } catch {
    // Ignore unsupported vibrate calls
  }
}

export function App() {
  const [stats, setStats] = useState<PersistentStats>(() => loadPersistentStats());
  const [gameState, setGameState] = useState<GameState>(GameState.START);
  const [hud, setHud] = useState<HudSnapshot>({
    runScore: 0,
    runCoins: 0,
    hasShield: false,
    slowMoRemaining: 0,
  });
  const [gameOverWorld, setGameOverWorld] = useState<GameWorldSnapshot | null>(null);
  const [showAviary, setShowAviary] = useState(false);
  const [showMissions, setShowMissions] = useState(false);
  const [rewardClaimedThisRun, setRewardClaimedThisRun] = useState(false);

  const canvasRef = useRef<HTMLCanvasElement | null>(null);
  const containerRef = useRef<HTMLDivElement | null>(null);
  const engineRef = useRef<PhysicsEngine>(new PhysicsEngine());
  const worldRef = useRef<GameWorldSnapshot>(createInitialWorld());
  const gameStateRef = useRef<GameState>(GameState.START);
  const statsRef = useRef<PersistentStats>(stats);
  const shieldSavedThisRunRef = useRef(false);
  const imageCacheRef = useRef<Map<string, HTMLImageElement>>(new Map());
  const [equippedImage, setEquippedImage] = useState<HTMLImageElement | null>(null);

  const equippedSkin = BirdSkins.byId(stats.selectedSkinId);

  useEffect(() => {
    statsRef.current = stats;
    SoundHelper.setSoundEnabled(stats.isSoundEnabled);
    SoundHelper.setActiveVoicePack(stats.selectedVoicePackId);
  }, [stats]);

  useEffect(() => {
    gameStateRef.current = gameState;
  }, [gameState]);

  useEffect(() => {
    SoundHelper.init();
  }, []);

  // Load & cache character image whenever equipped skin changes
  useEffect(() => {
    const src = equippedSkin.imageSrc;
    const cached = imageCacheRef.current.get(src);
    if (cached && cached.complete) {
      setEquippedImage(cached);
      return;
    }
    const img = new Image();
    img.src = src;
    img.onload = () => {
      imageCacheRef.current.set(src, img);
      setEquippedImage(img);
    };
    imageCacheRef.current.set(src, img);
    setEquippedImage(img);
  }, [equippedSkin.imageSrc]);

  const syncHudFromWorld = useCallback((w: GameWorldSnapshot) => {
    const roundedSlowMo = Math.floor(w.slowMoRemaining * 10) / 10;
    setHud((prev) => {
      if (
        prev.runScore === w.runScore &&
        prev.runCoins === w.runCoins &&
        prev.hasShield === w.hasShield &&
        prev.slowMoRemaining === roundedSlowMo
      ) {
        return prev;
      }
      return {
        runScore: w.runScore,
        runCoins: w.runCoins,
        hasShield: w.hasShield,
        slowMoRemaining: roundedSlowMo,
      };
    });
  }, []);

  const persistRunAndAchievements = useCallback((runScore: number, runCoins: number) => {
    const medal = medalFromScore(runScore);
    const prevStats = statsRef.current;
    let nextStats = recordRunResult(runScore, runCoins, medal.tierIndex);

    const newTotalCoins = prevStats.totalCoins + runCoins;
    const newTotalPipes = prevStats.totalPipesCleared + runScore;
    const candidates: string[] = ['first_flight'];
    if (runScore >= 10) candidates.push('bronze_wing');
    if (runScore >= 25) candidates.push('silver_ace');
    if (runScore >= 50) candidates.push('gold_legend');
    if (runScore >= 20) candidates.push('night_owl');
    if (newTotalCoins >= 25) candidates.push('coin_hunter');
    if (shieldSavedThisRunRef.current) candidates.push('shield_saver');
    if (newTotalPipes >= 100) candidates.push('sky_veteran');

    const unlockedSet = new Set(prevStats.unlockedAchievementIds);
    for (const achId of candidates) {
      if (!unlockedSet.has(achId)) {
        const def = ACHIEVEMENTS.find((a) => a.id === achId);
        if (def) {
          nextStats = unlockAchievement(def.id, def.rewardCoins);
        }
      }
    }

    setStats(nextStats);
  }, []);

  const performFlap = useCallback(() => {
    const skin = BirdSkins.byId(statsRef.current.selectedSkinId);
    worldRef.current = engineRef.current.applyFlap(worldRef.current, skin);
    SoundHelper.playFlap();
    triggerHaptic(statsRef.current.isHapticsEnabled, 'flap');
  }, []);

  const enterGetReady = useCallback(() => {
    SoundHelper.stopCrash();
    SoundHelper.resetJumpCycle();
    engineRef.current.resetRun();
    shieldSavedThisRunRef.current = false;
    setRewardClaimedThisRun(false);
    setGameOverWorld(null);

    worldRef.current = {
      ...worldRef.current,
      birdY: WORLD_CONFIG.GROUND_Y * 0.46,
      birdVelocity: 0,
      birdRotation: 0,
      squashFactor: 1,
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
      skyProgress: 0,
    };
    syncHudFromWorld(worldRef.current);
    gameStateRef.current = GameState.GET_READY;
    setGameState(GameState.GET_READY);
  }, [syncHudFromWorld]);

  const returnHome = useCallback(() => {
    SoundHelper.stopCrash();
    SoundHelper.resetJumpCycle();
    engineRef.current.resetRun();
    setGameOverWorld(null);

    worldRef.current = {
      ...worldRef.current,
      birdY: WORLD_CONFIG.GROUND_Y * 0.45,
      birdVelocity: 0,
      birdRotation: 0,
      pipes: [],
      coins: [],
      powerUps: [],
      particles: [],
      floatingTexts: [],
      hasShield: false,
      slowMoRemaining: 0,
      screenShake: 0,
      flashAlpha: 0,
      skyProgress: 0,
    };
    syncHudFromWorld(worldRef.current);
    gameStateRef.current = GameState.START;
    setGameState(GameState.START);
  }, [syncHudFromWorld]);

  const pauseGame = useCallback(() => {
    if (gameStateRef.current === GameState.PLAYING) {
      gameStateRef.current = GameState.PAUSED;
      setGameState(GameState.PAUSED);
    }
  }, []);

  const resumeGame = useCallback(() => {
    if (gameStateRef.current === GameState.PAUSED) {
      gameStateRef.current = GameState.PLAYING;
      setGameState(GameState.PLAYING);
    }
  }, []);

  const handleTapInput = useCallback(() => {
    if (showAviary || showMissions) return;
    if (gameStateRef.current === GameState.GET_READY) {
      gameStateRef.current = GameState.PLAYING;
      setGameState(GameState.PLAYING);
      performFlap();
    } else if (gameStateRef.current === GameState.PLAYING) {
      performFlap();
    }
  }, [performFlap, showAviary, showMissions]);

  // Auto-pause if tab goes to background mid-flight
  useEffect(() => {
    const onVisibilityChange = () => {
      if (document.hidden && gameStateRef.current === GameState.PLAYING) {
        pauseGame();
      }
    };
    document.addEventListener('visibilitychange', onVisibilityChange);
    return () => document.removeEventListener('visibilitychange', onVisibilityChange);
  }, [pauseGame]);

  // Keyboard support (Space, ArrowUp, Enter to flap; Escape for back/pause)
  useEffect(() => {
    const onKeyDown = (e: KeyboardEvent) => {
      if (e.repeat) return;
      if (e.code === 'Space' || e.code === 'ArrowUp' || e.code === 'Enter') {
        if (
          !showAviary &&
          !showMissions &&
          (gameStateRef.current === GameState.GET_READY ||
            gameStateRef.current === GameState.PLAYING)
        ) {
          e.preventDefault();
          handleTapInput();
        }
      } else if (e.code === 'Escape') {
        if (showAviary) setShowAviary(false);
        else if (showMissions) setShowMissions(false);
        else if (gameStateRef.current === GameState.PLAYING) pauseGame();
        else if (gameStateRef.current === GameState.PAUSED) resumeGame();
        else if (
          gameStateRef.current === GameState.GET_READY ||
          gameStateRef.current === GameState.GAME_OVER
        ) {
          returnHome();
        }
      }
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, [handleTapInput, pauseGame, resumeGame, returnHome, showAviary, showMissions]);

  // Update viewport aspect ratio on resize
  useEffect(() => {
    const updateSize = () => {
      const el = containerRef.current;
      const canvas = canvasRef.current;
      if (!el || !canvas) return;
      const rect = el.getBoundingClientRect();
      if (rect.width <= 0 || rect.height <= 0) return;

      const dpr = window.devicePixelRatio || 1;
      canvas.width = Math.round(rect.width * dpr);
      canvas.height = Math.round(rect.height * dpr);

      const worldWidth = Math.max(360, WORLD_CONFIG.WORLD_HEIGHT * (rect.width / rect.height));
      const birdX = Math.min(worldWidth * 0.28, 210);
      if (
        worldRef.current.worldWidth !== worldWidth ||
        worldRef.current.birdX !== birdX
      ) {
        worldRef.current = { ...worldRef.current, worldWidth, birdX };
      }
    };

    updateSize();
    const ro = new ResizeObserver(updateSize);
    if (containerRef.current) ro.observe(containerRef.current);
    window.addEventListener('resize', updateSize);
    return () => {
      ro.disconnect();
      window.removeEventListener('resize', updateSize);
    };
  }, []);

  // Main 60fps+ Physics & Canvas Render Loop
  useEffect(() => {
    let rafId = 0;
    let lastTime = 0;

    const loop = (nowMs: number) => {
      if (lastTime === 0) {
        lastTime = nowMs;
      } else {
        const dt = (nowMs - lastTime) / 1000;
        lastTime = nowMs;

        const currentStats = statsRef.current;
        const skin = BirdSkins.byId(currentStats.selectedSkinId);
        const result = engineRef.current.step(
          worldRef.current,
          gameStateRef.current,
          skin,
          currentStats.highScore,
          dt,
        );
        worldRef.current = result.world;

        for (const ev of result.events) {
          switch (ev) {
            case PhysicsEvent.SCORED:
              SoundHelper.playScore();
              break;
            case PhysicsEvent.COIN_PICKUP:
              SoundHelper.playCoin();
              triggerHaptic(currentStats.isHapticsEnabled, 'pickup');
              break;
            case PhysicsEvent.POWER_UP_PICKUP:
              SoundHelper.playPowerUp();
              triggerHaptic(currentStats.isHapticsEnabled, 'pickup');
              break;
            case PhysicsEvent.SHIELD_SAVED:
              shieldSavedThisRunRef.current = true;
              SoundHelper.playShieldBreak();
              triggerHaptic(currentStats.isHapticsEnabled, 'crash');
              break;
            case PhysicsEvent.CRASHED:
              SoundHelper.playCrash();
              triggerHaptic(currentStats.isHapticsEnabled, 'crash');
              break;
            case PhysicsEvent.NEW_BEST:
              if (!result.crashed) {
                SoundHelper.playMedal();
              }
              break;
          }
        }

        if (result.crashed) {
          setRewardClaimedThisRun(false);
          setGameOverWorld(result.world);
          gameStateRef.current = GameState.GAME_OVER;
          setGameState(GameState.GAME_OVER);
          AdManager.recordGameOver();
          persistRunAndAchievements(result.world.runScore, result.world.runCoins);
        } else if (
          gameStateRef.current === GameState.PLAYING ||
          gameStateRef.current === GameState.GET_READY
        ) {
          syncHudFromWorld(result.world);
        }
      }

      const canvas = canvasRef.current;
      if (canvas) {
        const ctx = canvas.getContext('2d');
        if (ctx) {
          const skin = BirdSkins.byId(statsRef.current.selectedSkinId);
          const img = imageCacheRef.current.get(skin.imageSrc) ?? null;
          renderGameWorld(
            ctx,
            canvas.width,
            canvas.height,
            worldRef.current,
            skin,
            gameStateRef.current,
            img,
          );
        }
      }

      rafId = requestAnimationFrame(loop);
    };

    rafId = requestAnimationFrame(loop);
    return () => cancelAnimationFrame(rafId);
  }, [persistRunAndAchievements, syncHudFromWorld]);

  const handleToggleSound = () => {
    const next = !stats.isSoundEnabled;
    SoundHelper.setSoundEnabled(next);
    setStats(setSoundEnabledPref(next));
  };

  const handleToggleHaptics = () => {
    const next = !stats.isHapticsEnabled;
    setStats(setHapticsEnabledPref(next));
  };

  const handleGrantRunRewardCoins = () => {
    if (rewardClaimedThisRun) return;
    setRewardClaimedThisRun(true);
    SoundHelper.playMedal();
    setStats(addBonusCoins(25));
  };

  const handleGrantShopRewardCoins = () => {
    SoundHelper.playMedal();
    setStats(addBonusCoins(25));
  };

  const handleSelectOrPurchaseSkin = (skinId: string) => {
    const unlocked = new Set(stats.unlockedSkinIds);
    if (unlocked.has(skinId)) {
      setStats(equipSkin(skinId));
      SoundHelper.playCoin();
    } else if (BirdSkins.canPurchase(skinId, unlocked, stats.totalCoins)) {
      const res = unlockAndEquipSkin(skinId);
      setStats(res.stats);
      if (res.success) SoundHelper.playMedal();
    }
  };

  const handleSelectOrPurchaseVoicePack = (packId: string) => {
    const unlocked = new Set(stats.unlockedVoicePackIds);
    if (unlocked.has(packId)) {
      setStats(equipVoicePack(packId));
      SoundHelper.setActiveVoicePack(packId);
      SoundHelper.playCoin();
    } else if (VoicePacks.canPurchase(packId, unlocked, stats.totalCoins)) {
      const res = unlockAndEquipVoicePack(packId);
      setStats(res.stats);
      if (res.success) {
        SoundHelper.setActiveVoicePack(packId);
        SoundHelper.playMedal();
      }
    }
  };

  return (
    <div
      ref={containerRef}
      data-testid="game_screen_root"
      className="relative h-full w-full overflow-hidden bg-[#102027]"
    >
      <canvas
        ref={canvasRef}
        onPointerDown={handleTapInput}
        className="block h-full w-full cursor-pointer touch-none"
      />

      {gameState === GameState.GET_READY && (
        <>
          <InGameHud
            runCoins={hud.runCoins}
            runScore={hud.runScore}
            hasShield={hud.hasShield}
            slowMoRemaining={hud.slowMoRemaining}
            isSoundEnabled={stats.isSoundEnabled}
            onToggleSound={handleToggleSound}
            onPause={returnHome}
          />
          <GetReadyOverlay />
        </>
      )}

      {gameState === GameState.PLAYING && (
        <InGameHud
          runCoins={hud.runCoins}
          runScore={hud.runScore}
          hasShield={hud.hasShield}
          slowMoRemaining={hud.slowMoRemaining}
          isSoundEnabled={stats.isSoundEnabled}
          onToggleSound={handleToggleSound}
          onPause={pauseGame}
        />
      )}

      {gameState === GameState.PAUSED && (
        <>
          <InGameHud
            runCoins={hud.runCoins}
            runScore={hud.runScore}
            hasShield={hud.hasShield}
            slowMoRemaining={hud.slowMoRemaining}
            isSoundEnabled={stats.isSoundEnabled}
            onToggleSound={handleToggleSound}
            onPause={resumeGame}
          />
          <PauseOverlay
            isSoundEnabled={stats.isSoundEnabled}
            isHapticsEnabled={stats.isHapticsEnabled}
            onToggleSound={handleToggleSound}
            onToggleHaptics={handleToggleHaptics}
            onResume={resumeGame}
            onRestart={enterGetReady}
            onHome={returnHome}
          />
        </>
      )}

      {gameState === GameState.START && (
        <StartMenuOverlay
          stats={stats}
          equippedSkin={equippedSkin}
          playerImage={equippedImage}
          onPlayClick={() => {
            if (gameStateRef.current === GameState.START) enterGetReady();
          }}
          onOpenAviary={() => setShowAviary(true)}
          onOpenMissions={() => setShowMissions(true)}
          onToggleSound={handleToggleSound}
        />
      )}

      {gameState === GameState.GAME_OVER && (
        <GameOverOverlay
          world={gameOverWorld ?? worldRef.current}
          stats={stats}
          isRewardedAdReady={AdManager.isRewardedReady()}
          isRewardClaimed={rewardClaimedThisRun}
          onWatchRewardedAd={handleGrantRunRewardCoins}
          onRestart={() => {
            if (gameStateRef.current === GameState.GAME_OVER) {
              AdManager.showInterstitialIfDue(() => enterGetReady());
            }
          }}
          onOpenAviary={() => setShowAviary(true)}
          onHome={() => {
            if (gameStateRef.current === GameState.GAME_OVER) {
              AdManager.showInterstitialIfDue(() => returnHome());
            }
          }}
        />
      )}

      {showAviary && (
        <AviaryShopDialog
          stats={stats}
          isRewardedAdReady={AdManager.isRewardedReady()}
          onWatchRewardedAd={handleGrantShopRewardCoins}
          onSelectOrPurchaseSkin={handleSelectOrPurchaseSkin}
          onSelectOrPurchaseVoicePack={handleSelectOrPurchaseVoicePack}
          onDismiss={() => setShowAviary(false)}
        />
      )}

      {showMissions && (
        <MissionsDialog stats={stats} onDismiss={() => setShowMissions(false)} />
      )}
    </div>
  );
}

export default App;
