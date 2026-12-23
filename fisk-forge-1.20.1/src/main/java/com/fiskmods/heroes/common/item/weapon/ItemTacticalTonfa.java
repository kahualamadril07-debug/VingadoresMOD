package com.fiskmods.heroes.common.item.weapon;

import com.fiskmods.heroes.common.data.type.TonfaState;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.item.ModItems;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class ItemTacticalTonfa extends ItemDualOptWeapon {
   public ItemTacticalTonfa() {
      super(5.0F, 600);
   }

   public boolean onEntitySwing(LivingEntity entity, ItemStack stack) {
      Vars.TONFA_STATE.set(entity, TonfaState.RIGHT.flip(entity).byteValue());
      return false;
   }

   @Override
   public boolean onEntitySwingOffHand(Player player, ItemStack stack) {
      Vars.TONFA_STATE.set(player, TonfaState.LEFT.flip(player).byteValue());
      return false;
   }

   public boolean getIsRepairable(ItemStack stack1, ItemStack stack2) {
      return stack2.getItem() == ModItems.handle;
   }
}
