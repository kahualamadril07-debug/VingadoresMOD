package com.fiskmods.heroes.common.compat.event;

import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;

/** Espelho fiel de net.minecraftforge.event.world.BlockEvent (1.7.10). */
public class BlockEvent {
   public final Level world;
   public final BlockPos pos;
   public final BlockState state;

   public BlockEvent(Level world, BlockPos pos, BlockState state) {
      this.world = world; this.pos = pos; this.state = state;
   }

   public static class PlaceEvent extends BlockEvent {
      public final Player player;
      public PlaceEvent(Player player, Level world, BlockPos pos, BlockState state) {
         super(world, pos, state); this.player = player;
      }
   }

   public static class BreakEvent extends BlockEvent {
      public final Player player;
      public BreakEvent(Player player, Level world, BlockPos pos, BlockState state) {
         super(world, pos, state); this.player = player;
      }
   }
}
