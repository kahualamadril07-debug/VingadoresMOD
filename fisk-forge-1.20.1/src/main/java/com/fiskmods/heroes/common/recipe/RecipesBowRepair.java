package com.fiskmods.heroes.common.recipe;

import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.item.weapon.ItemCompoundBow;
import net.minecraft.world.item.Items;
import net.minecraft.world.inventory.InventoryCrafting;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.IRecipe;
import net.minecraft.world.level.level.Level;

public class RecipesBowRepair implements IRecipe {
   public RecipesBowRepair() {
   }

   public boolean matches(InventoryCrafting inventory, Level world) {
      int bow = 0;
      int string = 0;

      for (int i = 0; i < inventory.getSizeInventory(); i++) {
         ItemStack stack = inventory.getStackInSlot(i);
         if (stack != null) {
            if (stack.getItem() == ModItems.compoundBow && ItemCompoundBow.isBroken(stack)) {
               bow++;
            } else {
               if (stack.getItem() != Items.string) {
                  return false;
               }

               string++;
            }
         }
      }

      return bow == 1 && string == 1;
   }

   public ItemStack getCraftingResult(InventoryCrafting inventory) {
      for (int i = 0; i < inventory.getSizeInventory(); i++) {
         ItemStack stack = inventory.getStackInSlot(i);
         if (stack != null && stack.getItem() == ModItems.compoundBow && ItemCompoundBow.isBroken(stack)) {
            return ItemCompoundBow.setBroken(stack.copy(), false);
         }
      }

      return null;
   }

   public int getRecipeSize() {
      return 10;
   }

   public ItemStack getRecipeOutput() {
      return new ItemStack(ModItems.compoundBow);
   }
}
