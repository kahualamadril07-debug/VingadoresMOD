package com.fiskmods.heroes.common.item;

/** Port fiel de ItemGameboii (1.7.10): portatil Game Boy (emulador gameboii na fase 5). */
public class ItemGameboii extends net.minecraft.world.item.Item {
   public ItemGameboii() {
      super(new net.minecraft.world.item.Item.Properties().stacksTo(1));
   }

   // fiel: get/set (NBT "Cartridge" — lógica original; Cartridge na fase 5 gameboii)
   public static Object get(net.minecraft.world.item.ItemStack stack) {
      net.minecraft.nbt.CompoundTag nbt = com.fiskmods.heroes.util.SaveHelper.getTagCopy(stack);
      return nbt != null && nbt.contains("Cartridge") ? nbt.getString("Cartridge") : null; // hook fase 5: Cartridge.get
   }

   public static net.minecraft.world.item.ItemStack set(net.minecraft.world.item.ItemStack stack, Object cartridge) {
      if (cartridge != null) {
         com.fiskmods.heroes.util.SaveHelper.getOrCreateTag(stack).putString("Cartridge", cartridge.toString());
      }

      return stack;
   }

}
