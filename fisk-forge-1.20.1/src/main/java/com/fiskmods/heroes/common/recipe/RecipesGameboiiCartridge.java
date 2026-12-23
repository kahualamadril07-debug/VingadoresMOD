package com.fiskmods.heroes.common.recipe;

import com.fiskmods.heroes.common.item.ItemGameboii;
import com.fiskmods.heroes.common.item.ItemGameboiiCartridge;
import com.fiskmods.heroes.common.item.ModItems;
import net.minecraft.world.inventory.InventoryCrafting;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.IRecipe;
import net.minecraft.world.level.level.Level;

public class RecipesGameboiiCartridge implements IRecipe {
   public RecipesGameboiiCartridge() {
   }

   public boolean matches(InventoryCrafting inventory, Level world) {
      ItemStack gameboii = null;
      int console = 0;
      int game = 0;

      for (int i = 0; i < inventory.getSizeInventory(); i++) {
         ItemStack stack = inventory.getStackInSlot(i);
         if (stack != null) {
            if (stack.getItem() == ModItems.gameboii) {
               gameboii = stack;
               console++;
            } else {
               if (stack.getItem() != ModItems.gameboiiCartridge) {
                  return false;
               }

               game++;
            }
         }
      }

      return console == 1 && (game == 1 || ItemGameboii.get(gameboii) != null);
   }

   public ItemStack getCraftingResult(InventoryCrafting inventory) {
      ItemStack console = null;
      ItemStack game = null;

      for (int i = 0; i < inventory.getSizeInventory(); i++) {
         ItemStack stack = inventory.getStackInSlot(i);
         if (stack != null) {
            if (stack.getItem() == ModItems.gameboii) {
               console = stack;
            } else {
               game = stack;
            }
         }
      }

      return console != null ? ItemGameboii.set(console.copy(), ItemGameboiiCartridge.get(game)) : null;
   }

   public int getRecipeSize() {
      return 10;
   }

   public ItemStack getRecipeOutput() {
      return new ItemStack(ModItems.gameboii);
   }
}
