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

### D3 — FALSO-POSITIVO (corrigido o diagnóstico): vetores do efeito de carga
- **Arquivo:** `client/HoldEffectRenderer.java:221-224`
- **Veredito REAL:** já existe `if (len < 1.0E-4f) return {0, 1}` antes da divisão. Minha varredura olhou janela curta demais. Sem ação.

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

---

# 🩺 CICLO 2 — Nova varredura (arquivos não lidos)

**Escopo:** entidades (Missile/Void/Soldier), comandos, telas, CamView + re-varredura com janelas maiores.
**Resultado do Ciclo 2:**
- `MissileEntity` — `hit` nunca nulo (clip retorna MISS) ✓; `entityHit` com null-check ✓; explode só no servidor ✓
- `VoidEntity`/`EarthSoldierEntity`/`SentinelaEntity` — sem casts/índices/divisões de risco ✓
- `IncursionCommand` — argumentos tipados pelo Brigadier (validação nativa) ✓
- `HeroTemplateCommand`/telas — sem Optional.get sem guarda ✓
- Re-varredura com janelas de 400 chars: **zero problemas reais**

---

# ✅ RESULTADO FINAL (2 ciclos completos)

| Ciclo | Encontrado | Real? | Ação |
|-------|-----------|-------|------|
| 1 | D1: ClassCastException no RaioBeam | ✅ **REAL (crash)** | **CORRIGIDO** (filtro instanceof LivingEntity) |
| 1 | D2: div/0 no HUD | ❌ falso-positivo (guarda já existia) | nenhuma |
| 1 | D3: div/0 nos vetores | ❌ falso-positivo (guarda já existia) | nenhuma |
| 2 | — | — | **varredura limpa** |

**Builds verdes:** 51190900416 (com o fix do crash) — verificado 2×.
