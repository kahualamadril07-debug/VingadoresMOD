package com.fiskmods.heroes.common.recipe;

import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.item.ItemPizza;
import com.fiskmods.heroes.common.recipe.pizza.Pizza;
import net.minecraft.world.item.Items;
import net.minecraft.world.inventory.InventoryCrafting;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.IRecipe;
import net.minecraft.world.level.level.Level;

public class RecipesPizzaBox implements IRecipe {
   public RecipesPizzaBox() {
   }

   public boolean matches(InventoryCrafting inventory, Level world) {
      for (int i = 0; i < inventory.getSizeInventory(); i++) {
         ItemStack stack = inventory.getStackInSlot(i);
         if (stack == null || stack.getItem() != (i == 4 ? Item.getItemFromBlock(ModBlocks.pizza) : Items.paper)) {
            return false;
         }
      }

      return true;
   }

   public ItemStack getCraftingResult(InventoryCrafting inventory) {
      ItemStack stack = new ItemStack(ModBlocks.boxedPizza);
      Pizza pizza = ItemPizza.get(inventory.getStackInSlot(4));
      if (pizza != null) {
         ItemPizza.set(stack, pizza);
      }

      return stack;
   }

   public int getRecipeSize() {
      return 10;
   }

   public ItemStack getRecipeOutput() {
      return new ItemStack(ModBlocks.boxedPizza);
   }
}
