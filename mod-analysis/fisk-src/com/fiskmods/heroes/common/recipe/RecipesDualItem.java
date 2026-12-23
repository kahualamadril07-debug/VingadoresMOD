package com.fiskmods.heroes.common.recipe;

import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.item.weapon.IDualOptionalItem;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

public class RecipesDualItem implements IRecipe {
   public RecipesDualItem() {
   }

   public boolean func_77569_a(InventoryCrafting inventory, World world) {
      Item type = null;
      int count = 0;

      for (int i = 0; i < inventory.func_70302_i_(); i++) {
         ItemStack stack = inventory.func_70301_a(i);
         if (stack != null) {
            if (type != null && type != stack.func_77973_b()
               || stack.func_77960_j() != 0
               || !(stack.func_77973_b() instanceof IDualOptionalItem)
               || ((IDualOptionalItem)stack.func_77973_b()).isDual(stack)) {
               return false;
            }

            count++;
         }
      }

      return count == 2;
   }

   public ItemStack func_77572_b(InventoryCrafting inventory) {
      for (int i = 0; i < inventory.func_70302_i_(); i++) {
         ItemStack stack = inventory.func_70301_a(i);
         if (stack != null) {
            return IDualOptionalItem.setDual(new ItemStack(stack.func_77973_b()));
         }
      }

      return null;
   }

   public int func_77570_a() {
      return 10;
   }

   public ItemStack func_77571_b() {
      return new ItemStack(ModItems.katana);
   }
}
