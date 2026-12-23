package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.tileentity.TileEntityDisplayStandBase;
import java.util.List;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.client.resources.language.I18n;

public class ItemTachyonDevice extends ItemUntextured implements ITachyonCharged, IEquipmentItem {
   public ItemTachyonDevice() {
      this.setMaxStackSize(1);
   }

   @Override
   public int getTachyonMaxCharge(ItemStack stack) {
      return 1000;
   }

   @Override
   public boolean isTachyonBattery(ItemStack stack) {
      return true;
   }

   @Override
   public boolean renderTachyonBar(ItemStack stack) {
      return true;
   }

   @Override
   public boolean canEquip(ItemStack stack, TileEntityDisplayStandBase tile) {
      return true;
   }

   public void addInformation(ItemStack stack, Player player, List list, boolean b) {
      if (this.renderTachyonBar(stack)) {
         list.add(getChargeForDisplay(stack));
      }
   }

   public static String getChargeForDisplay(ItemStack stack) {
      return Language.translateToLocalFormatted("tooltip.tachyonCharge", new Object[]{getCharge(stack), getMaxCharge(stack)});
   }

   public static int getCharge(ItemStack stack) {
      if (stack.getItem() instanceof ITachyonCharged) {
         if (stack.getItem() instanceof ItemTachyonDevice && (!stack.hasTagCompound() || !stack.getTagCompound().hasKey("TachyonCharge", 3))) {
            setCharge(stack, getMaxCharge(stack) - stack.getMetadata());
            stack.setMetadata(0);
         }

         if (stack.hasTagCompound()) {
            return stack.getTagCompound().getInteger("TachyonCharge");
         }
      }

      return 0;
   }

   public static boolean setCharge(ItemStack stack, int charge) {
      if (stack.getItem() instanceof ITachyonCharged) {
         if (!stack.hasTagCompound()) {
            stack.setTagCompound(new CompoundTag());
         }

         int i = Mth.clamp_int(charge, 0, getMaxCharge(stack));
         stack.getTagCompound().setInteger("TachyonCharge", i);
         return i == charge;
      } else {
         return false;
      }
   }

   public static int getMaxCharge(ItemStack stack) {
      return stack.getItem() instanceof ITachyonCharged ? ((ITachyonCharged)stack.getItem()).getTachyonMaxCharge(stack) : 0;
   }

   public static boolean isBattery(ItemStack stack) {
      return stack.getItem() instanceof ITachyonCharged ? ((ITachyonCharged)stack.getItem()).isTachyonBattery(stack) : false;
   }
}
