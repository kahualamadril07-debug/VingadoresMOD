# Sentinela: Incursão (Fabric 1.21.1 + GeckoLib) — cópia corrigida

Você é o Sentinela. A **Terra 2** aparece no céu, desce até o impacto e solta mísseis e corrupção. Segure-a, devolva os mísseis e purifique o mundo antes que ela colida.

> **Esta é a cópia corrigida** (`sentinela-incursao-corrigido/`). Os arquivos originais em `sentinela-incursao/` **não foram alterados**. Veja `CORRECOES.md` para a lista completa de erros encontrados e correções aplicadas.
>
> **Status:** sistemas e registros implementados no código-fonte; a compilação e o teste dentro do Minecraft ainda precisam ser executados em um ambiente com acesso ao Gradle/Maven. Não trate como `.jar` validado até passar pelo build.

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
| `R` | Rajada de energia (18 energia; dano e empurrão em inimigos à frente) |
| `F` | Campo de força (24 energia; resistência por 8 segundos, recarga de 10 segundos após terminar) |
| `C` | Investida Nova (12 energia; impulso na direção da mira) |
| `H` (segurar) | **Segurar a Terra 2**: olhe para o céu. Só funciona depois que ela passa de 35% de proximidade. Gasta energia, empurra o planeta e abre o **túnel de energia** (veja abaixo) ligando você a ele. |

## O que cada coisa faz

- **Incursão** (`incursion/IncursionManager`): a proximidade sobe sozinha até 1 em 6 minutos. Em 1 = impacto e todos os jogadores no Overworld são enviados para a dimensão Espaço. Abaixo de 0.10 = vitória. Fases em 40%, 60% e 80%.
- **Mísseis** (`entity/MissileEntity`): caem do céu em direção aos jogadores, cada vez mais rápido. Explodem e deixam corrupção.
- **Soldados da Terra 2**: agora registrados como entidades GeckoLib, aparecem em ondas nas fases e perseguem/atacam jogadores.
- **Sentinela**: o modelo também tem uma entidade de visualização/teste, invocável com `/summon sentinela:sentinela`; os poderes são aplicados ao jogador.
- **O Vazio**: chefe invocado na fase final, com vida e dano maiores.
- **Dimensão Espaço** (`sentinela:espaco`): dimensão de ilhas do End representando fragmentos de Terras destruídas; na colisão, jogadores são enviados para lá em vez de simplesmente morrerem. Entre por comandos com `/execute in sentinela:espaco run tp @s 0 120 0`.
- **Corrupção** (`block/`): o bloco se espalha durante a incursão e deixa lento quem pisa. O Modo Total e a vitória purificam.
- **Céu** (`client/SkyRenderer`): Terra 2 que cresce e sobe no céu, brilho laranja e rachaduras de fogo. Mais a tinta vermelha (HUD) e brasas caindo.
- **Efeito de segurar** (`client/HoldEffectRenderer`): túnel de buraco de minhoca em funil, com malha de grade, ligando você à Terra 2; seis arcos de energia em espiral (azul-esverdeados e dourados); núcleo dourado-branco no eixo; anéis ovais pulsando nas duas bocas; faíscas vermelhas e laranjas subindo (`SentinelaClient.holdParticles`); névoa dourada na tela. Com energia alta as cores são azul/verde-água e dourado; quando a energia acaba viram laranja e vermelho. Para ajustar o visual, mexa nas constantes no topo do arquivo (`NEAR_RADIUS`, `THROAT_RADIUS`, `RIBBONS`...).
- Todos os números de balanceamento estão em `Config.java`.

## Modelos do seu pacote

Foram copiados para `src/main/resources/assets/sentinela/` (namespace trocado de `sentinelas` para `sentinela`):

- `geo/entity/*.geo.json`, `animations/entity/*.animation.json`, `textures/entity/*.png` (com `_glowmask`)
- Os `.bbmodel` originais estão em `blockbench/` para editar.

**Em uso agora:** míssil, Soldado da Terra 2, Sentinela (entidade de visualização invocável) e O Vazio, todos com renderizadores GeckoLib. O modelo do Sentinela ainda não substitui automaticamente a skin do jogador; os poderes e HUD funcionam sobre o jogador; durante o voo, um mixin aplica uma pose de super-herói com braços estendidos e pernas recolhidas.

## Pontos a conferir na primeira compilação

1. `MissileRenderer.applyRotations`: a assinatura muda entre versões do GeckoLib 4. Se der erro, veja o javadoc do `GeoEntityRenderer` da versão usada e ajuste os parâmetros.
2. Se o míssil aparecer apontando para o lado errado, troque o sinal do pitch no mesmo método.
3. `SkyRenderer` assume que `context.matrixStack()` já traz a rotação da câmera (é o caso no Fabric API 0.116 para 1.21.1). Se o planeta ficar "colado" na tela em vez de no céu, é aqui.
4. `HoldEffectRenderer` monta a malha com `BufferBuilder.vertex(x, y, z).texture(u, v).color(r, g, b, a)`; se a versão dos mappings pedir outra forma de `color`, ajuste no método `vertex`. Se o túnel aparecer torto ou fora do lugar, é o mesmo caso do item 3.
5. As versões em `gradle.properties` usam Fabric API `0.116.14+1.21.1` e GeckoLib `4.8.2`; o plugin Fabric Loom está fixado em `1.9.2`.

## Limitações desta revisão

- O planeta Terra 2 no céu continua sendo uma representação visual em billboard; a geração da dimensão Espaço usa as ilhas do End como base.
- Os efeitos de combate usam partículas e shaders/geometry disponíveis no jogo, sem adicionar arquivos de textura de partículas. Para VFX totalmente próprios em geometria, ainda é necessária uma etapa dedicada de renderização.
- O modelo GeckoLib completo do Sentinela ainda não substitui a skin/armadura do jogador; o mixin aplica a pose de voo ao modelo padrão.
- A compilação não foi executada neste ambiente; teste com JDK 21 e corrija qualquer incompatibilidade de mappings/GeckoLib que o Gradle apontar.

As duas imagens 64x64 recebidas foram preservadas em `blockbench/referencias/` como referências. Elas não substituem automaticamente os atlas UV 128x128 usados pelos modelos GeckoLib, para evitar texturas desalinhadas.

**Compilação:** este projeto contém o Gradle, mas não inclui o executável do wrapper (`gradlew`). Para gerar o `.jar`, abra **esta pasta** (`sentinela-incursao-corrigido/`) no IntelliJ IDEA ou execute `gradle build` com Gradle 8.12 e JDK 21. O `.jar` ficará em `build/libs/`. O arquivo `LICENSE` (exigido pelo `build.gradle`) foi adicionado nesta cópia — ele faltava no original e quebrava o `jar`.
