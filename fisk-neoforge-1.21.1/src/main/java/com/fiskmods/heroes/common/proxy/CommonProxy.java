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


   public void preInit() {
   }

   // Fiel: init() original — registros do mod na mesma ordem; os que dependem de
   // registro de plataforma 1.21.1 (blocos/itens/entidades) já acontecem no RegisterEvent.
   public void init() {
      com.fiskmods.heroes.common.bullet.modifier.BulletModifier.register();
      com.fiskmods.heroes.common.bullet.BulletPropellant.register();
      com.fiskmods.heroes.common.bullet.BulletCasing.register();
      com.fiskmods.heroes.common.bullet.BulletTip.register();
      com.fiskmods.heroes.common.predicate.SHPredicates.register();
      com.fiskmods.heroes.common.interaction.InteractionHandler.register();
      this.registerAdapters();
   }

   // Fiel: registerAdapters() original — adaptadores de serializacao NBT/ByteBuf.
   // AnimationState/WallCrawling/DimensionalCoords/Hero/Quiver: registrados na fase 4+ junto
   // dos sistemas correspondentes (mesmos tipos do original).
   public void registerAdapters() {
      SaveHelper.registerAdapter(com.fiskmods.heroes.common.data.type.CooldownContainer.class, new com.fiskmods.heroes.common.data.type.CooldownContainer.Adapter());
   }

   public void postInit() {
   }

   // Fiel: playSound original (corpo vazio no proxy comum; sobrescrito pelo cliente na fase 4)
   public void playSound(net.minecraft.world.entity.LivingEntity entity, String sound, float volume, float pitch, int... args) {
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

   // fiel: cria dispatcher de som do herói — cliente na fase 4
   public com.fiskmods.heroes.client.pack.json.sound.SoundDispatcher createSoundDispatcher(java.util.Map<String, java.util.Set<String>> triggers) {
      return new com.fiskmods.heroes.client.pack.json.sound.SoundDispatcher();
   }
}
