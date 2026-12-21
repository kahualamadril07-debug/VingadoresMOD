# Sentinela: Incursão (Fabric 1.21.1 + GeckoLib)

Você é o Sentinela. A **Terra 2** aparece no céu, desce até o impacto e solta mísseis e corrupção. Segure-a, devolva os mísseis e purifique o mundo antes que ela colida.

> **Status:** esqueleto completo, mas **ainda não foi compilado nem rodado**. O ambiente onde foi escrito não tinha acesso ao Maven. Espere corrigir um ou outro erro de compilação na primeira vez (veja "Pontos a conferir").

## Como abrir e testar

1. Instale o **JDK 21** e o **IntelliJ IDEA**.
2. `File > Open` e escolha a pasta do projeto. O IntelliJ baixa o Gradle, o Minecraft e o GeckoLib sozinho (leva alguns minutos na primeira vez).
3. Rode a tarefa Gradle `fabric > runClient`.
4. Crie um mundo com cheats e use os comandos abaixo.

### Comandos (precisam de OP)

| Comando | O que faz |
|---|---|
| `/incursao start` | Inicia a incursão (o item **Fragmento da Terra 2** também inicia) |
| `/incursao set 0.6` | Pula para uma proximidade de 0 a 1 (bom para ver o céu vermelho e o planeta enorme) |
| `/incursao missil` | Faz um míssil cair em você |
| `/incursao corromper` | Planta corrupção perto de você |
| `/incursao energia` | Enche a energia |
| `/incursao stop` | Cancela a incursão |

### Teclas (mude em Controles > Sentinela)

| Tecla | Poder |
|---|---|
| `G` | Alternar voo |
| `V` | **Devolver míssil**: pegue o míssil à sua frente (até 16 blocos) e mande de volta à Terra 2. Custa 15 de energia. Cada míssil que chega empurra a Terra 2 para longe. |
| `B` | **Modo Sentinela Total** (30 s): precisa de energia 100%. Voo rápido, força, resistência, purifica a corrupção em volta, empurra inimigos, sobrevive ao impacto. |
| `H` (segurar) | **Segurar a Terra 2**: olhe para o céu. Só funciona depois que ela passa de 35% de proximidade. Gasta energia, empurra o planeta e abre o **túnel de energia** (veja abaixo) ligando você a ele. |

## O que cada coisa faz

- **Incursão** (`incursion/IncursionManager`): a proximidade sobe sozinha até 1 em 6 minutos. Em 1 = impacto (mata quem não está no Modo Total). Abaixo de 0.10 = vitória. Fases em 40%, 60% e 80%.
- **Mísseis** (`entity/MissileEntity`): caem do céu em direção aos jogadores, cada vez mais rápido. Explodem e deixam corrupção.
- **Corrupção** (`block/`): o bloco se espalha durante a incursão e deixa lento quem pisa. O Modo Total e a vitória purificam.
- **Céu** (`client/SkyRenderer`): Terra 2 que cresce e sobe no céu, brilho laranja e rachaduras de fogo. Mais a tinta vermelha (HUD), tremor de câmera e cinzas.
- **Efeito de segurar** (`client/HoldEffectRenderer`): túnel de buraco de minhoca em funil, com malha de grade, ligando você à Terra 2; seis arcos de energia em espiral (azul-esverdeados e dourados); núcleo dourado-branco no eixo; anéis ovais pulsando nas duas bocas; faíscas vermelhas e laranjas subindo (`SentinelaClient.holdParticles`); névoa dourada na tela. Com energia alta as cores são azul/verde-água e dourado; quando a energia acaba viram laranja e vermelho. Para ajustar o visual, mexa nas constantes no topo do arquivo (`NEAR_RADIUS`, `THROAT_RADIUS`, `RIBBONS`...).
- Todos os números de balanceamento estão em `Config.java`.

## Modelos do seu pacote

Foram copiados para `src/main/resources/assets/sentinela/` (namespace trocado de `sentinelas` para `sentinela`):

- `geo/entity/*.geo.json`, `animations/entity/*.animation.json`, `textures/entity/*.png` (com `_glowmask`)
- Os `.bbmodel` originais estão em `blockbench/` para editar.

**Em uso agora:** só o **míssil** (`MissileRenderer`, com a camada de brilho `AutoGlowingGeoLayer` e a animação `boost`).
**Já nos assets, sem código ainda:** Sentinela (traje), Soldado da Terra 2 e O Vazio.

## Pontos a conferir na primeira compilação

1. `MissileRenderer.applyRotations`: a assinatura muda entre versões do GeckoLib 4. Se der erro, veja o javadoc do `GeoEntityRenderer` da versão usada e ajuste os parâmetros.
2. Se o míssil aparecer apontando para o lado errado, troque o sinal do pitch no mesmo método.
3. `SkyRenderer` assume que `context.matrixStack()` já traz a rotação da câmera (é o caso no Fabric API 0.116 para 1.21.1). Se o planeta ficar "colado" na tela em vez de no céu, é aqui.
4. `HoldEffectRenderer` monta a malha com `BufferBuilder.vertex(x, y, z).texture(u, v).color(r, g, b, a)`; se a versão dos mappings pedir outra forma de `color`, ajuste no método `vertex`. Se o túnel aparecer torto ou fora do lugar, é o mesmo caso do item 3.
5. As versões em `gradle.properties` (Fabric API `0.116.14+1.21.1`, GeckoLib `4.8.2`, Loom `1.9-SNAPSHOT`) vieram de pesquisa na web. Se alguma não resolver, use a mais próxima disponível.

## Próximos passos sugeridos

1. Soldados da Terra 2 (mob com o modelo e animações `walk`/`attack`/`portal_descend`) descendo em ondas, no gancho `IncursionManager.onPhase`.
2. Zonas de gravidade zero em cada fase (mesmo gancho).
3. Traje do Sentinela no jogador (renderer próprio com o modelo `sentinela`).
4. O Vazio como chefe, com o modelo `o_vazio`.
5. Dimensão do espaço (datapack + céu só com estrelas e a Terra 2).
6. Tingir o céu de verdade (precisa de mixin), hoje é só uma tinta na tela.
7. Salvar o estado da incursão em disco (hoje some ao fechar o mundo).
