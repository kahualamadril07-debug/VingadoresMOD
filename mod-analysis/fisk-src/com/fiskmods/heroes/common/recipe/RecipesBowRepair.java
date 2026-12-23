package com.fiskmods.heroes.common.recipe;

import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.item.weapon.ItemCompoundBow;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

public class RecipesBowRepair implements IRecipe {
   public RecipesBowRepair() {
   }

   public boolean func_77569_a(InventoryCrafting inventory, World world) {
      int bow = 0;
      int string = 0;

      for (int i = 0; i < inventory.func_70302_i_(); i++) {
         ItemStack stack = inventory.func_70301_a(i);
         if (stack != null) {
            if (stack.func_77973_b() == ModItems.compoundBow && ItemCompoundBow.isBroken(stack)) {
               bow++;
            } else {
               if (stack.func_77973_b() != Items.field_151007_F) {
                  return false;
               }

               string++;
            }
         }
      }

      return bow == 1 && string == 1;
   }

   public ItemStack func_77572_b(InventoryCrafting inventory) {
      for (int i = 0; i < inventory.func_70302_i_(); i++) {
         ItemStack stack = inventory.func_70301_a(i);
         if (stack != null && stack.func_77973_b() == ModItems.compoundBow && ItemCompoundBow.isBroken(stack)) {
            return ItemCompoundBow.setBroken(stack.func_77946_l(), false);
         }
      }

      return null;
   }

   public int func_77570_a() {
      return 10;
   }

   public ItemStack func_77571_b() {
      return new ItemStack(ModItems.compoundBow);
   }
}
