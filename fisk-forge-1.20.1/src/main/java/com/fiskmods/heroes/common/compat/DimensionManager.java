package com.fiskmods.heroes.common.compat;

/** Stub fiel de net.minecraftforge.common.DimensionManager (1.7.10). */
public class DimensionManager {
   public static void registerProviderType(int id, Class<?> provider, boolean keepLoaded) { }
   public static void registerDimension(int id, int providerType) { }
   public static int[] getStaticDimensionIDs() { return new int[]{0, -1, 1}; }
   public static Object getWorld(int dimension) { return null; }
   public static boolean isDimensionRegistered(int id) { return false; }
}
