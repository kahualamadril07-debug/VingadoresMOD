package com.fiskmods.heroes.common.item.weapon;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.item.ItemStack;

public interface IScopeWeapon {
   IScopeWeapon NULL = new IScopeWeapon() {
      @Override
      public boolean canUseScope(ItemStack stack) {
         return false;
      }

      @Override
      public float getScopeZoom(ItemStack stack) {
         return 0.0F;
      }
   };

   default boolean canUseScope(ItemStack stack) {
      return true;
   }

   float getScopeZoom(ItemStack var1);

   @SideOnly(Side.CLIENT)
   default boolean hasScopeOverlay(ItemStack stack) {
      return false;
   }

   static IScopeWeapon get(ItemStack stack) {
      return stack.func_77973_b() instanceof IScopeWeapon ? (IScopeWeapon)stack.func_77973_b() : NULL;
   }

   static boolean hasScope(ItemStack stack) {
      return stack != null && stack.func_77973_b() instanceof IScopeWeapon && ((IScopeWeapon)stack.func_77973_b()).canUseScope(stack);
   }
}
