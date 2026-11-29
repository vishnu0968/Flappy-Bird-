import React, { useEffect, useRef, useState } from 'react';
import {
  Coins,
  Gauge,
  Hand,
  Home,
  Palette,
  Pause,
  Play,
  PlayCircle,
  RotateCcw,
  Share2,
  Shield,
  Smartphone,
  Trophy,
  Volume2,
  VolumeX,
} from 'lucide-react';
import { drawBirdCharacter } from '../canvas/gameWorldRenderer';
import {
  BirdSkin,
  GameWorldSnapshot,
  medalFromScore,
  PersistentStats,
  THEME_COLORS,
} from '../model/gameModels';
import {
  ArcadeButton,
  CoinIconBadge,
  MedalBadge,
  OutlinedArcadeText,
  StatPill,
} from './ArcadeComponents';

interface InGameHudProps {
  runCoins: number;
  runScore: number;
  hasShield: boolean;
  slowMoRemaining: number;
  isSoundEnabled: boolean;
  onToggleSound: () => void;
  onPause: () => void;
}

export const InGameHud: React.FC<InGameHudProps> = ({
  runCoins,
  runScore,
  hasShield,
  slowMoRemaining,
  isSoundEnabled,
  onToggleSound,
  onPause,
}) => {
  return (
    <div className="pointer-events-none absolute inset-0 z-10 flex flex-col justify-between px-4 py-3 sm:px-6 sm:py-4">
      <div className="relative flex w-full items-start justify-between">
        {/* Left: Run Coin Counter + Active PowerUp Badges */}
        <div className="flex flex-col items-start gap-2">
          <div className="flex items-center rounded-full border-[1.5px] border-white/35 bg-black/42 px-3 py-1.5">
            <CoinIconBadge size={18} />
            <span
              data-testid="hud_coins_text"
              className="font-fredoka ml-1.5 text-[16px] font-bold text-white tabular-nums"
            >
              {runCoins}
            </span>
          </div>

          {hasShield && (
            <div className="flex items-center rounded-full border-[1.5px] border-[#00E5FF] bg-[#00E5FF]/25 px-2.5 py-1">
              <Shield className="h-3.5 w-3.5 text-[#00E5FF]" />
              <span className="font-nunito ml-1 text-[11px] font-bold text-white">SHIELD</span>
            </div>
          )}

          {slowMoRemaining > 0 && (
            <div className="flex items-center rounded-full border-[1.5px] border-[#B388FF] bg-[#7C4DFF]/35 px-2.5 py-1">
              <Gauge className="h-3.5 w-3.5 text-white" />
              <span className="font-nunito ml-1 text-[11px] font-bold text-white tabular-nums">
                {slowMoRemaining.toFixed(1)}s
              </span>
            </div>
          )}
        </div>

        {/* Center: Large Outlined Score */}
        <div className="pointer-events-none absolute left-1/2 top-1 -translate-x-1/2">
          <OutlinedArcadeText
            text={`${runScore}`}
            fontSize={56}
            strokeWidth={7}
            testId="score_text"
          />
        </div>

        {/* Right: Mute + Pause buttons (>= 48px touch target) */}
        <div className="pointer-events-auto flex items-center gap-2">
          <button
            type="button"
            onClick={(e) => {
              e.stopPropagation();
              onToggleSound();
            }}
            aria-label="Toggle sound effects"
            data-testid="mute_button"
            className="flex h-12 w-12 cursor-pointer items-center justify-center rounded-full border-[1.5px] border-white/35 bg-black/40 text-white transition hover:bg-black/55 active:scale-95"
          >
            {isSoundEnabled ? <Volume2 className="h-5 w-5" /> : <VolumeX className="h-5 w-5" />}
          </button>
          <button
            type="button"
            onClick={(e) => {
              e.stopPropagation();
              onPause();
            }}
            aria-label="Pause game"
            data-testid="pause_button"
            className="flex h-12 w-12 cursor-pointer items-center justify-center rounded-full border-[1.5px] border-white/35 bg-black/40 text-white transition hover:bg-black/55 active:scale-95"
          >
            <Pause className="h-5 w-5" />
          </button>
        </div>
      </div>
    </div>
  );
};

export const GetReadyOverlay: React.FC = () => {
  return (
    <div className="pointer-events-none absolute inset-0 z-10 flex flex-col items-center justify-between px-6 py-16">
      <div className="mt-10">
        <OutlinedArcadeText
          text="GET READY!"
          fontSize={38}
          fillColor={THEME_COLORS.ArcadeGold}
          outlineColor="#4E342E"
          strokeWidth={6}
        />
      </div>

      <div className="animate-ready-pulse mb-20 flex items-center rounded-full border-2 border-white/65 bg-black/45 px-5 py-3">
        <Hand className="h-6 w-6 text-[#FFC107]" />
        <span className="font-fredoka ml-2.5 text-[18px] font-bold text-white">
          TAP ANYWHERE TO FLAP
        </span>
      </div>
    </div>
  );
};

interface StartMenuOverlayProps {
  stats: PersistentStats;
  equippedSkin: BirdSkin;
  playerImage: HTMLImageElement | null;
  onPlayClick: () => void;
  onOpenAviary: () => void;
  onOpenMissions: () => void;
  onToggleSound: () => void;
}

export const StartMenuOverlay: React.FC<StartMenuOverlayProps> = ({
  stats,
  equippedSkin,
  playerImage,
  onPlayClick,
  onOpenAviary,
  onOpenMissions,
  onToggleSound,
}) => {
  const previewCanvasRef = useRef<HTMLCanvasElement | null>(null);

  useEffect(() => {
    const canvas = previewCanvasRef.current;
    if (!canvas) return;
    let rafId = 0;
    const startMs = performance.now();

    const draw = (now: number) => {
      const dpr = window.devicePixelRatio || 1;
      const rect = canvas.getBoundingClientRect();
      const targetW = Math.max(1, Math.round(rect.width * dpr));
      const targetH = Math.max(1, Math.round(rect.height * dpr));
      if (canvas.width !== targetW || canvas.height !== targetH) {
        canvas.width = targetW;
        canvas.height = targetH;
      }

      const ctx = canvas.getContext('2d');
      if (ctx) {
        const w = rect.width;
        const h = rect.height;
        ctx.save();
        ctx.scale(dpr, dpr);

        const skyGrad = ctx.createLinearGradient(0, 0, 0, h);
        skyGrad.addColorStop(0, '#1E88E5');
        skyGrad.addColorStop(1, '#81D4FA');
        ctx.fillStyle = skyGrad;
        ctx.fillRect(0, 0, w, h);

        // Mini clouds
        ctx.fillStyle = 'rgba(255, 255, 255, 0.75)';
        ctx.beginPath();
        ctx.arc(w * 0.2, h * 0.28, 16, 0, Math.PI * 2);
        ctx.arc(w * 0.25, h * 0.32, 12, 0, Math.PI * 2);
        ctx.arc(w * 0.8, h * 0.26, 17, 0, Math.PI * 2);
        ctx.arc(w * 0.75, h * 0.3, 12, 0, Math.PI * 2);
        ctx.fill();

        // Mini grass strip
        ctx.fillStyle = '#66BB6A';
        ctx.fillRect(0, h * 0.84, w, h * 0.16);

        const elapsedSec = (now - startMs) / 1000;
        const idlePhase = ((elapsedSec % 1.7) / 1.7) * Math.PI * 2;
        const bobOffset = Math.sin(idlePhase) * 6;

        drawBirdCharacter(ctx, {
          centerX: w * 0.5,
          centerY: h * 0.46 + bobOffset,
          radius: Math.min(w, h) * 0.25,
          skin: equippedSkin,
          playerImage,
          rotation: -6,
        });

        ctx.restore();
      }
      rafId = requestAnimationFrame(draw);
    };

    rafId = requestAnimationFrame(draw);
    return () => cancelAnimationFrame(rafId);
  }, [equippedSkin, playerImage]);

  return (
    <div className="animate-overlay-in absolute inset-0 z-20 flex flex-col justify-between bg-black/25 p-5">
      {/* Top Bar: Stats + Mute */}
      <div className="flex w-full items-center justify-between">
        <div className="flex items-center gap-2">
          <StatPill
            label="BEST"
            value={`${stats.highScore}`}
            icon={<Trophy className="h-[18px] w-[18px] text-[#FFC107]" />}
          />
          <StatPill
            label="COINS"
            value={`${stats.totalCoins}`}
            icon={<Coins className="h-[18px] w-[18px] text-[#FFC107]" />}
          />
        </div>

        <button
          type="button"
          onClick={onToggleSound}
          aria-label="Toggle sound effects"
          data-testid="start_mute_button"
          className="flex h-12 w-12 cursor-pointer items-center justify-center rounded-full border-[1.5px] border-white/40 bg-black/40 text-white transition hover:bg-black/55 active:scale-95"
        >
          {stats.isSoundEnabled ? (
            <Volume2 className="h-5 w-5" />
          ) : (
            <VolumeX className="h-5 w-5" />
          )}
        </button>
      </div>

      {/* Center Hero Menu Card */}
      <div className="my-auto flex w-full justify-center pb-4">
        <div
          className="animate-card-pop max-h-[82vh] w-full max-w-[460px] overflow-y-auto rounded-[28px] border-[3px] border-[#8D6E63] bg-[#FFF8E1]/95 p-5 shadow-2xl"
        >
          <div className="flex flex-col items-center">
            <div className="flex items-center gap-2">
              <OutlinedArcadeText
                text="BIRDY"
                fontSize={38}
                fillColor={THEME_COLORS.ArcadeOrange}
                outlineColor="#4E342E"
                strokeWidth={6}
              />
              <OutlinedArcadeText
                text="BIRD"
                fontSize={38}
                fillColor={THEME_COLORS.ArcadeGold}
                outlineColor="#4E342E"
                strokeWidth={6}
              />
            </div>

            {/* Live Animated Hero Showcase */}
            <div className="mt-2.5 h-[165px] w-full overflow-hidden rounded-[18px] border-2 border-[#8D6E63]/70">
              <canvas
                ref={previewCanvasRef}
                aria-label="Birdy Bird flying through clouds and pipes"
                className="h-full w-full"
              />
            </div>

            <p className="font-nunito mt-3 text-center text-[14px] font-bold text-[#263238]/80">
              Tap, dodge, collect coins &amp; rule the skies!
            </p>

            <div className="mt-4 w-full">
              <ArcadeButton
                text="PLAY"
                onClick={onPlayClick}
                containerColor={THEME_COLORS.ArcadeGreen}
                shadowColor={THEME_COLORS.ArcadeGreenDark}
                icon={<Play className="h-6 w-6 fill-current" />}
                fontSize={24}
                className="w-full"
                testId="start_button"
              />
            </div>

            <div className="mt-3 grid w-full grid-cols-2 gap-2.5">
              <ArcadeButton
                text="SHOP"
                onClick={onOpenAviary}
                containerColor={THEME_COLORS.ArcadeOrange}
                shadowColor="#BF360C"
                icon={<Palette className="h-5 w-5" />}
                fontSize={16}
                className="w-full"
                testId="aviary_button"
              />
              <ArcadeButton
                text="MISSIONS"
                onClick={onOpenMissions}
                containerColor="#0288D1"
                shadowColor="#01579B"
                icon={<Trophy className="h-5 w-5" />}
                fontSize={16}
                className="w-full"
                testId="missions_button"
              />
            </div>
          </div>
        </div>
      </div>

      <div className="h-1" />
    </div>
  );
};

interface PauseOverlayProps {
  isSoundEnabled: boolean;
  isHapticsEnabled: boolean;
  onToggleSound: () => void;
  onToggleHaptics: () => void;
  onResume: () => void;
  onRestart: () => void;
  onHome: () => void;
}

export const PauseOverlay: React.FC<PauseOverlayProps> = ({
  isSoundEnabled,
  isHapticsEnabled,
  onToggleSound,
  onToggleHaptics,
  onResume,
  onRestart,
  onHome,
}) => {
  return (
    <div className="animate-overlay-in absolute inset-0 z-30 flex items-center justify-center bg-black/55 p-6">
      <div className="animate-card-pop w-full max-w-[420px] rounded-[26px] border-[3px] border-[#8D6E63] bg-[#FFF8E1] p-6 shadow-2xl">
        <div className="flex flex-col items-center">
          <OutlinedArcadeText
            text="PAUSED"
            fontSize={32}
            fillColor={THEME_COLORS.ArcadeOrange}
            outlineColor="#4E342E"
            strokeWidth={6}
          />

          <div className="mt-5 flex w-full flex-col gap-3">
            <label className="flex cursor-pointer items-center justify-between">
              <span className="flex items-center font-nunito text-[17px] font-bold text-[#263238]">
                <Volume2 className="mr-2 h-5 w-5" />
                Sound FX
              </span>
              <input
                type="checkbox"
                checked={isSoundEnabled}
                onChange={onToggleSound}
                className="sr-only"
              />
              <span
                className={`relative inline-flex h-7 w-12 items-center rounded-full transition-colors ${
                  isSoundEnabled ? 'bg-[#43A047]' : 'bg-[#B0BEC5]'
                }`}
              >
                <span
                  className={`inline-block h-5 w-5 transform rounded-full bg-white shadow transition-transform ${
                    isSoundEnabled ? 'translate-x-6' : 'translate-x-1'
                  }`}
                />
              </span>
            </label>

            <label className="flex cursor-pointer items-center justify-between">
              <span className="flex items-center font-nunito text-[17px] font-bold text-[#263238]">
                <Smartphone className="mr-2 h-5 w-5" />
                Haptics
              </span>
              <input
                type="checkbox"
                checked={isHapticsEnabled}
                onChange={onToggleHaptics}
                className="sr-only"
              />
              <span
                className={`relative inline-flex h-7 w-12 items-center rounded-full transition-colors ${
                  isHapticsEnabled ? 'bg-[#43A047]' : 'bg-[#B0BEC5]'
                }`}
              >
                <span
                  className={`inline-block h-5 w-5 transform rounded-full bg-white shadow transition-transform ${
                    isHapticsEnabled ? 'translate-x-6' : 'translate-x-1'
                  }`}
                />
              </span>
            </label>
          </div>

          <div className="mt-6 w-full">
            <ArcadeButton
              text="RESUME"
              onClick={onResume}
              containerColor={THEME_COLORS.ArcadeGreen}
              shadowColor={THEME_COLORS.ArcadeGreenDark}
              icon={<Play className="h-5 w-5 fill-current" />}
              className="w-full"
              testId="resume_button"
            />
          </div>

          <div className="mt-2.5 grid w-full grid-cols-2 gap-2.5">
            <ArcadeButton
              text="RESTART"
              onClick={onRestart}
              containerColor={THEME_COLORS.ArcadeOrange}
              shadowColor="#BF360C"
              icon={<RotateCcw className="h-4 w-4" />}
              fontSize={15}
              className="w-full"
            />
            <ArcadeButton
              text="HOME"
              onClick={onHome}
              containerColor="#607D8B"
              shadowColor="#37474F"
              icon={<Home className="h-4 w-4" />}
              fontSize={15}
              className="w-full"
            />
          </div>
        </div>
      </div>
    </div>
  );
};

interface GameOverOverlayProps {
  world: GameWorldSnapshot;
  stats: PersistentStats;
  isRewardedAdReady: boolean;
  isRewardClaimed: boolean;
  onWatchRewardedAd: () => void;
  onRestart: () => void;
  onOpenAviary: () => void;
  onHome: () => void;
}

export const GameOverOverlay: React.FC<GameOverOverlayProps> = ({
  world,
  stats,
  isRewardedAdReady,
  isRewardClaimed,
  onWatchRewardedAd,
  onRestart,
  onOpenAviary,
  onHome,
}) => {
  const [animatedScore, setAnimatedScore] = useState(0);
  const [shareFeedback, setShareFeedback] = useState<string | null>(null);

  useEffect(() => {
    const target = world.runScore;
    if (target <= 0) {
      setAnimatedScore(0);
      return;
    }
    const start = performance.now();
    const duration = 650;
    let raf = 0;

    const tick = (now: number) => {
      const progress = Math.min(1, (now - start) / duration);
      // FastOutSlowIn approximation
      const eased = 1 - Math.pow(1 - progress, 3);
      setAnimatedScore(Math.round(target * eased));
      if (progress < 1) {
        raf = requestAnimationFrame(tick);
      }
    };
    raf = requestAnimationFrame(tick);
    return () => cancelAnimationFrame(raf);
  }, [world.runScore]);

  const displayBest = Math.max(stats.highScore, world.runScore);
  const medal = medalFromScore(world.runScore);

  const handleShare = async () => {
    const shareText = `I just scored ${world.runScore} in Birdy Bird! Can you beat my high score of ${displayBest}?`;
    if (navigator.share) {
      try {
        await navigator.share({
          title: 'Birdy Bird',
          text: shareText,
        });
        return;
      } catch {
        // User cancelled or share failed; fall through to clipboard
      }
    }
    try {
      await navigator.clipboard.writeText(shareText);
      setShareFeedback('Score copied to clipboard!');
      setTimeout(() => setShareFeedback(null), 2200);
    } catch {
      setShareFeedback(shareText);
      setTimeout(() => setShareFeedback(null), 3000);
    }
  };

  return (
    <div className="animate-overlay-in absolute inset-0 z-20 flex items-center justify-center bg-black/55 p-5">
      <div className="flex max-h-[92vh] w-full max-w-[460px] flex-col items-center overflow-y-auto py-2">
        <div className="animate-card-pop">
          <OutlinedArcadeText
            text="GAME OVER"
            fontSize={40}
            fillColor="#FF7043"
            outlineColor="#4A148C"
            strokeWidth={6}
          />
        </div>

        <div className="animate-card-pop mt-3.5 w-full">
          {/* Scoreboard Card */}
          <div className="w-full rounded-[24px] border-[3px] border-[#8D6E63] bg-[#FFF8E1] p-5 shadow-2xl">
            <div className="flex items-center justify-between">
              {/* Medal Showcase */}
              <div className="flex flex-1 flex-col items-center">
                <span className="font-nunito text-[11px] font-bold tracking-wider text-[#8D6E63]">
                  MEDAL
                </span>
                <div className="my-1.5">
                  <MedalBadge medalTier={medal} size={72} />
                </div>
                <span className="font-fredoka text-[14px] font-bold text-[#263238]">
                  {medal.label}
                </span>
              </div>

              {/* Score & Best */}
              <div className="flex flex-[1.2] flex-col items-end">
                <span className="font-nunito text-[11px] font-bold tracking-wider text-[#8D6E63]">
                  SCORE
                </span>
                <span
                  data-testid="final_score_text"
                  className="font-fredoka text-[36px] font-bold leading-none text-[#263238] tabular-nums"
                >
                  {animatedScore}
                </span>

                <div className="mt-2.5 flex items-center">
                  {world.isNewBest && world.runScore > 0 && (
                    <span className="mr-1.5 rounded-md bg-[#D32F2F] px-1.5 py-0.5 text-[10px] font-bold text-white">
                      NEW BEST!
                    </span>
                  )}
                  <span className="font-nunito text-[11px] font-bold tracking-wider text-[#8D6E63]">
                    BEST
                  </span>
                </div>
                <span
                  data-testid="high_score_text"
                  className="font-fredoka text-[28px] font-bold leading-none text-[#FF6D00] tabular-nums"
                >
                  {displayBest}
                </span>
              </div>
            </div>

            {/* Coins earned strip */}
            <div className="mt-3.5 flex items-center justify-between rounded-[14px] border-[1.5px] border-[#FFCA28] bg-[#FFECB3] px-3.5 py-2.5">
              <div className="flex items-center">
                <CoinIconBadge size={20} />
                <span className="font-fredoka ml-2 font-bold text-[#263238] tabular-nums">
                  Run Coins: +{world.runCoins}
                </span>
              </div>
              <span className="font-nunito text-[14px] font-bold text-[#795548] tabular-nums">
                Total: {stats.totalCoins}
              </span>
            </div>
          </div>

          {/* Primary Play Again CTA */}
          <div className="mt-4 w-full">
            <ArcadeButton
              text="PLAY AGAIN"
              onClick={onRestart}
              containerColor={THEME_COLORS.ArcadeGreen}
              shadowColor={THEME_COLORS.ArcadeGreenDark}
              icon={<RotateCcw className="h-5 w-5" />}
              fontSize={22}
              className="w-full"
              testId="restart_button"
            />
          </div>

          {/* Rewarded Ad CTA */}
          <div className="mt-2.5 w-full">
            <ArcadeButton
              text={
                isRewardClaimed
                  ? '+25 COINS CLAIMED!'
                  : isRewardedAdReady
                    ? 'WATCH AD (+25 COINS)'
                    : 'LOADING AD…'
              }
              onClick={onWatchRewardedAd}
              containerColor={THEME_COLORS.ArcadeGold}
              shadowColor="#F57F17"
              contentColor={THEME_COLORS.DarkInk}
              icon={<PlayCircle className="h-5 w-5" />}
              fontSize={16}
              enabled={isRewardedAdReady && !isRewardClaimed}
              className="w-full"
              testId="rewarded_ad_button"
            />
          </div>

          {/* Secondary Action Row */}
          <div className="mt-2.5 grid w-full grid-cols-3 gap-2">
            <ArcadeButton
              text="SHOP"
              onClick={onOpenAviary}
              containerColor={THEME_COLORS.ArcadeOrange}
              shadowColor="#BF360C"
              icon={<Palette className="h-4 w-4" />}
              fontSize={14}
              className="w-full"
            />
            <ArcadeButton
              text="SHARE"
              onClick={() => void handleShare()}
              containerColor="#0288D1"
              shadowColor="#01579B"
              icon={<Share2 className="h-4 w-4" />}
              fontSize={14}
              className="w-full"
              testId="share_button"
            />
            <ArcadeButton
              text="HOME"
              onClick={onHome}
              containerColor="#607D8B"
              shadowColor="#37474F"
              icon={<Home className="h-4 w-4" />}
              fontSize={14}
              className="w-full"
            />
          </div>

          {shareFeedback && (
            <div className="mt-2 rounded-xl bg-black/75 px-3 py-1.5 text-center text-xs font-bold text-white">
              {shareFeedback}
            </div>
          )}
        </div>
      </div>
    </div>
  );
};
