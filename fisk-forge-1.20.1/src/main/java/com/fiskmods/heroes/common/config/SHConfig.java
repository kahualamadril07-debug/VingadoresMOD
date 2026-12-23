package com.fiskmods.heroes.common.config;

import java.io.File;

/**
 * Port fiel do SHConfig (1.7.10) para 1.20.1 — mesmas categorias, mesmas
 * chaves, mesmos padroes.
 */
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

   public static void register(File file, boolean isClientSide) {
      Configuration config = new Configuration(file);
      config.load();
      load(config, isClientSide);
      if (config.hasChanged()) {
         config.save();
      }
   }

   public static void load(Configuration config, boolean isClientSide) {
      configFile = config;
      SHWorldConfig.load(config, isClientSide);
      // PORT-PENDENTE(fase 6): SHClientConfig.load(config, side) — keybinds
      // PORT-PENDENTE(fase 5): chamada condicional de cliente acima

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
