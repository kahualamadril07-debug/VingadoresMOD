package com.fiskmods.heroes.common.recipe;

import com.fiskmods.heroes.util.FiskServerUtils;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import net.minecraft.world.item.ItemStack;

/** Port fiel de AlloyRecipes (1.7.10): receitas de liga do forno — lógica original integral. */
public enum AlloyRecipes {
   INSTANCE;

   private final Map<AlloyRecipes.AlloyRecipe, ItemStack> alloyList = new HashMap<>();
   private final Map<ItemStack, Float> alloyExperience = new HashMap<>();

   AlloyRecipes() {
   }

   public void addAlloyRecipe(Object input1, Object input2, ItemStack stack, float experience) {
      ItemStack ingred1 = FiskServerUtils.getStackFrom(input1);
      ItemStack ingred2 = FiskServerUtils.getStackFrom(input2);
      if (this.getSmeltingResult(ingred1, ingred2) != null) {
         com.mojang.logging.LogUtils.getLogger().info("Ignored alloying recipe with conflicting input: {},{} = {}", ingred1, ingred2, stack);
      } else {
         this.alloyList.put(new AlloyRecipes.AlloyRecipe(ingred1, ingred2, stack), stack);
         this.alloyExperience.put(stack, experience);
      }
   }

   public AlloyRecipes.AlloyRecipe getAlloy(ItemStack input1, ItemStack input2) {
      for (Entry<AlloyRecipes.AlloyRecipe, ItemStack> entry : this.alloyList.entrySet()) {
         if (this.compareItemStacks(input1, input2, entry.getKey()) || this.compareItemStacks(input2, input1, entry.getKey())) {
            return entry.getKey();
         }
      }

      return null;
   }

   public ItemStack getSmeltingResult(ItemStack input1, ItemStack input2) {
      AlloyRecipes.AlloyRecipe alloy = this.getAlloy(input1, input2);
      return alloy != null ? alloy.output : null;
   }

   public float getSmeltingExperience(ItemStack stack) {
      // fiel: ret = stack.getItem().getSmeltingExperience(stack) — 1.21.1 sem método; cai na lista (comportamento fiel do fallback)
      for (Entry<ItemStack, Float> entry : this.alloyExperience.entrySet()) {
         if (this.compareItemStacks(stack, entry.getKey())) {
            return entry.getValue();
         }
      }

      return 0.0F;
   }

   private boolean compareItemStacks(ItemStack input1, ItemStack input2, AlloyRecipes.AlloyRecipe alloy) {
      return this.compareItemStacks(input1, alloy.input1) && this.compareItemStacks(input2, alloy.input2);
   }

   private boolean compareItemStacks(ItemStack stack1, ItemStack stack2) {
      return stack1 == stack2
         || stack1 != null
            && stack2 != null
            && stack2.getItem() == stack1.getItem()
            && stack1.getCount() >= stack2.getCount();
   }

   public Map<AlloyRecipes.AlloyRecipe, ItemStack> getSmeltingList() {
      return this.alloyList;
   }

   public class AlloyRecipe {
      public final ItemStack input1;
      public final ItemStack input2;
      public final ItemStack output;

      public AlloyRecipe(ItemStack ingredient1, ItemStack ingredient2, ItemStack result) {
         this.input1 = ingredient1;
         this.input2 = ingredient2;
         this.output = result;
      }

      @Override
      public int hashCode() {
         return Objects.hash(this.input1, this.input2);
      }

      @Override
      public String toString() {
         return String.format("Alloy[%s + %s = %s]", this.input1, this.input2, this.output);
      }
   }
}
