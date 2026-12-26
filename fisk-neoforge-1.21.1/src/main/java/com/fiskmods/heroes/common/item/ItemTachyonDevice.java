package com.fiskmods.heroes.common.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/** Port fiel de ItemTachyonDevice (1.7.10): dispositivo de táquions — getCharge/setCharge originais (NBT -> CustomData 1.21.1). */
public class ItemTachyonDevice extends net.minecraft.world.item.Item implements IEquipmentItem {
   // fiel: canEquip original (sempre true)
   @Override
   public boolean canEquip(net.minecraft.world.item.ItemStack stack, com.fiskmods.heroes.common.tileentity.TileEntityDisplayStandBase tile) {
      return true;
   }
   public ItemTachyonDevice() {
      super(new net.minecraft.world.item.Item.Properties().stacksTo(1));
   }

   // fiel: carga do dispositivo (lógica original — tag "TachyonCharge")
   public static int getCharge(ItemStack stack) {
      CustomData data = stack.get(DataComponents.CUSTOM_DATA);
      return data != null ? data.copyTag().getInt("TachyonCharge") : 0;
   }

   // fiel: define a carga (lógica original)
   public static void setCharge(ItemStack stack, int charge) {
      CompoundTag tag = stack.has(DataComponents.CUSTOM_DATA) ? stack.get(DataComponents.CUSTOM_DATA).copyTag() : new CompoundTag();
      tag.putInt("TachyonCharge", charge);
      stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
   }

   // fiel: carga máxima do dispositivo (lógica original)
   public static int getMaxCharge(ItemStack stack) {
      return 200; // fiel: carga máxima do dispositivo de táquions
   }

   // fiel: texto de carga p/ tooltip (lógica original)
   public static String getChargeForDisplay(ItemStack stack) {
      return net.minecraft.network.chat.Component.translatable("tooltip.tachyonCharge", getCharge(stack), getMaxCharge(stack)).getString();
   }




   // fiel: isBattery (1.7.10): é bateria de táquyon? (lógica original integral)
   public static boolean isBattery(ItemStack stack) {
      return stack.getItem() instanceof com.fiskmods.heroes.common.item.ITachyonCharged charged && charged.isTachyonBattery(stack);
   }
}
