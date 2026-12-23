package com.fiskmods.heroes.common.config;

import cpw.mods.fml.relauncher.Side;
import java.io.File;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

public class SHConfig {
   public static final String CATEGORY_INTERNAL = "Internal";
   public static final String CATEGORY_CLIENT = "Client";
   public static final String CATEGORY_GENERAL = "General";
   public static final String CATEGORY_WORLD = "World";
   public static final String CATEGORY_IDS = "IDs";
   public static boolean jsOptimisticTypes;
   public static int capacityId;
   public static int infinityId;
   public static Configuration configFile;
   static SyncedConfig syncedConfig = new SyncedConfig();

   public SHConfig() {
   }

   public static void register(File file, Side side) {
      Configuration config = new Configuration(file);
      config.load();
      load(config, side);
      if (config.hasChanged()) {
         config.save();
      }
   }

   public static void load(Configuration config, Side side) {
      configFile = config;
      SHWorldConfig.load(config, side);
      if (side.isClient()) {
         SHClientConfig.load(config, side);
      }

      Property opTypes = config.get(
         "General",
         "JS Optimistic Types",
         false,
         "Whether or not the \"optimistic-types\" flag should be enabled for the JavaScript Nashorn engine. Disabling it may or may not improve load times, possibly at a cost of overall performance."
      );
      opTypes.setRequiresMcRestart(true);
      jsOptimisticTypes = opTypes.getBoolean();
      capacityId = config.getInt("Holding Id", "IDs", 186, 0, 255, "The numerical ID to use for the 'Holding' quiver enchantment.");
      infinityId = config.getInt("Bottomless Id", "IDs", 187, 0, 255, "The numerical ID to use for the 'Bottomless' quiver enchantment.");
      syncedConfig.load(config);
   }

   public static SyncedConfig get() {
      return syncedConfig;
   }
}
