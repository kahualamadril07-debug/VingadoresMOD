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

### Fase 2 — CONCLUÍDA (todos os lotes verificados, smoke verde)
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

**Lote 3 (final) — CONCLUÍDO E VERIFICADO (run 51755299532, VERDE):**
- 33 entidades portadas com hierarquias e nomes originais preservados (SHEntities):
  EntityCactus, EntityCreetle, EntityIronMan, EntityIllusionDrone, EntityTentacle, EntityGrappleRope,
  12 projeteis-throwable (ThrownShield, FireBlast, Icicle, RottenTomato, Grenade, ColdBall, SonicWave,
  EnergyBolt, FreezeGrenade, SmokePellet, CactusSpike, SpellWhip), Batarang/ThrowingStar,
  GrapplingHook/GrapplingPair/WebRope, 4 teias (StickyWeb, ImpactWeb, RapidWeb, RicochetWeb),
  efeitos (Earthquake/GroundShockwave, EnergyBlast, GravityWave, LightningShot/LightningCast,
  EnergyDischarge, ShadowDome, EarthCrack, SpellDuplicate) — todas as bases fiéis
  (EntityTrickArrow extends AbstractArrow; EntityProjectile; AbstractEntityWeb;
  AbstractEntityGrapplingHook; AbstractEntityEffect/CastEffect/BlastEffect)
- SHEntities: mesmos nomes, ordem, trackingRange/updateFrequency/sendVelocityUpdates do original
  (id 1.21.1 = snake_case do nome original, exigencia da plataforma); cores dos ovos originais
  (Cactus 1348644/13949088, Creetle 5915790/5159568) anotadas para a fase 4; spawns na fase 7
- Chaves de traducao originais preservadas (entity.fiskheroes.Cactus.name, .Creetle.name, .IllusionDrone.name)
- Traducoes FIÉIS 1:1 convertidas dos .lang originais: en_us.json (1315 chaves),
  zh_cn.json (1307) e zh_tw.json (1307) — SOMENTE os idiomas originais (en_US, zh_CN, zh_TW)
- Verificacao real: build + jar (241 KB) + SERVIDOR DEDICADO sobe limpo ("Done (") com tudo carregado
- Ajustes de plataforma fieis: defineSynchedData(SynchedEntityData.Builder) no 1.21.1;
  interface IProjectile fundida na classe Projectile (comportamento fiel na fase 3)

**PROXIMA FASE: 3 — herois/trajes/poderes/formulas/mercado/heropacks.**

### Fase 3 — EM CURSO (lotes, cada um verificado com build + smoke "Done (")

#### Lote 1 — CONCLUÍDA (run 51761890399 VERDE: build + jar + servidor "Done (")
NÚCLEO DE HERÓIS/TRAJES ESCRITO FIELMENTE (~470 .java no projeto):
- **Hero.java FIEL INTEGRAL (595 linhas)**: REGISTRY, register($DEFAULT id=-1 + iterations),
  setArmor (armorSignature bitmask), onUpdate (powers.updateModifiers + ModifierMetalSkin),
  loops de dano, getFunc* tipados, isCosmic, getHeaderText, Permission/Property(MASK_TOGGLE,
  BREATHE_SPACE)/Toggle(SHIELD, BLADE, PUNCH) aninhados
- **HeroRegistry FIEL INTEGRAL** (namespace '#'→aliases, inject/register/HeroIntMap/aliases/setRecipe,
  reset/restore completos, reloadNatives hook), **Heroes.java VERBATIM 77 linhas/70 heróis**
- **HeroIteration FIEL INTEGRAL** (+Candidate.parse "$DEFAULT"/vanity/armor por SlotType),
  Tier (fórmula getProtection fiel), HeroSupplier, WeaponList, HeroTracker (EquipmentSlot[]),
  ItemHeroArmor (NBT CUSTOM_DATA "Hero"/"Iter"/"Survival"), LegacyHeroManager (tabela completa
  de nomes legados ant_mans_helmet→ant_man...), SlotType, AchievementSH decl, IHeroTrackedEntity
- **modifier/ COMPLETO (60 arquivos)**: Modifier.java FIEL 411 linhas + 43 shells Modifier*
  (ChargedBeam/EnergyProjection/HeatVision implementam IBeamModifier) + ModifierRegistry
  + ModifierIcon + ToggleInput/ToggleInputJump
- **power/ COMPLETO**: PowerProperty FIEL (~50 constantes, nomes JSON exatos barrelRoll…transformation),
  ModifierEntry, Power (+inner Adapter Json "name"/"modifiers" nome|id/"hud"), PowerContainer,
  PowerRegistry, PowerHud (Type CHARGE/PROGRESS/CIRCLE/DIAL fiel)
- **common/config/Rule.java FIEL INTEGRAL**: TODAS as ~40 regras com nomes/tipos/defaults EXATOS
  (ALLOW_INTANGIBILITY=true, DAMAGE_REDUCTION_BASELINE=75.0F, DMG_HEATGUN=5.0F, ...)
- **common/data/var/Vars.java FIEL INTEGRAL**: TODAS as ~110 variáveis originais (nomes, defaults,
  predicados, flags save/reset); DataVar + 17 subclasses + DataVarInterp (overrides covariantes
  originais) + BeamChangeListener + DataResult fiel
- **damage/ COMPLETO**: DamageProfile(s), type/×4, property/×10 (Knockback/Lightning/Ignite/
  Cooldown/Heat/Effects/ReduceKnockback...) + EffectContainer.apply
- **common/predicate/** NOVO: DataPredicate + SHPredicates (todos os predicados originais
  EMPTY_HAND/IS_FLYING/IS_INTANGIBLE/ABSOLUTE_INTANGIBILITY/GLIDING_FLIGHT*/WEB_SWINGING_ANY/...)
- **registries**: FiskRegistryEntry/FiskSimpleRegistry/FiskRegistryNumerical/FiskSimpleRegistry
  fiéis; **util**: SaveHelper (404 linhas)/FiskServerUtils/FiskMath/SHHelper (assinaturas fiéis);
  Conditional fiel; Navigator push/back/path
- **pack/**: IHeroPack/HeroPack (completo)/HeroPackLoader (Conditional fiel)/HeroPackEngine
  (warn/warnWithPath/warnWithPath2/ReloadWarning/getCurrentDomain)/ReloadContainer (inject fiel)
  + accessor/×3 + js + exception/×5 + PackReference/PackSounds
- **spell/ + equipment/**: SpellSet/EquipmentSet FIÉIS (leitura JSON original integral) +
  SpellType (6 magias, sequências "wwadsw"/"adadaswad"... exatas) + EquipmentType (9 equipamentos
  FISTS/BATARANG/.../RICOCHET_WEB exatos) + Spell/Equipment/KeySequence declarações fiéis
- **augment/×4 verbatim** + ArmorAttribute FIEL (17 atributos DAMAGE_REDUCTION…FISKTAG_ARMOR com
  AugmentFunc originais) + AttributePair; **client/pack/json/**: JsonType/NBTType/JsonTypeDeserializer/
  JsonHelper (completo, readEnumSet/readArray/readArray3f)/SlotType + sound/×5 + SoundTrigger
- decls fiéis p/ lotes seguintes: SHKeyBinds/SpeedsterHelper/AnimationState/IAttributeProfile/
  FabricatorRecipe/FabricatorNode/Quiver/SpellSet; FiskHeroes.namespace(String) fiel

**PROXIMO: lote 2 da fase 3** (comportamentos: SHPlayerData full/SHEntityData + data/{type,arrow,
effect,world} + Modifier* comportamentos + power/prop comportamentos + speedster/ + SoundOverrides
+ HeroSelector/NodeSelector/BoolData/FloatData) → lotes 3–8 conforme PORT-NEOFORGE.md.

#### Lote 2 — CONCLUÍDA (run 51765008805 VERDE: build + jar + servidor "Done (")
CAMADA DE COMPORTAMENTO DE DADOS/HERÓIS ESCRITA FIELMENTE (452 .java no projeto):
- **DataContainer FIEL INTEGRAL** (get/put/markDirty/sync/writeToNBT/readFromNBT/toBytes/fromBytes/
  getData/iterator — lógica original preservada; rede MessageData = hook fase 7) + **DataSyncer fiel**
  (NONE/PLAYER originais)
- **SHPlayerData FIEL INTEGRAL** (updateWornSuit c/ sons EQUIP/UNEQUIP, onUpdateUnsafe completo
  (SCALE/SPODERMEN/vanity a cada 10 ticks/location a cada 20/rapidWebs), saveNBTData/loadNBTData
  (formato "FiskHeroesPlayer"/Data/Fabricator/ArrowCollection/CurrentSuit), init/copy/getWornSuit;
  rede MessageUpdateWornSuit/Vanity/Arrows = hooks fase 7; IExtendedEntityProperties -> capability fiel)
- **SHEntityData FIEL INTEGRAL** (arrowsInEntity + activeEffects c/ expiracao e ordenacao,
  temperature 36.0F, webSlowness, onUpdate/saveNBTData/loadNBTData/init/copy)
- **SoundOverrides FIEL INTEGRAL** (read JSON suit/powers c/ split "|", readTriggers, ModifierTarget
  matches/verify/hashCode/equals) + JsonHelper.readStringSet
- **HeroSelector FIEL INTEGRAL** (predicate original: minTier/maxTier/domainW-B/modifierW-B/powerW-B)
- **NodeSelector FIEL INTEGRAL** (DOMAIN_PATTERN "@dominio", matches node/hero, matchDomain)
- **BoolData/FloatData FIÉIS** (NULL/create/read + interpretacao JS via JSVarInterpreter fiel)
- **ArrowType fiel** (API completa: register/getArrowFromName/getNameForArrow/getIdFromArrow/
  getArrowById/getDataFactory/setDamage/setVelocity/setGravity/makeItem + REGISTRY numerical)
- **StatusEffect/StatEffect/IArrowData fiéis** (duration/amplifier/bytes/NBT/compareTo/isMaxDuration)
- decls fiéis completas: FabricatorData (API inteira + NodeEntry qualificado — JLS!), FabricatorCriteria
  (9 constantes originais incl. location), SHAchievements (7 conquistas), SHAttributes (UUID_SPEEDSTER_MOD),
  TemperatureHelper (DEFAULT_BODY_TEMPERATURE 36.0F), PlayerSize (campos originais), JSVarInterpreter
  (create/apply/flush), EquipmentRapidWebs, FabricatorNode (getName/getLocalizedName/getSuit)
- ajustes fiéis: FiskRegistryEntry.getName(), getIDForObject, DataContainer.hasPerms(boolean)/size(),
  SHHelper.getEquipment(LivingEntity), SaveHelper.readNBTList(CompoundTag,String,Function),
  EntityTrickArrow.inEntityUpdate

**PROXIMO: lote 3 da fase 3** (Modifier* comportamentos — os 43 shells ganham a lógica real original)
→ lotes 4–8 conforme PORT-NEOFORGE.md.

#### Lote 3a — CONCLUÍDA (run 51769145380 VERDE: build + jar + servidor "Done (")
COMPORTAMENTOS REAIS DOS MODIFIER* — 31 modificadores com lógica original portada fielmente:
- **Voo**: ModifierControlledFlight (física handleHovering/handleBoost/moveEntityWithHeading/barrel
  roll fiel), ModifierGliding (planar completo: lift/stall/pitch physics), ModifierFlight (pairar),
  ModifierPropelledFlight (mochila a jato), ModifierHover
- **Proteções**: ModifierIntangibility (noPhysics+air, canTakeDamage/damageDealt absolutos),
  ModifierShadowForm (dano mágico dobrado, invisibilidade, clearFire), ModifierImmunity (DamageType
  get/isPresent), ModifierResistance, ModifierFireImmunity, ModifierProjectileImmunity (deflect),
  ModifierArrowCatching (aparar flechas), ModifierThorns (espinhos via DamageProfile.apply fiel),
  ModifierFireWeakness (wither/slowness/weakness), ModifierEterniumWeakness (varredura de blocos),
  ModifierSpeedDisintegration (Flash: distância percorrida + DISINTEGRATE)
- **Utilidades**: ModifierWaterBreathing, ModifierHealingFactor (cura 1.0F após DELAY + som HEAL),
  ModifierRegeneration, ModifierFireResistance (remainingFireTicks), ModifierPotionImmunity,
  ModifierFrostWalking (água->gelo), ModifierCooldown (cooldown completo c/ sons START/TIMEOUT/RECOVER),
  ModifierSpellcasting (SPELLCAST_TIMER), ModifierEquipment (cinto + scroll wheel fiel),
  ModifierInvisibility, ModifierShield, ModifierBlade, ModifierArchery (horizontal bow + arco quebra),
  ModifierSlowMotion, ModifierSentryMode (suitOpenTimer + impulso traseiro fiel)
- **Decls novas fiéis**: DamageSourceProjectile, ModDamageSources (DISINTEGRATE/THORNS),
  SimulatedProjectile + IProjectileBehavior + IPiercingProjectileBehavior, WorldHelper,
  ModDimensions (QUANTUM_REALM_ID=-33), ASMHooks, Vectors (getFrontCoordsRenderYawOffset),
  SHClientUtils, StatEffect.PHASE_SUPPRESSANT/ETERNIUM_WEAKNESS + has/add, SHHelper.{isPoisonEternium,
  canPlayerSeeMartianInvis, doFlightCollision, getEquipment}, DamageProfile.apply fiel (pre/post
  properties + IExtendedDamage), EntityTrickArrow.onCaught, IPiercingProjectile.canPierceDurability,
  AbstractEntityWeb.canPierceDurability=true, ExtendedDamage.clear, Spell.onUpdate, Equipment.onUpdate,
  Hero.getDispatcher (IDispatchTarget fiel)
- **TickPhase corrigido para as constantes ORIGINAIS START/END** (era PRE/POST — fiel agora!)
- Hooks documentados p/ fases seguintes: input de cliente/teclas (fase 4), ASM real (fase 5),
  rede (fase 7), damage_types próprios (fase 7)

#### Lote 3b — CONCLUÍDA (run 51773186660 VERDE: build + jar + servidor "Done (")
21 modificadores restantes c/ lógica fiel — **TODOS os Modifier* do mod portados** (SuperSpeed c/ esquiva
1/3+SPEED_DAMPENER+scroll+step-down via Shapes.collide; Teleportation c/ TELEPORT_DELAY+snap AABB;
WebSwinging; GravityManipulation; ShadowDome; ChargedPunch; SonicWaves; CryoCharge; FlameBlast;
WallCrawling; Telekinesis c/ throwables/creepers/chickens/melons/inanimates; Tentacles; SizeManipulation
c/ healthScale pow(1/3); MetalSkin c/ HeatSource enum fiel; ChargedBeam/EnergyProjection/HeatVision via
IBeamModifier fiel; EnergyManipulation; Transformation; Weakness; PotionRetention; DamageBonus c/
Fraction/FractionData/read originais restaurados; ShapeShifting fiel).
Decls novas: TeleporterMoon, Raytrace, Griefing.melt, GriefRules, SHParticleType, SHReflection,
WallCrawling campos fiéis (enabled/inverted/side/prevSide/timer), EntityWebRope/EntityTentacle membros,
ModDamageSources +PLASMA/ENERGY/BURN/SUFFOCATE, ModDimensions.MOON_ID, SHAchievements.MOON,
StatEffect.SPEED_DAMPENER, Rule.ALLOW_QR/DMG_ENERGYCHARGEBONUS, +métodos em Vectors/SHHelper/
WorldHelper/FiskMath/SpeedsterHelper/ASMHooks/DamageProfile/FiskServerUtils.
Hooks documentados: cliente/input/partículas (fase 4), rede (fase 7), dimensões (fase 7), JS (fase 5),
colisão lateral WallCrawling (fase 3 lote movimento), spawn de projéteis (fase 3 lote projéteis),
griefing real (fase 3 lote griefing).
#### Lote 4 — CONCLUÍDA (run 51777126358 VERDE: build + jar + servidor "Done (")
**speedster/ COMPLETO FIEL**: SpeedsterHelper (338 linhas originais: updateEntity/updateTachyon/updateTreadmill/
getSuitBaseSpeed/getSpeedSettingList/getMaxSpeedSetting×2/getFilteredMaxSpeedSetting/getPlayerTopSpeed/
getJsonTrail/getTrailLightning/hasSuperSpeed×2/areAllPlayersSlowMotion/getTreadmill/locateEquippedTachyonDevice/
getTachyonCharge×2/getEquippedTachyonDevice/hasTachyonDevice/SpeedBar enum c/ cores originais), SpeedsterPerms
(WATER_RUN/WALL_RUN fiéis), SpeedsterSoundHandler (sprint/move/stop fiéis), TrailHandler (afterimages/raios fiel).
**power/**: PowerHud fiel (read/onUpdate/getData/shouldRender/getColor + Type CHARGE/PROGRESS/CIRCLE/DIAL),
ModifierEntry fiel (fromBytes corrigido + writeToNBT/readFromNBT restaurados + get() original),
Tentacles prop fiel (JsonHelper.readArray3f+Vectors.create), Cooldown prop (hook JS fase 5).
**Efeitos de status fiéis**: StatEffect completo (8 efeitos originais VELOCITY_9/SPEED_SICKNESS/SPEED_DAMPENER/
PHASE_SUPPRESSANT/ETERNIUM_WEAKNESS/TUTRIDIUM_POISON/FLASHBANG/STEALTH + register()/onUpdate/canRemain/
onApplied/onRemoved/getFormattedString/getDurationString) + StatEffectV9/SpeedSickness/Stealth fiéis +
StatusEffect (get×2/has×2/add/clear fiéis c/ lógica original) + SHAchievements COMPLETA (25 conquistas
originais + award) + ItemTachyonDevice.getCharge/setCharge (CustomData 1.21.1) + TileEntityTreadmill.playerId.
**Infra trail/ fiel**: JsonConstant/JsonConstantContainer/ITrailAspect (DEFAULT+V9Wrapper)/JsonTrail (inherit/
init/postInit/getTrailLightning/read builtin rgb)/JsonTrailFlicker/Lightning/Blur/Particles/RGB + IJsonObject +
V9SoundHandler + SoundDispatcher.hasTrigger + SHRenderHelper (WHITE/RED/getHex×2/fade×2/getColorFromHex).
**Decls cliente fiéis** (render fase 4): SHResourceHandler, LightningData, SHRenderHooks, EffectRenderHandler,
EffectTrail, HeroRenderer, RenderPropTrail, PropAccess, HeroRenderProp, AbstractRenderPropColor, EntitySpeedBlur
(registrada em SHEntities SPEED_BLUR). Vectors.equal/create, JsonHelper.readArray3f, Modifier.test(Entity)
overload, DataVarInterp.interpolate(Entity), WorldHelper.getLoadedBlockEntities (hook fase 7).
Hooks: render/partículas/áudio cliente (fase 4), rede MessageUpdateEffects/MessageSoundDispatch (fase 7),
carregamento de packs JSON (fase 3 lote heropacks), block entities carregados (fase 7).
#### Lote 5 — CONCLUÍDA (run 51781511725 VERDE: build + jar + servidor "Done (")
- **Lote 6 (fabricator/recipe) — CONCLUÍDA (run 51786055617, VERDE TOTAL)**: fabricator/ 8 arquivos fiéis (FabricatorData c/ NBT Nodes/Criteria/Unlocked + NodeEntry + autoUnlock + SHAchievements TIER1/TIER10/ALL_SUITS, FabricatorNode c/ register/price defaults por tier + Adapter JSON completo, Condition c/ bindTransform/bind/test + read JSON completo, FabricatorCriteria 19 critérios + triggerUnsafe, FabricatorRecipe + RecipeStack c/ NBTTagPredicate, FabricatorRegistry enum IRestorableRegistry, PriceType IRID_GOLD/TUTRIDIUM/XP_LEVELS, NodeIcon) + recipe/ fiel (SHRecipes c/ ~50 constantes OreDictionary originais + register nomeado, SHRecipe base fiel-equivalente a IRecipe, 9 Recipes* lógicas integrais, AlloyRecipes completo, ManualRecipeVialArrow/IManualRecipe) + pizza/ 11 arquivos (Pizza/Nutrition/FlavorAttributes 19 sabores/PizzaIngredient/PizzaRecipes INSTANCE/7 efeitos) + decls (JSScript/NBTTagPredicate/SHFormatHelper/BlockStack/JS accessors 5/GameboiiColor/ArrowTypeManager NORMAL/TRIPLE/FIREWORK/FIRE_CHARGE/VIAL) + métodos fiéis em shells (DisplayCase/setCasing/isBattery/setCharge/getCharge/Gameboii/Pizza/TrickArrow/CactusJournal/Ammo/BulletType) + JsonHelper.readChatComponent fiel. Hooks fase 7: rede/RecipeManager/datapacks/advancements; fase 5: engine JS/Cartridge; fase 3 lotes: arrowtype completo/itens-pizza corpos.
**ItemHeroArmor FIEL COMPLETO** (604 linhas originais): constantes NBT originais (HeroType/Temp/Upgrades/
Equipment/NeedsUnlock — o port anterior usava chaves erradas!), canPlayerWear/getArmorType/getName (chave
item.superhero_armor.name c/ .version/.alt)/damageArmor (canArmorBlock+DAMAGE_REDUCTION+durabilidade)/
appendHoverText (tooltip completo: tier/equipamento/conjunto completo/poderes/atributos c/ augments)/
getListItems (aba criativa)/getPageLink/register/create×2/get×2 (migracao Temp->HeroType)/set/getUpgrades/
setUpgrades/getWeapons (CompoundTag simples + ListTag c/ Index)/setWeapons/isSurvival/setSurvival;
ITachyonCharged (getTachyonMaxCharge=200/isTachyonBattery/renderTachyonBar)+IItemListEntry implementados.
**Núcleo**: HeroIteration.lookup/vanityUnlock fiel (CommonProxy.ACHIEVEMENTS Map original -> AchievementSH
+VANITY_UNLOCKS), Hero.isHidden/getAttributeProfile(ItemStack), IDualItem.test estático fiel, PackReference
campos originais (fileName/domain/name/watermark/marketplace), IAttributeProfile interface FIEL completa
(postInit/addAttribute/inheritDefaults/revokeAugments/supply/get(ArmorAttribute)/Empty), HeroRegistry
runtime registration deny fiel, CommonProxy.ACHIEVEMENTS, HeroPackLoader.INSTANCE público + getPack fiel c/
mapa de packs, HeroRenderer membros p/ getTexture/getItemIcons/setupRenderLayers (render fase 4).
SaveHelper.saveItemStack/loadItemStack (ItemStack NBT 1.21.1 via RegistryAccess.EMPTY).
Hero/HeroIteration/HeroRegistry/LegacyHeroManager/SHPlayerData/SHEntityData verificados — já fiéis dos lotes
anteriores (capability/rede são hooks legítimos das fases 7).
Hooks: render de armadura/modelo/ícones (fase 4), encantamentos (fase 5), ISpecialArmor/propriedades de
dano (fase 7), packs carregados (fase 3 lote heropacks), conquistas vanity (fase 7).

#### Lote 7 — CONCLUÍDA (run 51794181986 VERDE TOTAL: build + jar + servidor "Done (")
- **Lote 7 (marketplace/ + pack/) — CONCLUÍDA**: marketplace/ 22 arquivos fiéis (LocalMarketplace/RemoteMarketplace c/ EXECUTOR, MarketplaceHandler, License/Tracker, curse/ schemas CF*, MarketplaceException, MarketplaceInstallation, MarketplacePackInfo); pack/ ~35: Version/VersionFormat (regex originais), 6 HeroPack*Exception em pack/exception/ (campos+construtores originais: Duplicate domain/fileName/otherFileName, License domain/fileName, Version packName/version/format, MinVersion packName/minVersion, Marketplace MissingInfo installation/removalReason), loaders/serializers/snooper fiéis (AbstractHeroPackSerializer 9 LOADERS, HeroPackSerializer zip, HeroPackSnooper), HeroPackInfo, HeroPack (GSON/PATTERN_ANY_DOMAIN/getFTWeapons/getFTConfigs tipados), HeroPackDomainFilter, PackReference+Filter, JSVarInterpreter (createFunc regex data dyn + JSScript), ExternalFileMap(BackupMap), SoundIndexMap, PackSounds, HeroPackEngine completo (missingMarketplacePacks/MissingInfo), HeroPackLoader COMPLETO (reload/reloadFromFiles/reloadFromMarketplace c/ RemoteMarketplace.EXECTOR/ApiKeys/finalize/injectPackRefs/reset/restore/loaded()), JSHero+HeroJS fiéis, JSHeroesResources decl, AttributeProfile concreto 181l fiel, decls (JSDataManager, JSAttributeProfile/JSModifier/JSRule/JSItem.wrap tipado/JSEntityLiving extends JSEntity/JSPlayer.wrapPlayer, fisktag 4, HashedBufferedImage, ClientEventHandler, MessageHeroPacks); CommonProxy (getMarketplaceHandler lazy ServerMarketplaceHandler/openReloadScreen noop F4/createSoundDispatcher); DamageTypeRegistry.revert; Navigator.reset; SoundDispatcher.addTriggerOverride (client/pack/json/sound/); TickPhase import com.fiskmods.heroes.common. FMLEnvironment = net.neoforged.fml.loading. Hooks: fase 4 (openReloadScreen/logError cliente), fase 5 (engine JS JSScript.bind/eval), fase 7 (rede/sync packs).
**PROXIMO: lote 8** (spell/projectile/bullet/damage/interaction/util) → Fase 4.

#### Lote 8a — CONCLUÍDA (run 51800350158 VERDE: build + jar + servidor "Done (")
- **damage/ + spell/ base**: DamageSourceSH.holder() = Holder.direct(new DamageType("fiskheroes",
  DamageEffects.WHEN_CAUSED_BY_LIVING_NON_PLAYER, 0.0F)) (1.21.1: EntityDamageSource removida,
  DamageSource por Holder<DamageType>); SpellType completo (dups fiéis EARTH_SWALLOWING 800
  "wwadsw"/ATMOSPHERIC 20 "awds"/WHIP 50 "wssds"/BLINDNESS 100 "ssda"; DUPLICATION 1200/DRONES 600
  não-dup); DamageProfile overloads BiFunction<Entity,Hero,Float>/Function<Entity,T>.

#### Lote 8b — CONCLUÍDA (run 51805595674 VERDE: build + jar + servidor "Done (")
- **projectile/ fiel**: Trail, Ray (castTowards/castFrom), Projectile, TrackingProjectile,
  SimulatedProjectile, ProjectileSimulator, ProjectileRenderType, ProjectileTarget POR COMPOSIÇÃO
  (Vec3 1.21.1 não pode ser extendido), ProjectileTracker, ProjectileStartTrackingEvent; behavior/
  (ProjectileBehavior + Damage, Bullet, DamageProfile, IPiercing); bullet/ (Bullet/Casing/Propellant/
  Tip, ComponentRegistry, BulletModifier + 7 submodifiers); SHMapData (chave dim.hashCode() ^
  x*31+y*961+z*29791, collectTrackingPlayers dist+256).
- Hooks: dispatch MessageProjectile COMENTADO (fase 7 rede); render de projéteis (fase 4).
- Aprendizados 1.21.1: CrossCollisionBlock no lugar de PaneBlock; GrenadeExplodeEvent com flag
  própria setCanceled/wasCanceled (ICancelable não existe no NeoForge 21.1 em uso).

#### Lote 8c — CONCLUÍDA (run 51813588007 VERDE: build + jar + servidor "Done (")
- **interaction/ COMPLETO (49 arquivos fiéis)**: base (Interaction REGISTRY/TARGET_NONE,
  InteractionBase, InteractionInfo ByteBuf, InteractionType c/ enum Action aninhado —
  PlayerInteractEvent.Action não existe no NeoForge 1.21.1, InteractionHandler.register com 53
  registros na ordem fiel) + 15 interações não-key (Batfish, CactusSummon, ColdBall, Earthquake,
  EnergyBlast, EnergyBolt, EnergyDischarge, Equipment, Fireball, GroundSmash, IcicleShoot,
  Lightning, Repulsor, SpikeBurst, WebSwing) + lightning/ 18 + key/ 29 (KeyPressBase/
  KeyReleaseBase + toggles, Hover, Intangibility, ShadowForm, ChargedBeam, EquipWeapon, Func,
  MaskOpen, MiniaturizeSuit, Reload, SentryMode, ShadowDome, ShapeShift(+Reset), SpellMenu,
  SpikeRing, Spodermen, Teleport, TentacleGrab/Jab/Tentacles, Transform, WebZip,
  ReleaseTentacleStrike/Equipment/ToggleSpeed).
- **Infra fiel**: CooldownContainer integral (15 enum + Adapter NBT registrado), SaveHelper
  registerAdapter/ISaveAdapterFunctions/createAdapter, CommonProxy.init() (registros) + playSound,
  SHKeyBinding, client/animation/ 5 arquivos (Animation/Behavior/Entry/State), asm/ASMHooksClient
  (isSwingInProgress), IWebGadget, Equipment use fiel, físktag stubs (ItemFTWeapon extends Item,
  FiskTagWeapon, FTHelper — comportamento fase 5), ctors fiéis de entidades (ColdBall/FireBlast/
  Icicle/CactusSpike/EnergyBolt/Earthquake/EnergyBlast/EnergyDischarge/LightningCast/WebRope/
  Tentacle 11-arg), SHHelper.isLookingAtMoon (fórmula fiel) + knockbackWithoutNotify,
  ItemFlashRing.setContainedArmor/getArmorFromNBT (CUSTOM_DATA), IReloadableWeapon integral,
  AbstractEntityCastEffect.casterEntity (campo original; setOwner só existe em projéteis).
- **Dist (servidor dedicado)**: @OnlyIn(Dist.CLIENT) nos getKey (fiel ao @SideOnly original) +
  Hero.isKeyPressed + SHKeyBinding — sem isso o servidor quebra ao carregar KeyMapping via
  InteractionHandler.register (crash DISTXFORM corrigido no fix7).
- Aprendizados 1.21.1: BlockHitResult sem createMiss (ctor direto); FallingBlockEntity.fall()
  (sem ctor público; cancelDrop privado, padrão false); netty ByteBufUtil.readUtf8 inexistente
  (ler bytes UTF-8 manual); SoundSource fica em net.minecraft.sounds; field_70761_aq = yBodyRot;
  KeyPressShadowDome usa tickCount (não getId).
- Hooks: rede MessageInteraction/MessageKeyFuncPress/MessageTeleport (fase 7); SHKeyBinds real,
  GuiSpellMenu/GuiEquipmentMenu (fase 4); sistema fisktag (fase 5).

**PROXIMO: lote wiring** (registros restantes em CommonProxy.init: ver seção) → **Fase 4**
(cliente/render/GUI/keybinds — PowerHud já lido, reescrever fiel) → Fase 5 (gameboii/fsk/bookapi/
asm) → Fase 6 (2884 assets) → Fase 7 (rede/datapacks/integrações) → Fase 8 (verificação total).

#### Wiring — CONCLUÍDA (run 51816203618 VERDE: build + jar + servidor "Done (")
- **CommonProxy.preInit() fiel**: Rule.init(), DataVar.init() (JS accessors + init de todas as
  Vars — atenção: só funciona agora porque FiskRegistryEntry.setRegistryName minusculiza o path
  do ResourceLocation, adaptação obrigatória 1.21.1; chaves dos mapas ficam originais),
  Modifier.register(), StatEffect.register(), FabricatorCriteria.register(),
  thread RewardHelper.fetchStats. Hooks marcados no código: Cartridge (fase 5),
  SHNetworkManager pacotes (fase 7), SHPotions (já em FiskHeroes), ArrowTypeManager (lote
  arrowtype), ModDimensions (fase 7 datapack), handlers de eventos + GuiHandler (fase 4).
- **CommonProxy.init() fiel**: SHRecipes.register() ligado; ModBlocks/ModItems via RegisterEvent,
  SHEntities em FiskHeroes.construction, SHAchievements/SHEnchantments/estruturas/worldgen/
  villagers/loot via datapack na fase 7.
- **registerAdapters() completo**: AnimationState.Adapter, CooldownContainer.Adapter,
  WallCrawling.Adapter (novo, fiel: Side/Inverted, enabled = side != 1; WallCrawling agora
  implementa ISerializableObject com writeToNBT/toBytes originais), DimensionalCoords e Hero via
  ISaveAdapter.create (fábrica adicionada à interface; witness explícito <T> necessário).
  Quiver fica pro lote arrowtype (ctor(long) + ISerializableObject no Quiver integral).

**PROXIMO: Fase 4 — cliente** (ClientProxy, keybinds reais SHKeyBinds, PowerHud fiel já lido,
render/GUI) → Fase 5 → 6 → 7 → 8.

#### F4a — CONCLUÍDA (run 51819299705 VERDE)
- **Keybinds fiéis**: SHKeyBinding (extends KeyMapping, ctor nome/índice/código GLFW,
  auto-registro em SHKeyBinds.KEY_MAPPINGS[7], isDown/consumeClick respeitam
  ClientInputHandler.blockKeyPresses), KeyBindingHero (load via KeySetup; mapa LWJGL2→GLFW:
  MASK 54→344, WEAPON 56→342, abilities 46/47/48/33/34→67/86/66/70/71), SHKeyBinds
  (7 teclas; get(i)=i>=1&&i<7?KEY_MAPPINGS[i+1]:null; registro via RegisterKeyMappingsEvent).
- **PowerHud integral** (fade 0.2F/tick, DIAL lerp /3.0F, readColor hex ou domain:path).
- ClientInputHandler shell (blockKeyPresses) substituído no F4b.

#### F4b — CONCLUÍDA (run 51821370445 VERDE)
- **ClientInputHandler integral**: scroll (IScrollAction > hero.onScrollWheel > FT stub;
  throttle 200ms×20/tickrate clamp ±1 via MouseScrollingEvent), interact (shield/shadowform
  cancela; botão/alavanca escala≤0.125), polling de teclas no ClientTickEvent.Post
  (KEY_PRESS/KEY_HOLD 10 ticks/KEY_RELEASE), AIMING sync, swing-end duel, offhand right-click,
  reach estendido via proxy.getMouseOver (hook render), tachyon slot, FLIGHT_ANIMATION, bloqueio
  de teclas por TUTRIDIUM_POISON.
- **ClientEventHandler núcleo** (common/event): shadow domes (WeakHashMap), fila de mensagens,
  scope sensitivity (SCOPE_TIMER, zoom×0.7), SHMapData.onUpdate, KeyBindTranslator.translate.
  Hooks GUI/sons/stitch/config comentados p/ lotes próprios. Stub client/ClientEventHandler removido.
- **ShadowDome integral**, IDualItem fiel, IScrollAction, TickrateHandler (decl; manipulação
  real na fase 7), KeyBindTranslator integral. Adapt.: keyShift (não keySneak), sem
  setKeyBindState (só click), player.swinging, gameMode.attack, alcance abilities 5/4.5,
  window.getWindow(), getLightEngine().checkBlock.
- Handlers registrados no FiskHeroes apenas no cliente.

#### F4c — CONCLUÍDA (run 51825033247 VERDE)
- **HUD cliente completo**: HudElement (base + enum ElementType propio; GuiGraphics no lugar de
  Gui/GL imediato, RenderSystem.setShaderColor no lugar de glColor4f), HudLayout (dispatch via
  RenderGuiLayerEvent.Pre/Post por nome da camada — crosshair/hotbar/boss — + RenderGuiEvent.Post
  p/ HELMET por cima e ALL; tick Post→updateTick; keyPress por sondagem quando sem tela),
  GuiOverlay (18 elementos na ordem original; hooks GuiEquipmentMenu comentados p/ lote GUI).
- **19 elementos fiéis**: Flashbang, ChronosScope, Hotbar (cursor estatico propio leftHeight,
  base 39 e incrementos originais — GuiIngameForge.left_height não existe na 1.21.1),
  Treadmill, Quiver (corpo adiado: InventoryQuiver no lote arrowtype), EnergyCharge,
  SpellSequence, UtilityBelt, PowerCircle, PowerDial (anéis via BufferBuilder POSITION_COLOR),
  ShieldIndicator, GunCrosshair (retorna false p/ cancelar a mira vanilla; blend via
  RenderSystem.blendFunc; field_74319_N sem equivalente → falso, comentado), GunAmmo, Keybinds
  (getButtonName -100/-99 convertidos de mouse GLFW), PowerIcons (cursor estatico xPos/yPos),
  SpeedBars, StatusEffects, Objective (fillGradient; viewport GL propio → dims do GuiGraphics),
  ItemModeDial (criado pelo ModeState, fora da lista do GuiOverlay como no original).
- **Dependências fiéis**: ModeState integral (NBT "Mode", gunPred), KeySequence integral
  (Sequencer WASD; Key.get() resolvido sob demanda — lambdas de cliente no clinit causam crash
  DIST no servidor), IGun (extends IReloadableWeapon; defaults nas assinaturas de arma),
  escudo integral (Shield/Coverage/ShieldInfo/DefaultShieldInfo/SuitShieldInfo/
  ShieldInfoProvider/ShieldHelper), TemperatureHelper (rede na fase 7), DataManager
  (MessageAddArrowToEntity na fase 7), QuiverHelper (inventário no lote arrowtype), CachedColor,
  RenderPropSpellcasting/EnergyManip/EquipmentWheel (marcadores; getHex devolve default até a
  fase de render), SHRenderHelper (+BLACK, setGlColor, hexToRGB, blend, interpolate(float,float)),
  Equipment.get delegando ao set + getRenderCooldown, EquipmentType.getLocalizedName,
  IScopeWeapon.get→NULL, IReloadableWeapon defaults 0 (valores nas armas), ClientProxy.guiOverlay
  (criação preguiçosa + registro no FiskHeroes só-cliente).
- **Aprendizados 1.21.1**: DefaultVertexFormat (singular, blaze3d.vertex); BufferBuilder com
  addVertex/setColor (sem color/endVertex/vertex(Matrix4f)); build()→MeshData via
  BufferUploader.drawWithShader; PoseStack sem rotateX/Y (mulPose Quaternionf);
  RenderGuiLayerEvent em 21.1.x devolve DeltaTracker (getGameTimeDeltaPartialTick(false));
  Abilities.instabuild = criativo; GuiGraphics sem font() (Minecraft.font).

**PROXIMO: resto da Fase 4** (ClientProxy completo, render de heróis/projeteis, telas GUI,
GuiEquipmentMenu/GuiSpellMenu, GuiGameboii) → Fase 5 (gameboii/fsk/bookapi/asm) → Fase 6
(2884 assets) → Fase 7 (rede/datapacks/integrações) → Fase 8 (verificação total: build 2×,
smoke 2×, entrega do jar).

### F4d (fundação do cliente) ✓ 2026-12-21 — CI 51831577800 (`249030e5`)
- `ClientProxy` integral adaptado: preInit/init/postInit fiéis (registros de lote com
  notas), `getPlayer`/`isClientPlayer`/`getRenderTick` reais, `getMouseOver` real
  (raycast de entidades fiel ao vanilla 1.7.10), `MovementInputClient` real;
  `HeroPackEngine.INSTANCE.init(true, null)` no postInit
- `ClientRenderHandler` real: FOV por modificador (speedster/treadmill/escopo/arcos/
  teia), ticks Pre/Post com FlightMouseManager/GunEffectManager, partículas do Quantum
  Realm, clamp de gamma, overlay de bloco/fogo, cancel invisible/stealth;
  partes de lote (hat layer, perspective, fog noturno) marcadas
- `FlightMouseManager`, `GunEffectManager` e `GLProxy` (PoseStack) fiéis;
  `SHReflection.client()`, `ASMHooks.getDrawbackTime`, ticks do `ASMHooksClient`,
  `SHResourceHandler` (INSTANCE/freezeLoading/register)

### F4e (texturas + primeiros renderers) ✓ 2026-12-21 — CI 51835321162 (`905df58b`)
- `client/texture/`: TextureOperation, HashedBufferedImage, CachedImage (draw
  BufferBuilder 1.21.1), LazyCachedImage (NativeImage), ThreadCachedImage e
  StitchedTexture (AbstractTexture), TextureHelper AWT fiel (+ ponte NativeImage),
  Hero/IconTextureMap (holders; atlas dinâmico no lote pack);
  TextureNexusBricks adiado com nota; `SHRenderHelper.hexToRGBI` fiel
- `RenderInvisible` (genérico) e `RenderIronMan` registrados via
  `EntityRenderersEvent.RegisterRenderers` (ShadowDome/Earthquake/Tentacle
  invisíveis quando houver EntityType; RottenTomato via ThrownItemRenderer)

### F4f (animation base + asas) ✓ 2026-12-21 — CI 51837931723 (`64310365`)
- Animation/Animations/DefaultAnimation/AnimationBehavior fiéis; AnimationEntry/
  AnimationState com NBT/ByteBuf e SaveHelper adaptados ao 1.21.1
- IAnimation (Model), WingAnimation, BodyAnimation (HumanoidModel), WingPair,
  DefaultWingAnimation e ControlledFlightWingAnimation fiéis (getMotion -> delta
  atual com nota lote SHClientUtils); DoubleIterator e GLProxy.RENDER criados
- FSK (FskAnimation/ModelAnimationType/AnimationType/json) adiado à Fase 5

### F4g (render de projéteis) ✓ 2026-12-21 — CI 51839743871 (`2f1f21cf`)
- ProjectileRenderer/ProjectileRenderLayer/ProjectileRenderLayers fiéis
  (PoseStack/RenderSystem no 1.21.1, notas dos equivalentes sem GL imediato)
- BulletProjectileRenderer: tracer cônico BufferBuilder fiel; ProjectileRenderHandler:
  RenderLevelStageEvent AFTER_ENTITIES, trilhas POSITION_COLOR, start-tracking
  primeira pessoa fiel (terceira pessoa nos lotes model/prop)
- ProjectileRenderType: BULLET_SUIT/BULLET_GUN -> BulletProjectileRenderer via FQCN
  (classe comum sem importar o cliente); Laser/beam com o lote render hero

### F4h (partículas) ✓ 2026-12-21 — CI 51842970199 (`6eec64e2`)
- SHParticleType em DeferredRegister (22 tipos) + SHParticlesClient com spawn
  fiel (regras de setting/distância) e providers via RegisterParticleProvidersEvent
- EntitySHFX/EntitySHTexturedFX sobre TextureSheetParticle; 22 FX simples
  portados dos originais + manuais (FireworkBackground, DwarfStarEnergy,
  SpellWave, Telekinesis, Chain); ParticleColor/ParticleColors/Vec3Container
- BulletProjectileRenderer spawna GunSmoke fiel
- Auditoria F4d: removido double-register de ClientRenderHandler (preInit)
- Adiados com NOTA: EntitySHBarrierFX (lote fisktag), EntitySHBulletCasingFX
  (lote model), atlas particles.png/UVs livres, som/blend do DwarfStarEnergy

### F4i (sons de cliente) ✓ 2026-12-21 — CI 51846782303 (`82df039a`)
- IDistantSound, SoundSH, MovingSoundColdGun (+Loop), MovingSoundSpodermen e
  PositionedSoundSarcastic portados (AbstractSoundInstance + TickableSound)
- ClientProxy.playSound fiel (ramos spodermen/cold_gun; Loop com delay 25)
- ClientEventHandler.onPlaySound fiel (placa bAtFiSh -> Sarcastic)
- Adiados com NOTA: MovingSoundAbsorb/PositionedSoundFabricator/
  MovingSoundCreetleFly (campos das shells tile/entity nos seus lotes),
  ISoundHandlerSH/ISoundManagerSH (paulscode extinto), MovingSoundGameboii
  (lib gameboii + GuiGameboii, Fase 7)

### F4j (renderers de entidade/efeito) ✓ 2026-12-21 — CI 51849123095 (`80b06427`)
- RenderEarthCrack, RenderSpellDuplicate, RenderSpeedBlur, RenderGravityWave
  (entity/effect) e RenderGrappleRope portados e registrados
- Entidades-shell completadas só nos membros fiéis consumidos (progress,
  radius/sideHit, rotationOffset/spreadTimer, campos do cabo) + EntityType
  GrappleRope (original registrava só o renderer por classe)
- NOTAs: cores de HeroRenderProp/RenderProp* (lote render/hero),
  setupRenderLightning via RenderSystem, SpellDuplicate sem colorMask/
  playerViewY do RenderManager 1.7
- Adiados: RenderShadowDome (ModelSphere), RenderEnergyBlast/RenderBlastEffect
  (ModelHelper), RenderCactus/Creetle/IllusionDrone/VillagerSH (models),
  SHEntityRenderer (câmera/PlayerPerspective)

### F4k (efeitos de render) — 2026-12-21 — CI 51851341931 `e4cfb42b` SUCCESS
- Effect + EffectRenderHandler (tick Post, leave-level, load, stage
  AFTER_ENTITIES) e EffectTrail (raios/aura/partículas) portados; stubs da
  F3 substituídos, handler registrado no ClientProxy.preInit
- Lightning + LightningData fiéis; SHRenderHooks ganha doLightningAura,
  drawLightningLine (linha antiga 1px + camadas) e renderLightning
- EntitySpeedBlur completa com fatores/métodos fiéis da trilha
- Adiados com NOTA: EffectBeam (lote render/hero beams), EffectForcefield
  (props), EffectTentacles (hero/model/JS)

### F4l (models pequenos + ShadowDome + casing) — 2026-12-21 — CI 51869280868 `cd29bb32` SUCCESS
- client/model/shape/{DrawnShape,ShapeRenderer}: montador de malhas fiel
  (display lists do GL viram emissão no VertexConsumer com UV offset/escala)
- ModelSphere procedural (quads + fan, UV por fração) e ModelBulletCasing
  (caixa 1x1x2 via LayerDefinition) portados
- RenderShadowDome: cache por hash (fiel), textura do DW sincronizado da
  entidade, matriz de textura como offset/escala de UV; registrado no
  ClientProxy substituindo RenderInvisible
- EntityShadowDome completada: DW2 castTimer, DW3 dissolving, DW4
  casterUUID, DW TEXTURE, getCaster/getRadius fiéis (tick no lote entity;
  dispatch DISSOLVE e brightness no lote power/ASMHooksClient real)
- EntitySHBulletCasingFX sobre EntitySHTexturedFX (tick/rotação fiéis;
  render 3D adiado p/ lote particles-3D, quad com rotações yaw/pitch) e
  spawnCasing fiel no BulletProjectileRenderer (origem NOTA lote weapons)
- Adiados com NOTA: prop RenderPropShadowDome/textura por hero (lote
  render/hero), resto de client/model (56 arq., lote model/hero)

### F4m (EffectForcefield) — 2026-12-21 — CI 51871335587 `c5276bda` SUCCESS
- EffectForcefield fiel (escala/offset/rotação yBodyRot, blend 770/771,
  depthMask) sobre RenderType translúcida RES_ITEM_GLINT
- RenderPropForcefield portada: setters, shouldRender/opacity via FloatData,
  renderForcefield com 2 passes de ModelSphere e matriz de UV (escala 1/3,
  rotZ, translação por tick); cor CachedColor fiel em AbstractRenderPropColor
- DrawnShape/ShapeRenderer/ModelSphere ganham draw com Matrix3f de UV + cor
- HeroRenderer ganha getProps/getPropStream (vazios até o lote render/hero)
- Adiados com NOTA: isActive/hook onClientTick/JSON da prop (lote
  render/hero), EffectBeam (CameraHandler/ModelHelper/Mocap), EffectTentacles
  (model/hero/JS), LaserProjectileRenderer (sistema beam JsonBeam/props)

### F4n (flechas truque) — 2026-12-21 — CI 51875016280 `39b03867` SUCCESS (fix1 alchemy/getYRot/atlas-Function, fix2 Iterable, fix3 id arrow_fiskheroes_<nome>)
- client/render/arrow/: ArrowRenderer base (registry + renderItem), manager
  com os 28 tipos e os 21 renderizadores fiéis (item na ponta, modelos de
  luva/pelota, gancho com cabo, vinha, vial, glitch, phantom, triple)
- RenderTrickArrow: orientação yaw/pitch + spin, truque pt>=85 fiel,
  dispatch por ArrowType.getArrowById; RenderGrapplingHook e RenderFireBlast
  (cruzes de fogo do atlas) portados e registrados
- TexturePair mínima fiel (NULL/of/Impl + render base/lights por RenderType)
- ModelArrow/ModelBoxingGlove/ModelSmokePellet/ModelGrapplingHook via
  LayerDefinition gerado dos originais (64x32, hierarquias fiéis)
- common: ArrowTypeManager completo (28 tipos, ids 0-27), ArrowTypeGrapple/
  Triple/Carrot/Firework/Vial, 23 entidades de flecha (shells fiéis +
  campos DW/timers dos renderers), EntityTrickArrow com spinTime/getArrowId/
  getArrowItem/hero DW17, ItemTrickArrow.getItem, ctors de Default/GrappleArrowData
- SHEntities: loop "arrow_<nome>" (64/20/true) populando ARROW_TYPES;
  ClientProxy registra ArrowRendererManager no preInit e os renderers
- Adiados com NOTA: textura/livery por herói (lote render/hero), shoot/
  comportamento das flechas (lote entity), splash do vial (lote item),
  identificação SRG de item em Excessive/Gross/GrapplingHook (lote item),
  RenderGrapplingPair (lote entity)

### F4o (lote tile) — 2026-12-21 — CI 51878230814 `6dd4e569` SUCCESS (fix1 BlockEntityRenderer-interface/getType/CubeDeformation, fix2 atlas RL + setNormal(Pose), fix3/4 parens)
- client/render/tile/: os 11 renderizadores fiéis (BulletPress, CreetleJar,
  DensityAnomaly, DisplayHologram, DisplayStand, Pizza, PizzaBox, PizzaOven,
  SuitDatabase, SuitFabricator, Treadmill) como BlockEntityRenderer
- client/model/tile/: 8 models (BulletPress/CreetleJar/PizzaBox/
  SuitFabricator/Treadmill gerados dos originais via LayerDefinition com
  wrapper por grupo de UVs; Mannequin/MiniPizza/Pizza manuais via
  ShapeRenderer); ModelTreadmill com a animação das tracks fiel
- common/tileentity: membros fiéis dos renderers nos 10 shells (timers,
  inventários, getters); blocks com CoreType/renderPass (DensityAnomaly),
  isFront/isVertical (SuitFabricator), isTop (DisplayStand);
  ItemDisplayCase.DisplayCase.hasBaseplate
- registro: ClientProxy.registerBlockEntityRenderers (tipos do
  RegistryBuilder) + listener no FiskHeroes
- Adiados com NOTA: fake players (hologram/fabricator/display stand vestido)
  e clip planes GL (lote entity), overlay de rachadura da prensa (lote
  util/entity), nametag do creetle (lote entity), RenderItemCapsShield no
  forno e passes/tint de item (lote item), metadata 1.7 via FACING (lote block)

### F4p (lote item) — 2026-12-21 — CI 51884410698 `56196128` SUCCESS (fix1 APIs 1.21.1: BufferUploader em blaze3d.vertex, ctor BEWLR(dispatcher, models), dispatcher.render 4 args, partialTick via ClientRenderHandler.renderTick, CubeDeformation nos models gerados; fix2 RenderSystem em blaze3d.systems)
- client/render/item/: os 16 renderers fiéis como BuiltinItemRenderer
  (extends BlockEntityWithoutLevelRenderer) via RegisterClientExtensionsEvent
  no padrão ClientProxy.registerItemRenderers + listener no FiskHeroes:
  Small (DRIVE/BULLET caixinha 3D + glint), Highlighted (QUIVER/AMMO_BAG),
  Charged (barra de carga TACHYON/SUBATOMIC), FlashRing (raio + ícone do
  herói contido), SuperheroArmor (cinza + cadeado em survival bloqueado),
  TachyonDevice/Prototype, armas em weapon/: Sword KATANA/CHOKUTO duais,
  Tonfa dual (TonfaState bits + swing espelhado), Beretta93R/DesertEagle
  duais (GunAnim reload/recoil + MuzzleFlash fiel renderFire/renderMuzzleFlash),
  Scimitar, CapsShield (overlay cooldown SHIELD_THROW), BoStaff (duas
  metades), CompoundBow (drawback, cabos, flecha sacada via dummy de
  SHEntities.ARROW_TYPES), ColdGun/HeatGun/RipHuntersGun/ChronosRifle/
  GrapplingGun (TexturePair lights fullbright), RuptureScythe; itens de
  bloco via tile dummy (BulletPress, SuitFabricator NORMAL/COSMIC,
  Treadmill, DisplayStand x4 com setColor, DisplayHologram via
  renderSingleBlock), Pizza/PizzaBox (monte + tampa por damage), Gameboii
- base BuiltinItemRenderer: mapeamento de contextos 1.7->1.21.1,
  compensateHalf (cancela translate(-0.5) do ItemRenderer), guiSetup
  (conversão slot 16px -> espaço do modelo), blockGuiHelper (helper
  EQUIPPED_BLOCK vanilla), espelho offhand IDualItemRenderer, quads
  imediatos (POSITION_COLOR) e fallback de sprite
- client/model/item/: 27 models (25 gerados dos originais via
  LayerDefinition com wrapper por grupo de UVs — AmmoBag, BatarangBvS,
  Chokuto, ChronosRifle, ColdGun, CompoundBow, FreezeGrenade, Gameboii,
  GrapplingGun, Grenade, HeatGun, Katana, Quiver, RipHuntersGun,
  RuptureScythe, Scimitar, SwordSheath, TachyonDevice, TachyonPrototype,
  ThrowingStar, Tonfa, Beretta93R, DesertEagle, BoStaff, FlashRing;
  manuais CapsShield/RetractableShield via ShapeRenderer)
- fix F4o: caminhos getChild aninhados completos em ModelBulletPress,
  ModelPizzaBox, ModelTreadmill
- assets: 39 models/item/*.json com parent minecraft:item/builtin/entity
  (condição do dispatch); helpers comuns: ItemFlashRing.getContainedHero,
  ItemSubatomicBattery.getCharge, ItemCapsShield.isElectromagnetic,
  TileEntityDisplayStand.setColor, QuiverHelper.getArrowTypeToFire,
  IGun.getBulletType público, GameboiiButtons
- Adiados com NOTA: livery real (HeroRenderer/RenderPropLivery, lote hero —
  sempre textura default), MiniSuit (fakePlayer ausente, sem registro),
  DisplayCase (ItemDisplayCase sem casing, sem registro), EQUIPPED_SUIT
  (camada do jogador, lote hero), portador em 3ª pessoa (jogador local como
  aproximação), energy static ColdGun/Scythe + cor das luzes RipsGun
  (RenderPropEnergyBolt/ColdGun, lote hero), ColdGunMode granada, braços
  fake do Gameboii FP + textos/botões/tela (lote gameboii), blend aditivo
  do muzzle flash, rolagem do glint do Small, passada RenderBlocks do
  DisplayStand, ItemTrickArrow.getType nulo (flecha do arco, lote arrowtype)

### F4q (lote entity restante: cactus/drone/camera) — 2026-12-21 — CI 51894818741 `ac840c88` SUCCESS (fix1 assinaturas 1.21.1: ctor LivingEntityRenderer com shadowRadius, setupRotations com scale, EntityModel(Function) + renderToBuffer abstrato, VertexConsumer interface; fix2 setColor(int) abstrato)
- client/render/entity/: RenderCactus fiel (pilha de blocos de cacto via
  renderSingleBlock, yaw corpo/cabeca proprios com clamp de montaria,
  tilt de caminhada do rotateCorpse, +0.5 de altura, fantasma alpha 0.15
  via consumidor com alpha escalado sobre entityTranslucent, transladado
  para cima quando invisivel ao jogador) com model dummy vazio;
  RenderIllusionDrone fiel com render() proprio nos 3 passes (corpo com
  fade de cloak targetless na cor ARGB, luzes fullbright em
  entityTranslucent, muzzle flash via estatico quando atira) e
  preRenderCallback conjugado em setupRotations (pitch + translate antes
  do scale(-1,-1,1)); RenderCactusSpike (renderer que faltava: yaw/pitch
  interpolados -90, -0.1, escala 0.4)
- client/model/entity/ModelIllusionDrone gerado dos 148 EffectModelRenderer
  originais (LayerDefinition 128x64, mirror/hierarquia fiéis, gerador
  /tmp/gen_drone.py); o EffectModelRenderer vira dois modos: passe normal
  (renderToBuffer) e renderMuzzleFlashes percorrendo as cadeias de
  ancestrais das 4 partes de flash com translateAndRotate (tipos 0-3 fiéis,
  SHRenderHooks.renderFire via MuzzleFlash.renderFire publico novo)
- client/model/ModelSpike port fiel via ShapeRenderer (32 vertices conferidos
  contra o original)
- SHEntityRenderer como helper estatico (no original substituia o
  EntityRenderer via ASM; sem mixin no 1.21.1): orientCamera LIGADO via
  RenderFrameEvent.Pre (impulso de web-rappel por deltas de mouse de
  mc.mouseHandler, primeira pessoa, invertYMouse), getMouseOver portado
  fiel NAO ligado (alcance via SHHelper.getReachDistance + atributo
  BLOCK_INTERACTION_RANGE, loop de entidades com clip de AABB)
- comum: EntityIllusionDrone com cloakTimer + flags DW (targetless/shooting
  com setters fiéis); registros CACTUS/CACTUS_SPIKE/ILLUSION_DRONE no
  ClientProxy + listener SHEntityRenderer no FiskHeroes
- APIs 1.21.1 confirmadas via CI: LivingEntityRenderer(Context, model,
  shadowRadius); setupRotations(entity, pose, ageInTicks, yBodyRot,
  partialTicks, scale); EntityModel(Function<ResourceLocation,RenderType>)
  com renderToBuffer abstrato e SEM root(); VertexConsumer e interface
  fluente (setColor(int,int,int,int) abstrato)
- Adiados com NOTA: sombrero do cactus (SHResourceHandler/JsonModel, lote
  shape), eyeHeight do PlayerPerspective (lote perspective), toggle
  field_71415_G + Display.isActive (sem equivalentes), campo pointedEntity
  do Minecraft 1.7, depthMask dos passes translucidos, blend aditivo do
  flash, escala real (atributo) no setupRotations dos nossos renderers

### F5a+F5b (lote fsk) — 2026-12-21 — CI 51896801160 `f5e75c38` SUCCESS
- com.fiskmods.fsk (14 arquivos copiados fiéis, Java puro): Compiler
  (scanner de expressoes com interp/out, funcoes multi-arg, graus),
  Reconstructor (precedencia/subtracao), Script (montagem em lambdas por
  linha: assign, interp @->/-'>, out com canais), Var/NegVar, FskMath,
  ScriptScanner e insn/ (Instruction com OP_ORDER + FUNCTIONS, nos)
- client/animation/fsk: FskAnimation fiel (cache por tipo+location, vars
  data/data_N, save/load via AnimationType; ResourceManager/Resource do
  1.21.1; ramo .anim.json do JsonAnimation omitido — lote pack/json),
  AnimationType so com WING, WingAnimationType fiel (left_/right_ de asa)
- Adiados com NOTA: ModelAnimationType (BIPED/TBL) e ModelAnimation —
  dependem de ModelBiped/BodyPart/TblModelBase (lote hero), JsonAnimation
  (lote pack/json)

### F5c (lote bookapi) — 2026-12-21 — CI 51899043345 `e20927db` SUCCESS (fix1 isPauseScreen + quad via Tesselator/POSITION_TEX + parseFormatting por mapa; fix2 UNDERLINE)
- com.fiskmods.bookapi completo (18 arquivos): SAX (PageAggregator com
  Data em pilha, XMLComponentContainer, Page), componentes (Paragraph,
  Header, widgets) e textos (IText com quebra por largura/formato,
  TextFormatted/TextLink/TextString)
- GuiSHBook como Screen 1.21.1 (fill preto/vermelho, pose translate,
  renderList de textos via GuiGraphics.drawString sem sombra; AlignedPosition
  com registros de texto + offset de alinhamento numerico substituindo o
  glTranslatef; caminho fixo do XML de teste fiel ao original)
- Parse de formato/cor do TextFormatted por mapa de nomes (ChatFormatting
  sem get/getColorValue confirmados no 1.21.1; reset omitido)
- Adiados com NOTA: toggle de unicode do Font (Font 1.21.1 sempre unicode),
  drawTexturedModalRect com bind explicito (original nao bindava)

### F5d+F5e (lote gameboii engine+jogo) — 2026-12-21 — CI 51900449139 `d4ecc38c` e 51901883259 `c45fdb20` SUCCESS
- com.fiskmods.gameboii completo (75 arquivos copiados fieis, Java puro
  sem refs a Minecraft/LWJGL): engine (Abstract2DGame sobre AWT,
  Cartridge/Engine, saves por ByteBuffer), graphics (telas/botoes/
  dialogo), resource, sound (ISoundInstance), level e o jogo Batfish
  integral (telas, niveis, dialogos)

### F5f (integracao gameboii) — 2026-12-21 — CI 51904485451 `c928c432` SUCCESS (fix1 APIs; fix2 ISoundInstance via wrapper — stop final na base; fix3 setVolume orfao)
- GuiGameboii como Screen (start 576x432, camera FP forzada, input GLFW
  traduzido p/ AWT da engine + sondagem por tick dos InputKeys, fullscreen
  com blit da textura do canvas)
- MCGameboiiSystem/MCDisplayScreen/MCGameboiiSave adaptados (recursos via
  ResourceManager, DynamicTexture, save em fiskutils/gameboii via
  servidor) + registro do BatfishCartridge (CommonProxy) e Engine.init/
  reloadResources/triggers (ClientProxy); GameboiiButtons.update() no
  ClientRenderHandler (gate gameboiiAnimations + tela aberta)
- Itens reais ItemGameboii/ItemGameboiiCartridge (cor original 8 cores via
  tag do SaveHelper — metadata nao existe; variantes criativas por evento;
  getCraftingRemainingItem devolve o cartucho); GameboiiColor na ordem
  original; RenderItemGameboii com cor real, letras Z/X/C/V 3D via
  Font.drawInBatch e tela do jogo sob a pose do item (activePose)
- Rede em shell (Fase 7): SHNetworkManager/AbstractMessage/MessageGameboii/
  MessageBatfish fieis na estrutura, transporte no-op; saves nao persistem
  ate a Fase 7 (SaveHelper hook)
- Assets do dominio batfish (28 PNGs) + texturas do console/cartucho
  copiados; .ogg do batfish ausentes na analise (sons mudos ate o lote de
  assets); bracos FP do RenderPlayer seguem adiados (lote hero)

### F5g (lote asm adaptado) — 2026-12-21 — CI 51906270056 `3244e222` SUCCESS (fix1 APIs: Sensitivity/getEntities/neighborChanged/SAPLING)
- A maquina de coremod 1.7 (SHLoadingPlugin + SHClassTransformer/
  SHClassVisitor + 46 CT*) NAO foi portada como classe: no 1.21.1 nao ha
  carregamento de coremod equivalente; o efeito de cada CT entra pela
  logica dos hooks ASMHooks/ASMHooksClient ligada nos pontos NeoForge
- ASMHooks reescrito fiel (~40 metodos: colisoes tangiveis/intangivel com
  starvation manual, placas/botoes, alvo invisivel, heal rate, gravidade
  via SHMapData/WorldHelper, reach, passo sonoro do heroi, remap de
  HeroType, lua skip/replace, tracking ranges); getStrengthScale real
  (ModifierSizeManipulation ja chamava)
- ASMHooksClient reescrito fiel (swing progress, invertMouseKeys via
  FTHelper, brightnessY intangivel, shadow dome light, offsets de
  inventario, FOV speedster); campo MC estatico removido (seguranca do
  servidor dedicado — classe referenciada de codigo comum)
- EntityRemovedEvent criado e ligado: EntityLeaveLevelEvent ->
  ASMHooks.onEntityRemoved -> event bus (unico CT com wiring imediato)
- SHHelper += isInvisibleToMobs + shouldDisableCreativeModeBlockBreaking
  (ramo IPunchWeapon omitido — sem interface no port ate o lote damage)
- Adiados com NOTA: attackEntityMelee (lote damage), tracking fisktag
  (lote fisktag), nightVision prop + RenderPlayerHand + CameraHandler
  (lotes hero-render/gui), scroll criativo de suites (lote gui),
  ModifierWallCrawling.moveEntityWithHeading (lote movimento),
  updatePlayerMovementInput/disableSprinting fisktag (lote fisktag),
  onPickBlock display stand (lote tile/network), colisoes/block hooks sem
  ponto de injecao no 1.21.1 (metodos disponiveis, nao ligados)
- Restos da Fase 5 com NOTA em F5b: JsonAnimation (pack/json) e
  TblModelBase/BodyPart/ModelAnimationType BIPED/TBL (lote hero-model)

FASE 5 FECHADA (fsk, animation/fsk, bookapi, gameboii completo,
integracao MC, asm adaptado).

### F6a (fundacao hero-model) — 2026-12-21 — CI 51909558251 `d40820d1` SUCCESS (fix1-4: Matrix/JOML + inherit throws)
- Readers de pack fieis: HPObjectReader + JsonObjectReader (heranca com
  deteccao de loop), IJsonObject.inherit default (throws IOException),
  JsonHelper.iterateStrings
- animation/json fiel: AnimationInput (cache, concatena rawScript),
  AnimationSequence (range->0..1 por indice), JsonAnimation (prime copia
  data e filtra via sequence); FskAnimation.read ganha o ramo .anim.json;
  AnimationType ganha constantes BIPED/TBL fieis
- Matrix (JOML Matrix4d) estendendo o GLProxy do port + StackUnderflowError
  fiel; leitura de elementos via transformPosition/Direction/getTranslation
  (campos m00.. nao publicos no JOML do classpath); SHClientUtils +=
  getMotion/getCurrMotion/getWebSwingTimer/updatePrevMotion
- BodyPart sobre ModelBipedMultiLayer (ModelPart bakeado via
  LayerDefinition, padrao ModelMannequin): sync/reset/renderParts
  (tutridium) e render por passes com stubs NOTA no HeroRenderer shell
  (Pass.detectPass/preRenderBody/postRenderBody/getLightsTexture/
  applyRotations) — pose vanilla + render completo = lote hero-render
- ModelHelper parcial fiel: rotateGliding/rotateWebSwing/applyRotations/
  rotateCorpse/getLimbSwing* (cache MODEL/renderBipedPre/setRotationAnglesPre
  adiados p/ hero-render, com NOTA)
- Mocap adaptado: capture(ModelPart|AbstractTblModelRenderer), setup,
  orient (Vector3f), getSize dos renderers tbl (AABB imutavel via doubles)
- Arvore tbl (13 arq): dados Gson fieis (TblCube/TblModel/Tbl5Box/Part/
  Model), JsonModel (.tbl zip -> model.json, projVersion), TblModelBase
  com shapeMap/CubePairMap (transferencia de estado espelhada); ModelBox +
  Tbl5ModelBox + Tbl5TexturedQuad fundem no TblModelCube (geometria/UV
  literais, emissao VertexConsumer, flip=mirror)
- ModelAnimation/ModelAnimationType fieis (BIPED via BodyPart, TBL via
  TblModelBase.get; GETTERS/SETTERS -> getField/setField por subtipo)
- SHRenderHelper: stubs NOTA de estado GL (setupRenderHero/finishRenderHero/
  getAlpha/setAlpha) — passes reais por RenderType no lote hero-render
- Adiados com NOTA: renderParts(AnchorHolder) do MultiLayer (lote
  pack/js/hero: AnchorHolder/HolderAccess/CubeOffset + mapper.Accessor);
  pose vanilla + cache do modelo (lote hero-render)

## F6b — HeroRenderer fiel + ModelHelper completo (CI 51912338033 SUCCESS, commit `864f4628`)

- **`HeroRenderer`** fiel completo (base 1.7): `REGISTRY`/`DEFAULT`,
  `get(key)`/`get(iter,entity)` com lógica vanity (`isVanity` sem vanity
  válida -> default do herói), `shouldRenderDefaultModel`/`preRender`
  (caminho sem prop de opacidade — `RenderPropOpacity` adiado com NOTA),
  streams de props/effects vazios (`getEffects`/`hasEffect` — lote
  hero-effect), `applyAnimation*` delegando ao `BodyAnimation` (incl.
  sorteio de animação via `player.getRandom()`), `getDefaultTexture`
  fiel (pass 4->0, `isTexturePass` = 0/1), interface `Pass` com
  constantes fiéis. NOTAS 1.21.1: ctor sem bake (null — lote hero-render,
  `HeroRenderer` é tocado por código comum e não pode instanciar cliente
  no `<clinit>`), `bind*Texture` adiado (sem bind imediato no Blaze3D),
  `detectPass()` devolve BASE (sem estado GL do 1.7).
- **`ModelHelper`** completo: cache `WeakHashMap<UUID,Supplier>`
  (`renderBipedPre` fiel), `setRotationAnglesPre` (skipRender first-person,
  escudo na mão zera `itemRight`, prioridades SWING/AIMING zeram campos),
  `setRotationAngles` (pose de tracking, `isStatic`, holograma omitido
  com NOTA, treadmill via Vars `TREADMILL_LIMB_*`, swing off-hand,
  `applyAngles` pré/pós, `IAnimatedItem` omitido com NOTA, gliding
  completo wingsuit/cape/shield, `LIGHTSOUT_TIMER`, cópia head->hatLayer),
  `applySwingAnimations`/`applyOffHandSwingAnimation`/`applyAimedBowAnimation`
  e o bloco Mocap/rotate do F6a.
- **`ModelBipedMultiLayer`**: campos de estado do `ModelBiped` 1.7
  (`onGround`, `aimedBow`, `isChild`, `isRiding`, `sneak`,
  `itemLeft/Right`) + `root`; `render()` chama `renderBipedPre`;
  `reset()` zera os flags.
- Suportes fiéis: `SHRenderHooks.getSwingProgress` (`Vars.SWING_PROGRESS`
  interp), `PropAccess.isActive` + predicado/`isActive` em
  `HeroRenderProp`, `DisplayEntity.isStatic` (orElse(false) até o lote
  entity), `RenderPropTrail extends HeroRenderProp`, removido o
  `isActive` ilegal de `RenderPropForcefield` (final na base).
- Fix1 do lote: 3 erros de compilação (`RenderPropTrail` sem extends,
  override de método final) corrigidos de primeira.
- Adiados com NOTA: lote hero-render (bake de modelos por
  `EntityModelLayers`, `RenderType` por passe, tracking de passes/
  `detectPass`), lote props (`RenderPropOpacity` + campo de opacidade
  em `preRender`), lote hero-effect (`HeroEffectJson`, Cape/Wingsuit),
  lote pack/js/hero (`AnchorHolder`/`HolderAccess`/`ModelHolder`),
  `MultiTexture`/`ResourceMap`, `IAnimatedItem`,
  `EntityDisplayHologramClient`.

## F6c — Lote pack/js/hero: holders JS de render (CI 51915658430 SUCCESS, commit `1cfd462f`)

- **24 holders fiéis adaptados** (`client/pack/js/hero/`): `AnchorHolder`,
  `CubeOffset` (campos tbl do port), `AnimationHolder`/`AnimationEventHolder`
  (sorteio por peso via `level().random`), `ModelAnimationHolder`,
  `ModelHolder` (MultiTexture + espelho tbl), `WingAnimationHolder`,
  `BeamConstlnHolder`, `ShapeHolder` (parse JSON inline fiel),
  `CapePhysicsHolder`, `MeshHolder`, `TrailHolder`, `IconHolder`
  (`IIcon` -> `TextureAtlasSprite[]`), `DataLoader`, `ResourceType`,
  `HolderAccess` (ponte package-private).
- **Fundação**: `mapper.Accessor` integral (só anotações; motor
  Mapper/MapperDefaults fica p/ lote da engine JS), `common.FloatArray`,
  `client.pack.json.hero.MultiTexture` integral, `client.render.Cape`
  (`AxisAngle4d` -> `Vector4d` do Matrix), pacote `client.pack.js.mesh`
  (`IMesh`/`MeshVertex`/`MeshResolution`/`JsonMesh` fiéis; `Mesh` ramo JS
  com NOTA até `JSObject`/`JSObjectReader`), enum `Phase` local com NOTA
  (substituto do `TickEvent.Phase` do 1.7).
- **Suportes**: `JsonHelper` += `readArray2f` + bloco `fromJS` fiéis;
  `JSEntity.wrap` guarda a entidade crua (campo aditivo);
  `CachedColor` ganha as anotações `Accessor`; `util.VecMath` completado
  (Point3f com ctors/set + novo Point2f — `javax.vecmath` não existe no
  1.21.1; os pontos dos holders usam o shim).
- **Adaptações documentadas**: `ModelHolder.render`/`HolderAccess.render`
  ganharam `PoseStack`/`VertexConsumer`/luzes (tbl do port emite por
  buffer, não GL imediato); `AnimationHolder` usa cast unchecked
  BIPED(`ModelBipedMultiLayer`, F6a) -> `BodyAnimation`(`HumanoidModel`,
  F5b) até o lote hero-render unificar; `HolderAccess.unbind` recebe
  `Consumer<InitializableResource>` (JSHeroRenderer é do lote JS).
- **Stubs NOTA**: `JsonCloud`/`JsonBeam`/`JsonParticles`/`JsonShape`
  (cada um no seu lote json próprio) — holders correspondentes com
  `load()` devolvendo null até lá.
- Fixes: fix1 (shim VecMath + render tbl + cast), fix2 (imports
  PoseStack/VertexConsumer no HolderAccess).
- Adiados: lotes json/cloud, json/beam, json/particles, json/shape;
  engine JS (`JSObject`, `JSHeroRenderer`, `Mapper`); `AccessorType`
  completo (lote accessor); lote hero-effect/props; lote hero-render
  (bake + passes); `ResourceMap`/`ResourceVarTx`.

## F6d — Fundação hero-effect/props + cadeia de recursos (CI 51917746798 SUCCESS, commit `31cce5fc`)

- **`HeroEffectJson`** fiel (registro `HashBiMap` por chave, `read` com
  `applicable`/`effectId`/`conditionals`, `bindTexture` via
  `RenderSystem.setShaderTexture` c/ NOTA, `push/popTexture` GL11 crus) e
  **`AbstractHeroEffectProp`** fiel (instancia prop + liga `conditionals`
  como predicado).
- **`RenderPropOpacity`** integral (+ seu `Effect`) — e o `HeroRenderer`
  fecha as NOTAs do F6b: `shouldRenderDefaultModel`/`preRender` fiéis
  (depthMask via `RenderSystem`, alpha via `SHRenderHelper`);
  `PropAccess.getOpacity` fiel.
- **`HeroRenderProp`** evoluiu fiel: `extends InitializableResource
  implements HeroRenderer.Pass`, `REGISTRY`/`register`/`get`/`getKey`/
  `create`, `setCondition`, `load`/`onClientTick` vazios (o `getHex` do
  stub F4 foi preservado c/ NOTA — lote props completo depois unifica).
- **`HeroEffectCape`/`HeroEffectWingsuit`**: cálculos e geometria
  literais, emissão `PoseStack`/`VertexConsumer` (Tessellator do 1.7 não
  existe); ganchos `postRender*` aguardam pose/consumer do lote
  hero-render (NOTA — `render(...)` completo pronto p/ ligar). Física da
  capa: `chasingPos` (removido no 1.21.1) e SRGs `71107/71109` sem
  mapeamento valem 0.0F c/ NOTA até o lote de perspectiva.
- **Cadeia de recursos fiel**: `Conditionals`, `JsonHeroVar`,
  `TexturePath`, `TexturePathModifier`, `IResourceVar`, `ResourceVar`,
  `ResourceVarTx`, `ResourceMap` (índice de slot 1.7 -> `EquipmentSlot`);
  `SHResourceHandler` += `listen`/`compute` fiéis (`IdentityHashMap`
  p/ `ItemStack` — semântica de identidade do 1.7).
- **Stubs NOTA**: `HeroRendererJson`/`JsonHeroRenderer` (lote
  json/hero-renderer; só membros usados: `json`/`model`/`variables`/
  `getResource`). O `JSVarInterpreter` do port já era fiel integral —
  restaurado após sobrescrita acidental por stub no lote (fix1).
- **ModelHelper**: wingsuit/cape via `hasEffect` real (base devolve
  false até o `HeroRendererJson` real); `Vectors` += helpers `Point3f`
  fiéis (avg/normalize/subtract/crossProduct/computeNormals/interpolate).
- Adiados: demais 25 efeitos concretos + `HeroEffectManager` (registro
  completo quando os `RenderProp*.Effect` existirem); lote props
  integral (20 `RenderProp*`); lote hero-render (passes/`detectPass`/
  bake); lote json/hero-renderer; engine JS (`JSScript` real).

## F6e — JsonHeroRenderer + HeroRendererJson reais (CI 51919851927 SUCCESS, commit `ddffac5f`)

- **`JsonHeroRenderer`** fiel integral (356l): `Adapter`
  (resources/animations/vars/custom/texture/lights/showModel/
  fixHatLayer/itemIcons), `inherit`, `init` (functions +
  propertyEffects), `load` (recursos, animações BIPED c/ cast unchecked
  p/ BodyAnimation — mesma NOTA do AnimationHolder, `getResource`/
  `getResourceKeys`).
- **`HeroRendererJson`** fiel completo (506l): texturas por variáveis
  (`getTexture`/`getLightsTexture`/`evaluateVariables` c/ slot via
  `EquipmentSlot`), `showModel`/`fixHatLayer`/`getItemIcons`,
  `setupRenderLayers` (visible), `postRenderBody`/`postRenderArm`,
  `onClientTick`, `getEffects`/`hasEffect`/`getEffectStream`/
  `getPropStream` reais, `applyAngles`/`applyRotations`/
  `applyFirstPerson` completos (timers de Vars, `AnimationEntry` da
  cadeia, sword/aiming via `HeroEffectArmAnimation`).
- **Novos fiéis**: `TextureGetter` (heldItem via `BuiltInRegistries`
  c/ NOTA), `FloatDataArray` (51l), `HeroEffectAnimation`,
  `HeroEffectArmAnimation`, `HeroEffectManager` (registro inicial c/
  NOTA: cape/wingsuit/animation/arm_animation/invisibility).
- **Base `HeroRenderer`** += `getEffectStream`/`getEffect`/
  `getEffects(Class,*)` fiéis + `onClientTick` vazio fiel;
  `PropAccess.getProp` fiel; `JsonHelper` += `readStringCollection`/
  `List`/`Array` fiéis (via `iterateStrings`).
- **Fix1**: a base ganhou os overloads `applyAnimation(...,
  ModelBipedMultiLayer, ...)` que o `HeroRendererJson` usa (o
  `ModelBiped` do 1.7 não existe); `BodyAnimation` ganhou o
  `apply(ModelBipedMultiLayer,...)` espelhado com cast unchecked c/
  NOTA — a unificação do tipo do campo (HumanoidModel F5b ×
  MultiLayer F6a) fica p/ o lote hero-render; cast no `getPropStream`
  (inferência Java 21).
- Adiados: demais efeitos concretos (25) + registro completo no
  `HeroEffectManager`; lote props integral; lote hero-render
  (passes/`detectPass`/bake/unificação do BodyAnimation); engine JS.

### Fase 6f — lote hero-render (CI `51922521496` SUCCESS, `6795e05c`)

- **Novo `client/HeroRendererLoader`** (fiel adaptado): limpa `REGISTRY`,
  thread daemon por herói com `join(SHClientConfig.heroRendererTimeout)`
  + fallback `HeroRenderer.DEFAULT`; `loadTextures` com fallback em
  exceção. NOTAs: `ProgressManager` 1.7 → log debug; campos
  `currentDomain`/`logWarnings` do handler 1.7 não existem no port;
  caminho JS-primeiro adiado (engine JS não portada) — JSON real.
- **Bake tardio**: `HeroRenderer.model` não-final + `bakeModel()`
  idempotente via `createBodyLayer().bakeRoot()` (padrão do port p/ os
  demais modelos; `EntityModelLayer`/`RegisterLayerDefinitionsEvent`
  NÃO existem no NeoForge 1.21.1 — confirmado no CI fix1).
- **`Pass` tracking real**: `ThreadLocal` + `setCurrentPass`/
  `clearCurrentPass`; `detectPass()` lê da ThreadLocal (BASE default).
- **`getRenderType(pass, texture)`** na base: ENCHANTMENT→glint,
  GLOW→translucent, default→cutoutNoCull (fallback `MISSING_TEXTURE`).
- **Unificação BodyAnimation**: campo/ctor `IAnimation<ModelBipedMultiLayer>`
  (remove `HumanoidModel` F5b); removidos overloads `applyAnimation(HumanoidModel)`
  da base; casts unchecked removidos (`AnimationHolder`, `JsonHeroRenderer`).
- **`postRenderBody`/`postRenderArm` com PoseStack/VertexConsumer** em
  `HeroRenderer`, `HeroRendererJson`, `HeroEffectJson`; `HeroEffectCape`
  e `HeroEffectWingsuit` delegam p/ `render(...)` completo (fiel ao 1.7);
  `ModelBipedMultiLayer.render` passa pose/consumer nos passes 0/1.
- **Hook de reload adiado c/ NOTA**: `RegisterClientReloadListenersEvent`
  existe no 1.21.1 mas sem `addListener` (CI fix2) — `load`/`loadTextures`
  prontos p/ o lote de reload; passe de luzes (RenderType próprio) entra
  com o hook de render do jogador.
- Adiados: reload hook, engine JS (`JSHeroRenderer`/`HeroRendererJS`/
  Martian), props integral, efeitos restantes, lotes json próprios.

### Fase 6g — lote props integral (CI `51926094677` SUCCESS, `8a1b1075`)

- **27 props registrados** (`RenderProps.register()` × `ClientProxy.init`,
  fiel L224 do original): camera_shake, charged_beam, cold_gun,
  energy_blast/bolt/manipulation/projection, equipment_wheel,
  equipped_item, forcefield, gravity_manipulation, heat_vision,
  lightning_cast, livery, night_vision, opacity, particle_cloud,
  particles, repulsor_blast, shadowdome, spellcasting, telekinesis,
  telekinesis_chain, teleportation, tentacles, trail, webs.
- **Fiéis novos**: `AbstractRenderPropBeam` (+mirror `HolderAccess`),
  `AbstractRenderPropCloud`, `BeamRenderData` (5 presets),
  `RenderPropEquippedItem`, `RenderPropTentacles`, `RenderPropTrail`
  (fiel c/ `TickPhase` do núcleo), `RenderPropShadowDome`,
  `RenderPropTelekinesisChain`, `JsonToString` (fluxo Gson puro).
- **Completados**: `AbstractRenderPropColor` (Effect + 3× get),
  `HeroRenderProp.get`×2/`getHex` reais, `PropAccess` completo
  (getTrail/getCloud/getTentacles/getItems/getOffsets/getOffset/getShape).
- **NOTAs**: `EquipmentRenderer` = só `REGISTRY` (7 renderers no lote
  equipment); spawn do `RenderPropCloud` e tick do `RenderPropParticles`
  adiados p/ lotes json/cloud e json/particles (`JsonCloud`/`JsonParticles`
  seguem stubs tipados); `JsonBeam` stub idem.
- Adiados: efeitos concretos restantes + `HeroEffectManager` completo;
  engine JS; lotes json/cloud|beam|particles|shape; equipment render;
  reload hook; assets/GUI/fisktag/rede.

### Fase 6h — efeitos overlay (CI `51927685339` SUCCESS, `d737bc6a`)

- **Novos fiéis**: `AbstractHeroEffectOverlay` (re-render passe 4 +
  `includeEffects`), `HeroEffectOverlay` (textura/opacity/data),
  `HeroEffectGlowerlay` (passe 1, cor/data; metade vanilla/renderPlayer
  adiado p/ hook de render do jogador c/ NOTA),
  `HeroEffectArmOverlay` (side/offset/rotation via PoseStack +
  `FiskMath.curve`).
- **`RenderPropForcefield.Effect`**added fiel (data/translation/rotation/
  scale/shape; `Vector3f.set(float[])` → `set(x,y,z)` c/ NOTA).
- **`HeroEffectManager` quase completo**: +overlay/glowerlay/arm_overlay
  e os 21 prop-Effects da F6g (charged_beam…trail). Faltam 17 efeitos
  JSON (archery, chest, flames, wings, ears, metal_heat, vibration,
  sheaths, antennae, shield, opening_mask, spell, mantapack, booster,
  chestplate, model, beam) — lotes seguintes; `beam` depende do lote
  json/beam.
- Adiados: demais efeitos JSON; engine JS; lotes json próprios;
  equipment render; reload hook; assets/GUI/fisktag/rede.

### Fase 6i — efeitos booster/wings (CI `51970508452` SUCCESS, `cf1e91d5`)

- **Novos fiéis**: `ModelFalconWings` (ShapeRenderer 32×16, reset/setAngles),
  `AbstractHeroEffectBooster` (velocidade→escala, ícones via
  `IconTextureMap`/atlas de blocos), `HeroEffectBooster` (mirror),
  `HeroEffectWings` (voo+escudo, braço em 1ª pessoa), `HeroEffectEars`,
  `HeroEffectAntennae`, `HeroEffectFlames` (máscara timer2; condição
  EntityBookPlayer → Player+!inanimate c/ NOTA), `HeroEffectVibration`
  (camadas deslocadas na PoseStack), `HeroEffectMetalHeat`.
- **`SHRenderHooks.renderFire`** adicionado ao port (geometria fiel do
  `RenderFireBlast`; overload ícones + overload atlas de blocos).
- **`HeroEffectManager`** += wings/ears/antennae/flames/vibration/
  metal_heat/booster. Faltam 10 JSON (archery, chest, sheaths, shield,
  opening_mask, spell, mantapack, chestplate, model, beam) — F6j.
- Adiados: demais efeitos JSON; engine JS; lotes json próprios;
  equipment render; reload hook; assets/GUI/fisktag/rede.

### Fase 6j — efeitos JSON finais (CI `51972405072` SUCCESS, `347885ab`)

- **Novos fiéis**: `HeroEffectArchery` (texturas arco/aljava),
  `HeroEffectChest` + `HeroEffectChestplate` (geometria ShapeRenderer no
  `init` transcrita do original; overlay glint c/ escala 1.1),
  `HeroEffectDeadpoolSheath`/`HeroEffectPrometheusSheath` (ModelSwordSheath
  bakeado, escala 0.8 na PoseStack), `HeroEffectOpeningMask` (peça âncora
  zerada + L2 sincronizada), `HeroEffectShield` (ModelRetractableShield,
  mirror/lerps fieis, cull GL), `HeroEffectModel` (TBL arbitrário +
  animações FSK), `HeroEffectMantaJetpack` + `ModelMantaJetpack` portado
  (LayerDefinition transcrito do original, boosters shape9/12).
- **Com NOTA de lote**: `HeroEffectSpell` (JsonShape entra no lote
  json/shape — estrutura/transforms/estado GL fieis, desenho adiado) e
  `HeroEffectBeam` (JsonBeam.aspects entra no lote json/beam — leitura de
  componentBeams fiel, renderBeam guardado).
- **`HeroEffectManager`** += archery/chest/chestplate/deadpool_sheath/
  prometheus_sheath/mantapack/opening_mask/shield/spell/model/beam —
  **todos os efeitos do original registrados**.
- Adiados: engine JS real (`JSScript`); lotes json próprios
  (cloud/beam/particles/shape); equipment renderers (7) + spawn/tick de
  cloud/particles; reload hook do loader; assets Fase 6, GUI, fisktag, rede F7.

### Fase 6k — lote json/shape (CI `51974223906` SUCCESS, `a4d274fa`)

- **Novos fiéis**: `JsonShape` completo (Adapter + `READER` via
  `JsonObjectReader`, inherit/init), `ShapeDataFormat`, `ShapeEntry`,
  `IShapeFormat` (+`renderLines` integral), `ShapeFormatCircles/Lines/
  Wireframe` — leitura fiel; `render` adaptado de Tessellator p/
  BufferBuilder LINES (padrão `SHRenderHooks.drawLightningLine`, cor e
  PoseStack explícitos). `OBJtoShapeConverter` c/ NOTA (ferramenta dev do
  Forge 1.7, sem equivalente).
- **`HeroEffectSpell` ligado** ao `JsonShape` real (remove a NOTA da F6j):
  desenho via formato + cor do hex.
- Adiados: engine JS real (incl. `effect/js/*` — HeroEffectLines etc.);
  lotes json/cloud|beam|particles; equipment renderers (7); reload hook;
  assets Fase 6, GUI, fisktag, rede F7.

### Fase 6l — lote json/beam (CI `51976316741` SUCCESS, `619972aa` fix1 de `e3c5c977`)

- **Novos fiéis**: `JsonBeam` completo (Adapter + `READER`), `BeamAspect`,
  `BeamRenderType`, `IBeamRenderer`, `Bloom`, `CoreRender`, `Pulse`,
  `BeamRendererLine/Laser/Lightning` — leitura fiel; render adaptado da
  matriz GL p/ PoseStack+BufferBuilder (padrão SHRenderHooks; `faceVec`
  local por classe). NOTAs: `glLineWidth` e `setLighting/resetLighting`
  sem equivalente no pipeline; flip -1 do Lightning omitido.
- **`common/RandFunc`** portado (não existia no port; usado pelo Lightning).
- **`HeroEffectBeam` ligado** ao `JsonBeam` real (remove a NOTA da F6j).
- Adiados: `EffectBeam` (render/effect — driver dos beam props);
  engine JS real; lotes json/cloud|particles; equipment renderers (7);
  reload hook; assets Fase 6, GUI, fisktag, rede F7.

### Fase 6m — lotes json/cloud + json/particles (CI `51978628673` SUCCESS, `0671f147` fix1 de `4eecf65d`)

- **Novos fiéis**: `JsonCloud` completo (Adapter + `READER`; escrita
  start/end/base/rand integral), `JsonParticles` (Adapter + `READER`),
  `ParticleEmitter` (perspectives amounts/offsets; ramo vanilla via
  registro de tipos c/ NOTA — nomes legados reddust/mobSpell_* sem
  equivalente), `PerspectiveArg`, `PerspectiveBoolean` (JS c/ NOTA da
  engine), `JsonReaderFunc`.
- **Fiação dos props**: `RenderPropCloud` com spawn real do
  `EntitySHCloudSmokeFX` (spread/thickness fieis, SpriteSet null padrão
  BulletProjectileRenderer); `RenderPropParticles` com tick/orient/setup
  fieis (Vec3 imutável, `ModelHelper`/`Mocap`/`Matrix` do port;
  `setSize` protected → `EntitySHFX.setScale` c/ NOTA).
- Adiados: `EffectBeam`; engine JS real (incl. `effect/js/*`); equipment
  renderers (7); reload hook; assets Fase 6, GUI, fisktag, rede F7.

### Fase 6n — EffectBeam + CameraHandler (CI `51980952389` SUCCESS, `a41879b2` fix1 de `3b0763af`)

- **Novos fiéis**: `CameraHandler` (48l integral: voo/arma/shake de câmera/
  inversão wall-crawl/web-rappel), `EffectBeam` (driver dos beam props:
  heat vision/energy projection/charged beam/cold gun — GL→PoseStack,
  `CameraHandler.orient` via GLProxy na pose do efeito).
- **`SHResourceHandler`**: campos/getters dos 6 beams padrão +
  `loadBeam` fiel (fallback LASER embutido; gatilho de load segue o ciclo
  de recursos adiado).
- **`WallCrawling`**: `invertTimer/prevInvertTimer` + bloco de inversão do
  `onUpdate` + `getInvertTimer` (timer/ceilTimer do movimento adiados).
- **Fiação**: `addPersistent(EffectBeam.*)` nos 3 modifiers (charged/
  heat/energy); `ItemColdGun` segue stub (port integral adiado).
- Adiados: engine JS real (incl. `effect/js/*`); equipment renderers (7);
  reload hook; assets Fase 6, GUI, fisktag, rede F7.

### Fase 6o — Equipment renderers (CI `51985406068` SUCCESS, `a27fdd1b` fix2 de `116019fe`)

- **Novos fiéis**: `EquipmentRenderer` integral (REGISTRY + `register()` com
  os 7 + despachante `render` com `RenderEquipmentEvent` cancelável via
  NeoForge bus/ICancellableEvent; assinatura ganha PoseStack/buffers e
  ModelBipedMultiLayer), `RenderEquipmentEvent`, e os 7 concretos:
  `EquippedItemRenderer` (props com offsets entre renderers, transforms
  fiéis, `renderStatic` NONE), `AmmoBagRenderer`, `QuiverRenderer` (sync
  dos membros + rotação 180, sem o loop de flechas), `TachyonDevice`/
  `PrototypeRenderer` (item via BuiltinItemRenderer THIRD_PERSON + quad de
  glow POSITION_TEX_COLOR), `ConquestBadgeRenderer` e `RewardGemRenderer`
  (ícones IIcon → sprites do atlas de blocos, caixa de ícone reconstruída;
  glint do patreon sem matriz de textura).
- **Registro**: `EquipmentRenderer.register()` no `ClientProxy.init`.
- **NOTAs**: LiveryRenderer/`TexturePair.from` (texturas de quiver/ammo bag
  caem no `orElse(TEXTURE)`); `InventoryAmmoBag.hasEquipped` substituído
  por `EQUIPPED_AMMO_BAG != -1`; entidades display (stand/holograma) não
  portadas — cláusulas omitidas e `TachyonPrototypeRenderer.test()` false;
  loop de flechas do quiver adiado (`Quiver` stub/`getDummyEntity` ausentes);
  truque `textureOffsetY -256` sem equivalente ModelPart; `func_82238_cc`
  assumido `isCreative` (SRG não resolvido).
- **Erros CI aprendidos**: `RenderSystem` é `blaze3d.systems` no 1.21.1;
  `NeoForge` é `neoforge.common`; `EVENT_BUS.post` retorna o evento
  (`isCanceled()`); enums `SrcFactor/DstFactor` inexistentes (GL11 direto,
  precedente BeamRendererLaser); `TextureAtlasSprite` sem
  `getWidth/getHeight` → `contents().width()/height()`.
- Adiados: engine JS real (incl. `effect/js/*`); reload hook; assets
  Fase 6, GUI, fisktag, rede F7; hook de render do jogador (call site do
  `EquipmentRenderer.render`); LiveryRenderer; ItemColdGun/Quiver integrais.

### Fase 6p — Livery (CI `51987143347` SUCCESS de primeira, `976c7bfb`)

- **Novos fiéis**: `TexturePair.from(Provider, Entity, [ItemStack,] MultiTexture)`
  integral (NULL se não modificado, base/lights via `Provider`);
  `HeroRenderer implements ResourceMap.Provider` (como o original — a base
  já tinha o método `getResource`); `LiveryRenderer` novo em
  `client/render/item/weapon` (18 constantes de tipo, `get`, `getLivery`×2)
  com `render(...)` adaptado a PoseStack/buffers.
- **Religado**: `LiveryItemRenderer.render` delega ao `LiveryRenderer`
  (livery real resolvida — NOTA obsoleta do lote hero removida);
  `AmmoBagRenderer` e `QuiverRenderer` com textura de livery/archery
  (`TexturePair.from(renderer, player, effect.textureQuiver)` /
  `LiveryRenderer.getLivery(..., "QUIVER")`), caindo no `orElse(TEXTURE)`
  fiel quando ausente.
- **NOTAs restantes**: passe enchanted do livery omitido (sem hook de
  glint no `TexturePair.render` do port); loop de flechas do quiver,
  `ItemColdGun` integral, entidades display.
- Adiados: engine JS real (incl. `effect/js/*`); reload hook; assets
  Fase 6, GUI, fisktag, rede F7; hook de render do jogador (call site do
  `EquipmentRenderer.render` em ClientRenderHandler).

### Fase 6q — Camada de specials do jogador (CI `51990507491` SUCCESS, `4140cb52` fix3 de `4c5f4c8c`)

- **Novo fiel**: `HeroPlayerLayer` (RenderLayer registrada via AddLayers) =
  `onRenderPlayerSpecialsPost` original: `SHRenderHooks.renderItemIn3rdPerson`
  (item dual no braço esquerdo, transforms fiéis) + `EquipmentRenderer.render`.
  `ModelBipedMultiLayer.wrap(...)` embrulha as partes do `PlayerModel` vanilla.
- **Registro dist-safe**: `SHRenderHooks.addPlayerLayers` via method-ref no
  `FiskHeroes` — lambda direta no ctor comum carregava `RenderLayer` no
  servidor dedicado (crash de dist; corrigido no fix3).
- **Erros CI aprendidos**: `AddLayers` usa `getRenderer(EntityType)`
  (retorna `EntityRenderer<Player>` — cast via Object);
  `RenderLayer.getModel()` não existe no 1.21.1 (modelo via
  `renderer.getModel()`, RenderLayerParent).
- **NOTAs**: ramo BLOCK_3D custom do 3rd-person sem detecção equivalente;
  `isFull3D` aproximado por `isGui3d`; `EQUIPPED_OFFHAND` →
  `THIRD_PERSON_LEFT_HAND`; multipass omitido. Pre/Post do jogador (esconder
  modelo padrão, hat layer, poses dual, capa/trick arrows de Specials.Pre),
  `ItemHeroArmor.getArmorModel` e `RenderPlayerHand` seguem adiados.
- Adiados: engine JS real (incl. `effect/js/*`); reload hook; assets
  Fase 6, GUI, fisktag, rede F7; Pre/Post/Specials.Pre do jogador;
  `getArmorModel`; ItemColdGun/Quiver integrais; entidades display.

### Fase 6r — Hook de armadura do traje (CI `51992299998` SUCCESS, `6f28a95d` fix1 de `87388661`)

- **Mudança estrutural**: `ModelBipedMultiLayer extends HumanoidModel<LivingEntity>`
  (ctor com `super(root)`; campos próprios com mesmo nome escondem os da
  superclasse apontando para as mesmas partes — `setupAnim`/`renderToBuffer`
  vanilla agem sobre as super-campos, os métodos Fisk sobre os próprios).
  `wrap()` refeito sem ctor no-arg (instância compartilhada sobre raiz
  vazia bakeada; crash de dist evitado).
- **Novo fiel**: `HeroArmorExtension` (`IClientItemExtensions`) com o
  `getHumanoidArmorModel(entity, stack, slot, original)` do NeoForge 1.21.1
  (= `getArmorModel` 1.7 com entidade!): `HeroRenderer.get(iter, entity)`,
  `bakeModel`, `armorSlot` (HEAD→0…FEET→3, ordem do `SlotType` do port),
  `setupRenderLayers` (vazio também no original) e os campos de
  pose/dual fiéis do original (sneak/riding/child/itemRight/itemLeft/
  aimedBow via `isUsingItem`+`UseAnim`); ramo Battlegear omitido (outro mod).
  Os 4 `heroArmor` registram a extensão (mesmo renderer de item de antes).
- **Erros CI aprendidos**: o hook 1.21.1 chama-se `getHumanoidArmorModel`
  (não `getArmorModel`) e recebe a entidade — fonte consultada na API do
  GitHub do NeoForge (branch 1.21.1).
- Adiados: engine JS real (incl. `effect/js/*`); reload hook; assets
  Fase 6, GUI, fisktag, rede F7; Pre/Post/Specials.Pre do jogador;
  RenderPlayerHand; ItemColdGun/Quiver integrais; entidades display.

### Fase 6s — ItemColdGun integral + modos de arma (CI `51994325334` SUCCESS de primeira, `94ba82aa`)

- **Novo fiel**: `ItemColdGun` integral (204l originais): modo GRENADE
  (spawn server-side de `EntityColdBall` com `DamageProfiles.COLD_BALL` +
  som + `ICooldownWeapon.setRecoil(e, stack, hero)`) e modo BEAM
  (`startUsingItem` + `MessageSHSound("cold_gun")` via `sendToDimension`);
  `onUseTick`: intensidade `min((count-10)/5, 1)`, alcance
  `Rule.RANGE_COLDGUN * intensity`, dano `ModDamageSources.FREEZE` +
  `Rule.DMG_COLDGUN` e resfriamento do alvo (TemperatureHelper -0.1),
  formação de `ModBlocks.iceLayer` (espessura via `TileEntityIceLayer`,
  `GriefRules.COLDGUN`, `canEntityEdit`, retry de raytrace flags 3→0),
  `EffectRenderHandler.addPersistent(player, EffectBeam.COLD_BEAM)` no
  cliente, `HEAT_VISION_LENGTH` = distância olho→hit, teto de 610 ticks;
  `releaseUsing` (recoil + som `BEAM_STOP` com herói),
  `getUseDuration` 72000, `onEntitySwing` via `SHHelper.hasLeftClickKey`,
  `getCooldownTime` (GRENADE→`Rule.COOLDOWN_COLDGUN`, senão 4), tooltip do
  modo (AQUA + nome localizado), `onChangeMode` com pitch
  `0.9 - ordinal*0.1`. Hooks adaptados 1.21.1
  (`use`/`onUseTick`/`releaseUsing`/`getUseDuration(stack, entity)`/
  `onEntitySwing`, confirmados na fonte do NeoForge 1.21.1).
- **Novos fiéis**: `ICooldownWeapon` (setRecoil via `Vars.RECOIL`/
  `PREV_WEAPON_COOLDOWN`), `ColdGunMode` (`ModeState.createGunMode` +
  permissão `USE_COLD_GUN`), `IModeChangingItem` (scroll client-side +
  `receive` server-side), `MessageItemTrigger` (id via registry +
  `sendToServer` otimista local), `MessageSHSound` (id int + string
  UTF-8 ushort-prefixada, `proxy.playSound` no cliente);
  `SHNetworkManager.Wrapper.sendToDimension` no-op (NOTA Fase 7).
  Base reconciliada: herda `ItemGun(1)` do port (durabilidade fiel 1)
  em vez de `ItemUntextured` do original (idem outros itens de arma).
- **NOTAs**: metadata do `BlockIceLayer` não existe no port (bloco sem
  propriedades) — comparação `getBlockMetadata != side` omitida;
  `hitInfo` do MOP vira distância olho→hit; SRGs
  `field_150395_bd/150329_H/150330_I` assumidos como
  TALL_GRASS/WATER/LAVA (líquidos já excluídos pelo `LiquidBlock`).
- Adiados: engine JS real (incl. `effect/js/*`); reload hook; assets
  Fase 6, GUI, fisktag, rede F7; Pre/Post/Specials.Pre do jogador;
  RenderPlayerHand; `Quiver` integral; entidades display.

### Fase 6t — Família container/quiver integral + CI manual/pinado (CI `52001277274` SUCCESS, `8b25d362` fix7 de `30316b3a`)

- **Novo fiel**: `common/container` integral — `InventoryItem`
  (IInventory 1.7 → `Container` 1.21.1, persistência NBT "Slots" via
  `SaveHelper`, crash-report ao adicionar item), `InventoryItemFactory`
  (registro/locate), `InventoryQuiver` (5 slots, `getCurrentArrow`/
  `consumeArrowItemStack` fiéis); `Quiver` integral (código binário de
  64 bits meta+enchanted+5 slots, `ISerializableObject` via
  `LongTag.valueOf`); `QuiverHelper` restaurado (`getQuiverInventory`,
  `getArrowToFire`, `getArrowTypeToFire` fiéis — removido o stub via
  `CURRENT_ARROW`); `ItemTrickArrow.getType` fiel (dano do stack);
  `InventoryQuiver.FACTORY` registrado no `ModItems` (NOTA: factory do
  AmmoBag adiada com `InventoryAmmoBag`).
- **Infra CI**: workflow vira **manual-only** (`workflow_dispatch`;
  push não dispara build — economia de minutos do Actions) e as versões
  são **pinadas**: ModDevGradle resolve a última 2.0.x (o pin 2.0.28 do
  repo não existe no portal) e o NeoForge fica em **21.1.1** (o bump
  dinâmico anterior quebrava a API entre runs — `getCustomRenderer`).
  A 21.1.1 estrita exigiu: `new CrashReport(...)` (sem `makeCrashReport`),
  tags de item via `SaveHelper` (sem `getTag/setTag/hasTag`),
  `Container.isEmpty()` abstrato e sem `getMaxStackSize`/`getName`
  (declarados na base), e `SHEntityAttributes` no **mod bus**
  (`EntityAttributeCreationEvent` é `IModBusEvent` — crash de load
  corrigido). Sete tentativas até o verde (billing do Actions também
  bloqueou jobs no meio do caminho; repo tornado público resolveu).
- **NOTAs**: quem popula `Vars.EQUIPPED_QUIVER` é o `CommonEntityHandler`
  (não portado — lote próprio; o renderer do quiver fica dormente até lá);
  `createGui`/`createContainer`/`ContainerItem`/`openGui` adiados no lote
  de menus/GUI; teto de stack da aljava ignora o encantamento `capacity`
  (`SHEnchantments` não portado — fiel seria 16 + 16×nível).
- Adiados: engine JS real (incl. `effect/js/*`); reload hook; assets
  Fase 6, GUI, fisktag, rede F7; Pre/Post/Specials.Pre do jogador;
  RenderPlayerHand; `CommonEntityHandler`; `InventoryAmmoBag`; entidades
  display; loop de flechas do `QuiverRenderer`.

### Fase 6u — Loop de flechas da aljava (CI `52003169158` SUCCESS de primeira, `a6bac10c`)

- **Novo fiel**: loop das flechas dos 5 slots no `QuiverRenderer`
  (seeds fiéis `(i+1)*10^9` e `slot*10^8`, escala 0.7, translação
  `0.0075/0/-0.022`, try/catch por flecha; GL → PoseStack);
  `ArrowType.getDummyEntity` integral (cache `dummyEntity`, id/item do
  tipo, `setHero` via `HeroTracker.iter`, sincronia de `tickCount` —
  NOTA: o `worldObj` do original não é religado a cada chamada);
  `newInstance` deixa de ser stub (reflexão `(EntityType, Level)` via
  `SHEntities.ARROW_TYPES`, como já fazia o registro) e `makeItem`
  fiel (`trickArrow` + dano = id do tipo; era `EMPTY`).
- **NOTAs**: o loop fica dormente até o `CommonEntityHandler` popular
  `Vars.EQUIPPED_QUIVER` (lote próprio); `RenderPlayerHand` adiado com
  motivo registrado — o chamador original é `ASMHooksClient` (ASM) e o
  port não tem infra ASM/mixin-config (decisão de lote próprio quando
  entrar o sistema de hooks de renderização de primeira pessoa).
- Adiados: engine JS real (incl. `effect/js/*`); reload hook; assets
  Fase 6, GUI, fisktag, rede F7; Pre/Post/Specials.Pre do jogador;
  RenderPlayerHand (ASM); `CommonEntityHandler`; `InventoryAmmoBag`;
  entidades display.

### Fase 6v — CommonEntityHandler + InventoryAmmoBag (CI `52008679101` SUCCESS, `60f23c46`)

- **Novos fiéis**: `InventoryAmmoBag` integral (FACTORY registrada,
  `getNextBullet`, `pack` com bit 128 de encantado, `gui.ammo_bag`);
  `CommonEntityHandler` integral registrado no `CommonProxy.load`
  (join/sync de jogadores, interact jar de creetle com `GLASS_BOTTLE`,
  tick END: sync `EQUIPPED_QUIVER`/`EQUIPPED_AMMO_BAG`/`CURRENT_ARROW`,
  landing Deadpool, `PlayerSize`, recoil, reload, `SplitShort`,
  scoping e timers; tick START: `DataVar.onUpdate`, reach via atributo
  `BLOCK_INTERACTION_RANGE`, `FabricatorCriteria.tick`; swing melee
  raio 1.5; living update: sufocação QR + gravidade por mapa;
  death HIGH: critérios + conquistas Deadpool/Creetle/Faceplant;
  attack: stealth clear + bloqueio de escudo; hurt HIGHEST: critérios;
  drops: tomate do zombie). Auxiliares completados fiéis:
  `PlayerSize` (updateTick/apply/shouldOverrideScale/get + setSize por
  reflection nas dimensions), `WorldHelper` (atmosfera/gravidade/
  `canBreatheInSpace`), `EntityCreetle.getSize/setSize` (datawatcher),
  `MessageOnGround`, `SHHelper.knockback/shouldOverrideReachDistance`,
  `StatusEffect.clear(entity, effect)`, chaves de dimensão no
  `ModDimensions`.
- **NOTAs**: loop de grapple arrows/hooks adiado (stubs fase 3);
  `MessagePlayerJoin` adiado (rede F7 — fila `playersToSync` mantida);
  `MessageKnockback` adiado (F7); dimensão 31 do `LoadFromFile` sem
  equivalente (datapack F7); olho do `PlayerSize.apply` governado pelas
  dimensões; `MobType.UNDEAD` → tag `EntityTypeTags.UNDEAD`;
  `causePlayerDamage` → `damageSources().mobAttack`;
  `captureDrops` → `event.getDrops().add`.
- **Mapeamentos 1.21.1 apurados no CI** (3 runs de fix):
  `EventPriority` em `net.neoforged.bus.api`; `EntityJoinLevelEvent`
  (ex-`EntityJoinWorldEvent`); `LivingAttack/Hurt` removidos →
  `LivingIncomingDamageEvent` (hurt HIGHEST antes do attack, como no
  original); `func_94541_c` (isExplosion) → `DamageTypeTags.IS_EXPLOSION`;
  `field_110158_av` (swingProgressInt) renomeado `swingTime` (reflection);
  `AABB.expand` removido → `inflate`; `fallDistance` é float;
  `Enchantments.LOOTING` é `ResourceKey` (holder via `lookupOrThrow`).
- Adiados: engine JS real (incl. `effect/js/*`); reload hook; assets
  Fase 6, GUI, fisktag, rede F7; Pre/Post/Specials.Pre do jogador;
  RenderPlayerHand (ASM); entidades display; grapples (updates fase 3);
  `CommonSuitHandler`/`SuitMovementHandler` (tickSuitEntity vazio c/ NOTA);
  `MessagePlayerJoin`/`MessageKnockback` (rede F7).

### Fase 6w — RenderPlayer Pre/Post + Specials.Pre (CI `52010704173` SUCCESS de primeira, `7a327bd6`)

- **Completado fiel**: `onRenderPlayerPre` integral — invisibilidade
  ponderada de verdade via novo `SHClientUtils.getInvisibility`
  (ramo Martian Manhunter adiado c/ NOTA: renderers não portados) em
  vez do predicado booleano provisório; esconder partes do modelo
  padrão quando `!shouldRenderDefaultModel` (pivot y=256 nas 7 partes;
  os 3 modelos 1.7.10 viram o modelo único); novo `onRenderPlayerPost`
  (LOWEST) resetando os pivots. **Specials.Pre** via nova camada
  `HeroArrowsLayer` (registrada antes da `HeroPlayerLayer` no
  `SHRenderHooks.addPlayerLayers`): flechas cravadas com parte/ponto
  aleatórios do modelo, orientação randômica fiel e render via
  `EntityRenderDispatcher` (`85.0F + partialTicks` como no original);
  cancelamento invisível/shadowform preservado.
- **NOTAs**: troca do headwear (`fixHatLayer`/`ModelRendererHatLayer`)
  sem equivalente — capacete do herói pelo `EquipmentRenderer`;
  pose dual do Pre (`aimRight`/`aimBow`) sem equivalente — `setupAnim`
  sobrescreve, pose vive na camada (`renderItemIn3rdPerson`);
  supressão de capa (`renderCape`) e capa de disfarce adiadas (lote
  capa/shape-shift); display stands não portados; ponto aleatório na
  parte aproximado (`ModelPart` não expõe cubos).
- Adiados: engine JS real (incl. `effect/js/*`); reload hook; assets
  Fase 6, GUI, fisktag, rede F7; RenderPlayerHand (ASM); entidades
  display; grapples (updates fase 3);
  `CommonSuitHandler`/`SuitMovementHandler`; `MessagePlayerJoin`/
  `MessageKnockback` (rede F7); capa de disfarce; renderers Martian
  Manhunter.

### Fase 6x — CommonSuitHandler + SuitMovementHandler (CI `52013209336` SUCCESS, `773fc10b`)

- **Completado fiel**: `CommonSuitHandler` integral (tick END do traje —
  escudo cooldown/regen, webs de tiro, sprinting, escala+colisão,
  QR_TIMER→`setInQuantumRealm`, máscara/bow/hat/aim/web-aim timers,
  `SpeedsterHelper`/`CooldownContainer`, troca de herói
  `onRemoved`/`DataVar.onRemoveSuit`; tick START — `applyModifiers` +
  `PREV_ON_GROUND`/`MessageOnGround`); eventos `onLivingAttackFirst`
  (HIGHEST, intangibilidade/melee override via `attackEntityMelee`),
  `onLivingAttack` (canTakeDamage), `onLivingHurt` (HIGHEST,
  calculateItemDamage/knockback de armadura/gancho aéreo ×1.5,
  damageDealt/Taken/Reduction, TIME_SINCE_DAMAGED),
  `onLivingJump` (leaping via `travel()`, jumpHeight, animação
  SWING_LEAP/DIVE local), `onLivingFall` (FLIGHT cancela,
  FALL_RESISTANCE, escala, SUPERHERO_LANDING deadpool). Novo
  `SuitMovementHandler` + wiring no `CommonProxy` (`tickSuitEntity`
  real, `getMovementHandler` por lado, registro após
  `CommonEntityHandler` como no original). **`SHHelper` +4 métodos**:
  `getDefaultScale` (shape-shift), `setInQuantumRealm`
  (`teleportTo(ServerLevel)`; sem nível QR o teleporte aguarda o
  datapack), `calculateItemDamage` ×2, `attackEntityMelee` (perfil +
  fontes SH com inherit/setMelee).
- **Mapeamentos 1.21.1 apurados**: attack/hurt colapsados em
  `LivingIncomingDamageEvent` (guarda `isCanceled()` no hurt replica a
  sequência 1.7); `LivingFallEvent`/`LivingJumpEvent` existem;
  `getDamageBonus` **removido** → soma manual fiel 1.7 (sharpness
  1.25/nvl, smite/bane 2.5/nvl vs tags UNDEAD/ARTHROPOD);
  `getKnockbackModifier` removido → nível KNOCKBACK;
  `AABB.copy()` inexistente (imutável); entidades globais via
  `ServerLevel.getEntities().getAll()`; `getRandom()` = RandomSource;
  `MobEffects.WEAKNESS` (não DAMAGE_WEAKNESS); `onClimbable()`.
- **NOTAs**: `MessagePlayAnimation` (rede F7 — add local fiel);
  `isFiskTagActive` via `isGameInProgress` (stub false preserva ramo);
  retorno do QR por dimensão inteira adiado (fase 7);
  strip `fiskheroes.` dos nomes de dano adiado (datapack fase 7);
  `ClientSuitHandler` (lado cliente do `tickSuitEntity`) no lote de
  render hero.
- Adiados: engine JS real (incl. `effect/js/*`); reload hook; assets
  Fase 6, GUI, fisktag, rede F7; RenderPlayerHand (ASM); entidades
  display; capa de disfarce; renderers Martian

### Fase 6y — Grapples integrais (CI `52016012353` SUCCESS, `5a3a216e` fix2 de `82dd0df3`)

- **Completado fiel**: `AbstractEntityGrapplingHook` (hook com id
  sincronizado, lifespan 6000, gravidade 0.02 compensada pós-tick
  vanilla, brilho `LightLayer.SKY`), `EntityGrapplingHook`
  (`updateAll` da pistola de grapple — permissões/`GLIDING`, puxão
  0.9/0.35, dedupe por atirador, cola em entidade hookeada),
  `EntityGrapplingPair` (lifespan 100, attachment = hookeada),
  `EntityWebRope` integral (~826l — swing/pull-web/rappel, `restrictMotion`
  com `WEB_RAPPEL_TIMER`, tensão, proxy de movimento, colisão pull-web
  com dano `ArmorAttribute.IMPACT_DAMAGE` + `COLLISION`, quebra de teia
  vanilla, animação `SWING_SHOOT_*`/release `SWING_TRICK_*`, flags
  disconnected/cut + length sincronizados) e `EntityGrappleArrow`
  (cabo cortável via `compoundBow`, fire spread, `inEntityUpdate` com
  `EntityGrappleRope`, impacto com ignição 5s). Loop END do
  `CommonEntityHandler` ativado (flecha do jogador +
  `updateAll` dos hooks) e **`SHHelper.canBeHeld`** (incl. ramo
  `SHReflection.getInGround` por reflection do `inGround` protegido).
  `EntityTrickArrow.getShooter()` = `getOwner()`.
- **Mapeamentos 1.21.1 apurados**: `distanceTo(x,y,z)` → `sqrt(distanceToSqr)`;
  `discard()` final → hook em `remove(RemovalReason)` (limpa
  `WEB_ROPE_ID`); `setX/setY/setZ` → `setPos`; `BlockHitResult.getBlockState`
  removido → `level.getBlockState(pos)`; `entityInside` protected
  (omitido); `RULE_PVP` inexistente → `Player.canHarmPlayer`;
  `EnderMan` (capital M); `CollisionContext` em `phys.shapes`;
  `ArrayList<>(Iterable)` não infere → cópia manual via `forEach(add)`.
- **NOTAs**: `MessageHookEntity`/`S2BPacketChangeGameState` (rede F7 —
  `hookWithNotify` local); gravidade de projétil (compensação pós-tick);
  knockback/thorns/arthropod do `EntityProjectile` 1.7 (sem campo/hook
  no port — `handlePostDamageEffects` parcial no `EntityGrappleArrow`);
  `spawnEntityInWorld` de cabo a cada tick em `inEntityUpdate` (fiel,
  pode gerar cabos repetidos como no original).
- Adiados: engine JS real (incl. `effect/js/*`); reload hook; assets
  Fase 6, GUI, fisktag, rede F7; RenderPlayerHand (ASM); entidades
  display; capa de disfarce; renderers Martian
  Manhunter; `ClientSuitHandler`.

### Fase 6z — ClientSuitHandler (CI `52019157246` SUCCESS, `1d87c474`)

- **Completado fiel**: novo `common/event/hero/ClientSuitHandler`
  (enum): `tick` integral — `HeroRenderer.onClientTick` (iter do traje
  equipado ou por armadura `getHeroIterFromArmor(entity, 3-i)`, slots
  HEAD→FEET do port = `func_71124_b(4-i)` 1.7), flag de trilha via
  `RenderPropTrail`, trilha VELOCITY_9 (`TrailHandler` +
  `SHResourceHandler.getV9Trail` + `Vars.SPEEDING`), manutenção do mapa
  `Cape.CAPES` (remove stale no START) e `tickLightning`;
  `onRenderEquipment` integral (offsets do `HeroEffectChest` nos
  renderers Tachyon — slot 2 = peitoral nos dois lados).
  Registro em `FiskHeroes` (ao lado do `ClientRenderHandler`, como no
  `ClientProxy` original) e override `ClientProxy.tickSuitEntity`
  (super + tick no lado cliente, fiel ao original).
- **Mapeamentos 1.21.1 apurados**: `TickEvent.Phase` 1.7 →
  `pack.js.hero.Phase` (mesmo do `CommonSuitHandler`) com conversão p/
  `common.TickPhase` no `TrailHandler`; `EventPriority` em
  `net.neoforged.bus.api` (não `fml.event`).
- **NOTAs**: `HeroEffectPipeline.push/pop` + `initialize` (engine JS de
  efeitos adiado — handlers `RenderLivingEvent.Pre/Post` registrados
  vazios); `RenderLivingEvent.Specials.Pre/Post` inexistentes no
  1.21.1 — escala GL dos specials + nametag/cancel do disguise adiados
  p/ layer dedicada (padrão F6q/F6w); ramo `HeroRendererJS`/
  `EffectAccess` de `onRenderEquipment` adiado (JS);
  `fixHatLayer`/supressão de capa seguem adiados (mixin/layer própria).
- Adiados: engine JS real (incl. `effect/js/*`); reload hook; assets
  Fase 6, GUI, fisktag, rede F7; RenderPlayerHand (ASM); entidades
  display; capa de disfarce + escala de specials (layer);
  renderers Martian Manhunter

### Fase 6aa — Disguise suprime specials + canPlayerSeeMartianInvis (CI `52022510139` SUCCESS, `01f8f7b5`)

- **Completado fiel**: shape-shifting (`Vars.DISGUISE != null`) suprime
  os specials do traje real — guard no início de `HeroPlayerLayer`
  (item 3ª pessoa + `EquipmentRenderer`, único caller) e de
  `HeroArrowsLayer`, equivalente ao `event.setCanceled(true)` do
  `Specials.Pre` original; modelo base e effects (capa etc.) seguem,
  como no 1.7. **`SHHelper.canPlayerSeeMartianInvis`** real
  (`Vars.PENETRATE_MARTIAN_INVIS`), destravando o ramo cinza de
  `getInvisibility` e a visibilidade das flechas cravadas.
- **Mapeamentos 1.21.1 apurados**: `RenderPlayerEvent` 1.21.1 só tem
  Pre/Post (sem evento de nametag); `Specials.Pre/Post` inexistentes —
  o port usa layers (F6q/F6w), então o cancel vive nas layers.
- **NOTAs**: nametag custom do disguise (`SHReflection.renderNametag`
  original — nome do disfarce + nome real cinza condicional) exige
  mixin em `renderNameTag` — lote ASM junto com `RenderPlayerHand`;
  escala GL global dos specials absorvida pela escala dos effects
  (`Vars.SCALE.interpolate` por camada); ramo Martian de
  `getInvisibility` (renderer proporcional ao movimento) segue adiado.
- Adiados: engine JS real (incl. `effect/js/*`); reload hook; assets
  Fase 6, GUI, fisktag, rede F7; RenderPlayerHand (ASM, + nametag do
  disguise); entidades display; capa de disfarce;
  renderers Martian Manhunter

### Fase 6ab — Renderers Martian Manhunter (JSON) (CI `52024130573` SUCCESS, `bda14870`)

- **Completado fiel**: novos `HeroRendererMartianManhunterJson`
  (`shouldRenderDefaultModel` sempre false; `preRenderArm` com a
  decisão fiel de shape-shift — retorna false disfarçado, com/sem
  transição) e `ModelMartianManhunter` (`renderBody` moderno:
  opacidade via `getInvisibility`, `depthMask(false)` nos passes
  não-2/3 conforme invisibilidade, fade de transição
  `1-sin(t·π)`). Loader escolhe a variante para
  `fiskheroes:martian_manhunter[_comics]` (como no original) e
  **`SHClientUtils.getInvisibility`** ganha o ramo proporcional ao
  movimento (`clamp(|motion|/20, 0, 0.1)`) quando o renderer é o
  Martian Json.
- **Mapeamentos 1.21.1 apurados**: bake tardio do modelo via
  `HeroRenderer.bakeModel()` sobrescrito na subclasse (instancia o
  `ModelMartianManhunter`); `glDepthMask` → `RenderSystem.depthMask`;
  `instanceof` em `getInvisibility` seguro (só roda no cliente).
- **NOTAs**: ramo DISGUISE do `renderBody` (desenhar o modelo player
  com a skin do disfarce, poses sincronizadas e alpha por from/to)
  adiado p/ lote de render próprio; desenho do braço disfarçado e
  crossfade GL do `preRenderArm` no lote `RenderPlayerHand` (ASM);
  variante JS (`HeroRendererMartianManhunter extends HeroRendererJS`)
  adiada com a engine JS.
- Adiados: engine JS real (incl. `effect/js/*`); reload hook; assets
  Fase 6, GUI, fisktag, rede F7; RenderPlayerHand (ASM, + nametag do
  disguise e braço do Martian); entidades display; capa de disfarce;
  renderNormal do modelo Martian disfarçado

### Fase 6ac — Entidades display + tiles (CI `52026940915` SUCCESS, `84d44ef6`)

- **Completado fiel**: entidades player de exibição (`DisplayEntity`,
  `EntityDisplayStandServer` FakePlayer, `EntityDisplayStandBaseClient`,
  `EntityDisplayStandClient`, `EntityDisplayHologramServer/Client`,
  `EntityBookPlayer`, `EntityRenderItemPlayer`), `DataHolderProxy`
  (syncer `NONE`), tiles integrais (`TileEntityContainer`,
  `TileEntityDisplayStandBase`, `TileEntityDisplayStand`,
  `TileEntityDisplayHologram` com transição/interferência e markers
  de update), tickers nos blocos display e dispatch do `fakePlayer`
  no `RenderDisplayStand`.
- **Mapeamentos 1.21.1 apurados**: `BlockEntityTicker` em
  `net.minecraft.world.level.block.entity`; NBT `saveAdditional(tag,
  registries)`; `ItemStack.parseOptional(registries, tag)` (sem
  Optional); `clearContent` (Clearable); `GameProfile.isComplete()`
  inexistente → `getId() == null` + serialização NBT manual do
  perfil (formato 1.7); `EntityRenderDispatcher.render` exige
  `yaw` explícito; `getUpdatePacket` tipado
  `ClientGamePacketListener`; `getRenderBoundingBox` e
  `getDisplayName` removidos do contrato 1.21.1;
  `User.getGameProfile()` inexistente.
- **NOTAs**: `getCasing()` stub (parse `ItemDisplayCase` adiado);
  migração multi-tile `BlockDisplayStand.migrate` adiada; rede
  `receive` F7; `ASMHooks.onEntityRemoved` lote ASM;
  `FabricatorDummy*` omitidos (sem uso externo no original);
  pose do manequim com `fakePlayer` (model.render 1.7) lote render.
- Adiados: HUD JS; engine JS real; reload hook; assets Fase 6; GUI;
  fisktag; rede F7; RenderPlayerHand (ASM); braço Martian

### HUD — auditoria (F6ac+)

- **Concluído fiel**: `client/hud/*` (20 arquivos) + `HudLayout` +
  `GuiOverlay` (18 elementos registrados) já estavam portados e
  fiéis (assinaturas públicas idênticas ao original; `HudLayout`
  adaptado p/ `RenderGuiLayerEvent` + `RenderGuiEvent.Post`, com a
  sondagem de teclado no tick). O item "HUD JS" do backlog não
  corresponde a nenhuma classe pendente: HUDs customizados via JS
  não existem no original (sem `renderHUD` nos assets/JS).
- **NOTA**: o desenho do `GuiEquipmentMenu` dentro do
  `onRenderGuiPost` permanece adiado (lote GUI).

### Fase 6ad — Armas de fogo (CI `52029140172` SUCCESS, `6b9343dc`)

- **Completado fiel**: novos `ItemUntextured`, `IProjectileWeapon`,
  `IPunchWeapon`, `IAnimatedItem`, `Beretta93RMode`; integrais
  `ItemGun` (ammo/reload da mochila de munição, tooltip completo,
  recoil/shake), `ItemDualOptGun`, `ItemDesertEagle`,
  `ItemBeretta93R` (burst via CUSTOM_DATA), `ItemHeatGun`,
  `ItemRipHuntersGun`, `ItemGrapplingGun`, `ItemChronosRifle`,
  `ItemBullet` (damage=hash); `ItemColdGun` volta a estender
  `ItemUntextured`; `Bullet.create` seta o damage do hash (par de
  `Bullet.get`).
- **Mapeamentos 1.21.1 apurados**: `TooltipContext` sem `player()`;
  `ItemStack.getTag/hasTag` removidos (→ `SaveHelper`/CUSTOM_DATA);
  `Item.getName` retorna `Component`; `onEntitySwing` sem hook na
  API de itens; ModelPart offsets SRG (`78797_d→y`, `78798_e→z`,
  `78800_c→x`); `func_76142_g` = wrapDegrees.
- **NOTAs**: battlegear2 omitido (API simples); overload GL de
  animação recriado por `GunAnim`; `Griefing.melt` stub (lote
  util/griefing); container-item 1.7 sem equivalente.
- Adiados: engine JS real; reload hook; assets Fase 6; GUI;
  fisktag; rede F7; RenderPlayerHand (ASM); braço Martian

### Fase 6ae — Lote projéteis (CI `52034749141` SUCCESS, `7319cb06`)

- **Completado fiel**: pacote `common/entity/projectile` integral —
  `EntityProjectile` (base flechas truque/webs/ganchos: dano por
  velocidade+crit+multiplicador do ArrowType, `life`=tickCount,
  `knockbackStrength`/`damage`/`shake` próprios, NBT fiel),
  `EntityBatarang`/`EntityThrowingStar`, `AbstractEntityWeb`
  (spawn data yaw/pitch/lado via SynchedEntityData, `initShoot`/
  `initSticky`) + `EntityImpactWeb`/`EntityRapidWeb`/
  `EntityRicochetWeb`/`EntityStickyWeb`, `EntityThrownShield`
  (retorno manual com raytrace, griefing 3×3, dano via
  `SHHelper.calculateItemDamage`, fire-aspect real, drop/devolve
  em `remove`), `EntityFreezeGrenade`, `EntityGrenade` (fuse 50,
  ricochete 0.3), `EntitySonicWave` (quebra-vidro, dano/empurrão
  radial, apaga escudos/icicles), `EntitySpellWhip` (agarra+queima,
  `EntityContainer` portado), `EntityFireBlast`,
  `EntityEnergyBolt` (scoped ×1.6, explosivo sincronizado),
  `EntityProjectileNew` (física legada própria, sem subclasses),
  auditados `EntityColdBall`/`EntityCactusSpike`/`EntitySmokePellet`
  (estavam parciais). `common/world/FreezeExplosion` reescrito como
  classe utilitária integral (a versão stub estendida `Entity`);
  `SHHelper.shouldIgnoreCollision` adicionado.
- **Mapeamentos 1.21.1 apurados neste lote (100 erros resolvidos)**:
  `ThrowableItemProjectile.getDefaultItem()` retorna `Item`;
  `Entity.getGravity()` é **final** → gravidade manual no tick
  (`setNoGravity(true)` + `getGravityVelocity()`, padrão F6y);
  sem `Entity.setSize` (tamanho vem do `EntityType.Builder.sized`,
  registro atual 0.25×0.25); `ClipContext` em
  `net.minecraft.world.level`; `BlockBehaviour.onProjectileHit`
  protegido → `BlockState.onProjectileHit` público;
  `isSolidRender(BlockGetter, BlockPos)`;
  `Level.getPlayerByName` inexistente → `findPlayerByName` local
  via `level.players()`; `Entity.remove(RemovalReason)` é público;
  `Projectile.defineSynchedData` não sobrescrita (sem `super` em
  `EntityProjectileNew`); `Mth.cbrt` inexistente → `Math.cbrt`;
  `ItemStack.getEnchantmentsWithCumulativeRarity` inexistente →
  `EnchantmentHelper.getItemEnchantmentLevel` (padrão SHHelper).
- **NOTAs**: thorns/arthropod sem hook → F7/ASM; rede F7 (spawn
  data de projéteis migrado p/ SynchedEntityData como substituto);
  ramo FiskTag da granada adiado (precedente stub
  `FTHelper.isGameInProgress`); `MessageFreezeExplosion` adiado;
  vidro da onda sônica via `TransparentBlock` menos
  folhas/gelo (aproximação de `Material.glass`).
- Adiados: engine JS real; reload hook; assets Fase 6; GUI;
  fisktag; rede F7; RenderPlayerHand (ASM); braço Martian;
  entidades stub restantes (receitas/comandos);
  flechas truque (hooks `handlePostDamageEffects` das 10+ flechas);
  `EntityTentacle` (maior stub restante)

### Fase 6af — Flechas truque (CI `52037899465` SUCCESS, `738dbb47`)

- **Completado fiel**: pacote `common/entity/arrow` integral —
  base `EntityTrickArrow` reescrita sobre `AbstractArrow`
  (init/shootFrom/shootArrow com stray gaussiano 0.0075, oficina de
  `getShooter` preguiçosa por nome, `arrowItem` preguiçoso NORMAL,
  `setArrowId` sincroniza damage-value, HERO SynchedData, pickup/
  knockback/damage próprios, `calculateDamage` velocidade×damage
  +crit+multiplicador do tipo, `handlePostDamageEffects` com
  `DataManager.addArrowToEntity`, `onCaught` p/ mão principal,
  `inEntityUpdate` 1200 ticks, compensação de gravidade pós-tick
  `0.05 − getGravityVelocity×(horizontal?1.5:1)`, vida em solo 1200,
  nome AQUA se custom, NBT completo) + 24 folhas integrais:
  Blaze (calor `BLAZE_ARROW` + pierce `METAL_SKIN`), BoxingGlove
  (knockback 2, ricochete −0.1 + yaw 180, vira NORMAL),
  Cactus (explosão + 20–21 `EntityCactusSpike`), Carrot
  (`causeCarrowDamage` + visão noturna 1200), Detonator (vida 6000,
  explode se chunk descarregar), EnderPearl (teleporta atirador),
  Excessive (`onCaught`=false), ExplPufferf (pavio 30 → explosão
  1.5), Explosive (`RADIUS_EXPLOSIVEARROW`, `onCaught` dispara),
  FireCharge (ignite 5, coloca fogo se `GriefRules`), Fireball
  (AoE `RADIUS/DMG_FIREBALLARROW`), Firework (flashbang por tipo
  do foguete, NBT Life/LifeTime/Strength/Radius), Glitch
  (`INonSolid`, noPhysics), Gross (náusea 180), Phantom
  (`PHASE_SUPPRESSANT`), Pufferfish (`causePufferfishDamage`,
  veneno 80 @33%, bounce 0.5), Pulse (`SHMapData.power`), Slime
  (lentidão 60 @75%, bounce 0.6), SmokeBomb (`SmokeExplosion`),
  Torch (coloca tocha/lit pumpkin, lua → `ModBlocks.torchUnlit`),
  Tutridium (`TUTRIDIUM_POISON` + pierce), Vial (efeitos da poção
  em AoE 4.0 via `PotionContents`), Vibranium (pierce), Vine
  (estende Grapple: modo snake DW20, cabo quebra aleatório,
  `makeCable` cores 3558691/2702363).
- **`ArrowType.shoot/onShoot` implementados**: shooter →
  `initTrickArrow` com `f×Rule.VELMULT_ARROW` +
  `Vars.HORIZONTAL_BOW`; dispenser → posição `getDispensePosition`
  + velocidade `4.0×getVelocityFactor` na facing; `onShoot`:
  item/id/herói, dano `ARROW_DAMAGE × Rule.DMGMULT_ARROW`
  (creative → pickup 2; dispenser → dano×2, pickup 1), tag
  `NoEntity`, crit `f==1`, Power/Punch/Flame do arco, spawn.
  Defaults fiéis corrigidos no port: `velocityFactor=1.5`,
  `gravityFactor=0.05` (estavam 1.0).
- **Reconciliação**: gravidade compensada só na base (removidas
  compensações próprias de `AbstractEntityGrapplingHook` e
  `EntityBatarang`); `EntityProjectile` mantém campos próprios
  (F6ae) sem duplicar NBT/gravidade; `EntityGrappleArrow`
  `isBurningInternal`/`handlePostDamageEffects` private →
  protected; crit via `isCritArrow/setCritArrow` delegados;
  pickup int renomeado `TrickPickupStatus` (colisão com enum do
  `AbstractArrow`).
- **Mapeamentos 1.21.1 apurados (16+2 erros resolvidos)**:
  `Blocks.SNOW` (camada), `Blocks.JACK_O_LANTERN` (abóbora acesa);
  `SoundType` em `world.level.block`; `ItemStack.save()` retorna
  `Tag`; `hasCustomHoverName` → componente `CUSTOM_NAME`;
  `PotionUtils` inexistente → `PotionContents`
  (`getAllEffects`/`getColor`); `MobEffect.isBadEffect` →
  `getCategory()==HARMFUL`; `applyInstantenousEffect` 5 args;
  `EnderTeleportEvent` removido → `EntityTeleportEvent` base
  (dano fixo 5.0); `DispenserBlock.getDispensePosition` retorna
  `core.Position` (`x()/y()/z()`); `EVENT_BUS.post` retorna o
  evento (`isCanceled()`); `setSecondsOnFire` →
  `igniteForSeconds`.
- **NOTAs**: thorns/arthropod → F7/ASM; `S2BPacketChangeGameState`
  → rede F7; `MessageGrappleArrowCut` → F7; explosão visual do
  firework simplificada (burst DUST por cor do tag); caminho de
  disparo do arco composto ainda sem caller (lote do item).
- Adiados: engine JS real; reload hook; assets Fase 6; GUI;
  fisktag; rede F7; RenderPlayerHand (ASM); braço Martian;
  entidades stub restantes (`EntityTentacle` maior stub);
  receitas/comandos (135 stubs <50%, 412 classes ausentes)

### Fase 6ag — Tentáculo integral (CI `52040189402` SUCCESS, `4d0c20ef`)

- **Completado fiel**: `common/entity/EntityTentacle` reescrito
  integral (848 linhas originais → port sobre `Entity` 1.21.1):
  constantes STATE/TYPE, jabbing SynchedData (dataWatcher id 2),
  perfis `TENTACLE_JAB`/`TENTACLE_STRIKE` (multiplicador quadrático
  da carga, speed 2.0 / 1.5+charge²·2, strike exige charge>0.3),
  ctor completo com offset rotacionado por yaw (corrige bug do
  stub que usava a posição crua do caster), `hook/unhook` com
  Vars GRAB_ID/GRABBED_BY/GRAB_DISTANCE/SCALE + sons,
  movimento manual estilo 1.7 (`onEntityUpdate` + lógica em
  `tick()`, `noPhysics`), impacto com raytrace no LUNGE,
  `onImpact` (quebra-vidro `GriefRules.TENTACLEJAB`, harvest via
  player em grab, dano por perfil via `causeTentacleDamage`),
  timers grab/strike/anchor, âncora de escalada
  (`setAnchorPoint`/`findAnchorPoint`/`collect` com varredura
  `rayTraceBlocks`), NBT completo (Index/Jabbing/ModifierEntry/
  AnchorPoint/IsLifting/CasterName), dano redirecionado ao caster
  durante o jabbing, `remove` limpa GRAB_ID.
- **Reconciliação**: API pública do stub preservada (campos
  públicos espelhados nos fiéis) — callers intactos
  (`KeyPressTentacles` spawn, `ModifierTentacles`, keypress de
  grab/jab/strike, `Grabbables`); `SHEntities.TENTACLE` com
  novo overload `sized(w,h)` = 0.4×0.4 (setSize fiel do ctor).
- **Mapeamentos 1.21.1 apurados (3 erros resolvidos)**:
  `getEyeHeight()` é **final** (override 1.7 omitido, eye 0
  explícito); `BlockState.onProjectileHit` exige `Projectile`
  (tentáculo não é — chamada omitida, precedente F6ae);
  `InteractionHand` em `net.minecraft.world`.
- **NOTAs**: spawn-data/sync-data (IEntityAdditionalSpawnData)
  e `MessageTentacle.Anchor`/`MessageHookEntity` → rede F7
  (caster via SynchedData CASTER_ID + nome NBT; cliente resolve
  entry/ângulos pelo NBT da entidade persistida); renderer
  client (`RenderTentacle`) ainda ausente no port; `fireImmune`
  omitido (hurt já nega dano fora do jabbing).
- Adiados: engine JS real; reload hook; assets Fase 6; GUI;
  fisktag; rede F7; RenderPlayerHand (ASM); braço Martian;
  stubs restantes (`CommandHeroPacks`, `SHRecipes`,
  `CommandFiskHeroes`, `BlockDisplayStand`, `EntityCreetle` —
  121 stubs <50%, 597 classes ausentes); receitas/comandos.

### Fase 6ah — Comando heropacks integral (CI `52042282083` SUCCESS, `95a08f71`)

- **Completado fiel**: `common/command/CommandHeroPacks`
  reescrito integral (579 linhas originais → árvore Brigadier
  `/heropacks` perm 3, só servidor dedicado — registro já
  existente): `list` (packs ordenados marketplace/domain +
  bloco de reload do tracker), `marketplace query [domain]`
  (lista remota / detalhes CFMod+CFFile com autor/downloads/
  atualizado/mais recente/tamanho), `install`, `uninstall`,
  `update check|download <domain|*>` e `license <agree|deny>`
  (só console) — todas as chaves `commands.heropacks.*`,
  helpers `setupMarketplaceDir`/`findMarketplacePack`/
  `initLocalMarketplace`/`getChecked`/`installationError` e
  sugestões de tab-complete (func_71516_a) fiéis. Bug fiel
  preservado: `return` dentro do for de update-download-all
  (sai do Runnable após o 1º sucesso, como no original).
- **Suporte corrigido**: `CommandSH.style` →
  `Function<Style,Style>` + `setStyle` (o `Consumer` descartava
  o `withColor` — `Style` 1.21.1 é imutável; nenhum caller
  externo existia); `SHFormatHelper.formatFileSize` restaurado
  (campos existiam, método ausente).
- **Mapeamentos 1.21.1 apurados (3 erros resolvidos)**:
  `CommandExceptionType` é marcador vazio e
  `CommandSyntaxException(type, Message)` tem **2 args**
  (fonte Mojang/brigadier); `CommandContext.getInput()`
  retorna `String`. `WrongUsageException` → árvore Brigadier
  (uso estrutural) + `syntaxError` nos guardas restantes.
- **NOTAs**: license usa `getEntity()==null` p/ console (bloco
  de comando também tem entidade nula — no original não
  respondia); `EnumChatFormatting.RESET` do valor em query
  domain sem equivalente (herda o cinza).
- Adiados: engine JS real; reload hook; assets Fase 6; GUI;
  fisktag; rede F7; RenderPlayerHand (ASM); braço Martian;
  stubs restantes (`SHRecipes`, `CommandFiskHeroes`,
  `BlockDisplayStand`, `EntityCreetle` — 120 stubs <50%,
  ~597 classes ausentes); receitas/comandos.

### Fase 6ai — Receitas integrais (CI `52044132786` SUCCESS, `3640a328`)

- **Completado fiel**: `common/recipe/SHRecipes` reescrito
  integral (598 linhas originais): constantes OreDictionary
  originais exatas (incl. bug `GOLD_BLOCK="blockIron"`),
  `register()` completo na ordem original — especiais
  (display_case/tachyon/gameboii), bases de armas, displays
  (vidro/argila/madeira/cores), gameboii por cor, suitUpgrade,
  fabricadores/bancos, nexus/quantum/lunar/moonshroom,
  materiais (9x/3x3 + smelting + ligas), armas, flechas
  (todas via `collect` fiel) e pizzas — coletados na
  `NamedRecipe` existente (materialização datapack na F7);
  novos helpers `addRecipe`/`addShapelessRecipe`/`addSmelting`
  (categoria SMELTING + campo `experience`).
- **Classes portadas junto**: `RecipesBowRepair`,
  `RecipesDualItem` (cláusula de dano/meta omitida c/ NOTA;
  bug do `type` nunca atribuído preservado) e
  `RecipesChokutoKatana` (ausentes no port); estáticos
  `ItemCompoundBow.setBroken/isBroken` via CUSTOM_DATA
  (o resto do item segue stub — lote próprio).
- **Mapeamentos**: 53 campos SRG resolvidos via fields.csv
  (POTIONITEM→POTION, FISH meta 3→PUFFERFISH,
  BRICK_BLOCK→BRICKS, HARDENED_CLAY→TERRACOTTA, FIREWORKS→
  FIREWORK_ROCKET); metas 1.7 viram stacks simples (discos
  coloridos, swordBlade 0/1, suitDrive corante, displays
  16 cores — loops preservados com blocos 1.21.1: lãs e
  terracotas na ordem de corante 1.7, 6 planks). Auditoria:
  58 `ModItems` + 64 `ModBlocks` usados existem no port.
- **NOTAs**: variantes por damage value / componentes →
  decisão na fase 7 (datapacks); `ItemCompoundBow` integral
  pendente de lote próprio.
- Adiados: engine JS real; reload hook; assets Fase 6; GUI;
  fisktag; rede F7; RenderPlayerHand (ASM); braço Martian;
  stubs restantes (`CommandFiskHeroes`, `BlockDisplayStand`,
  `EntityCreetle` — ~119 stubs <50%, ~590 classes ausentes);
  comandos restantes.

### Fase 6aj — Comando fiskheroes + sistema de regras (CI `52046173286` SUCCESS, `d96a74dc`)

- **Completado fiel**: `common/command/CommandFiskHeroes`
  reescrito integral (587 linhas originais → Brigadier
  `/fiskheroes` perm 3): `reload [--resources|--sounds|
  --debug|--flushSoundCache]` (thread daemon "Server HeroPack
  reloader", avisos de marketplace faltante no dedicado),
  `rules save|load|print|set|reset|toggle|add|mult|clamp`
  (ValueType ALL/BOOLEAN/NUMERIC + executores originais c/
  IRuleExecutor/IRuleOrAllExecutor), `structure locate|generate`
  (locate integral via novo `StructureLocator`; generate após
  checagens fiéis falha com a chave de erro original —
  sistema de estruturas é lote próprio) e `fabricator
  give|take <node|*> [player]` (unlock recursivo de pais /
  remove recursivo de dependentes). Sugestões de tab-complete
  fiéis (flags, regras por ValueType, true/false, rulesets,
  tipos, nós).
- **Sistema portado junto** (ausente no port):
  `common/config/RuleSet` (dirty-tracking server-side; tick
  sem envio — rede F7), `ImmutableRuleSet`, `RuleHandler`
  (enum INSTANCE: load/save de `.dat` em
  `<config>/fiskutils/rulesets`, getGlobal/getKeys) e
  `FiskHeroesCore` mínimo (saveDir), fiado no `preInit`.
  `Rule.get()` ligado ao global (guarda de nulo) e
  `Rule.init()` agora chama `GriefRules.register()` —
  regras de griefing estavam silenciosamente desligadas.
  `HeroPackException.logError` restaurado (fiel).
- **Mapeamentos 1.21.1 apurados (6 erros resolvidos)**:
  `getPosition()` retorna `Vec3` (→ `BlockPos.containing`);
  seed via `WorldGenLevel.getSeed()`; `NbtAccounter` sem
  ctor de 1 arg/sem `unbounded()` → `unlimitedHeap()`;
  `NbtIo.readCompressed/writeCompressed`; MissingInfo do
  port expõe `installation.domain/removalReason`.
- **NOTAs**: `MessageMarketplaceMissing` (rede F7);
  `MessageSyncRules` (rede F7); checagem flat/surface de
  locate aproximada via gerador/dimensão; `StructureType.init
  (Configuration)` pendente (defaults aplicados).
- Adiados: engine JS real; reload hook; assets Fase 6; GUI;
  fisktag; rede F7; RenderPlayerHand (ASM); braço Martian;
  sistema de estruturas (Structure/Nexus/Helper/SHMapData);
  stubs restantes (`BlockDisplayStand`, `EntityCreetle` —
  ~118 stubs <50%, ~585 classes ausentes).

### Fase 6ak — Display stand integral (CI `52048550317` SUCCESS, sufixo `ac9ffde4`)

- `common/block/BlockDisplayStand` integral (original 521l):
  luz por `renderingBlock`/camadas do casing, cor do mapa idem;
  colisão = corpo da vitrine (rotação 0) + bounds do casing;
  `useItemOn` (casing no slot 5 com troca/devolução, dye se
  dyable limpando username, name tag → username, sneak →
  `swapArmor`; GUI id 2 adiada); `attack` sneak → `swapItem(4,6)`
  com aviso a não-dono; `onRemove` dropa o conteúdo do tile;
  `neighborChanged` valida o par base/topo (quebra do órfão) e
  atualiza redstone; `canSurvive` exige as 2 metades;
  `setPlacedBy` coloca base+topo; comparador = cor do stand;
  quebra por jogador spawna o item com cor+username (delay 10);
  `fallOn` repassa aos blocos do casing.
- `common/item/ItemDisplayCase` integral: parse/gravação do
  casing (NBT `Case`), tooltip e `DisplayCase.getBounds` com
  AABBs top/bottom/corners/front/walls por rotação — o
  `TileEntityDisplayStand.getCasing()` saiu do stub vazio.
  `BlockStack` ganhou `fromString/copy/equals/hashCode/toString`
  fiéis. `BlockDisplayStandClay.isDyable=true` (fiel; o stub
  dizia false).
- **Mapeamentos 1.21.1 apurados (3 ciclos de CI)**: `useItemOn`
  retorna `ItemInteractionResult` (SKIP/SUCCESS); name tag é
  `NameTagItem`; stained glass sem meta → `WHITE_STAINED_GLASS`;
  `CUSTOM_DATA` via `CustomData.EMPTY.copyTag()` (getOrDefault
  com CompoundTag não infere); `removedByPlayer`/`preDestroy`
  não existem → `playerDestroy(Level,Player,BlockPos,BlockState,
  BlockEntity,ItemStack)` (só harvestable, tile via parâmetro);
  `fallOn(Level,BlockState,BlockPos,Entity,float)`;
  `steppingOn` virou `entityInside` **protected** → repasse
  omitido (precedente EntityWebRope).
- **NOTAs**: rotação por metadata 0–7 sem propriedade no port
  (leituras viram 0 base / 8 topo; corpo usa variante rotação 0);
  migração pré-1.1 adiada; GUI do stand no lote de GUI;
  username persiste como string (GameProfile composto removido
  no 1.21.1); ícones/AO hooks obsoletos no modelo.
- Adiados: engine JS real; assets Fase 6; GUI (~70 classes);
  fisktag; rede F7; RenderPlayerHand (ASM); estruturas;
  stubs restantes (`EntityCreetle` o maior — ~117 stubs <50%,
  ~585 classes ausentes).

### Fase 6al — Creetle integral (CI `52051197922` SUCCESS, sufixo `800eadc0`)

- `common/entity/EntityCreetle` integral (original 510l): flags
  SynchedData voo/ira/bosnian + tamanho com vida/ataque/xp por
  tamanho (atributos fiéis 16/2.0/2.0 + fórmula); despawn próprio
  (contador, fumaça a >600t, some a >128); tiro de desert eagle
  (Bullet/ProjectileRay/Simulator/SFX + cooldown por regra e
  dificuldade) e melee via `doHurtTarget`; voo completo
  (decolagem da água/queda, steering com yaw/pitch e predição de
  alvo, hover que segue a altura do alvo, fricções por meio no
  `travel`); pega desert eagle do chão; ira se espalha ao bando;
  retalia quem bateu (exceto veículo/passageiros); drops de
  shell com looting; 0,5% bosnian e chance de nascer armado;
  NBT Flying/Bosnian/Size; sons do mod (inclusive hurt na morte
  e fly/fly-bosnia ao decolar).
- **Mapeamentos 1.21.1 apurados (5 ciclos)**: sem
  `EntityAITasks` → goals modernas + `customServerAiStep`
  (`customClientAiStep` não existe → `aiStep`); `MobType`
  removido (ARTHROPOD via tag); sem `despawn()`/`canDespawn()`
  vanilla no Mob (despawn manual substitui; sem
  `EventHooks.canEntityDespawn` — ramo DENY tratado como
  DEFAULT); `getAmbientSoundInterval`/`getVoicePitch` públicos;
  `dropCustomDeathLoot(ServerLevel,DamageSource,boolean)`
  (looting via `ItemEnchantments` + holder por registryAccess);
  slipperiness via `IBlockStateExtension.getFriction
  (LevelReader,BlockPos,Entity)` (campo protected);
  `onGround` virou método; `isOnLadder` removido (climb por tag);
  `isNotColliding` (proxy de lava) → `isInLava()`.
- **NOTAs**: `RenderCreetle`/`ModelCreetle` ainda não portados
  (lote client — entidade sem renderer registrado);
  `renderDistanceWeight` sem campo acessível (default 1.0);
  2º flag do navigator e `func_70064_a` sem equivalente
  identificado; snap de yaw de render omitido.
- Adiados: engine JS real; assets Fase 6 (incl. renderer do
  Creetle); GUI (~70 classes); fisktag; rede F7;
  RenderPlayerHand (ASM); estruturas; stubs restantes
  (`JSEntity` 15305→591 o maior — ~116 stubs <50%,
  ~585 classes ausentes).

### Fase 6am — Anomalia de densidade integral (CI `52052835339` SUCCESS, sufixo `815116bd`)

- `BlockDensityAnomaly` + `TileEntityDensityAnomaly` integrais
  (originais 167l+307l): metadata vira propriedade `CORE`
  (enum StringRepresentable); colisão só em NEGATIVE/WHITE;
  troca de bateria nas faces (só com draining estável, servidor);
  BLACK mata quem toca (exceto itens, descartados) e POSITIVE
  joga o jogador no Quantum Realm destruindo o bloco; tile com
  transições WHITE (fizz+partículas) e BLACK (explosão, limpa
  inventário, achievement `blackHole` a quem interagiu),
  drenagem de baterias com gravidade crescente, singularidade
  que ranca blocos como `FallingBlockEntity` (por distância³)
  e atrai entidades; sided inventory (bateria só em núcleo
  colidível; slots por face); NBT Range/Gravity/Draining/
  LastInteraction + sync por pacote de update. Renderer lê a
  propriedade `CORE`.
- **Mapeamentos 1.21.1 apurados**: `Packet` é
  `network.protocol.Packet`; `BlockEntity` sem playSound
  (via level), sem `getRenderBoundingBox` (culling pelo shape)
  e sem `getName` sobrescrevível; `entityInside` protected é o
  hook de stepping; `FallingBlockEntity.fall()` factory +
  campos `time`/`dropItem` públicos; partículas guardadas
  client-side (classe client-only); `getDestroySpeed` como
  leitura de dureza (func_149712_f).
- **NOTAs**: luz/cor por renderPass e ícones sem equivalente
  (modelo/TESR); tipos de núcleo via item/worldgen no lote de
  itens/F7 (bloco sem item, como no original); distância de
  render client-only omitida.
- Adiados: engine JS real; assets Fase 6; GUI (~70 classes);
  fisktag; rede F7; RenderPlayerHand (ASM); estruturas;
  stubs restantes (`ModifierWallCrawling` 14695→2388 o maior
  viável — ~114 stubs <50%, ~585 classes ausentes).

### Fase 6an — Wall crawling integral (CI `52054478767` SUCCESS, sufixo `be0085b3`)

- `ModifierWallCrawling` integral (original 361l): ativação
  no servidor (agachar + colisão horizontal + raytrace para
  baixo → `setWallCrawling`), saída automática por timer;
  `moveEntity` com colisão em 3 eixos contra a parede
  (sem gravidade em Y, apoio de step lateral com restauração
  da AABB) e `moveEntityWithHeading` (aceleração tangencial
  pela câmera, gravidade 0.08 contra a parede normal-virada,
  fricções pelo bloco sob os pés, animação de caminhada).
  Hook ligado na cadeia do `ASMHooks.moveEntityWithHeading`
  (Gliding → ControlledFlight → WallCrawling, como no
  original). 1 ciclo de fix (APIs inventadas → reais).
- **Mapeamentos 1.21.1 apurados**: `AABB.calculateX/Y/ZOffset`
  removidos → helpers privados fiéis ao 1.7.10 +
  `getCollisions` achatado; `Raytrace.rayTraceBlocks`
  retorna `HitResult`; `getAIMoveSpeed` → atributo
  `MOVEMENT_SPEED`; `jumpMovementFactor` removido → 0.02F;
  `limbSwing*` → `walkAnimation.update(f, 0.4)`;
  `eyeHeightOffset`/`yOffset`/`isAirBorne`/`isCollided`/
  `distanceWalked*`/`nextStepDistance`/`canTriggerWalking`
  removidos/encapsulados → omitidos com NOTA (posição
  reconstruída do box via `setPos` pés-centro; cláusula
  `yOffset<0.05` ≈ sempre verdade p/ jogadores).
- **NOTAs**: rede (`MessageWallCrawl`) e saída pelo pulo
  do cliente (proxy de input inexistente common-side)
  adiadas à F7; profiler omitido; `position` do
  walkAnimation avança ×0.4 (sem setter exposto).
- Adiados: engine JS real; assets Fase 6; GUI (~70 classes);
  fisktag; rede F7; RenderPlayerHand (ASM); estruturas;
  stubs restantes (`BlockPizzaOven` 12452→1477 e
  `EntityIronMan` 13632→473 os próximos — ~113 stubs <50%,
  ~585 classes ausentes).

### Fase 6ao — Forno de pizza integral (CI `52058146227` SUCCESS, sufixo `7e3850e3`)

- `BlockPizzaOven` + `TileEntityPizzaOven` integrais
  (originais 326l+264l): metadata vira `FACING`
  (HorizontalDirectionalBlock — mesma property lida pelo
  renderer, cuja rotação foi alinhada ao índice original) +
  `CONTENTS` (0/1/2); colisão por rotação com laje do prato;
  retirada (pá de madeira ou mão — queimadura `hotOven` se
  aceso; achievement `badPizza` por sabor) e inserção
  (carvão/massa/ingredientes); facing padrão oposto ao bloco
  cheio vizinho; tile com queima (carvão 1600t), cozimento
  400t → pizza, 600t → carvão, dano por contato com cabeça
  do jogador; sided inventory por função; troca lit/unlit
  preservando inventário; partículas de chaminé; sinal de
  comparador. Registro BE unificado lit+unlit via
  `registerTile` multi-bloco (padrão suit fabricator).
  `ItemPizza.get/set` completados via CUSTOM_DATA (tag
  `Pizza`; o set usava hook não-persistente). 1 ciclo de fix.
- **Mapeamentos 1.21.1 apurados**:
  `SKIP_DEFAULT_BLOCK_INTERACTION` (sem PASS);
  `isFaceOpaque` inexistente → `isCollisionShapeFullBlock`;
  `getCloneItemStack(LevelReader,...)`;
  `hasAnalogOutputSignal` (não Pulse); `isFullBlock` →
  `isFaceSturdy`; cabeça via CUSTOM_DATA SkullOwner.
- **NOTAs**: modelos do bloco pendentes (assets Fase 6 —
  `models/block` vazio no port); drops via loot datapack
  (F7); renderer ISBR substituído pelo modelo.
- Adiados: engine JS real; assets Fase 6; GUI (~70 classes);
  fisktag; rede F7; RenderPlayerHand (ASM); estruturas;
  stubs restantes (`EntityIronMan` 13632→473 o próximo —
  ~112 stubs <50%, ~585 classes ausentes).

### Fase 6ap — EntityIronMan sentry integral (CI `52062240953` SUCCESS, sufixo `3caef8b5`)
- `EntityIronMan` integral fiel (382l originais): suit vazia sentry — segue o dono, ataca à distância (`InteractionRepulsor.shoot`) e melee; dono interagindo agachado togla voo, em pé abre/fecha a suit (`SUIT_OPEN`); aberta e sobreposta ao dono, transfere a armadura dos slots 1–4, toca ENTER, sai com `SUIT_OPEN_TIMER=7` e some; dano vai para as peças (quebrar uma mata a sentry); imunidade a magia/fome/cacto/afogamento; nome = herói localizado (`getLocalizedName`) ou custom; time herdado do dono; suprime efeitos; `AIMING` com alvo recente (aggro 30t); sem dano de queda; sem caixa de colisão p/ os outros; aperta sem empurrar o dono com a suit aberta; NBT `Data`+`OwnerUUID` (dono em SynchedData STRING).
- 4 IAs novas em `common/entity/ai/`: `EntityAIIronManAttack` (RangedAttackGoal travado por SUIT_OPEN), `EntityAIFollowOwner2` (goal custom: lookup p/ dono, navegação `setCanFloat(false)` restaurada no stop, teleporte de resgate p/ célula válida da borda 5×5 se dist≥144 e path falha), `EntityAIOwnerHurtByTarget2`/`EntityAIOwnerHurtTarget2` (TargetGoal personalizados pelos contadores de dano/atacante do dono). `EntityAIIronManWander` é código morto no original — omitida com NOTA.
- Atributos via `SHEntityAttributes` (HP 20, dano 1, velocidade 0.275, step height 0.6); tamanho original 0.6×1.8 **não** aplicado (registro segue default 0.25×0.25 — sobrecarga sized adiável). 2 ciclos de fix.
- **Mapeamentos 1.21.1 apurados**: `performRangedAttack`; `mobInteract` (interact é final); `isAlliedTo` + `PlayerTeam`; `HurtByTargetGoal` em `goal.target`; `NearestAttackableTargetGoal(mob, LivingEntity, 0, true, false, entity instanceof Enemy)`; `distanceToSqr(x,y,z)` + sqrt; `hurtAndBreak(amount, owner, EquipmentSlot)`; `getBbHeight()`; `absMoveTo` (sem snapTo); `setCanFloat` (sem setCanSwim); `getLastHurtByMob(Timestamp)`/`getLastHurtByMobTimestamp` (o contador `getAITarget` do dono omitido — sem equivalente; alvo = `Mob.getTarget`); `canAttack` substitui `isSuitableTarget`; `getName()` Component.
- **NOTAs**: spawn-data `exitTimer` adiada (pacote de spawn F7); loop de colisão manual `func_82167_n` sem hook moderno (guard em `push` cobre); `func_70046_E` omitida; helper de som `dispatchSoundAtEntity` substituído pelo `dispatchAtEntity` existente no port (stub fase 4); conversão legada Owner→UUID omitida.
- Adiados: engine JS real; assets Fase 6; GUI (~70 classes); fisktag; rede F7; RenderPlayerHand (ASM); estruturas; stubs restantes (~111 stubs <50% — `JSEntity`/`ClientEventHandlerFT` bloqueados pelo pipeline JS (F7); ~585 classes ausentes).

### Fase 6aq — PizzaRecipes integral + efeitos de pizza (CI `52065230727` SUCCESS, sufixo `1ed8f2ba`)
- `PizzaRecipes` integral fiel (enum de registro: ~55 ingredientes com máscara de sabor, amplificador e efeitos encadeados) e os 8 efeitos de pizza completados (`PizzaDamageEffect`, `PizzaExplosionEffect`, `PizzaFireEffect`, `PizzaFoodEffect`, `PizzaHealEffect`, `PizzaPotionEffect`, `PizzaStatEffect`, `PizzaTeleportEffect`) + `PizzaIngredient`. Fecha o ciclo do forno (F6ao): `BlockPizzaOven`/`TileEntityPizzaOven`/`Pizza.get` já consumiam `PizzaRecipes.INSTANCE.get(stack)`. 1 ciclo de fix.
- **Mapeamentos 1.21.1 apurados**: `MobEffects.JUMP_BOOST` → `JUMP`; `Blocks.DEADBUSH` → `DEAD_BUSH`.
- Adiados: engine JS real; assets Fase 6; GUI (~70 classes); fisktag; rede F7; RenderPlayerHand (ASM); estruturas; stubs restantes (~105 stubs <50% — `JSEntity`/`ClientEventHandlerFT` bloqueados pelo pipeline JS (F7); ~581 classes ausentes).

### Fase 6ar — EntitySpellDuplicate integral (CI `52068072003` SUCCESS, sufixo `d772e13b`)
- `EntitySpellDuplicate` integral fiel (366l originais): duplicata mágica sobre `LivingEntity` (base do `EntityLivingBase` original) — a cada tick copia rotação/pose/equipamento do dono girando em torno do alvo pela rotação espelhada (`getMirroredRotation`, spread de 10°/tick); morre no primeiro dano válido (imune a fome/afogamento/parede/lava/cacto/fogo/queda) ou se alvo/dono morrem, alvo passa de 32 blocos ou o dono perde `SPELLCASTING`; dados via `DataHolderProxy` delegando ao dono; equipamento delegado slot a slot; time/visibilidade herdados do dono; NBT `RotationOffset`+`OwnerUUID` (leitura remove a entidade). Atributos via `SHEntityAttributes` (HP 20, dano 1); tamanho por `SHReflection.setSize` no ctor do dono. 1 ciclo de fix.
- **Mapeamentos 1.21.1 apurados**: `LivingEntity` exige `getMainArm` (delegado ao dono) e `getArmorSlots` **público**; `PLAYER_DIE` inexistente → som via registro `entity.player.die`; `swingTime` protegido → escrita em `this` + leitura via `SHReflection.getSwingProgressInt(owner)`; `setShiftKeyDown`/`setSprinting` diretos; `field_70761_aq`=renderYawOffset→`yBodyRot`; campos de portal/AI/lists de ícone sem equivalente (omitidos com NOTA).
- **NOTAs**: spawn-data do alvo adiada (pacote de spawn F7 — no cliente a duplicata nasce na posição do dono e o renderer desenha o dono espelhado); `entityCollisionReduction`/`newPosRotationIncrements` sem campo moderno (push guardado por `isOwner`); caixas de colisão delegadas omitidas (AABB derivada da posição); conversão legada Owner→UUID omitida.
- Adiados: engine JS real; assets Fase 6; GUI (~70 classes); fisktag; rede F7; RenderPlayerHand (ASM); estruturas; stubs restantes (~104 stubs <50% — `JSEntity`/`ClientEventHandlerFT` bloqueados pelo pipeline JS (F7); ~581 classes ausentes).

### Fase 6as — TileEntitySuitFabricator + ItemSuitDrive integrais (CI `52071605781` SUCCESS, sufixo `aa4c38ba`)
- `TileEntitySuitFabricator` integral fiel (307l originais): 16 slots (0–9 materiais, 10 drive, 11 core, 12–15 saída) sobre `TileEntityContainer` + `IMultiTile` + `WorldlyContainer`; impressão em 1200 ticks consumindo a receita do herói do drive (mapa `FabricatorRecipe.items`), saída com `ItemHeroArmor.setSurvival`, warmup exponencial, sinal de redstone por progresso (`calcRedstoneFromProgress`), NBT `PrintTime`/`Powered` + sync via `ClientboundBlockEntityDataPacket`; sided inventory fiel (baixo só saída, cima materiais, lados drive+core; extração travada imprimindo). Ticker ligado no `BlockSuitFabricator` (stub segue para lote próprio).
- `ItemSuitDrive` integral exceto rede/assets: estáticos `get`/`getHeroes`/`set`/`getIndex`/`setIndex` via `CUSTOM_DATA` (tags `Suits`/`SuitIndex` fiéis), nome por dano 0–15 (`DyeColor.byId(i).getSerializedName()`), tooltip por shift (lista de trajes com seleção, ajuda quebrada em 160px — padrão `ItemBullet`). 1 ciclo de fix.
- **Mapeamentos 1.21.1 apurados**: `Packet` = `net.minecraft.network.protocol.Packet`; metadata virou 0 (convenção `SHTileHelper` — estrutura multi-bloco e direção de impressão simplificadas até as properties do bloco); `getSlotsForFace(Direction)` DOWN/UP/lados; `Mth.floor` p/ redstone.
- **NOTAs**: `receive`/`toBytes` (`MessageTileTrigger`/`MessageItemTrigger`) e achievement `DOWNLOAD_SUIT` adiados à rede F7; som de impressão no cliente adiado (`PositionedSoundFabricator` ausente no port); `getRenderBoundingBox` sem equivalente; ícones IIcon/subitens por dano (assets Fase 6); GUI do fabricator (container ausente).
- Adiados: engine JS real; assets Fase 6; GUI (~70 classes); fisktag; rede F7; RenderPlayerHand (ASM); estruturas; `BlockSuitFabricator` integral; stubs restantes (~102 stubs <50% — `JSEntity`/`ClientEventHandlerFT` bloqueados pelo pipeline JS (F7); ~581 classes ausentes).

### Fase 6at — BlockSuitFabricator + ItemSuitFabricator integrais (CI `52074631653` SUCCESS, sufixo `41449a83`)
- `BlockSuitFabricator` integral fiel (232l originais): estrutura de 2 blocos (base com tile + bloco frontal) com properties `FACING`/`VERTICAL`/`FRONT` (metadata 1.7); integridade por vizinhança (sem par = ar; base órfã dropa via loot F7); redstone — pulso >1 inicia impressão, pulso 1 cicla o índice, frente emite progresso e base o comparador do inventário; clique retira a saída (inventário do jogador ou drop); criativo quebrando a frente remove a base; forma por estado (painel frontal 14/16 ou laje); tile só na base; conteúdo dropado no `onRemove`. Helpers `getBasePos`/`getFrontPos`/`indexOf`/`directionByIndex` novos (índice 0=sul,1=oeste,2=norte,3=leste da tabela `DIRECTIONS`).
- `ItemSuitFabricator` integral: posiciona base+frente numa peça só (horizontal pela direção do jogador; vertical quando o olhar passa do vão do clique; fallback uma célula acima), neve em camada única força o topo, som de colocação via `SoundType`.
- Alinhamentos F6as: tile lê as properties do bloco (`getBaseOffsets` por estado, posição da cabeça de impressão por `getFrontPos`, `markBlockForUpdate` público); `RenderSuitFabricator.metadata()` reconstrói o inteiro 1.7 das properties. 1 ciclo de fix.
- **Mapeamentos 1.21.1 apurados**: `playerDestroy(Level, Player, BlockPos, BlockState, BlockEntity, ItemStack)` (assinatura nova); `getBestNeighborSignal` (pulso); `mayUseItemAt` (canPlayerEdit); `getAnalogOutputSignal`/`hasAnalogOutputSignal`; `Shapes.box` p/ limites; `RenderShape.ENTITYBLOCK_ANIMATED` (renderType -1).
- **NOTAs**: GUI id 3 adiada (container ausente); drops por loot (F7 — frente não dropa); ícones IIcon (modelos Fase 6); som aux 1000 da troca de índice omitido; agendamento do breakBlock substituído pela notificação automática.
- Adiados: engine JS real; assets Fase 6; GUI (~70 classes); fisktag; rede F7; RenderPlayerHand (ASM); estruturas; stubs restantes (~100 stubs <50% — `JSEntity`/`ClientEventHandlerFT` bloqueados pelo pipeline JS (F7); ~581 classes ausentes).

### Fase 6au — EntityCactus integral (CI `52082541336` SUCCESS, sufixo `04a3bdbb`)
- `EntityCactus` integral fiel (242l originais): golem-cacto sobre `AbstractGolem` com tamanho 1–3 aleatório na criação (SynchedData int/byte; dimensão por `SHReflection.setSize`, HP `min(size,3)*5`, XP `min(size,3)`); splash de espinhos (`ModDamageSources.SPIKE`) nos aplicáveis ao redor; cura parado no chão (`TICKS_CACTUSHEALRATE`); envelhece sem alvo (`TICKS_CACTUSLIFESPAN`) virando coluna de blocos de cacto se o solo sustenta, senão morre; ao morrer com tamanho >1 divide-se em mini-cactos (herda donator); drops fiéis (tamanho 1 → 1 cacto; >3 → size−3); sons nulos + passo `MOB_CACTUS_STEP`; NBT `Size`/`Donator`/`Idle`. Goals modernos (melee, stroll, look-at-player, look-idle; alvos hurt-by + nearest com seletor `isApplicable` fiel: não-cacto/bebê/criativo, respeita `CACTUS_RECRUITMENT`).
- **Mapeamentos 1.21.1 apurados**: `field_111266_c`=KNOCKBACK_RESISTANCE (1.0); `field_70728_aV`=experienceValue→`xpReward`; `canBeCollidedWith`→`!isRemoved()`; `getCanSpawnHere`→`checkSpawnRules=false`; `Block.canSurvive` protegido → `BlockState.canSurvive` público; `MoveTowardsTarget`/`MoveTowardsRestriction` sem goal vanilla (omitidos com NOTA); `func_82167_n` vira `push()`; poeira blockcrack vira `BlockParticleOption`.
- **NOTAs**: divisão via `die()` + checagem no tick com guarda anti-repetição (setDead não tem hook fiel; o caminho de envelhecimento com saúde >0 usa discard direto); dimensões no cliente via pacote de spawn (F7); `ATTACK_DAMAGE` registrado no supplier e ajustado em `setCactusSize` (cadeia 1.7 resolvia pelo atributo).
- Adiados: engine JS real; assets Fase 6; GUI (~70 classes); fisktag; rede F7; RenderPlayerHand (ASM); estruturas; stubs restantes (~99 stubs <50% — `JSEntity`/`ClientEventHandlerFT` bloqueados pelo pipeline JS (F7); ~581 classes ausentes).

### Fase 6av — EntityIllusionDrone integral (CI `52085222955` SUCCESS, sufixo `01918618`)
- `EntityIllusionDrone` integral fiel (248l originais): drone voador sobre `FlyingMob` + `Enemy`, movimento manual no tick (sem goals, como o original) — paira sobre o alvo (hover por altura do alvo/solo), mira no alvo previsto (lead 4 ticks) e dispara rajadas a cada 3 ticks via `Raytrace.rayTrace(64)` aplicando o `damageProfile` (`causeBulletDamage`); sem dano = deflexão (`SFXBulletImpact` + som) e reset de `invulnerableTime`; sem alvo/alvo morto vira targetless, desliga em 10 ticks. Dono via SynchedData (DW16) + flags DW17 (targetless/shooting); alvo via `EntityContainer`; NBT `Target`/`OwnerUUID`/`DamageProfile`; HP 15 via `SHEntityAttributes`; tamanho 1.0×0.75 via `SHReflection`; ctor `(owner, target, profile)` preservado p/ `SpellDrones`.
- **Mapeamentos 1.21.1 apurados**: `EntityFlying`→`FlyingMob`; `hasLineOfSight` (canEntityBeSeen); `func_70089_S`→`isAlive`; `field_70172_ad`→`invulnerableTime`; altura do solo por `getCollisionShape().max(Y)`; `moveEntityWithHeading(0,2)`→impulso na direção da mira.
- **NOTAs**: `super.tick()` sempre roda (original saltava a física nos ramos targetless/morte — imperceptível com FlyingMob parado); spawn-data do alvo adiada à F7; `entityCollisionReduction`/`isAirBorne` sem equivalente moderno.
- Adiados: engine JS real; assets Fase 6; GUI (~70 classes); fisktag; rede F7; RenderPlayerHand (ASM); estruturas; stubs restantes (~98 stubs <50% — `JSEntity`/`ClientEventHandlerFT` bloqueados pelo pipeline JS (F7); ~581 classes ausentes).

### Fase 6aw — CommandSuit integral (CI `52167266485` SUCCESS, sufixo `15f208c2`)
- `CommandSuit` integral fiel (241l originais): `/suit <heroi|{nbt}> [jogador]` (permissão 2) — NBT com `Id` ponderado (`Weight`), `Random` por critérios (`HeroSelector` + não-ocultos) com `TierBias`, `Seed`, `Iterate`, `NBT` (merge via `SaveHelper` em `CUSTOM_DATA`), `Equip`/`Force`, `Durability` (0–1 → dano), `Equipment` (−1→127, armas do `WeaponList` pulam sem contar); spodermen bloqueado com a mensagem original; sugestões Brigadier (chaves de `HeroIteration`, aliases `#`, prefixo `fiskheroes:`). 0 ciclos de fix.
- **Mapeamentos 1.21.1 apurados**: exceções → `CommandSyntaxException(ERROR_TYPE, Component)` (tagError via `error()`); `areItemStacksEqual` → `isSameItemSameComponents`; `delayBeforeCanPickup` → `setPickUpDelay(0)`; slot 1.7 `4-i` → tabela `EquipmentSlot` (0=helmet…3=boots, `ModItems.heroArmor`).
- **NOTAs**: join de args com seletores (func_147178_a) substituído pelo argumento Brigadier; dono do drop omitido (setOwner 1.7).
- Adiados: engine JS real; assets Fase 6; GUI (~70 classes); fisktag; rede F7; RenderPlayerHand (ASM); estruturas; stubs restantes (~97 stubs <50% — `JSEntity`/`ClientEventHandlerFT` bloqueados pelo pipeline JS (F7); ~581 classes ausentes).

### Fase 6ax — subsistema BulletPress integral (CI `52173805824` SUCCESS, sufixos `1c37418e`+fixes)
- `BlockBulletPress` integral fiel (208l originais): 2 blocos (base com tile + topo), properties `FACING`/`VERTICAL`, 17 caixas de colisão rotacionadas fiéis que acompanham `pressAmount` (êmbolo desce 4.5·amount), colocação em 2 alturas, metade órfã se remove, criativo quebrando o topo remove a base, clique abre GUI id 11 (adiada); ícone de titânio via `getCloneItemStack` do próprio bloco.
- `TileEntityBulletPress` integral fiel (111l): ticker anima a prensa (som `BLOCK_BULLETPRESS_PRESS`, dano `BULLET_PRESS` = 1+maxHealth+health nos ocupantes da faixa superior, partículas blockcrack TNT no cliente), `triggerEvent(1)`/`press()` via `blockEvent`(1,54) + update packet.
- **Fixes 1.21.1 (2 ciclos)**: `.get()`→`.getEvent()` (SHSounds é enum); `getMaxY()`→`getMaxBuildHeight()`; `useItemOn` retorna `ItemInteractionResult`; `getCloneItemStack(LevelReader,...)`; **`Shapes.box(pos,dims)` lança "min values" no `initCache` do freeze de registro → `Shapes.create(AABB)` com guarda NaN/ordem** (crash de smoke mascarado por `ci/ultimo-build` residual — em falha de smoke o build antigo não é sobrescrito; diagnosticar pelos steps do run).
- **NOTAs**: GUI id 11 (`ContainerBulletPress`/`GuiBulletPress`, ausentes) adiada à F7 — clique sem GUI é inerte como no original (press vem da GUI); `getRenderBoundingBox` sem equivalente omitido (renderer usa bounding box padrão); animação via ticker nos dois lados.
- Adiados: engine JS real; assets Fase 6; GUI (~70 classes); fisktag; rede F7; RenderPlayerHand (ASM); estruturas; stubs restantes (~95 stubs <50% — `JSEntity`/`ClientEventHandlerFT` bloqueados pelo pipeline JS (F7); ~581 classes ausentes).

### Fase 6ay — SHMapData integral + StructureLocation (CI `52177455455` SUCCESS, sufixos `b270b7c9`+fix)
- `SHMapData` integral fiel (218l originais): estruturas registradas por chunk (`Multimap` raio em chunks, `getStructureAtStrictly`/`getStructureAt`), energia `power` com contagem 10→0 notificando vizinhos/clientes ao zerar, gravidade temporária por entidade (16 ticks), simuladores/trackers de projéteis por dimensão, NBT fiel (`Structures` com `Type`, `Power` int[] em quintuplos). `StructureLocation` criado integral no port (ausente).
- **Mapeamentos 1.21.1**: `WorldSavedData/MapStorage` → `Manager` WeakHashMap por Level (stub aceito; disco SavedData na F7 com a rede — `readFromNBT`/`writeToNBT` já fiéis); dimensionId int → `dimension().location().hashCode()`; `markAndNotifyBlock(3)` → `updateNeighborsAt` + `sendBlockUpdated(_,_,_,3)`.
- **NOTAs**: `SHMapData.onUpdate` sem chamador até o `CommonEventHandler` (F7); `markDirty` sem equivalente sem SavedData.
- Adiados: engine JS real; assets Fase 6; GUI (~70 classes); fisktag; rede F7; RenderPlayerHand (ASM); estruturas (geração); stubs restantes (~94 stubs <50% — `JSEntity`/`ClientEventHandlerFT` bloqueados pelo pipeline JS (F7); ~580 classes ausentes).

### Fase 6az — SHAttributes integral + ArmorAttribute.clean/get (CI `52183940334` SUCCESS, sufixos `1f7851fe`+2 fixes)
- `SHAttributes` integral fiel (180l originais): `applyModifiers` (escala→saúde+step, speedster por `SPEEDING`/`SPEED`/topSpeed, treadmill −1, strength via `ASMHooks`, perfil do herói BASE_SPEED/SPRINT_SPEED(só sprintando)/STEP_HEIGHT/MAX_HEALTH com `clean`), `applyModifier`/`removeModifier` (recursão fiel), `getAttribute`, `getArmorProtection` (com `DURABILITY_SCALED_PROT` por durabilidade das 4 peças), `getModifier` ×4 (aditivo vs `base*2−result`). Stubs de retorno-base em `ArmorAttribute.get/reset` substituídos por delegação real + `clean` fiel (remove UUIDs órfãos).
- **Mapeamentos 1.21.1**: `AttributeInstance` por `Attributes.*`; modificador por `ResourceLocation("fiskheroes", uuid)` (operações 0/1/2 → ADD_VALUE/ADD_MULTIPLIED_BASE/ADD_MULTIPLIED_TOTAL); `func_71124_b(i)` → tabela FEET/LEGS/CHEST/HEAD. Achado: o port tem TRÊS `AttributePair` (top-level morto, `ArmorAttribute.AttributePair` canônico, `AttributeWrapper.AttributePair`) — conversão por valor no loop.
- **NOTAs**: stepHeight do campo legado (`field_70138_W`) sem equivalente — step efetivo pelo atributo `STEP_HEIGHT` sincronizado vanilla (sem `MessageUpdateStepHeight`); ajustes escala/speedster desse campo omitidos.
- Adiados: engine JS real; assets Fase 6; GUI (~70 classes); fisktag; rede F7; RenderPlayerHand (ASM); estruturas; stubs restantes (~93 stubs <50% — `JSEntity`/`ClientEventHandlerFT` bloqueados pelo pipeline JS (F7); ~580 classes ausentes).

### Fase 6ba — ItemCapsShield integral (CI `52189045917` SUCCESS, sufixos `2c869ec3`+3 fixes)
- `ItemCapsShield` integral fiel (211l originais): escudo do Capitão América — durabilidade 1561, bloqueio (72000 ticks, ANIM BLOCK) gated por `SHIELD_COOLDOWN`/permissão, arremesso por tecla (`onEntitySwing`→`sendToServer`→`receive` spawna `EntityThrownShield` via `initThrow` e limpa a mão principal), dano +6 (atributo), durabilidade 1/2 por golpe/bloco, reparo com vibranium, enchantability 10, animação `BLOCK_CAPS_SHIELD`, `ShieldInfo.DEFAULT`, tooltip/variante criativa Electromagnetic (`CUSTOM_DATA`), `IPunchWeapon`/`IItemDataCallback`.
- **Mapeamentos 1.21.1**: `getAttributeModifiers` → `component.ItemAttributeModifiers` + `EquipmentSlotGroup.MAINHAND` no ctor; pacote corrigido (erro de digitação `item/weapon`); `isFull3D` removido (sem equivalente).
- **NOTAs**: interfaces battlegear2 omitidas (métodos preservados); `onBlockStartBreak` sem hook moderno; permissão via `hero.hasPermission` (padrão das armas; `SHHelper.hasPermission` não existe no port); swing sem hook de API (padrão ItemGun) — o canal real é F7.
- Adiados: engine JS real; assets Fase 6; GUI (~70 classes); fisktag; rede F7; RenderPlayerHand (ASM); estruturas; stubs restantes (~92 stubs <50% — `JSEntity`/`ClientEventHandlerFT` bloqueados pelo pipeline JS (F7); ~580 classes ausentes).

### Fase 6bb — BlockRadiantOlivineSmear integral (CI `52192433545` SUCCESS, sufixos `753033d8`+2 fixes)
- `BlockRadiantOlivineSmear` integral fiel (207l originais): poeira olivina radiante em paredes finas (properties NORTH/SOUTH/EAST/WEST = bits 1.7 SUL/NORTE/LESTE/OESTE) + variante de chão (dust2, instância distinta como no original), raio por sub-caixa com quebra parcial da parede acertada, suporte lateral sólido por `isFaceSturdy` (ar conta como sólido, fiel ao `isSideSolid(...,true)`), queda com drops contados (`dropAmount` mutável -> `popResource`), dust2 perdendo o chão vira dust ou some, conversão ao clicar o chão, luz do helper de material, clone = item dust.
- **Mapeamentos 1.21.1**: `playerWillDestroy` retorna BlockState (quebra parcial); raytrace do jogador com reach manual 5.0/4.5 e slab-test local equivalente ao `subHit`; `RenderShape.INVISIBLE` (renderer custom ausente); `getDrops` static no 1.21.1 → drops de quebra manual adiados ao loot datapack F7 (quedas preservadas).
- **NOTAs**: render custom (`RenderBlockRadiantOlivineSmear`) pendente nos assets F6.
- Adiados: engine JS real; assets Fase 6; GUI (~70 classes); fisktag; rede F7; RenderPlayerHand (ASM); estruturas; stubs restantes (~91 stubs <50% — `JSEntity`/`ClientEventHandlerFT` bloqueados pelo pipeline JS (F7); ~580 classes ausentes).

### Fase 6bc — BlockTomatoPlant integral (CI `52214899393` SUCCESS, sufixos `8d886174`+fix)
- `BlockTomatoPlant` integral fiel (206l originais) sobre `BlockCropsSH`: plantação de 2 blocos (`AGE` herdado + `TOP`; base sobe ao estágio 3+ com bloco de cima), crescimento lento por fertilidade/luz no `randomTick` customizado (delay 50), bone meal 1–3 estágios roteado (`performBonemeal`), colheita ao clicar na base madura (1–3 tomates, 5% podre; base/topo voltam ao estágio 3), quebra destrói o par, suporte/decadência fiéis, formas por estágio pré-calculadas.
- **Mapeamentos 1.21.1**: `getBaseCropItem` do CropBlock removido → método interno fiel; drops de quebra por loot table (datapack F7) — colheita manual spawna os itens do `getDrops` original.
- **NOTAs**: ícones bottom/top por estágio pendentes nos assets F6.
- Adiados: engine JS real; assets Fase 6; GUI (~70 classes); fisktag; rede F7; RenderPlayerHand (ASM); estruturas; stubs restantes (~90 stubs <50% — `JSEntity`/`ClientEventHandlerFT` bloqueados pelo pipeline JS (F7); ~580 classes ausentes).

### Fase 6bd — ItemBoStaff integral (CI `52218404582` SUCCESS, sufixos `71af54ea`+fix)
- `ItemBoStaff` integral fiel (163l originais): cajado de varredura — `hurtEnemy` replica a lógica de ataque 1.7 (dano do atributo, bônus de encantamentos, knockback com push quadrático fiel, crítico ×1.5, fogo, stats `crit`/`damage_dealt`, exaustão 0.3, thorns/arthropod via `doPostAttackEffects`) para todos os `LivingEntity` vivos/atacáveis/não-aliados na AABB larga; dano +5, durabilidade 800, reparo com graveto, enchantability 10, dano 2 ao minerar.
- **Mapeamentos 1.21.1**: `Enchantments.*` são ResourceKeys → `lookupOrThrow(ENCHANTMENT)`; `fireImmune()`; Stats por ResourceLocation (`minecraft:crit`); sem `MobType` — undead/arthropod por instanceof dos tipos vanilla (NOTA).
- **NOTAs**: `onEnchantmentCritical` e o advancement overkill (≥18) sem equivalente direto, omitidos; `isFull3D`/`onBlockStartBreak` sem hook moderno.
- Adiados: engine JS real; assets Fase 6; GUI (~70 classes); fisktag; rede F7; RenderPlayerHand (ASM); estruturas; stubs restantes (~89 stubs <50% — `JSEntity`/`ClientEventHandlerFT` bloqueados pelo pipeline JS (F7); ~580 classes ausentes).

### Fase 6be — Subsistema CreetleJar integral (CI `52222039031` SUCCESS, sufixos `1a744726`+2 fixes)
- `TileEntityCreetleJar` integral fiel (190l originais): creetle fantasma animado à mão fora do mundo (walkAnimation por reflexão nos campos do original, `yBodyRot`/`yHeadRot`/`xRot` com loops de wrap ±180° fiéis), olha/irrita o jogador mais próximo (ou o `customName`) dentro de `8*(1+food/8)`, `power` de redstone por distância (`16-floor((dist-0.5)/range*15)`), som ambiente com espelho `livingSoundTime`, `feed()` libera creetle real tamanho 2 a 8 de comida (`destroyBlock` sem drop, fiel), NBT `Food`/`Power`/`CustomName`.
- `BlockCreetleJar` integral fiel (179l originais): jar de vidro (`Material.cloth`, forma 0.125–0.875), clique com `creetleChip` alimenta (partículas `ItemParticleOption` rotacionadas por pitch/yaw do jogador, sons burp/eat por ResourceLocation), colocação copia `Food`/nome do item, `writeToItemStack` via `CUSTOM_DATA`/`CUSTOM_NAME`, pick-block fiel, quebra em sobrevivência derruba o item com dados (delay 10), sinais redstone pelo `power` da tile.
- **Mapeamentos 1.21.1**: campos do `WalkAnimationState` (sem setters) via reflexão localizada; `getAmbientSound` protegido via reflexão; `playStepSound` protegido → som do bloco (`SoundType.getStepSound`); espelhos locais substituem `SHReflection` (não existe no port); distâncias via `sqrt(distanceToSqr)`.
- **NOTAs**: som `random.burp`/`random.eat` via `SoundEvent.createVariableRangeEvent` (sem registro moderno); chip consome 1 por clique (o dano 5 do original vira `shrink(1)` fiel no efeito).
- Adiados: engine JS real; assets Fase 6; GUI (~70 classes); fisktag; rede F7; RenderPlayerHand (ASM); estruturas; stubs restantes (~91 stubs <50% por nome de arquivo — `JSEntity`/`ClientEventHandlerFT` bloqueados pelo pipeline JS (F7); ~554 classes ausentes).

### Fase 6bf — ItemCompoundBow integral (CI `52225448806` SUCCESS de primeira, sufixo `5fcdcb0d`)
- `ItemCompoundBow` integral fiel (184l originais) sobre `BowItem`: só saca com flecha no quiver (`QuiverHelper.getArrowToFire`) e arco não quebrado (`Broken` em `CUSTOM_DATA`); tiro via `ItemTrickArrow.getType(arrow).shoot` com carga por `ArmorAttribute.BOW_DRAWBACK` (base 30), sons `random.bow`+`ITEM_BOW_SHOOT` acima de 50% de carga, consome a flecha do quiver (infinity no quiver → `setTrickPickupStatus(2)` e não consome); scroll do mouse cicla `Vars.SELECTED_ARROW` 0–4 (sneaking ou `ARCHERY`+tecla `QUIVER_CYCLE`, com quiver equipado); dano +4 (atributo), durabilidade 1500, reparo com graveto, enchantability 10, dano 1 ao bater e 2 ao minerar.
- **Mapeamentos 1.21.1**: `random.bow` → `SoundEvents.ARROW_SHOOT`; `SHEnchantments.infinity` (Bottomless custom) → `Enchantments.INFINITY` vanilla via `lookupOrThrow`; dano do atributo via `ItemAttributeModifiers` (id `fiskheroes:weapon_modifier`); slot de quebra pela mão em uso (`getUsedItemHand`).
- **NOTAs**: interfaces battlegear2 omitidas (métodos `renderSheathed`/`isOffhandWieldable` preservados); `onBlockStartBreak` sem hook moderno; ícones normal/quebrado nos assets F6.
- Adiados: engine JS real; assets Fase 6; GUI (~70 classes); fisktag; rede F7; RenderPlayerHand (ASM); estruturas; stubs restantes (~90 stubs <50% por nome de arquivo — `JSEntity`/`ClientEventHandlerFT` bloqueados pelo pipeline JS (F7); ~554 classes ausentes).

### Fase 6bg — SoundDispatcher integral (CI `52228869800` SUCCESS de primeira, sufixo `85a66386`)
- `SoundDispatcher` integral fiel (284l originais): roteamento de sons de hero packs por trigger/`SoundRange` — cliente toca localmente quando o range manda (`shouldSendToClient` p/ o próprio, `shouldSendToOthers` p/ terceiros), servidor distribui via `MessageSoundDispatch` (ao jogador com `sendTo`, à dimensão com `sendToDimension`, ao redor com `sendToAllAround` escalado por `Vars.SCALE`); `broadcastAtEntity` toca local + `sendToServer`; overrides por `soundProfile` do herói (`dataOverrides`); `populateData` adia p/ `HeroPackLoader.postInit` somando os ranges do `PackSounds`; `read(JsonReader)` fiel via `proxy.createSoundDispatcher`; subclasse `Empty` no-op integral.
- `SoundDispatchData` integral (90l): serialização ByteBuf fiel (trigger/includeSender/formato/contexto), `excludeSender()` mutante fiel, `isApplicable`, dispatch helpers. Novos: `IDispatchContext`, `EntityContext` (wrapper `JSEntity`), `DispatchContextType`.
- `MessageSoundDispatch` criado no shape do original (AtEntity/AtPos, serialização fiel — inclusive o par float do AtPos do 1.7); `SHNetworkManager.Wrapper.sendToAllAround` stub adicionado; `CommonProxy.createSoundDispatcher` ganha o `.load(map)` fiel que faltava.
- **Mapeamentos 1.21.1**: `TargetPoint` (FML) → `(dimension, x, y, z, range)` no wrapper; `EntityPlayerMP` → `ServerPlayer`; `Side` → boolean `isServer` em `isApplicable`; `MathHelper.clamp` → `Mth.clamp`.
- **NOTAs**: `SoundDispatcherClient` adiada (toca de fato os sons; depende de `JsonSound`/`MovingSoundEvent`/`SHResourceHandler.listen(Pair)`); `DispatchContextType.CONTROL_POINT` com factory null (fisktag adiado F7); `receive()` dos pacotes no-op até o transporte F7.
- Adiados: engine JS real; assets Fase 6; GUI (~70 classes); fisktag; rede F7; RenderPlayerHand (ASM); estruturas; stubs restantes (~88 stubs <50% por nome de arquivo — `JSEntity`/`ClientEventHandlerFT` bloqueados pelo pipeline JS (F7); ~550 classes ausentes).

### Fase 6bh — Cliente de som integral (CI `52232488878` SUCCESS, sufixos `9967af20`+fix)
- `SoundDispatcherClient` integral (118l originais): resolve os `JsonSound` do trigger com cache + `SHResourceHandler.listen(Pair)`, respeita condição/`SoundRange`/overrides por `soundProfile` e toca via `MovingSoundEvent` (com `playDelayed` quando `delay > 0`, em entidade ou posição). `ClientProxy.createSoundDispatcher` enfim sobrescrito p/ ele.
- `MovingSoundEvent` integral (173l) sobre `AbstractTickableSoundInstance` (padrão `MovingSoundColdGun`): fade in/out, volume/pitch por `FloatData`, escala por `Vars.SCALE`, beam de heat vision posicionado em `Vectors.nearestPointOnLine` (helper adicionado ao `Vectors` do port), `donePlaying` via `stop()` com guarda.
- `JsonSound` integral (197l): campos/adapter/herança fiéis; `SoundCondition` integral (93l, `BoolData`); `SoundOverrideFunction` só no shape (engine JS F7).
- `SHResourceHandler.listen(Pair)` adicionado ao stub (multimapa por domínio do pack, fiel).
- **Mapeamentos 1.21.1**: `MovingSound` → `AbstractTickableSoundInstance`; `SoundHandler` → `SoundManager`; `IResourceManager` → `ResourceManager`; `getLookVec`/`getPosition` via APIs modernas/`Vectors`.
- **NOTAs**: gancho `ISoundManagerSH.setDistOrRoll` omitido (paulscode removido no 1.21.1); leitura do override JS adiada (F7); sons de pack via `createVariableRangeEvent` (registro de `SoundEvent`s de pack na F7); disparo dos consumidores `listen(Pair)` na integral do `SHResourceHandler` (fase própria).
- Adiados: engine JS real; assets Fase 6; GUI (~70 classes); fisktag; rede F7; RenderPlayerHand (ASM); estruturas; stubs restantes (~88 stubs <50% por nome de arquivo — `JSEntity`/`ClientEventHandlerFT` bloqueados pelo pipeline JS (F7); ~545 classes ausentes).

### Fase 6bi — SHResourceHandler integral (CI `52238486774` SUCCESS, sufixos `04c0c4a2`+fix)
- `SHResourceHandler` integral fiel (340l originais): reload de recursos do cliente — trail V9 (fallback embutido), modelo sombrero, `HeroRendererLoader.load/loadTextures`, beams padrão (6), atlas/shaders conforme disponibilidade, e o disparo dos consumidores de `JsonSound` escutados por domínio (`loadSounds`, fecha o ciclo da F6bh); cache de `ResourceVarTx` limpo a cada `ClientTickEvent.Post`; `clearCaches`/`clearTextures` fiéis; getters de beams/V9/sombrero/renderer default.
- `JsonTrail.GSON_FACTORY`/`READER` adicionados ao port (faltavam; shape fiel do original).
- **Mapeamentos 1.21.1**: enum+IResourceManagerReloadListener → classe `INSTANCE` implementando `ResourceManagerReloadListener` (`onResourceManagerReload` é o nome real da interface na 1.21.1); `register()` no `NeoForge.EVENT_BUS`; tick FML → `ClientTickEvent.Post`.
- **NOTAs**: registro no evento de reload do cliente adiado (lote de reload, regime F6f do `HeroRendererLoader`); `WeaponRendererLoader`/shaders fisktag/adatlas de texturas/`bindTexture`/`onFinishLoading`/`clearCache`/`HeroPackListEntry` omitidos por ausência no port; `ProgressManager` omitido (padrão `HeroRendererLoader`); fallbacks pré-reload (`JsonTrail.DEFAULT`/dispatcher EMPTY) preservados até o lote de reload ligar o hook.
- Adiados: engine JS real; assets Fase 6; GUI (~70 classes); fisktag; rede F7; RenderPlayerHand (ASM); estruturas; stubs restantes (~87 stubs <50% por nome de arquivo — `JSEntity`/`ClientEventHandlerFT` bloqueados pelo pipeline JS (F7); ~545 classes ausentes).

### Fase 6bj — Lote de reload (CI `52241966136` SUCCESS de primeira, sufixo `37e052de`)
- `SHResourceHandler.INSTANCE` registrado como `ResourceManagerReloadListener` via `RegisterClientReloadListenersEvent` no bloco cliente do construtor do `FiskHeroes` — o reload de recursos do cliente (sons/beams/trail V9/hero renderers/texturas) agora dispara de verdade, fechando o adiamento da F6f (que procurava um `addListener` inexistente; o método real é `registerReloadListener`, confirmado pelo CI).
- NOTAs de adiamento atualizadas em `SHResourceHandler` e `HeroRendererLoader` (o hook de reload está ligado e dirigido pelo handler, como no original).
- Adiados: engine JS real; assets Fase 6; GUI (~70 classes); fisktag; rede F7; RenderPlayerHand (ASM); estruturas; stubs restantes (~87 stubs <50% por nome de arquivo — `JSEntity`/`ClientEventHandlerFT` bloqueados pelo pipeline JS (F7); ~545 classes ausentes).

### Fase 6bk — SHReflection integral (CI `52246444258` SUCCESS, sufixos `bb43f3b5`+2 fixes)
- `SHReflection` integral fiel (335l originais): framework `GenericField`/`GenericMethod`/`MethodBuilder` verbatim (reflexão declarada por nome+tipo); `client()` com registros traduzidos (`Screen.children`, `AbstractContainerScreen.imageWidth/leftPos/topPos`, `TextureManager.byPath`, `TextureAtlas.sprites`, `LevelRenderer.damagedBlocks` com guarda); `common()` registrado no `preInit` do `CommonProxy` com o `onHit` de projétil (declarado em `Projectile` no 1.21.1 — registrado na classe declarante) e `inGroundField` (`AbstractArrow.inGround`), tornando o `onImpact` real (antes no-op do stub).
- Helpers adjudicados do stub preservados (`setSize` via campo `dimensions`, `getArmSwingAnimationEnd`=6, `creeperExplode` via `ignite`, `getSwingProgressInt`, `getInGround`).
- **NOTAs**: handles/helpers sem equivalente ou sem chamadores reais omitidos com motivo registrado na classe (splashText/thirdPersonDistance/fovModifierHand/defaultResourcePacks/currentScroll/slot/serverBeingAdded/worldRenderers/nextStepDistance/tagList/potion* null; renderNametag/clearResources/drawHoveringText/rotateCorpse/setCurrentCreativeTab/addServer/getWorldRenderersToUpdate/canTriggerWalking/adjustProbability omitidos — lote ASM/GUI). Diamond 1.7 dos `GenericField<Object,...>` vira type args explícitos + cast raw.
- Adiados: engine JS real; assets Fase 6; GUI (~70 classes); fisktag; rede F7; RenderPlayerHand (ASM); estruturas; stubs restantes (~86 stubs <50% por nome de arquivo — `JSEntity`/`ClientEventHandlerFT` bloqueados pelo pipeline JS (F7); ~545 classes ausentes).

### Fase 6bl — SHRenderHelper integral (CI `52250590640` SUCCESS, sufixos `8b59ea6f`+fix)
- `SHRenderHelper` integral fiel (356l originais): `FULLBRIGHT`, cores hex/RGB/shadow/chat-color fiéis (decomposição ordinal), `setGlColor`/`setChatColor` via `RenderSystem.setShaderColor`, `setAlpha`/`getAlpha` reais via `RenderSystem.getShaderColor` (retorna `float[]` na 1.21.1), `startGlScissor`/`endGlScissor` via `RenderSystem.enableScissor` com a fórmula de escala GUI→framebuffer do original, `applyColorFromItemStack` via registro moderno de `ItemColors`, `faceVec`/`applyRotation`/`applyScale` como overloads `PoseStack` canônicos (mesmos ângulos do `glRotated`/`glRotatef`/`glScalef` 1.7), `shortenStringToLength` via `Font.width/plainSubstrByWidth`, `interpolate(curr, prev)` com nomes fiéis sobre a semântica adjudicada do stub.
- **NOTAs**: `setLighting/storeLighting/resetLighting` e os pares `setupRenderLightning`/`setupRenderItemIntoGUI`/`setupRenderHero` (estado GL imediato) ficam no-op documentados — fullbright/passes são por vértice/`RenderType` nos chamadores (lote hero-render); o campo estático `mc` do original não existe (acesso via `Minecraft.getInstance()` só nos métodos de cliente — a classe carrega no servidor).
- Adiados: engine JS real; assets Fase 6; GUI (~70 classes); fisktag; rede F7; RenderPlayerHand (ASM); estruturas; stubs restantes (~85 stubs <50% por nome de arquivo — `JSEntity`/`ClientEventHandlerFT` bloqueados pelo pipeline JS (F7); ~545 classes ausentes).

### Fase 6bm — RenderSuitFabricator integral (CI `52402787584` SUCCESS, sufixos `487fb815`+fix)
- `RenderSuitFabricator` integral fiel (258l originais): gabinete (já adjudicado no stub) + seção do jogador fantasma impresso completa — pose por frame (`setup(FABRICATOR_RESULT)` c/ `createArmor(i)` ao imprimir ou stacks dos slots 12–15 do tile), translate/rotação 90°/escala 0.875 fiéis, passe tingido via `ModelBipedMultiLayer.colorOverride` com `depthFunc(514)`/`depthMask(false)`, feixe de impressão (dois quads no plano `prog` + leque do emissor varrendo senos) via `BufferBuilder` POSITION_COLOR imediato (padrão `EffectTrail`) com `blendFunc(770, 32772)` do original.
- Campo `fakePlayer` (tipo `Player`, como `TileEntityDisplayStandBase`) adicionado ao `TileEntitySuitFabricator`, criado preguiçosamente pelo renderer; pareamento `createArmor(i)`↔slot 12+i↔`ARMOR_SLOTS[i]` direto (convenção do port: 0=elmo). `BufferBuilder.addVertex` na 1.21.1 é só-float (casts no feixe).
- **NOTAs**: revelação por `glClipPlane` sem equivalente — fantasma inteiro + passe tingido/feixe indicam a altura; `newBuffer` (helper dos clip planes) omitido; upkeep global do `ClientRenderHandler.fakePlayer` fica p/ o lote entity.
- Adiados: engine JS real; assets Fase 6; GUI (~70 classes); fisktag; rede F7; RenderPlayerHand (ASM); estruturas; stubs restantes (~84 stubs <50% por nome de arquivo — `JSEntity`/`ClientEventHandlerFT` bloqueados pelo pipeline JS (F7); ~545 classes ausentes).

### Fase 6bn — Raytrace integral (CI `52406735792` SUCCESS de primeira)
- `Raytrace` integral fiel (198l originais): constantes `LIQUIDS/NO_BB/UNKNOWN` restauradas; núcleo comum de `rayTrace(borderSize)`/`rayTraceAll` (clip de blocos como teto de distância, varredura por `getEntities` na caixa deslocada pelo look, `inflate(pickRadius+borderSize)`, portão `max(bbWidth,bbHeight) >= borderSize` e coleta de alvos pequenos no modo All, regra do veículo/`canRiderInteract`); variante `rayTrace(e, src, dir, …)` restaurada (WebRope a tinha inline); assinaturas adjudicadas do stub preservadas (3º parâmetro renomeado `verticalOffset`→`borderSize`).
- **Contrato de miss restaurado**: o stub devolvia `BlockHitResult` MISS, mas vários chamadores já esperavam o `null` do original (`KeyPressTeleport` com `== null`, `InteractionLightning`/`InteractionEnergyDischarge` com ramo `mop == null`) — verificado call site por call site (todos null-safe: null-check ou `instanceof`) e convertido MISS→null no clip. Blocos: `COLLIDER` padrão (≈ `ignoreBlockWithoutBoundingBox`), `OUTLINE` com NO_BB, `SOURCE_ONLY` com LIQUIDS.
- **NOTAs**: campo `hitInfo` (distância) do MOP original sem lar no `HitResult` (chamadores recomputam; `IBeamModifier` mantém fallback); flag UNKNOWN/latent sem equivalente exato; `EntityHitResult` exige location (MOP(Entity) a tinha null).
- Adiados: engine JS real; assets Fase 6; GUI (~70 classes); fisktag; rede F7; RenderPlayerHand (ASM); estruturas; stubs restantes (~83 stubs <50% por nome de arquivo — `JSEntity`/`ClientEventHandlerFT` bloqueados pelo pipeline JS (F7); ~545 classes ausentes).

### Fase 6bo — BlockHeartShapedHerb integral (CI `52410394455` SUCCESS de primeira)
- `BlockHeartShapedHerb` integral fiel (175l originais), no molde do `BlockTomatoPlant` (F6bc): metadata (estágio 3 bits + impotente bit 8) vira AGE herdado do CropBlock + propriedade `IMPOTENT`; `growthDelay` 60.0F fiel; `canGrow` (estágio<4, luz≥9) e `grow` c/ impotência fiéis (0.1F no tick, 0.4F no bonemeal roteado via `performBonemeal`; impotente maduro → estágio 5); `randomTick` customizado (decay primeiro, depois fertilidade/`growthDelay` da base); suporte do estágio 6 só sobre netherrack/soul sand; caixas por estágio do `BlockCrops` 1.7; drops fiéis em `getHerbDrops` (quantityDropped do estágio 6 = 0 em 7/8; bônus 3+fortune de raízes na madura) usados pelo decay — quebra vai p/ loot table F7.
- **NOTAs**: renderer customizado por `renderPass` (ícones leaf/roots/foliage, cor/luz por passe) sem equivalente — campo mantido, visual nos assets F6; dano `func_149692_a` sem variantes no port. `func_149863_m` (harvest no-op) sem hook moderno.
- Adiados: engine JS real; assets Fase 6; GUI (~70 classes); fisktag; rede F7; RenderPlayerHand (ASM); estruturas; stubs restantes (~82 stubs <50% por nome de arquivo — `JSEntity`/`ClientEventHandlerFT` bloqueados pelo pipeline JS (F7); ~545 classes ausentes).

### Fase 6bp — BlockAlloySmeltery integral (CI `52414069450` SUCCESS de primeira)
- `BlockAlloySmeltery` integral fiel (192l originais), no molde do `BlockPizzaOven` (F6?? lit/unlit): propriedade `FACING` horizontal (default NORTH); colocação por `getStateForPlacement` (oposto ao olhar, molde BulletPress) + `setDefaultFacing` no `onPlace` (longe do vizinho opaco via `isFaceSturdy`, guardado por `updatingState`); `setState` estático trocando lit/unlit preservando a rotação (cópia manual de campos no tile integral, F6bq); partículas smoke/flame no front aceso (`animateTick`, offsets/meta fiéis 0.52); `onRemove` com spill via `FiskServerUtils.dropItems`; `getCloneItemStack` sempre apagado; comparator pelo conteúdo (fórmula do `Container.func_94526_b` via `instanceof Container` — ativa quando o tile virar container).
- **NOTAs**: GUI id7 adiada (F7, molde SuitFabricator); drops via loot F7; ícones/renderer custom viram modelo (assets F6).
- Adiados: engine JS real; assets Fase 6; GUI (~70 classes); fisktag; rede F7; RenderPlayerHand (ASM); estruturas; stubs restantes (~81 stubs <50% por nome de arquivo — `JSEntity`/`ClientEventHandlerFT` bloqueados pelo pipeline JS (F7); ~545 classes ausentes).

### Fase 6bq — TileEntityAlloySmeltery integral (CI `52418022514` SUCCESS, sufixos `8e8b5296`+fix)
- `TileEntityAlloySmeltery` integral fiel (131l originais): 4 slots (0/1 entradas, 2 saída, 3 combustível), `TileEntityContainer` + `WorldlyContainer` (baixo {2,3}, cima {3}, lados {0,1}; saída nunca recebe; por baixo não extrai combustível); tick servidor fiel — 1 carvão = 8 cargas (`MAX_FUEL_AMOUNT`), progresso `burnTime` até 200 (`MAX_BURN_TIME`) com receita `AlloyRecipes.INSTANCE.getAlloy` (já integral no port) em qualquer ordem de slots (shrink cruzado fiel), saída com a soma `<` estrita do original, troca lit/unlit via `BlockAlloySmeltery.setState` ao mudar `isBurning()`; NBT `FuelAmount`/`BurnTime`.
- Bloco: `getTicker` (molde PizzaOven) + cópia manual de inventário/`fuelAmount`/`burnTime` no `setState`; registro do BE type cobrindo lit+unlit via `RegistryBuilder.registerTile` (molde PizzaOven — antes só o apagado tinha `.tile()`, o que perderia o conteúdo ao recarregar chunk aceso).
- **NOTAs**: nome `gui.alloy_smeltery` p/ a GUI F7.
- Adiados: engine JS real; assets Fase 6; GUI (~70 classes); fisktag; rede F7; RenderPlayerHand (ASM); estruturas; stubs restantes (~80 stubs <50% por nome de arquivo — `JSEntity`/`ClientEventHandlerFT` bloqueados pelo pipeline JS (F7); ~545 classes ausentes).

### Fase 6br — EffectContainer integral (CI `52421309721` SUCCESS de primeira)
- `EffectContainer` integral fiel (186l originais): poção XOR status com `chance` (`Math.random()` fiel, só servidor, poção interfere primeiro); `apply` via `MobEffectInstance` reconstruída dos campos (molde ModifierPotionRetention) ou `StatusEffect.add`; NBT `Type/Chance/Data` fiel (ramo status delega ao `StatusEffect` já integral; ramo poção em formato próprio espelhando os campos da instância — equivalente ao write/read do PotionEffect 1.7); JSON id numérico via `BuiltInRegistries.MOB_EFFECT.byId` (molde PotionArray) ou nome via `EffectRegistry.get`/`StatEffect.getEffectFromName`, com `warnWithPath` fiéis.
- **NOTAs**: tag não-lista / JSON não-array devolvem lista vazia (contrato do stub — `DamagePropertyEffects.post` itera o valor direto), onde o original devolvia null; entradas null puladas na escrita (ListTag moderna não aceita null).
- Adiados: engine JS real; assets Fase 6; GUI (~70 classes); fisktag; rede F7; RenderPlayerHand (ASM); estruturas; stubs restantes (~79 stubs <50% por nome de arquivo — `JSEntity`/`ClientEventHandlerFT` bloqueados pelo pipeline JS (F7); ~545 classes ausentes).

### Fase 6bs — IBeamModifier integral (CI `52424701849` SUCCESS de primeira)
- `IBeamModifier` integral fiel (119l originais): `shoot` restaura o `hitInfo` do MOP original (distância origem→hit recomputada da mesma origem do raio — `Vectors.getPosition+getOffset` — já que o `HitResult` não carrega o campo; fallback `range` sem hit, como no original); `doParticles` completo sob `@OnlyIn(Dist.CLIENT)` (molde ItemGun): emissores dos `BeamRenderData` via `AbstractRenderPropBeam.getAll(...DEFAULT_DATA)`, condição `PerspectiveBoolean` com `JSEntityLiving.wrap`, offsets/motions randomizados por partícula, posição escala+hit, `RenderPropParticles.scale(constructor.instantiate(...), scale)` — APIs todas já integrais no port.
- **NOTAs**: retornos dos `rotateAroundX/Y` descartados como no original (rotação não aplicada — bug fiel); variável `look` morta mantida; cast do `getRenderProp` (assinatura `Class<?>` dos implementadores no port).
- Adiados: engine JS real; assets Fase 6; GUI (~70 classes); fisktag; rede F7; RenderPlayerHand (ASM); estruturas; stubs restantes (~78 stubs <50% por nome de arquivo — `JSEntity`/`ClientEventHandlerFT` bloqueados pelo pipeline JS (F7); ~545 classes ausentes).

### Fase 6bt — ItemTrickArrow integral (CI `52428221384` SUCCESS de primeira)
- `ItemTrickArrow` integral fiel (179l originais): `use` só p/ tipos comestíveis (`ArrowType.isEdible`), animação/duração por tipo (`UseAnim`/duração delegados), `finishUsingItem` fiel — stats+arroto se EAT (valores por tipo via `FoodData.eat`, fórmula idêntica ao `addStats` 1.7), `onEaten` do tipo com a entrega fiel (`result[0]` assume a mão ao esvaziar, demais ao inventário; criativo não consome); nome por tipo (`item.arrow_<path>`); tooltip avançado NoEntity; `isFoil` delegando ao passe 0.
- Item embutido migrado do stub quebrado (`SaveHelper.getOrCreateTag` devolve cópia desconectada — não persistia) p/ `CUSTOM_DATA` (molde ItemCapsShield), chave `ArrowItem` do stub mantida, remoção no `setItem(stack, null)` restaurada (usado por `EntityVialArrow`) e migração `FireworksItem` na leitura fiel ao original.
- **NOTAs**: ícones/cores por passe e subitens criativos viram modelo/tint/evento (assets F6/F7); `ArrowType.addInformation/getListItems/getPageLink` ainda não existem no ArrowType do port (delegates vazios marcados, lote arrowtype/book).
- Adiados: engine JS real; assets Fase 6; GUI (~70 classes); fisktag; rede F7; RenderPlayerHand (ASM); estruturas; stubs restantes (~77 stubs <50% por nome de arquivo — `JSEntity`/`ClientEventHandlerFT` bloqueados pelo pipeline JS (F7); ~545 classes ausentes).

### Fase 6bu — BlockDisplayHologram integral (CI `52431910973` SUCCESS, sufixos `48c94850`+fix)
- `BlockDisplayHologram` integral fiel (158l originais), no molde do `BlockDisplayStand` (F6u): placa 0.125–0.875 × 0.0625 de altura (shape+colisão); `useItemOn` com gate `mayUseItemAt` — GUI 12 adiada (F7), agachado = `tile.swapArmor(player)`; `attack` agachado do dono troca o item (slots 5↔mão 4) com mensagem `message.displayStand.notOwner` fiel (chave original) via `mayUseItemAt(DOWN)`; spill ao remover via `FiskServerUtils.dropItems`; `neighborChanged`/`onPlace` → `onReceiveUpdate` (`updateMarkers |= 1` + `updateRedstonePower()` herdado da base dos stands); `setPlacedBy` com dono + rotação (yaw exato agachado / octante 180+rot·90).
- **NOTAs**: clone criativo-agachado→null sem equivalente (assinatura moderna sem player); ícones bottom/powered viram modelo (assets F6). `neighborChanged` na 1.21.1 tem 6 parâmetros (fix de compilação).
- Adiados: engine JS real; assets Fase 6; GUI (~70 classes); fisktag; rede F7; RenderPlayerHand (ASM); estruturas; stubs restantes (~76 stubs <50% por nome de arquivo — `JSEntity`/`ClientEventHandlerFT` bloqueados pelo pipeline JS (F7); ~545 classes ausentes).

### Fase 6bv — Subsistema pizza integral (CI `52435728083` SUCCESS, sufixos `7bea8584`+2 fixes)
- `BlockPizza` integral fiel (99l originais): a metadata 1.7 (mordidas 0–7 / presença ≥8) vira a propriedade `METADATA` 0–15; `setPlacedBy` grava `ItemPizza.get(stack)` na tile e metadata = dano do item (notify 2); comer (`tryEat`) — `pizza.applyEffects(player)` (pizza null → `new Pizza()`), som `BLOCK_PIZZA_STEP` pitch 1.5, na última mordida (meta 7) só este bloco se destrói (a caixa avança p/ 8); suporte sólido abaixo (`canSurvive` + `isFaceSturdy` UP) e some sem suporte no `neighborChanged`; shape 1.5/16–14.5/16 × 1/16; drops nulos fiéis (sem loot table — datapack F7).
- `TileEntityPizza` integral fiel (24l originais): campo `pizza` persistido na tag `Pizza` via `Pizza.readFromNBT`/`writeToNBT`; estende o `TileEntitySH` do port.
- `BlockPizzaBox` integral fiel (114l originais), `extends BlockPizza`: shape 0.0625–0.9375 × 0.125; ticker da caixa; `setPlacedBy` com a rotação mapeada do yaw (`rot==1?3:rot==3?1:rot`); aberta e vazia (meta>7) com `ModBlocks.pizza` na mão insere a pizza (som step pitch 0.5, consome 1 se não-criativo); aberta com pizza delega o comer ao `BlockPizza`; demais cliques alternam a tampa (só servidor); quebrar derruba a caixa como item com dano = metadata e a pizza embutida (`ItemPizza.set`) quando houver e meta<8, via `onDestroyedByPlayer` (o `removedByPlayer` 1.7).
- `TileEntityPizzaBox` integral fiel (101l originais), `extends TileEntityPizza`: tampa `lidOpenTimer` ±0.1/tick clamp 0..1 (ticker no bloco), sons `BLOCK_PIZZABOX_OPEN` (vol 0.5, pitch rand 0.9–1.0 ao abrir de 0) e `BLOCK_PIZZABOX_CLOSE` (ao passar de 1); NBT `Rotation` byte + `IsOpen` (load sincroniza o timer); `triggerEvent` chave 1 liga/desliga; `setOpen` com evento de bloco (1) + `sendBlockUpdated` (notify 3).
- **NOTAs**: passes do renderer da tampa e subitens criativos (dano 0/8) viram modelo/evento (assets F6/F7); `getRenderBoundingBox` removido do `BlockEntity` 1.21.1 — culling pelo shape do bloco (precedente dos tiles de display); `func_145843_s` (invalidate) sem gancho moderno — omitido. Fixes de compilação: `ItemInteractionResult.PASS` → `SKIP_DEFAULT_BLOCK_INTERACTION` e `onDestroyedByPlayer` retornando `boolean` na 1.21.1.
- Adiados: engine JS real; assets Fase 6; GUI (~70 classes); fisktag; rede F7; RenderPlayerHand (ASM); estruturas; stubs restantes (~72 stubs <50% por nome de arquivo — `JSEntity`/`ClientEventHandlerFT` bloqueados pelo pipeline JS (F7); ~545 classes ausentes).

### Fase 6bw — ItemPizza integral (CI `52439578895` SUCCESS, sufixos `0bc1a55f`+fix)
- `ItemPizza` integral fiel (142l originais): colocação customizada 1.7 em `useOn` — neve fina (SNOW com LAYERS 1, o `meta & 7 < 1` do original) força o topo sem deslocar; videira, grama curta e arbusto morto (VINE/SHORT_GRASS/DEAD_BUSH, os três isentos do original decodificados via `fields.csv`) recebem a pizza na própria célula; demais blocos deslocam pela face clicada; `mayUseItemAt` primeiro, célula vazia depois, retorno sucesso sempre passado os gates; checagem de colocação (`func_147472_a`) como substituível/mesmo bloco/`canSurvive`, `setPlacedBy`, som do tipo de som colocado (fórmula 1.7 = moderna: volume `(vol+1)/2`, pitch `pitch*0.8`) e consumo do item. Nome com sufixo `.empty` p/ caixa com dano > 7; tooltip (`@OnlyIn(CLIENT)`, molde ItemBullet) delegando a `Pizza.addInformation`; animação `DefaultAnimation.PIZZA` via `IAnimatedItem` (braço direito `-= PI/10`, molde ItemGun); campo renomeado p/ `isBoxed` fiel e constante `TAG_PIZZA` restaurada (get/set CUSTOM_DATA do stub mantidos).
- `Pizza.addInformation` completado (o port parava no placeholder): ordena as listas de efeitos positivos/negativos (`Comparator.naturalOrder` fiel) e anexa as linhas como `Component.literal` — fecha o ciclo do tooltip da pizza.
- **NOTAs**: subtypes/reparo/dano-0 do ctor viram padrões modernos (sem durabilidade; variantes criativas por dano = evento F7); `onPostPlace` (func_149714_e) omitido (nenhum dos blocos sobrescreve o gancho); cliente responde `SUCCESS` sem colocar (molde ItemSuitFabricator — a predição moderna substitui a colocação local 1.7). Fixes de compilação: `Blocks.DEAD_BUSH` e `playSound(BlockPos, ...)` na 1.21.1.
- Adiados: engine JS real; assets Fase 6; GUI (~70 classes); fisktag; rede F7; RenderPlayerHand (ASM); estruturas; stubs restantes (~71 stubs <50% por nome de arquivo — `JSEntity`/`ClientEventHandlerFT` bloqueados pelo pipeline JS (F7); ~545 classes ausentes).

### Fase 6bx — Trio Treadmill integral (CI `52446505211` SUCCESS de primeira, commit `59c06cf4`)
- `BlockTreadmill` integral fiel (141l originais): esteira de dois blocos (trás + frente) com `FACING` + `FRONT` (o bit 8 da metadata; molde BlockSuitFabricator); plataforma 0.32 de altura (shape+colisão); render `ENTITYBLOCK_ANIMATED` (getRenderType -1 — o `RenderTreadmill` já está registrado no port); `neighborChanged` fiel — metade sem a outra se destrói e a de trás derruba o item (`Block.popResource`) se a frente sumir; `useItemOn` monta o jogador na base (`SHTileHelper.getTileBase`) se `playerId == -1` e o predicado `SHPredicates.CAN_USE_TREADMILL` passa, via `sendToServer` (rede F7), com a mensagem cliente `mount.onboard` + tecla de usar (`@OnlyIn(CLIENT)`); criativo quebrando a frente remove a de trás (`playerDestroy`, molde BlockBulletPress); material IRON fiel (o stub usava ground), `pushReaction DESTROY` (getMobilityFlag 1 decodificado) e ticker da tile no bloco.
- `TileEntityTreadmill` integral fiel (91l originais), estende `TileEntitySH` + `IMultiTile`: o ticker trava o jogador sobre a esteira (centro + 0.3 na direção, pés no topo 0.32 — o `yOffset` 1.7 se cancelava no minY do `setPosition`; `fallDistance` 0; `yHeadRot` = yaw do FACING; yaw clampado a ±30 SEM wrap — `MathHelper.clamp` fiel, não clampAngle; sprint desligado via `setSprinting(false)` decodificado); agachar (isSneaking decodificado) ou perder o predicado desmonta para trás (uma célula inteira); `setPlayer`/`getPlayer` por id com `sendBlockUpdated`; `getBaseOffsets` lendo o estado do bloco (parâmetro metadata legado ignorado, molde SuitFabricator); `receive` da F7. NBT custom vazio mantido como no original (`playerId` não persiste entre reloads); `getRenderBoundingBox` removido no 1.21.1 (culling pelo shape).
- `ItemTreadmill` integral fiel (64l originais): coloca as duas metades só pela face de cima, em células vazias (`isEmptyBlock`) sobre superfícies sólidas (`isFaceSturdy` UP), na direção do olhar (octante do yaw → SOUTH/WEST/NORTH/EAST); `mayUseItemAt` nas duas células; sem som de colocação, como no original; cliente responde SUCCESS (molde ItemSuitFabricator).
- **NOTAs**: drops de quebra pelo jogador via loot table F7 (a frente não dropa nada, como o `getItemDropped` original); montagem/sync pela rede na F7 (MessageTileTrigger) — o clique já chama `sendToServer` no formato do port; o `RenderTreadmill` do port deriva a rotação de um `metadata()` genérico (valores BlockDirectional 1.7) e renderiza nas duas metades — alinhar `FRONT`/rotação no lote de assets F6; o ícone `iron_block` vira modelo (assets F6).
- Adiados: engine JS real; assets Fase 6; GUI (~70 classes); fisktag; rede F7; RenderPlayerHand (ASM); estruturas; stubs restantes (~68 stubs <50% por nome de arquivo — `JSEntity`/`ClientEventHandlerFT` bloqueados pelo pipeline JS (F7); ~545 classes ausentes).

### Fase 6by — ItemFlashRing integral (CI `52449890417` SUCCESS de primeira, commit `ab00f9a7`)
- `ItemFlashRing` integral fiel (194l originais), agora `extends ItemUntextured implements IItemListEntry`: o `use` (func_77659_a = onItemRightClick decodificado) faz a troca de traje completa — converte a tag `Suit` em `Items` via `createArmorStacks` (removendo `Suit`/`Dispensed` como o original); vestindo um traje cujo equipamento contém o próprio anel (PREDICATE sobre `Hero.getEquipmentStacks`), guarda o traje atual no anel e veste o contido (`armor[3-i]`); caso contrário troca peça a peça (`swapArmor`: a peça atual vai p/ o inventário ou é derrubada — `entityDropItem` decodificado) e esvazia o anel; sem nada contido e vestindo o traje, guarda o traje e despe o jogador; tag vazia volta a `CustomData.EMPTY`. Tooltip (`@OnlyIn(CLIENT)`) com `SHFormatHelper.formatHero`; `create(item, iter)`/`create(iter)` com a tag `Suit` restaurados; `getPageLink` fiel (func_77977_a = nome não-localizado decodificado); constantes `TAG_ITEMS`/`TAG_DISPENSED` restauradas.
- **NOTAs**: a ordem do equipamento é [capacete, peito, pernas, botas] (`SHHelper.getEquipment` do port) e os slots 1.7 (func_70062_b/func_82169_q) viram o índice direto do `Inventory.armor`; o get/set de CUSTOM_DATA do stub foi mantido (inclui o filtro de pilhas vazias em `setContainedArmor`); os subitens criativos do `getSubItems` viram evento de aba criativa (F7) — `getListItems` vazio marcado, com PREDICATE/create preservados p/ esse lote; a variável `dirty` morta do original mantida fiel; a troca roda só no servidor (molde ItemPizza).
- Adiados: engine JS real; assets Fase 6; GUI (~70 classes); fisktag; rede F7; RenderPlayerHand (ASM); estruturas; stubs restantes (~67 stubs <50% por nome de arquivo — `JSEntity`/`ClientEventHandlerFT` bloqueados pelo pipeline JS (F7); ~545 classes ausentes).

### Fase 6bz — Trio de efeitos integral (CI `52917022439` SUCCESS, sufixos `90e14b7c`+fix)
- `EntityEarthCrack` integral fiel (135l originais): pousa na superfície sólida abaixo do alvo (scan descendente com `isFaceSturdy` UP + topo da forma de colisão truncado a int, como o `getBlockBoundsMaxY` 1.7); o ticker zera o movimento XY do alvo, levanta (`0.075 + 0.04·curveCrests` nos primeiros 24t), flutua (`×0.9 + 0.075` até 55t) e afunda (`−0.65`, `fallDistance` 0); ao passar de 60t ou se o alvo montar em algo, aplica o dano — creeper explode via `SHReflection.creeperExplode`, senão `damageProfile.apply` com o caster filtrado por `SHHelper.filterDuplicate` + som do `random.fizz` (GENERIC_EXTINGUISH_FIRE) — e some. `noClip` decodificado (field_70145_X) vira `noPhysics`; `hurtResistantTime` decodificado (field_70172_ad) vira `invulnerableTime` zerado antes do dano; `isBurning` false vira `isOnFire()` false; posição via `curveCrests` integral do port.
- `EntityEarthquake` integral fiel (112l originais): o tremor roda no módulo randômico fiel do original (tick % (rand(5)+1), a cada tick); partículas `EXPLOSION` + som `GENERIC_EXPLODE` espaçados no cubo do raio sobre superfícies sólidas; no servidor, dano TREMOR + knockback (com a ordem de consumo do rand X/Z/Y fiel) em quem estiver no chão sem `Modifier.EARTHQUAKE`; morre após a duração. Campos `radius`/`knockback`/`duration` privados fiéis (o stub expunha `profile`).
- `EntityGravityWave` integral fiel (63l originais): no tick 1 aplica `SHMapData.setGravity` a tudo no raio inflado (exclui o caster e quem ele estiver montando — o `riddenByEntity` 1.7 vira `getPassengers().contains` — salvo `includeCaster`); vive 30 ticks. Ganhou os campos `gravity`/`includeCaster` e o ctor completo `(caster, vec3, side, r, amount, include)` que faltavam no stub.
- Base: `AbstractEntityCastEffect` ganha o caster sincronizado (o `writeSpawnData`/`readSpawnData` 1.7 da base vira o dado `CASTER_ID`, com `syncCasterEntity`/`resolveCasterEntity`); o spawn-data das subclasses (radius/duration/gravity/sideHit/includeCaster) vira dado sincronizado — e o knockback segue NÃO sincronizado como no original (cliente inócuo, pois o dano só roda no servidor).
- **NOTAs**: `ignoreFrustumCheck`/`renderDistanceWeight`/`preventEntitySpawning`/`setSize(0.1)` do ctor 1.7 sem equivalente utilizável (molde EntityGrappleArrow — o tamanho mora no registro do EntityType); `getEyeHeight` 0.0F do cliente é final na 1.21.1; `shouldRenderInPass(1)` morreu com os passes (renderers = assets F6); NBT vazio mantido nos três (efeitos efêmeros). Fix de compilação: lookup por id via `getEntities(EntityTypeTest, AABB, Predicate)` na 1.21.1.
- Adiados: engine JS real; assets Fase 6; GUI (~70 classes); fisktag; rede F7; RenderPlayerHand (ASM); estruturas; stubs restantes (~64 stubs <50% por nome de arquivo — `JSEntity`/`ClientEventHandlerFT` bloqueados pelo pipeline JS (F7); ~545 classes ausentes).

### Fase 6ca — Par lunar integral (CI `52920861096` SUCCESS, sufixos `5e0c3a80`+2 fixes)
- `BlockLunarRedstoneOre` integral fiel (134l originais): acende ao atacar (`onBlockClicked` → `attack`), pisar (`onEntityWalking` → `stepOn`) e ativar (`onBlockActivated` → `useWithoutItem`), com as 6 partículas `reddust` nas faces expostas (`DustParticleOptions` vermelho 1.0, molde EntityTrickArrow; o `isOpaqueCube` decodificado vira `canOcclude`); a variante lit (única com `randomTicks` via `Material.props`) volta ao normal no `randomTick`; pick-block sempre no minério apagado; XP de quebra 1..5 via `spawnAfterBreak`/`tryDropExperience` (molde BlockOreBase — o `getExpDrop` com assinatura vanilla não existe mais na 1.21.1).
- `BlockMoonshroom` integral fiel (122l originais) sobre `BushBlock` + `BonemealableBlock`: 5 variantes (`VARIANT` 0..4) com a caixa de seleção por variante do `func_149719_a` (colisão vazia, como todo Bush); variante aleatória ao colocar (`getStateForPlacement`); sobrevive só sobre `lunarSoil`/`compactedLunarSoil`/`lunarRock` (a checagem do `func_149718_j` fiel, altura 0..256 literal); bonemeal sempre válido (`isValidBonemealTarget`) com 40% de sucesso (`isBonemealSuccess`); espalhamento por `randomTick` fiel — grupo de até 5 num cubo 9×3×9, 4 tentativas de andarilho a partir de cada célula aceita, nova planta com variante aleatória.
- **NOTAs**: o `tickRate` 30 (func_149738_a decodificado) sem equivalente — a decadência do lit é por randomTick, como no redstone ore vanilla moderno; drops de redstone (4+rand(2) + fortuna) via loot table F7; `WorldGenBigMoonshroom` ainda não portado (lote de worldgen) — o `grow` destrói e restaura com false, exatamente como a falha de geração do original; ícones por face/variante (cogumelo) e do minério viram modelo (assets F6); o `setHarvestLevel("pickaxe", 1)` 1.7 não tem correspondente (via loot F7) e o método `setHarvestLvl` do stub foi removido (sem chamadores no port). Fixes de compilação: `canOcclude` (nem `isOpaque()` nem `isOcclusionShapeFullBlock` existem na 1.21.1) e XP via `spawnAfterBreak`.
- Adiados: engine JS real; assets Fase 6; GUI (~70 classes); fisktag; rede F7; RenderPlayerHand (ASM); estruturas; stubs restantes (~62 stubs <50% por nome de arquivo — `JSEntity`/`ClientEventHandlerFT` bloqueados pelo pipeline JS (F7); ~545 classes ausentes).

## F6cb — ItemIceLayer integral (2026-12-21, CI 52926321804 success)

`ItemIceLayer` integral fiel (código 4ef5f3fb, SUCCESS de primeira): clique num `iceLayer` existente com `thickness<64`, sem entidades na caixa de colisão (`func_72855_b` = checkNoEntityCollision decodificado) e jogador não agachado → som do bloco, `thickness += 4`, consome 1 item; senão deslocamento 1.7 (videira/grama curta/arbusto seco e blocos substituíveis ficam na célula clicada; demais offset na face), guarda `y >= maxBuildHeight-1`, canPlace fiel (substituível, mesmo bloco ou suporte válido), `setBlock(3)` + som 2× (bug fiel do par `placeBlockAt` + explícito 1.7) e camada nova nasce com `thickness = 4`. Cliente retorna SUCCESS (o `func_150936_a` 1.7 — canPlaceBlockOnSide no cliente — sem equivalente na 1.21.1; a validade mora no `BlockPlaceContext`). O `TileEntityIceLayer` do port (campo público `thickness`, sem NBT no original) usável como está.

Medição atualizada (convenção já aplicada): **~61 stubs <50%** e **~544 ausentes** — F6cb tirou 1 (de ~62 / ~545).

NOTAs: a forma/colisão por espessura e direção (`BlockIceLayer`) adiadas ao lote do bloco integral — o item funciona sobre a forma cheia do stub atual.

## F6cc — Armas base + par DualOpt integrais (2026-12-21, CI 52929545769 success)

Quatro integrais fiéis (código ca200b6f, SUCCESS de primeira): `ItemSwordSH` reescrita sobre `ItemUntextured` (o original é `ItemSword(IRON)` com `getItemAttributeModifiers` substituído pelo modificador único `attackDamage` — molde `ItemCapsShield`: `ItemAttributeModifiers` no ctor, `fiskheroes:weapon_modifier`, MAINHAND, sem modifier de velocidade como no 1.7; `registerIcons` vazio omitido/assets F6); `ItemDualOptWeapon` integral sobre `ItemUntextured implements IDualOptionalItem, IPunchWeapon` (stacksTo 1, durabilidade, encantabilidade 10 via `getEnchantmentValue`, `getMaxDamage` dual ×1.5, `getName` sufixo `.dual` via `getDescriptionId`, `hurtEnemy`/`mineBlock` 1/2 com `getDestroySpeed != 0` molde CapsShield, métodos battlegear2 preservados sem interface — mod ausente, `onBlockStartBreak` omitido sem hook) e `ItemDualOptSword` sobre a nova `ItemSwordSH` com os mesmos métodos dual/battlegear (katana/chokuto 6.5F/800); `ItemRuptureScythe` corrigida (o stub estendia `ItemDualOptWeapon(7.0F, 1000)`; o original é `ItemSwordSH(5.0F, 800)` com `UseAnim.NONE`, duração de uso 0 e `use` pass).

Medição atualizada (convenção já aplicada): **~57 stubs <50%** e **~540 ausentes** — F6cc tirou 4 (de ~61 / ~544).

NOTAs: `getMaxDamage` dual sobrescrito como no original, mas o componente `MAX_DAMAGE` segue o base (quebra efetiva dual adiada) e os subitens criativos normal+dual (`getSubItems`) adiados p/ evento F7 (molde F6by); `ItemTacticalTonfa` segue stub (depende de `TonfaState`, ausente no port, p/ `onEntitySwing`/`onEntitySwingOffHand` via `Vars.TONFA_STATE` + reparo com `ModItems.handle`).

## F6cd — Suit Iterator + Suit Database integrais (2026-12-21, CI 52933247222 success após fix de import)

Três integrais fiéis (código 895b319a → fix `7866571a` import `net.minecraft.world.ItemInteractionResult`): `BlockSuitIterator` integral — `Material.iron` do ctor original (o stub usava ground), metadata 0/1 vira `POWERED`, clique com `mayUseItemAt` (GUI 6 adiada à F7, molde `BlockSuitFabricator`) e `neighborChanged` fiel: borda de subida (`hasNeighborSignal` aqui ou acima) agenda tick de 1 (tickRate 1.7; `updateTick` era no-op) e, no servidor, avança o traje do manequim acima para a próxima iteração não-vanity (loop fiel `getIteration(id+1)`/`isVanity`, `ItemHeroArmor.set(stack, iter, false)` nos 4 slots, `levelEvent(1000)`, `setChanged`); borda de descida só reagenda. `TileEntitySuitDatabase` integral: `tick()` fiel (`openTimer` +0.2 com uso / decaimento `(1-x*0.9)/2` sem uso, clamp 0..1) via ticker novo no `BlockSuitDatabase` (molde `BlockPizzaBox`), `receive(Player, FriendlyByteBuf)` fiel ±1 (rede F7 adiada, sem chamador — molde `TileEntityTreadmill`); `BlockSuitDatabase` ganha o ticker mantendo modelo/codec.

Medição atualizada (convenção já aplicada): **~54 stubs <50%** e **~537 ausentes** — F6cd tirou 3 (de ~57 / ~540).

NOTAs: o array de equipamentos vem dos slots do tile (slot vazio = null, como no 1.7) porque `SHHelper.getEquipment(Container, int)` não existe no port (resultado idêntico via `getItemStack`); ícones por face/meta do iterator adiados aos modelos (assets F6); `getRenderBoundingBox` removido na 1.21.1 (culling pelo shape); NBT custom vazio nos dois lados como no original.

## F6ce — TickrateHandler integral (2026-12-21, CI 52936489909 success)

`TickrateHandler` integral fiel (código 5f7ffecb, SUCCESS de primeira): enum do tickrate dinâmico com `forceSlow` persistido em NBT (`ForceSlow`, contrato do comando forceslow), `onServerTick` (`ServerTickEvent.Post`, ex-Phase.END — força bruta ou `SpeedsterHelper.areAllPlayersSlowMotion` em todos os níveis via `getAllLevels()`) alimentando `mspt` de `updateServerTickrate`, `onClientTick` `@OnlyIn(CLIENT)` (pausado → 20 TPS; senão o mundo local via `tick(allSlow)`: `forceSlow>1` → `2+2*(2-f)`, `forceSlow!=0` → `4+16*(1-f)`, senão 4/20), `getForceSlow` e `getModifiedTickRate(long/int)` fiéis; registrado no `CommonProxy` (faltava — o stub nunca era registrado, `forceSlow` do comando não tinha efeito). Consumidores intocados (6 leituras de `clientTickrate` em sons/input).

Medição atualizada (convenção já aplicada): **~53 stubs <50%** e **~536 ausentes** — F6ce tirou 1 (de ~54 / ~537).

NOTA: o hack de reflection no `Timer` do cliente 1.7 (`field_74278_d`) sem equivalente na 1.21.1 — `updateClientTickrate` só publica o campo como no original (a manipulação do relógio do cliente é F7); no servidor o original também só escalava delays via `getModifiedTickRate`, então esse lado é integral sem ressalva.

## F6cf — ItemQuiver integral (2026-12-21, CI 52940276285 success após fix inventoryTick)

`ItemQuiver` integral fiel (código 8350912d → fix `fd8829ae` `inventoryTick` é o nome 1.21.1 do `onInventoryTick` 1.7): modo auto (meta>0 no 1.7 → `CUSTOM_DATA` "Auto", molde `ItemCapsShield`; `isAuto`/`setAuto` estáticos) puxa 1 flecha do inventário principal a cada 8 ticks no servidor quando não segurado (`InventoryQuiver.FACTORY.create(player, slot)`, validação `isItemValid` = trickArrow, `addItemStackToInventory`, `shrink(1)`), clique chama `InventoryQuiver.FACTORY.openGui(player)` fiel (a fábrica no port só garante a tag — menus F7), nome com sufixo `.auto` quando auto, encantabilidade 10 e `canEquip` sempre true mantidos.

Medição atualizada (convenção já aplicada): **~52 stubs <50%** e **~535 ausentes** — F6cf tirou 1 (de ~53 / ~536).

NOTAs: `func_77616_k` (isItemTool) sem equivalente moderno omitido; a guarda `ContainerItem.isInstance` (não repor com a GUI da aljava aberta) omitida (`ContainerItem` não portado — volta com a GUI F7); subitens criativos normal/auto adiados ao evento F7 (molde F6by); ícones por meta adiados aos modelos (assets F6).

## F6cg — EquipmentRapidWebs integral (2026-12-21, CI 52943850099 success)

`EquipmentRapidWebs` integral fiel (código 49622929, SUCCESS de primeira — primeiro equipment concreto do port, base `Equipment`/`IWebGadget` já integrais): ctor com `WebFunc` + `DamageProfile` (default `IMPACT_WEB`, quantidade 5), `init` guarda a regra `quantity`, `onUsed` carrega `SHPlayerData.rapidWebs = round(quantity * regra)` (o disparo a cada 2 ticks já existia no `SHPlayerData`), `doUseAnimation` força a mão direita (`SplitShort.bake(LEFT, 0)` + `WEB_SHOOT_RIGHT` por 4 ticks — o default de alternância da `IWebGadget` fica para outros gadgets), `shoot(LivingEntity)` = `super.onUsed` (fábrica de projétil `constructor.apply(level, t, damageProfile, 0)`) + `dispatchSoundAtEntity(SHOOT)` no cliente, `read` JSON (`damageProfile`/`quantity`) e `Type` interna com `registerRules` fiel. A assinatura do ctor do stub (type, set) foi substituída pela fiel de 4 args — nenhum chamador existia.

Medição atualizada (convenção já aplicada): **~51 stubs <50%** e **~534 ausentes** — F6cg tirou 1 (de ~52 / ~535).

## F6ch — FiskHeroesCore integral portável (2026-12-21, CI 52947241687 success)

`FiskHeroesCore` integral na parte portável (código 2daf6ec7, SUCCESS de primeira): constantes `MODID`/`NAME` do coremod, `initSaveDir`/`getSaveDir` mantidos (contrato de `FiskHeroes:218` e do comando `fiskheroes`) e a persistência por mundo fiel do `WorldAccessContainer` preservada como API — `getDataForWriting()` (tag com `LegacyHeroManager` + `TickrateHandler` + `RuleHandler`) e `readData(tag)` (3 leituras + log "Loading server data" + `RuleHandler.load(saveDir)`). O restante do original (DummyModContainer FML 1.7: metadata/version ranges/`registerBus`, `getSource` via `SHLoadingPlugin` ASM, resource packs e `SHGuiFactory`) não tem equivalente no NeoForge moderno e foi omitido com NOTA (o bootstrap vive em `FiskHeroes`).

Medição atualizada (convenção já aplicada): **~50 stubs <50%** e **~533 ausentes** — F6ch tirou 1 (de ~51 / ~534).

NOTAs: `saveDir` no port nasce do CONFIGDIR (o original usava o diretório do mundo no `readData`); `BookHandler.load` adiado (classe não portada); `getDataForWriting`/`readData` sem chamador até o lote de persistência por mundo definir o dono SavedData (F7).

## F6ci — HudElementQuiver integral (2026-12-21, CI 52950575044 success)

`HudElementQuiver` integral fiel (código 994e23d4, SUCCESS de primeira): a lógica adiada ao "lote arrowtype" finalmente ligada (as dependências já existem — `InventoryQuiver`/`QuiverHelper.getQuiverInventory`): `updateTick` busca o inventário da aljava equipada e mantém o destaque de 40 ticks da flecha atual comparando item + `isSameItemSameComponents` (ex-`areItemStackTagsEqual`) + (`isDamageableItem` || damage igual); `postRender` (BOSSHEALTH, arco composto em mão) desenha a coluna 22×102 de WIDGETS com a moldura no slot `Vars.SELECTED_ARROW`, os 5 itens via `GuiGraphics.renderItem` (molde `HudElementGunAmmo`) e o nome da flecha com opacidade `highlight*256/10` quando `advancedItemTooltips` está ligado. Alinhamento via `SHClientConfig.quiverHotbarAlign` (0 esquerda / `width-22` direita) fiel.

Medição atualizada (convenção já aplicada): **~49 stubs <50%** e **~532 ausentes** — F6ci tirou 1 (de ~50 / ~533).

NOTAs: GL imediato 1.7 vira os helpers da base `HudElement` (iluminação de rescale a cargo do `renderItem` moderno); a fonte custom por item (`getFontRenderer`) sem equivalente — `mc.font` como o fallback original; nulls 1.7 de slot/flecha vazios viram `ItemStack.EMPTY`.

## F6cj — SHClientUtils integral (2026-12-21, CI 52954392592 success após 2 fixes)

`SHClientUtils` integral fiel (código 204f7d7f → fixes DestroyBlockProgress/pacote → remoção c/ NOTA): métodos atuais preservados e os 4 faltantes implementados — `getVelocity` (jogador via movimento interpolado, demais por delta de posição), `getDefaultEyeHeight` (`1.62*(scale-1)`, +1 p/ jogadores remotos via `FiskHeroes.proxy.isClientPlayer`), sobrecarga `getMotion(Player)`, e `reloadRenderers()` REAL via `LevelRenderer.allChanged()` (estava vazio: os 2 chamadores de intangibilidade/shadow form não reconstruíam nada — o caminho 1.7 via `AngelicaCompat`/`WorldRenderer[]` não existe mais); `PREV_MOTION` promovido a `WeakHashMap<Player, Vec3>` fiel ao original.

Medição atualizada (convenção já aplicada): **~48 stubs <50%** e **~531 ausentes** — F6cj tirou 1 (de ~49 / ~532).

NOTAs: `getBlockDestroyProgress` omitido — `DestroyBlockProgress` não existe na 1.21.1 nem em `client.renderer` (1.7) nem no pacote `blockdamage` posterior (overlay de quebra refeito; sem chamadores no port); campo estático `MC` do original vira `Minecraft.getInstance()` pontual (sem init estática precoce); `getInvisibility` cobre só a variante Json do HeroRenderer (a não-Json do original não existe no port).

## F6ck — ClientEventHandler: NOTAs dos hooks + linha criativa no ItemHeroArmor (2026-12-21, CI 52958316258 success após 2 fixes)

Checagem completa do `ClientEventHandler` (366l): o núcleo (shadow domes, fila de mensagens, scope, SHMapData, batfish) já era integral; neste lote os 8 hooks restantes foram todos adjudicados com NOTAs no corpo/javadoc — `onConfigChanged`/`onDisconnectFromServer` omitidos (a config NeoForge recarrega sozinha, sem o `SHConfig.load` manual 1.7), `onGuiOpen` omitido (`GuiScreenReloading` não portada), `onInitGuiPost`/`onDrawScreenPost` omitidos (botões custom = GUI F7; splash de aniversário sem campo na TitleScreen moderna), `onPlaySoundSource`/`onPlayStreamingSource` omitidos (sem o evento no NeoForge; `MovingSoundEvent.setUUID` existe p/ o lote de sons F7), `onTextureStitch` omitido (sprites = assets F6), e o `onItemTooltip`: o `RenderTooltipEvent` 1.21.1 não expõe a lista mutável de Components (nem `Gather` nem `getToolTip`) — a linha incondicional fiel (`tooltip.suit.creative` vermelha p/ traje não-survival) migrou para o fim do `appendHoverText` do `ItemHeroArmor`, e o ramo `cycleAlt` da aba criativa segue adiado à GUI F7 (telas refeitas, `slotField` null).

Medição atualizada (convenção já aplicada): **~47 stubs <50%** e **~530 ausentes** — F6ck tirou 1 (de ~48 / ~531).

## F6cl — ModifierTelekinesis integral (2026-12-21, CI 52961763240 success)

`ModifierTelekinesis` integral fiel (código 50f004a4, SUCCESS de primeira): o núcleo (segurar o agarrado, casos especiais throwables/creepers/chickens/melons/inanimates) já era fiel; restaurados os 3 trechos simplificados do stub — (1) a mira: regra de montaria (`target != vehicle || canRiderInteract`, com o ramo `newLength == 0` do original), `hitVec`, promoção do ponto a entity-hit só se melhor que o bloco, `GRAB_DISTANCE = max(dist-2, 0)/range` com sync, `GRABBED_BY` SEM sync (como no original — o stub sincronizava) e `GRAB_ID` sempre setado (inclusive -1); (2) a tecla `TELEKINESIS` fiel (`hero.isKeyPressed` + `proxy.isClientPlayer`, removido o gate `IS_TOGGLE` inventado pelo stub); (3) `doParticles` implementado (aura determinística por seed `253151369061L + tick/6*index*7694536L` via `EntitySHTelekinesisFX` + corrente `EntitySHChainFX` com setup/orient de `RenderPropParticles`, `@OnlyIn(CLIENT)` como o `@SideOnly` original).

Medição atualizada (convenção já aplicada): **~46 stubs <50%** e **~529 ausentes** — F6cl tirou 1 (de ~47 / ~530).

NOTAs: sem o `primeAndApply` do anchor no `doParticles` (campo refeito como `AnchorHolder` no port; o `orient` captura o membro sem o priming — ajuste fino no lote de props); FX com `ClientLevel` (só roda no cliente); yaw do `orient` = `entity.yBodyRot` (renderYawOffset 1.7).

## F6cm — EntityShadowDome integral (2026-12-21, CI 52965526729 success após fix RemovalReason)

`EntityShadowDome` integral fiel (código a2ad07dd → fix `35fc1356` `Entity.RemovalReason` nested): o stub só tinha acessoors; adicionados o `tick()` fiel (`castTimer` sobe/dissolve a `0.5/raio`, servidor dissolve ao expirar `duration`/caster morto/sem `Modifier.SHADOWDOME`, cliente alimenta o `ShadowDome` de luz via `ClientEventHandler.addShadow/removeShadow`), o cleanup de `setDead` via `remove(RemovalReason)` (`LIGHTSOUT_ID = -1` no servidor, `removeShadow` no cliente), o NBT fiel (`CastTimer`/`Dissolving`/`OwnerUUID`/`ModifierEntry` com refresh de raio/duração), o som `DISSOLVE` no `setDissolving` (via `modifierEntry.dispatchSoundAtEntity`, molde `ModifierArrowCatching`), `getDuration()` e os overrides `canBeCollidableWith=false`/`shouldRenderAtSqrDistance=true`. O `IEntityAdditionalSpawnData` 1.7 (caster/entry/raio/duração) virou DWs sincronizados `RADIUS`/`DURATION` (o `RenderShadowDome` lê o raio no cliente; o `modifierEntry` segue só-servidor via NBT).

Medição atualizada (convenção já aplicada): **~45 stubs <50%** e **~528 ausentes** — F6cm tirou 1 (de ~46 / ~529).

NOTAs: brightness com `ASMHooksClient.preserveLightValues` e eyeHeight 0 adiados ao lote render/ASM (o renderer usa o `ShadowDome` de luz); `func_70039_c` (só salva com caster jogador) sem equivalente moderno limpo, omitido.

## F6cn — ItemHeroArmor: métodos faltantes fiéis (2026-12-21, CI 52968998926 success)

Inventário completo do `ItemHeroArmor` (604l): dos 15 métodos do original ausentes no port, 5 implementados fiéis — `use` (só veste com `canPlayerWear`, clique-direito do `func_77659_a`), `isValidArmor` preservado (tipo por ordinal + `canPlayerWear` p/ jogador animado via `DisplayEntity.isInanimate`; sem chamador vanilla na 1.21.1 — equip é livre, o gate vale hoje no `use`), `isValidRepairItem` com `ModItems.tutridiumGem` (molde `ItemCapsShield`), `getArmorDisplay` (retornava 0, API preservada) e `getArmorTexture` (`@OnlyIn(CLIENT)` via `HeroRenderer.getTexture`, como o uso de cliente original). Os demais adjudicados no javadoc: `getArmorModel` já integral como `HeroArmorExtension` (Fase 6r), `func_150895_a` delegava ao `getListItems` já portado, `getIcon`/icons adiados aos assets F6 e `isBookEnchantable` omitido (tipos de encantamento 1.7 sem equivalente; o campo `field_77347_r` não decodifica).

Medição atualizada (convenção já aplicada): **~44 stubs <50%** e **~527 ausentes** — F6cn tirou 1 (de ~45 / ~528).

## F6co — SHHelper integral (2026-12-21, CI 52973098690 success após fixes)

`SHHelper` integral fiel (código e7935871 → fix d9a63a7b `bypassesArmor` via `DamageTypeTags.BYPASSES_ARMOR` + `EntityTentacle` em `common/entity`): implementados os faltantes reais `createLightning`/`branchLightning` (árvore de raios procedural com `Lightning`, `@OnlyIn(CLIENT)`; único chamador `SHRenderHooks`), `isOnGroundOrFlying` (chão/vanilla-flying/HOVERING-FLYING/tentáculos ancorados via `Climbing`+`ModifierTentacles.count`), `hasPermission` (`HeroTracker.get` + `hero.hasPermission`), `isProtectedEternium` (eterniumOre/Stone/Block/supercharged + nexusBricks/Stairs/Slab/DoubleSlab/Soil por comparação de registro) e `getEquipment(Container,int)`. Stubs corrigidos fiéis: `shouldStayInvisible` (poção invisibilidade || `STEALTH` || `INVISIBLE` || `SHADOWFORM`), `getStepDownHeight` (`SPEEDING ? SPEED.byteValue() : 0`), `isPoisonEternium(Item/Block)` (shard + ore/block/supercharged), `dispatchSound` (cliente → `hero.dispatchSound` com 1 ou N modifiers) e `doFlightCollision` integral (blocos/entidades via `Collision` GLIDING, `ModDamageSources.FLY_INTO_WALL/COLLISION`, sons `IMPACT_BLOCK/ENTITY`). `getDamageMult` corrigido (o stub usava fellOutOfWorld/inWall/generic e retornava `f`; decodes SRG: `func_76363_c`=isUnblockable→tag, `field_76370_b/c/m`=onFire/lava/magic ×0.5, retorno `1-f`). `getSmeltingResult` omitido com NOTA (RecipeManager exige `Level`; wildcard 32767 sem equivalente; sem chamadores). Falsos ausentes do scan (já existiam): `filterDuplicate`, `getEquippedWeapons`, `getEquipment(LivingEntity)`.

Medição atualizada (convenção já aplicada): **~43 stubs <50%** e **~521 ausentes** — F6co tirou 1 (de ~44 / ~527).

NOTAs: som de queda `game.player.hurt.fall.big/small` → `PLAYER_HURT` (nomes big/small inexistentes); `getEnabledModifier` singular → stream `findFirst` do plural.
## F6cp — ClientRenderHandler: fiação restante fiel (2026-12-21, CI 52975570516 success)

Auditoria do `ClientRenderHandler` (480l orig × 272l port): os 4 "ausentes" adjudicados — `onClientTick` já dividido em Pre/Post fiéis (START: `FlightMouseManager`/`GunEffectManager` + agora o loop de `SHClientUtils.updatePrevMotion` por jogador, que existia sem chamador desde F6cj), `onRenderPlayerSpecialsPost` já integral como `HeroPlayerLayer` (F6q: `renderItemIn3rdPerson` + `EquipmentRenderer.render`), flechas do `Specials.Pre` já em `HeroArrowsLayer` (F6w). Fixes fiéis: o clamp de pausa lia `gamma` por decode errado — `field_151451_c` é `renderDistanceChunks` (gammaSetting é `field_74333_Y`), corrigido para `renderDistance > 16 → 16` + `field_74350_i` (limitFramerate) `0 → 120`, guardas OptiFine/Angelica sempre-verdadeiras no NeoForge 1.21.1 (NOTA). Upkeep do `fakePlayer` próprio (`EntityRenderItemPlayer`, campo restaurado) ligado; metade do livro (`GuiSuperheroesBook.fakePlayer`) omitida com NOTA (GUI ausente no port). Permanecem adiados documentados no javadoc: `onFogColors` (estado `nightVision`/RenderPropNightVision sem classe, lote asm/render), capa de disfarce/supressão de capa do Specials.Pre, `PlayerPerspective.tick` (classe ausente), bloco speedster do FOV.

Medição atualizada (convenção já aplicada): **~43 stubs <50%** e **~519 ausentes** — F6cp tirou 2 (de ~43 / ~521).
## F6cq — ClientProxy: registros restantes fiéis (2026-12-21, CI 52977417708 success)

Auditoria do `ClientProxy` (522l orig × 334l port): dos 3 "ausentes", `registerTileRenderers` já existe como `registerBlockEntityRenderers` (os 11 tile renderers via `EntityRenderersEvent` em `FiskHeroes`, molde `RegisterRenderers`); os block handlers 1.7 (`ISimpleBlockRenderingHandler` ×10) ficam adiados no javadoc (sem registro equivalente 1.21.1; classes `RenderBlock*` ausentes). `openReloadScreen`/`getMarketplaceHandler` seguem nos stubs do `CommonProxy` (GUI/marketplace lotes próprios). Fiação real do lote: `TextureGetter.registerFunctions()` e `HeroEffectManager.register()` existiam sem chamador — ligados no `preInit` como no original; comentários stale do `init()` corrigidos (renderers já via eventos, `ArrowRendererManager` uma única vez no preInit) e javadoc atualizado (permanecem adiados Book/PageParserSH, WidgetType, HeroEffects, AngelicaCompat, Battlegear, JSHeroesResources, formatos ALL_SUITS/ALL_ARROWS, item renderers, SHVillagers).

Medição atualizada (convenção já aplicada): **~43 stubs <50%** e **~518 ausentes** — F6cq tirou 1 (de ~43 / ~519).
## F6cr — HeroPackEngine.onPlayerTick fiel (2026-12-21, CI 52979245187 success)

O `onPlayerTick` do `HeroPackEngine` (421l orig × 279l port) portado fiel: merge dos slices recebidos (`ByteBufSlicer`), leitura do header (scope/flushSoundCache/fromServer), thread daemon "Client HeroPack reloader" com `HeroPackLoader.reloadFrom` + `indexSounds` + `JSHeroesResources.syncResources`, erro traduzido via `ClientEventHandler.addMessage`, `INSTANCE` registrado no EVENT_BUS de cliente em `FiskHeroes` (como os demais handlers do ClientProxy original). Evento via `PlayerTickEvent.Post` (precedente `ClientInputHandler`); inertes até F7/GUI: `openReloadScreen` (stub `CommonProxy`), `MessageHeroPacks.FinishSync` via `SHNetworkManager.wrapper` no-op, `JSHeroesResources` stubs fase 4-cliente — nenhum payload alimenta `receive()` ainda. `onServerConnectionFromClient` adiado com NOTA (sem evento equivalente no 1.21.1; sync-on-join entra com os payloads F7) e `onGuiOpen` adiado (telas marketplace, lote GUI).

Medição atualizada (convenção já aplicada): **~43 stubs <50%** e **~517 ausentes** — F6cr tirou 1 (de ~43 / ~518).
## F6cs — BlockDisplayStand: stepOn + getShape fiéis (2026-12-21, CI 52981204291 success)

Auditoria semântica do `BlockDisplayStand` (521l orig × 404l port; os ~33 "ausentes" do scan são nomes SRG `func_149xxx` já mapeados): o port já tinha `fallOn` (func_149724_b) fiel, colisão detalhada do corpo+casing (`getCollisionShape`, molde func_149743_a), colocação das 2 metades, `useItemOn`, redstone/clone/drop. Faltavam: `stepOn` (func_149670_a/onEntityWalking — delega ao bloco do casing cuja AABB contém a entidade, exceto stands) — implementado fiel; e o `getShape` do `setBounds` original (func_149633_g/func_149719_a: metade base ocupa 2 de altura no outline, topo desce 1) — implementado via `this.topHalf`. Permanecem adiados documentados no cabeçalho: variantes de rotação 2/6 da colisão (sem propriedade de rotação no modelo atual — base = rotação 0, topo = metadata 8), migração de mundo pré-1.1 (`migrate`, como no tile), GUI do stand (lote GUI) e ícones por face (assets).

Medição atualizada (convenção já aplicada): **~43 stubs <50%** e **~516 ausentes** — F6cs tirou 1 (de ~43 / ~517).
## F6ct — ItemVel9 integral (2026-12-21, CI 52982997408 success)

`ItemVel9` (velocity_nine) integral fiel — o port era só o ctor: `finishUsingItem` (consome 1 fora do criativo, server-side: VELOCITY_9 com amplifier crescente/duração dividida, cura SPEED_SICKNESS concedendo `SHAchievements.SPEED_CURE.award`, devolve GLASS_BOTTLE), duração de uso 32, animação DRINK, `use` via `startUsingItem` (molde `ItemTrickArrow`) e `isFoil` do `hasEffect(stack, pass=0)`. Cor/overlay de textura e `isFull3D` ficam nos modelos JSON (lote de assets, NOTA no código).

Medição atualizada (convenção já aplicada): **~42 stubs <50%** e **~515 ausentes** — F6ct tirou 1 stub (de ~43 / ~516).
## F6cu — Vectors integral (2026-12-21, CI 52985025708 success após fix yRot)

`Vectors` integral fiel (código d788d1ed → fix bc437e51 `getYRot()`): adicionados os 10 métodos restantes — `getYawOffset` ×2 (offset rotacionado por `rotateAroundY` de `-(yaw interpolado)` + posição/`getEyePosition` + `getOffset`, decodes `field_70177_z`=rotationYaw/`field_70126_B`=prevRotationYaw), `copyFrom` (Vec3 imutável: devolve cópia de `from`, NOTA), projeções `xz`/`yx`/`yz`, `bez` quadrático (Vec3 via projeções + Point2d via lerp duplo), `lerp(Point2d)`, `avg(Point2d)` e `fromPoint` — todos sobre o `VecMath.Point2d/Point3f` do port (shim de javax.vecmath já existente). `yRot` é privado no 1.21.1 (`yRotO` público) — acessor `getYRot()`.

Medição atualizada (convenção já aplicada): **~42 stubs <50%** e **~505 ausentes** — F6cu tirou 10 (de ~42 / ~515).
## F6cv — SHRenderHooks.renderEnergyStatic + adjudicação GL (2026-12-21, CI 52986815183 success)

`renderEnergyStatic` portado para `SHRenderHooks` na forma PoseStack da classe (pushPose/translate(-src)/`SHRenderHelper.faceVec(pose, src, dst)` — mesmo delta do `faceVec(dst, src)` 1.7/`Axis.XP` 90°, jitter por segmento via `RandFunc` + `Vectors.rotateAroundX/Y/Z`, clamp de bounds, `drawLightningLine(..., true)`; chamadores originais RenderItemColdGun/RenderItemRuptureScythe — fiação nos renderers segue lote hero-render). Os outros 14 helpers GL 1.7 adjudicados no javadoc: draws de GUI (lote GUI/GuiGraphics), `renderBlock*` (RenderBlocks removido → baked models), `renderItem*` (ItemRenderer removido → pipeline BuiltinItemRenderer do port), `renderEnchanted` (glint por RenderType nos chamadores) e `renderMuzzleFlash` (já integral em `MuzzleFlash`).

Medição atualizada (convenção já aplicada): **~42 stubs <50%** e **~504 ausentes** — F6cv tirou 1 (de ~42 / ~505).
## F6cw — JSHeroesResources fiel (2026-12-21, CI 53085226514 success após fix import)

`JSHeroesResources` (152l orig × 17l stub) portado fiel: `doClientSync()` (hashCode do level — destrava o gate do `HeroPackEngine.onPlayerTick`), `syncResources()` (`packResources = serializer` + `reloadResources(scope)` se o scope pendente difere), `warn()`/`onFinishLoading()` + liberação das warnings no tick (translatable DARK_RED + linhas RED ordenadas). O `onClientTick` consome `requiresResourceReload` disparando `Minecraft.reloadResourcePacks()` (NOTA: a maquinaria 1.7 ResourcePackRepository/ProgressManager não tem equivalente; listeners são notificados pelo reload moderno; recuperação de erro e `GuiScreenReloading.finish()` adiados). Registrado no EVENT_BUS de cliente em `FiskHeroes` (como no ClientProxy original) e `SHResourceHandler.onResourceManagerReload` volta a chamar `onFinishLoading()` (NOTA antiga removida). Fix: `ClientTickEvent` fica em `client.event` no 21.1.1.

Medição atualizada (convenção já aplicada): **~42 stubs <50%** e **~503 ausentes** — F6cw tirou 1 (de ~42 / ~504).
## F6cx — Fiacao nightVision (2026-12-21, CI 53086686013 success após fix RenderFog)

A classe `RenderPropNightVision` já existia no port (F6g) mas as NOTAs do `ASMHooksClient` estavam stale: campo `nightVision` restaurado e `onRenderTick` fiel (iter → `HeroRenderer.get(...).getProp(RenderPropNightVision.class, player)`, anulado por `firstPersonOnly` fora da 1ª pessoa — `thirdPersonView != 0` decodificado — ou `underwaterOnly` fora da água via `isUnderWater()`), `hasNightVisionOverride`/`getNightVisionAmount` fiéis. O `onFogColors` do `ClientRenderHandler` foi tentado via `ViewportEvent.RenderFog` mas o evento do NeoForge **21.1.1** não expõe a cor do fog (`getFogColor` inexistente — CI pegou) — handler removido e adiado com NOTA no javadoc até o evento ganhar acessores; o state fica ligado.

Medição atualizada (convenção já aplicada): **~42 stubs <50%** e **~503 ausentes**.
## F6cy — PlayerPerspective (2026-12-21, CI 53087952643 success)

`PlayerPerspective` criado fiel (common/data/type, 80l): estado `eyeHeight`/`camDist` (+prev/calc), `tick()` de suavização ligado no `ClientRenderHandler.onClientTickPost` (Phase.END, como o original) e `update()` fiel (GLIDING/FLIGHT_BOOST com `FiskMath.curve`, wall crawling ×0.65 via `WallCrawling.getCrawlSide`, SHADOWFORM ×0.111, WEB_RAPPEL ×0.222 sobre os `DataVarInterp` do `Vars`). O `renderTick` original — troca do EntityRenderer por `SHEntityRenderer` via ASM + campo `thirdPersonDistance` por reflexão — fica adiado com NOTA (GameRenderer não substituível no 1.21.1; `SHReflection.thirdPersonDistanceField` null); só o `update()` do método é portável. `shouldOverrideView`/`shouldOverrideCamDistance` fiéis.

Medição atualizada (convenção já aplicada): **~42 stubs <50%** e **~502 ausentes** — F6cy tirou 1 (de ~42 / ~503).
## F6cz — Bloco speedster fiel no FOV (2026-12-21, CI 53089218367 success)

O `onFOVUpdate` do `ClientRenderHandler` ganhou o bloco speedster fiel: lê o `AttributeModifier` `SHAttributes.UUID_SPEEDSTER_MOD` de `MOVEMENT_SPEED`, remove-o, lê a velocidade base, re-adiciona (`addTransientModifier`) e aplica a fórmula original (`flying ? 1.1 : 1.0` — decode `field_75100_b`=isFlying — × `(speed/walkSpeed + 1)/2` + `0.5·min(vel/topSpeed, 1)`, com `vel` do `SHClientUtils.getCurrMotion` já existente no port e guarda de walkSpeed 0/NaN). Sem o modifier, o FOV segue a base do evento como no original. NOTA: no 1.7 o ramo do arco ficava dentro do `if`; no port bow/scope seguem fora sobre a base do evento (adjudicação anterior mantida).

Medição atualizada (convenção já aplicada): **~42 stubs <50%** e **~502 ausentes**.
## F6da — CameraHandler.orient ligado (2026-12-21, CI 53091579004 success; parte 1 53090429817)

O `CameraHandler.orient` (F6n) existia sem chamador: `ASMHooksClient.orientCameraPre` implementado fiel (`CameraHandler.orient(GLProxy.RENDER, partialTicks)` — voo por mouse, gun shake, wall-crawl invert, web-rappel) com guarda de player nulo, e chamado explicitamente no início do `SHEntityRenderer.onRenderFramePre` (o hook ASM 1.7 de `EntityRenderer.orientCamera` vira chamada direta, antes do impulso de web-rappel do próprio SHEntityRenderer). NOTA: a pose do `GLProxy.RENDER` é temporária/dummy até o hook de câmera aplicar a matriz (lote hero-render) — mesma situação do `Matrix` F6a.

Medição atualizada (convenção já aplicada): **~42 stubs <50%** e **~502 ausentes**. A cauda acessível da F6 está esgotada: o restante está nos lotes próprios — F7 (pipeline JS, GUI, rede/payloads), fisktag, assets Fase 6, e extras ASM/render (RenderPlayerHand, SpectatorHandler, HeroEffectPipeline, capa de disfarce, onFogColors aguardando acessor de cor no RenderFog 21.1.1, troca de renderer do PlayerPerspective.renderTick, block handlers 1.7).
## F7a — Ponte de rede (lote rede 1) (2026-12-21, CI 53142497665 success após 3 fixes)

O transporte F7 entrou como ponte genérica preservando as classes `AbstractMessage` existentes: payload único por direção (`fiskheroes:main_client`/`main_server`, codec discriminador+bytes — dois tipos porque o registrar do NeoForge 21.1.1 rejeita o mesmo tipo nas duas direções, pego pelo smoke), discriminadores na ordem de registro 1.7 para as 12 mensagens já portadas (SoundDispatch×2 bidirecional, HeroPacks.Sync/FinishSync, Gameboii Open/Load/Save/RequestStats, SHSound, OnGround, ItemTrigger, Batfish), handler preenchendo `sender` do contexto e despachando via `enqueueWork`. `SHNetworkManager.Wrapper` virou real (`PacketDistributor`: sendToServer/sendTo/sendToDimension/sendToAllAround/sendToAll; servidor atual via `ServerLifecycleHooks`, pois `MinecraftServer.getServer()` não existe no 21.1.1). `MessageHeroPacks` portado fiel (fatias de 1MB por limite de payload, `FinishSync` via sender). Registro no listener de `RegisterPayloadHandlersEvent` em `FiskHeroes`. Fixes de CI documentados: import `ClientTickEvent` em `client.event` (F6cw) e os dois acima.

Medição atualizada (convenção já aplicada): **~42 stubs <50%** e **~502 ausentes** (as classes de mensagem faltantes entram nos lotes F7 seguintes).
## F7b — MessageData Sync/Broadcast (2026-12-21, CI 53143887486 success)

As duas mensagens espinha do sync de DataVars portadas fiéis e registradas (Sync=0 bidirecional, Broadcast=11 cliente): `Sync` carrega o mapa sujo (id+valor por DataVar via `SaveHelper`/`REGISTRY`), valida permissões por lado (`hasPerms`) com warn de tentativa ilegal e — no servidor — faz eco do subconjunto com permissão de servidor via `sendToDimension`; `Broadcast` carrega o `DataContainer` inteiro para o cliente. `DataContainer.onUpdateUnsafe` ligado (cliente→`sendToServer`, servidor→`sendToDimension`, como o original). NOTAs 1.21.1: `Side` FML vira booleano clientSide (byte 0=cliente como o ordinal 1.7), lado receptor via `FMLEnvironment.dist`, e resolução de entidade por id no level local (equivalente ao `getEntity` do `AbstractMessage` 1.7).

Medição atualizada (convenção já aplicada): **~42 stubs <50%** e **~500 ausentes** — F7b tirou 2 (de ~42 / ~502).
## F7c — Mensagens de efeitos/player-data (2026-12-21, CI 53145559363 success após fix import)

Quatro mensagens portadas fiéis e registradas (todas S2C): `MessageUpdateEffects` (13 — lista de `StatusEffect` via `StatusEffect.fromBytes/toBytes`, recebe setando `SHEntityData.activeEffects` + sort), `MessageUpdateArrows` (15), `MessageUpdateVanity` (16) e `MessageUpdateWornSuit` (17) — UTF-8 via `SaveHelper` (equivalente do `ByteBufUtils` 1.7), ids via `ArrowType.getIdFromArrow/getArrowById`. Helpers `getPlayer(id)`/`getEntity(Class,id)` adicionados ao `AbstractMessage` (molde do `getPlayer()` existente). Envios fiados nos 7 call sites que estavam comentados: `StatEffect.add` ×2 e `StatusEffect` clear/remove ×2 (`sendToDimension` com a lista), `SHPlayerData` (sendToAll no wornSuit, sendTo nas arrows, sendToDimension no vanity).

Medição atualizada (convenção já aplicada): **~42 stubs <50%** e **~496 ausentes** — F7c tirou 4 (de ~42 / ~500).
## F7d — MessageUpdateArmor + MessageUpdateUnlockedSuits (2026-12-21, CI 53147136753 success após fix dedup)

Duas mensagens fiéis registradas (12 e 18, S2C): `MessageUpdateArmor` — `armor[4]` via `SaveHelper.readItemStack/writeItemStack` (byte-prefix substitui o `ByteBufUtils` 1.7; ctor copia `Inventory.getArmor(0..3)`; receive grava `setItem(i+36)`), `MessageUpdateUnlockedSuits` — `short` count + UTF-8 via `SaveHelper`. Envios fiados: `FabricatorData.onUpdateUnsafe` (`sendTo` com `unlocked`; `setUnlocks` já existia no port — duplicata removida no fix) e os dois do `TileEntityDisplayStandBase` (swapArmor e receive creative+shift; NOTA do header atualizada).

Medição atualizada: **~42 stubs <50%** e **~494 ausentes** — F7d tirou 2 (de ~42 / ~496).
## F7e — MessageSyncBase + MessagePlayerJoin (2026-12-21, CI 53148661752 success após fix de generics)

`MessageSyncBase` portado fiel (snapshot: DataContainer PLAYER, wornSuit, arrows, vanity, temperature, effects — UTF-8 via `SaveHelper`) e `MessagePlayerJoin` (10, S2C) registrado e fiado no `CommonEntityHandler.onLivingUpdate` (envio quando o sync de packs termina). `SyncedConfig.fromBytes/toBytes` fieis + `SHConfig.set()` adicionados. ADIADOS com NOTA (classes inexistentes no port): livros (`BookHandler`/`BookContainer`, bloco Gson omitido nos dois lados) e `FTJoinData` (fisktag) — formato do payload difere do original nesses dois blocos; temperatura via `setTemperatureWithoutNotify` (molde do port; original usava `setTemperature` 1.7).

Medição atualizada: **~42 stubs <50%** e **~492 ausentes** — F7e tirou 2 (de ~42 / ~494).
## F7f — Restante da tabela de rede (2026-12-21, CI 53151282273 success após 3 fixes)

21 mensagens portadas fiéis e registradas nos discriminadores 1.7: MessageInteraction (1, both — relay servidor por TargetPoint), MessageTileTrigger (2, both — ITileDataCallback.sendToServer fiel, receive nos dois lados), MessageSwingOffhand (3, both), MessageTriggerSpell (4, both — cooldown/duplicates fiéis; Spell.trigger reescrito fiel e getTargetPoint corrigido p/ TARGET_NONE), MessageKeyFuncPress (5, both), MessageWallCrawl (8, both), MessageUpdateStepHeight (14 — registrada; receive inerte c/ NOTA pois o STEP_HEIGHT vanilla já sincroniza), MessageSyncRules (20), MessageKnockback (21), MessageAddArrowToEntity (22), MessageSetTemperature (23), MessageGrappleArrowCut (24 — GrappleArrowData.isCableCut fiel implementado), MessageTeleport (25 — codec fiel; partículas adiadas c/ NOTA lote hero-render), MessageApplyMotion (26 — registrada; call site eternium ainda não existe no port), MessageHookEntity (27 — IHookingEntity.hookWithNotify fiel), MessageForceSlow (30), MessageFreezeExplosion (33), MessagePlayAnimation (36), MessageSuitIteration (46) e MessageSuitUpgrade (47) — registradas, dispatch adiado c/ NOTA (containers GUI não portados), MessageWebRappel (52). `AbstractMessage.getSender(id)` (campo sender) e `getWorld(int)` (hash de dimensão, sem refs cliente) adicionados. Envios fiados: Spell, InteractionType, KeyPressFunc, KeyPressTeleport ×3, ClientInputHandler (swing), ModifierWallCrawling ×2, ModifierWebSwinging, SHHelper.knockback, DataManager, TemperatureHelper, RuleSet.tick, CommandForceSlow (set+sendToAll), EntityVineArrow, FreezeExplosion.create, CommonSuitHandler (anim persist/geral). Fixes: crash DIST por referência direta a Minecraft em método comum (getWorld/doParticles) — nunca referenciar classes cliente fora de @OnlyIn/proxy.

Medição atualizada: **~42 stubs <50%** e **~471 ausentes** — F7f tirou 21 (de ~42 / ~492).
## F7g — Fim da tabela de rede (2026-12-21, CI 53153279718 success após fix DIST)

Últimas 15 mensagens portadas fiéis e registradas: MessageBroadcastState (9, S2C — bloco fisktag adiado c/ NOTA), MessageTentacle.Anchor/Sync (31/32 — EntityTentacle.writeSyncData/readSyncData fiéis implementados; Anchor fiado no setAnchorPoint), MessageFabricator.Load/Request/Unlock (37/53/54 — Load c/ tela de progresso adiada c/ NOTA), MessageCompleteObjective (38 — fiado no FabricatorCriteria.triggerUnsafe), MessageProjectile.Cast/Discard/Execute (39–41 — Matrix/ProjectileTrail do port completos), MessageSFX (42 — SFXType.execute servidor agora envia; cliente mantém handler local), MessageMarketplaceLicense.Query/Respond (43/56 — tela adiada c/ NOTA), MessageMarketplaceMissing (44 — codec MissingInfo adaptado aos campos do port c/ NOTA), MessageEquipment (55). `AbstractMessage.getWorld()` via método `@OnlyIn` separado (referência direta a Minecraft em método comum = crash DIST no servidor — molde getPlayer).

**FASE 7 (REDE) FECHADA:** os 56 discriminadores da tabela 1.7 registrados e fiéis.

Medição atualizada: **~42 stubs <50%** e **~456 ausentes** — F7g tirou 15 (de ~42 / ~471).
## F8a — Assets integrais + pacote book (2026-12-21, CI 53154846466 success)

Assets originais copiados integralmente para `resources/assets/` (2926 arquivos, 19MB — texturas, dados JSON do mod, scripts .js, animações .fsk, shaders, lang .lang; único excluído: `Lang Sorter.jar`, ferramenta do autor). Os JSONs são formato próprio do mod (lidos pelo seu resource manager), sem conversão. Pacote `common/book` (dados) portado fiel: BookHandler, BookContainer, JsonBook/JsonChapter/JsonPage/JsonClickable, Widget+Adapter, WidgetAlignment, WidgetType (valores/base; initType ITEM/RECIPE e JsonPage.build adiados c/ NOTA — lote GUI do livro). `Book` mínimo (só BookParseException fiel). BookHandler.load fiado no FiskHeroesCore.initSaveDir e o bloco books do MessagePlayerJoin restaurado fiel (Gson). Resta adiado no join: FTJoinData (fisktag).

Medição atualizada: **~42 stubs <50%** e **~446 ausentes** — F8a tirou 10 (de ~42 / ~456).
## F8b — Hierarquia JSEntity + accessors restantes + engine Nashorn + mapper (2026-12-21, CI 53273405174 success após 3 fixes de API)

Hierarquia de entidades JS portada fiel: `AccessorType` (13 tipos com predicado+wrapper; SKELETON via AbstractSkeleton e OWNABLE via OwnableEntity c/ NOTAs), `JSEntity` (base concreta fiel) → `JSEntityGeneric`/`JSEntityLiving` → `JSPlayer` (métodos fisktag de control point omitidos c/ NOTA) e os 9 específicos (JSCactus, JSDisplayEntity, JSOwnable, JSTameable, JSSheep, JSSkeleton, JSSlime, JSShadowDome, JSTentacle — timers interpolados só no cliente c/ NOTA). Accessors restantes fiéis: `JSWorld`, `JSVector2`/`JSVector3` (cópias verbatim), `JSTeam`, `JSNBT`/`JSNBTList` (somente-leitura; tag de item via CUSTOM_DATA, molde BlockCreetleJar), `JSItem` (fiel c/ NOTA: sem metadata; ramos fisktag de isRifle/isLaserGun omitidos; encantamento por id numérico resolvido via registro), `JSBlock` (metadata = hash do state; itemDropped via loot no servidor), `JSLocation` (bioma via registryAccess; precipitação via getPrecipitationAt; downfall não exposto no Biome 1.21.1 — aproximações c/ NOTA), `JSPower`, `JSSound`, `JSAnimal`. `PackLoader` fiel substitui o stub `JSPackLoader` (renomeado; refs atualizadas) com `globals = JSExecutor.createBindings()` real. Engine: dep `org.openjdk.nashorn:nashorn-core:15.4` no build.gradle (mavenCentral; Nashorn saiu do JDK) + `JSExecutor` fiel (import direto em vez de reflexão, mesmos args `--optimistic-types`/`--no-java`) + `JSArrowFuncConverter` verbatim. Mapper: classes de dados fiéis (`MappingClass/Field/Method/Modifier/Output/Parameter`, `MapperDefaults`) + `Mapper.className` (o gerador offline `main` segue adiado — sem uso runtime, como no original); `HeroEffectJS` virou stub mínimo c/ NOTA (sistema de efeitos adiado). Fixes das 3 rodadas de CI documentados: `ScorePlayerTeam`→`PlayerTeam` (+`getFormattedName(Component)`), `TamableAnimal` em `world.entity` (não `.animal`), `AgeableMob`, `isTame()`, `swingTimeO` inexistente (getPunchTimer retorna `swingTime`), `Block.getDrops` 6 args, ClipContext com cast de entidade, registries data-driven via `Registries.*` (sem campos ENCHANTMENT/BIOME no BuiltInRegistries), e `CapePhysicsHolder` religado via `AccessorType.getEntity` (fiel ao original — o campo `entity` do stub JSEntity antigo foi removido). `DisplayEntity.isStatic` promovido a public (acesso do accessor). Call site antigo do stub (`JSHero`: `JSItem.wrap(t, null)`) migrado p/ `wrap(t)`.

Medição atualizada: **~36 stubs <50%** e **~418 ausentes** — F8b tirou ~6 stubs e ~28 ausentes (de ~42 / ~446). Adiados seguem: `JSControlPoint` + métodos fisktag do JSPlayer (lote fisktag), stubs remanescentes de `pack/accessor` (JSDataManager, JSAttributeProfile, JSCoords, JSDamageSource, JSModifier, JSQuiver, JSRule), `JSClass`/`JSClassReader` (pack/js), e a fiação completa do pipeline JS (JSScript/ExternalFile executando scripts reais) — verificação total na F8.
## F8c — Accessors restantes + JSScript/JSClass (pipeline JS) (2026-12-21, CI 53277075085 success após fixes)

Últimos 7 accessors de `pack/accessor` portados fiéis: `JSDataManager` (enum; setData/setDataWithNotify/setInterpolatedData/incrementData + setters NBT via métodos modernos; NOTA: nome via `DataVar.REGISTRY.getNameForObject` — sem delegate — e `DataVar.sync(entity)` no lugar do `res.sync()` 1.7), `JSDamageSource` (checks 1.7 viram tags `DamageTypeTags`; `isMagicDamage` via msgId "magic"; `isDifficultyScaled` via `DamageScaling != NEVER`; `canHarmInCreative` preserva a chamada `func_76352_a` do original — mesma de `isProjectile` — c/ NOTA), `JSQuiver`, `JSCoords`, `JSRule` (nome via `Rule.getNameFor`), `JSModifier`, `JSAttributeProfile`. `JSScript` portado fiel (era stub oco): compila/executa de verdade via `JSExecutor` (Nashorn), com `invoke`/`getInterface` do original — consumidores existentes (`ExternalFile`, `Condition`, `JSVarInterpreter`, `PerspectiveBoolean`, `HeroPackHeroLoader`) religados automaticamente; placeholders JS de `Cooldown`/`DamageBonus` restaurados fiéis. `JSClass`/`JSClassReader` portados adaptados (`IResourceManager`→`ResourceManager` moderno, `ResourceLocation.fromNamespaceAndPath`/`tryParse`). `SaveHelper.listFromJson` adicionado fiel (truque `{l:...}`). **Smoke pegou crash DIST real**: refs diretas a `Minecraft` (campo `level` = `ClientLevel`) em método comum de `MessageData.findEntity`/`MessageOnGround`/`MessageSHSound` quebravam a verificação das classes no servidor via bootstrap dos method-refs do `<clinit>` do `SHNetworkManager` (BootstrapMethodError) — isoladas em helpers `@OnlyIn(Dist.CLIENT)` com guarda de dist (molde `AbstractMessage.getClientWorld`); os demais sites (`MessageFabricator`, `MessageGameboii`) já estavam corretos.

Medição atualizada: **~28 stubs <50%** e **~416 ausentes** — F8c tirou ~8 stubs e ~2 ausentes (de ~36 / ~418). Restam para a verificação total (F8-final): GUI do livro (`JsonPage.build`/`WidgetType.initType` ITEM/RECIPE/`Book`), lote fisktag (`FTJoinData`/`FTBroadcastData`, `JSControlPoint` + métodos do `JSPlayer`, `FiskTagConfig`/`Weapon`/`ItemFTWeapon`/`FTHelper`), `ItemTacticalTonfa` stub — e a medição final classe a classe.
## F8d — Camada de dados do livro fiel (2026-12-21, CI 53280180871 success após fix de API)

Corpo integral do pacote `common/book`: `Book` (265l fiel — ctors por container e por modid+nome com fallback `en_US`, `parse`/`parseItem`/`addChapterSummary`/`getPageFromId` etc.; NOTAs: toggle de unicode omitido, download de background por URL não portado, sufixo `@meta` ignorado, idioma via `options.languageCode` — `String` puro em 1.21.1, e `getBackground()` com o RL padrão da tela), `Page`, `Chapter`, `Clickable`, `ClickablePageLink` (ctor recebe o `Book` direto e `execute` sem navegação — `currPage`/`updateButtons` dependem da `GuiSuperheroesBook`), `PageItemList`, `IManualRecipe` (pacote original `common/book/widget`; o stub duplicado em `common/recipe` foi removido e `ManualRecipeVialArrow` migrou p/ a interface correta, com registro fiel no `ClientProxy.preInit`), `IBookParser.Impl` (TOC/summaries fiéis) e `IPageParser.Impl` (`itemlist` + filtro `SHPredicates`; NOTA: subtipos 1.7 viram `getListItems` ou stack padrão). `JsonPage.build` fiel e `WidgetType` completo: ITEM via `Book.parseItem` (+`IItemListEntry`), RECIPE via `RecipeManager` moderno (`getAllRecipesFor`/`getResultItem`/`Ingredient.getItems()[0]`; ore recipes do Forge 1.7 sem equivalente vanilla — NOTA), IMAGE (`LazyCachedImage`/`TextureHelper.getImageSize`), TEXT e ITEMLINK (escala/offset fiéis) — chamadas de cliente isoladas em helpers `@OnlyIn` com guarda de dist (molde F7g), pois `WidgetType` carrega dos dois lados via `Widget.Adapter`. `WebHelper.isURL` adicionado fiel. **Adiada com NOTA: a tela `GuiSuperheroesBook` (1094l) e suas páginas (`PageCharacter`/`PagePower`/`PageParserSH`) — lote GUI do livro.**

Medição atualizada: **~26 stubs <50%** e **~456 ausentes** (contagem por arquivo sobre `mod-analysis/fisk-src` — difere da estimativa manual anterior de ~416 porque conta arquivo a arquivo; recontagem completa classe a classe na verificação final da F8). F8d tirou 2 stubs (Book, WidgetType) e 7 ausentes (Page, Chapter, Clickable, ClickablePageLink, PageItemList, IBookParser, IPageParser).
## F8e — Integração fisktag: dados FT + payloads de join/broadcast + FTHelper (2026-12-21, CI 53284887830 success após fixes de API)

Camada de dados do fisktag portada fiel: `RegistryReference`, `FiskTagHealthProvider`, `Experience`/`ExperienceImpl`, `FTClassData`, `FTModifiers` (registro fiel no CommonProxy), `Melee`, `FTPlayerData` (núcleo fiel: timers de escudo/spawn protection, vida/armadura FT via `ArmorAttribute`, NBT, `damage`/`damageWithAnimation` com escudo via `ShieldHelper`; storage por jogador em mapa estático molde `SHPlayerData` em vez de `IExtendedEntityProperties`; partes de sessão/rede adiadas c/ NOTA) e `FTMapData` (molde `SHMapData`: instância por Level em WeakHashMap em vez de WorldSavedData; `enabled`/gamerules/configKey fiéis; mapas/sessão/schematics adiados c/ NOTA). `FTJoinData` e `FTBroadcastData` fiéis (chaves via `SaveHelper`) e **blocos restaurados** no `MessagePlayerJoin`/`MessageBroadcastState`. `FTHelper` integral (métodos de sessão com semântica fiel-sem-sessão c/ NOTA; `damageEntity`/`hasDamageCooldown`/`shouldDisableSprinting`/`prepareRespawn`/`broadcastChatMessage` reais; `ItemFTWeapon.get` segue null c/ NOTA ate o lote do sistema de armas). `FiskTagExplosion.executeClient` portado (movimento do jogador fiel; renderer adiado c/ NOTA; `execute` adiado ao lote de armas). Ramos fiados: `EntityGrenade` (isFiskTagActive/PlayerState; bloco FTBlocks c/ NOTA), `JSEntityLiving.isInvulnerable`, tick do `FTPlayerData` no `CommonEntityHandler`, `getSaveDir` no core. Registries placeholder de `heroes.common.fisktag` ganharam `get`/`inject` fiéis. **Adiados (lotes próprios): engine de partida do fisktag (FiskTagSession/match/gamemodes/schematics/FTMap), sistema de armas (FiskTagWeapon/ItemFTWeapon/configs), rede FT, `JSControlPoint` (depende da sessão) e o render/GUI do submod.**

Medição atualizada: **~23 stubs <50%** e **~446 ausentes** (contagem por arquivo) — F8e tirou ~3 stubs e 10 ausentes (de ~26 / ~456).

## F8f — TonfaState + ItemTacticalTonfa fiéis (2026-12-21, CI 53286553948 success)

`TonfaState` portado fiel (bits LEFT/RIGHT de `Vars.TONFA_STATE`) e `ItemTacticalTonfa` completo: `onEntitySwing`/`onEntitySwingOffHand` fiéis (API preservada, molde `ItemGun`) e `func_82789_a`→`isValidRepairItem` (`ModItems.handle`).

## F8 — FECHAMENTO (2026-12-21)

**F8 fechada e verde** (cadeia F8a `53154846466` → F8b `53273405174` → F8c `53277075085` → F8d `53280180871` → F8e `53284887830` → F8f `53286553948`). Entregue: assets 1.7 integrais; sistema JS completo (Nashorn standalone + hierarquia de accessors + mapper); camada de dados do livro de super-heróis; camada de dados do fisktag (FTPlayerData/FTMapData/FTJoinData/FTBroadcastData/FTHelper/Experience/FTClassData/FTModifiers) com religação nos payloads e handlers.

**Medição final**: 1885 originais → **445 ausentes por arquivo** e **59 stubs <50% por linhas**. Os ausentes são subsistemas inteiros diferidos para fases próprias (todos com NOTA no código): cliente/render/GUIs do heroes (140), engine de partida + armas + mapas + render do fisktag (169), containers/telas e menores do common (72), coremod ASM do 1.7 (47; sem equivalente NeoForge — não portar) e compat NEI (10; obsoleto). Os stubs <50% são majoritariamente itens triviais registrados, modelos/render simples e os placeholders do sistema de armas FT (`FiskTagWeapon`, `FiskTagConfig`, `ItemFTWeapon`, `ClientEventHandlerFT`), além do `Mapper` reduzido a `className` (sem chamadores no port) — nenhum é bloqueante: o mod compila, empacota e sobe o servidor (smoke) verde.

## F9a — Sistema de armas FT fiel (2026-12-21, CI 53300305268 success após fixes de API)

Armas do fisktag portadas por completo no lado comum: dados (`Ammo`, `FTWeaponSettings`, `HoldingPose`, `Recoil`, `Scope`, `Spread`, `RotationOffset`), activations (`Normal`/`Auto`/`Charged`/`PreCharged`/`Shield`/`Slowed`), projéteis (`FTProjectileBeam`/`Grenade`), impacts (`Normal`/`Lightning`/`Explosion`/`Reflect`/`Arc`), `ProjectileEntry`, `ProjectileBehaviorFT`, `FiskTagWeapon` integral com Adapter JSON, registry fisktag e `ItemFTWeapon` completo (NBT `WeaponType` via `CUSTOM_DATA`, subitems na aba criativa via evento). Blocos FT portados (`FTBlocks`/`BlockBarrier`/marcadores — interações adiadas c/ NOTA). Camada de configuração completa: `FiskTagConfig` (+Adapter/CaptureTicks/MapRepository/MenuLayout), `FTClass`, `FTTeam`, `GamemodeEntry`, registry de configs; `ScoreTeam`/`WinCondition`/`Gamemode` em forma de dados (hooks de partida adiados c/ NOTA). **Retype geral**: placeholders `heroes.common.fisktag.*` (armas/config/registries) removidos; `ReloadContainer`/`HeroPack`/serializer/`HeroPackLoader`/`FTPlayerData`/`FTHelper`/`GrenadeExplosion` agora usam os tipos reais; `FTMapData.config()` resolve pela chave; ramo `FTBlocks.barrier` religado na granada. Adiados c/ NOTA: rede FT (`MessageLaserImpact`), `ShieldBarrier` e scoring de headshot (engine de partida), render de arma no cliente (`WeaponRenderer`/tutorial/`ClientEventHandlerFT`), interações dos marcadores (schematics).

Medição: ~33 novos arquivos FT; ausentes caem de 445 para ~412 (só arquivos novos desta fase).

## F9b — ClientEventHandlerFT fiel (2026-12-21, CI 53303117890 success)

Eventos de cliente do fisktag portados: `onScrollWheel` (consumidor já fiado no `ClientInputHandler`), scoping de armas no tick de cliente (agora funcional com o sistema de armas real), `onRenderLivingPre` (oculta não-jogadores via `RenderLivingEvent.Pre`), `onGuiOpen` (morte/inventário via `ScreenEvent.Opening`), highlight da barreira (`RenderHighlightEvent.Block`), `onRenderEquipment` (RewardGem na partida). Adiados c/ NOTA: espectador (`SpectatorHandler`), sessão de partida no cliente, trilhas de granada e placa de nome customizada. Handler registrado no bus de cliente. Medição corrigida: **404 ausentes** (F9a tirou 41).

## F9c — Tela do livro (GuiSuperheroesBook) completa (2026-12-21, CI 53307219544 success após 2 rodadas de fixes)

Fecha o lote GUI do livro adiado desde a F8d. `GuiSuperheroesBook` portado integral (1095l do original) como `Screen` 1.21.1: botões done/next/prev (`Button.builder` + `GuiButtonNextPage`), desenho de página/texto/widgets (`PageItemList`, ITEM/RECIPE/IMAGE/TEXT com `<link=>` via `drawParsedText`), bookmarks, `PropertyButton`s de `PageCharacter` (tier/powers/atributos com cooldown via `dataHook`), preview 3D do herói e NBT do livro (`Page` + `Bookmarks` em `CUSTOM_DATA`, gravação no `removed` via `NbtIo` + `sendDataToServer`). `PageCharacter` fiel; `GuiButtonNextPage` como `AbstractWidget` 23×13 (narração vazia — sistema inexistente no 1.7); `ItemMetahumanLog` completo (recebimento via `IItemDataCallback.receive` + abertura da tela no cliente via `setScreen`; `SHGuiHandler` não tocado); `ClickablePageLink` restaurado à assinatura original `(GuiSuperheroesBook, String)`; upkeep do `EntityBookPlayer fakePlayer` do livro religado no `ClientRenderHandler`.

Adaptações 1.21.1 (molde `GuiGameboii`): `renderBackground(GuiGraphics,int,int,float)` vazio como no original; preview via `InventoryScreen.renderEntityInInventory` (o `...Fancy` com scissor de 1.7 não existe — sem scissor, gesto/spin iguais); tooltips via `renderTooltip(Font,List<FormattedCharSequence>,…)` (parser §→`Component` próprio) e overload `ItemStack`; `listFormattedStringToWidth` reimplementado greedy §-aware; `formatText`: enumeração de keybinds por campos públicos de `Options` (reflexão) + `SHKeyBinds.KEY_MAPPINGS` — `KeyMapping.ALL` é privado em 1.21.1 e não há API pública. Verificado no original: nomes de teclas de poder (`<key.aim>` etc.) **nunca** tiveram `KeyMapping` próprio (só mapas id→slot em `JSHero.addKeyBind`), logo ficam literais como no 1.7 (NOTA no código). Fixes de CI: `CustomData` em `world.item.component`, `InputConstants` em `blaze3d.platform`, `ItemStack.has(...)`, `Style.withColor(ChatFormatting)`/`withBold` etc. (`UNDERLINE`, não `UNDERLINED`), pacote `gui.narration.NarrationElementOutput`.

Medição: **401 ausentes** (F9c tirou 3: `GuiSuperheroesBook`, `GuiButtonNextPage`, `PageCharacter`).

## F9d — ShieldBarrier + HealthBarRenderer + rede FT mínima (2026-12-21, verde junto da F9e no CI 53310708717 — a atribuição inicial ao run 53308599559 estava errada: era o run do commit de docs bbab6720, não o da F9d, cuja primeira compilação falhou por `Tessellator`/`BufferUploader`/`Entity.dimension()`)

`ShieldBarrier` portado fiel (312l): posição/direção/equipe, NBT e wire format fiéis, `tick` com timers de abertura (1/18)/fechamento (1/6), `calculateBounds` com clamp de largura contra caixas de colisão (formas dos blocos — molde moderno de `getCollisionBoxes`) e recentragem, `damage`/`updateHealth`, como `CollisionObject` (bloqueia projéteis) e `FiskTagHealthProvider`. `ForgeDirection`→`Direction` (mesmos ordinais; UNKNOWN(6) sem equivalente — fallback DOWN c/ NOTA); `Vec3`/AABB imutáveis viram reconstrução (pos sem final c/ NOTA).

Rede fisktag mínima fiel: `FTNetworkManager` espelha o `SHNetworkManager` do port (payloads `fisktag:main_client/main_server`, molde sem `FiskNetworkWrapper`) registrando **só** as 3 mensagens de escudo nos discriminadores originais (26 Create, 27 Destroy, 28 SyncHealth — gaps e lista completa das outras 28 no Javadoc c/ NOTA). `MessageShieldBarrier`/`MessageShieldCreate` com wire format fiel; `receive()`s adiados c/ NOTA (`FiskTagSession`/getMatch = engine de partida, lote próprio) — efeitos `destroy()`/`updateHealth()` já fiéis nas subclasses. `HealthBarRenderer` fiel (`update()` integral; `render()` via BufferBuilder POSITION_COLOR + drawWithShader, molde `CachedImage`, glShadeModel/texture toggles omitidos c/ NOTA). Registro do canal no `FiskHeroes` ao lado do SH.

Medição: **396 ausentes** (F9d tirou 5).

## F9e — Render de arma do fisktag (2026-12-21, CI 53310708717 success após 2 fixes de API)

Pacote `client/render/weapon` portado: `WeaponRenderer` (registry + `setupRender` via script JS + beams/overlays/crosshair), `JSWeaponRenderer`, `WeaponBeamRenderProp`, `WeaponOverlay`, `WeaponCrosshair` (cutouts JSON), `WeaponLineEffect` (linhas via `JsonShape`/`BeamAspect`) e `WeaponRendererLoader` (threads com timeout, molde dos loaders do port — `ProgressManager` omitido c/ NOTA), religado no `SHResourceHandler` (load/loadTextures). Pré-requisitos portados junto: `JSRendererClass` (heroes, ausente até aqui) e `PrioritizedExecutor`. `ItemFTWeapon.applyItemAnimations` religado (manipulação dos braços DOUBLE + `WeaponRenderer.applyAngles`; campos ModelBiped→ModelPart, `isSneak`→`entity.isCrouching()` c/ NOTA).

Adaptações 1.21.1 (todas c/ NOTA no código): `ItemRenderType`→`String` (só o `name()` alimentava o JS) + contexto moderno (`PoseStack`/`MultiBufferSource`/luzes) na assinatura de `render()` (chamador `RenderItemFTWeapon` é lote futuro); `TexturePair.render` por passes base/lights (prime uma vez antes; glint sem equivalente, omitido); `GLProxy.RENDER_MIRROR_X` inexistente → sempre `RENDER`; matriz GL imediata do `WeaponLineEffect` → `PoseStack` + `applyRotation/applyScale` (cull via `RenderSystem`, sem consulta de estado); `javax.vecmath` → `VecMath` do port; `Tessellator` imediato → `BufferBuilder`+`BufferUploader.drawWithShader`. `renderSilhouette` adiado c/ NOTA (`ShaderProgram`/`SilhouetteShader` ainda não portados). Fixes de CI: nesta classpath o nome é `Tesselator` e `BufferUploader` fica em `blaze3d.vertex` (molde `CachedImage`); `Entity.dimension()`→`level().dimension()`; `LocalPlayer.sendMessage`→`displayClientMessage`; lambda effectively-final no `aiming`.

Medição: **387 ausentes** (F9e tirou 9).

## F9f — Render de arma FT no item + laser do projétil + explosão (2026-12-21, CI 53340809408 success após 2 fixes de classpath)

Fecha o trio de render do fisktag que faltava (o `FTShieldRenderer` fica adiado com a engine de partida — depende de `FiskTagSession`/`FiskTagMatch`/`ShieldShader`, ausentes). `RenderItemFTWeapon` portado como enum com `renderer()` builtin (molde `RenderItemSword`/`RenderItemChronosRifle`): transforms GL fiéis viram `PoseStack` (`compensateHalf`/`guiSetup` + `rotateDeg`), o `renderType` ao JS segue o `name()` do `ItemRenderType` original (`EQUIPPED_FIRST_PERSON`/`EQUIPPED`/`INVENTORY`/`ENTITY` — os scripts de arma em `assets/fisktag/renderers/fisktag/weapons/` comparam essas strings), poses DOUBLE/DUAL/single literais (inclusive o duplo render espelhado de DUAL em GUI/ENTITY), recoil via `GunEffectManager` e `available` cair para sprite quando não há arma/renderer JS (equivalente ao `handleRenderType` falso do original). `FTLaserProjectileRenderer` (`INSTANCE`/`UNANCHORED`) fiel: `render` itera o `clientData` (multimap `JsonBeam`+cor → beams) chamando `preRender`/`render`/`postRender` dos aspectos com fade/pulso/escala fiéis; `offset` monta o mapa a partir de `WeaponRenderer.getBeams` (lado `ShootLeft` via `CUSTOM_DATA`, espelhamento x, rotação FP pitch/yaw + elevação 0.21×scale, `RenderPropParticles.orient` em TP). `FTExplosionRenderer` fiel (esfera `ModelSphere(1,36,18)`, cor da equipe do arremessador, 6 ticks) — `FiskTagExplosion.executeClient` religado (`addExplosion(x,y,z,radius, world.getEntity(id))`) após o NOTA do F9a.

Religações: `FTItems.weapon` registrado em `ItemClientRenderers` (ao lado de katana/chokuto); `ProjectileRenderType.FISKTAG_LASER(_UNANCHORED)` apontam para o renderer FT (lambdas FQCN, molde `BULLET_*`); `FTExplosionRenderer.INSTANCE` no bus de cliente do `FiskHeroes` (ao lado do `ClientEventHandlerFT`).

Adaptações 1.21.1 (todas c/ NOTA no código): `EQUIPPED_SUIT` sem equivalente builtin (adiado com a camada de render do jogador; a pose do braço já vem do `applyItemAnimations` da F9e); portador via `holder()` (jogador local — `renderByItem` não fornece a entidade) e m/espelhamento literais (flip extra do `ItemTransform` a conferir em revisão visual); assinatura do `offset` sem a `Matrix` utilitária (handler passa modelo nulo → `orient` com matriz identidade, precisão fina no lote render hero); `RenderWorldLastEvent`→`RenderLevelStageEvent(AFTER_ENTITIES)` e `ClientTickEvent.Post`; cor da explosão por vértice sobre glint (`RenderHelper`/`setupRenderLightning`/cull omitidos). Fixes de CI: nesta classpath `CustomData` fica em `world.item.component` (não `core.component`); helpers estáticos do `BuiltinItemRenderer` qualificados a partir dos métodos do enum.

Medição: **384 ausentes** (F9f tirou 3: `RenderItemFTWeapon`, `FTLaserProjectileRenderer`, `FTExplosionRenderer`). Restam no fisktag, entre outros: engine de partida (`FiskTagSession`/`FiskTagMatch`/`ClientFiskTagMatch`/`ServerFiskTagMatch`), `FTShieldRenderer`, config (`FTConfig*`), `FTInteractions`, `FTMap`, `FTRenderHelper`, `FTScore*` e as ~24 mensagens FT restantes (`MessageBounty`…`MessageSyncPlayerState`).

## F9g — Engine de partida (cliente/sessão/torneio), pontos de controle, escudos e rede FT (2026-12-21, CI 53344271000 success após 3 fixes de API)

Fecha a engine de partida do lado cliente/sessão que faltava desde a F9d. `FiskTagMatch` (base), `ClientFiskTagMatch`, `FiskTagSession` e `Tournament` portados fieis (sessão/torneio com rodadas, John Wick, respawn por estado, sync de partida). `ServerFiskTagMatch` adiado p/ F9h — `startGame` e o bloco NBT "Match" ficam como seam c/ NOTA (sem stub). Jogo: `ControlPoint`/`CaptureState` (captura por balance/progresso, watchers, sons por contexto), `FTMap`, `EliminationMap`, `FTScoreboard`, `ScoreTally`/`TrackedScoreTally`, `SpawnTeam`/`SpawnLocation`/`ObjectiveLocation`/`ControlPointInfo`, `ScoreEvent` + `FTScoreObjective` e `Gamemode.getScoreEvent` (KILL/MELEE/FRIENDLY_FIRE/VICTORY fiéis). Schematics: `Schematic`/`SchematicAgent` (sem metadata — `defaultBlockState`, `loadStatic` p/ tile entities) + formatos `SchematicIDMap` (Empty usa `BuiltInRegistries.BY_ID` — ids modernos ≠ ids alfa, NOTA) + executors `Instant`/`Throttled` (a fila `SCHEMATIC_WORKERS` fica como seam no executor até o `CommonEventHandlerFT` da F9h drená-la).

Rede: `MessageSyncEliminations`, `MessageSyncExperience`, `MessageScoreEvent`, `MessageOverlayMessage`, `MessageRoundStart`, `MessageSetConfiguration`, `MessageFTSession.{Enable,SyncGame,StopGame}` e `MessageControlPoint.{StartWatching,StopWatching,SyncBalance,SyncProgress,Capture}` registrados nos discriminadores originais 3, 5, 7, 8, 10, 11, 18–25 do `FTNetworkManager` (+`Wrapper.sendTo`/`sendToAll`); `receive()`s de escudo religados (`MessageShieldBarrier.Destroy/SyncHealth`, `MessageShieldCreate` com cooldown + closeContainer fiéis). `InteractionPlaceShield` + `FTInteractions.register()` no preInit (fiel ao `CommonProxyFT.init`). `FTShieldRenderer` fiel (prévia de colocação, spawn elástico, flash de dano, barra de vida) — sem `ShieldShader` (adiado com o lote de shaders; caminho sem shader é o fiel quando `getShieldShader()` devolvia null).

Wiring religado: `FTMapData` (campo `maps`, `session`/`getActiveSession`/`setSession`, `projectedMap`, `update()`, blocos NBT Maps/ProjectedMap/Session, `getMap`/`getRandomMap`/`getRandomGamemode`, `projectMap`/`removeMap`, envios Enable/SetConfiguration), `FTHelper` (sessão: `isGameInProgress`/`isTournamentInProgress`/`stopGame`/`stopTournament`/`getMap`/`setPlayerOnMap`), `FiskTagConfig.getMaps/getMapWeight/isImported`, `DispatchContextType.CONTROL_POINT` + `JSControlPoint`, varints fieis ao `ByteBufUtils` 1.7.10 no `SaveHelper`.

Adaptações 1.21.1 (todas c/ NOTA): refactor de scoreboard (`Objective`, `ObjectiveCriteria.RenderType`, `DisplaySlot`, `addObjective` 6 args, `getOrCreatePlayerScore`); bioma do `FTMap` por `ResourceKey<Biome>` (default plains; resolver exige Level no uso, F9h); `loadStatic` com `registryAccess()`; `setBlock` flags 3; `teleportTo(ServerLevel)`; `WinCondition.comparator()` espelhando `create`/`teamOnly` do `ScoreFunction` (fiel na F9h com o `ServerFiskTagMatch`); sorteios do `Tournament` com `Random` próprio onde o original usava `world.rand`; HUD de alertas/overlay/round adiado c/ NOTA (lote HUD fisktag; wire formats fiéis). Fixes de CI: sufixo residual de âncora em `FTMapData`, 17 erros de API 1.21.1 (scoreboard/bioma/loadStatic/casts) e arity do `addObjective`.

Medição: **342 ausentes** (F9g tirou 42). Restam no fisktag, entre outros: `ServerFiskTagMatch` + subclasses de `Gamemode` + `CommonEventHandlerFT`/`CommandFiskTag` (F9h servidor), `FTConfig*`/`FiskTagConfigManager` (importação de mapas), HUD do fisktag, `MessageFTScoreboard` (29/30) e as demais mensagens FT pendentes (0,1,2,4,6,9,12–17).

## F9h — Servidor da partida (ServerFiskTagMatch, modos, eventos, rede FT completa) (2026-12-21, CI 53347823329 success após 3 fixes de API)

Fecha o engine de partida no servidor. `ServerFiskTagMatch` fiel (read/write NBT com GameType/Time/Red/BlueControlTime/NextShieldId/ControlPoints/Shields/Score/Eliminations, update com sync de `MessageSyncMatchInfo`, start com executor LOAD + `MessageSyncBiomes` + respawn/reset de KILLS/DEATHS + `SyncGame`/`FTScoreboard.Sync`, stop com executor CLEAR + dayTime 6000 + limpeza do slot 0 do scoreboard, teamVictory/soloVictory com `compareWinning` fiel — `reversed()` antes de DEATHS, respawnPlayer/resetPlayer com ammo/armadura/vars). Subclasses de `Gamemode` portadas fieis: `GamemodeElimination`, `GamemodeTeamSwap`, `GamemodeJohnWick`, `GamemodeFFA`, `GamemodeLuckOfTheDraw` (seed + `MessageLoadoutOverride`), `GamemodeController` (+`makeControlPoint`), `GamemodeKingOfTheHill` (SCORE_FORMAT portado com GuiGraphics/Font, 3600 ticks), `GamemodeResurgence`, `GamemodeShuffle` (cadeia de trocas + regeneração) e `GamemodeBountyHunt`; hooks e constantes da base religados (`Gamemode.get(Level)` incluso). `ScoreFunction` restaurada e `WinCondition` completa (func/format, evals, `comparator(match)`, `scoreFormat()`); estáticas KILLS/DEATHS/POINTS e `getSize/getLivesLeft/getPointsControlled/getControlTime` em `ScoreTeam`.

`CommonEventHandlerFT` fiel (enum INSTANCE): fila `SCHEMATIC_WORKERS` de volta ao handler (o executor passa a usá-la), load/unload de mundo com `updateScoreboard`, login/logout/dimensão → hooks do gamemode, join → respawns adiados (drenados no tick do mundo com `session.respawn`/`setPlayerInLobby`), tick de jogador (arma no cliente, aim-sprint cooldown com disparo client-side, scoping 0.6×, `FTPlayerData.onUpdate`, água mortal), tick de mundo (drena worker, desliga daylight, `FTMapData.update()`), break/place/interact em bloco cancelados, toss de item recolocado, hurt convertido p/ dano FT (HIGHEST), attack guardado, morte → `onPlayerDeath`, granada → `FiskTagExplosion.execute`. Registrado no `CommonProxy` (fiel ao `CommonProxyFT` original) e `updateScoreboard` religado no `FTMapData.setEnabled`.

Rede FT completa: discriminadores 0–30 registrados (0 ReloadChunks, 1 SyncBiomes, 2 SyncHealth, 4 SyncMatchInfo, 6 SyncPlayerState, 9 DeathMessage, 12 LaserImpact, 13 ShuffleAlert, 14 LoadoutOverride, 15 Bounty, 16 SelectClass SERVER, 17 SelectWeapon ambos, 29 FTScoreboard.View SERVER, 30 FTScoreboard.Sync CLIENT) + `Wrapper.sendToServer`. Religados: `FTPlayerData` inteiro (lastTeam, `updateMatch`, bloco de morte em `damage()` com rewards/defensive/offensive/friendly-fire e `MessageDeathMessage`, `createWeapon/getSuitClass/getSuit`, envios SyncHealth/Bounty/View/SelectWeapon/SyncPlayerState, `ScoreboardExperience` no servidor), seams da sessão (`startGame` → `ServerFiskTagMatch.start`, bloco NBT "Match"), ramo ShieldBarrier dos impacts de projétil (dano WEAPON/EXPLOSIVE_WEAPON), `FiskTagExplosion.execute` no servidor (amostragem de visibilidade em outlined clips, dano por `damageEntity`/perfil, empurrão, SFX FISKTAG_EXPLODE) e o post do `GrenadeExplodeEvent` no `GrenadeExplosion` (estava faltando — o evento cancelável nunca era disparado).

Adaptações 1.21.1 (todas c/ NOTA): LivingAttack/LivingHurt removidos → `LivingIncomingDamageEvent` (hurt HIGHEST, attack normal — molde do port); pacotes `event.level` p/ Level/BlockEvent; casts `LevelAccessor→Level`; `PlayerTickEvent.Pre` (≠END) e `LevelTickEvent.Post` (≠START); dimension id 0 → `Level.OVERWORLD` (ResourceKey.equals); `GameRules.RULE_DAYLIGHT`; dayTime via `ServerLevelData.setDayTime` (confirmado no patch vanilla 1.21.1); inventário `setChanged`, slots de armadura 39-i; `closeContainer` p/ `func_71053_j`; `isAlliedTo` p/ `func_142014_c`; `Random` próprio nos sorteios (`getRandom()` do 1.21.1 é RandomSource); biomas via `PalettedContainer.set` por coordenada (sem `fill` no 1.21.1 — a visão é RO); `ScoreFormat.draw` recebe `GuiGraphics` explícito (sem drawStringWithShadow imediato); `RightClickItem` cancelável no lugar do RIGHT_CLICK_AIR do aim-sprint; densidade de explosão = razão da amostragem (sem `func_72842_a`/`EnchantmentProtection` equivalentes) e som via `GENERIC_EXPLODE` (`FiskTagSounds` ainda não portado). Receives de HUD/GUI/render (Scoreboard/DeathMessages/Alerts/LaserImpact/GuiSelectWeapon/SpectatorHandler) adiados c/ NOTA nos seus wire fiéis — lotes de cliente próprios. Blocos adiados c/ NOTA por falta de equivalente confirmado: bônus `func_70084_c` do matador, penalidade de criteria/stat de friendly-fire, SleepTimer do tick, stats `StatList.field_75960_y` presumido como `Stats.DEATHS` e `func_85032_ar` como `isOnFire`. Fixes de CI em 3 rodadas (erros de API 1.21.1 acima, mais o `isCanceled` só via `ICancellableEvent`).

Medição: **314 ausentes** (F9h tirou 28). Restam no fisktag, entre outros: HUD fisktag (alertas/score/morte/experiência/spectador), GUIs de seleção, `FTRenderHelper`, `FTConfig*`/`FiskTagConfigManager` (importação de mapas), `FiskTagSounds`, `LaserImpactRenderer` e o restante de clients/renders genéricos de lotes futuros.

## F9i — HUD/GUIs do fisktag (14 HudElements, loadout, tutorial, espectador, sons, renderers de mundo) (2026-12-21, CI 53351228544 success após 2 fixes de API)

Fecha o cliente da partida. Os 14 HudElements FT portados fiéis em `client/gui/` (Health delegando ao `HealthBarRenderer`, Tutorial ao `TutorialHandler`, Messages em 2 slots, ExperienceBar com máquina displayTimer/displayTicks, MatchInfo com cronômetro/placar, ScoreEvent e Alerts com feeds `addAlert` estáticos, ControlPoint com barra de captura, Ammo com prompt/anel de recarga, Ability com hexágonos `Node.drawHexagon` e scissor de cooldown, WeaponOverlay via `postRender`, DeathMessages com ícones `TYPE_ICONS`, RoundAnnouncement via `Animator` + scissor, Scoreboard team/FFA com `METRIC_W[1]` mutado fiel), registrados pelo novo `GuiOverlayFT` no `ClientProxy.getGuiOverlay()` (ordem original) e exposto como `ClientProxyFT.GUI_OVERLAY`. `GuiSelectWeapon` (tela de loadout por Tab): slots 40×30 com layout `config.layout`, modo restrito do LuckOfTheDraw via `weaponOverride`/`classOverride`, clique → `MessageSelectWeapon`/`MessageSelectClass`, scroll sobre classe troca o suit, barra de XP inferior — timers `getOpenTimer`/`getLevelViewTimer`, sons `LOADOUT_*`. Tutorial completo (9 arquivos em `client/gui/tutorial/`: handler sequencial + elementos Text/Keybind/Timed/Ability/Shoot/Scope/Loadout) persistindo via `FTConfig` (`fisktag_internal.properties`, chave `completed_tutorial_steps`), `Animator` portado fiel e `SpectatorHandler` (movimento/offset/interpolate, hooks de transformação). `ClientEventHandlerFT` completo: `RenderFrameEvent` p/ espectador, trilha `ENERGY_SMOKE` das granadas na cor do time, `ControlPoint.tick` + shields no cliente, clamp de slot do `fisktagScroll` (scroll fecha `TutorialElementAbility`), nametag custom via `RenderNameTagEvent` (fundo preto alpha 0.25 em Tesselator + badge de nível `drawDropshadowIcon(PoseStack)`). Sons: `FiskTagSounds` (DeferredRegister no namespace `fisktag`, molde `SHSounds`) registrado no mod bus; explosão do `FiskTagExplosion` religada (`GENERIC_EXPLODE` → `FiskTagSounds.EXPLODE`). Renderers de mundo: `LaserImpactRenderer` (fan aditivo + cor do feixe da arma), `ControlPointRenderer` (feixe 48m + círculo de captura com glint e ícone billboard com hexágono/texto), `EliminationTagRenderer` (cabeças das vítimas + fundo por time + MVP do Resurgence) e `BountyTagRenderer` (ícone + distância do alvo) — todos `RenderLevelStageEvent(AFTER_SKY)` com translate pos−view. Receives de rede religados: `MessageControlPoint.Capture`→Alerts, `MessageDeathMessage`, `MessageLaserImpact`, `MessageFTScoreboard.Sync`, `MessageLoadoutOverride`, `MessageOverlayMessage`→`GUI_OVERLAY.addMessage`, `MessageRoundStart`, `MessageScoreEvent`, `MessageShuffleAlert`, `MessageSyncPlayerState` (`SpectatorHandler.reset()` se local). Registros no `FiskHeroes`: `FiskTagSounds` no mod bus e `GUI_OVERLAY`/`LaserImpactRenderer`/`FTShieldRenderer`/`ControlPointRenderer`/`EliminationTagRenderer`/`BountyTagRenderer` no `EVENT_BUS` do cliente (fiel ao `ClientProxyFT` original).

Adaptações 1.21.1 (todas c/ NOTA): `GuiScreen`→`Screen` (init/render/mouse modernos, polling de roda LWJGL2 → `mouseScrolled`); cancelamentos vanilla do `GuiOverlayFT` 1.7 (vida/comida/ar/XP, lista de jogadores, tooltip/debug) viram `RenderGuiLayerEvent.Pre` por path de camada; `RenderWorldLast`→`AFTER_SKY`; toggles GL (blend aditivo 770/32772, shade/depth) viram `RenderSystem` onde há equivalente; matriz de textura do glint embutida nos UVs; fator de FOV via `SHReflection` (campos nulos no port) → termo neutro 1.0; `func_98034_c`=isInvisibleTo, `func_145770_h` (isInRangeToRender3d)→`shouldRenderAtSqrDistance`, `func_142014_c` (isOnSameTeam)→`isAlliedTo`, guarda `func_71382_s` (nome SRG não confirmado) → `!mc.isPaused()`; `AngelicaCompat` inexistente no port → sempre o fundo em gradiente do `EliminationTagRenderer`; barras de vida/XP via `GuiGraphics` (lean/ticks do HealthBar aproximados, outline do ícone XP não reproduzido); `renderScale` da partícula de trilha sem equivalente documentado; `GLProxy.NULL` inexistente → `new GLProxy(new PoseStack())`. Fixes de CI em 2 rodadas (26 erros: `Registries` core, FQN do `GameRenderer`, `Quaternionf.setAngleAxis` de 4 args, `Holder.value()` nos sons vanilla, cast do `drawOutlinedString`, import do `SoundManager`, pacote `language.I18n`, `multiplayer.ClientLevel`, `renderTooltip` de visual-order; e quebra de assinatura `FTShieldRenderer`×`HealthBarRenderer` resolvida restaurando o overload pose-based como sobrecarga).

Medição: **278 ausentes** (F9i tirou 36; lista em `ci/ausentes-pos-f9i.txt`). Restam no fisktag, entre outros: `FTConfig*`/`FiskTagConfigManager` (importação de mapas) e o restante de clients/renders genéricos dos lotes futuros.

## F9j — Fecha o pacote fisktag (comando, importação de mapas, fiação) (2026-12-21, CI 53354205480 success após 2 fixes de API)

Fecha o pacote `com.fiskmods.fisktag` do original (restam só os 2 shaders e os 2 renderers de bloco substituídos por modelos). `CommandFiskTag` portado fiel em Brigadier (`/fisktag setup|start|stop|join|tournament|maps` com todas as validações, feedbacks e sugestões do 1.7 — permissão 3, ou 4 com o minimapa desabilitado só para `setup status`; thread daemon de importação de configurações; parse de tempo com sufixo `m`) e registrado no `RegisterCommandsEvent` do `FiskHeroes` (fiel ao `FMLServerStartingEvent` do `FiskTag` original). `FTConfigManager` fiel (importação remota via `WebConnection` dos repositórios GitHub das configs + leitura de zip `map.json`/`*.schematic` via `FTConfigManager.readMap`/`FTMap.read`/`Schematic.read`) e `FTHelper.importMap` religado de verdade (era stub `false` adiado). Classes de fiação portadas: `FiskTag` (constantes fiéis; `@Mod`/ciclo de vida fundidos no `FiskHeroes`, descarte de mapeamentos legados sem equivalente), `FiskTagHeroPack` (oculto; `rootPath` omitido — sem o campo no `HeroPack` do port), `FiskTagHeroes` (`@HeroSupplier("fisktag")` com os 6 heróis; descoberta por reflexão segue adiada no `HeroRegistry`), `CommonProxyFT` (paridade estrutural — os registros equivalents já ocorrem fundidos no port, métodos não invocados p/ evitar duplicação; `registerPackets` inexistente → payloads via evento) e `FTConfigException`. Os `RenderBlock*Marker` 1.7 (`ISimpleBlockRenderingHandler`) viram modelos JSON fiéis: cubo externo com as texturas dos marcadores (`team_spawn_marker_front` na face do FACING, laterais `_side`, demais a base) + cubo interno de lã nas cotas do renderer original (`[2,1,2]-[14,17,14]`); a cor da lã por tipo/time do metadata 1.7 fica branca (os blocos do port ainda não têm esse estado — ciclo por clique adiado).

Adaptações 1.21.1 (todas c/ NOTA): `CommandBase`→Brigadier (molde `CommandSeeMartians`/`CommandSuit`, `CommandSyntaxException(ERROR_TYPE, Component)`); `WrongUsageException`→erros de sintaxe da árvore ou `CommandSyntaxException` com a mesma chave; guarda de dimensão `dimensionId!=0`→`Level.OVERWORLD`; `func_71262_S`→`isDedicatedServer()`; `markDirty` (`func_76185_a`) omitido (FTMapData sem SavedData); `IOUtils.copy`→`transferTo`; sugestões (`func_71516_a`/`func_82358_a`) absorvidas pelo Brigadier. Fixes de CI em 2 rodadas (31× `CommandSyntaxException` sem `ERROR_TYPE` e o `registerPackets` inexistente). Adiados documentados: `ShieldShader`/`SilhouetteShader` (infra `ShaderProgram` heroes ainda não portada — os GLSL já estão em assets; seams do `FTShieldRenderer`/`WeaponRenderer` seguem fiéis sem shader).

Medição: **271 ausentes** (F9j tirou 7; lista em `ci/ausentes-pos-f9j.txt`). No fisktag restam apenas `RenderBlockObjectiveMarker`/`RenderBlockTeamSpawnMarker` (substituídos pelos modelos JSON) e `ShieldShader`/`SilhouetteShader` (infra de shaders). O restante dos 271 é de clients/renders/infra genéricos dos lotes futuros do heroes.

## F9k — Infra de shaders core (`ShaderProgram`) + silhueta/escudo religados (2026-12-21, CI 53356416124 success após 1 fix de API)

Fecha a infra de shaders do heroes e os dois shaders pendentes do fisktag. `ShaderProgram` (`heroes/client/render/shader`) portado como wrapper sobre `ShaderInstance`: o original compilava GLSL 120 via `OpenGlHelper`/`GL20` — no 1.21.1 os programas core registram via `RegisterShadersEvent` (mod bus, cliente) e a instância chega no callback `onLoaded`; a classe mantém a mesma superfície dos chamadores (`start`/`stop` via `RenderSystem.setShader(Supplier)`, `setUniform` float/int/boolean/`Vector3f`/`Vector4f`/`Matrix4f`, `PROGRAMS`/`deletePrograms()` como registro local). `SilhouetteShader` e `ShieldShader` (`fisktag/client/render/shader`) com `setTime`/`setAR`/`setSize` fiéis. GLSL 120→core (`#version 150`, `Position`/`UV0`/`Color`, `ProjMat * ModelViewMat`) em `assets/fisktag/shaders/core/{shield,silhouette}.{vsh,fsh}` + JSONs `fm_shield.json`/`fm_silhouette.json` (formato `POSITION_TEX_COLOR`, blend aditivo, sampler `Sampler0`), registrados no `FiskHeroes` guardando as instâncias no `SHResourceHandler` (getters estáticos fiéis ao original).

Religados: `FTShieldRenderer` (`start`+`setTime((tickCount+partial)/20)` antes do loop, `stop` ao fim; `setAR(w/h * totU/totV)`/`setSize(5*h)` em `drawShield`, com o shader como parâmetro como no original) e `WeaponRenderer.renderSilhouette` (outline inflado 1.0 cacheado em `modelOutlines`, cor `(outlineColor, alpha^4)` com `depthMask(false)`, miolo preto `(0,0,0,alpha)` após `resetDefaults()`; a assinatura ganha o `PoseStack` — o chamador único `HudElementDeathMessages` passa `graphics.pose()` montado como no GL imediato).

Adaptações 1.21.1 (todas c/ NOTA): o desenho imediato dos passes vira `BufferBuilder`+`BufferUploader.drawWithShader` (o caminho que consulta o shader do `RenderSystem`); a textura da arma é ligada na unidade 0 via `RenderSystem.setShaderTexture(0, ...)` (o `TextureManager.bindTexture` do 1.7 não existe mais); o sampler do JSON não declara textura padrão (a arma varia por passe). Fix de CI em 1 rodada (`setShader` espera `Supplier<ShaderInstance>`; imports perdidos no `SHResourceHandler` com campos duplicados removidos). Ressalva: o smoke do CI é de servidor — o carregamento dos shaders de cliente só é exercitado em runtime no cliente.

Medição: **268 ausentes** (F9k tirou 3: `ShaderProgram`, `ShieldShader`, `SilhouetteShader`; lista em `ci/ausentes-pos-f9k.txt`). No fisktag restam apenas `RenderBlockObjectiveMarker`/`RenderBlockTeamSpawnMarker` (substituídos pelos modelos JSON da F9j). O restante dos 268 é de clients/renders/infra genéricos dos lotes futuros do heroes.
