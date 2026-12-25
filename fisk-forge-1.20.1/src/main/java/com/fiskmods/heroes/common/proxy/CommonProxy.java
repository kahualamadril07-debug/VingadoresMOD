package com.fiskmods.heroes.common.proxy;

import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;

/**
 * Port fiel do CommonProxy (1.7.10). Os demais metodos (renderers, keybinds,
 * ticks) entram nas fases correspondentes.
 */
public abstract class CommonProxy {

   public void preInit() {
   }

   public void init() {
   }

   public void postInit() {
   }

   public void registerEventHandler(Object obj) {
      MinecraftForge.EVENT_BUS.register(obj);
   }

   public Player getPlayer() {
      return null;
   }

   public boolean isClientPlayer(Object entity) {
      return false;
   }

   public float getRenderTick() {
      return 1.0F;
   }

   public interface IMovementInput {
      CommonProxy.IMovementInput NULL = new CommonProxy.IMovementInput() {};

      default float forward() { return 0.0F; }
      default float strafe() { return 0.0F; }
      default boolean jump() { return false; }
      default boolean sneak() { return false; }
   }

   public CommonProxy.IMovementInput getMovementInput() {
      return CommonProxy.IMovementInput.NULL;
   }
}
