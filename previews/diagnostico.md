# 🩺 DIAGNÓSTICO DO MOD — Ciclo 1

**Escopo:** 55 arquivos Java + recursos. Varredura profunda (casts, divisões, índices, Optionals, guardas nulas, rede).

## 🔴 Problemas encontrados

### D1 — CRASH (alto): ClassCastException no Raio
- **Arquivo:** `power/RaioBeam.java:140-147`
- **Problema:** o filtro do `getEntities` checa só `e.isAlive()`, mas o código faz `((LivingEntity) e).knockback(...)`.
- **Cenário de crash:** atirar o raio perto de **mísseis, flechas, itens ou orbs** (entidades vivas que NÃO são LivingEntity) → `ClassCastException` derruba o cliente/servidor.
- **Gravidade:** crash real de jogo, fácil de reproduzir durante a incursão (mísseis caem o tempo todo!).

### D2 — GLITCH (médio): divisão por zero no HUD de recarga
- **Arquivo:** `client/AbilityHud.java:87`
- **Problema:** `(double) cd / max` com `max` derivado de `ClientState.totalTicks` (que é 0 sem herói/troca de personagem).
- **Sintoma:** barra de recarga vira NaN → retângulos com coordenadas NaN → HUD pisca/quebra visualmente.

### D3 — GLITCH (baixo): divisão por zero nos vetores do efeito de carga
- **Arquivo:** `client/HoldEffectRenderer.java` (normalização `-ty / len`)
- **Problema:** se dois pontos coincidem, `len = 0` → vértices NaN → efeito de carga some/brilha errado.

## ✅ Verificados e SEGUROS (sem ação)
- `PowerManager` — Optional com guarda `isEmpty()` ✓; casts com `instanceof` ✓
- `IncursionManager` — `players.get(0)` com guarda `!isEmpty()` ✓; `soldiersPerPlayer ≥ 2` ✓
- `SentinelaClient` — null-guard de player/level no tick ✓
- `HudRenderer`/`SkyRenderer` — guardas nulas ✓
- Rede — servidor autoritativo; cooldowns validados no servidor ✓
- Divisões por constantes (h/3, h/4, /14, /18, /40) ✓ seguras

## 🔧 Correções previstas
1. **D1:** filtro `e instanceof LivingEntity` no dano do raio.
2. **D2:** `max = Math.max(1, totalTicks)` no cálculo da barra.
3. **D3:** guarda `len < 1e-4` na normalização.

---
_Análise: D1 é o único crash de verdade — prioridade máxima. D2/D3 são glitches visuais NaN (coincidem com "ver visualmente problemas")._
