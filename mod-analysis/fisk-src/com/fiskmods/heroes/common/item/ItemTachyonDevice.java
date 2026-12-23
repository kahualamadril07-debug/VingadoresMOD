package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.tileentity.TileEntityDisplayStandBase;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;

public class ItemTachyonDevice extends ItemUntextured implements ITachyonCharged, IEquipmentItem {
   public ItemTachyonDevice() {
      this.func_77625_d(1);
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

   public void func_77624_a(ItemStack stack, EntityPlayer player, List list, boolean b) {
      if (this.renderTachyonBar(stack)) {
         list.add(getChargeForDisplay(stack));
      }
   }

   public static String getChargeForDisplay(ItemStack stack) {
      return StatCollector.func_74837_a("tooltip.tachyonCharge", new Object[]{getCharge(stack), getMaxCharge(stack)});
   }

   public static int getCharge(ItemStack stack) {
      if (stack.func_77973_b() instanceof ITachyonCharged) {
         if (stack.func_77973_b() instanceof ItemTachyonDevice && (!stack.func_77942_o() || !stack.func_77978_p().func_150297_b("TachyonCharge", 3))) {
            setCharge(stack, getMaxCharge(stack) - stack.func_77960_j());
            stack.func_77964_b(0);
         }

         if (stack.func_77942_o()) {
            return stack.func_77978_p().func_74762_e("TachyonCharge");
         }
      }

      return 0;
   }

   public static boolean setCharge(ItemStack stack, int charge) {
      if (stack.func_77973_b() instanceof ITachyonCharged) {
         if (!stack.func_77942_o()) {
            stack.func_77982_d(new NBTTagCompound());
         }

         int i = MathHelper.func_76125_a(charge, 0, getMaxCharge(stack));
         stack.func_77978_p().func_74768_a("TachyonCharge", i);
         return i == charge;
      } else {
         return false;
      }
   }

   public static int getMaxCharge(ItemStack stack) {
      return stack.func_77973_b() instanceof ITachyonCharged ? ((ITachyonCharged)stack.func_77973_b()).getTachyonMaxCharge(stack) : 0;
   }

   public static boolean isBattery(ItemStack stack) {
      return stack.func_77973_b() instanceof ITachyonCharged ? ((ITachyonCharged)stack.func_77973_b()).isTachyonBattery(stack) : false;
   }
}
