# Sentinela Viewer — web 3D (Vite + Three.js)

Viewer dos modelos, animações e efeitos do mod **sem abrir o Minecraft**.

## Uso
- `npm install` · `npm run dev` → http://localhost:5173
- Os assets são lidos (somente leitura) de `sentinela-forge-1.20.1/src/main/resources/assets/sentinela/`.

## Abas
- **🧍 Modelos** — Míssil, Soldado da Terra 2, O Vazio e Sentinela com textura + glowmask e as 16 animações GeckoLib reais (idle, walk, fly, punch, boost…). Play/pausa, velocidade, grade, órbita.
- **✨ Efeitos** — ring (anel do force field), streak (rastro/muzzle), glow (halo), grid (casca do campo), terra2_fire (planeta em chamas), com tamanho/velocidade/loop.
- **🌑 Céu** — 3 presets (Invasão vermelha, Crepúsculo da Terra 2, Vazio estelar) com névoa, estrelas, Terra 2 e riscos, usando as texturas `environment/*` do mod.

## Motor
- `src/geo.js` — parser GeckoLib/Bedrock 1.12 (cubos, UV por face, hierarquia de ossos com pivot absoluto, rotação ZYX).
- `src/anim.js` — player de animação (keyframes `{vector, easing}`, wrapRotation, loop true/false/hold_on_last_frame).
- `scripts/check.mjs` — teste de sanidade em Node (`node scripts/check.mjs`).
