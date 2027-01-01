package com.fiskmods.heroes.common.config;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Port fiel de SHConfig (1.7.10) para NeoForge 1.21.1 (Configuration -> ModConfigSpec).
 * Categorias originais preservadas (Internal/Client/General/World/IDs) com os MESMOS nomes
 * de opcoes, comentarios, defaults e ranges do original.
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
   static SyncedConfig syncedConfig = new SyncedConfig();

   // fiel: Configuration configFile (1.7.10) -> ModConfigSpec (1.21.1)
   public static ModConfigSpec configFile;
   public static ModConfigSpec.BooleanValue jsOptimisticTypesValue;
   public static ModConfigSpec.IntValue capacityIdValue;
   public static ModConfigSpec.IntValue infinityIdValue;

   public static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

   public SHConfig() {
   }

   // Fiel: register(File file, Side side) — no 1.21.1 o arquivo e criado pelo NeoForge (ModConfigSpec)
   // registrado no container do mod (adaptacao de plataforma; mesmas opcoes e categorias).
   public static void register(ModContainer container) {
      if (configFile == null) {
         BUILDER.push(CATEGORY_GENERAL);
         jsOptimisticTypesValue = BUILDER
            .comment("Whether or not the \"optimistic-types\" flag should be enabled for the JavaScript Nashorn engine. Disabling it may or may not improve load times, possibly at a cost of overall performance.")
            .define("JS Optimistic Types", false);
         capacityIdValue = BUILDER
            .comment("The numerical ID to use for the 'Holding' quiver enchantment.")
            .defineInRange("Holding Id", 186, 0, 255);
         infinityIdValue = BUILDER
            .comment("The numerical ID to use for the 'Bottomless' quiver enchantment.")
            .defineInRange("Bottomless Id", 187, 0, 255);
         BUILDER.pop();
         SHWorldConfig.load(BUILDER);
         SHClientConfig.load(BUILDER);
         SyncedConfig.define(BUILDER);
         configFile = BUILDER.build();
      }
      container.registerConfig(ModConfig.Type.COMMON, configFile);
   }

   // fiel: leitura dos valores carregados (register -> load no original)
   public static void bake() {
      jsOptimisticTypes = jsOptimisticTypesValue.get();
      capacityId = capacityIdValue.get();
      infinityId = infinityIdValue.get();
      SHWorldConfig.bake();
      SHClientConfig.bake();
      syncedConfig.load();
   }

   public static SyncedConfig get() {
      return syncedConfig;
   }

   public static void set(SyncedConfig config) {
      syncedConfig.set(config);
   }
}
