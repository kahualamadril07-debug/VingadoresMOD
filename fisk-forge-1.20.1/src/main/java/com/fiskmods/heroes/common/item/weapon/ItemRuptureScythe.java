package com.fiskmods.heroes.common.item.weapon;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ItemRuptureScythe extends ItemSwordSH {
   public ItemRuptureScythe() {
      super(5.0F, 800);
   }

   public UseAnim getItemUseAction(ItemStack stack) {
      return UseAnim.none;
   }

   public int getMaxItemUseDuration(ItemStack stack) {
      return 0;
   }

   public ItemStack onItemRightClick(ItemStack stack, Level world, Player player) {
      return stack;
   }
}
