package com.fiskmods.heroes.common.item.weapon;

import com.fiskmods.heroes.common.data.type.TonfaState;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.item.ModItems;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Port fiel de ItemTacticalTonfa (1.7.10): onEntitySwing/onEntitySwingOffHand fiéis
 *  (API preservada — sem hook na API de itens 1.21.1, molde ItemGun/ItemDualOptWeapon);
 *  func_82789_a vira isValidRepairItem. */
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

   @Override
   public boolean isValidRepairItem(ItemStack stack1, ItemStack stack2) {
      return stack2.getItem() == ModItems.handle;
   }
}
