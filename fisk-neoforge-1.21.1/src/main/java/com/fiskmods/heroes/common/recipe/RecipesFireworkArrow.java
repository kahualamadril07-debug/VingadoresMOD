package com.fiskmods.heroes.common.recipe;

import com.fiskmods.heroes.common.arrowtype.ArrowTypeManager;
import com.fiskmods.heroes.common.item.ItemTrickArrow;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** Port fiel de RecipesFireworkArrow (1.7.10): flecha de fogos — lógica original integral. */
public class RecipesFireworkArrow extends SHRecipe {
   public RecipesFireworkArrow() {
   }

   @Override
   public boolean matches(CraftingContainer inventory, Level world) {
      int arrow = 0;
      int firework = 0;

      for (int i = 0; i < slots(inventory); i++) {
         ItemStack stack = get(inventory, i);
         if (stack != null) {
            if (ArrowTypeManager.NORMAL.matches(stack)) {
               arrow++;
            } else {
               if (stack.getItem() != Items.FIREWORK_ROCKET) {
                  return false;
               }

               firework++;
            }
         }
      }

      return arrow == 1 && firework == 1;
   }

   @Override
   public ItemStack craft(CraftingContainer inventory) {
      ItemStack arrow = null;
      ItemStack firework = null;

      for (int i = 0; i < slots(inventory); i++) {
         ItemStack stack = get(inventory, i);
         if (stack != null) {
            if (stack.getItem() == Items.FIREWORK_ROCKET) {
               firework = stack;
            } else {
               arrow = stack;
            }
         }
      }

      if (arrow != null && firework != null) {
         ItemStack stack = ArrowTypeManager.FIREWORK.makeItem();
         firework = firework.copy();
         firework.setCount(1);
         ItemTrickArrow.setItem(stack, firework);
         return stack;
      } else {
         return null;
      }
   }

   @Override
   public int getSize() {
      return 10;
   }

   @Override
   public ItemStack getResult() {
      return ArrowTypeManager.FIREWORK.makeItem();
   }
}
