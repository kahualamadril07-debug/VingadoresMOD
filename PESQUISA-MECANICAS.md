# PESQUISA — Mecânicas do FiskHeroes 2.4.0 + Sind 2.2.0 (análise dos arquivos)

## O que tem nos arquivos (mecânicas, sem heróis)
**FiskHeroes (jar, 2039 classes em com/fiskmods/heroes):**
- `powers/`: Beam, ChargedBeam, EnergyBolt, EnergyBlast, EnergyDischarge, Shield(3 tipos),
  Flight, Regeneration, Cooldown, Charged — poderes com CARGA e CUSTO de energia.
- `client/hud/`: HudLayout, HudElementAbility (ícones+cooldown), HudElementAlerts,
  HudElementSpeedBars, HudElementStatusEffects, HudElementUtilityBelt.
- `client/keybinds/`: KeyBinds, KeyBindingHero, KeyBindTranslator — teclas por herói.
- `client/animation/`: Animation/AnimationType/AnimationHolder + JSON — poses animadas.
- `client/pack/json/`: beam, trail, particles, sound, cloud — efeitos data-driven.
- `client/gui/nodes/`: árvore de nós (upgrades) tipo fabricador.
- `fisktag/weapon/`: Activation(Auto/Charged/Normal/PreCharged/Shield), Impact
  (Explosion/Beam/Arc/Lightning/Normal/Reflect), projéteis.
- `bookapi/`: livro-guia dentro do jogo.

**Sind 2.2.0 (zip, extensão):** `data/fabricator/nodes/*.json` + `recipes/*.json`
= FABRICADOR com árvore de melhoria data-driven (nós + receitas).

## O que FAZ SENTIDO pro SENTINEL (Sentry) — aplicado agora
1. ✅ Energia real: poderes CUSTAM energia, regeneração, fraqueza com energia baixa.
2. ✅ Poder carregável (ChargedBeam): segurar X = feixe mais grosso e forte.
3. ✅ HUD de habilidades: ícones + teclas + barra de recarga + barra de carga.
4. ✅ Alertas no HUD ("Energia baixa!", "Raio pronto!").
5. ✅ Regeneração passiva (cura lenta do Sentinela).

## Próximos (fazem sentido depois)
- Fabricador/árvore de upgrades do Sentinela (estilo Sind, data-driven em JSON).
- Livro-guia do herói (bookapi) com os controles.
- Tipos de impacto nos projéteis (explosão/arco) e trails no voo (data-driven).
