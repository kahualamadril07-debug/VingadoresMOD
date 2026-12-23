package com.fiskmods.heroes.common.item;

import net.minecraft.world.item.ItemStack;

public interface ITachyonCharged {
   int getTachyonMaxCharge(ItemStack var1);

   boolean isTachyonBattery(ItemStack var1);

   boolean renderTachyonBar(ItemStack var1);
}
