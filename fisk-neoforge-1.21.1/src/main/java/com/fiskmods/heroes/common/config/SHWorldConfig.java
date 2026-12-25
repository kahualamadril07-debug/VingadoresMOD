package com.fiskmods.heroes.common.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Port fiel de SHWorldConfig (1.7.10): categoria "World" com TODOS os nomes/defaults/ranges originais.
 * (geracao de mundo SHWorldGen/StructureType chega na fase 3/7 — valores ja fiéis aqui)
 */
public class SHWorldConfig {
   public static int weaponCrateRarity;
   public static int heartShapedHerbRarity;
   public static int heartShapedHerbSize;
   public static int creetleSpawnRate;
   public static int creetleSpawnRateCommon;
   public static int creetleMinGroupSize;
   public static int creetleMaxGroupSize;
   public static int creetleMinGroupSizeCommon;
   public static int creetleMaxGroupSizeCommon;

   public static ModConfigSpec.IntValue weaponCrateRarityValue;
   public static ModConfigSpec.IntValue heartShapedHerbRarityValue;
   public static ModConfigSpec.IntValue heartShapedHerbSizeValue;
   public static ModConfigSpec.IntValue creetleSpawnRateValue;
   public static ModConfigSpec.IntValue creetleSpawnRateCommonValue;
   public static ModConfigSpec.IntValue creetleMinGroupSizeValue;
   public static ModConfigSpec.IntValue creetleMaxGroupSizeValue;
   public static ModConfigSpec.IntValue creetleMinGroupSizeCommonValue;
   public static ModConfigSpec.IntValue creetleMaxGroupSizeCommonValue;

   public SHWorldConfig() {
   }

   public static void load(ModConfigSpec.Builder builder) {
      builder.push("World");
      weaponCrateRarityValue = builder
         .comment("How often weapon crates generate in the world. A value of 16 means an average of 1 patch every 16 chunks.")
         .defineInRange("Weapon Crate Rarity", 512, 0, Integer.MAX_VALUE);
      heartShapedHerbRarityValue = builder
         .comment("How often patches of heart-shaped herb generate in the world. A value of 16 means an average of 1 patch every 16 chunks.")
         .defineInRange("Heart-Shaped Herb Rarity", 16, 0, Integer.MAX_VALUE);
      heartShapedHerbSizeValue = builder
         .comment("The maximum amount of individual blocks generated in a single patch.")
         .defineInRange("Heart-Shaped Herb Patch Size", 32, 0, Integer.MAX_VALUE);
      creetleSpawnRateValue = builder
         .comment("[range: 0 ~ " + Integer.MAX_VALUE + ", default: 15]")
         .defineInRange("Creetle Spawn Rate", 15, 0, Integer.MAX_VALUE);
      creetleSpawnRateCommonValue = builder
         .comment("[range: 0 ~ " + Integer.MAX_VALUE + ", default: 25]")
         .defineInRange("Creetle Spawn Rate (Home Biomes)", 25, 0, Integer.MAX_VALUE);
      creetleMinGroupSizeValue = builder
         .comment("[range: 1 ~ " + Integer.MAX_VALUE + ", default: 4]")
         .defineInRange("Creetle Spawn Min Group Size", 4, 1, Integer.MAX_VALUE);
      creetleMaxGroupSizeValue = builder
         .comment("[range: 1 ~ " + Integer.MAX_VALUE + ", default: 8]")
         .defineInRange("Creetle Spawn Max Group Size", 8, 1, Integer.MAX_VALUE);
      creetleMinGroupSizeCommonValue = builder
         .comment("[range: 1 ~ " + Integer.MAX_VALUE + ", default: 5]")
         .defineInRange("Creetle Spawn Min Group Size (Home Biomes)", 5, 1, Integer.MAX_VALUE);
      creetleMaxGroupSizeCommonValue = builder
         .comment("[range: 1 ~ " + Integer.MAX_VALUE + ", default: 15]")
         .defineInRange("Creetle Spawn Max Group Size (Home Biomes)", 15, 1, Integer.MAX_VALUE);
      builder.pop();
   }

   public static void bake() {
      weaponCrateRarity = weaponCrateRarityValue.get();
      heartShapedHerbRarity = heartShapedHerbRarityValue.get();
      heartShapedHerbSize = heartShapedHerbSizeValue.get();
      creetleSpawnRate = creetleSpawnRateValue.get();
      creetleSpawnRateCommon = creetleSpawnRateCommonValue.get();
      creetleMinGroupSize = creetleMinGroupSizeValue.get();
      creetleMaxGroupSize = creetleMaxGroupSizeValue.get();
      creetleMinGroupSizeCommon = creetleMinGroupSizeCommonValue.get();
      creetleMaxGroupSizeCommon = creetleMaxGroupSizeCommonValue.get();
   }
}
