import React, { useState } from 'react';
import { AudioWaveform, CheckCircle2, Lock, PlayCircle, Volume2, X } from 'lucide-react';
import {
  ACHIEVEMENTS,
  BirdSkin,
  BirdSkins,
  medalFromTierIndex,
  PersistentStats,
  THEME_COLORS,
  VoicePack,
  VoicePacks,
} from '../model/gameModels';
import { ArcadeButton, CoinIconBadge, OutlinedArcadeText } from './ArcadeComponents';

interface AviaryShopDialogProps {
  stats: PersistentStats;
  isRewardedAdReady: boolean;
  onWatchRewardedAd: () => void;
  onSelectOrPurchaseSkin: (skinId: string) => void;
  onSelectOrPurchaseVoicePack: (packId: string) => void;
  onDismiss: () => void;
}

export const AviaryShopDialog: React.FC<AviaryShopDialogProps> = ({
  stats,
  isRewardedAdReady,
  onWatchRewardedAd,
  onSelectOrPurchaseSkin,
  onSelectOrPurchaseVoicePack,
  onDismiss,
}) => {
  const [selectedTab, setSelectedTab] = useState<0 | 1>(0);
  const unlockedSkins = new Set(stats.unlockedSkinIds);
  const unlockedVoices = new Set(stats.unlockedVoicePackIds);

  return (
    <div
      className="animate-overlay-in fixed inset-0 z-40 flex items-center justify-center bg-black/60 p-4"
      onClick={onDismiss}
    >
      <div
        className="animate-card-pop flex max-h-[85vh] w-full max-w-[460px] flex-col rounded-[26px] border-[3px] border-[#8D6E63] bg-[#FFF8E1] p-4 shadow-2xl"
        onClick={(e) => e.stopPropagation()}
      >
        {/* Header */}
        <div className="flex items-center justify-between">
          <OutlinedArcadeText
            text="REWARDS SHOP"
            fontSize={23}
            fillColor={THEME_COLORS.ArcadeOrange}
            outlineColor="#4E342E"
            strokeWidth={5}
          />
          <div className="flex items-center gap-1.5">
            <div className="flex items-center rounded-full border-[1.5px] border-[#FFC107] bg-[#FFECB3] px-2.5 py-1">
              <CoinIconBadge size={16} />
              <span className="font-fredoka ml-1.5 font-bold text-[#263238] tabular-nums">
                {stats.totalCoins}
              </span>
            </div>
            <button
              type="button"
              onClick={onDismiss}
              aria-label="Close"
              className="flex h-11 w-11 cursor-pointer items-center justify-center rounded-full text-[#263238] transition hover:bg-black/5"
            >
              <X className="h-6 w-6" />
            </button>
          </div>
        </div>

        {/* Segmented Tabs */}
        <div className="mt-2 grid grid-cols-2 gap-1.5 rounded-[14px] border-[1.5px] border-[#D7CCC8] bg-[#EFEBE9] p-1">
          <button
            type="button"
            onClick={() => setSelectedTab(0)}
            data-testid="shop_tab_characters"
            className={`font-fredoka min-h-[44px] cursor-pointer rounded-[10px] px-2 py-2 text-[13px] font-bold transition-colors ${
              selectedTab === 0
                ? 'bg-[#FF6D00] text-white'
                : 'bg-transparent text-[#263238] hover:bg-black/5'
            }`}
          >
            Characters (1–7)
          </button>
          <button
            type="button"
            onClick={() => setSelectedTab(1)}
            data-testid="shop_tab_voices"
            className={`font-fredoka min-h-[44px] cursor-pointer rounded-[10px] px-2 py-2 text-[13px] font-bold transition-colors ${
              selectedTab === 1
                ? 'bg-[#FF6D00] text-white'
                : 'bg-transparent text-[#263238] hover:bg-black/5'
            }`}
          >
            Voices (1–10)
          </button>
        </div>

        <p className="font-nunito mt-2 text-[12px] font-bold text-[#6D4C41]">
          {selectedTab === 0
            ? 'Buy #1 to #7 in order to reveal each bird!'
            : 'Buy Voice #1 to #10 in order (Jump + Out voices)!'}
        </p>

        <div className="mt-2 w-full">
          <ArcadeButton
            text={isRewardedAdReady ? 'FREE +25 COINS' : 'LOADING AD…'}
            onClick={onWatchRewardedAd}
            containerColor={THEME_COLORS.ArcadeGold}
            shadowColor="#F57F17"
            contentColor={THEME_COLORS.DarkInk}
            icon={<PlayCircle className="h-5 w-5" />}
            fontSize={15}
            enabled={isRewardedAdReady}
            className="w-full"
            testId="shop_rewarded_ad_button"
          />
        </div>

        {/* Scrollable List */}
        <div className="mt-2.5 flex flex-1 flex-col gap-2.5 overflow-y-auto pr-0.5">
          {selectedTab === 0
            ? BirdSkins.all.map((skin) => (
                <SkinShopRow
                  key={skin.id}
                  skin={skin}
                  isUnlocked={unlockedSkins.has(skin.id)}
                  isEquipped={skin.id === stats.selectedSkinId}
                  isPrerequisiteMet={BirdSkins.isPrerequisiteMet(skin.id, unlockedSkins)}
                  canAfford={stats.totalCoins >= skin.cost}
                  onAction={() => onSelectOrPurchaseSkin(skin.id)}
                />
              ))
            : VoicePacks.all.map((pack) => (
                <VoicePackShopRow
                  key={pack.id}
                  pack={pack}
                  isUnlocked={unlockedVoices.has(pack.id)}
                  isEquipped={pack.id === stats.selectedVoicePackId}
                  isPrerequisiteMet={VoicePacks.isPrerequisiteMet(pack.id, unlockedVoices)}
                  canAfford={stats.totalCoins >= pack.cost}
                  onAction={() => onSelectOrPurchaseVoicePack(pack.id)}
                />
              ))}
        </div>
      </div>
    </div>
  );
};

interface SkinShopRowProps {
  skin: BirdSkin;
  isUnlocked: boolean;
  isEquipped: boolean;
  isPrerequisiteMet: boolean;
  canAfford: boolean;
  onAction: () => void;
}

const SkinShopRow: React.FC<SkinShopRowProps> = ({
  skin,
  isUnlocked,
  isEquipped,
  isPrerequisiteMet,
  canAfford,
  onAction,
}) => {
  const borderColor = isEquipped
    ? THEME_COLORS.ArcadeGreen
    : isUnlocked
      ? '#90CAF9'
      : isPrerequisiteMet
        ? 'rgba(255, 109, 0, 0.7)'
        : '#D7CCC8';

  return (
    <div
      className="flex items-center rounded-[18px] border-2 p-2.5"
      style={{
        backgroundColor: isEquipped ? '#E8F5E9' : '#FFFFFF',
        borderColor,
      }}
    >
      {/* Thumbnail */}
      <div className="relative flex h-[68px] w-[68px] shrink-0 items-center justify-center overflow-hidden rounded-[14px] border-[1.5px] border-[#B0BEC5] bg-[#E1F5FE]">
        {isUnlocked ? (
          <img
            src={skin.imageSrc}
            alt={skin.name}
            className="h-full w-full object-contain p-0.5"
          />
        ) : (
          <>
            <img
              src={skin.imageSrc}
              alt={`Locked mystery character ${skin.number}`}
              className="h-full w-full scale-125 object-cover blur-xl"
            />
            <div className="absolute inset-0 flex items-center justify-center bg-[#121A26]/40">
              <Lock className="h-6 w-6 text-white/90" />
            </div>
          </>
        )}

        {skin.number > 0 && (
          <span
            className="font-fredoka absolute left-0 top-0 rounded-br-lg px-1.5 py-0.5 text-[11px] font-bold text-white"
            style={{
              backgroundColor: isUnlocked ? THEME_COLORS.ArcadeGreenDark : '#263238',
            }}
          >
            #{skin.number}
          </span>
        )}
      </div>

      {/* Text Info */}
      <div className="mx-3 min-w-0 flex-1">
        <div className="font-fredoka truncate text-[17px] font-bold text-[#263238]">
          {isUnlocked ? skin.name : skin.lockedName}
        </div>
        <div
          className="font-nunito line-clamp-2 text-[12px] font-semibold"
          style={{
            color: isUnlocked ? '#2E7D32' : isPrerequisiteMet ? '#E65100' : '#757575',
          }}
        >
          {isUnlocked
            ? skin.tagline
            : isPrerequisiteMet
              ? 'Blurred mystery — buy to reveal!'
              : `Unlock #${skin.number - 1} first`}
        </div>
      </div>

      {/* Action Button */}
      <div className="shrink-0">
        {isEquipped ? (
          <span className="font-fredoka inline-block rounded-xl bg-[#43A047] px-3 py-2 text-[12px] font-bold text-white">
            EQUIPPED
          </span>
        ) : isUnlocked ? (
          <ArcadeButton
            text="EQUIP"
            onClick={onAction}
            containerColor="#0288D1"
            shadowColor="#01579B"
            fontSize={13}
            testId={`equip_skin_${skin.id}`}
          />
        ) : isPrerequisiteMet ? (
          <ArcadeButton
            text={`${skin.cost} C`}
            onClick={onAction}
            containerColor={THEME_COLORS.ArcadeOrange}
            shadowColor="#BF360C"
            fontSize={14}
            enabled={canAfford}
            testId={`buy_skin_${skin.id}`}
          />
        ) : (
          <ArcadeButton
            text={`#${skin.number - 1} First`}
            onClick={() => {}}
            containerColor="#B0BEC5"
            shadowColor="#78909C"
            contentColor="#37474F"
            icon={<Lock className="h-3.5 w-3.5" />}
            fontSize={12}
            enabled={false}
            testId={`locked_skin_${skin.id}`}
          />
        )}
      </div>
    </div>
  );
};

interface VoicePackShopRowProps {
  pack: VoicePack;
  isUnlocked: boolean;
  isEquipped: boolean;
  isPrerequisiteMet: boolean;
  canAfford: boolean;
  onAction: () => void;
}

const VoicePackShopRow: React.FC<VoicePackShopRowProps> = ({
  pack,
  isUnlocked,
  isEquipped,
  isPrerequisiteMet,
  canAfford,
  onAction,
}) => {
  const borderColor = isEquipped
    ? THEME_COLORS.ArcadeGreen
    : isUnlocked
      ? '#90CAF9'
      : isPrerequisiteMet
        ? 'rgba(255, 109, 0, 0.7)'
        : '#D7CCC8';

  return (
    <div
      className="flex items-center rounded-[18px] border-2 p-2.5"
      style={{
        backgroundColor: isEquipped ? '#E8F5E9' : '#FFFFFF',
        borderColor,
      }}
    >
      <div
        className="relative flex h-16 w-16 shrink-0 items-center justify-center overflow-hidden rounded-[14px] border-[1.5px] border-[#B0BEC5]"
        style={{
          background: isUnlocked
            ? 'linear-gradient(to bottom, #29B6F6, #0288D1)'
            : 'linear-gradient(to bottom, #455A64, #263238)',
        }}
      >
        {!isUnlocked ? (
          <Lock className="h-7 w-7 text-white" />
        ) : isEquipped ? (
          <Volume2 className="h-7 w-7 text-white" />
        ) : (
          <AudioWaveform className="h-7 w-7 text-white" />
        )}

        {pack.number > 0 && (
          <span
            className="font-fredoka absolute left-0 top-0 rounded-br-lg px-1.5 py-0.5 text-[11px] font-bold text-white"
            style={{
              backgroundColor: isUnlocked ? THEME_COLORS.ArcadeGreenDark : '#102027',
            }}
          >
            #{pack.number}
          </span>
        )}
      </div>

      <div className="mx-3 min-w-0 flex-1">
        <div className="font-fredoka truncate text-[17px] font-bold text-[#263238]">
          {isUnlocked ? pack.name : pack.lockedName}
        </div>
        <div
          className="font-nunito line-clamp-2 text-[12px] font-semibold"
          style={{
            color: isUnlocked ? '#2E7D32' : isPrerequisiteMet ? '#E65100' : '#757575',
          }}
        >
          {isUnlocked
            ? `1 Jump + ${pack.crashAudioUrls.length} Out voices`
            : isPrerequisiteMet
              ? 'Mystery sound — buy to unlock!'
              : `Unlock #${pack.number - 1} first`}
        </div>
      </div>

      <div className="shrink-0">
        {isEquipped ? (
          <span className="font-fredoka inline-block rounded-xl bg-[#43A047] px-3 py-2 text-[12px] font-bold text-white">
            EQUIPPED
          </span>
        ) : isUnlocked ? (
          <ArcadeButton
            text="EQUIP"
            onClick={onAction}
            containerColor="#0288D1"
            shadowColor="#01579B"
            fontSize={13}
            testId={`equip_voice_${pack.id}`}
          />
        ) : isPrerequisiteMet ? (
          <ArcadeButton
            text={`${pack.cost} C`}
            onClick={onAction}
            containerColor={THEME_COLORS.ArcadeOrange}
            shadowColor="#BF360C"
            fontSize={14}
            enabled={canAfford}
            testId={`buy_voice_${pack.id}`}
          />
        ) : (
          <ArcadeButton
            text={`#${pack.number - 1} First`}
            onClick={() => {}}
            containerColor="#B0BEC5"
            shadowColor="#78909C"
            contentColor="#37474F"
            icon={<Lock className="h-3.5 w-3.5" />}
            fontSize={12}
            enabled={false}
            testId={`locked_voice_${pack.id}`}
          />
        )}
      </div>
    </div>
  );
};

interface MissionsDialogProps {
  stats: PersistentStats;
  onDismiss: () => void;
}

export const MissionsDialog: React.FC<MissionsDialogProps> = ({ stats, onDismiss }) => {
  const bestMedal = medalFromTierIndex(stats.bestMedalTier);
  const unlockedSet = new Set(stats.unlockedAchievementIds);

  return (
    <div
      className="animate-overlay-in fixed inset-0 z-40 flex items-center justify-center bg-black/60 p-4"
      onClick={onDismiss}
    >
      <div
        className="animate-card-pop flex max-h-[82vh] w-full max-w-[460px] flex-col rounded-[26px] border-[3px] border-[#8D6E63] bg-[#FFF8E1] p-4 shadow-2xl"
        onClick={(e) => e.stopPropagation()}
      >
        {/* Header */}
        <div className="flex items-center justify-between">
          <OutlinedArcadeText
            text="STATS & MISSIONS"
            fontSize={23}
            fillColor="#0288D1"
            outlineColor="#01579B"
            strokeWidth={5}
          />
          <button
            type="button"
            onClick={onDismiss}
            aria-label="Close"
            className="flex h-11 w-11 cursor-pointer items-center justify-center rounded-full text-[#263238] transition hover:bg-black/5"
          >
            <X className="h-6 w-6" />
          </button>
        </div>

        {/* Career Stats Grid */}
        <div className="mt-2 grid grid-cols-4 rounded-2xl border-[1.5px] border-[#D7CCC8] bg-white p-3 text-center">
          <MiniStat label="Best" value={`${stats.highScore}`} />
          <MiniStat label="Flights" value={`${stats.totalFlights}`} />
          <MiniStat label="Pipes" value={`${stats.totalPipesCleared}`} />
          <MiniStat label="Medal" value={bestMedal.label} />
        </div>

        {/* Achievements List */}
        <div className="mt-3 flex flex-1 flex-col gap-2 overflow-y-auto pr-0.5">
          {ACHIEVEMENTS.map((ach) => {
            const unlocked = unlockedSet.has(ach.id);
            return (
              <div
                key={ach.id}
                className="flex items-center rounded-[14px] border-[1.5px] p-3"
                style={{
                  backgroundColor: unlocked ? '#E8F5E9' : '#FFFFFF',
                  borderColor: unlocked ? THEME_COLORS.ArcadeGreen : '#E0E0E0',
                }}
              >
                {unlocked ? (
                  <CheckCircle2 className="h-6 w-6 shrink-0 text-[#2E7D32]" />
                ) : (
                  <Lock className="h-6 w-6 shrink-0 text-gray-500" />
                )}

                <div className="mx-3 min-w-0 flex-1">
                  <div className="font-fredoka text-[15px] font-bold text-[#263238]">
                    {ach.title}
                  </div>
                  <div className="font-nunito text-[12px] text-gray-600">{ach.description}</div>
                </div>

                <div
                  className="flex shrink-0 items-center rounded-full px-2 py-1"
                  style={{
                    backgroundColor: unlocked ? 'rgba(67, 160, 71, 0.2)' : '#FFECB3',
                  }}
                >
                  <CoinIconBadge size={14} />
                  <span className="font-fredoka ml-1 text-[12px] font-bold text-[#263238] tabular-nums">
                    +{ach.rewardCoins}
                  </span>
                </div>
              </div>
            );
          })}
        </div>
      </div>
    </div>
  );
};

const MiniStat: React.FC<{ label: string; value: string }> = ({ label, value }) => (
  <div className="flex flex-col items-center">
    <span className="font-nunito text-[11px] font-bold text-gray-500">{label}</span>
    <span className="font-fredoka text-[18px] font-bold text-[#263238] tabular-nums">
      {value}
    </span>
  </div>
);
