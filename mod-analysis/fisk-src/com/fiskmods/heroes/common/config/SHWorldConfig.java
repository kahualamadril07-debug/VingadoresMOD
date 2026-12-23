package com.fiskmods.heroes.common.config;

import com.fiskmods.heroes.common.world.gen.SHWorldGen;
import com.fiskmods.heroes.common.world.structure.StructureType;
import cpw.mods.fml.relauncher.Side;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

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

   public SHWorldConfig() {
   }

   public static void load(Configuration config, Side side) {
      weaponCrateRarity = config.getInt(
         "Weapon Crate Rarity",
         "World",
         512,
         0,
         Integer.MAX_VALUE,
         "How often weapon crates generate in the world. A value of 16 means an average of 1 patch every 16 chunks."
      );
      heartShapedHerbRarity = config.getInt(
         "Heart-Shaped Herb Rarity",
         "World",
         16,
         0,
         Integer.MAX_VALUE,
         "How often patches of heart-shaped herb generate in the world. A value of 16 means an average of 1 patch every 16 chunks."
      );
      heartShapedHerbSize = config.getInt(
         "Heart-Shaped Herb Patch Size", "World", 32, 0, Integer.MAX_VALUE, "The maximum amount of individual blocks generated in a single patch."
      );
      SHWorldGen.INSTANCE.init(config);

      for (StructureType type : StructureType.values()) {
         type.init(config);
      }

      creetleSpawnRate = getInt(config, "Creetle Spawn Rate", "World", 15, 0, Integer.MAX_VALUE);
      creetleSpawnRateCommon = getInt(config, "Creetle Spawn Rate (Home Biomes)", "World", 25, 0, Integer.MAX_VALUE);
      creetleMinGroupSize = getInt(config, "Creetle Spawn Min Group Size", "World", 4, 1, Integer.MAX_VALUE);
      creetleMaxGroupSize = getInt(config, "Creetle Spawn Max Group Size", "World", 8, 1, Integer.MAX_VALUE);
      creetleMinGroupSizeCommon = getInt(config, "Creetle Spawn Min Group Size (Home Biomes)", "World", 5, 1, Integer.MAX_VALUE);
      creetleMaxGroupSizeCommon = getInt(config, "Creetle Spawn Max Group Size (Home Biomes)", "World", 15, 1, Integer.MAX_VALUE);
   }

   private static int getInt(Configuration config, String name, String category, int defaultValue, int minValue, int maxValue) {
      Property prop = config.get(category, name, defaultValue);
      prop.setLanguageKey(name);
      prop.comment = "[range: " + minValue + " ~ " + maxValue + ", default: " + defaultValue + "]";
      prop.setMinValue(minValue);
      prop.setMaxValue(maxValue);
      prop.setRequiresMcRestart(true);
      return prop.getInt(defaultValue) < minValue ? minValue : (prop.getInt(defaultValue) > maxValue ? maxValue : prop.getInt(defaultValue));
   }
}
