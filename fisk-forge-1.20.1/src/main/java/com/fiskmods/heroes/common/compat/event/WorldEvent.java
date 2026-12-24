package com.fiskmods.heroes.common.compat.event;

import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;

/** Espelho fiel de net.minecraftforge.event.world.WorldEvent (1.7.10). */
public class WorldEvent {
   public final Level world;

   public WorldEvent(Level world) { this.world = world; }

   public static class Load extends WorldEvent {
      public Load(Level world) { super(world); }
   }

   public static class Save extends WorldEvent {
      public boolean doSave;
      public Save(Level world, boolean doSave) { super(world); this.doSave = doSave; }
   }

   public static class Unload extends WorldEvent {
      public Unload(Level world) { super(world); }
   }
}
