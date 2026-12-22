# PESQUISA — Animações de VOO para mods de herói Minecraft (1.20.1 Forge)

## O que existe (fontes pesquisadas)

### 1. playerAnimator (KosmX) — a biblioteca padrão (171M downloads!)
- `player-animation-lib-forge-1.0.2-rc1+1.20.jar` (Forge 1.20.1 existe!).
- Anima o modelo do jogador por keyframes (formato Emotecraft/GeckoLib JSON).
- Depende de instalar a biblioteca junto (mais um jar pro jogador).
- Autor parou o desenvolvimento (indica PAL para projetos novos).

### 2. MAN OF TOMORROW (mod do Superman, 1.20.1 Forge) — referência de qualidade
- Poses de voo CINEMATOGRÁFICAS: **decolagem carregada, hover, cruzeiro, boost,
  mergulho de cabeça, boom sônico, aterrissagem em 3 pontos com capa**.
- Usa Player Animator + bendy-lib; câmera over-the-shoulder nos ataques.
- Cada poder tem animação feita à mão + som.

### 3. Better Player Animation (client-side, sem biblioteca)
- Animações de **voo criativo parado e em movimento**, aterrissagem (queda 5+),
  idle, escada, combos de soco. "No extra animation library required".

### 4. Custom Player Animations (CPA)
- Substitui animações vanilla por JSON customizável (idle, andar, voar, planar).

## O que faz essas animações boas (copiar pro Sentinela)
1. **Pose de cruzeiro estilo Superman**: corpo quase horizontal, braços à frente.
2. **Hover**: corpo ereto, braços levemente abertos, pernas suspensas.
3. **Transições suaves** (interpolação entre poses, nunca snap).
4. **Decolagem** com partículas/onda; **aterrissagem de herói** em 3 pontos.
5. **Rastro de velocidade** (partículas) + boom sônico no boost.
6. Suíte renderizada na MESMA pose que o corpo (roupa acompanha).

## Decisão do projeto
O Sentinela já tem MIXIN no build (`sentinela.mixins.json`) — dá pra animar o
modelo do jogador SEM dependência nova (jar único pro jogador).
Implementação própria (procedural, com lerp suave):
- Pose de VOAO (cruzeiro/hover) quando `abilities.flying` com capacete herói;
- Rastro dourado voando; onda na decolagem; aterrissagem com impacto (futuro).
