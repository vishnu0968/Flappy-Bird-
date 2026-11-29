import { DEFAULT_VOICE_PACK_ID, VoicePacks } from '../model/gameModels';

const SAMPLE_RATE = 44100;

class WebSoundHelper {
  private ctx: AudioContext | null = null;
  private isEnabled = true;
  private activeVoicePackId = DEFAULT_VOICE_PACK_ID;

  private jumpBuffers: (AudioBuffer | null)[] = [];
  private crashBuffers: (AudioBuffer | null)[] = [];
  private jumpCycleIndex = 0;
  private lastCrashIndex = -1;

  private activeJumpSource: AudioBufferSourceNode | null = null;
  private activeCrashSource: AudioBufferSourceNode | null = null;

  private synthCache = new Map<string, AudioBuffer>();
  private loadGeneration = 0;

  private ensureContext(): AudioContext | null {
    if (typeof window === 'undefined') return null;
    if (!this.ctx) {
      const AudioCtx =
        window.AudioContext ||
        (window as unknown as { webkitAudioContext?: typeof AudioContext }).webkitAudioContext;
      if (AudioCtx) {
        this.ctx = new AudioCtx();
      }
    }
    if (this.ctx && this.ctx.state === 'suspended') {
      void this.ctx.resume().catch(() => {});
    }
    return this.ctx;
  }

  init(): void {
    this.ensureContext();
    void this.loadVoicePack(this.activeVoicePackId);
  }

  setSoundEnabled(enabled: boolean): void {
    this.isEnabled = enabled;
    if (!enabled) {
      this.stopCrash();
      this.stopJump();
    }
  }

  setActiveVoicePack(packId: string): void {
    const normalized = VoicePacks.byId(packId).id;
    if (normalized === this.activeVoicePackId && this.jumpBuffers.length > 0) return;
    this.activeVoicePackId = normalized;
    void this.loadVoicePack(normalized);
  }

  private async loadVoicePack(packId: string): Promise<void> {
    const gen = ++this.loadGeneration;
    const pack = VoicePacks.byId(packId);
    this.stopJump();
    this.stopCrash();
    this.jumpCycleIndex = 0;
    this.lastCrashIndex = -1;
    this.jumpBuffers = new Array(pack.jumpAudioUrls.length).fill(null);
    this.crashBuffers = new Array(pack.crashAudioUrls.length).fill(null);

    const ctx = this.ensureContext();
    if (!ctx) return;

    const decodeUrl = async (url: string): Promise<AudioBuffer | null> => {
      try {
        const res = await fetch(url);
        if (!res.ok) return null;
        const arr = await res.arrayBuffer();
        return await ctx.decodeAudioData(arr);
      } catch {
        return null;
      }
    };

    const [jumps, crashes] = await Promise.all([
      Promise.all(pack.jumpAudioUrls.map(decodeUrl)),
      Promise.all(pack.crashAudioUrls.map(decodeUrl)),
    ]);

    if (gen !== this.loadGeneration) return;
    this.jumpBuffers = jumps;
    this.crashBuffers = crashes;
  }

  resetJumpCycle(): void {
    this.jumpCycleIndex = 0;
    this.stopJump();
  }

  stopJump(): void {
    if (this.activeJumpSource) {
      try {
        this.activeJumpSource.stop();
        this.activeJumpSource.disconnect();
      } catch {
        // Ignore already-stopped source
      }
      this.activeJumpSource = null;
    }
  }

  stopCrash(): void {
    if (this.activeCrashSource) {
      try {
        this.activeCrashSource.stop();
        this.activeCrashSource.disconnect();
      } catch {
        // Ignore already-stopped source
      }
      this.activeCrashSource = null;
    }
  }

  playFlap(): void {
    if (!this.isEnabled) return;
    const ctx = this.ensureContext();
    if (!ctx) return;

    if (this.jumpBuffers.length === 0) {
      void this.loadVoicePack(this.activeVoicePackId);
    }

    if (this.jumpBuffers.length > 0) {
      let targetIdx = 0;
      if (this.jumpBuffers.length >= 2) {
        const step = this.jumpCycleIndex % 5;
        this.jumpCycleIndex += 1;
        targetIdx = step < 2 ? 0 : 1; // 1st & 2nd -> 0003; 3rd, 4th & 5th -> 0004
      }
      const buf = this.jumpBuffers[targetIdx];
      if (buf) {
        this.stopJump();
        const src = ctx.createBufferSource();
        src.buffer = buf;
        src.connect(ctx.destination);
        src.onended = () => {
          if (this.activeJumpSource === src) this.activeJumpSource = null;
        };
        this.activeJumpSource = src;
        src.start();
        return;
      }
    }

    this.playSynth('flap', 95, 0.95, (t, progress) => {
      const freq = 340 + 480 * progress * progress;
      const env = Math.sin(Math.PI * progress) * Math.exp(-2.2 * progress);
      const noise = (Math.random() * 2 - 1) * 0.14 * (1 - progress);
      return (Math.sin(2 * Math.PI * freq * t) * 0.72 + noise) * env;
    });
  }

  playScore(): void {
    this.playSynth('score', 175, 0.65, (t, progress) => {
      const freq = progress < 0.42 ? 987.77 : 1318.51;
      const localP = progress < 0.42 ? progress / 0.42 : (progress - 0.42) / 0.58;
      const env = Math.exp(-4 * localP) * (1 - Math.exp(-40 * localP));
      return (Math.sin(2 * Math.PI * freq * t) * 0.7 + Math.sin(4 * Math.PI * freq * t) * 0.15) * env;
    });
  }

  playCoin(): void {
    this.playSynth('coin', 190, 0.65, (t, progress) => {
      const freq = progress < 0.35 ? 1174.66 : 1760;
      const env = Math.exp(-5 * progress);
      return (Math.sin(2 * Math.PI * freq * t) * 0.65 + Math.sin(3 * Math.PI * freq * t) * 0.2) * env;
    });
  }

  playPowerUp(): void {
    this.playSynth('powerup', 260, 0.65, (t, progress) => {
      const freq = 523.25 + 784 * progress;
      const env = Math.sin(Math.PI * progress);
      return (
        (Math.sin(2 * Math.PI * freq * t) * 0.6 +
          Math.sin(2 * Math.PI * (freq * 1.5) * t) * 0.25) *
        env
      );
    });
  }

  playShieldBreak(): void {
    this.playSynth('shieldBreak', 220, 0.75, (t, progress) => {
      const freq = 880 - 620 * progress;
      const noise = (Math.random() * 2 - 1) * 0.45 * Math.exp(-6 * progress);
      const tone = Math.sin(2 * Math.PI * freq * t) * 0.55 * Math.exp(-4.5 * progress);
      return tone + noise;
    });
  }

  playMedal(): void {
    this.playSynth('medal', 420, 0.65, (t, progress) => {
      let note = 1046.5;
      if (progress < 0.25) note = 523.25;
      else if (progress < 0.5) note = 659.25;
      else if (progress < 0.75) note = 783.99;
      const env = Math.exp(-2.5 * (progress % 0.25) * 4) * (1 - progress * 0.3);
      return (Math.sin(2 * Math.PI * note * t) * 0.65 + Math.sin(4 * Math.PI * note * t) * 0.2) * env;
    });
  }

  playCrash(): void {
    if (!this.isEnabled) return;
    this.stopJump();
    const ctx = this.ensureContext();
    if (!ctx) return;

    if (this.crashBuffers.length > 0) {
      const idx = this.pickNextCrashIndex();
      if (idx >= 0) {
        const buf = this.crashBuffers[idx];
        if (buf) {
          this.stopCrash();
          const src = ctx.createBufferSource();
          src.buffer = buf;
          src.connect(ctx.destination);
          src.onended = () => {
            if (this.activeCrashSource === src) this.activeCrashSource = null;
          };
          this.activeCrashSource = src;
          src.start();
          return;
        }
      }
    }

    this.playSynth('crash', 340, 0.85, (t, progress) => {
      const whistleFreq = 560 * Math.exp(-2.1 * progress) + 90;
      const thudFreq = 110 * (1 - 0.5 * progress);
      const whistle = Math.sin(2 * Math.PI * whistleFreq * t) * 0.5 * Math.exp(-1.5 * progress);
      const thud = Math.sin(2 * Math.PI * thudFreq * t) * 0.6 * Math.exp(-9 * progress);
      const crunch = (Math.random() * 2 - 1) * 0.35 * Math.exp(-12 * progress);
      return whistle + thud + crunch;
    });
  }

  private pickNextCrashIndex(): number {
    if (this.crashBuffers.length === 0) return -1;
    if (this.crashBuffers.length === 1) return 0;
    const candidates = this.crashBuffers
      .map((_, i) => i)
      .filter((i) => i !== this.lastCrashIndex);
    const picked = candidates[Math.floor(Math.random() * candidates.length)];
    this.lastCrashIndex = picked;
    return picked;
  }

  private playSynth(
    key: string,
    durationMs: number,
    volume: number,
    sampleFn: (t: number, progress: number) => number,
  ): void {
    if (!this.isEnabled) return;
    const ctx = this.ensureContext();
    if (!ctx) return;

    let buf = this.synthCache.get(key);
    if (!buf) {
      const numSamples = Math.floor((SAMPLE_RATE * durationMs) / 1000);
      buf = ctx.createBuffer(1, numSamples, SAMPLE_RATE);
      const data = buf.getChannelData(0);
      for (let i = 0; i < numSamples; i++) {
        const progress = i / numSamples;
        const t = i / SAMPLE_RATE;
        data[i] = Math.max(-1, Math.min(1, sampleFn(t, progress)));
      }
      this.synthCache.set(key, buf);
    }

    const src = ctx.createBufferSource();
    src.buffer = buf;
    const gain = ctx.createGain();
    gain.gain.value = volume;
    src.connect(gain);
    gain.connect(ctx.destination);
    src.start();
  }
}

export const SoundHelper = new WebSoundHelper();
