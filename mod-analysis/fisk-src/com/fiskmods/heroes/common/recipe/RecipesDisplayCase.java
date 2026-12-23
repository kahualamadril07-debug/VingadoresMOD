package com.fiskmods.heroes.common.recipe;

import com.fiskmods.heroes.common.BlockStack;
import com.fiskmods.heroes.common.item.ItemDisplayCase;
import com.fiskmods.heroes.common.item.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

public class RecipesDisplayCase implements IRecipe {
   private final int[][] allowedBlocks = new int[][]{{0, -1}, {0, 1}, {-1, -1}, {1, 0}, {-1, 0}};

   public RecipesDisplayCase() {
   }

   public boolean func_77569_a(InventoryCrafting inventory, World world) {
      int width = (int)Math.sqrt(inventory.func_70302_i_());
      ItemStack bottom = null;
      Integer[] casingPos = null;
      List<Integer[]> blocks = new ArrayList<>();

      try {
         for (int i = 0; i < inventory.func_70302_i_(); i++) {
            ItemStack stack = inventory.func_70301_a(i);
            int row = i % width;
            int column = i / width;
            if (stack != null) {
               if (casingPos == null && stack.func_77973_b() == ModItems.displayCase) {
                  casingPos = new Integer[]{row, column};
                  bottom = inventory.func_70463_b(row, column + 1);
               } else {
                  if (!(stack.func_77973_b() instanceof ItemBlock)) {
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

   public ItemStack func_77572_b(InventoryCrafting inventory) {
      int width = (int)Math.sqrt(inventory.func_70302_i_());

      try {
         for (int i = 0; i < inventory.func_70302_i_(); i++) {
            ItemStack stack = inventory.func_70301_a(i);
            int row = i % width;
            int column = i / width;
            if (stack != null && stack.func_77973_b() == ModItems.displayCase) {
               ItemDisplayCase.DisplayCase casing = new ItemDisplayCase.DisplayCase();
               if (column - 1 >= 0) {
                  casing.setTop(BlockStack.fromItemStack(inventory.func_70463_b(row, column - 1)));
                  if (row - 1 >= 0) {
                     casing.setCorners(BlockStack.fromItemStack(inventory.func_70463_b(row - 1, column - 1)));
                  }
               }

               if (column + 1 < width) {
                  casing.setBottom(BlockStack.fromItemStack(inventory.func_70463_b(row, column + 1)));
               }

               if (row + 1 < width) {
                  casing.setFront(BlockStack.fromItemStack(inventory.func_70463_b(row + 1, column)));
               }

               if (row - 1 >= 0) {
                  casing.setWalls(BlockStack.fromItemStack(inventory.func_70463_b(row - 1, column)));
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

   public int func_77570_a() {
      return 10;
   }

   public ItemStack func_77571_b() {
      return new ItemStack(ModItems.displayCase);
   }
}
