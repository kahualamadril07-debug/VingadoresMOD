package com.fiskmods.heroes.common.compat.event;

import net.minecraft.world.level.Level;

/** Espelho fiel de net.minecraftforge.event.terraingen.TerrainGen (1.7.10). */
public class TerrainGen {
   public static class Decorate extends WorldEvent {
      public Decorate(Level world) { super(world); }
   }
   public static class Populate extends WorldEvent {
      public Populate(Level world) { super(world); }
   }
   public static class InitNoiseGens extends WorldEvent {
      public InitNoiseGens(Level world) { super(world); }
   }
   public static class InitMapGen extends WorldEvent {
      public InitMapGen(Level world) { super(world); }
   }
   public static class PostInitMapGen extends WorldEvent {
      public PostInitMapGen(Level world) { super(world); }
   }
}
