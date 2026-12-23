package com.fiskmods.heroes.common.recipe;

import com.fiskmods.heroes.common.arrowtype.ArrowTypeManager;
import com.fiskmods.heroes.common.item.ItemTrickArrow;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

public class RecipesVialArrow implements IRecipe {
   public RecipesVialArrow() {
   }

   public boolean func_77569_a(InventoryCrafting inventory, World world) {
      int arrow = 0;
      int potion = 0;

      for (int i = 0; i < inventory.func_70302_i_(); i++) {
         ItemStack stack = inventory.func_70301_a(i);
         if (stack != null) {
            if (ArrowTypeManager.NORMAL.matches(stack)) {
               arrow++;
            } else {
               if (stack.func_77973_b() != Items.field_151068_bn || ItemPotion.func_77831_g(stack.func_77960_j())) {
                  return false;
               }

               potion++;
            }
         }
      }

      return arrow == 1 && potion == 1;
   }

   public ItemStack func_77572_b(InventoryCrafting inventory) {
      ItemStack arrow = null;
      ItemStack potion = null;

      for (int i = 0; i < inventory.func_70302_i_(); i++) {
         ItemStack stack = inventory.func_70301_a(i);
         if (stack != null) {
            if (stack.func_77973_b() == Items.field_151068_bn) {
               potion = stack;
            } else {
               arrow = stack;
            }
         }
      }

      if (arrow != null && potion != null) {
         ItemStack stack = ArrowTypeManager.VIAL.makeItem();
         potion = potion.func_77946_l();
         potion.func_77964_b(potion.func_77960_j() & -8193 | 16384);
         potion.field_77994_a = 1;
         ItemTrickArrow.setItem(stack, potion);
         return stack;
      } else {
         return null;
      }
   }

   public int func_77570_a() {
      return 10;
   }

   public ItemStack func_77571_b() {
      ItemStack stack = ArrowTypeManager.VIAL.makeItem();
      ItemTrickArrow.setItem(stack, new ItemStack(Items.field_151068_bn, 1, 8192));
      return stack;
   }
}
