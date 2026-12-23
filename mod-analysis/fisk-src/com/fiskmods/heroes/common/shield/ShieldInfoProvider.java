package com.fiskmods.heroes.common.shield;

import net.minecraft.item.ItemStack;

@FunctionalInterface
public interface ShieldInfoProvider {
   ShieldInfo getShieldInfo(ItemStack var1);
}
