package com.fiskmods.heroes.common.item;

/** Port fiel de ItemQuiver (1.7.10): inventaria flechas (InventoryQuiver na fase 3). */
public class ItemQuiver extends net.minecraft.world.item.Item implements IEquipmentItem {
   // fiel: canEquip original (sempre true)
   @Override
   public boolean canEquip(net.minecraft.world.item.ItemStack stack, com.fiskmods.heroes.common.tileentity.TileEntityDisplayStandBase tile) {
      return true;
   }
   public ItemQuiver() {
      super(new net.minecraft.world.item.Item.Properties().stacksTo(1));
   }
}
