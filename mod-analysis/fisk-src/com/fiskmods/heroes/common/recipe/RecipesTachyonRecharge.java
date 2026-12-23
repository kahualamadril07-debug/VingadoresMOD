package com.fiskmods.heroes.common.recipe;

import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.item.ItemTachyonDevice;
import com.fiskmods.heroes.common.item.ModItems;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

public class RecipesTachyonRecharge implements IRecipe {
   public RecipesTachyonRecharge() {
   }

   public boolean func_77569_a(InventoryCrafting inventory, World world) {
      int battery = 0;
      int tachyon = 0;

      for (int i = 0; i < inventory.func_70302_i_(); i++) {
         ItemStack stack = inventory.func_70301_a(i);
         if (stack != null) {
            if (stack.func_77973_b() == Item.func_150898_a(ModBlocks.unstableQuantumMatter) && stack.func_77960_j() == 1) {
               tachyon++;
            } else {
               if (!ItemTachyonDevice.isBattery(stack)) {
                  return false;
               }

               battery++;
            }
         }
      }

      return battery == 1 && tachyon > 0;
   }

   public ItemStack func_77572_b(InventoryCrafting inventory) {
      ItemStack battery = null;
      int tachyon = 0;

      for (int i = 0; i < inventory.func_70302_i_(); i++) {
         ItemStack stack = inventory.func_70301_a(i);
         if (stack != null) {
            if (ItemTachyonDevice.isBattery(stack)) {
               battery = stack.func_77946_l();
               battery.field_77994_a = 1;
            } else if (stack.func_77973_b() == Item.func_150898_a(ModBlocks.unstableQuantumMatter) && stack.func_77960_j() == 1) {
               tachyon++;
            }
         }
      }

      if (battery != null) {
         ItemTachyonDevice.setCharge(battery, ItemTachyonDevice.getCharge(battery) + tachyon * 20);
         return battery;
      } else {
         return null;
      }
   }

   public int func_77570_a() {
      return 10;
   }

   public ItemStack func_77571_b() {
      return new ItemStack(ModItems.tachyonDevice);
   }
}
