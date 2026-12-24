package com.fiskmods.heroes.common.compat.event;

import net.minecraft.world.level.Level;

/** Espelho fiel de net.minecraftforge.event.world.PopulateChunkEvent (1.7.10). */
public class PopulateChunkEvent extends WorldEvent {
   public final int chunkX;
   public final int chunkZ;
   public final boolean hasVillageGenerated;

   public PopulateChunkEvent(Level world, int chunkX, int chunkZ, boolean hasVillageGenerated) {
      super(world); this.chunkX = chunkX; this.chunkZ = chunkZ; this.hasVillageGenerated = hasVillageGenerated;
   }

   public static class Pre extends PopulateChunkEvent {
      public Pre(Level world, int chunkX, int chunkZ, boolean hasVillageGenerated) { super(world, chunkX, chunkZ, hasVillageGenerated); }
   }

   public static class Post extends PopulateChunkEvent {
      public Post(Level world, int chunkX, int chunkZ, boolean hasVillageGenerated) { super(world, chunkX, chunkZ, hasVillageGenerated); }
   }
}
