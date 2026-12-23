package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.tileentity.TileEntityDisplayStandBase;
import net.minecraft.world.item.ItemStack;

public interface IEquipmentItem {
   boolean canEquip(ItemStack var1, TileEntityDisplayStandBase var2);
}
