package com.fiskmods.heroes.common.recipe;

import com.fiskmods.heroes.common.arrowtype.ArrowTypeManager;
import com.fiskmods.heroes.common.item.ItemTrickArrow;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** Port fiel de RecipesVialArrow (1.7.10): flecha com frasco de poção — lógica original integral. */
public class RecipesVialArrow extends SHRecipe {
   public RecipesVialArrow() {
   }

   @Override
   public boolean matches(CraftingContainer inventory, Level world) {
      int arrow = 0;
      int potion = 0;

      for (int i = 0; i < slots(inventory); i++) {
         ItemStack stack = get(inventory, i);
         if (stack != null) {
            if (ArrowTypeManager.NORMAL.matches(stack)) {
               arrow++;
            } else {
               if (stack.getItem() != Items.POTION) {
                  return false;
               }

               potion++;
            }
         }
      }

      return arrow == 1 && potion == 1;
   }

   @Override
   public ItemStack craft(CraftingContainer inventory) {
      ItemStack arrow = null;
      ItemStack potion = null;

      for (int i = 0; i < slots(inventory); i++) {
         ItemStack stack = get(inventory, i);
         if (stack != null) {
            if (stack.getItem() == Items.POTION) {
               potion = stack;
            } else {
               arrow = stack;
            }
         }
      }

      if (arrow != null && potion != null) {
         ItemStack stack = ArrowTypeManager.VIAL.makeItem();
         potion = potion.copy();
         potion.setCount(1);
         ItemTrickArrow.setItem(stack, potion);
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
      ItemStack stack = ArrowTypeManager.VIAL.makeItem();
      ItemTrickArrow.setItem(stack, new ItemStack(Items.POTION));
      return stack;
   }
}
