package com.fiskmods.heroes.common.recipe;

import com.fiskmods.heroes.common.arrowtype.ArrowTypeManager;
import com.fiskmods.heroes.common.item.ItemTrickArrow;
import net.minecraft.world.item.Items;
import net.minecraft.world.inventory.InventoryCrafting;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.IRecipe;
import net.minecraft.world.level.level.Level;

public class RecipesFireworkArrow implements IRecipe {
   public RecipesFireworkArrow() {
   }

   public boolean matches(InventoryCrafting inventory, Level world) {
      int arrow = 0;
      int firework = 0;

      for (int i = 0; i < inventory.getSizeInventory(); i++) {
         ItemStack stack = inventory.getStackInSlot(i);
         if (stack != null) {
            if (ArrowTypeManager.NORMAL.matches(stack)) {
               arrow++;
            } else {
               if (stack.getItem() != Items.fireworks) {
                  return false;
               }

               firework++;
            }
         }
      }

      return arrow == 1 && firework == 1;
   }

   public ItemStack getCraftingResult(InventoryCrafting inventory) {
      ItemStack arrow = null;
      ItemStack firework = null;

      for (int i = 0; i < inventory.getSizeInventory(); i++) {
         ItemStack stack = inventory.getStackInSlot(i);
         if (stack != null) {
            if (stack.getItem() == Items.fireworks) {
               firework = stack;
            } else {
               arrow = stack;
            }
         }
      }

      if (arrow != null && firework != null) {
         ItemStack stack = ArrowTypeManager.FIREWORK.makeItem();
         firework = firework.copy();
         firework.stackSize = 1;
         ItemTrickArrow.setItem(stack, firework);
         return stack;
      } else {
         return null;
      }
   }

   public int getRecipeSize() {
      return 10;
   }

   public ItemStack getRecipeOutput() {
      return ArrowTypeManager.FIREWORK.makeItem();
   }
}
