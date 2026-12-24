package com.fiskmods.heroes.common.compat;

/** Stub fiel de net.minecraftforge.common.ChestGenHooks (1.7.10). */
public class ChestGenHooks {
   public static final String DUNGEON_CHEST = "dungeonChest";
   public static final String VILLAGE_BLACKSMITH = "villageBlacksmith";
   public static final String PYRAMID_DESERT_CHEST = "pyramidDesertyChest";
   public static final String PYRAMID_JUNGLE_CHEST = "pyramidJungleChest";
   public static final String STRONGHOLD_CORRIDOR = "strongholdCorridor";
   public static final String STRONGHOLD_LIBRARY = "strongholdLibrary";
   public static final String STRONGHOLD_CROSSING = "strongholdCrossing";
   public static final String BONUS_CHEST = "bonusChest";
   public static final String VILLAGE_TEMPLE = "villageTemple";
   public static final String MINESHAFT_CORRIDOR = "mineshaftCorridor";
   public static final String NETHER_BRIDGE = "netherBridge";
   public static ChestGenHooks getInfo(String category) { return new ChestGenHooks(); }
   public Object generateItem(java.util.Random rand) { return null; }
   public Object[] getItems(java.util.Random rand) { return new Object[0]; }
}
