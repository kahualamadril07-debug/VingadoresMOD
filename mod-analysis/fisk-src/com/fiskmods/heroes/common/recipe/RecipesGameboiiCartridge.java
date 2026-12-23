package com.fiskmods.heroes.common.recipe;

import com.fiskmods.heroes.common.item.ItemGameboii;
import com.fiskmods.heroes.common.item.ItemGameboiiCartridge;
import com.fiskmods.heroes.common.item.ModItems;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

public class RecipesGameboiiCartridge implements IRecipe {
   public RecipesGameboiiCartridge() {
   }

   public boolean func_77569_a(InventoryCrafting inventory, World world) {
      ItemStack gameboii = null;
      int console = 0;
      int game = 0;

      for (int i = 0; i < inventory.func_70302_i_(); i++) {
         ItemStack stack = inventory.func_70301_a(i);
         if (stack != null) {
            if (stack.func_77973_b() == ModItems.gameboii) {
               gameboii = stack;
               console++;
            } else {
               if (stack.func_77973_b() != ModItems.gameboiiCartridge) {
                  return false;
               }

               game++;
            }
         }
      }

      return console == 1 && (game == 1 || ItemGameboii.get(gameboii) != null);
   }

   public ItemStack func_77572_b(InventoryCrafting inventory) {
      ItemStack console = null;
      ItemStack game = null;

      for (int i = 0; i < inventory.func_70302_i_(); i++) {
         ItemStack stack = inventory.func_70301_a(i);
         if (stack != null) {
            if (stack.func_77973_b() == ModItems.gameboii) {
               console = stack;
            } else {
               game = stack;
            }
         }
      }

      return console != null ? ItemGameboii.set(console.func_77946_l(), ItemGameboiiCartridge.get(game)) : null;
   }

   public int func_77570_a() {
      return 10;
   }

   public ItemStack func_77571_b() {
      return new ItemStack(ModItems.gameboii);
   }
}
