package com.fiskmods.heroes.common.item.weapon;

import com.fiskmods.heroes.common.hero.Hero;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

public interface IReloadableWeapon {
   String TAG_AMMO = "Ammo";

   int getReloadTime(ItemStack var1, EntityLivingBase var2, Hero var3);

   int getMaxAmmo(ItemStack var1);

   default void consumeAmmo(ItemStack stack) {
      int ammo = getAmmo(stack);
      if (ammo > 0) {
         setAmmo(stack, ammo - 1);
      }
   }

   default boolean canReload(ItemStack stack, EntityPlayer player, Hero hero) {
      return getAmmo(stack) < this.getMaxAmmo(stack);
   }

   default void reload(ItemStack stack, EntityPlayer player, Hero hero) {
      setAmmo(stack, this.getMaxAmmo(stack));
   }

   static int getAmmo(ItemStack stack) {
      return stack.func_77942_o() ? stack.func_77978_p().func_74765_d("Ammo") & 65535 : 0;
   }

   static ItemStack setAmmo(ItemStack stack, int ammo) {
      if (!stack.func_77942_o()) {
         stack.func_77982_d(new NBTTagCompound());
      }

      stack.func_77978_p().func_74777_a("Ammo", (short)ammo);
      return stack;
   }
}
