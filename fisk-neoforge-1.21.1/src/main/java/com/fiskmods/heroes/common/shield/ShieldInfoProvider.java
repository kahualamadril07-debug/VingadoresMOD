package com.fiskmods.heroes.common.shield;

import net.minecraft.world.item.ItemStack;

/** Port fiel de ShieldInfoProvider (1.7.10): item que fornece info de escudo. */
@FunctionalInterface
public interface ShieldInfoProvider {
   ShieldInfo getShieldInfo(ItemStack stack);
}
