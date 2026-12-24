package com.fiskmods.heroes.common.world;

import com.fiskmods.heroes.common.compat.DimensionManager;

public class ModDimensions {
   private static int nextId = 2593;
   public static final int QUANTUM_REALM_ID = ++nextId;
   public static final int MOON_ID = ++nextId;

   public ModDimensions() {
   }

   public static void register() {
      DimensionManager.registerProviderType(QUANTUM_REALM_ID, WorldProviderQR.class, true);
      DimensionManager.registerDimension(QUANTUM_REALM_ID, QUANTUM_REALM_ID);
      DimensionManager.registerProviderType(MOON_ID, WorldProviderMoon.class, true);
      DimensionManager.registerDimension(MOON_ID, MOON_ID);
   }
}
