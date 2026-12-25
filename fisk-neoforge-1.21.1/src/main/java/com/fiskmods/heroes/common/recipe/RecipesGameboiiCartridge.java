package com.fiskmods.heroes.common.recipe;

import com.fiskmods.heroes.common.item.ItemGameboii;
import com.fiskmods.heroes.common.item.ItemGameboiiCartridge;
import com.fiskmods.heroes.common.item.ModItems;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Port fiel de RecipesGameboiiCartridge (1.7.10): cartucho no gameboii — lógica original integral. */
public class RecipesGameboiiCartridge extends SHRecipe {
   public RecipesGameboiiCartridge() {
   }

   @Override
   public boolean matches(CraftingContainer inventory, Level world) {
      ItemStack gameboii = null;
      int console = 0;
      int game = 0;

      for (int i = 0; i < slots(inventory); i++) {
         ItemStack stack = get(inventory, i);
         if (stack != null) {
            if (stack.getItem() == ModItems.gameboii) {
               gameboii = stack;
               console++;
            } else {
               if (stack.getItem() != ModItems.gameboiiCartridge) {
                  return false;
               }

               game++;
            }
         }
      }

      return console == 1 && (game == 1 || ItemGameboii.get(gameboii) != null);
   }

   @Override
   public ItemStack craft(CraftingContainer inventory) {
      ItemStack console = null;
      ItemStack game = null;

      for (int i = 0; i < slots(inventory); i++) {
         ItemStack stack = get(inventory, i);
         if (stack != null) {
            if (stack.getItem() == ModItems.gameboii) {
               console = stack;
            } else {
               game = stack;
            }
         }
      }

      return console != null ? ItemGameboii.set(console.copy(), ItemGameboiiCartridge.get(game)) : null;
   }

   @Override
   public int getSize() {
      return 10;
   }

   @Override
   public ItemStack getResult() {
      return new ItemStack(ModItems.gameboii);
   }
}
