package com.fiskmods.heroes.nei;

import codechicken.nei.recipe.ShapedRecipeHandler;
import com.fiskmods.heroes.common.item.ItemSubatomicBattery;
import com.fiskmods.heroes.common.item.ItemTachyonDevice;
import net.minecraft.item.ItemStack;

public class RecipeHandlerBattery extends ShapedRecipeHandler {
   public RecipeHandlerBattery() {
   }

   public void loadCraftingRecipes(ItemStack result) {
      if (result.func_77973_b() instanceof ItemSubatomicBattery && ItemSubatomicBattery.getCharge(result) > 0.0F) {
         super.loadCraftingRecipes(new ItemStack(result.func_77973_b()));
      } else if (result.func_77973_b() instanceof ItemTachyonDevice) {
         super.loadCraftingRecipes(new ItemStack(result.func_77973_b(), 1, 1000));
      }
   }

   public void loadUsageRecipes(ItemStack ingredient) {
      if (ingredient.func_77973_b() instanceof ItemSubatomicBattery && ItemSubatomicBattery.getCharge(ingredient) < 1.0F) {
         super.loadUsageRecipes(new ItemStack(ingredient.func_77973_b(), 1, 1000));
      }
   }
}
