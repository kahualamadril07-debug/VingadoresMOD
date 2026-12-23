package com.fiskmods.heroes.common.recipe;

import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.item.weapon.IGun;
import com.fiskmods.heroes.common.item.weapon.IReloadableWeapon;
import net.minecraft.world.inventory.InventoryCrafting;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.IRecipe;
import net.minecraft.world.level.level.Level;

public class RecipesEmptyGun implements IRecipe {
   public RecipesEmptyGun() {
   }

   public boolean matches(InventoryCrafting inventory, Level world) {
      boolean flag = false;

      for (int i = 0; i < inventory.getSizeInventory(); i++) {
         ItemStack stack = inventory.getStackInSlot(i);
         if (stack != null) {
            if (flag || !(stack.getItem() instanceof IGun) || IReloadableWeapon.getAmmo(stack) <= 0) {
               return false;
            }

            flag = true;
         }
      }

      return true;
   }

   public ItemStack getCraftingResult(InventoryCrafting inventory) {
      for (int i = 0; i < inventory.getSizeInventory(); i++) {
         ItemStack stack = inventory.getStackInSlot(i);
         if (stack != null) {
            return IReloadableWeapon.setAmmo(IGun.setBulletType(stack.copy(), null), 0);
         }
      }

      return null;
   }

   public int getRecipeSize() {
      return 10;
   }

   public ItemStack getRecipeOutput() {
      return new ItemStack(ModItems.desertEagle);
   }
}
