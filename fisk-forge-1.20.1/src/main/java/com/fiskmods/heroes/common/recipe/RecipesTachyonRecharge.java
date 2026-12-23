package com.fiskmods.heroes.common.recipe;

import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.item.ItemTachyonDevice;
import com.fiskmods.heroes.common.item.ModItems;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;

public class RecipesTachyonRecharge implements Recipe {
   public RecipesTachyonRecharge() {
   }

   public boolean matches(CraftingContainer inventory, Level world) {
      int battery = 0;
      int tachyon = 0;

      for (int i = 0; i < inventory.getSizeInventory(); i++) {
         ItemStack stack = inventory.getStackInSlot(i);
         if (stack != null) {
            if (stack.getItem() == Item.getItemFromBlock(ModBlocks.unstableQuantumMatter) && stack.getDamageValue() == 1) {
               tachyon++;
            } else {
               if (!ItemTachyonDevice.isBattery(stack)) {
                  return false;
               }

               battery++;
            }
         }
      }

      return battery == 1 && tachyon > 0;
   }

   public ItemStack getCraftingResult(CraftingContainer inventory) {
      ItemStack battery = null;
      int tachyon = 0;

      for (int i = 0; i < inventory.getSizeInventory(); i++) {
         ItemStack stack = inventory.getStackInSlot(i);
         if (stack != null) {
            if (ItemTachyonDevice.isBattery(stack)) {
               battery = stack.copy();
               battery.stackSize = 1;
            } else if (stack.getItem() == Item.getItemFromBlock(ModBlocks.unstableQuantumMatter) && stack.getDamageValue() == 1) {
               tachyon++;
            }
         }
      }

      if (battery != null) {
         ItemTachyonDevice.setCharge(battery, ItemTachyonDevice.getCharge(battery) + tachyon * 20);
         return battery;
      } else {
         return null;
      }
   }

   public int getRecipeSize() {
      return 10;
   }

   public ItemStack getRecipeOutput() {
      return new ItemStack(ModItems.tachyonDevice);
   }
}
