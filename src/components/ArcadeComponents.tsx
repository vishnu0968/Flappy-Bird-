import React from 'react';
import { MedalTierInfo, THEME_COLORS } from '../model/gameModels';

interface ArcadeButtonProps {
  text: string;
  onClick: () => void;
  containerColor: string;
  shadowColor: string;
  icon?: React.ReactNode;
  contentColor?: string;
  fontSize?: number;
  enabled?: boolean;
  className?: string;
  testId?: string;
}

export const ArcadeButton: React.FC<ArcadeButtonProps> = ({
  text,
  onClick,
  containerColor,
  shadowColor,
  icon,
  contentColor = '#FFFFFF',
  fontSize = 19,
  enabled = true,
  className = '',
  testId,
}) => {
  const activeContainer = enabled ? containerColor : '#B0BEC5';
  const activeShadow = enabled ? shadowColor : '#78909C';

  return (
    <button
      type="button"
      disabled={!enabled}
      onClick={onClick}
      data-testid={testId}
      className={`group relative inline-flex min-h-[52px] items-center justify-center rounded-2xl transition-transform duration-100 ${
        enabled ? 'cursor-pointer active:translate-y-[2px]' : 'cursor-not-allowed'
      } ${className}`}
      style={{
        backgroundColor: activeShadow,
        paddingBottom: '5px',
      }}
    >
      <div
        className="flex h-full w-full items-center justify-center rounded-2xl border-2 border-[#1F2937] px-4 py-2.5 transition-brightness duration-100 group-hover:brightness-105"
        style={{
          backgroundColor: activeContainer,
          color: contentColor,
        }}
      >
        {icon && <span className="mr-2 flex shrink-0 items-center">{icon}</span>}
        <span
          className="font-fredoka font-bold whitespace-nowrap leading-none"
          style={{
            fontSize: `${fontSize}px`,
            textShadow: '0 2px 3px rgba(0, 0, 0, 0.35)',
          }}
        >
          {text}
        </span>
      </div>
    </button>
  );
};

interface OutlinedArcadeTextProps {
  text: string;
  fontSize: number;
  fillColor?: string;
  outlineColor?: string;
  strokeWidth?: number;
  className?: string;
  testId?: string;
}

export const OutlinedArcadeText: React.FC<OutlinedArcadeTextProps> = ({
  text,
  fontSize,
  fillColor = '#FFFFFF',
  outlineColor = '#1A237E',
  strokeWidth = 6,
  className = '',
  testId,
}) => {
  return (
    <span
      data-testid={testId}
      className={`font-fredoka inline-block font-bold leading-none select-none ${className}`}
      style={{
        fontSize: `${fontSize}px`,
        color: fillColor,
        WebkitTextStroke: `${strokeWidth}px ${outlineColor}`,
        paintOrder: 'stroke fill',
        textShadow: '0 2px 0 rgba(0,0,0,0.2)',
      }}
    >
      {text}
    </span>
  );
};

interface StatPillProps {
  label: string;
  value: string;
  icon: React.ReactNode;
  className?: string;
}

export const StatPill: React.FC<StatPillProps> = ({ label, value, icon, className = '' }) => {
  return (
    <div
      className={`flex items-center rounded-full border-[1.5px] border-white/35 bg-black/35 px-3.5 py-1.5 backdrop-blur-[2px] ${className}`}
    >
      <span className="mr-1.5 flex shrink-0 items-center">{icon}</span>
      <div className="flex flex-col leading-tight">
        <span className="font-nunito text-[9px] font-bold tracking-wider text-white/80">
          {label}
        </span>
        <span className="font-fredoka text-[16px] font-bold text-white tabular-nums">
          {value}
        </span>
      </div>
    </div>
  );
};

interface MedalBadgeProps {
  medalTier: MedalTierInfo;
  size?: number;
}

export const MedalBadge: React.FC<MedalBadgeProps> = ({ medalTier, size = 72 }) => {
  const palette: Record<MedalTierInfo['id'], [string, string]> = {
    BRONZE: ['#E69D53', THEME_COLORS.BronzeColor],
    SILVER: ['#FFFFFF', THEME_COLORS.SilverColor],
    GOLD: ['#FFF59D', THEME_COLORS.GoldColor],
    PLATINUM: ['#E0F7FA', THEME_COLORS.PlatinumColor],
    NONE: ['#B0BEC5', '#78909C'],
  };

  const [light, dark] = palette[medalTier.id];
  const gradId = `medal-grad-${medalTier.id}`;

  const cx = 50;
  const cy = 56;
  const r = 36;

  const starPoints = (() => {
    const pts: string[] = [];
    const outerR = r * 0.45;
    const innerR = r * 0.2;
    for (let i = 0; i < 10; i++) {
      const angle = -Math.PI / 2 + (i * Math.PI) / 5;
      const rad = i % 2 === 0 ? outerR : innerR;
      const px = cx + Math.cos(angle) * rad;
      const py = cy + Math.sin(angle) * rad;
      pts.push(`${px.toFixed(2)},${py.toFixed(2)}`);
    }
    return pts.join(' ');
  })();

  return (
    <svg
      width={size}
      height={size}
      viewBox="0 0 100 100"
      aria-label={`${medalTier.label} medal`}
    >
      <defs>
        <radialGradient id={gradId} cx="35%" cy="35%" r="70%">
          <stop offset="0%" stopColor={light} />
          <stop offset="100%" stopColor={dark} />
        </radialGradient>
      </defs>

      {medalTier.id !== 'NONE' && (
        <>
          <polygon
            points={`${cx - r * 0.6},${cy - r * 0.6} ${cx - r * 0.9},4 ${cx - r * 0.2},4 ${cx},${cy - r * 0.3}`}
            fill="#D32F2F"
          />
          <polygon
            points={`${cx + r * 0.6},${cy - r * 0.6} ${cx + r * 0.9},4 ${cx + r * 0.2},4 ${cx},${cy - r * 0.3}`}
            fill="#1976D2"
          />
        </>
      )}

      <circle cx={cx} cy={cy} r={r} fill={`url(#${gradId})`} />
      <circle
        cx={cx}
        cy={cy}
        r={r}
        fill="none"
        stroke="rgba(38, 50, 56, 0.7)"
        strokeWidth="3"
      />
      <circle
        cx={cx}
        cy={cy}
        r={r * 0.75}
        fill="none"
        stroke="rgba(255, 255, 255, 0.45)"
        strokeWidth="2"
      />

      {medalTier.id !== 'NONE' && (
        <polygon points={starPoints} fill="rgba(255, 255, 255, 0.9)" />
      )}
    </svg>
  );
};

interface CoinIconBadgeProps {
  size?: number;
  className?: string;
}

export const CoinIconBadge: React.FC<CoinIconBadgeProps> = ({ size = 20, className = '' }) => {
  return (
    <svg
      width={size}
      height={size}
      viewBox="0 0 24 24"
      className={`shrink-0 ${className}`}
      aria-hidden="true"
    >
      <defs>
        <radialGradient id="coin-badge-grad" cx="35%" cy="35%" r="65%">
          <stop offset="0%" stopColor="#FFF59D" />
          <stop offset="55%" stopColor={THEME_COLORS.ArcadeGold} />
          <stop offset="100%" stopColor="#FF8F00" />
        </radialGradient>
      </defs>
      <circle
        cx="12"
        cy="12"
        r="10"
        fill="url(#coin-badge-grad)"
        stroke="#8D6E63"
        strokeWidth="2"
      />
    </svg>
  );
};
