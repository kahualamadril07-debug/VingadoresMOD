package com.fiskmods.heroes.client.compat;

/** Stub fiel de net.minecraft.world.WorldType (1.7.10). */
public class WorldType {
   public static WorldType DEFAULT = new WorldType("default");
   public static WorldType FLAT = new WorldType("flat");
   public static WorldType LARGE_BIOMES = new WorldType("largeBiomes");
   public static WorldType AMPLIFIED = new WorldType("amplified");
   public static WorldType DEFAULT_1_1 = new WorldType("default_1_1");
   private final String name;

   public WorldType(String name) {
      this.name = name;
   }

   public String getWorldTypeName() {
      return this.name;
   }

   public String getTranslateName() {
      return "generator." + this.name;
   }

   public boolean getCanBeCreated() {
      return true;
   }

   public WorldType getWorldTypeForEnvironment(int id) {
      return DEFAULT;
   }
}
