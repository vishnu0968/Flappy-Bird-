import {
  BirdSkin,
  GameState,
  GameWorldSnapshot,
  getPipeBottomTopY,
  getPipeTopHeight,
  PipeEntity,
  PowerUpType,
  THEME_COLORS,
  WORLD_CONFIG,
} from '../model/gameModels';

const SKYLINE_HEIGHTS = [95, 145, 75, 165, 115, 130, 85, 150];

function clamp(v: number, min: number, max: number): number {
  return Math.max(min, Math.min(max, v));
}

function hexToRgb(hex: string): [number, number, number] {
  const clean = hex.replace('#', '');
  const n = parseInt(clean, 16);
  return [(n >> 16) & 255, (n >> 8) & 255, n & 255];
}

function lerpColor(hexA: string, hexB: string, t: number): string {
  const ct = clamp(t, 0, 1);
  const [r1, g1, b1] = hexToRgb(hexA);
  const [r2, g2, b2] = hexToRgb(hexB);
  const r = Math.round(r1 + (r2 - r1) * ct);
  const g = Math.round(g1 + (g2 - g1) * ct);
  const b = Math.round(b1 + (b2 - b1) * ct);
  return `rgb(${r}, ${g}, ${b})`;
}

function withAlpha(hexOrRgb: string, alpha: number): string {
  const a = clamp(alpha, 0, 1);
  if (hexOrRgb.startsWith('#')) {
    const [r, g, b] = hexToRgb(hexOrRgb);
    return `rgba(${r}, ${g}, ${b}, ${a})`;
  }
  if (hexOrRgb.startsWith('rgb(')) {
    return hexOrRgb.replace('rgb(', 'rgba(').replace(')', `, ${a})`);
  }
  return hexOrRgb;
}

function computeSkyPalette(skyProgress: number): [string, string, number] {
  const dayTop = '#1E88E5';
  const dayBottom = '#90CAF9';
  const sunsetTop = '#6A1B9A';
  const sunsetBottom = '#FF8A65';
  const nightTop = '#0A1424';
  const nightBottom = '#1D3557';

  const phase = ((skyProgress % 3) + 3) % 3;
  if (phase < 1) {
    const t = phase;
    return [lerpColor(dayTop, sunsetTop, t), lerpColor(dayBottom, sunsetBottom, t), t * 0.25];
  }
  if (phase < 2) {
    const t = phase - 1;
    return [
      lerpColor(sunsetTop, nightTop, t),
      lerpColor(sunsetBottom, nightBottom, t),
      0.25 + t * 0.75,
    ];
  }
  const t = phase - 2;
  return [lerpColor(nightTop, dayTop, t), lerpColor(nightBottom, dayBottom, t), 1 - t];
}

function drawRoundedRectPath(
  ctx: CanvasRenderingContext2D,
  x: number,
  y: number,
  w: number,
  h: number,
  r: number,
): void {
  const rad = Math.min(r, w / 2, h / 2);
  ctx.beginPath();
  ctx.moveTo(x + rad, y);
  ctx.lineTo(x + w - rad, y);
  ctx.quadraticCurveTo(x + w, y, x + w, y + rad);
  ctx.lineTo(x + w, y + h - rad);
  ctx.quadraticCurveTo(x + w, y + h, x + w - rad, y + h);
  ctx.lineTo(x + rad, y + h);
  ctx.quadraticCurveTo(x, y + h, x, y + h - rad);
  ctx.lineTo(x, y + rad);
  ctx.quadraticCurveTo(x, y, x + rad, y);
  ctx.closePath();
}

export function renderGameWorld(
  ctx: CanvasRenderingContext2D,
  canvasWidth: number,
  canvasHeight: number,
  world: GameWorldSnapshot,
  skin: BirdSkin,
  gameState: GameState,
  playerImage: HTMLImageElement | null,
): void {
  if (canvasWidth <= 0 || canvasHeight <= 0) return;
  const scaleFactor = canvasHeight / WORLD_CONFIG.WORLD_HEIGHT;
  const shakeX = world.screenShake > 0.2 ? (Math.random() - 0.5) * world.screenShake : 0;
  const shakeY = world.screenShake > 0.2 ? (Math.random() - 0.5) * world.screenShake : 0;

  ctx.save();
  ctx.scale(scaleFactor, scaleFactor);
  ctx.save();
  ctx.translate(shakeX, shakeY);

  // 1. Dynamic Sky Gradient (Day -> Sunset -> Night)
  const [topSky, bottomSky, nightAlpha] = computeSkyPalette(world.skyProgress);
  const skyGrad = ctx.createLinearGradient(0, 0, 0, WORLD_CONFIG.GROUND_Y);
  skyGrad.addColorStop(0, topSky);
  skyGrad.addColorStop(1, bottomSky);
  ctx.fillStyle = skyGrad;
  ctx.fillRect(-30, -30, world.worldWidth + 60, WORLD_CONFIG.GROUND_Y + 40);

  // 2. Twinkling Stars (Sunset/Night)
  if (nightAlpha > 0.05) {
    for (const star of world.stars) {
      const twinkle = 0.45 + 0.55 * Math.sin(world.blinkTimer * 2.5 + star.twinkleOffset);
      ctx.fillStyle = withAlpha('#FFFFFF', clamp(nightAlpha * twinkle, 0, 1));
      ctx.beginPath();
      ctx.arc(
        star.xRatio * world.worldWidth,
        star.yRatio * WORLD_CONFIG.GROUND_Y,
        star.size,
        0,
        Math.PI * 2,
      );
      ctx.fill();
    }
  }

  // 3. Sun / Moon Celestial Orb
  drawCelestialOrb(ctx, world.worldWidth, world.skyProgress, nightAlpha);

  // 4. Slow-Mo atmospheric tint
  if (world.slowMoRemaining > 0) {
    ctx.fillStyle = withAlpha(THEME_COLORS.SlowMoViolet, 0.14);
    ctx.fillRect(0, 0, world.worldWidth, WORLD_CONFIG.GROUND_Y);
  }

  // 5. Distant Puffy Clouds
  const cloudTint = lerpColor('#FFFFFF', '#90A4AE', nightAlpha * 0.75);
  for (const cloud of world.clouds) {
    const r = 28 * cloud.scale;
    ctx.fillStyle = withAlpha(cloudTint, cloud.alpha);
    ctx.beginPath();
    ctx.arc(cloud.x, cloud.y, r, 0, Math.PI * 2);
    ctx.arc(cloud.x - r * 0.72, cloud.y + r * 0.18, r * 0.78, 0, Math.PI * 2);
    ctx.arc(cloud.x + r * 0.72, cloud.y + r * 0.22, r * 0.72, 0, Math.PI * 2);
    ctx.fill();
  }

  // 6. Parallax City Skyline
  drawParallaxSkyline(ctx, world.worldWidth, world.cityOffset, nightAlpha);

  // 7. Parallax Bushes / Rolling Hills
  drawParallaxBushes(ctx, world.worldWidth, world.bushOffset, nightAlpha);

  // 8. 3D Shaded Pipes
  for (const pipe of world.pipes) {
    drawVolumetricPipe(ctx, pipe);
  }

  // 9. Spinning 3D Coins
  for (const coin of world.coins) {
    drawSpinningCoin(ctx, coin.x, coin.y, coin.radius, coin.spinPhase);
  }

  // 10. Power-Ups
  for (const pu of world.powerUps) {
    drawPowerUpOrb(ctx, pu.x, pu.y, pu.radius, pu.type, world.blinkTimer);
  }

  // 11. Scrolling Ground Track
  drawScrollingGround(ctx, world.worldWidth, world.groundOffset, nightAlpha);

  // 12. Particles
  for (const p of world.particles) {
    ctx.fillStyle = withAlpha(p.color, p.alpha);
    ctx.beginPath();
    ctx.arc(p.x, p.y, p.radius, 0, Math.PI * 2);
    ctx.fill();
  }

  // 13. Player Character (with invulnerability blink if shielded recently)
  const showBird = world.invulnTimer <= 0 || Math.floor(world.invulnTimer * 16) % 2 === 0;
  if (showBird) {
    drawBirdCharacter(ctx, {
      centerX: world.birdX,
      centerY: world.birdY,
      radius: WORLD_CONFIG.BIRD_RADIUS * 1.18,
      skin,
      playerImage,
      rotation: world.birdRotation,
      squashFactor: world.squashFactor,
      isShocked: gameState === GameState.GAME_OVER,
      hasShield: world.hasShield,
      pulseTime: world.blinkTimer,
    });
  }

  // 14. Floating Score / Pickup Popups
  ctx.font = '700 26px "Fredoka", system-ui, sans-serif';
  ctx.textAlign = 'center';
  ctx.textBaseline = 'alphabetic';
  ctx.lineJoin = 'round';
  for (const ft of world.floatingTexts) {
    const alpha = clamp(ft.life / ft.maxLife, 0, 1);
    ctx.lineWidth = 5;
    ctx.strokeStyle = `rgba(0, 0, 0, ${alpha * 0.86})`;
    ctx.strokeText(ft.text, ft.x, ft.y);
    ctx.fillStyle = withAlpha(ft.color, alpha);
    ctx.fillText(ft.text, ft.x, ft.y);
  }

  ctx.restore();

  // 15. Impact Flash Overlay
  if (world.flashAlpha > 0.01) {
    ctx.fillStyle = `rgba(255, 255, 255, ${clamp(world.flashAlpha, 0, 0.85)})`;
    ctx.fillRect(0, 0, world.worldWidth, WORLD_CONFIG.WORLD_HEIGHT);
  }

  ctx.restore();
}

function drawCelestialOrb(
  ctx: CanvasRenderingContext2D,
  worldWidth: number,
  skyProgress: number,
  nightAlpha: number,
): void {
  const cx = worldWidth * 0.78;
  const cy = 155 + Math.sin((skyProgress % 3) * 1.05) * 55;
  const orbColor = lerpColor('#FFF176', '#E0F7FA', nightAlpha);

  const glow = ctx.createRadialGradient(cx, cy, 0, cx, cy, 78);
  glow.addColorStop(0, withAlpha(orbColor, 0.45));
  glow.addColorStop(1, 'rgba(255, 255, 255, 0)');
  ctx.fillStyle = glow;
  ctx.beginPath();
  ctx.arc(cx, cy, 78, 0, Math.PI * 2);
  ctx.fill();

  ctx.fillStyle = orbColor;
  ctx.beginPath();
  ctx.arc(cx, cy, 30, 0, Math.PI * 2);
  ctx.fill();

  if (nightAlpha > 0.55) {
    ctx.fillStyle = withAlpha('#0D1B2A', nightAlpha * 0.9);
    ctx.beginPath();
    ctx.arc(cx + 12, cy - 8, 24, 0, Math.PI * 2);
    ctx.fill();
  }
}

function drawParallaxSkyline(
  ctx: CanvasRenderingContext2D,
  worldWidth: number,
  cityOffset: number,
  nightAlpha: number,
): void {
  const baseY = WORLD_CONFIG.GROUND_Y - 35;
  const buildingColor = lerpColor('#78B7D8', '#1A2A3A', nightAlpha * 0.85);
  const tileWidth = 320;
  const startX = -cityOffset;
  const repeats = Math.floor(worldWidth / tileWidth) + 3;

  for (let tile = 0; tile < repeats; tile++) {
    const originX = startX + tile * tileWidth;
    for (let i = 0; i < SKYLINE_HEIGHTS.length; i++) {
      const bw = 40;
      const bx = originX + i * bw;
      const bh = SKYLINE_HEIGHTS[i];
      ctx.fillStyle = buildingColor;
      ctx.fillRect(bx, baseY - bh, bw - 3, bh + 40);

      if (nightAlpha > 0.35) {
        const winAlpha = clamp((nightAlpha - 0.35) / 0.65, 0, 1) * 0.75;
        ctx.fillStyle = withAlpha('#FFD54F', winAlpha);
        for (let wy = 12; wy < bh - 14; wy += 20) {
          if ((i + wy) % 3 !== 0) {
            ctx.fillRect(bx + 8, baseY - bh + wy, 7, 9);
          }
          if ((i + wy) % 2 === 0) {
            ctx.fillRect(bx + 21, baseY - bh + wy, 7, 9);
          }
        }
      }
    }
  }
}

function drawParallaxBushes(
  ctx: CanvasRenderingContext2D,
  worldWidth: number,
  bushOffset: number,
  nightAlpha: number,
): void {
  const baseY = WORLD_CONFIG.GROUND_Y;
  const bushBack = lerpColor('#66BB6A', '#1B5E20', nightAlpha * 0.7);
  const bushFront = lerpColor('#81C784', '#2E7D32', nightAlpha * 0.7);
  const tileWidth = 180;
  const repeats = Math.floor(worldWidth / tileWidth) + 3;
  const startX = -bushOffset;

  for (let tile = 0; tile < repeats; tile++) {
    const ox = startX + tile * tileWidth;
    ctx.fillStyle = bushBack;
    ctx.beginPath();
    ctx.arc(ox + 45, baseY - 10, 48, 0, Math.PI * 2);
    ctx.arc(ox + 125, baseY - 6, 38, 0, Math.PI * 2);
    ctx.fill();

    ctx.fillStyle = bushFront;
    ctx.beginPath();
    ctx.arc(ox + 15, baseY + 2, 34, 0, Math.PI * 2);
    ctx.arc(ox + 85, baseY - 2, 40, 0, Math.PI * 2);
    ctx.arc(ox + 155, baseY + 4, 32, 0, Math.PI * 2);
    ctx.fill();
  }
}

function drawVolumetricPipe(ctx: CanvasRenderingContext2D, pipe: PipeEntity): void {
  const outlineColor = pipe.isMoving ? '#FFD54F' : '#103813';
  const topHeight = getPipeTopHeight(pipe);
  const topShaftH = Math.max(0, topHeight - WORLD_CONFIG.PIPE_LIP_HEIGHT);
  const botLipY = getPipeBottomTopY(pipe);
  const botShaftY = botLipY + WORLD_CONFIG.PIPE_LIP_HEIGHT;
  const botShaftH = Math.max(0, WORLD_CONFIG.GROUND_Y - botShaftY);

  const lipWidth = WORLD_CONFIG.PIPE_WIDTH + WORLD_CONFIG.PIPE_LIP_EXTRA;
  const lipOffset = -WORLD_CONFIG.PIPE_LIP_EXTRA / 2;

  ctx.save();
  ctx.translate(pipe.x, 0);

  const shaftGrad = ctx.createLinearGradient(0, 0, pipe.width, 0);
  shaftGrad.addColorStop(0, '#1B5E20');
  shaftGrad.addColorStop(0.25, '#4CAF50');
  shaftGrad.addColorStop(0.5, '#A5D6A7');
  shaftGrad.addColorStop(0.75, '#43A047');
  shaftGrad.addColorStop(1, '#1B5E20');

  const lipGrad = ctx.createLinearGradient(lipOffset, 0, lipOffset + lipWidth, 0);
  lipGrad.addColorStop(0, '#144A18');
  lipGrad.addColorStop(0.25, '#66BB6A');
  lipGrad.addColorStop(0.5, '#C8E6C9');
  lipGrad.addColorStop(0.75, '#388E3C');
  lipGrad.addColorStop(1, '#144A18');

  ctx.lineWidth = 2.5;
  ctx.strokeStyle = outlineColor;

  // Top shaft
  ctx.fillStyle = shaftGrad;
  ctx.fillRect(0, -20, pipe.width, topShaftH + 20);
  ctx.strokeRect(0, -20, pipe.width, topShaftH + 20);

  // Top collar
  drawRoundedRectPath(
    ctx,
    lipOffset,
    topHeight - WORLD_CONFIG.PIPE_LIP_HEIGHT,
    lipWidth,
    WORLD_CONFIG.PIPE_LIP_HEIGHT,
    6,
  );
  ctx.fillStyle = lipGrad;
  ctx.fill();
  ctx.stroke();

  // Bottom shaft
  ctx.fillStyle = shaftGrad;
  ctx.fillRect(0, botShaftY, pipe.width, botShaftH);
  ctx.strokeRect(0, botShaftY, pipe.width, botShaftH);

  // Bottom collar
  drawRoundedRectPath(ctx, lipOffset, botLipY, lipWidth, WORLD_CONFIG.PIPE_LIP_HEIGHT, 6);
  ctx.fillStyle = lipGrad;
  ctx.fill();
  ctx.stroke();

  ctx.restore();
}

function drawSpinningCoin(
  ctx: CanvasRenderingContext2D,
  x: number,
  y: number,
  radius: number,
  spinPhase: number,
): void {
  const spinWidthFactor = Math.max(0.22, Math.abs(Math.cos(spinPhase)));

  ctx.fillStyle = withAlpha(THEME_COLORS.ArcadeGold, 0.25);
  ctx.beginPath();
  ctx.arc(x, y, radius * 1.45, 0, Math.PI * 2);
  ctx.fill();

  ctx.save();
  ctx.translate(x, y);
  ctx.scale(spinWidthFactor, 1);

  ctx.fillStyle = '#FFC107';
  ctx.beginPath();
  ctx.arc(0, 0, radius, 0, Math.PI * 2);
  ctx.fill();

  ctx.fillStyle = '#FFF59D';
  ctx.beginPath();
  ctx.arc(-radius * 0.16, -radius * 0.16, radius * 0.58, 0, Math.PI * 2);
  ctx.fill();

  ctx.lineWidth = 2.2;
  ctx.strokeStyle = '#BF360C';
  ctx.beginPath();
  ctx.arc(0, 0, radius, 0, Math.PI * 2);
  ctx.stroke();

  drawRoundedRectPath(ctx, -2.5, -radius * 0.45, 5, radius * 0.9, 2);
  ctx.fillStyle = '#FFF59D';
  ctx.fill();

  ctx.restore();
}

function drawPowerUpOrb(
  ctx: CanvasRenderingContext2D,
  x: number,
  y: number,
  radius: number,
  type: PowerUpType,
  pulseTime: number,
): void {
  const coreColor =
    type === PowerUpType.SHIELD ? THEME_COLORS.ShieldCyan : THEME_COLORS.SlowMoViolet;
  const pulse = 1 + 0.14 * Math.sin(pulseTime * 6);

  ctx.fillStyle = withAlpha(coreColor, 0.28);
  ctx.beginPath();
  ctx.arc(x, y, radius * 1.45 * pulse, 0, Math.PI * 2);
  ctx.fill();

  ctx.fillStyle = coreColor;
  ctx.beginPath();
  ctx.arc(x, y, radius, 0, Math.PI * 2);
  ctx.fill();

  ctx.fillStyle = 'rgba(255, 255, 255, 0.45)';
  ctx.beginPath();
  ctx.arc(x - radius * 0.26, y - radius * 0.26, radius * 0.42, 0, Math.PI * 2);
  ctx.fill();

  ctx.lineWidth = 2.5;
  ctx.strokeStyle = '#FFFFFF';
  ctx.beginPath();
  ctx.arc(x, y, radius, 0, Math.PI * 2);
  ctx.stroke();

  if (type === PowerUpType.SHIELD) {
    ctx.beginPath();
    ctx.moveTo(x, y - 9);
    ctx.lineTo(x + 8, y - 5);
    ctx.lineTo(x + 6, y + 4);
    ctx.lineTo(x, y + 10);
    ctx.lineTo(x - 6, y + 4);
    ctx.lineTo(x - 8, y - 5);
    ctx.closePath();
    ctx.lineWidth = 2.5;
    ctx.strokeStyle = '#FFFFFF';
    ctx.stroke();
  } else {
    ctx.lineWidth = 2.2;
    ctx.strokeStyle = '#FFFFFF';
    ctx.beginPath();
    ctx.arc(x, y, 9, 0, Math.PI * 2);
    ctx.stroke();

    ctx.lineCap = 'round';
    ctx.beginPath();
    ctx.moveTo(x, y);
    ctx.lineTo(x, y - 5.5);
    ctx.moveTo(x, y);
    ctx.lineTo(x + 4.5, y + 1.5);
    ctx.stroke();
  }
}

function drawScrollingGround(
  ctx: CanvasRenderingContext2D,
  worldWidth: number,
  groundOffset: number,
  nightAlpha: number,
): void {
  const groundY = WORLD_CONFIG.GROUND_Y;
  const grassTop = lerpColor('#7CB342', '#33691E', nightAlpha * 0.6);
  const grassStripe = lerpColor('#9CCC65', '#558B2F', nightAlpha * 0.6);
  const dirtLight = lerpColor('#D7B98E', '#5D4037', nightAlpha * 0.65);
  const dirtDark = lerpColor('#B38B59', '#3E2723', nightAlpha * 0.65);

  const dirtGrad = ctx.createLinearGradient(0, groundY + 28, 0, WORLD_CONFIG.WORLD_HEIGHT + 30);
  dirtGrad.addColorStop(0, dirtLight);
  dirtGrad.addColorStop(1, dirtDark);
  ctx.fillStyle = dirtGrad;
  ctx.fillRect(-20, groundY + 28, worldWidth + 40, WORLD_CONFIG.GROUND_HEIGHT + 30);

  ctx.fillStyle = grassTop;
  ctx.fillRect(-20, groundY, worldWidth + 40, 28);

  const stripeSpacing = 48;
  let sx = -groundOffset - stripeSpacing;
  ctx.fillStyle = grassStripe;
  ctx.beginPath();
  while (sx < worldWidth + stripeSpacing) {
    ctx.moveTo(sx, groundY + 26);
    ctx.lineTo(sx + 16, groundY + 2);
    ctx.lineTo(sx + 34, groundY + 2);
    ctx.lineTo(sx + 18, groundY + 26);
    ctx.closePath();
    sx += stripeSpacing;
  }
  ctx.fill();

  ctx.lineWidth = 3;
  ctx.strokeStyle = '#1B5E20';
  ctx.beginPath();
  ctx.moveTo(-20, groundY);
  ctx.lineTo(worldWidth + 20, groundY);
  ctx.stroke();

  ctx.strokeStyle = '#4E342E';
  ctx.beginPath();
  ctx.moveTo(-20, groundY + 28);
  ctx.lineTo(worldWidth + 20, groundY + 28);
  ctx.stroke();
}

export interface DrawBirdOptions {
  centerX: number;
  centerY: number;
  radius: number;
  skin: BirdSkin;
  playerImage: HTMLImageElement | null;
  rotation: number;
  squashFactor?: number;
  isShocked?: boolean;
  hasShield?: boolean;
  pulseTime?: number;
}

export function drawBirdCharacter(
  ctx: CanvasRenderingContext2D,
  opts: DrawBirdOptions,
): void {
  const {
    centerX,
    centerY,
    radius,
    skin,
    playerImage,
    rotation,
    squashFactor = 1,
    isShocked = false,
    hasShield = false,
    pulseTime = 0,
  } = opts;

  const imgLoaded = Boolean(playerImage && playerImage.complete && playerImage.naturalWidth > 0);
  const aspect = imgLoaded
    ? playerImage!.naturalWidth / Math.max(1, playerImage!.naturalHeight)
    : 1;
  const halfH = radius * 1.18;
  const halfW = halfH * aspect;

  if (hasShield) {
    const pulse = 1.24 + 0.06 * Math.sin(pulseTime * 7);
    const auraW = halfW * pulse;
    const auraH = halfH * pulse;
    drawRoundedRectPath(ctx, centerX - auraW, centerY - auraH, auraW * 2, auraH * 2, 12);
    ctx.fillStyle = withAlpha(THEME_COLORS.ShieldCyan, 0.35);
    ctx.fill();
    ctx.lineWidth = 2.5;
    ctx.strokeStyle = 'rgba(255, 255, 255, 0.85)';
    ctx.stroke();
  }

  ctx.save();
  ctx.translate(centerX, centerY);
  ctx.rotate((rotation * Math.PI) / 180);
  ctx.scale(1 / squashFactor, squashFactor);

  if (imgLoaded && playerImage) {
    ctx.drawImage(playerImage, -halfW, -halfH, halfW * 2, halfH * 2);
  } else {
    // Fallback vector bird while image decodes
    ctx.fillStyle = skin.bodyLight;
    ctx.beginPath();
    ctx.arc(0, 0, radius, 0, Math.PI * 2);
    ctx.fill();
    ctx.lineWidth = 2.5;
    ctx.strokeStyle = skin.bodyDark;
    ctx.stroke();
  }

  if (isShocked) {
    ctx.fillStyle = 'rgba(255, 0, 0, 0.22)';
    ctx.fillRect(-halfW, -halfH, halfW * 2, halfH * 2);
  }

  ctx.restore();
}
