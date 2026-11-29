import {
  BirdSkin,
  CloudEntity,
  CoinEntity,
  FloatingTextEntity,
  GameState,
  GameWorldSnapshot,
  getPipeBottomTopY,
  getPipeTopHeight,
  ParticleEntity,
  PipeEntity,
  PowerUpEntity,
  PowerUpType,
  THEME_COLORS,
  WORLD_CONFIG,
} from '../model/gameModels';

export enum PhysicsEvent {
  SCORED = 'SCORED',
  COIN_PICKUP = 'COIN_PICKUP',
  POWER_UP_PICKUP = 'POWER_UP_PICKUP',
  SHIELD_SAVED = 'SHIELD_SAVED',
  CRASHED = 'CRASHED',
  NEW_BEST = 'NEW_BEST',
}

export interface PhysicsStepResult {
  world: GameWorldSnapshot;
  events: Set<PhysicsEvent>;
  crashed: boolean;
}

function clamp(val: number, min: number, max: number): number {
  return Math.max(min, Math.min(max, val));
}

export class PhysicsEngine {
  private readonly gravity = WORLD_CONFIG.GRAVITY;
  private readonly flapVelocity = WORLD_CONFIG.FLAP_VELOCITY;
  private readonly maxFallVelocity = WORLD_CONFIG.MAX_FALL_VELOCITY;
  private readonly birdRadius = WORLD_CONFIG.BIRD_RADIUS;
  private readonly hitboxForgiveness = WORLD_CONFIG.HITBOX_FORGIVENESS;
  private readonly groundY = WORLD_CONFIG.GROUND_Y;

  private entityIdCounter = 1;
  private distanceSinceLastPipe = WORLD_CONFIG.PIPE_SPAWN_SPACING * 0.55;
  private totalElapsed = 0;

  resetRun(): void {
    this.distanceSinceLastPipe = WORLD_CONFIG.PIPE_SPAWN_SPACING * 0.55;
  }

  applyFlap(world: GameWorldSnapshot, skin: BirdSkin): GameWorldSnapshot {
    const flapParticles: ParticleEntity[] = Array.from({ length: 6 }, (_, idx) => ({
      x: world.birdX - 10 + Math.random() * 12,
      y: world.birdY + 6 + Math.random() * 10,
      vx: -55 - Math.random() * 65,
      vy: 40 + Math.random() * 85,
      radius: 3.5 + Math.random() * 3.5,
      color: idx % 2 === 0 ? skin.trailColor : '#FFFFFF',
      alpha: 1,
      life: 0.45,
      maxLife: 0.45,
    }));

    return {
      ...world,
      birdVelocity: this.flapVelocity,
      birdRotation: -26,
      squashFactor: 1.18,
      particles: [...world.particles, ...flapParticles].slice(-70),
    };
  }

  step(
    world: GameWorldSnapshot,
    gameState: GameState,
    skin: BirdSkin,
    highScore: number,
    rawDtSeconds: number,
  ): PhysicsStepResult {
    if (gameState === GameState.PAUSED) {
      return { world, events: new Set(), crashed: false };
    }

    const dt = clamp(rawDtSeconds, 0.001, 0.04);
    this.totalElapsed += dt;

    const updatedClouds = this.advanceClouds(world.clouds, world.worldWidth, dt);
    const nextBlinkTimer = world.blinkTimer + dt;
    const blinking = nextBlinkTimer % 3.6 > 3.44;
    const decayedShake = Math.max(0, world.screenShake - dt * 36);
    const decayedFlash = Math.max(0, world.flashAlpha - dt * 2.8);
    const recoveredSquash =
      world.squashFactor + (1 - world.squashFactor) * Math.min(1, dt * 12);
    const updatedParticles = this.advanceParticles(world.particles, dt);
    const updatedTexts = this.advanceFloatingTexts(world.floatingTexts, dt);

    if (gameState === GameState.START || gameState === GameState.GET_READY) {
      const bobY = this.groundY * 0.45 + Math.sin(this.totalElapsed * 4.2) * 14;
      const idleSpeed = WORLD_CONFIG.BASE_PIPE_SPEED * 0.45;
      return {
        world: {
          ...world,
          birdY: bobY,
          birdRotation: Math.sin(this.totalElapsed * 4.2) * 5,
          wingPhase: world.wingPhase + dt * 11,
          squashFactor: recoveredSquash,
          blinkTimer: nextBlinkTimer,
          isBlinking: blinking,
          groundOffset: (world.groundOffset + idleSpeed * dt) % 48,
          cityOffset: (world.cityOffset + idleSpeed * 0.16 * dt) % 320,
          bushOffset: (world.bushOffset + idleSpeed * 0.38 * dt) % 180,
          clouds: updatedClouds,
          particles: updatedParticles,
          floatingTexts: updatedTexts,
          screenShake: decayedShake,
          flashAlpha: decayedFlash,
        },
        events: new Set(),
        crashed: false,
      };
    }

    if (gameState === GameState.GAME_OVER) {
      let ny = world.birdY;
      let nv = world.birdVelocity;
      let nRot = world.birdRotation;
      const floorY = this.groundY - this.birdRadius;
      if (ny < floorY) {
        nv = Math.min(this.maxFallVelocity, nv + this.gravity * dt);
        ny = Math.min(floorY, ny + nv * dt);
        nRot = Math.min(90, nRot + 340 * dt);
      }
      return {
        world: {
          ...world,
          birdY: ny,
          birdVelocity: nv,
          birdRotation: nRot,
          squashFactor: recoveredSquash,
          blinkTimer: nextBlinkTimer,
          isBlinking: false,
          clouds: updatedClouds,
          particles: updatedParticles,
          floatingTexts: updatedTexts,
          screenShake: decayedShake,
          flashAlpha: decayedFlash,
        },
        events: new Set(),
        crashed: false,
      };
    }

    // GameState.PLAYING
    return this.stepPlaying(
      dt,
      world,
      skin,
      highScore,
      updatedClouds,
      updatedParticles,
      updatedTexts,
      nextBlinkTimer,
      blinking,
      decayedShake,
      decayedFlash,
      recoveredSquash,
    );
  }

  private stepPlaying(
    dt: number,
    w: GameWorldSnapshot,
    skin: BirdSkin,
    highScore: number,
    updatedClouds: CloudEntity[],
    updatedParticles: ParticleEntity[],
    updatedTexts: FloatingTextEntity[],
    nextBlinkTimer: number,
    blinking: boolean,
    decayedShake: number,
    decayedFlash: number,
    recoveredSquash: number,
  ): PhysicsStepResult {
    const events = new Set<PhysicsEvent>();
    const slowMoLeft = Math.max(0, w.slowMoRemaining - dt);
    const invulnLeft = Math.max(0, w.invulnTimer - dt);
    const speedMultiplier = slowMoLeft > 0 ? 0.62 : 1;
    const pipeSpeed =
      Math.min(WORLD_CONFIG.MAX_PIPE_SPEED, WORLD_CONFIG.BASE_PIPE_SPEED + w.runScore * 2.2) *
      speedMultiplier;

    let newVelocity = Math.min(this.maxFallVelocity, w.birdVelocity + this.gravity * dt);
    let newBirdY = w.birdY + newVelocity * dt;

    if (newBirdY < this.birdRadius) {
      newBirdY = this.birdRadius;
      if (newVelocity < 0) newVelocity = 0;
    }

    const targetRotation =
      newVelocity < 0
        ? -26
        : clamp((newVelocity / this.maxFallVelocity) * 115 - 15, -22, 90);
    const newRotation =
      w.birdRotation + (targetRotation - w.birdRotation) * Math.min(1, dt * 10);
    const wingRate = newVelocity < 80 ? 20 : 10;

    let runScore = w.runScore;
    let runCoins = w.runCoins;
    let hasShield = w.hasShield;
    let newSlowMo = slowMoLeft;
    let newInvuln = invulnLeft;
    let shake = decayedShake;
    const flash = decayedFlash;
    const extraParticles: ParticleEntity[] = [];
    const extraTexts: FloatingTextEntity[] = [];

    this.distanceSinceLastPipe += pipeSpeed * dt;
    const movedPipes: PipeEntity[] = [];

    for (const pipe of w.pipes) {
      const nx = pipe.x - pipeSpeed * dt;
      if (nx + pipe.width < -20) continue;

      const newPhase = pipe.oscillatePhase + pipe.oscillateSpeed * dt;
      const nextGapY = pipe.isMoving
        ? clamp(
            pipe.baseGapCenterY + Math.sin(newPhase) * pipe.oscillateRange,
            180,
            this.groundY - 180,
          )
        : pipe.gapCenterY;

      let isScored = pipe.scored;
      if (!isScored && nx + pipe.width / 2 < w.birdX) {
        isScored = true;
        runScore += 1;
        events.add(PhysicsEvent.SCORED);
        extraTexts.push({
          id: this.entityIdCounter++,
          text: '+1',
          x: w.birdX + 18,
          y: newBirdY - 36,
          color: '#FFFFFF',
          life: 0.85,
          maxLife: 0.85,
        });
      }

      movedPipes.push({
        ...pipe,
        x: nx,
        gapCenterY: nextGapY,
        oscillatePhase: newPhase,
        scored: isScored,
      });
    }

    const spawnedCoins: CoinEntity[] = [];
    const spawnedPowerUps: PowerUpEntity[] = [];

    if (this.distanceSinceLastPipe >= WORLD_CONFIG.PIPE_SPAWN_SPACING) {
      this.distanceSinceLastPipe = 0;
      const gapHeight = Math.max(
        WORLD_CONFIG.MIN_GAP_HEIGHT,
        WORLD_CONFIG.BASE_GAP_HEIGHT - runScore * 1.15,
      );
      const minCenter = gapHeight / 2 + 85;
      const maxCenter = this.groundY - gapHeight / 2 - 85;
      const centerY = minCenter + Math.random() * (maxCenter - minCenter);
      const spawnX = w.worldWidth + 30;
      const shouldMove = runScore >= 12 && Math.random() < 0.38;

      movedPipes.push({
        id: this.entityIdCounter++,
        x: spawnX,
        baseGapCenterY: centerY,
        gapCenterY: centerY,
        gapHeight,
        width: WORLD_CONFIG.PIPE_WIDTH,
        scored: false,
        isMoving: shouldMove,
        oscillatePhase: Math.random() * 6.28,
        oscillateSpeed: 2.0,
        oscillateRange: 45,
      });

      if (Math.random() < 0.68) {
        spawnedCoins.push({
          id: this.entityIdCounter++,
          x: spawnX + WORLD_CONFIG.PIPE_WIDTH / 2,
          y: centerY + (Math.random() - 0.5) * (gapHeight * 0.32),
          radius: 17,
          spinPhase: Math.random() * 6.28,
          collected: false,
        });
      } else if (!hasShield && newSlowMo <= 0 && Math.random() < 0.35) {
        const type = Math.random() < 0.5 ? PowerUpType.SHIELD : PowerUpType.SLOW_MO;
        spawnedPowerUps.push({
          id: this.entityIdCounter++,
          x:
            spawnX +
            WORLD_CONFIG.PIPE_WIDTH / 2 +
            WORLD_CONFIG.PIPE_SPAWN_SPACING * 0.45,
          y: clamp(
            centerY + (Math.random() - 0.5) * 140,
            160,
            this.groundY - 160,
          ),
          type,
          radius: 20,
          bobPhase: 0,
          collected: false,
        });
      }
    }

    const hitboxR = this.birdRadius - this.hitboxForgiveness;
    const movedCoins: CoinEntity[] = [];
    for (const coin of [...w.coins, ...spawnedCoins]) {
      const nx = coin.x - pipeSpeed * dt;
      if (nx < -40 || coin.collected) continue;
      if (
        PhysicsEngine.circleIntersectsCircle(
          w.birdX,
          newBirdY,
          hitboxR,
          nx,
          coin.y,
          coin.radius + 4,
        )
      ) {
        runCoins += 1;
        events.add(PhysicsEvent.COIN_PICKUP);
        extraParticles.push(
          ...this.burstParticles(nx, coin.y, 8, 60, 150, 4, THEME_COLORS.ArcadeGold, 0.5),
        );
        extraTexts.push({
          id: this.entityIdCounter++,
          text: '+1 COIN',
          x: nx,
          y: coin.y - 24,
          color: THEME_COLORS.ArcadeGold,
          life: 0.85,
          maxLife: 0.85,
        });
      } else {
        movedCoins.push({
          ...coin,
          x: nx,
          spinPhase: coin.spinPhase + dt * 5.5,
        });
      }
    }

    const movedPowerUps: PowerUpEntity[] = [];
    for (const pu of [...w.powerUps, ...spawnedPowerUps]) {
      const nx = pu.x - pipeSpeed * dt;
      if (nx < -40 || pu.collected) continue;
      const nBob = pu.bobPhase + dt * 4;
      const ny = pu.y + Math.sin(nBob) * 10 * dt;
      if (
        PhysicsEngine.circleIntersectsCircle(
          w.birdX,
          newBirdY,
          hitboxR,
          nx,
          ny,
          pu.radius + 6,
        )
      ) {
        events.add(PhysicsEvent.POWER_UP_PICKUP);
        const puColor =
          pu.type === PowerUpType.SHIELD
            ? THEME_COLORS.ShieldCyan
            : THEME_COLORS.SlowMoViolet;
        const puLabel = pu.type === PowerUpType.SHIELD ? 'SHIELD!' : 'SLOW-MO!';
        if (pu.type === PowerUpType.SHIELD) hasShield = true;
        else newSlowMo = 4.5;
        extraParticles.push(
          ...this.burstParticles(nx, ny, 12, 80, 190, 4.5, puColor, 0.55),
        );
        extraTexts.push({
          id: this.entityIdCounter++,
          text: puLabel,
          x: nx,
          y: ny - 26,
          color: puColor,
          life: 0.85,
          maxLife: 0.85,
        });
      } else {
        movedPowerUps.push({
          ...pu,
          x: nx,
          y: ny,
          bobPhase: nBob,
        });
      }
    }

    let crashed = newBirdY + hitboxR >= this.groundY;
    if (crashed) {
      newBirdY = this.groundY - hitboxR;
    }

    if (!crashed && newInvuln <= 0) {
      for (const pipe of movedPipes) {
        const hitTop = PhysicsEngine.circleIntersectsRect(
          w.birdX,
          newBirdY,
          hitboxR,
          pipe.x,
          0,
          pipe.x + pipe.width,
          getPipeTopHeight(pipe),
        );
        const hitBottom = PhysicsEngine.circleIntersectsRect(
          w.birdX,
          newBirdY,
          hitboxR,
          pipe.x,
          getPipeBottomTopY(pipe),
          pipe.x + pipe.width,
          this.groundY,
        );
        if (hitTop || hitBottom) {
          if (hasShield) {
            hasShield = false;
            newInvuln = 1.15;
            shake = 12;
            newVelocity = this.flapVelocity * 0.65;
            events.add(PhysicsEvent.SHIELD_SAVED);
            extraParticles.push(
              ...this.burstParticles(
                w.birdX,
                newBirdY,
                16,
                110,
                270,
                5,
                THEME_COLORS.ShieldCyan,
                0.6,
              ),
            );
            extraTexts.push({
              id: this.entityIdCounter++,
              text: 'SHIELD SAVED!',
              x: w.birdX + 20,
              y: newBirdY - 36,
              color: THEME_COLORS.ShieldCyan,
              life: 0.85,
              maxLife: 0.85,
            });
          } else {
            crashed = true;
          }
          break;
        }
      }
    }

    const targetSky = (runScore / 10) % 3;
    const skyDelta = targetSky - w.skyProgress;
    const newSkyProgress =
      Math.abs(skyDelta) > 1.5
        ? targetSky
        : w.skyProgress + skyDelta * Math.min(1, dt * 1.4);
    const isNewBest = runScore > highScore;

    if (crashed) {
      events.add(PhysicsEvent.CRASHED);
      if (isNewBest && runScore > 0) events.add(PhysicsEvent.NEW_BEST);
      const crashParticles: ParticleEntity[] = Array.from({ length: 18 }, (_, idx) => {
        const angle = Math.random() * 2 * Math.PI;
        const spd = 90 + Math.random() * 190;
        return {
          x: w.birdX,
          y: newBirdY,
          vx: Math.cos(angle) * spd,
          vy: Math.sin(angle) * spd,
          radius: 4 + Math.random() * 4,
          color: idx % 2 === 0 ? skin.bodyLight : '#FFFFFF',
          alpha: 1,
          life: 0.7,
          maxLife: 0.7,
        };
      });
      return {
        world: {
          ...w,
          birdY: newBirdY,
          birdVelocity: 0,
          birdRotation: newRotation,
          wingPhase: w.wingPhase + dt * wingRate,
          squashFactor: 0.82,
          blinkTimer: nextBlinkTimer,
          isBlinking: false,
          skyProgress: newSkyProgress,
          hasShield: false,
          slowMoRemaining: 0,
          invulnTimer: 0,
          screenShake: 18,
          flashAlpha: 0.75,
          runScore,
          runCoins,
          isNewBest,
          pipes: movedPipes,
          coins: movedCoins,
          powerUps: movedPowerUps,
          particles: [...updatedParticles, ...extraParticles, ...crashParticles].slice(-90),
          floatingTexts: [...updatedTexts, ...extraTexts].slice(-12),
          clouds: updatedClouds,
        },
        events,
        crashed: true,
      };
    }

    return {
      world: {
        ...w,
        birdY: newBirdY,
        birdVelocity: newVelocity,
        birdRotation: newRotation,
        wingPhase: w.wingPhase + dt * wingRate,
        squashFactor: recoveredSquash,
        blinkTimer: nextBlinkTimer,
        isBlinking: blinking,
        groundOffset: (w.groundOffset + pipeSpeed * dt) % 48,
        cityOffset: (w.cityOffset + pipeSpeed * 0.16 * dt) % 320,
        bushOffset: (w.bushOffset + pipeSpeed * 0.38 * dt) % 180,
        skyProgress: newSkyProgress,
        hasShield,
        slowMoRemaining: newSlowMo,
        invulnTimer: newInvuln,
        screenShake: shake,
        flashAlpha: flash,
        runScore,
        runCoins,
        isNewBest,
        pipes: movedPipes,
        coins: movedCoins,
        powerUps: movedPowerUps,
        particles: [...updatedParticles, ...extraParticles].slice(-80),
        floatingTexts: [...updatedTexts, ...extraTexts].slice(-12),
        clouds: updatedClouds,
      },
      events,
      crashed: false,
    };
  }

  private advanceClouds(clouds: CloudEntity[], worldWidth: number, dt: number): CloudEntity[] {
    return clouds.map((cloud) => {
      const nx = cloud.x - cloud.speed * dt;
      return nx < -140 ? { ...cloud, x: worldWidth + 140 } : { ...cloud, x: nx };
    });
  }

  private advanceParticles(list: ParticleEntity[], dt: number): ParticleEntity[] {
    const out: ParticleEntity[] = [];
    for (const p of list) {
      const nl = p.life - dt;
      if (nl <= 0) continue;
      out.push({
        ...p,
        x: p.x + p.vx * dt,
        y: p.y + p.vy * dt,
        vy: p.vy + 240 * dt,
        life: nl,
        alpha: clamp(nl / p.maxLife, 0, 1),
      });
    }
    return out;
  }

  private advanceFloatingTexts(list: FloatingTextEntity[], dt: number): FloatingTextEntity[] {
    const out: FloatingTextEntity[] = [];
    for (const t of list) {
      const nl = t.life - dt;
      if (nl <= 0) continue;
      out.push({
        ...t,
        y: t.y - 46 * dt,
        life: nl,
      });
    }
    return out;
  }

  private burstParticles(
    x: number,
    y: number,
    count: number,
    minSpeed: number,
    maxSpeed: number,
    radius: number,
    color: string,
    life: number,
  ): ParticleEntity[] {
    const span = maxSpeed - minSpeed;
    return Array.from({ length: count }, () => {
      const angle = Math.random() * 2 * Math.PI;
      const spd = minSpeed + Math.random() * span;
      return {
        x,
        y,
        vx: Math.cos(angle) * spd,
        vy: Math.sin(angle) * spd,
        radius,
        color,
        alpha: 1,
        life,
        maxLife: life,
      };
    });
  }

  static circleIntersectsRect(
    cx: number,
    cy: number,
    r: number,
    left: number,
    top: number,
    right: number,
    bottom: number,
  ): boolean {
    const closestX = clamp(cx, left, right);
    const closestY = clamp(cy, top, bottom);
    const dx = cx - closestX;
    const dy = cy - closestY;
    return dx * dx + dy * dy < r * r;
  }

  static circleIntersectsCircle(
    cx1: number,
    cy1: number,
    r1: number,
    cx2: number,
    cy2: number,
    r2: number,
  ): boolean {
    const dx = cx1 - cx2;
    const dy = cy1 - cy2;
    const sumR = r1 + r2;
    return dx * dx + dy * dy <= sumR * sumR;
  }
}
