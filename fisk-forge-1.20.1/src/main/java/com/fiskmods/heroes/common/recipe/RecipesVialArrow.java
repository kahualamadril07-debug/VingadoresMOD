package com.fiskmods.heroes.common.recipe;

import com.fiskmods.heroes.common.arrowtype.ArrowTypeManager;
import com.fiskmods.heroes.common.item.ItemTrickArrow;
import net.minecraft.world.item.Items;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;

public class RecipesVialArrow implements Recipe {
   public RecipesVialArrow() {
   }

   public boolean matches(CraftingContainer inventory, Level world) {
      int arrow = 0;
      int potion = 0;

      for (int i = 0; i < inventory.getSizeInventory(); i++) {
         ItemStack stack = inventory.getStackInSlot(i);
         if (stack != null) {
            if (ArrowTypeManager.NORMAL.matches(stack)) {
               arrow++;
            } else {
               if (stack.getItem() != Items.potionitem || ItemPotion.isSplash(stack.getDamageValue())) {
                  return false;
               }

               potion++;
            }
         }
      }

      return arrow == 1 && potion == 1;
   }

   public ItemStack getCraftingResult(CraftingContainer inventory) {
      ItemStack arrow = null;
      ItemStack potion = null;

      for (int i = 0; i < inventory.getSizeInventory(); i++) {
         ItemStack stack = inventory.getStackInSlot(i);
         if (stack != null) {
            if (stack.getItem() == Items.potionitem) {
               potion = stack;
            } else {
               arrow = stack;
            }
         }
      }

      if (arrow != null && potion != null) {
         ItemStack stack = ArrowTypeManager.VIAL.makeItem();
         potion = potion.copy();
         potion.setMetadata(potion.getDamageValue() & -8193 | 16384);
         potion.stackSize = 1;
         ItemTrickArrow.setItem(stack, potion);
         return stack;
      } else {
         return null;
      }
   }

   public int getRecipeSize() {
      return 10;
   }

   public ItemStack getRecipeOutput() {
      ItemStack stack = ArrowTypeManager.VIAL.makeItem();
      ItemTrickArrow.setItem(stack, new ItemStack(Items.potionitem, 1, 8192));
      return stack;
   }
}
