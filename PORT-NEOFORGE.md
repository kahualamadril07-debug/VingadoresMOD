# 🔧 PORT COMPLETO — FiskHeroes 2.4.0 (1.7.10 → NeoForge 1.21.1)

> Pedido do usuário: **apagar tudo e fazer o mod para NeoForge 1.21.1**.
> Port fiel: **sem mudar nada do mod, sem adicionar nada — somente um port**.
> Autor original: **FiskFille** (créditos e estrutura preservados).

## 📦 O QUE É O MOD (inventário real do jar original)

| Parte | Tamanho | O que é |
|---|---|---|
| `heroes` | 2039 classes | Sistema central: heróis, poderes, trajes, fórmulas, mercado |
| `fisktag` | 259 classes | Armor-stands de herói / exibições |
| `gameboii` | 85 classes | Emulador de Game Boy dentro do mod (item jogável) |
| `fsk` | 22 classes | VM de bytecode própria (instruções `.fsk`) |
| `bookapi` | 19 classes | Sistema de livros-guia |
| `asm` | — | Coremod (SHLoadingPlugin) + Access Transformer |
| assets | 2884 arquivos | Engine de JavaScript (renderers `.js`), modelos, shaders, sons |
| heropack.json | — | Sistema de datapacks ("heropacks", packFormat 1) |

Fonte descompilada preservada em `mod-analysis/fisk-src/` (1885 arquivos `.java`).

## 🎯 PLATAFORMA NOVA

- **NeoForge 21.1.x** para **Minecraft 1.21.1** (Java 21, mapeamentos oficiais Mojang)
- Projeto: `fisk-neoforge-1.21.1/`
- Build via GitHub Action (compila + smoke de servidor real: `runServer` com procura de `"Done ("`)

## 📋 FASES (cada fase termina com build + execução real)

1. **Fase 1 — FUNDAÇÃO** ✅ (este commit): projeto NeoForge 1.21.1 compila, classe principal `FiskHeroes` portada fiel (MODID `fiskheroes`, 7 abas criativas, proxy sided, config), servidor dedicado sobe limpo (`Done (`).
2. **Fase 2 — REGISTROS**: blocos (`ModBlocks`), itens (`ModItems`), poções (`SHPotions`), entidades, sons, config completa (`SHConfig`/`SHWorldConfig`/`SHClientConfig`/`SyncedConfig`), comandos (Brigadier fiel dos 7 originais), abas criativas com ícones reais.
3. **Fase 3 — CONTEÚDO**: sistema de heróis (`Hero`, `HeroRegistry`, `LegacyHeroManager`, `ItemHeroArmor`), trajes, poderes, fórmulas, mercado (`marketplace`), heropacks (`HeroPackEngine`), conexões (`util/connection`).
4. **Fase 4 — CLIENTE**: renderers de entidades/blocos/itens, GUIs (inventários, livro, marketplace, config, heropacks), keybinds, sons, overlay.
5. **Fase 5 — SISTEMAS ESPECIAIS**: `gameboii` (emulador de Game Boy), `fsk` (VM de bytecode), `bookapi` (livros), `asm` (hook/transformers — adaptados aos eventos do NeoForge).
6. **Fase 6 — ASSETS**: 2884 arquivos de assets (texturas, modelos, sons, shaders, engine `.js` fiel).
7. **Fase 7 — REDE + DATAPACKS**: rede (CustomNetworkWrapper → payloads NeoForge), heropacks datapacks, integrações (battlegear2).
8. **Fase 8 — VERIFICAÇÃO TOTAL**: build 2×, smoke de servidor 2×, sem crash, sem bug — e entrega do jar.

## ⚠️ DECISÕES DE PORT (fidelidade 1:1)

- Nomes originais preservados (`FiskHeroes`, `CommonProxy`, `SHConfig`, `MODID = "fiskheroes"`).
- Métodos de ciclo de vida com nomes fiéis (`construction`, `preInit`, `init`, `postInit`, `serverStart`) adaptados aos eventos do NeoForge (`FMLConstructModEvent`, `FMLCommonSetupEvent`, `RegisterCommandsEvent`).
- `@SidedProxy` → seleção por `FMLEnvironment.dist` (ClientProxy/ServerProxy fiéis).
- Abas criativas: nomes originais (`fiskheroes`, `fiskheroes.items`, `fiskheroes.blocks`, `fiskheroes.equipment`, `fiskheroes.archery`, `fiskheroes.firearms`, `fiskheroes.display`); ícones reais entram na fase 2 com `ModItems`/`ModBlocks`.
- Coremod/ASM do 1.7.10: hooks fiéis adaptados ao sistema de eventos/AT do NeoForge (fase 5).


---
## PROGRESSO

### Fase 1 — CONCLUÍDA E VERIFICADA (run 51739365031)
Fundacao: projeto NeoForge 1.21.1, classe principal fiel, proxies, CI com build + smoke de servidor real.

### Fase 2 — EM ANDAMENTO
**Lote 1 — CONCLUÍDO E VERIFICADO (run 51747433462, VERDE, 11m42s):**
- RegistryBuilder fiel (API original preservada: block(name).ore().tab().item().tile().register(block))
  Adaptacao de plataforma 1.21.1: registros via RegisterEvent (registry congelado fora dele) — mesmos call sites e nomes.
- Material compat fiel 1.7.10 -> BlockBehaviour.Properties (todos os valores originais preservados)
- 41 classes de bloco portadas (valores de hardness/resistance/lightLevel originais preservados)
- ModBlocks: 70 registros com nomes identicos (tutridium_ore, display_stand_top, holographic_display_stand, ...)
- ModItems: ~90 registros com nomes identicos (armas, armaduras de heroi, materias-primas, comidas, ...)
- 16 TileEntities (estrutura fiel; comportamento completo na fase 3)
- Pocoes: spaceBreathing (cor 45695, icone (0,0), lang potion.fiskheroes.spaceBreathing — fieis)
- Config COMPLETA: SHConfig + SHWorldConfig + SHClientConfig + SyncedConfig
  (categorias Internal/Client/General/World/IDs, nomes/comentarios/defaults/ranges/enums originais integrais)
- Abas criativas com ICONES REAIS (metahumanLog, tutridiumGem, tutridiumBlock, captainAmericasShield,
  compoundBow, bullet, displayStand) + membros registrados em cada aba (fiel)
- Verificacao real: build + jar + SERVIDOR DEDICADO sobe limpo ("Done (") com tudo carregado

**Proximos lotes da Fase 2:** comandos Brigadier (7 comandos originais), SHSounds (sons), entidades/projeteis.

**Lote 2 — CONCLUÍDO E VERIFICADO (run 51751562897, VERDE):**
- 7 comandos originais portados para Brigadier (nativos 1.21.1) com sintaxe, permissoes e chaves
  de traducao originais preservadas: /speedxp, /seemartians, /suit, /stateffect, /fiskheroes
  (reload/rules/structure/fabricator), /forceslow e /heropacks (apenas servidor dedicado,
  condicao fiel do original — CommandSelection.name().contains("DEDICATED"))
- CommandSH base fiel (PERM_NONE/LTD/OPANY/OPPLAYER/CONSOLE, helpers de feedback/estilo)
- CommandSuit com todas as chaves NBT originais (Id, Random/TierBias, Iterate, Seed, Equip, Force,
  Durability, Equipment) e a mensagem fiel bloqueando o traje spodermen
- SHSounds: 56 sons originais registrados com identificadores fieis (fiskheroes:block.pizza.dig etc.)
- SoundType BLOCK_PIZZA fiel (break/step = sons originais do pizza)
- Verificacao real: build + jar + SERVIDOR DEDICADO sobe limpo ("Done (") com comandos e sons carregados

**Proximo lote da Fase 2 (final):** entidades/projeteis + traducoes (en_US/pt_BR originais) — depois fase 3.
