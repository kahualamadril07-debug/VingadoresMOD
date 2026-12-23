package com.fiskmods.heroes.common.proxy;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/**
 * Port fiel do ClientProxy (1.7.10) — parte inicial (getPlayer/isClientPlayer).
 * Renderers, keybinds e HUD entram na fase 6.
 */
public class ClientProxy extends CommonProxy {
   private final Minecraft mc = Minecraft.getInstance();

   @Override
   public Player getPlayer() {
      return this.mc.player;
   }

   @Override
   public boolean isClientPlayer(Object entity) {
      return entity == this.getPlayer();
   }
}
