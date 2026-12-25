package com.fiskmods.heroes.common.compat.event;

import com.fiskmods.heroes.common.compat.Event;
import com.fiskmods.heroes.common.compat.Cancelable;

/** Stub fiel de net.minecraftforge.event.terraingen.ChunkProviderEvent (1.7.10). */
public class ChunkProviderEvent extends Event {
   public static class ReplaceBiomeBlocks extends Event {
      public Object chunkPrimer;
      public int chunkX;
      public int chunkZ;
      public Object biome;
   }
   public static class InitNoiseField extends Event { }
   public static class ProvideChunk extends Event { }
}
