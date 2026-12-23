package com.fiskmods.heroes.common.item.weapon;

import com.fiskmods.heroes.common.hero.Hero;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;

public interface IReloadableWeapon {
   String TAG_AMMO = "Ammo";

   int getReloadTime(ItemStack var1, LivingEntity var2, Hero var3);

   int getMaxAmmo(ItemStack var1);

   default void consumeAmmo(ItemStack stack) {
      int ammo = getAmmo(stack);
      if (ammo > 0) {
         setAmmo(stack, ammo - 1);
      }
   }

   default boolean canReload(ItemStack stack, Player player, Hero hero) {
      return getAmmo(stack) < this.getMaxAmmo(stack);
   }

   default void reload(ItemStack stack, Player player, Hero hero) {
      setAmmo(stack, this.getMaxAmmo(stack));
   }

   static int getAmmo(ItemStack stack) {
      return stack.hasTagCompound() ? stack.getTagCompound().getShort("Ammo") & 65535 : 0;
   }

   static ItemStack setAmmo(ItemStack stack, int ammo) {
      if (!stack.hasTagCompound()) {
         stack.setTagCompound(new CompoundTag());
      }

      stack.getTagCompound().setShort("Ammo", (short)ammo);
      return stack;
   }
}
