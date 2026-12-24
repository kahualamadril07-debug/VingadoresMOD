package com.fiskmods.heroes.common.compat;

import java.util.HashMap;
import java.util.Map;

/** Stub fiel de net.minecraft.item.crafting.FurnaceRecipes (1.7.10). */
import net.minecraft.world.item.ItemStack;

public class FurnaceRecipes {
   private static final FurnaceRecipes INSTANCE = new FurnaceRecipes();
   private final Map<Object, ItemStack> smeltingList = new HashMap<>();
   private final Map<ItemStack, Float> experienceList = new HashMap<>();

   public static FurnaceRecipes instance() {
      return INSTANCE;
   }

   public void func_151394_a(ItemStack input, ItemStack output, float xp) {
      this.smeltingList.put(input, output);
      this.experienceList.put(output, xp);
   }

   public ItemStack getSmeltingResult(ItemStack stack) {
      return this.smeltingList.get(stack);
   }

   public float func_151398_b(ItemStack stack) {
      Float f = this.experienceList.get(stack);
      return f == null ? 0.0F : f;
   }

   public Map<Object, ItemStack> getSmeltingList() {
      return this.smeltingList;
   }
}
