package com.fiskmods.heroes.common.compat.event;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

/** Espelho fiel de net.minecraftforge.event.world.ChunkEvent (1.7.10). */
public class ChunkEvent extends WorldEvent {
   public final LevelChunk chunk;
   public ChunkEvent(Level world, LevelChunk chunk) { super(world); this.chunk = chunk; }
   public static class Load extends ChunkEvent {
      public Load(Level world, LevelChunk chunk) { super(world, chunk); }
   }
   public static class Unload extends ChunkEvent {
      public Unload(Level world, LevelChunk chunk) { super(world, chunk); }
   }
   public static class Populate extends ChunkEvent {
      public final boolean hasVillageGenerated;
      public Populate(Level world, LevelChunk chunk, boolean hasVillageGenerated) { super(world, chunk); this.hasVillageGenerated = hasVillageGenerated; }
   }
}
