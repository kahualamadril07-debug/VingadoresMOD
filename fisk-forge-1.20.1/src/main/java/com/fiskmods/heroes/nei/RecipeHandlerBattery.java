package com.fiskmods.heroes.nei;

import com.fiskmods.heroes.common.compat.ShapedRecipeHandler;
import com.fiskmods.heroes.common.item.ItemSubatomicBattery;
import com.fiskmods.heroes.common.item.ItemTachyonDevice;
import net.minecraft.world.item.ItemStack;

public class RecipeHandlerBattery extends ShapedRecipeHandler {
   public RecipeHandlerBattery() {
   }

   public void loadCraftingRecipes(ItemStack result) {
      if (result.getItem() instanceof ItemSubatomicBattery && ItemSubatomicBattery.getCharge(result) > 0.0F) {
         super.loadCraftingRecipes(new ItemStack(result.getItem()));
      } else if (result.getItem() instanceof ItemTachyonDevice) {
         super.loadCraftingRecipes(new ItemStack(result.getItem(), 1, 1000));
      }
   }

   public void loadUsageRecipes(ItemStack ingredient) {
      if (ingredient.getItem() instanceof ItemSubatomicBattery && ItemSubatomicBattery.getCharge(ingredient) < 1.0F) {
         super.loadUsageRecipes(new ItemStack(ingredient.getItem(), 1, 1000));
      }
   }
}
