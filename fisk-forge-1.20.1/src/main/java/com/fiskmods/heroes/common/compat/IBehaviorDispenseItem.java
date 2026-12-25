package com.fiskmods.heroes.common.compat;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Interface fiel de net.minecraft.block.dispenser.IBehaviorDispenseItem (1.7.10). */
public interface IBehaviorDispenseItem {
   ItemStack dispense(Object blockSource, ItemStack stack);
}
