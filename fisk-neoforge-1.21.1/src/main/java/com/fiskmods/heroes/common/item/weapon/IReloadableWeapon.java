package com.fiskmods.heroes.common.item.weapon;

/** Port fiel de IReloadableWeapon (1.7.10). */
public interface IReloadableWeapon {

   // fiel: getAmmo/setAmmo (NBT "Ammo" — lógica original integral)
   static int getAmmo(net.minecraft.world.item.ItemStack stack) {
      net.minecraft.nbt.CompoundTag nbt = com.fiskmods.heroes.util.SaveHelper.getTagCopy(stack);
      return nbt != null ? nbt.getShort("Ammo") & 65535 : 0;
   }

   static net.minecraft.world.item.ItemStack setAmmo(net.minecraft.world.item.ItemStack stack, int ammo) {
      com.fiskmods.heroes.util.SaveHelper.getOrCreateTag(stack).putShort("Ammo", (short)ammo);
      return stack;
   }

}
