package com.fiskmods.heroes.common.compat.event;

import com.fiskmods.heroes.common.compat.Event;

/** Stub fiel de net.minecraftforge.event.terraingen.InitMapGenEvent (1.7.10). */
public class InitMapGenEvent extends Event {
   public enum EventType { NOISE, TERRAIN, SURFACE, DECORATE, BIOME, CHUNK, POPULATE, STRUCTURE, STRONGHOLD, VILLAGE, MINESHAFT, NETHER_BRIDGE, NETHER_CAVE, END_CITY, END_ISLAND, END_PILLAR, ORE }
   public EventType type;
   public Object newGen;
   public Object originalGen;
}
