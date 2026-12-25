package com.fiskmods.heroes.common.compat.event;

import com.fiskmods.heroes.common.compat.Event;

/** Stub fiel de net.minecraftforge.event.world.ChunkDataEvent (1.7.10). */
public class ChunkDataEvent extends Event {
   public Object chunk;
   public Object data;

   public static class Load extends ChunkDataEvent { }
   public static class Save extends ChunkDataEvent { }
}
