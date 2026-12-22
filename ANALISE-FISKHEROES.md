# Como o Fisk's Superheroes e o SIND funcionam (1.7.10) e como levar as ideias para a 1.20.1

Análise feita abrindo os dois arquivos enviados (renomeados para `.png`, mas são ZIPs):

| Arquivo enviado | O que é | Conteúdo |
|---|---|---|
| `FiskHeroes-1.7.10-2.4.0.png` | O mod (`.jar`) | ~5.300 arquivos: ~2.400 classes Java, ~1.500 texturas, ~870 JSON, ~270 JS, ~80 animações `.fsk` |
| `sind2.2.0.png` | **HeroPack** "Soul Industries" (`.zip`), foco em Homem de Ferro | ~4.400 arquivos, **nenhuma classe Java**: texturas, JSON, JS, `.fsk`, `.tbl` |

> Os nomes das classes e o conteúdo dos scripts foram lidos direto dos arquivos.
> O Java não foi descompilado linha a linha: o que se diz sobre o motor vem da
> estrutura de pacotes, dos nomes das classes e de como os scripts o usam.
> Nada foi executado no jogo.

## ⚠️ Licença (leia antes de reaproveitar qualquer coisa)

O `LICENSE.txt` do SIND proíbe copiar, extrair, modificar ou usar texturas, modelos,
animações **e código** em outros projetos sem permissão escrita. No jar do FiskHeroes
não vi arquivo de licença, o que por padrão significa "todos os direitos reservados".
**Estude a técnica e recrie do zero.** Por isso nenhum arquivo deles entrou neste
repositório.

---

## 1. A grande ideia: um motor + conteúdo em arquivos

```
FiskHeroes (Java)  = MOTOR   → voo, raios, escudo, rede, animação, renderização, HUD
HeroPack (zip)     = DADOS   → cada traje: o que pode, como aparece, como se mexe
```

É por isso que o SIND adiciona dezenas de armaduras sem uma linha de Java. O próprio
FiskHeroes usa o mesmo formato para os heróis dele (`assets/fiskheroes/...`), ou seja,
o autor usa a mesma "API" que os packs usam.

## 2. O motor (o que o Java faz)

### 2.1 Coremod: alterar o Minecraft por dentro
O `MANIFEST.MF` declara `FMLCorePlugin: ...asm.SHLoadingPlugin` e `FMLAT: fiskheroes_at.cfg`.

- **44 transformadores ASM** (`asm/transformers/CT*`) reescrevem bytecode do jogo:
  `ModelBiped` (pose do boneco), `RenderPlayer`, `ItemRenderer`/`EntityRenderer`
  (1ª pessoa e câmera), `EntityPlayer`, `EntityPlayerSP` (movimento), `World`,
  `Block*` (colisão), `SoundManager`, etc.
- O código injetado chama `ASMHooks` (lógica) e `ASMHooksClient` (visual).
- O *Access Transformer* torna acessíveis campos privados (ex.: `ModelBox`).

Na 1.7.10 não havia Mixin nem eventos suficientes; por isso o ASM na mão.

### 2.2 Dados sincronizados por jogador (`common/data`, `data/var`)
Cada estado é uma `DataVar` (voando? máscara aberta? carga do raio?). O tipo mais
importante é o **float interpolado**: um número de 0 a 1 que avança por tick e é
suavizado por frame. Quase tudo que se mexe no mod é desenhado a partir desses timers.

```
tecla → servidor muda o booleano → timer vai de 0 a 1 → sincroniza
      → renderer e animação leem o timer → movimento suave
```

### 2.3 Poderes como "modificadores" (`common/hero/modifier`)
Peças prontas e configuráveis: `ControlledFlight`, `RepulsorBlast`, `ChargedBeam`,
`EnergyProjection`, `Shield`, `Transformation`, `Cooldown`, `SentryMode`,
`SizeManipulation`, imunidades etc. O traje só escolhe as peças e os números.

### 2.4 Motor de JavaScript (`pack/js`, `pack/JSHero`)
O mod roda os `.js` dos packs com o **Nashorn** (embutido no Java 8). O script recebe
objetos como `hero`, `renderer`, `entity` e `manager`, sem tocar em classes do Minecraft.

### 2.5 Renderização (`client/render/hero/effect`)
Efeitos reutilizáveis que o script cria por nome: `overlay` (camada de textura),
`model` (peça 3D extra), `booster` (chama dos propulsores), `metal_heat` (metal
incandescente), capa, asas, feixes, além de partículas, rastros e tremor de câmera.

### 2.6 O resto do "acabamento"
Pacotes de rede próprios (`Message*`), fabricador com árvore de desbloqueio, HUD,
teclas contextuais, comandos, config, integração com NEI, marketplace de packs e
um minigame (FiskTag).

## 3. Anatomia de um traje do SIND (exemplo: Mark 3)

| Peça | Arquivo (em `assets/sind/`) | Função |
|---|---|---|
| Lógica | `data/heroes/mark3.js` | nome, tier, atributos, teclas, lógica por tick |
| Poderes | `data/powers/mk3.json` | modificadores + dano, alcance, cooldown, barras do HUD |
| Visual | `renderers/heroes/mark3.js` | texturas, luzes, peças 3D, propulsores, raios |
| Texturas | `textures/heroes/mark3/` | `layer1`, `layer2`, luzes, máscara, flaps, variantes de cor |
| Modelos 3D | `models/tabula/*.tbl` | flaps, escudo, mísseis, flares (feitos no Tabula) |
| Animações | `models/animations/*.fsk` | como cada peça e o corpo se mexem |
| Feixes/partículas | `models/beams/`, `models/particles/emitters/` | aparência dos raios e faíscas |
| Sons | `events/sounds/*.json` | som, volume, pitch, condição |
| Obtenção | `data/fabricator/nodes` e `recipes` | pré-requisitos (inclui o Mark 2) e materiais |

### 3.1 O truque da reutilização
Os trajes não repetem código:

- `implement("sind:external/iron_man_base")` importa módulos (base do Homem de Ferro,
  JARVIS, pouso de herói, hulkbuster).
- `extend(...)` faz um renderer herdar outro.
- A base recebe parâmetros. No Mark 3:
  `iron_man.init(hero, 7, false, false, "SHOULDER", false, false, false, "gantry")`
  = tier 7, sem sentinela, não avançado, míssil de ombro, sem laser de braço, sem raios
  extras no clique, sem FRIDAY, montado por gantry.

Armadura nova = textura + pequeno script + JSON de poderes.

### 3.2 `heropack.json`: o manifesto
Define nome, domínio (`sind`), versão mínima do mod (2.4.0), **sons** (baixados de um
repositório no GitHub, para o zip ficar leve), alcance de cada som e **`dataVars`
novas** (`hulkbuster`, `jarvis`, `flares`, `briefcase`...). Ou seja, o pack cria
estados próprios sem Java.

### 3.3 Detalhes espertos do SIND
- **Pouso de herói**: mede a velocidade vertical; caindo rápido perto de chão sólido,
  liga um contador de 12 ticks, toca o som e sobe um timer que a animação usa.
- **Movimento sincronizado**: o script calcula `motion = posição atual - anterior`
  no servidor e envia ao cliente, para a animação não depender do valor local.
- **Repulsor com recarga**: variáveis `rep_cooldown`/`rep_timer` sobem enquanto
  atira e descem quando solta.
- **Máscara abrindo**: a textura muda (`mask_false`/`mask_true` via `.tx.json`)
  e peças separadas (placa e queixo) se movem.
- **1ª pessoa**: braço esquerdo "falso" para aparecer as duas mãos no raio.
- **Água**: apaga/troca as luzes quando o traje está submerso.

## 4. As animações (o segredo da qualidade)

### 4.1 Formato `.fsk`: fórmulas, não só keyframes
Trecho da mira do FiskHeroes:

```
{data} = curve {data}
{rightArm_rotX} @ {data} -> {head_rotX} - pi / 2
out "rotate" (-27{data}, 0, 1, 0)
```

"Conforme `data` vai de 0 a 1, o braço direito sai da pose atual e vai para onde a
cabeça aponta." `out "rotate"`, `"translate"` e `"pivot"` mexem no **jogador inteiro**.

### 4.2 Voo em camadas
`flight/iron_man.anim.json` apenas junta três arquivos:

1. `header.fsk`: calcula velocidade, direção relativa ao corpo, `strafe` e `forward`;
2. `hover/iron_man.fsk`: parado/devagar, inclina o corpo para o lado do movimento;
3. `boost/iron_man.fsk`: no impulso, **gira o corpo todo** conforme a mira
   (`-{data_1}({pitch} + 80)`) e faz a inclinação nas curvas.

Entradas: `flight_timer` e `flight_boost_timer`. Trocar de estilo (Falcão, levitar)
é só trocar um dos módulos.

### 4.3 Várias animações ao mesmo tempo
Cada uma tem nome, timer e **prioridade**: voo, mira, pouso, barrel roll e soco
convivem sem brigar. Exemplo no `utils.js`: o voo reajusta a prioridade do soco e
do arco para se combinarem corretamente.

### 4.4 Peças mecânicas
Os `.fsk` também movem partes dos modelos `.tbl`. Os flaps do Mark 3 reagem ao
`strafe` e oscilam com seno; o escudo usa várias curvas `animate2` com atrasos
diferentes, por isso as placas abrem em sequência e parecem máquina de verdade.

## 5. Por que dá certo (os princípios)

1. **Motor genérico, conteúdo em dados**: erro num traje não exige recompilar.
2. **Tudo é um timer 0→1**: som, textura, peça e pose leem o mesmo valor.
3. **Animação matemática** que reage a velocidade, mira e direção.
4. **Camadas**: textura + brilho + peças 3D + partículas + som + câmera.
5. **Herança e módulos**: 76 scripts de traje/item no SIND sem copiar e colar tudo.
6. **Servidor decide, cliente desenha.**

---

## 6. Levando para a 1.20.1 (Forge 47)

O jar e o pack **não rodam** na 1.20.1 e não há conversão automática: renderização,
registro, rede, itens e NBT foram refeitos, e o Nashorn saiu do JDK no Java 15
(a 1.20.1 usa Java 17). O que se leva é a arquitetura.

| FiskHeroes 1.7.10 | Equivalente na 1.20.1 |
|---|---|
| Coremod ASM + AT | **Mixin** + eventos do Forge + `accesstransformer.cfg` |
| `ModelBiped` patchado | Mixin em `HumanoidModel.setupAnim` (você já tem) |
| `out rotate/translate` do corpo | `PlayerRenderer.setupRotations` (mixin) ou `RenderPlayerEvent` |
| `DataVar` + pacotes | Capability + `SimpleChannel`, sincronizando para quem vê o jogador |
| Heróis em `.js` | **JSON em datapack** (`SimpleJsonResourceReloadListener`) + Java |
| Modificadores | Interface `Poder` + registro; o JSON escolhe e configura |
| `.fsk` | Seu JSON de keyframes/fórmulas, ou a lib playerAnimator |
| `.tbl` (Tabula) | Blockbench + GeckoLib (já está no projeto) ou `ModelPart` |
| Efeitos (`overlay`, luzes) | `RenderLayer` + `RenderType.eyes()` para brilhar no escuro |
| Tremor de câmera | `ViewportEvent.ComputeCameraAngles` |
| HUD e teclas | `RegisterGuiOverlaysEvent`, `RegisterKeyMappingsEvent` |
| Sons | `sounds.json` + `SoundEvent` registrado |
| Fabricador | Receitas/advancements de datapack ou bancada própria |

## 7. O seu projeto hoje (`sentinela-forge-1.20.1`)

Você já tem: Mixin configurado, `HeroOutfitLayer`, pose de voo, HUD, feixes,
partículas, rede e GeckoLib.

Lendo o código, três pontos separam sua pose de voo do nível do Fisk's
(não testei no jogo):

1. **A suavização depende do FPS.** `PlayerFlightPoseMixin` avança `0.26` a cada
   chamada de `setupAnim`, que é por frame. A 144 FPS a transição é bem mais rápida
   que a 30. Solução: timer atualizado por **tick** e interpolado com `partialTick`.
2. **A roupa pode ficar um passo à frente do corpo.** `HeroOutfitLayer` chama
   `outfit.setupAnim`, o mixin roda de novo para o mesmo UUID e avança o mesmo
   estado outra vez. A solução do item 1 também resolve este.
3. **Só o `body.xRot` gira.** No voo horizontal o tronco inclina separado dos
   membros. Como no `.fsk`, o certo é girar o jogador inteiro (`PoseStack`) e
   deixar os membros só com os ajustes finos.

## 8. Roteiro sugerido para um Homem de Ferro

1. Sistema de timers por tick, sincronizado (base de tudo).
2. Voo: hover + impulso girando o corpo inteiro; corrigir os três pontos acima.
3. Propulsores (partículas nas mãos e botas) e luzes que brilham.
4. Repulsor com braço apontando para a mira; depois o unibeam com carga.
5. Máscara abrindo e pouso de herói.
6. Trajes definidos em JSON, para a Mark seguinte custar só textura + arquivo.
7. JARVIS (mensagens/HUD), fabricador, peças mecânicas (flaps, mísseis).
