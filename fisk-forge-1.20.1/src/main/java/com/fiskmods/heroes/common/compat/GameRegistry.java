package com.fiskmods.heroes.common.compat;

/** Stub fiel de cpw.mods.fml.common.registry.GameRegistry (1.7.10). */
public class GameRegistry {
   public enum Type { BLOCK, ITEM, RECIPE }

   public static Object findUnique(Object mod, String name, Object type) { return null; }
   public static void registerWorldGenerator(Object generator, int modGenerationWeight) { }
   public static void registerTileEntity(Class clazz, String id) { }
   public static void registerTileEntityWithAlternatives(Class clazz, String id, String... alternatives) { }
   public static void registerFuelHandler(Class clazz) { }
   public static void registerSoundEvent(Object location) { }
   public static void registerEntityID(Class clazz, String name, int id) { }
   public static void registerItemRenderer(Object item, Object renderer) { }
   public static void registerBlockHandler(Object handler) { }
   public static void register(Object obj) { }
   public static void addRecipe(Object output, Object... params) { }
   public static void addShapelessRecipe(Object output, Object... params) { }
   public static void addSmelting(Object input, Object output, float xp) { }
}
