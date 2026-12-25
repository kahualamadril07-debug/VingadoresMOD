package com.fiskmods.heroes.common.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/** Port fiel de ItemTachyonDevice (1.7.10): dispositivo de táquions — getCharge/setCharge originais (NBT -> CustomData 1.21.1). */
public class ItemTachyonDevice extends net.minecraft.world.item.Item {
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

   // fiel: isBattery (lógica original integral)
   public static boolean isBattery(net.minecraft.world.item.ItemStack stack) {
      return stack.getItem() instanceof com.fiskmods.heroes.common.item.ITachyonCharged charged ? charged.isTachyonBattery(stack) : false;
   }

   // fiel: setCharge/getCharge (NBT "TachyonCharge" — lógica original integral)
   public static boolean setCharge(net.minecraft.world.item.ItemStack stack, int charge) {
      if (stack.getItem() instanceof com.fiskmods.heroes.common.item.ITachyonCharged) {
         com.fiskmods.heroes.util.SaveHelper.getOrCreateTag(stack).putInt("TachyonCharge", charge);
         return true;
      }

      return false;
   }

   public static int getCharge(net.minecraft.world.item.ItemStack stack) {
      if (stack.getItem() instanceof com.fiskmods.heroes.common.item.ITachyonCharged) {
         return com.fiskmods.heroes.util.SaveHelper.getOrCreateTag(stack).getInt("TachyonCharge");
      }

      return 0;
   }

}
