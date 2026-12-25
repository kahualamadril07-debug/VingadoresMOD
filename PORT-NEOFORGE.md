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
