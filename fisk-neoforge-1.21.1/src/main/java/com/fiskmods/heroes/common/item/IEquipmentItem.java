// Port fiel de IEquipmentItem (1.7.10) — itens equipáveis nos stands (aljava/tachyon/ammo bag).
package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.tileentity.TileEntityDisplayStandBase;
import net.minecraft.world.item.ItemStack;

public interface IEquipmentItem {
   boolean canEquip(ItemStack var1, TileEntityDisplayStandBase var2);
}
