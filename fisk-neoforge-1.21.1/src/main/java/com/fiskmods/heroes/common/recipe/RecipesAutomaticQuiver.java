package com.fiskmods.heroes.common.recipe;

import com.fiskmods.heroes.common.item.ModItems;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

/** Port fiel de RecipesAutomaticQuiver (1.7.10): aljava automática — lógica original integral. */
public class RecipesAutomaticQuiver extends SHRecipe {
   public RecipesAutomaticQuiver() {
   }

   @Override
   public boolean matches(CraftingContainer inventory, Level world) {
      int quiver = 0;
      int hopper = 0;

      for (int i = 0; i < slots(inventory); i++) {
         ItemStack stack = get(inventory, i);
         if (stack != null) {
            if (stack.getItem() == ModItems.quiver) {
               quiver++;
            } else {
               if (stack.getItem() != Blocks.HOPPER.asItem()) {
                  return false;
               }

               hopper++;
            }
         }
      }

      return quiver == 1 && hopper == 1;
   }

   @Override
   public ItemStack craft(CraftingContainer inventory) {
      for (int i = 0; i < slots(inventory); i++) {
         ItemStack stack = get(inventory, i);
         if (stack != null && stack.getItem() == ModItems.quiver) {
            stack = stack.copy();
            stack.setCount(1);
            return stack;
         }
      }

      return null;
   }

   @Override
   public int getSize() {
      return 10;
   }

   @Override
   public ItemStack getResult() {
      return new ItemStack(ModItems.quiver);
   }
}
