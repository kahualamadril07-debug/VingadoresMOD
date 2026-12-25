package com.fiskmods.heroes.common.compat.event;

import com.fiskmods.heroes.common.compat.Event;

/** Stub fiel de net.minecraftforge.event.world.WorldEvent (1.7.10). */
public class WorldEvent extends Event {
   public Object world;

   public static class Load extends WorldEvent { }
   public static class Save extends WorldEvent { }
   public static class Unload extends WorldEvent { }
   public static class CreateSpawnPosition extends WorldEvent { }
   public static class PotentialSpawns extends WorldEvent { }
}
