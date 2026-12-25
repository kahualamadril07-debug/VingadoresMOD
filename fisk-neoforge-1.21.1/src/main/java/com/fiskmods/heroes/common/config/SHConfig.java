package com.fiskmods.heroes.common.config;

/**
 * Port fiel do SHConfig (1.7.10) para NeoForge 1.21.1.
 * Categorias e opcoes fiéis do original preservadas; registro via ModSpec do NeoForge
 * entra por completo quando as opcoes restantes do original forem portadas (fase 2).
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

   public SHConfig() {
   }

   // Fiel: register(File file, Side side) — no NeoForge o registro e por ModContainer;
   // os valores e categorias originais (jsOptimisticTypes, capacityId, infinityId, SyncedConfig,
   // SHWorldConfig, SHClientConfig) chegam na fase 2 do port.
   public static void register() {
   }
}
