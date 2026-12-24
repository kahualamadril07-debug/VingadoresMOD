package com.fiskmods.heroes.common.compat.event;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Espelho fiel de net.minecraftforge.event.entity.player.PlayerUseItemEvent (1.7.10). */
public class PlayerUseItemEvent {
   public Player entityPlayer;
   public ItemStack item;
   public int duration;
   public PlayerUseItemEvent(Player player, ItemStack item, int duration) { this.entityPlayer = player; this.item = item; this.duration = duration; }
   public static class Start extends PlayerUseItemEvent { public Start(Player p, ItemStack i, int d) { super(p, i, d); } }
   public static class Tick extends PlayerUseItemEvent { public Tick(Player p, ItemStack i, int d) { super(p, i, d); } }
   public static class Finish extends PlayerUseItemEvent { public Finish(Player p, ItemStack i, int d) { super(p, i, d); } }
   public static class Stop extends PlayerUseItemEvent { public Stop(Player p, ItemStack i, int d) { super(p, i, d); } }
}
