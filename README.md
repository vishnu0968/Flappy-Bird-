# Birdy Bird (React Edition)

A polished, responsive Flappy Bird style arcade game rewritten in React, TypeScript, Tailwind CSS, and HTML5 Canvas.

## Features

- **60fps+ Delta-Time Physics**: Smooth gravity, flap impulses, squash-and-stretch animation, forgiving circular hitbox, and moving pipes at higher scores (`12+`).
- **Dynamic Day / Sunset / Night Cycle**: Smooth sky transitions every 10 points with twinkling stars, sun/moon orb, lit city skyline windows, parallax bushes, and scrolling turf.
- **Collectibles & Power-Ups**: Spinning coins, Shield orbs (survives one pipe collision with brief invulnerability), and Slow-Mo orbs (4.5s speed reduction).
- **Rewards Shop**: Unlockable playable characters (`0..7`) and custom voice packs (`0..10`) with Web Audio API OGG playback and procedural SFX synthesis.
- **Stats & Missions**: Persistent career stats, Bronze/Silver/Gold/Platinum medals, and 8 unlockable coin-reward achievements stored in `localStorage`.
- **Responsive Input**: Mouse/touch tap-to-flap, keyboard (`Space`, `ArrowUp`, `Enter`, `Escape`), sound/haptics toggles, and Web Share / clipboard score sharing.

## Development

```bash
npm install
npm run dev
```

## Build & Lint

```bash
npm run build
npm run lint
```
