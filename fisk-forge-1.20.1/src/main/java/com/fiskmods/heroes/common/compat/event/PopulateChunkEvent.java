package com.fiskmods.heroes.common.compat.event;

import com.fiskmods.heroes.common.compat.Event;
import com.fiskmods.heroes.common.compat.Cancelable;

/** Stub fiel de net.minecraftforge.event.terraingen.PopulateChunkEvent (1.7.10). */
public class PopulateChunkEvent extends Event {
   public Object world;
   public Object rand;
   public int chunkX;
   public int chunkZ;
   public boolean hasVillageGenerated;

   public enum EventType { DUNGEON, LAKE, LAVA, NETHER_LAVA, SURFACE, CUSTOM, BIOME_DECO, ICE, GLOWSTONE, VILLAGE, NETHER_DECORATION }

   @Cancelable
   public static class Pre extends PopulateChunkEvent { }
   public static class Post extends PopulateChunkEvent { }
   @Cancelable
   public static class Populate extends PopulateChunkEvent {
      public EventType type;
   }
}
