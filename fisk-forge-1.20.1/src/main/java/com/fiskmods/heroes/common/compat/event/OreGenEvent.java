package com.fiskmods.heroes.common.compat.event;

import com.fiskmods.heroes.common.compat.Event;
import com.fiskmods.heroes.common.compat.Cancelable;

/** Stub fiel de net.minecraftforge.event.terraingen.OreGenEvent (1.7.10). */
public class OreGenEvent extends Event {
   public Object world;
   public Object rand;
   public Object chunkPos;

   @Cancelable
   public static class Pre extends OreGenEvent { }
   public static class Post extends OreGenEvent { }
   public static class GenerateMinable extends OreGenEvent { }
}
