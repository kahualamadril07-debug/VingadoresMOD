package com.fiskmods.heroes.common.item.weapon;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class ItemRuptureScythe extends ItemSwordSH {
   public ItemRuptureScythe() {
      super(5.0F, 800);
   }

   public EnumAction func_77661_b(ItemStack stack) {
      return EnumAction.none;
   }

   public int func_77626_a(ItemStack stack) {
      return 0;
   }

   public ItemStack func_77659_a(ItemStack stack, World world, EntityPlayer player) {
      return stack;
   }
}
