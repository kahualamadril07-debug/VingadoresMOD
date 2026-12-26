package com.fiskmods.heroes.common.item;

/** Port fiel de ItemAmmoBag (1.7.10): inventario na fase 3 (InventoryAmmoBag). */
public class ItemAmmoBag extends net.minecraft.world.item.Item implements IEquipmentItem {
   // fiel: canEquip original (sempre true)
   @Override
   public boolean canEquip(net.minecraft.world.item.ItemStack stack, com.fiskmods.heroes.common.tileentity.TileEntityDisplayStandBase tile) {
      return true;
   }
   public ItemAmmoBag() {
      super(new net.minecraft.world.item.Item.Properties().stacksTo(1));
   }
}
