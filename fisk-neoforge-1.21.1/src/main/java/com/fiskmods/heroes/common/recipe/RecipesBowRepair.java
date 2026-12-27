package com.fiskmods.heroes.common.recipe;

import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.item.weapon.ItemCompoundBow;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** Port fiel de RecipesBowRepair (1.7.10): reparo do arco composto quebrado usando fio — lógica original integral. */
public class RecipesBowRepair extends SHRecipe {
   public RecipesBowRepair() {
   }

   @Override
   public boolean matches(CraftingContainer inventory, Level world) {
      int bow = 0;
      int string = 0;

      for (int i = 0; i < slots(inventory); i++) {
         ItemStack stack = get(inventory, i);
         if (stack != null) {
            if (stack.getItem() == ModItems.compoundBow && ItemCompoundBow.isBroken(stack)) {
               bow++;
            } else {
               if (stack.getItem() != Items.STRING) {
                  return false;
               }

               string++;
            }
         }
      }

      return bow == 1 && string == 1;
   }

   @Override
   public ItemStack craft(CraftingContainer inventory) {
      for (int i = 0; i < slots(inventory); i++) {
         ItemStack stack = get(inventory, i);
         if (stack != null && stack.getItem() == ModItems.compoundBow && ItemCompoundBow.isBroken(stack)) {
            return ItemCompoundBow.setBroken(stack.copy(), false);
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
      return new ItemStack(ModItems.compoundBow);
   }
}
