package com.fiskmods.heroes.common.item.weapon;

import com.fiskmods.heroes.common.data.type.TonfaState;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.item.ModItems;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public class ItemTacticalTonfa extends ItemDualOptWeapon {
   public ItemTacticalTonfa() {
      super(5.0F, 600);
   }

   public boolean onEntitySwing(EntityLivingBase entity, ItemStack stack) {
      Vars.TONFA_STATE.set(entity, TonfaState.RIGHT.flip(entity).byteValue());
      return false;
   }

   @Override
   public boolean onEntitySwingOffHand(EntityPlayer player, ItemStack stack) {
      Vars.TONFA_STATE.set(player, TonfaState.LEFT.flip(player).byteValue());
      return false;
   }

   public boolean func_82789_a(ItemStack stack1, ItemStack stack2) {
      return stack2.func_77973_b() == ModItems.handle;
   }
}
