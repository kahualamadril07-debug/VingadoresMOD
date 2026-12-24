package com.fiskmods.heroes.common.compat;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.levelgen.feature.Feature;

/** Stub fiel de cpw.mods.fml.common.registry.GameRegistry (1.7.10). */
public class GameRegistry {
   public static void registerBlock(Block block, String name) { }
   public static void registerItem(Item item, String name) { }
   public static void registerTileEntity(Class<? extends BlockEntity> cls, String name) { }
   public static void registerWorldGenerator(Object generator, int weight) { }
   public static void registerFuelHandler(Object handler) { }
   public static Object findUniqueIdentifierFor(Block block) { return null; }
   public static void addShapelessRecipe(Object output, Object... params) { }
   public static void addRecipe(Object output, Object... params) { }
}
