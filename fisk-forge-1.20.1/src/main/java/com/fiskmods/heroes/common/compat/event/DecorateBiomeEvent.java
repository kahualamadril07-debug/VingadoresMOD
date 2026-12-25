package com.fiskmods.heroes.common.compat.event;

import com.fiskmods.heroes.common.compat.Event;
import com.fiskmods.heroes.common.compat.Cancelable;

/** Stub fiel de net.minecraftforge.event.terraingen.DecorateBiomeEvent (1.7.10). */
public class DecorateBiomeEvent extends Event {
   public Object world;
   public Object rand;
   public Object chunkPos;

   public enum EventType { BIG_TREE, LAKE, LAVA, DUNGEON, FLOWERS, GRASS, DEAD_BUSH, TREE, TALL_GRASS, BUSH, ICE, ICE_PACKET, CUSTOM, PUMPKIN, REED, CACTUS, SAND, SAND_PASS2, CLAY, WILLOW, NETHER_LAVA, NETHER_FIRE, GLOWSTONE, NETHER_DECORATION }

   @Cancelable
   public static class Decorate extends DecorateBiomeEvent {
      public EventType type;
   }
   @Cancelable
   public static class Pre extends DecorateBiomeEvent { }
   @Cancelable
   public static class Post extends DecorateBiomeEvent { }
}
