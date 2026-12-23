package com.fiskmods.heroes.common.recipe;

import com.fiskmods.heroes.common.item.ModItems;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

public class RecipesAutomaticQuiver implements IRecipe {
   public RecipesAutomaticQuiver() {
   }

   public boolean func_77569_a(InventoryCrafting inventory, World world) {
      int quiver = 0;
      int hopper = 0;

      for (int i = 0; i < inventory.func_70302_i_(); i++) {
         ItemStack stack = inventory.func_70301_a(i);
         if (stack != null) {
            if (stack.func_77973_b() == ModItems.quiver && stack.func_77960_j() == 0) {
               quiver++;
            } else {
               if (stack.func_77973_b() != Item.func_150898_a(Blocks.field_150438_bZ)) {
                  return false;
               }

               hopper++;
            }
         }
      }

      return quiver == 1 && hopper == 1;
   }

   public ItemStack func_77572_b(InventoryCrafting inventory) {
      for (int i = 0; i < inventory.func_70302_i_(); i++) {
         ItemStack stack = inventory.func_70301_a(i);
         if (stack != null && stack.func_77973_b() == ModItems.quiver) {
            stack = stack.func_77946_l();
            stack.field_77994_a = 1;
            stack.func_77964_b(1);
            return stack;
         }
      }

      return null;
   }

   public int func_77570_a() {
      return 10;
   }

   public ItemStack func_77571_b() {
      return new ItemStack(ModItems.quiver, 1, 1);
   }
}
