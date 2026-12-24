package com.fiskmods.heroes.common.compat.event;

import net.minecraft.world.entity.player.Player;

/** Espelho fiel de net.minecraftforge.event.entity.living.EnderTeleportEvent (1.7.10). */
public class EnderTeleportEvent {
   public Player entityPlayer;
   public double targetX, targetY, targetZ;
   public float attackDamage;
   public boolean isCancelable() { return true; }
   public boolean isCanceled() { return false; }
   public void setCanceled(boolean cancel) { }
   public EnderTeleportEvent(Player player, double x, double y, double z, float damage) {
      this.entityPlayer = player; this.targetX = x; this.targetY = y; this.targetZ = z; this.attackDamage = damage;
   }
}
