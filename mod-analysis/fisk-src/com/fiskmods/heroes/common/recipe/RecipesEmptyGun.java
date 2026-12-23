package com.fiskmods.heroes.common.recipe;

import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.item.weapon.IGun;
import com.fiskmods.heroes.common.item.weapon.IReloadableWeapon;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

public class RecipesEmptyGun implements IRecipe {
   public RecipesEmptyGun() {
   }

   public boolean func_77569_a(InventoryCrafting inventory, World world) {
      boolean flag = false;

      for (int i = 0; i < inventory.func_70302_i_(); i++) {
         ItemStack stack = inventory.func_70301_a(i);
         if (stack != null) {
            if (flag || !(stack.func_77973_b() instanceof IGun) || IReloadableWeapon.getAmmo(stack) <= 0) {
               return false;
            }

            flag = true;
         }
      }

      return true;
   }

   public ItemStack func_77572_b(InventoryCrafting inventory) {
      for (int i = 0; i < inventory.func_70302_i_(); i++) {
         ItemStack stack = inventory.func_70301_a(i);
         if (stack != null) {
            return IReloadableWeapon.setAmmo(IGun.setBulletType(stack.func_77946_l(), null), 0);
         }
      }

      return null;
   }

   public int func_77570_a() {
      return 10;
   }

   public ItemStack func_77571_b() {
      return new ItemStack(ModItems.desertEagle);
   }
}
