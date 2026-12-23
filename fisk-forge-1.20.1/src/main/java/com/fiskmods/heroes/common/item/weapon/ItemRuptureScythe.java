package com.fiskmods.heroes.common.item.weapon;

import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.EnumAction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.level.Level;

public class ItemRuptureScythe extends ItemSwordSH {
   public ItemRuptureScythe() {
      super(5.0F, 800);
   }

   public EnumAction getItemUseAction(ItemStack stack) {
      return EnumAction.none;
   }

   public int getMaxItemUseDuration(ItemStack stack) {
      return 0;
   }

   public ItemStack onItemRightClick(ItemStack stack, Level world, Player player) {
      return stack;
   }
}
