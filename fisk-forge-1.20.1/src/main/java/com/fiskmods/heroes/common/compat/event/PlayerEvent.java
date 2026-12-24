package com.fiskmods.heroes.common.compat.event;

import net.minecraft.world.entity.player.Player;

/** Espelho fiel de net.minecraftforge.fml.common.gameevent.PlayerEvent (1.7.10). */
public class PlayerEvent {
   public final Player player;

   public PlayerEvent(Player player) { this.player = player; }

   public static class PlayerLoggedInEvent extends PlayerEvent {
      public PlayerLoggedInEvent(Player player) { super(player); }
   }

   public static class PlayerLoggedOutEvent extends PlayerEvent {
      public PlayerLoggedOutEvent(Player player) { super(player); }
   }

   public static class PlayerChangedDimensionEvent extends PlayerEvent {
      public final int fromDim;
      public final int toDim;
      public PlayerChangedDimensionEvent(Player player, int fromDim, int toDim) { super(player); this.fromDim = fromDim; this.toDim = toDim; }
   }

   public static class PlayerRespawnEvent extends PlayerEvent {
      public PlayerRespawnEvent(Player player) { super(player); }
   }
}
