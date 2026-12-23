# 🔧 PORT COMPLETO — FiskHeroes 2.4.0 (1.7.10 → 1.20.1)

> Pedido do usuário: **port completo, sem mudar nada, sem adicionar nada**. Apenas port.

## 📦 O QUE É O MOD (inventário real do jar que você enviou)

| Parte | Tamanho | O que é |
|---|---|---|
| `heroes` | 2039 classes | Sistema central: heróis, poderes, trajes, fórmulas, mercado |
| `fisktag` | 259 classes | Armor-stands de herói / exibições |
| `gameboii` | 85 classes | **Emulador de Game Boy** dentro do mod (item jogável!) |
| `fsk` | 22 classes | **VM de bytecode própria** (instruções `.fsk` = animações/lógica) |
| `bookapi` | 19 classes | Sistema de livros-guia |
| `asm` | — | **Coremod** (SHLoadingPlugin) + Access Transformer |
| assets | 2884 arquivos | **Engine de JavaScript** (renderers `.js` de verdade!), modelos, shaders, sons |
| heropack.json | — | Sistema de datapacks ("heropacks", packFormat 1) |

**Autor original: FiskFille** (créditos mantidos — "sem mudar nada" inclui manter tudo como está).

## ❓ OS DATAPACKS PRECISAM SER PORTADOS?

**Resposta: NÃO — se o port for 100% fiel (que é exatamente o que você pediu).**

O FiskHeroes tem sistema próprio de datapack chamado **heropack** (`heropack.json` + `assets/` + `data/` + `renderers/*.js` + animações `.fsk`). O **Sind 2.2.0 é um heropack** dessa estrutura.

Se portarmos o mod **sem mudar nada**, o formato dos heropacks continua idêntico:
- os `.js` continuam rodando na engine JS portada
- os `.fsk` continuam rodando na VM FSK portada
- o `heropack.json` continua sendo lido pelo mesmo loader

→ **O Sind deve funcionar sem alteração nenhuma.** Só verificarei na prática quando o loader estiver de pé (fase 3 do plano abaixo).

## 🗺️ FASES DO PORT (ordem de dependência)

1. **Descompilar** o jar (2424 classes) → fontes legíveis *(em andamento via CI)*
2. **Esqueleto 1.20.1** (`fisk-forge-1.20.1/`) + pipeline de build no CI
3. **Núcleo**: registro do mod, rede (SimpleNetworkWrapper → payloads), dados persistentes (IExtendedEntityProperties → capabilities), configuração
4. **Engine FSK** (VM de bytecode) + **engine JS** (renderers) — o coração de tudo
5. **Sistema de heróis**: heropack loader, registro de heróis, fórmulas, poderes
6. **Batfish/renderização**: modelos, animações `.fsk`, camadas de armadura, shaders
7. **Sistemas de apoio**: BookAPI, FiskTag, GameBoii, marketplace
8. **Coremod → Mixin/ASM 1.20.1** + compat NEI→JEI (só o necessário pra compilar)
9. **Testes**: herói padrão + **Sind como heropack** (a prova de fogo!)

## ⚠️ TRANSPARÊNCIA HONESTA

- São **2424 classes de 1.7.10** → 1.20.1 (Java 6→17, Forge reescrito, renderização GL11→PoseStack, GUI redesenhada, registros novos...). É um port **enorme** — o maior trabalho que já pegamos aqui.
- "Sem mudar nada" = nenhum conteúdo novo, nenhuma mudança de gameplay — só o esforço de compatibilidade de API que TODO port exige.
- Vamos em fases, com build verde a cada etapa. Cada fase entregue fica funcionando.

---

## PROGRESSO DO PORT (atualizado conforme as fases passam no CI)

- [x] Fase 1 — Descompilar (1885 .java)
- [x] Fase 2 — Esqueleto + CI verde + smoke test automático (servidor Forge sobe e checa crash A CADA BUILD)
- [~] Fase 3 — Núcleo:
  - [x] 15 utilitários puros (ArrayStack, BackupList/Map, Pair, Triple, Navigator...)
  - [x] Vec3Container
  - [x] Config completo e fiel: Configuration/Property (reimplementação 1.7.10), SHConfig, SHWorldConfig, SyncedConfig (mesmas chaves/padrões)
  - [x] Rede 1.7.10 recriada sobre SimpleChannel: IMessage, IMessageHandler, MessageContext, AbstractMessage, CustomNetworkWrapper, FiskNetworkWrapper, TargetPoint (codec compartilhado fiel ao original)
  - [x] MessageOnGround (1ª mensagem)
  - [x] Proxies (Common/Client/Server) + classe principal FiskHeroes (ciclo de vida moderno, config fiskheroes.cfg, 1º de abril, battlegear check)
  - [x] **VERIFICADO: build verde + servidor Forge sobe com o mod e carrega sem crash (run 51396228162)**
  - [x] Sistema de registros fiel (FiskDelegate/FiskRegistryEntry/SimpleRegistryBase/IntIdentityMap/FiskSimpleRegistry/FiskRegistryNumerical) — VERIFICADO rodando (run 51398721734)
  - [x] Utilitários: FiskMath, FileHelper, SHFormatHelper, NBTTagPredicate, Vectors, Raytrace
  - [x] MovingObjectPosition do 1.7.10 recriada fielmente (inclui campos subHit/hitInfo que o Forge 1.7.10 adicionava — descoberto analisando o bytecode do jar!)
  - [x] Dependencia javax.vecmath embutida no jar (MC 1.7.10 embutia; 1.20.1 nao tem)
  - [x] **VERIFICADO: build verde + servidor sem crash (run 51402412928)**
  - [ ] Demais ~49 mensagens de rede (entram com seus sistemas nas fases 4-7)
  - [ ] Registro de itens/blocks/entidades (fase 5)
- [~] Fase 4 — Engines:
  - [x] Engine FSK COMPLETA (Compiler, Script, ScriptScanner, Var, Reconstructor, insn/* — 14 arquivos 1:1, Java puro)
  - [ ] Engine JavaScript (Nashorn -> Rhino/GraalJS — requer decisao na fase 5/6)
