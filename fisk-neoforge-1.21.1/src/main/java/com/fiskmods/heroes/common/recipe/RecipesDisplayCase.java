package com.fiskmods.heroes.common.recipe;

import com.fiskmods.heroes.common.BlockStack;
import com.fiskmods.heroes.common.item.ItemDisplayCase;
import com.fiskmods.heroes.common.item.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Port fiel de RecipesDisplayCase (1.7.10): receita da vitrine de armaduras — lógica original integral. */
public class RecipesDisplayCase extends SHRecipe {
   private final int[][] allowedBlocks = new int[][]{{0, -1}, {0, 1}, {-1, -1}, {1, 0}, {-1, 0}};

   public RecipesDisplayCase() {
   }

   @Override
   public boolean matches(CraftingContainer inventory, Level world) {
      int width = (int)Math.sqrt(slots(inventory));
      ItemStack bottom = null;
      Integer[] casingPos = null;
      List<Integer[]> blocks = new ArrayList<>();

      try {
         for (int i = 0; i < slots(inventory); i++) {
            ItemStack stack = get(inventory, i);
            int row = i % width;
            int column = i / width;
            if (stack != null) {
               if (casingPos == null && stack.getItem() == ModItems.displayCase) {
                  casingPos = new Integer[]{row, column};
                  bottom = get(inventory, (column + 1) * width + row); // fiel: func_70463_b(row, column+1)
               } else {
                  if (!(stack.getItem() instanceof BlockItem)) {
                     return false;
                  }

                  blocks.add(new Integer[]{row, column});
               }
            }
         }
      } catch (Exception e) {
         e.printStackTrace();
      }

      if (casingPos == null) {
         return false;
      }

      for (Integer[] pos : blocks) {
         boolean flag = false;

         for (int[] aint : this.allowedBlocks) {
            if (pos[0] == aint[0] + casingPos[0] && pos[1] == aint[1] + casingPos[1]) {
               flag = true;
               break;
            }
         }

         if (!flag) {
            return false;
         }
      }

      return bottom != null;
   }

   @Override
   public ItemStack craft(CraftingContainer inventory) {
      int width = (int)Math.sqrt(slots(inventory));

      try {
         for (int i = 0; i < slots(inventory); i++) {
            ItemStack stack = get(inventory, i);
            int row = i % width;
            int column = i / width;
            if (stack != null && stack.getItem() == ModItems.displayCase) {
               ItemDisplayCase.DisplayCase casing = new ItemDisplayCase.DisplayCase();
               if (column - 1 >= 0) {
                  casing.setTop(BlockStack.fromItemStack(get(inventory, (column - 1) * width + row)));
                  if (row - 1 >= 0) {
                     casing.setCorners(BlockStack.fromItemStack(get(inventory, (column - 1) * width + row - 1)));
                  }
               }

               if (column + 1 < width) {
                  casing.setBottom(BlockStack.fromItemStack(get(inventory, (column + 1) * width + row)));
               }

               if (row + 1 < width) {
                  casing.setFront(BlockStack.fromItemStack(get(inventory, column * width + row + 1)));
               }

               if (row - 1 >= 0) {
                  casing.setWalls(BlockStack.fromItemStack(get(inventory, column * width + row - 1)));
               }

               ItemStack result = new ItemStack(ModItems.displayCase);
               ItemDisplayCase.setCasing(result, casing);
               return result;
            }
         }
      } catch (Exception e) {
         e.printStackTrace();
      }

      return null;
   }

   @Override
   public int getSize() {
      return 10;
   }

   @Override
   public ItemStack getResult() {
      return new ItemStack(ModItems.displayCase);
   }
}
