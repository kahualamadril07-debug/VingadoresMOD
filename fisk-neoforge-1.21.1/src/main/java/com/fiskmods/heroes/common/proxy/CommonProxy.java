package com.fiskmods.heroes.common.proxy;

import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Port fiel do CommonProxy (1.7.10) para NeoForge 1.21.1.
 * Os demais metodos (renderers, keybinds, ticks, marketplace) entram nas fases correspondentes do port.
 */
public abstract class CommonProxy {
   // fiel: conquistas por nome (Map<String, Achievement> original -> AchievementSH; registro na fase 7)
   public static final java.util.Map<String, com.fiskmods.heroes.common.achievement.AchievementSH> ACHIEVEMENTS = new java.util.HashMap<>();


   public void preInit() {
   }

   public void init() {
   }

   public void postInit() {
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
