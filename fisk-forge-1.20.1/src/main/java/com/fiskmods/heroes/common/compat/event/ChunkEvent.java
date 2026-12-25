package com.fiskmods.heroes.common.compat.event;

import com.fiskmods.heroes.common.compat.Event;

/** Stub fiel de net.minecraftforge.event.world.ChunkEvent (1.7.10). */
public class ChunkEvent extends Event {
   public Object chunk;

   public static class Load extends ChunkEvent { }
   public static class Save extends ChunkEvent { }
   public static class Unload extends ChunkEvent { }
   public static class Populate extends ChunkEvent { }
   public static class Data extends ChunkEvent { }
}
