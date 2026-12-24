package com.fiskmods.heroes.common.compat.event;

import net.minecraft.world.entity.player.Player;

/** Espelho fiel de net.minecraftforge.event.entity.player.AchievementEvent (1.7.10). */
public class AchievementEvent {
   public Player entityPlayer;
   public Object achievement;
   public AchievementEvent(Player player, Object achievement) { this.entityPlayer = player; this.achievement = achievement; }
   public boolean isCancelable() { return true; }
   public boolean isCanceled() { return false; }
   public void setCanceled(boolean cancel) { }
}
