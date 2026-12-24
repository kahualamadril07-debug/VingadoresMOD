package com.fiskmods.heroes.common.compat.event;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;

/** Espelho fiel de net.minecraftforge.event.entity.player.EntityInteractEvent (1.7.10). */
public class EntityInteractEvent {
   public Player entityPlayer;
   public Entity target;
   public EntityInteractEvent(Player player, Entity target) { this.entityPlayer = player; this.target = target; }
   public boolean isCancelable() { return true; }
   public boolean isCanceled() { return false; }
   public void setCanceled(boolean cancel) { }
}
