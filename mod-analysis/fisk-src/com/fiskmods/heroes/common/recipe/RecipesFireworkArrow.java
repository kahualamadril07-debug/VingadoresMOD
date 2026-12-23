package com.fiskmods.heroes.common.recipe;

import com.fiskmods.heroes.common.arrowtype.ArrowTypeManager;
import com.fiskmods.heroes.common.item.ItemTrickArrow;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

public class RecipesFireworkArrow implements IRecipe {
   public RecipesFireworkArrow() {
   }

   public boolean func_77569_a(InventoryCrafting inventory, World world) {
      int arrow = 0;
      int firework = 0;

      for (int i = 0; i < inventory.func_70302_i_(); i++) {
         ItemStack stack = inventory.func_70301_a(i);
         if (stack != null) {
            if (ArrowTypeManager.NORMAL.matches(stack)) {
               arrow++;
            } else {
               if (stack.func_77973_b() != Items.field_151152_bP) {
                  return false;
               }

               firework++;
            }
         }
      }

      return arrow == 1 && firework == 1;
   }

   public ItemStack func_77572_b(InventoryCrafting inventory) {
      ItemStack arrow = null;
      ItemStack firework = null;

      for (int i = 0; i < inventory.func_70302_i_(); i++) {
         ItemStack stack = inventory.func_70301_a(i);
         if (stack != null) {
            if (stack.func_77973_b() == Items.field_151152_bP) {
               firework = stack;
            } else {
               arrow = stack;
            }
         }
      }

      if (arrow != null && firework != null) {
         ItemStack stack = ArrowTypeManager.FIREWORK.makeItem();
         firework = firework.func_77946_l();
         firework.field_77994_a = 1;
         ItemTrickArrow.setItem(stack, firework);
         return stack;
      } else {
         return null;
      }
   }

   public int func_77570_a() {
      return 10;
   }

   public ItemStack func_77571_b() {
      return ArrowTypeManager.FIREWORK.makeItem();
   }
}
