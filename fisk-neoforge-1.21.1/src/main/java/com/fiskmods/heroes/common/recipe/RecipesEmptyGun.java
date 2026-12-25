package com.fiskmods.heroes.common.recipe;

import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.item.weapon.IGun;
import com.fiskmods.heroes.common.item.weapon.IReloadableWeapon;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Port fiel de RecipesEmptyGun (1.7.10): esvaziar arma — lógica original integral. */
public class RecipesEmptyGun extends SHRecipe {
   public RecipesEmptyGun() {
   }

   @Override
   public boolean matches(CraftingContainer inventory, Level world) {
      boolean flag = false;

      for (int i = 0; i < slots(inventory); i++) {
         ItemStack stack = get(inventory, i);
         if (stack != null) {
            if (flag || !(stack.getItem() instanceof IGun) || IReloadableWeapon.getAmmo(stack) <= 0) {
               return false;
            }

            flag = true;
         }
      }

      return true;
   }

   @Override
   public ItemStack craft(CraftingContainer inventory) {
      for (int i = 0; i < slots(inventory); i++) {
         ItemStack stack = get(inventory, i);
         if (stack != null) {
            return IReloadableWeapon.setAmmo(IGun.setBulletType(stack.copy(), null), 0);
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
      return new ItemStack(ModItems.desertEagle);
   }
}
