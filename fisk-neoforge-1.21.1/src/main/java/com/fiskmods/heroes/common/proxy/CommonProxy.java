package com.fiskmods.heroes.common.proxy;

import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.NeoForge;
import com.fiskmods.heroes.util.SaveHelper;

/**
 * Port fiel do CommonProxy (1.7.10) para NeoForge 1.21.1.
 * Os demais metodos (renderers, keybinds, ticks, marketplace) entram nas fases correspondentes do port.
 */
public abstract class CommonProxy {
   // fiel: conquistas por nome (Map<String, Achievement> original -> AchievementSH; registro na fase 7)
   public static final java.util.Map<String, com.fiskmods.heroes.common.achievement.AchievementSH> ACHIEVEMENTS = new java.util.HashMap<>();


   // Fiel: preInit() original (ordem e chamadas originais; hooks de fase marcados).
   public void preInit() {
      com.fiskmods.gameboii.Cartridge.register(com.fiskmods.gameboii.games.batfish.BatfishCartridge.INSTANCE); // fiel: registro do cartucho (lote gameboii F5f)
      com.fiskmods.heroes.common.config.Rule.init();
      com.fiskmods.heroes.common.data.var.DataVar.init();
      // fiel: SHReflection.common() — registros de reflexao common do original (ThrowableProjectile.onHit/inGround no 1.21.1)
      com.fiskmods.heroes.util.SHReflection.common();
      // fiel: SHNetworkManager.registerPackets() — rede na fase 7
      // fiel: SHPotions.register() — já chamado em FiskHeroes.preInit (DeferredRegister 1.21.1)
      // fiel: ArrowTypeManager.register() — tipos de flecha integrais no lote arrowtype (entidades Entity*Arrow)
      // fiel: ModDimensions.register() — dimensões via datapack na fase 7
      com.fiskmods.heroes.common.hero.modifier.Modifier.register();
      com.fiskmods.fisktag.common.hero.modifier.FTModifiers.register(); // fiel: FTModifiers.register() do CommonProxyFT original
      com.fiskmods.heroes.common.data.effect.StatEffect.register();
      com.fiskmods.heroes.common.fabricator.FabricatorCriteria.register();
      // fiel: registerEventHandler(CommonEntityHandler)
      this.registerEventHandler(com.fiskmods.heroes.common.event.CommonEntityHandler.INSTANCE);
      // fiel: registerEventHandler(CommonEventHandlerFT) do CommonProxyFT original (F9h)
      this.registerEventHandler(com.fiskmods.fisktag.common.event.CommonEventHandlerFT.INSTANCE);
      // fiel: registerEventHandler(CommonSuitHandler)
      this.registerEventHandler(com.fiskmods.heroes.common.event.hero.CommonSuitHandler.INSTANCE);
      // fiel: registerEventHandler(TickrateHandler)
      this.registerEventHandler(com.fiskmods.heroes.common.event.TickrateHandler.INSTANCE);
      // fiel: registerEventHandler(HeroPackEngine/DataEventHandler/CommonEventHandler)
      // — handlers de eventos restantes na fase 4, registro lá
      // fiel: NetworkRegistry.registerGuiHandler — menus na fase 4/7
      new Thread(com.fiskmods.heroes.util.RewardHelper::fetchStats).start();
   }

   // Fiel: init() original — registros do mod na mesma ordem; os que dependem de
   // registro de plataforma 1.21.1 (blocos/itens/entidades) já acontecem no RegisterEvent.
   public void init() {
      // fiel: ModBlocks.register()/ModItems.register() — via RegisterEvent (FiskHeroes.onRegisterEvent)
      com.fiskmods.heroes.common.bullet.modifier.BulletModifier.register();
      com.fiskmods.heroes.common.bullet.BulletPropellant.register();
      com.fiskmods.heroes.common.bullet.BulletCasing.register();
      com.fiskmods.heroes.common.bullet.BulletTip.register();
      com.fiskmods.heroes.common.recipe.SHRecipes.register();
      // fiel: SHEntities.register() — já chamado em FiskHeroes.construction (ids numéricos na fase 7)
      // fiel: SHAchievements.register()/SHEnchantments.register() — advancements/encantamentos via datapack (fase 7)
      com.fiskmods.heroes.common.predicate.SHPredicates.register();
      // fiel: SHStructures.register()/SHWorldGen.register()/SHVillagers.registerCommon()/ModChestGen.register()
      // — estruturas/worldgen/villager/loot via datapack na fase 7
      com.fiskmods.heroes.common.interaction.InteractionHandler.register();
      this.registerAdapters();
   }

   // Fiel: registerAdapters() original — adaptadores de serializacao NBT/ByteBuf.
   public void registerAdapters() {
      SaveHelper.registerAdapter(com.fiskmods.heroes.client.animation.AnimationState.class, new com.fiskmods.heroes.client.animation.AnimationState.Adapter());
      SaveHelper.registerAdapter(com.fiskmods.heroes.common.data.type.CooldownContainer.class, new com.fiskmods.heroes.common.data.type.CooldownContainer.Adapter());
      SaveHelper.registerAdapter(com.fiskmods.heroes.common.data.type.WallCrawling.class, new com.fiskmods.heroes.common.data.type.WallCrawling.Adapter());
      SaveHelper.registerAdapter(
         com.fiskmods.heroes.common.DimensionalCoords.class,
         SaveHelper.ISaveAdapter.<com.fiskmods.heroes.common.DimensionalCoords>create(SaveHelper.ISaveAdapterFunctions.asCompound(com.fiskmods.heroes.common.DimensionalCoords::new), com.fiskmods.heroes.common.DimensionalCoords::new)
      );
      SaveHelper.registerAdapter(
         com.fiskmods.heroes.common.hero.Hero.class,
         SaveHelper.ISaveAdapter.<com.fiskmods.heroes.common.hero.Hero>create(
            SaveHelper.ISaveAdapterFunctions.asString(com.fiskmods.heroes.common.hero.Hero::getHeroFromName),
            SaveHelper.ISaveAdapterFunctions.byteString(com.fiskmods.heroes.common.hero.Hero::getHeroFromName)
         )
      );
      // fiel: Quiver — adaptador no lote arrowtype (Quiver integral 168 linhas: ctor(long)+ISerializableObject)
   }

   public void postInit() {
   }

   // Fiel: playSound original (corpo vazio no proxy comum; sobrescrito pelo cliente na fase 4)
   public void playSound(net.minecraft.world.entity.LivingEntity entity, String sound, float volume, float pitch, int... args) {
   }

   // fiel: handlers de movimento por lado (servidor/cliente)
   private final com.fiskmods.heroes.common.event.hero.SuitMovementHandler[] movementHandler = new com.fiskmods.heroes.common.event.hero.SuitMovementHandler[2];

   // fiel: tick do traje (CommonSuitHandler) + movimento no END (SuitMovementHandler)
   public void tickSuitEntity(net.minecraft.world.entity.LivingEntity entity, com.fiskmods.heroes.common.hero.HeroIteration iter, com.fiskmods.heroes.client.pack.js.hero.Phase phase) {
      com.fiskmods.heroes.common.event.hero.CommonSuitHandler.tick(entity, iter, phase);
      if (phase == com.fiskmods.heroes.client.pack.js.hero.Phase.END) {
         this.getMovementHandler(entity.level().isClientSide()).tick(entity);
      }
   }

   public com.fiskmods.heroes.common.event.hero.SuitMovementHandler getMovementHandler(boolean isRemote) {
      int i = isRemote ? 1 : 0;
      if (this.movementHandler[i] == null) {
         this.movementHandler[i] = new com.fiskmods.heroes.common.event.hero.SuitMovementHandler();
      }

      return this.movementHandler[i];
   }

   // fiel: raycast do mouse (base retorna null; ClientProxy sobrescreve na fase de render)
   public net.minecraft.world.phys.HitResult getMouseOver(float renderTick, float dist) {
      return null;
   }

   public void registerEventHandler(Object obj) {
      NeoForge.EVENT_BUS.register(obj);
   }

   public Player getPlayer() {
      return null;
   }

   public boolean isClientPlayer(Object entity) {
      return false;
   }

   public float getRenderTickPartial() {
      return com.fiskmods.heroes.common.event.ClientRenderHandler.renderTickPartial;
   }

   public float getRenderTick() {
      return 1.0F;
   }

   public interface IMovementInput {
      CommonProxy.IMovementInput NULL = new CommonProxy.IMovementInput() {};

      default float forward() {
         return 0.0F;
      }

      default float strafe() {
         return 0.0F;
      }

      default boolean jump() {
         return false;
      }

      default boolean sneak() {
         return false;
      }
   }

   public CommonProxy.IMovementInput getMovementInput() {
      return CommonProxy.IMovementInput.NULL;
   }

   // fiel: marketplace handler por lado (1.7.10) — cliente/servidor na fase 4/7
   private com.fiskmods.heroes.marketplace.MarketplaceHandler marketplaceHandler;

   public com.fiskmods.heroes.marketplace.MarketplaceHandler getMarketplaceHandler() {
      if (this.marketplaceHandler == null) {
         this.marketplaceHandler = new com.fiskmods.heroes.marketplace.ServerMarketplaceHandler();
      }

      return this.marketplaceHandler;
   }

   // fiel: abre tela de reload do cliente — GUI na fase 4
   public Runnable openReloadScreen() {
      return () -> {
      };
   }

   // fiel: createSoundDispatcher original — new SoundDispatcher().load(map); NOTA: a subclasse cliente SoundDispatcherClient adiada (JsonSound/MovingSoundEvent pendentes)
   public com.fiskmods.heroes.client.pack.json.sound.SoundDispatcher createSoundDispatcher(java.util.Map<String, java.util.Set<String>> triggers) {
      return new com.fiskmods.heroes.client.pack.json.sound.SoundDispatcher().load(triggers);
   }
}
