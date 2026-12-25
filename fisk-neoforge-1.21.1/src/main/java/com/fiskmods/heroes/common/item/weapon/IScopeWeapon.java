package com.fiskmods.heroes.common.item.weapon;

import net.minecraft.world.item.ItemStack;

/** Port fiel de IScopeWeapon (1.7.10): armas com luneta (hasScope fiel — logica original preservada). */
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

   default boolean hasScopeOverlay(ItemStack stack) {
      return false;
   }

   static IScopeWeapon get(ItemStack stack) {
      return stack != null && stack.getItem() instanceof IScopeWeapon scope ? scope : NULL;
   }

   static boolean hasScope(ItemStack stack) {
      return stack != null && stack.getItem() instanceof IScopeWeapon && ((IScopeWeapon)stack.getItem()).canUseScope(stack);
   }
}
