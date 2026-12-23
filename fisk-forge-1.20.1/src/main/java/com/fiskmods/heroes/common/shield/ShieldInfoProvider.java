package com.fiskmods.heroes.common.shield;

import net.minecraft.world.item.ItemStack;

@FunctionalInterface
public interface ShieldInfoProvider {
   ShieldInfo getShieldInfo(ItemStack var1);
}
