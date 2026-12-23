package com.fiskmods.heroes.common.recipe;

import com.fiskmods.heroes.common.item.ModItems;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.inventory.InventoryCrafting;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.IRecipe;
import net.minecraft.world.level.level.Level;

public class RecipesAutomaticQuiver implements IRecipe {
   public RecipesAutomaticQuiver() {
   }

   public boolean matches(InventoryCrafting inventory, Level world) {
      int quiver = 0;
      int hopper = 0;

      for (int i = 0; i < inventory.getSizeInventory(); i++) {
         ItemStack stack = inventory.getStackInSlot(i);
         if (stack != null) {
            if (stack.getItem() == ModItems.quiver && stack.getMetadata() == 0) {
               quiver++;
            } else {
               if (stack.getItem() != Item.getItemFromBlock(Blocks.hopper)) {
                  return false;
               }

               hopper++;
            }
         }
      }

      return quiver == 1 && hopper == 1;
   }

   public ItemStack getCraftingResult(InventoryCrafting inventory) {
      for (int i = 0; i < inventory.getSizeInventory(); i++) {
         ItemStack stack = inventory.getStackInSlot(i);
         if (stack != null && stack.getItem() == ModItems.quiver) {
            stack = stack.copy();
            stack.stackSize = 1;
            stack.setMetadata(1);
            return stack;
         }
      }

      return null;
   }

   public int getRecipeSize() {
      return 10;
   }

   public ItemStack getRecipeOutput() {
      return new ItemStack(ModItems.quiver, 1, 1);
   }
}
