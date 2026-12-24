package com.fiskmods.heroes.common.compat.event;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/** Espelho fiel de net.minecraftforge.event.entity.player.PlayerInteractEvent (1.7.10). */
public class PlayerInteractEvent {
   public Player entityPlayer;
   public Action action;
   public Level world;
   public BlockPos pos;
   public ItemStack item;
   public Result result = Result.DEFAULT;

   public enum Action { RIGHT_CLICK_AIR, RIGHT_CLICK_BLOCK, LEFT_CLICK_BLOCK }
   public enum Result { DENY, DEFAULT, ALLOW }

   public PlayerInteractEvent(Player player, Action action, Level world, BlockPos pos) {
      this.entityPlayer = player; this.action = action; this.world = world; this.pos = pos;
   }

   public boolean isCancelable() { return true; }
   public boolean isCanceled() { return this.result == Result.DENY; }
   public void setCanceled(boolean cancel) { this.result = cancel ? Result.DENY : Result.DEFAULT; }
}
