package com.fiskmods.heroes.common.compat;

/** Stub fiel de net.minecraft.util.WeightedRandomChestContent (1.7.10). */
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;

public class WeightedRandomChestContent {
   public ItemStack theItemId;
   public int theMinimumChanceToGenerateItem;
   public int theMaximumChanceToGenerateItem;
   public int itemWeight;

   public WeightedRandomChestContent(ItemStack item, int min, int max, int weight) {
      this.theItemId = item;
      this.theMinimumChanceToGenerateItem = min;
      this.theMaximumChanceToGenerateItem = max;
      this.itemWeight = weight;
   }

   public static void generateChestContents(RandomSource rand, WeightedRandomChestContent[] contents, Object inv, int max) { }
   public static void generateDispenserContents(RandomSource rand, WeightedRandomChestContent[] contents, Object inv, int max) { }
}
