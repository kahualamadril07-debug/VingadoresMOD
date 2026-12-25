package com.fiskmods.heroes.common.compat.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Stub fiel de net.minecraft.item.ItemSoup (1.7.10). */
public class ItemSoup extends Item {
   public ItemSoup(int healAmount) {
      super(new Item.Properties());
   }

   public ItemStack onEaten(ItemStack stack, Object world, Object player) {
      return new ItemStack(net.minecraft.world.item.Items.BOWL);
   }
   public int getHealAmount(ItemStack stack) { return 6; }
}
