# Correções e melhorias — Sentinela: Incursão (cópia corrigida)

Esta pasta (`sentinela-incursao-corrigido/`) é uma **cópia** do projeto original.
Nenhum arquivo em `sentinela-incursao/` foi alterado. Todas as correções abaixo
foram aplicadas **somente aqui**.

## Erros encontrados e corrigidos

### 1. `LICENSE` faltando (build quebrava)
- **Onde:** `build.gradle` faz `from("LICENSE")`, mas o arquivo não existia no projeto.
- **Correção:** adicionado `LICENSE` (MIT) nesta cópia.

### 2. Míssil devolvido explodia no caminho em vez de empurrar a Terra 2
- **Onde:** `entity/MissileEntity.java` — `onBlockHit`/`onEntityHit` sempre chamavam `detonate()`.
- **Problema:** se você devolvia um míssil embaixo de um teto (ou ele encostava em qualquer bloco/entidade), ele explodia sem empurrar nada e a energia era desperdiçada.
- **Correção:** míssil devolvido agora conta como "chegou" (`arriveAtEarth2()`), empurra a Terra 2 e some sem explosão.

### 3. Estado "devolvido" do míssil não chegava ao cliente
- **Onde:** `entity/MissileEntity.java` — `returned` era um `boolean` comum.
- **Problema:** o cliente nunca sabia que o míssil foi devolvido, então o rastro dourado (`END_ROD`) nunca aparecia; o estado também se perdia ao descarregar o chunk.
- **Correção:** virou `TrackedData<Boolean>` (sincronizado) + salvo em NBT (`writeNbt`/`readNbt`).

### 4. Orientação inicial do míssil espelhada
- **Onde:** `entity/MissileEntity.java` — `aim()`.
- **Problema:** `yaw = atan2(x, z)` e `pitch = atan2(y, ...)` sem os sinais do jogo (`yaw = atan2(-x, z)`, `pitch = -atan2(y, ...)`). O míssil nascia espelhado e só se corrigia no tick seguinte via `updateRotation()`.
- **Correção:** sinais corrigidos, igual à conta do `updateRotation()` do jogo.

### 5. Pose de voo aplicada em TODOS os jogadores
- **Onde:** `mixin/PlayerFlightPoseMixin.java` — checava `ClientState.flight` (que é do jogador local).
- **Problema:** quando você voava, todos os modelos ficavam na pose; quando você não voava, ninguém ficava. Além disso, o mixin referenciava uma classe do cliente.
- **Correção:** agora checa só `player.getAbilities().flying` do jogador renderizado (cada um na sua pose). Removida a dependência do `ClientState`.

### 6. Tremor de câmera fazia a mira derivar para sempre
- **Onde:** `client/SentinelaClient.java` — `shakeAndEmbers()` somava valor aleatório no `yaw`/`pitch` todo tick.
- **Problema:** é um "random walk" — a mira andava sem rumo com o tempo e brigava com o mouse.
- **Correção:** removida a mutação da rotação. O efeito agora é só visual (brasas + tinta do HUD, que já existiam).

### 7. Segurar a Terra 2 cancelava com um toque para baixo
- **Onde:** `power/PowerManager.java` — `tickHold()` setava `holding = false` se `pitch > -10`.
- **Problema:** você segurava `H`, olhava 1 segundo para baixo e tinha que apertar `H` de novo mesmo com a tecla ainda presa.
- **Correção:** olhar para baixo agora só **pausa** o empurrão (sem gastar energia); ao olhar para cima de novo, continua sozinho. Só cancela se a incursão acabar ou a energia zerar.

### 8. Dava para desligar o voo no meio do Modo Total
- **Onde:** `power/PowerManager.java` — `toggleFlight()`/`applyFlight()`.
- **Problema:** apertar `G` durante o Total desligava o voo e o jogador caía no meio da transformação.
- **Correção:** durante o Total o voo fica travado (`applyFlight` força voo se `totalTicks > 0`).

### 9. "Voo fantasma" ao reconectar
- **Onde:** `SentinelaMod.java` + `power/PowerManager.java`.
- **Problema:** se você desconectava voando, ao voltar o jogo podia manter `allowFlying = true` salvo, mas o estado novo dizia "não voando" — voo sem o poder.
- **Correção:** no `JOIN`, `PowerManager.syncAbilities()` desliga o voo se o estado diz que não está voando (exceto criativo/espectador).

### 10. Campo de força: recarga injusta + efeito piscando
- **Onde:** `power/PowerManager.java` — `forceField()` e `tick()`.
- **Problema:** a recarga de 18 s começava na ativação (então desligar na mão não adiantava nada) e o efeito de Resistência era reaplicado **todo tick** (criando objeto novo a cada tick).
- **Correção:** recarga de 10 s começa quando o campo **termina** (natural ou manual); efeito reaplicado 1x por segundo com duração de 40 ticks.

### 11. `/incursao set 0` vencia na hora
- **Onde:** `incursion/IncursionManager.java` — `setCloseness()`.
- **Problema:** setar 0 colocava a proximidade abaixo do limiar de vitória e o próximo tick encerrava a incursão como vitória.
- **Correção:** o mínimo do comando agora é `VICTORY_CLOSENESS + 0.01` (0.11).

### 12. Inimigos da incursão nunca eram removidos
- **Onde:** `incursion/IncursionManager.java` — `end()`.
- **Problema:** soldados, O Vazio e mísseis ficavam no mundo para sempre após vitória/cancelamento/impacto (acúmulo a cada incursão).
- **Correção:** `cleanupEntities()` remove todos os três tipos ao encerrar.

### 13. O Vazio nascia um por jogador + soldados sem teto
- **Onde:** `incursion/IncursionManager.java` — `onPhase()`.
- **Problema:** com 5 jogadores na fase 3, nasciam 5 chefes de 240 HP e dezenas de soldados.
- **Correção:** **um** chefe por incursão (perto do primeiro jogador) e teto total de soldados (`Config.MAX_SOLDIERS = 24`).

### 14. Mísseis e soldados nasciam dentro de blocos
- **Onde:** `incursion/IncursionManager.java` — `spawnMissileNear()` e `onPhase()`.
- **Problema:** míssil nascia a 70 blocos acima do jogador (dentro da montanha se ele estivesse em caverna) e explodia na hora; soldados nasciam no Y do jogador (dentro de parede).
- **Correção:** novo helper `safeSpawnY()` (usa `getTopPosition`) — míssil nasce acima da superfície e soldados nascem sobre o terreno.

### 15. `IMPACT_KILLS` existia mas nunca era usado
- **Onde:** `Config.java` + `incursion/IncursionManager.java`.
- **Problema:** o README dizia que o impacto mata quem não está protegido, mas o código só teleportava todo mundo.
- **Correção:** se `IMPACT_KILLS = true`, o impacto causa dano de explosão (20) antes do teleporte — quem está no Modo Total (ou criativo) sobrevive, como o README promete.

### 16. Rede fora da thread principal
- **Onde:** `SentinelaMod.java` (servidor) e `client/SentinelaClient.java` (cliente).
- **Problema:** os handlers de pacotes escreviam estado do jogo direto da thread de rede (condição de corrida com o tick/render).
- **Correção:** handlers agora usam `context.server().execute(...)` / `context.client().execute(...)`.

### 17. Comparação de dimensão com `==`
- **Onde:** `client/SentinelaClient.java` e `client/SkyRenderer.java` — `getRegistryKey() == World.OVERWORLD`.
- **Correção:** usa `.equals()` (comparação segura de `RegistryKey`).

### 18. Ordem de registro bloco/item
- **Onde:** `registry/ModBlocks.java` — registrava o item antes do bloco.
- **Correção:** bloco primeiro, depois o `BlockItem` (ordem que o jogo espera).

### 19. Dependências com `"*"` no `fabric.mod.json`
- **Onde:** `src/main/resources/fabric.mod.json` — `fabric-api: "*"` e `geckolib: "*"`.
- **Problema:** aceita qualquer versão, inclusive incompatível, e só quebra em runtime.
- **Correção:** `fabric-api >=0.116.14`, `geckolib >=4.8.2` (as versões testadas do `gradle.properties`).

### 20. Bloco quebrado não dropava nada
- **Onde:** faltava loot table para `corrupted_block`.
- **Correção:** adicionado `data/sentinela/loot_table/blocks/corrupted_block.json` (dropa o próprio bloco, com `survives_explosion`).

### 21. Comentário desatualizado no `Config`
- **Onde:** `Config.java` — dizia "25%, 50%, 75%", mas os limiares são 40/60/80.
- **Correção:** comentário atualizado + novas constantes `MAX_SOLDIERS`/`MAX_MISSILES` (antes o teto de 16 mísseis estava "mágico" no código).

## Melhorias pensadas (não aplicadas — para você decidir)

1. **Animações não usadas:** os modelos têm `attack` (soldado), `attack_slam`/`menacing_pose` (Vazio) e `punch`/`hold_earth`/`energy_pose` (Sentinela) que o código nunca toca. Dá para adicionar um segundo `AnimationController` que toca a animação de ataque quando o mob acerta (via `getAttackCooldown`/`hurtTime`).
2. **O Vazio anda no chão mas a animação é "levitate":** ele é `PathAwareEntity` (terrestre). Se a ideia é um chefe voador, troque para `FlyingMobEntity`/`PathAware` com voo, ou aceite o visual flutuante andando.
3. **Explosão do míssil destrói terreno/builds:** hoje é `createExplosion(..., 3.0, NONE)` (estilo TNT). Se quiser sem grief, troque por dano manual em entidades + partículas, sem quebrar blocos.
4. **Purificação troca o bloco original:** `purify()` substitui por grama/pedra, não pelo bloco que foi corrompido. Para não destruir builds, seria preciso guardar o bloco original (ex.: salvar em NBT do bloco corrompido) — mudança maior.
5. **Corrupção espalha para baixo também:** `randomTick` escolhe qualquer direção, inclusive para baixo (corrupção invisível embaixo do chão). Se quiser só superfície, filtre para direções horizontais/cima com céu visível.
6. **HUD sem cooldowns:** a barra mostra energia/Total, mas não os cooldowns de Rajada/Campo/Investida. Dá para mostrar 3 barrinhas pequenas com o tempo restante.
7. **Balanceamento do segurar:** segurar empurra 0.0008/tick e custa 0.5 de energia/tick (10/s). De 0.35 até 0.10 são ~15 s de segurar = 150 de energia (mais que 100) — então segurar sozinho não vence; precisa combinar com mísseis devolvidos e Total. Se achar muito grind, suba `PUSH_BASE` ou baixe `HOLD_COST` no `Config`.
8. **Persistência:** o estado da incursão e dos poderes vive só em memória (perde ao reiniciar o servidor). Dá para salvar em `PersistentData`/`SavedData`.
9. **Performance do túnel:** `HoldEffectRenderer` aloca ~1.300 `Vector3f` por frame + ribbons. Funciona, mas dá para reutilizar arrays se o FPS cair.
10. **CI só compila na `main`:** o workflow `.github/workflows/compilar.yml` (arquivo original, não mexido) só roda em push na `main`. Para testar esta cópia no CI, duplique o workflow apontando para `sentinela-incursao-corrigido/`.

## Como compilar esta cópia

1. Instale **JDK 21** e **IntelliJ IDEA**.
2. `File > Open` e escolha **esta pasta** (`sentinela-incursao-corrigido/`).
3. Rode `fabric > runClient` (ou `gradle build` com Gradle 8.12 para gerar o `.jar` em `build/libs/`).
