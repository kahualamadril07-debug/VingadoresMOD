package com.fiskmods.heroes.common.recipe;

import com.fiskmods.heroes.common.item.ModItems;
import net.minecraft.world.inventory.InventoryCrafting;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.IRecipe;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.level.Level;

public class RecipesChokutoKatana implements IRecipe {
   public RecipesChokutoKatana() {
   }

   public boolean matches(InventoryCrafting inventory, Level world) {
      Item type = null;

      for (int i = 0; i < inventory.getSizeInventory(); i++) {
         ItemStack stack = inventory.getStackInSlot(i);
         if (stack != null) {
            if (type != null || stack.getItem() != ModItems.katana && stack.getItem() != ModItems.chokuto) {
               return false;
            }

            type = stack.getItem();
         }
      }

      return type != null;
   }

   public ItemStack getCraftingResult(InventoryCrafting inventory) {
      for (int i = 0; i < inventory.getSizeInventory(); i++) {
         ItemStack stack = inventory.getStackInSlot(i);
         if (stack != null) {
            ItemStack result = new ItemStack(
               stack.getItem() == ModItems.katana ? ModItems.chokuto : ModItems.katana, stack.stackSize, stack.getMetadata()
            );
            if (stack.hasTagCompound()) {
               result.setTagCompound((CompoundTag)stack.getTagCompound().copy());
            }

            return result;
         }
      }

      return null;
   }

   public int getRecipeSize() {
      return 10;
   }

   public ItemStack getRecipeOutput() {
      return new ItemStack(ModItems.chokuto);
   }
}
