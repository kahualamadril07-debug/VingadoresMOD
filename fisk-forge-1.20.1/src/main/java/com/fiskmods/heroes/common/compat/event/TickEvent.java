package com.fiskmods.heroes.common.compat.event;

import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;

/** Espelho fiel de cpw.mods.fml.common.gameevent.TickEvent (1.7.10). */
public class TickEvent {
   public enum Type { WORLD, PLAYER, CLIENT, SERVER, RENDER }
   public enum Phase { START, END }
   public final Type type;
   public final boolean isClient;

   public TickEvent(Type type, boolean isClient) { this.type = type; this.isClient = isClient; }

   public static class WorldTickEvent extends TickEvent {
      public final Level world;
      public WorldTickEvent(boolean isClient, Level world) { super(Type.WORLD, isClient); this.world = world; }
   }

   public static class PlayerTickEvent extends TickEvent {
      public final Player player;
      public PlayerTickEvent(boolean isClient, Player player) { super(Type.PLAYER, isClient); this.player = player; }
   }

   public static class ClientTickEvent extends TickEvent {
      public ClientTickEvent() { super(Type.CLIENT, true); }
   }

   public static class ServerTickEvent extends TickEvent {
      public ServerTickEvent() { super(Type.SERVER, false); }
   }

   public static class RenderTickEvent extends TickEvent {
      public final Phase phase;
      public RenderTickEvent(Phase phase) { super(Type.RENDER, true); this.phase = phase; }
   }
}
