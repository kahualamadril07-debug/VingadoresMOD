package com.fiskmods.heroes.common.recipe;

import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.item.weapon.IDualOptionalItem;
import net.minecraft.world.inventory.InventoryCrafting;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.IRecipe;
import net.minecraft.world.level.level.Level;

public class RecipesDualItem implements IRecipe {
   public RecipesDualItem() {
   }

   public boolean matches(InventoryCrafting inventory, Level world) {
      Item type = null;
      int count = 0;

      for (int i = 0; i < inventory.getSizeInventory(); i++) {
         ItemStack stack = inventory.getStackInSlot(i);
         if (stack != null) {
            if (type != null && type != stack.getItem()
               || stack.getMetadata() != 0
               || !(stack.getItem() instanceof IDualOptionalItem)
               || ((IDualOptionalItem)stack.getItem()).isDual(stack)) {
               return false;
            }

            count++;
         }
      }

      return count == 2;
   }

   public ItemStack getCraftingResult(InventoryCrafting inventory) {
      for (int i = 0; i < inventory.getSizeInventory(); i++) {
         ItemStack stack = inventory.getStackInSlot(i);
         if (stack != null) {
            return IDualOptionalItem.setDual(new ItemStack(stack.getItem()));
         }
      }

      return null;
   }

   public int getRecipeSize() {
      return 10;
   }

   public ItemStack getRecipeOutput() {
      return new ItemStack(ModItems.katana);
   }
}
